package com.RomeroVictor.myapplication1.data.fake

import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.CreateReservationRequest
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.repository.ReservationRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import java.time.LocalDateTime
import kotlin.random.Random

class FakeReservationRepository(private val backend: FakeBackend) : ReservationRepository {

    override fun observeDriverReservations(): Flow<List<Reservation>> =
        combine(backend.reservations, backend.session) { list, session ->
            val userId = session?.user?.id
            list.filter { it.driverId == userId }.sortedByDescending { it.createdAt }
        }

    override fun observeOwnerReservations(): Flow<List<Reservation>> =
        combine(backend.reservations, backend.parkings, backend.session) { list, parkings, session ->
            val userId = session?.user?.id
            val myParkingIds = parkings.filter { it.ownerId == userId }.map { it.id }.toSet()
            list.filter { it.parkingId in myParkingIds && it.driverId != userId }
                .sortedByDescending { it.createdAt }
        }

    override suspend fun getReservation(id: String): AppResult<Reservation> {
        backend.networkDelay(350)
        return backend.reservation(id)?.let { AppResult.Success(it) }
            ?: AppResult.Failure(AppError.NotFound("No se encontró la reserva"))
    }

    override suspend fun create(request: CreateReservationRequest): AppResult<Reservation> {
        backend.networkDelay(1000)
        val user = backend.currentUser ?: return AppResult.Failure(AppError.Unauthorized())
        val parking = backend.parking(request.parkingId)
            ?: return AppResult.Failure(AppError.NotFound("La cochera ya no está disponible"))
        if (!request.endTime.isAfter(request.startTime)) {
            return AppResult.Failure(AppError.Validation("La hora de salida debe ser posterior a la hora de ingreso. Verifica los horarios seleccionados."))
        }
        val id = Random.nextInt(9200, 9999).toString()
        val vehicle = user.vehicle ?: SampleData.carlosVehicle
        val reservation = Reservation(
            id = id,
            code = "#RES-${LocalDateTime.now().year}-$id",
            parkingId = parking.id,
            parkingName = parking.name,
            parkingAddress = parking.address,
            district = parking.district,
            parkingImageUrl = parking.coverImage,
            spotLabel = parking.level?.let { "Por asignar • $it" },
            driverId = user.id,
            driverName = user.fullName,
            driverPhone = user.phone,
            vehicle = vehicle,
            date = request.date,
            startTime = request.startTime,
            endTime = request.endTime,
            pricePerHour = parking.pricePerHour,
            status = ReservationStatus.PENDING,
            createdAt = LocalDateTime.now(),
        )
        backend.reservations.value = listOf(reservation) + backend.reservations.value
        return AppResult.Success(reservation)
    }

    override suspend fun cancel(id: String, reason: String?): AppResult<Reservation> {
        backend.networkDelay(800)
        return mutate(id) { it.copy(status = ReservationStatus.CANCELLED, cancelReason = reason) }
    }

    override suspend fun updateStatus(id: String, status: ReservationStatus): AppResult<Reservation> {
        backend.networkDelay(800)
        return mutate(id) { it.copy(status = status) }
    }

    private fun mutate(id: String, transform: (Reservation) -> Reservation): AppResult<Reservation> {
        val current = backend.reservation(id)
            ?: return AppResult.Failure(AppError.NotFound("No se encontró la reserva"))
        val updated = transform(current)
        backend.reservations.value = backend.reservations.value.map { if (it.id == id) updated else it }
        return AppResult.Success(updated)
    }
}
