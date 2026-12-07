"""
Lambda: parking-parkings
Rutas públicas:      GET /parkings/featured, GET /parkings, GET /parkings/{id}
Rutas con token:     GET /owners/me/parkings, POST /parkings,
                     PUT | PATCH | DELETE /parkings/{id}
Tablas: Parkings, ParkingUsers, Reservations
Variables de entorno: PARKINGS_TABLE, USERS_TABLE, RESERVATIONS_TABLE, JWT_SECRET
"""
import base64, hashlib, hmac, json, os, re, time, unicodedata, uuid
from datetime import datetime, timedelta, timezone
from decimal import Decimal, InvalidOperation

import boto3
from boto3.dynamodb.conditions import Key

db = boto3.resource("dynamodb")
PARKINGS = db.Table(os.environ["PARKINGS_TABLE"])
USERS = db.Table(os.environ["USERS_TABLE"])
RESERVATIONS = db.Table(os.environ["RESERVATIONS_TABLE"])
SECRET = os.environ["JWT_SECRET"].encode()

DISTRICTS = {
    "SAN_ISIDRO": "San Isidro", "MIRAFLORES": "Miraflores", "SURCO": "Santiago de Surco",
    "SAN_BORJA": "San Borja", "BARRANCO": "Barranco", "LA_MOLINA": "La Molina",
    "MAGDALENA": "Magdalena del Mar", "CERCADO": "Cercado de Lima",
}
STATUSES = {"ACTIVE", "PAUSED"}
ACTIVE_RESERVATION = {"PENDING", "CONFIRMED", "IN_PROGRESS"}
TIME_RE = re.compile(r"^\d{2}:\d{2}$")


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
    return datetime.now(timezone(timedelta(hours=-5))).replace(microsecond=0, tzinfo=None).isoformat()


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
        return json.loads(raw, parse_float=Decimal)  # DynamoDB no acepta float
    except ValueError:
        raise ApiError(422, "El cuerpo de la petición no es un JSON válido")


def route_of(event):
    route_key = event.get("routeKey")
    if route_key and route_key != "$default":
        method, path = route_key.split(" ", 1)
        return method, path
    return event.get("httpMethod"), event.get("resource")


def path_id(event):
    pid = (event.get("pathParameters") or {}).get("id")
    if not pid:
        raise ApiError(422, "Falta el id de la cochera")
    return pid


def param(event, name):
    return ((event.get("queryStringParameters") or {}).get(name) or "").strip()


def param_list(event, name):
    """?district=A&district=B llega como lista (REST API) o como 'A,B' (HTTP API)."""
    values = (event.get("multiValueQueryStringParameters") or {}).get(name)
    if not values:
        raw = param(event, name)
        values = raw.split(",") if raw else []
    return [v.strip().upper() for v in values if v.strip()]


def flag(event, name):
    return param(event, name).lower() == "true"


def to_decimal(value):
    if value is None or value == "":
        return None
    try:
        d = Decimal(str(value))
    except InvalidOperation:
        return None
    return d if d.is_finite() else None


def norm(text):
    """minúsculas y sin tildes: 'Jesús María' -> 'jesus maria'."""
    text = unicodedata.normalize("NFD", (text or "").lower().strip())
    return "".join(c for c in text if unicodedata.category(c) != "Mn")


def query_all(table, **kwargs):
    """Query con paginación (DynamoDB devuelve máx. 1 MB por página)."""
    items = []
    while True:
        page = table.query(**kwargs)
        items += page["Items"]
        if "LastEvaluatedKey" not in page:
            return items
        kwargs["ExclusiveStartKey"] = page["LastEvaluatedKey"]


def without_nulls(item):
    return {k: v for k, v in item.items() if v is not None}


def to_parking_dto(item):
    dto = {k: v for k, v in item.items() if k not in ("parkingId", "createdAt", "updatedAt")}
    dto["id"] = item["parkingId"]
    return dto


def get_parking(pid):
    item = PARKINGS.get_item(Key={"parkingId": pid}).get("Item")
    if not item:
        raise ApiError(404, "La cochera ya no está disponible")
    return item


def get_owned(user_id, pid):
    item = get_parking(pid)
    if item["ownerId"] != user_id:
        raise ApiError(403, "Esta cochera no te pertenece")
    return item


