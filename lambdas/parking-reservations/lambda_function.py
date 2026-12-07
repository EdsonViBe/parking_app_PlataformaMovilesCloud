"""
Lambda: parking-reservations
Rutas (todas con token):
        GET /reservations?role=driver|owner
        GET /reservations/{id}
        POST /reservations
        POST /reservations/{id}/cancel
        PATCH /reservations/{id}
Tablas: Reservations, Parkings, ParkingUsers
Variables de entorno: RESERVATIONS_TABLE, PARKINGS_TABLE, USERS_TABLE, JWT_SECRET
"""
import base64, hashlib, hmac, json, os, re, time, uuid
from datetime import date, datetime, timedelta, timezone
from decimal import Decimal

import boto3
from boto3.dynamodb.conditions import Attr, Key
from botocore.exceptions import ClientError

db = boto3.resource("dynamodb")
RESERVATIONS = db.Table(os.environ["RESERVATIONS_TABLE"])
PARKINGS = db.Table(os.environ["PARKINGS_TABLE"])
USERS = db.Table(os.environ["USERS_TABLE"])
SECRET = os.environ["JWT_SECRET"].encode()

LIMA = timezone(timedelta(hours=-5))
DATE_RE = re.compile(r"^\d{4}-\d{2}-\d{2}$")
TIME_RE = re.compile(r"^([01]\d|2[0-3]):[0-5]\d$")
MIN_DURATION_MINUTES = 30
ACTIVE = {"PENDING", "CONFIRMED", "IN_PROGRESS"}
# Transiciones que puede hacer el propietario con PATCH
OWNER_TRANSITIONS = {
    "PENDING": {"CONFIRMED", "REJECTED"},
    "CONFIRMED": {"IN_PROGRESS"},
    "IN_PROGRESS": {"FINISHED"},
}
DRIVER_CANCELLABLE = {"PENDING", "CONFIRMED"}
OWNER_CANCELLABLE = {"PENDING", "CONFIRMED", "IN_PROGRESS"}
# Respaldo si el usuario aún no registró su vehículo en Perfil -> Mi vehículo
NO_VEHICLE = {"brand": "Por registrar", "model": "", "plate": "---", "color": "", "type": "SEDAN"}


class ApiError(Exception):
    def __init__(self, status, message):
        self.status, self.message = status, message


# ================= helpers =================
def _json_default(o):
    if isinstance(o, Decimal):
        return int(o) if o == o.to_integral_value() else float(o)
    raise TypeError


def resp(status, body=None):
    return {
        "statusCode": status,
        "headers": {"Content-Type": "application/json"},
        "body": "" if body is None else json.dumps(body, ensure_ascii=False, default=_json_default),
    }


def now_lima():
    return datetime.now(LIMA).replace(microsecond=0, tzinfo=None)


def b64url(raw):
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()


def b64url_decode(text):
    return base64.urlsafe_b64decode(text + "=" * (-len(text) % 4))


def user_id_from_token(event):
    headers = {k.lower(): v for k, v in (event.get("headers") or {}).items()}
    auth = (headers.get("authorization") or "").strip()
    scheme, _, token = auth.partition(" ")
    token = token.strip()
    if scheme.lower() != "bearer" or not token:
        raise ApiError(401, "Debes iniciar sesión")
    try:
        header, payload, signature = token.split(".")
        expected = b64url(hmac.new(SECRET, f"{header}.{payload}".encode(), hashlib.sha256).digest())
        if not hmac.compare_digest(expected, signature):
            raise ValueError("firma inválida")
        claims = json.loads(b64url_decode(payload))
    except (ValueError, TypeError):
        raise ApiError(401, "Sesión inválida")
    if claims.get("exp", 0) < time.time():
        raise ApiError(401, "Tu sesión expiró, vuelve a iniciar sesión")
    return claims["sub"]


def body_of(event):
    raw = event.get("body") or "{}"
    if event.get("isBase64Encoded"):
        raw = base64.b64decode(raw).decode()
    try:
        return json.loads(raw, parse_float=Decimal)
    except ValueError:
        raise ApiError(422, "El cuerpo de la petición no es un JSON válido")


def route_of(event):
    route_key = event.get("routeKey")
    if route_key and route_key != "$default":
        method, path = route_key.split(" ", 1)
        return method, path
    return event.get("httpMethod"), event.get("resource")


def path_id(event):
    rid = (event.get("pathParameters") or {}).get("id")
    if not rid:
        raise ApiError(422, "Falta el id de la reserva")
    return rid


