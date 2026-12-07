package com.RomeroVictor.myapplication1.domain.usecase

import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.CreateReservationRequest
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.repository.ReservationRepository
import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.LocalTime

/** Reglas de negocio de una reserva (duración mínima, horario de atención, fecha). */
object ReservationRules {
    const val MIN_DURATION_MINUTES = 30L
    const val FREE_CANCEL_MINUTES = 30L

    fun durationMinutes(start: LocalTime, end: LocalTime): Long =
        (end.toSecondOfDay() - start.toSecondOfDay()).toLong() / 60

    fun estimatedTotal(start: LocalTime, end: LocalTime, pricePerHour: Double): Double =
        durationMinutes(start, end).coerceAtLeast(0) / 60.0 * pricePerHour

    /** Devuelve un mensaje de error o null si el horario es válido para la cochera. */
    fun validate(parking: Parking?, date: LocalDate, start: LocalTime, end: LocalTime): String? {
        if (date.isBefore(LocalDate.now())) return "La fecha no puede ser anterior a hoy"
        if (durationMinutes(start, end) < MIN_DURATION_MINUTES) return "La salida debe ser al menos 30 minutos después del ingreso"
        if (parking != null && !parking.isActive) return "La cochera no está disponible por el momento"
        if (parking != null && !parking.is24Hours) {
            val open = runCatching { LocalTime.parse(parking.openTime) }.getOrNull()
            val close = runCatching { LocalTime.parse(parking.closeTime) }.getOrNull()
            if (open != null && close != null && (start.isBefore(open) || end.isAfter(close))) {
                return "Fuera del horario de atención (${parking.openTime} - ${parking.closeTime})"
            }
        }
        return null
    }
}

class ObserveDriverReservationsUseCase(private val repo: ReservationRepository) {
    operator fun invoke(): Flow<List<Reservation>> = repo.observeDriverReservations()
}

class ObserveOwnerReservationsUseCase(private val repo: ReservationRepository) {
    operator fun invoke(): Flow<List<Reservation>> = repo.observeOwnerReservations()
}

class GetReservationUseCase(private val repo: ReservationRepository) {
    suspend operator fun invoke(id: String): AppResult<Reservation> = repo.getReservation(id)
}

class CreateReservationUseCase(private val repo: ReservationRepository) {
    suspend operator fun invoke(request: CreateReservationRequest, parking: Parking?): AppResult<Reservation> {
        ReservationRules.validate(parking, request.date, request.startTime, request.endTime)
            ?.let { return AppResult.Failure(AppError.Validation(it)) }
        return repo.create(request)
    }
}

class CancelReservationUseCase(private val repo: ReservationRepository) {
    suspend operator fun invoke(id: String, reason: String?): AppResult<Reservation> = repo.cancel(id, reason)
}

/** El propietario aprueba una solicitud pendiente. */
class ApproveReservationUseCase(private val repo: ReservationRepository) {
    suspend operator fun invoke(id: String): AppResult<Reservation> = repo.updateStatus(id, ReservationStatus.CONFIRMED)
}

/** El propietario rechaza una solicitud pendiente. */
class RejectReservationUseCase(private val repo: ReservationRepository) {
    suspend operator fun invoke(id: String): AppResult<Reservation> = repo.updateStatus(id, ReservationStatus.REJECTED)
}
