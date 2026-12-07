"""
Lambda: parking-auth-login
Ruta:   POST /auth/login
Tabla:  ParkingUsers (GSI email-index)
Variables de entorno: USERS_TABLE, JWT_SECRET
"""
import base64, hashlib, hmac, json, os, time

import boto3
from boto3.dynamodb.conditions import Key

USERS = boto3.resource("dynamodb").Table(os.environ["USERS_TABLE"])
SECRET = os.environ["JWT_SECRET"].encode()
TOKEN_TTL = 7 * 24 * 3600  # el token dura 7 días


# ---------- helpers ----------
def resp(status, body):
    return {
        "statusCode": status,
        "headers": {"Content-Type": "application/json"},
        "body": json.dumps(body, ensure_ascii=False),
    }


def b64url(raw: bytes) -> str:
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()


def make_jwt(user_id: str, role: str) -> str:
    """JWT HS256 firmado con JWT_SECRET (solo librería estándar)."""
    header = b64url(json.dumps({"alg": "HS256", "typ": "JWT"}).encode())
    payload = b64url(json.dumps({"sub": user_id, "role": role,
                                 "exp": int(time.time()) + TOKEN_TTL}).encode())
    signature = hmac.new(SECRET, f"{header}.{payload}".encode(), hashlib.sha256).digest()
    return f"{header}.{payload}.{b64url(signature)}"


def password_ok(password: str, salt_hex: str, expected_hex: str) -> bool:
    """Mismo cálculo que seed.py y el registro: PBKDF2-SHA256, 100 000 iteraciones."""
    h = hashlib.pbkdf2_hmac("sha256", password.encode(), bytes.fromhex(salt_hex), 100_000).hex()
    return hmac.compare_digest(h, expected_hex)


def to_user_dto(item: dict) -> dict:
    """DynamoDB (userId) -> forma de UserDto en la app (id). Nunca se devuelve el hash."""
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


# ---------- handler ----------
def lambda_handler(event, context):
    # 1. Leer el body que envía API Gateway
    try:
        raw = event.get("body") or "{}"
        if event.get("isBase64Encoded"):
            raw = base64.b64decode(raw).decode()
        data = json.loads(raw)
    except (ValueError, TypeError):
        return resp(422, {"message": "El cuerpo de la petición no es un JSON válido"})

    email = (data.get("email") or "").strip().lower()
    password = data.get("password") or ""
    if not email or not password:
        return resp(422, {"message": "Correo y contraseña son obligatorios"})

    # 2. Buscar al usuario por email (GSI email-index)
    items = USERS.query(
        IndexName="email-index",
        KeyConditionExpression=Key("email").eq(email),
        Limit=1,
    )["Items"]

    # 3. Validar contraseña (mismo mensaje si no existe o si falla: no revelar qué correos existen)
    if not items or not password_ok(password, items[0]["passwordSalt"], items[0]["passwordHash"]):
        return resp(401, {"message": "Correo o contraseña incorrectos"})

    user = items[0]
    return resp(200, {
        "accessToken": make_jwt(user["userId"], user["role"]),
        "user": to_user_dto(user),
    })
