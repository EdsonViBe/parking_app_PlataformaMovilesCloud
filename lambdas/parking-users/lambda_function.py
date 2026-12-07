"""
Lambda: parking-users
Rutas:  POST /auth/logout
        GET | PUT | PATCH /users/me
        PUT /users/me/vehicle
        GET /users/me/favorites
        POST | DELETE /users/me/favorites/{id}
Tablas: ParkingUsers, ParkingFavorites, Parkings
Variables de entorno: USERS_TABLE, FAVORITES_TABLE, PARKINGS_TABLE, JWT_SECRET
"""
import base64, hashlib, hmac, json, os, re, time
from datetime import datetime, timedelta, timezone
from decimal import Decimal

import boto3
from boto3.dynamodb.conditions import Key
from botocore.exceptions import ClientError

db = boto3.resource("dynamodb")
USERS = db.Table(os.environ["USERS_TABLE"])
FAVORITES = db.Table(os.environ["FAVORITES_TABLE"])
PARKINGS = db.Table(os.environ["PARKINGS_TABLE"])
SECRET = os.environ["JWT_SECRET"].encode()
EMAIL_RE = re.compile(r"^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$")
ROLES = {"DRIVER", "OWNER"}
VEHICLE_TYPES = {"SEDAN", "SUV", "MOTO", "PICKUP"}
PLATE_RE = re.compile(r"^[A-Z0-9]{2,4}-?[A-Z0-9]{2,4}$")


class ApiError(Exception):
    def __init__(self, status, message):
        self.status, self.message = status, message


# ================= helpers =================
def _json_default(o):
    if isinstance(o, Decimal):  # DynamoDB devuelve números como Decimal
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
    """Valida 'Authorization: Bearer <token>' (firma + expiración) y devuelve el userId."""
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
        return json.loads(raw)
    except ValueError:
        raise ApiError(422, "El cuerpo de la petición no es un JSON válido")


def route_of(event):
    """Funciona con API Gateway HTTP API (routeKey) y REST API (httpMethod + resource)."""
    route_key = event.get("routeKey")
    if route_key and route_key != "$default":
        method, path = route_key.split(" ", 1)
        return method, path
    return event.get("httpMethod"), event.get("resource")


def to_user_dto(item):
    return {
        "id": item["userId"],
        "fullName": item["fullName"],
        "email": item["email"],
        "phone": item.get("phone", ""),
        "role": item["role"],
        "isVerified": item.get("isVerified", True),
        "avatarUrl": item.get("avatarUrl"),
        "vehicle": item.get("vehicle"),
    }


def update_user(user_id, fields):
    """UPDATE parcial; falla con 404 si el usuario no existe (no crea registros nuevos)."""
    names = {f"#{k}": k for k in fields}
    values = {f":{k}": v for k, v in fields.items()}
    try:
        result = USERS.update_item(
            Key={"userId": user_id},
            UpdateExpression="SET " + ", ".join(f"#{k} = :{k}" for k in fields),
            ExpressionAttributeNames=names,
            ExpressionAttributeValues=values,
            ConditionExpression="attribute_exists(userId)",
            ReturnValues="ALL_NEW",
        )
    except ClientError as e:
        if e.response["Error"]["Code"] == "ConditionalCheckFailedException":
            raise ApiError(404, "Usuario no encontrado")
        raise
    return result["Attributes"]


# ================= rutas =================
def logout(user_id, event):
    # El token es "stateless": la app lo borra de su lado. Aquí solo confirmamos.
    return resp(204)


def get_me(user_id, event):
    item = USERS.get_item(Key={"userId": user_id}).get("Item")
    if not item:
        raise ApiError(404, "Usuario no encontrado")
    return resp(200, to_user_dto(item))


