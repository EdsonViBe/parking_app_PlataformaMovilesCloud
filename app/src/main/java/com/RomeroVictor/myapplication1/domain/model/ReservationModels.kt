package com.RomeroVictor.myapplication1.domain.model

import java.time.Duration
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

enum class ReservationStatus {
    /** Solicitada por el conductor, esperando aprobación del propietario. */
    PENDING,
    CONFIRMED,
    /** El vehículo está dentro de la cochera. */
    IN_PROGRESS,
    FINISHED,
    CANCELLED,
    REJECTED;

    val isActive: Boolean get() = this == PENDING || this == CONFIRMED || this == IN_PROGRESS
}

data class Reservation(
    val id: String,
    /** Código visible, p.ej. "#RES-2024-8841". */
    val code: String,
    val parkingId: String,
    val parkingName: String,
    val parkingAddress: String,
    val district: District,
    val parkingImageUrl: String? = null,
    val spotLabel: String? = null,
    val driverId: String,
    val driverName: String,
    val driverPhone: String,
    val driverRating: Double = 4.9,
    val driverTrips: Int = 0,
    val vehicle: Vehicle,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
    val pricePerHour: Double,
    val status: ReservationStatus,
    val createdAt: LocalDateTime = LocalDateTime.now(),
    val cancelReason: String? = null,
) {
    val durationMinutes: Long
        get() = Duration.between(startTime, endTime).toMinutes().let { if (it < 0) it + 24 * 60 else it }
    val durationHours: Double get() = durationMinutes / 60.0
    val estimatedTotal: Double get() = durationHours * pricePerHour
}

/** Cuerpo de POST /reservations. */
data class CreateReservationRequest(
    val parkingId: String,
    val date: LocalDate,
    val startTime: LocalTime,
    val endTime: LocalTime,
)

enum class CancelReason(val label: String) {
    CHANGE_OF_PLANS("Cambio de planes / Ya no necesito el espacio"),
    FOUND_OTHER("Encontré otra cochera"),
    WRONG_SCHEDULE("Error en la fecha u horario"),
}
