package com.RomeroVictor.myapplication1.data.fake

import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.GarageDraft
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.ParkingStatus
import com.RomeroVictor.myapplication1.domain.repository.GarageRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.util.UUID

class FakeGarageRepository(private val backend: FakeBackend) : GarageRepository {

    override fun observeMyGarages(): Flow<List<Parking>> =
        combine(backend.parkings, backend.session) { parkings, session ->
            parkings.filter { it.ownerId == session?.user?.id }
        }

    override suspend fun getGarage(id: String): AppResult<Parking> {
        backend.networkDelay(300)
        return backend.parking(id)?.let { AppResult.Success(it) }
            ?: AppResult.Failure(AppError.NotFound("La cochera no existe"))
    }

    override suspend fun publish(draft: GarageDraft): AppResult<Parking> {
        backend.networkDelay(1200)
        val user = backend.currentUser ?: return AppResult.Failure(AppError.Unauthorized())
        validate(draft)?.let { return AppResult.Failure(it) }
        val parking = draft.applyTo(
            Parking(
                id = "p-" + UUID.randomUUID().toString().take(8),
                ownerId = user.id,
                ownerName = user.fullName,
                name = "",
                description = "",
                address = "",
                district = draft.district,
                pricePerHour = 0.0,
            )
        )
        backend.parkings.value = backend.parkings.value + parking
        return AppResult.Success(parking)
    }

    override suspend fun update(id: String, draft: GarageDraft, status: ParkingStatus): AppResult<Parking> {
        backend.networkDelay(700)
        validate(draft)?.let { return AppResult.Failure(it) }
        return mutate(id) { draft.applyTo(it).copy(status = status) }
    }

    override suspend fun setStatus(id: String, status: ParkingStatus): AppResult<Parking> {
        backend.networkDelay(400)
        return mutate(id) { it.copy(status = status) }
    }

    override suspend fun delete(id: String): AppResult<Unit> {
        backend.networkDelay(800)
        val hasActive = backend.reservations.value.any { it.parkingId == id && it.status.isActive }
        if (hasActive) {
            return AppResult.Failure(AppError.Conflict("La cochera tiene reservas activas o pendientes"))
        }
        backend.parkings.value = backend.parkings.value.filterNot { it.id == id }
        return AppResult.Success(Unit)
    }

    private fun mutate(id: String, transform: (Parking) -> Parking): AppResult<Parking> {
        val current = backend.parking(id) ?: return AppResult.Failure(AppError.NotFound())
        val updated = transform(current)
        backend.parkings.value = backend.parkings.value.map { if (it.id == id) updated else it }
        return AppResult.Success(updated)
    }

    private fun validate(draft: GarageDraft): AppError? = when {
        draft.name.isBlank() -> AppError.Validation("Ingresa el nombre de la cochera")
        draft.address.isBlank() -> AppError.Validation("Ingresa la dirección exacta")
        (draft.pricePerHour.toDoubleOrNull() ?: 0.0) <= 0.0 -> AppError.Validation("Ingresa una tarifa por hora válida")
        draft.vehicleTypes.isEmpty() -> AppError.Validation("Selecciona al menos un tipo de vehículo")
        else -> null
    }

    private fun GarageDraft.applyTo(p: Parking): Parking = p.copy(
        name = name.trim(),
        description = description.trim(),
        address = address.trim(),
        district = district,
        pricePerHour = pricePerHour.toDoubleOrNull() ?: p.pricePerHour,
        pricePerDay = pricePerDay.toDoubleOrNull(),
        is24Hours = is24Hours,
        openTime = openTime,
        closeTime = closeTime,
        totalSpots = spots,
        vehicleTypes = vehicleTypes,
        amenities = amenities,
        accessInstructions = accessInstructions.trim(),
        maxHeightMeters = maxHeight.filter { it.isDigit() || it == '.' }.toDoubleOrNull(),
    )
}
