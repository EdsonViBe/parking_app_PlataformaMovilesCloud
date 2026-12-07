package com.RomeroVictor.myapplication1.data.remote.dto

import kotlinx.serialization.Serializable

/*
 * DTOs = forma EXACTA del JSON que intercambia la app con el API en AWS.
 * Fechas como texto ISO: date "2024-10-24", time "08:30", dateTime "2024-10-24T08:05:00".
 * Enums como texto en mayúsculas (igual que en el dominio): "DRIVER", "PENDING", "SAN_ISIDRO"...
 * Si las Lambdas usan otros nombres de campo, ajusta aquí con @SerialName.
 */

// ---------- Auth / Usuario ----------
@Serializable
data class LoginRequestDto(val email: String, val password: String)

@Serializable
data class RegisterRequestDto(val fullName: String, val email: String, val phone: String, val password: String)

@Serializable
data class AuthResponseDto(val accessToken: String, val user: UserDto)

@Serializable
data class VehicleDto(
    val brand: String,
    val model: String,
    val plate: String,
    val color: String,
    val type: String,
)

@Serializable
data class UserDto(
    val id: String,
    val fullName: String,
    val email: String,
    val phone: String,
    val role: String,
    val isVerified: Boolean = true,
    val avatarUrl: String? = null,
    val vehicle: VehicleDto? = null,
)

@Serializable
data class UpdateProfileRequestDto(val fullName: String, val email: String, val phone: String)

@Serializable
data class UpdateRoleRequestDto(val role: String)

// ---------- Cocheras ----------
@Serializable
data class ParkingDto(
    val id: String,
    val ownerId: String,
    val ownerName: String,
    val name: String,
    val description: String = "",
    val address: String,
    val district: String,
    val pricePerHour: Double,
    val pricePerDay: Double? = null,
    val openTime: String = "06:00",
    val closeTime: String = "23:00",
    val is24Hours: Boolean = false,
    val totalSpots: Int = 1,
    val occupiedSpots: Int = 0,
    val vehicleTypes: List<String> = emptyList(),
    val amenities: List<String> = emptyList(),
    val maxHeightMeters: Double? = null,
    val rating: Double = 0.0,
    val reviewsCount: Int = 0,
    val distanceMeters: Int? = null,
    val imageUrls: List<String> = emptyList(),
    val status: String = "ACTIVE",
    val accessInstructions: String = "",
    val level: String? = null,
    val references: List<String> = emptyList(),
    val completedReservations: Int = 0,
    val incidents: Int = 0,
)

/** Cuerpo de POST /parkings y PUT /parkings/{id}. */
@Serializable
data class GarageRequestDto(
    val name: String,
    val description: String,
    val address: String,
    val district: String,
    val pricePerHour: Double,
    val pricePerDay: Double?,
    val is24Hours: Boolean,
    val openTime: String,
    val closeTime: String,
    val totalSpots: Int,
    val vehicleTypes: List<String>,
    val amenities: List<String>,
    val accessInstructions: String,
    val maxHeightMeters: Double?,
    val status: String? = null,
)

@Serializable
data class UpdateStatusRequestDto(val status: String)

// ---------- Reservas ----------
@Serializable
data class ReservationDto(
    val id: String,
    val code: String,
    val parkingId: String,
    val parkingName: String,
    val parkingAddress: String,
    val district: String,
    val parkingImageUrl: String? = null,
    val spotLabel: String? = null,
    val driverId: String,
    val driverName: String,
    val driverPhone: String,
    val driverRating: Double = 0.0,
    val driverTrips: Int = 0,
    val vehicle: VehicleDto,
    val date: String,
    val startTime: String,
    val endTime: String,
    val pricePerHour: Double,
    val status: String,
    val createdAt: String,
    val cancelReason: String? = null,
)

@Serializable
data class CreateReservationRequestDto(
    val parkingId: String,
    val date: String,
    val startTime: String,
    val endTime: String,
)

@Serializable
data class CancelReservationRequestDto(val reason: String?)

/** Formato de error esperado del backend: { "message": "..." } */
@Serializable
data class ApiErrorDto(val message: String? = null, val code: String? = null)
