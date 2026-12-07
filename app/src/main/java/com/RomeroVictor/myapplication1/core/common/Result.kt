package com.RomeroVictor.myapplication1.core.common

/**
 * Resultado de cualquier operación de datos. Los repositorios remotos (AWS) deben mapear
 * sus respuestas HTTP a este tipo para que la UI no dependa de Retrofit/Amplify.
 */
sealed interface AppResult<out T> {
    data class Success<T>(val data: T) : AppResult<T>
    data class Failure(val error: AppError) : AppResult<Nothing>
}

sealed class AppError(open val message: String) {
    /** HTTP 401: credenciales inválidas o token expirado. */
    data class Unauthorized(override val message: String = "Credenciales inválidas") : AppError(message)
    /** HTTP 404 */
    data class NotFound(override val message: String = "No se encontró el recurso") : AppError(message)
    /** HTTP 409: p.ej. cruce de horarios con otra reserva. */
    data class Conflict(
    override val message: String = "El horario seleccionado no está disponible. Elige otro horario."
) : AppError(message)
    /** HTTP 400/422 */
    data class Validation(override val message: String) : AppError(message)
    /** Sin conexión / timeout */
    data class Network(override val message: String = "Revisa tu conexión a internet") : AppError(message)
    data class Unknown(override val message: String = "Ocurrió un error inesperado") : AppError(message)
}