def garage_fields(data):
    """Valida el cuerpo GarageRequestDto y devuelve los campos a guardar."""
    name = (data.get("name") or "").strip()
    address = (data.get("address") or "").strip()
    district = (data.get("district") or "").upper()
    price = to_decimal(data.get("pricePerHour"))
    is24 = bool(data.get("is24Hours"))
    open_t = data.get("openTime") or "06:00"
    close_t = data.get("closeTime") or "23:00"
    vehicles = [str(v).upper() for v in data.get("vehicleTypes") or []]
    try:
        total = int(data.get("totalSpots") or 0)
    except (TypeError, ValueError):
        total = 0

    if not name:
        raise ApiError(422, "Ingresa el nombre de la cochera")
    if not address:
        raise ApiError(422, "Ingresa la dirección exacta")
    if district not in DISTRICTS:
        raise ApiError(422, "Selecciona un distrito válido")
    if price is None or price <= 0:
        raise ApiError(422, "Ingresa una tarifa por hora válida")
    if total < 1:
        raise ApiError(422, "Indica cuántos espacios tiene la cochera")
    if not vehicles:
        raise ApiError(422, "Selecciona al menos un tipo de vehículo")
    if not is24 and (not TIME_RE.match(open_t) or not TIME_RE.match(close_t) or open_t >= close_t):
        raise ApiError(422, "El horario de apertura debe ser anterior al de cierre")

    return {
        "name": name,
        "description": (data.get("description") or "").strip(),
        "address": address,
        "district": district,
        "pricePerHour": price,
        "pricePerDay": to_decimal(data.get("pricePerDay")),
        "is24Hours": is24,
        "openTime": open_t,
        "closeTime": close_t,
        "totalSpots": total,
        "vehicleTypes": vehicles,
        "amenities": [str(a).upper() for a in data.get("amenities") or []],
        "accessInstructions": (data.get("accessInstructions") or "").strip(),
        "maxHeightMeters": to_decimal(data.get("maxHeightMeters")),
    }


# ================= rutas públicas =================
def featured(event, user_id):
    items = PARKINGS.query(
        IndexName="status-rating-index",
        KeyConditionExpression=Key("status").eq("ACTIVE"),
        ScanIndexForward=False,  # rating de mayor a menor
        Limit=3,
    )["Items"]
    return resp(200, [to_parking_dto(i) for i in items])


def search(event, user_id):
    districts = [d for d in param_list(event, "district") if d in DISTRICTS]
    max_price = to_decimal(param(event, "maxPrice"))

    # 1) Traer candidatos usando el índice más adecuado
    if districts:
        items = []
        for d in districts:
            cond = Key("district").eq(d)
            if max_price is not None:
                cond = cond & Key("pricePerHour").lte(max_price)
            items += query_all(PARKINGS, IndexName="district-index", KeyConditionExpression=cond)
    else:
        items = query_all(PARKINGS, IndexName="status-rating-index",
                          KeyConditionExpression=Key("status").eq("ACTIVE"))

    # 2) Aplicar el resto de filtros (mismas reglas que la app en modo Fake)
    q = norm(param(event, "q"))
    vehicles = set(param_list(event, "vehicle"))
    only_available = flag(event, "available")
    only_roofed = flag(event, "roofed")
    only_security = flag(event, "security")
    only_remote = flag(event, "remoteAccess")
    only_24h = flag(event, "open24h")

    def matches(p):
        amenities = set(p.get("amenities") or [])
        if p.get("status") != "ACTIVE":
            return False
        if q and q not in norm(p["name"]) and q not in norm(p["address"]) \
                and q not in norm(DISTRICTS.get(p["district"], "")):
            return False
        if max_price is not None and p["pricePerHour"] > max_price:
            return False
        if vehicles and not vehicles & set(p.get("vehicleTypes") or []):
            return False
        if only_available and p.get("occupiedSpots", 0) >= p.get("totalSpots", 1):
            return False
        if only_roofed and "ROOFED" not in amenities:
            return False
        if only_security and not amenities & {"CCTV", "SECURITY_GUARD"}:
            return False
        if only_remote and not amenities & {"REMOTE_ACCESS", "ELECTRIC_GATE"}:
            return False
        if only_24h and not p.get("is24Hours", False):
            return False
        return True

    result = [p for p in items if matches(p)]

    # 3) Ordenar
    if param(event, "sort").upper() == "PRICE":
        result.sort(key=lambda p: p["pricePerHour"])
    else:
        result.sort(key=lambda p: p.get("distanceMeters", 10 ** 9))
    return resp(200, [to_parking_dto(p) for p in result])


