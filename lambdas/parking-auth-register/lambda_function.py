"""
Lambda: parking-auth-register
Ruta:   POST /auth/register
Tabla:  ParkingUsers (GSI email-index)
Variables de entorno: USERS_TABLE, JWT_SECRET
"""
import base64, hashlib, hmac, json, os, re, time, uuid
from datetime import datetime, timedelta, timezone

import boto3
from boto3.dynamodb.conditions import Key

USERS = boto3.resource("dynamodb").Table(os.environ["USERS_TABLE"])
SECRET = os.environ["JWT_SECRET"].encode()
TOKEN_TTL = 7 * 24 * 3600
EMAIL_RE = re.compile(r"^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,}$")
MIN_PASSWORD = 8  # igual que AuthRules.MIN_PASSWORD en la app


# ---------- helpers (iguales al login) ----------
def resp(status, body):
    return {
        "statusCode": status,
        "headers": {"Content-Type": "application/json"},
        "body": json.dumps(body, ensure_ascii=False),
    }


def b64url(raw: bytes) -> str:
    return base64.urlsafe_b64encode(raw).rstrip(b"=").decode()


def make_jwt(user_id: str, role: str) -> str:
    header = b64url(json.dumps({"alg": "HS256", "typ": "JWT"}).encode())
    payload = b64url(json.dumps({"sub": user_id, "role": role,
                                 "exp": int(time.time()) + TOKEN_TTL}).encode())
    signature = hmac.new(SECRET, f"{header}.{payload}".encode(), hashlib.sha256).digest()
    return f"{header}.{payload}.{b64url(signature)}"


def hash_password(password: str):
    """Mismo cálculo que seed.py y el login: PBKDF2-SHA256, 100 000 iteraciones."""
    salt = os.urandom(16).hex()
    h = hashlib.pbkdf2_hmac("sha256", password.encode(), bytes.fromhex(salt), 100_000).hex()
    return salt, h


def to_user_dto(item: dict) -> dict:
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
    # 1. Leer el body
    try:
        raw = event.get("body") or "{}"
        if event.get("isBase64Encoded"):
            raw = base64.b64decode(raw).decode()
        data = json.loads(raw)
    except (ValueError, TypeError):
        return resp(422, {"message": "El cuerpo de la petición no es un JSON válido"})

    full_name = (data.get("fullName") or "").strip()
    email = (data.get("email") or "").strip().lower()
    phone = re.sub(r"\D", "", data.get("phone") or "")  # deja solo los dígitos
    password = data.get("password") or ""

    # 2. Validar (mismas reglas que la app)
    if not full_name:
        return resp(422, {"message": "Ingresa tu nombre completo"})
    if not EMAIL_RE.match(email):
        return resp(422, {"message": "Ingresa un correo válido"})
    if len(phone) != 9:
        return resp(422, {"message": "El celular debe tener 9 dígitos"})
    if len(password) < MIN_PASSWORD:
        return resp(422, {"message": f"La contraseña debe tener al menos {MIN_PASSWORD} caracteres"})

    # 3. ¿El correo ya existe? (email-index)
    existing = USERS.query(
        IndexName="email-index",
        KeyConditionExpression=Key("email").eq(email),
        Limit=1,
    )["Items"]
    if existing:
        return resp(409, {"message": "Este correo ya está registrado"})

    # 4. Crear el usuario
    salt, pw_hash = hash_password(password)
    now = datetime.now(timezone(timedelta(hours=-5))).replace(microsecond=0, tzinfo=None)  # hora Lima
    user = {
        "userId": f"usr-{uuid.uuid4().hex[:8]}",
        "fullName": full_name,
        "email": email,
        "phone": phone,
        "role": "DRIVER",          # todo usuario nuevo empieza como conductor
        "isVerified": False,
        "passwordSalt": salt,
        "passwordHash": pw_hash,
        "createdAt": now.isoformat(),
    }
    # La condición evita sobrescribir si (por casualidad) el userId ya existiera
    USERS.put_item(Item=user, ConditionExpression="attribute_not_exists(userId)")

    # 5. Responder igual que el login: la app entra directo
    return resp(201, {
        "accessToken": make_jwt(user["userId"], user["role"]),
        "user": to_user_dto(user),
    })
