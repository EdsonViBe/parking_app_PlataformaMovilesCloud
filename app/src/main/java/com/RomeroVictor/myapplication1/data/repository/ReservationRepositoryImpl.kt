package com.RomeroVictor.myapplication1.data.repository

import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.data.remote.ParkingApiService
import com.RomeroVictor.myapplication1.data.remote.dto.CancelReservationRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.ReservationDto
import com.RomeroVictor.myapplication1.data.remote.dto.UpdateStatusRequestDto
import com.RomeroVictor.myapplication1.data.remote.mapper.toDomain
import com.RomeroVictor.myapplication1.data.remote.mapper.toDto
import com.RomeroVictor.myapplication1.data.remote.safeApiCall
import com.RomeroVictor.myapplication1.domain.model.CreateReservationRequest
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.repository.ReservationRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

/**
 * Las listas se exponen como Flow: se vuelven a pedir al API cada vez que una acción
 * (crear, cancelar, aprobar, rechazar) modifica datos. Más adelante se puede sumar
 * polling o notificaciones push (SNS/FCM) para refrescar en tiempo real.
 */
@OptIn(ExperimentalCoroutinesApi::class)
class ReservationRepositoryImpl(private val api: ParkingApiService) : ReservationRepository {

    private val refresh = MutableStateFlow(0)

    override fun observeDriverReservations(): Flow<List<Reservation>> = observe("driver")

    override fun observeOwnerReservations(): Flow<List<Reservation>> = observe("owner")

    private fun observe(role: String): Flow<List<Reservation>> = refresh.flatMapLatest {
        flow {
            val r = safeApiCall { api.reservations(role) }
            emit(if (r is AppResult.Success) r.data.map { it.toDomain() } else emptyList())
        }
    }

    override suspend fun getReservation(id: String): AppResult<Reservation> = single { api.reservation(id) }

    override suspend fun create(request: CreateReservationRequest): AppResult<Reservation> =
        mutating { api.createReservation(request.toDto()) }

    override suspend fun cancel(id: String, reason: String?): AppResult<Reservation> =
        mutating { api.cancelReservation(id, CancelReservationRequestDto(reason)) }

    override suspend fun updateStatus(id: String, status: ReservationStatus): AppResult<Reservation> =
        mutating { api.updateReservationStatus(id, UpdateStatusRequestDto(status.name)) }

    private suspend fun single(block: suspend () -> ReservationDto): AppResult<Reservation> =
        when (val r = safeApiCall(block)) {
            is AppResult.Success -> AppResult.Success(r.data.toDomain())
            is AppResult.Failure -> r
        }

    private suspend fun mutating(block: suspend () -> ReservationDto): AppResult<Reservation> =
        single(block).also { if (it is AppResult.Success) refresh.value++ }
}