def query_all(table, **kwargs):
    items = []
    while True:
        page = table.query(**kwargs)
        items += page["Items"]
        if "LastEvaluatedKey" not in page:
            return items
        kwargs["ExclusiveStartKey"] = page["LastEvaluatedKey"]


def minutes(hhmm):
    h, m = hhmm.split(":")
    return int(h) * 60 + int(m)


def to_reservation_dto(item):
    hidden = ("reservationId", "ownerId", "slot", "updatedAt")
    dto = {k: v for k, v in item.items() if k not in hidden}
    dto["id"] = item["reservationId"]
    return dto


def get_reservation(rid):
    item = RESERVATIONS.get_item(Key={"reservationId": rid}).get("Item")
    if not item:
        raise ApiError(404, "No se encontró la reserva")
    return item


def change_status(item, new_status, extra=None):
    """Cambia el estado solo si nadie lo cambió antes (evita carreras entre dos pantallas)."""
    fields = {"status": new_status, "updatedAt": now_lima().isoformat(), **(extra or {})}
    try:
        return RESERVATIONS.update_item(
            Key={"reservationId": item["reservationId"]},
            UpdateExpression="SET " + ", ".join(f"#{k} = :{k}" for k in fields),
            ConditionExpression="#status = :old",
            ExpressionAttributeNames={f"#{k}": k for k in fields},
            ExpressionAttributeValues={**{f":{k}": v for k, v in fields.items()}, ":old": item["status"]},
            ReturnValues="ALL_NEW",
        )["Attributes"]
    except ClientError as e:
        if e.response["Error"]["Code"] == "ConditionalCheckFailedException":
            raise ApiError(409, "La reserva cambió de estado, actualiza la pantalla")
        raise


def adjust_parking(parking_id, occupied=0, completed=0):
    """Suma/resta contadores de la cochera de forma atómica (ADD)."""
    try:
        PARKINGS.update_item(
            Key={"parkingId": parking_id},
            UpdateExpression="ADD occupiedSpots :o, completedReservations :c",
            ConditionExpression="attribute_exists(parkingId)",
            ExpressionAttributeValues={":o": occupied, ":c": completed},
        )
    except ClientError as e:
        if e.response["Error"]["Code"] != "ConditionalCheckFailedException":
            raise  # si la cochera fue eliminada, no hay contador que actualizar


# ================= rutas =================
def list_reservations(event, user_id):
    role = ((event.get("queryStringParameters") or {}).get("role") or "driver").lower()
    if role == "owner":
        items = query_all(RESERVATIONS, IndexName="owner-index",
                          KeyConditionExpression=Key("ownerId").eq(user_id), ScanIndexForward=False)
        items = [r for r in items if r["driverId"] != user_id]
    else:
        items = query_all(RESERVATIONS, IndexName="driver-index",
                          KeyConditionExpression=Key("driverId").eq(user_id), ScanIndexForward=False)
    return resp(200, [to_reservation_dto(r) for r in items])


def detail(event, user_id):
    item = get_reservation(path_id(event))
    if user_id not in (item["driverId"], item["ownerId"]):
        raise ApiError(403, "No tienes acceso a esta reserva")
    return resp(200, to_reservation_dto(item))