def detail(event, user_id):
    return resp(200, to_parking_dto(get_parking(path_id(event))))


# ================= rutas del propietario =================
def my_parkings(event, user_id):
    items = query_all(PARKINGS, IndexName="owner-index",
                      KeyConditionExpression=Key("ownerId").eq(user_id), ScanIndexForward=False)
    return resp(200, [to_parking_dto(i) for i in items])


def publish(event, user_id):
    fields = garage_fields(body_of(event))
    user = USERS.get_item(Key={"userId": user_id}).get("Item")
    if not user:
        raise ApiError(404, "Usuario no encontrado")
    parts = user["fullName"].split()
    owner_name = f"{parts[0]} {parts[1][0]}." if len(parts) > 1 else parts[0]  # "Manuel R."

    item = without_nulls({
        "parkingId": f"p-{uuid.uuid4().hex[:8]}",
        "ownerId": user_id,
        "ownerName": owner_name,
        **fields,
        "occupiedSpots": 0,
        "rating": Decimal("0"),
        "reviewsCount": 0,
        "imageUrls": [],
        "references": [],
        "status": "ACTIVE",
        "completedReservations": 0,
        "incidents": 0,
        "createdAt": now_lima(),
    })
    PARKINGS.put_item(Item=item, ConditionExpression="attribute_not_exists(parkingId)")
    return resp(201, to_parking_dto(item))


def update(event, user_id):
    current = get_owned(user_id, path_id(event))
    data = body_of(event)
    fields = garage_fields(data)
    status = (data.get("status") or current["status"]).upper()
    if status not in STATUSES:
        raise ApiError(422, "Estado inválido: usa ACTIVE o PAUSED")
    # Se combinan los datos actuales con los nuevos; los null (ej. pricePerDay) se eliminan
    merged = without_nulls({**current, **fields, "status": status, "updatedAt": now_lima()})
    PARKINGS.put_item(Item=merged)
    return resp(200, to_parking_dto(merged))


def set_status(event, user_id):
    pid = path_id(event)
    get_owned(user_id, pid)
    status = (body_of(event).get("status") or "").upper()
    if status not in STATUSES:
        raise ApiError(422, "Estado inválido: usa ACTIVE o PAUSED")
    item = PARKINGS.update_item(
        Key={"parkingId": pid},
        UpdateExpression="SET #s = :s, updatedAt = :u",
        ExpressionAttributeNames={"#s": "status"},  # "status" es palabra reservada en DynamoDB
        ExpressionAttributeValues={":s": status, ":u": now_lima()},
        ReturnValues="ALL_NEW",
    )["Attributes"]
    return resp(200, to_parking_dto(item))


def delete(event, user_id):
    pid = path_id(event)
    get_owned(user_id, pid)
    reservations = query_all(RESERVATIONS, IndexName="parking-schedule-index",
                             KeyConditionExpression=Key("parkingId").eq(pid))
    if any(r.get("status") in ACTIVE_RESERVATION for r in reservations):
        raise ApiError(409, "La cochera tiene reservas activas o pendientes")
    PARKINGS.delete_item(Key={"parkingId": pid})
    return resp(204)


# (método, ruta) -> (función, ¿requiere token?)
ROUTES = {
    ("GET", "/parkings/featured"): (featured, False),
    ("GET", "/parkings"): (search, False),
    ("GET", "/parkings/{id}"): (detail, False),
    ("GET", "/owners/me/parkings"): (my_parkings, True),
    ("POST", "/parkings"): (publish, True),
    ("PUT", "/parkings/{id}"): (update, True),
    ("PATCH", "/parkings/{id}"): (set_status, True),
    ("DELETE", "/parkings/{id}"): (delete, True),
}


# ================= handler =================
def lambda_handler(event, context):
    try:
        route = ROUTES.get(route_of(event))
        if route is None:
            raise ApiError(404, "Ruta no encontrada")
        handler, needs_auth = route
        user_id = user_id_from_token(event) if needs_auth else None
        return handler(event, user_id)
    except ApiError as e:
        return resp(e.status, {"message": e.message})
