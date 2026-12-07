package com.RomeroVictor.myapplication1.data.remote.mapper

import com.RomeroVictor.myapplication1.data.remote.dto.CreateReservationRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.GarageRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.ParkingDto
import com.RomeroVictor.myapplication1.data.remote.dto.ReservationDto
import com.RomeroVictor.myapplication1.data.remote.dto.UserDto
import com.RomeroVictor.myapplication1.data.remote.dto.VehicleDto
import com.RomeroVictor.myapplication1.domain.model.Amenity
import com.RomeroVictor.myapplication1.domain.model.CreateReservationRequest
import com.RomeroVictor.myapplication1.domain.model.District
import com.RomeroVictor.myapplication1.domain.model.GarageDraft
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.ParkingStatus
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.model.Vehicle
import com.RomeroVictor.myapplication1.domain.model.VehicleType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime
import java.time.format.DateTimeFormatter

/* Conversión DTO (JSON del API) <-> modelos de dominio. Tolerante a valores desconocidos. */

private inline fun <reified E : Enum<E>> enumOr(value: String?, default: E): E =
    runCatching { enumValueOf<E>(value.orEmpty().uppercase()) }.getOrDefault(default)

private val TIME = DateTimeFormatter.ofPattern("HH:mm")

// ---------- Usuario ----------
fun VehicleDto.toDomain() = Vehicle(brand, model, plate, color, enumOr(type, VehicleType.SEDAN))

fun Vehicle.toDto() = VehicleDto(brand, model, plate, color, type.name)

fun UserDto.toDomain() = User(
    id = id,
    fullName = fullName,
    email = email,
    phone = phone,
    role = enumOr(role, UserRole.DRIVER),
    isVerified = isVerified,
    avatarUrl = avatarUrl,
    vehicle = vehicle?.toDomain(),
)

// ---------- Cocheras ----------
fun ParkingDto.toDomain() = Parking(
    id = id,
    ownerId = ownerId,
    ownerName = ownerName,
    name = name,
    description = description,
    address = address,
    district = enumOr(district, District.SAN_ISIDRO),
    pricePerHour = pricePerHour,
    pricePerDay = pricePerDay,
    openTime = openTime,
    closeTime = closeTime,
    is24Hours = is24Hours,
    totalSpots = totalSpots,
    occupiedSpots = occupiedSpots,
    vehicleTypes = vehicleTypes.mapNotNull { runCatching { VehicleType.valueOf(it.uppercase()) }.getOrNull() }.toSet(),
    amenities = amenities.mapNotNull { runCatching { Amenity.valueOf(it.uppercase()) }.getOrNull() }.toSet(),
    maxHeightMeters = maxHeightMeters,
    rating = rating,
    reviewsCount = reviewsCount,
    distanceMeters = distanceMeters,
    imageUrls = imageUrls,
    status = enumOr(status, ParkingStatus.ACTIVE),
    accessInstructions = accessInstructions,
    level = level,
    references = references,
    completedReservations = completedReservations,
    incidents = incidents,
)

fun GarageDraft.toRequestDto(status: ParkingStatus? = null) = GarageRequestDto(
    name = name.trim(),
    description = description.trim(),
    address = address.trim(),
    district = district.name,
    pricePerHour = pricePerHour.toDoubleOrNull() ?: 0.0,
    pricePerDay = pricePerDay.toDoubleOrNull(),
    is24Hours = is24Hours,
    openTime = openTime,
    closeTime = closeTime,
    totalSpots = spots,
    vehicleTypes = vehicleTypes.map { it.name },
    amenities = amenities.map { it.name },
    accessInstructions = accessInstructions.trim(),
    maxHeightMeters = maxHeight.filter { it.isDigit() || it == '.' }.toDoubleOrNull(),
    status = status?.name,
)

// ---------- Reservas ----------
fun ReservationDto.toDomain() = Reservation(
    id = id,
    code = code,
    parkingId = parkingId,
    parkingName = parkingName,
    parkingAddress = parkingAddress,
    district = enumOr(district, District.SAN_ISIDRO),
    parkingImageUrl = parkingImageUrl,
    spotLabel = spotLabel,
    driverId = driverId,
    driverName = driverName,
    driverPhone = driverPhone,
    driverRating = driverRating,
    driverTrips = driverTrips,
    vehicle = vehicle.toDomain(),
    date = LocalDate.parse(date),
    startTime = LocalTime.parse(startTime),
    endTime = LocalTime.parse(endTime),
    pricePerHour = pricePerHour,
    status = enumOr(status, ReservationStatus.PENDING),
    createdAt = runCatching { LocalDateTime.parse(createdAt.removeSuffix("Z")) }.getOrDefault(LocalDateTime.now()),
    cancelReason = cancelReason,
)

fun CreateReservationRequest.toDto() = CreateReservationRequestDto(
    parkingId = parkingId,
    date = date.toString(),
    startTime = startTime.format(TIME),
    endTime = endTime.format(TIME),
)
