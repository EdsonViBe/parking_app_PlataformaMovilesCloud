package com.RomeroVictor.myapplication1.domain.model

/** Rol con el que el usuario está operando la app. Un mismo usuario puede alternar entre ambos. */
enum class UserRole { DRIVER, OWNER }

data class Vehicle(
    val brand: String,
    val model: String,
    val plate: String,
    val color: String,
    val type: VehicleType,
) {
    val displayName: String get() = "$brand $model"
}

data class User(
    val id: String,
    val fullName: String,
    val email: String,
    /** Número local de 9 dígitos, sin el prefijo +51. */
    val phone: String,
    val role: UserRole,
    val isVerified: Boolean = true,
    val avatarUrl: String? = null,
    val vehicle: Vehicle? = null,
) {
    val firstName: String get() = fullName.trim().substringBefore(" ")
    val initials: String
        get() = fullName.trim().split(" ").filter { it.isNotBlank() }.take(2)
            .joinToString("") { it.first().uppercase() }
}

/** Sesión autenticada. El token será el JWT devuelto por el backend (p.ej. Cognito / API Gateway). */
data class Session(
    val user: User,
    val accessToken: String,
)