def update_profile(user_id, event):
    data = body_of(event)
    full_name = (data.get("fullName") or "").strip()
    email = (data.get("email") or "").strip().lower()
    phone = re.sub(r"\D", "", data.get("phone") or "")
    if not full_name:
        raise ApiError(422, "Ingresa tu nombre completo")
    if not EMAIL_RE.match(email):
        raise ApiError(422, "Ingresa un correo válido")
    if len(phone) != 9:
        raise ApiError(422, "El celular debe tener 9 dígitos")

    # Si cambia de correo, que no lo tenga otro usuario
    same_email = USERS.query(IndexName="email-index", KeyConditionExpression=Key("email").eq(email))["Items"]
    if any(u["userId"] != user_id for u in same_email):
        raise ApiError(409, "Este correo ya está registrado")

    item = update_user(user_id, {"fullName": full_name, "email": email, "phone": phone, "updatedAt": now_lima()})
    return resp(200, to_user_dto(item))


def update_role(user_id, event):
    role = (body_of(event).get("role") or "").upper()
    if role not in ROLES:
        raise ApiError(422, "Rol inválido: usa DRIVER u OWNER")
    item = update_user(user_id, {"role": role, "updatedAt": now_lima()})
    return resp(200, to_user_dto(item))


def update_vehicle(user_id, event):
    data = body_of(event)
    brand = (data.get("brand") or "").strip()
    model = (data.get("model") or "").strip()
    plate = (data.get("plate") or "").strip().upper().replace(" ", "")
    color = (data.get("color") or "").strip()
    vtype = (data.get("type") or "").upper()
    if not brand:
        raise ApiError(422, "Ingresa la marca")
    if not model:
        raise ApiError(422, "Ingresa el modelo")
    if not PLATE_RE.match(plate) or sum(c.isalnum() for c in plate) != 6:
        raise ApiError(422, "Placa inválida (ejemplo: ABC-123)")
    if not color:
        raise ApiError(422, "Ingresa el color")
    if vtype not in VEHICLE_TYPES:
        raise ApiError(422, "Tipo de vehículo inválido")
    vehicle = {"brand": brand, "model": model, "plate": plate, "color": color, "type": vtype}
    item = update_user(user_id, {"vehicle": vehicle, "updatedAt": now_lima()})
    return resp(200, to_user_dto(item))


def list_favorites(user_id, event):
    items = FAVORITES.query(KeyConditionExpression=Key("userId").eq(user_id))["Items"]
    return resp(200, [f["parkingId"] for f in items])


def add_favorite(user_id, event):
    parking_id = (event.get("pathParameters") or {}).get("id")
    if not parking_id:
        raise ApiError(422, "Falta el id de la cochera")
    if "Item" not in PARKINGS.get_item(Key={"parkingId": parking_id}, ProjectionExpression="parkingId"):
        raise ApiError(404, "La cochera no existe")
    FAVORITES.put_item(Item={"userId": user_id, "parkingId": parking_id, "addedAt": now_lima()})
    return resp(204)


def remove_favorite(user_id, event):
    parking_id = (event.get("pathParameters") or {}).get("id")
    if not parking_id:
        raise ApiError(422, "Falta el id de la cochera")
    FAVORITES.delete_item(Key={"userId": user_id, "parkingId": parking_id})
    return resp(204)


ROUTES = {
    ("POST", "/auth/logout"): logout,
    ("GET", "/users/me"): get_me,
    ("PUT", "/users/me"): update_profile,
    ("PATCH", "/users/me"): update_role,
    ("PUT", "/users/me/vehicle"): update_vehicle,
    ("GET", "/users/me/favorites"): list_favorites,
    ("POST", "/users/me/favorites/{id}"): add_favorite,
    ("DELETE", "/users/me/favorites/{id}"): remove_favorite,
}


# ================= handler =================
def lambda_handler(event, context):
    try:
        handler = ROUTES.get(route_of(event))
        if handler is None:
            raise ApiError(404, "Ruta no encontrada")
        user_id = user_id_from_token(event)
        return handler(user_id, event)
    except ApiError as e:
        return resp(e.status, {"message": e.message})