def create(event, user_id):
    data = body_of(event)
    parking_id = data.get("parkingId") or ""
    day = data.get("date") or ""
    start = data.get("startTime") or ""
    end = data.get("endTime") or ""

    # 1. Formato y reglas de horario (mismas que ReservationRules en la app)
    if not parking_id or not DATE_RE.match(day) or not TIME_RE.match(start) or not TIME_RE.match(end):
        raise ApiError(422, "Fecha u hora inválida")
    try:
        day_date = date.fromisoformat(day)
    except ValueError:
        raise ApiError(422, "Fecha inválida")
    if day_date < now_lima().date():
        raise ApiError(422, "La fecha no puede ser anterior a hoy")
    if minutes(end) - minutes(start) < MIN_DURATION_MINUTES:
        raise ApiError(422, "La salida debe ser al menos 30 minutos después del ingreso")

    # 2. La cochera
    parking = PARKINGS.get_item(Key={"parkingId": parking_id}).get("Item")
    if not parking:
        raise ApiError(404, "La cochera ya no está disponible")
    if parking.get("status") != "ACTIVE":
        raise ApiError(422, "La cochera no está disponible por el momento")
    if parking["ownerId"] == user_id:
        raise ApiError(422, "No puedes reservar tu propia cochera")
    if not parking.get("is24Hours", False):
        open_t, close_t = parking.get("openTime", "00:00"), parking.get("closeTime", "23:59")
        if start < open_t or end > close_t:
            raise ApiError(422, f"Fuera del horario de atención ({open_t} - {close_t})")

    # 3. Sin sobreventa: reservas activas ese día que se cruzan con el horario pedido
    same_day = query_all(RESERVATIONS, IndexName="parking-schedule-index",
                         KeyConditionExpression=Key("parkingId").eq(parking_id) & Key("slot").begins_with(day))
    overlapping = [
        r for r in same_day
        if r.get("status") in ACTIVE
        and minutes(r["startTime"]) < minutes(end) and minutes(start) < minutes(r["endTime"])
    ]
    if len(overlapping) >= int(parking.get("totalSpots", 1)):
        raise ApiError(409, "No hay espacios disponibles en ese horario")

    # 4. Datos del conductor (se copian en la reserva: DynamoDB no tiene joins)
    user = USERS.get_item(Key={"userId": user_id}).get("Item")
    if not user:
        raise ApiError(404, "Usuario no encontrado")
    trips = RESERVATIONS.query(
        IndexName="driver-index",
        KeyConditionExpression=Key("driverId").eq(user_id),
        FilterExpression=Attr("status").eq("FINISHED"),
        Select="COUNT",
    )["Count"]

    rid = uuid.uuid4().hex[:6].upper()
    now = now_lima()
    item = {
        "reservationId": rid,
        "code": f"#RES-{now.year}-{rid}",
        "parkingId": parking_id,
        "ownerId": parking["ownerId"],
        "parkingName": parking["name"],
        "parkingAddress": parking["address"],
        "district": parking["district"],
        "driverId": user_id,
        "driverName": user["fullName"],
        "driverPhone": user.get("phone", ""),
        "driverTrips": trips,
        "vehicle": user.get("vehicle") or NO_VEHICLE,
        "date": day,
        "startTime": start,
        "endTime": end,
        "slot": f"{day}#{start}",
        "pricePerHour": parking["pricePerHour"],
        "status": "PENDING",
        "createdAt": now.isoformat(),
    }
    if parking.get("imageUrls"):
        item["parkingImageUrl"] = parking["imageUrls"][0]
    if parking.get("level"):
        item["spotLabel"] = f"Por asignar • {parking['level']}"

    RESERVATIONS.put_item(Item=item, ConditionExpression="attribute_not_exists(reservationId)")
    return resp(201, to_reservation_dto(item))


def cancel(event, user_id):
    item = get_reservation(path_id(event))
    if user_id == item["driverId"]:
        allowed = DRIVER_CANCELLABLE
    elif user_id == item["ownerId"]:
        allowed = OWNER_CANCELLABLE
    else:
        raise ApiError(403, "No tienes acceso a esta reserva")
    if item["status"] not in allowed:
        raise ApiError(409, "Esta reserva ya no se puede cancelar")

    reason = (body_of(event).get("reason") or "").strip()
    updated = change_status(item, "CANCELLED", {"cancelReason": reason} if reason else None)
    if item["status"] == "IN_PROGRESS":
        adjust_parking(item["parkingId"], occupied=-1)  # se libera el espacio
    return resp(200, to_reservation_dto(updated))


def update_status(event, user_id):
    item = get_reservation(path_id(event))
    if user_id != item["ownerId"]:
        raise ApiError(403, "Solo el propietario puede cambiar el estado de la reserva")
    new_status = (body_of(event).get("status") or "").upper()
    if new_status not in OWNER_TRANSITIONS.get(item["status"], set()):
        raise ApiError(409, f"No se puede pasar de {item['status']} a {new_status or '(vacío)'}")

    updated = change_status(item, new_status)
    if new_status == "IN_PROGRESS":
        adjust_parking(item["parkingId"], occupied=1)               # el auto entró
    elif new_status == "FINISHED":
        adjust_parking(item["parkingId"], occupied=-1, completed=1)  # el auto salió
    return resp(200, to_reservation_dto(updated))


ROUTES = {
    ("GET", "/reservations"): list_reservations,
    ("GET", "/reservations/{id}"): detail,
    ("POST", "/reservations"): create,
    ("POST", "/reservations/{id}/cancel"): cancel,
    ("PATCH", "/reservations/{id}"): update_status,
}


# ================= handler =================
def lambda_handler(event, context):
    try:
        handler = ROUTES.get(route_of(event))
        if handler is None:
            raise ApiError(404, "Ruta no encontrada")
        return handler(event, user_id_from_token(event))
    except ApiError as e:
        return resp(e.status, {"message": e.message})
