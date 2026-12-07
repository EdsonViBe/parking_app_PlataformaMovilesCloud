package com.RomeroVictor.myapplication1.data.repository

import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.data.remote.ParkingApiService
import com.RomeroVictor.myapplication1.data.remote.dto.ParkingDto
import com.RomeroVictor.myapplication1.data.remote.dto.UpdateStatusRequestDto
import com.RomeroVictor.myapplication1.data.remote.mapper.toDomain
import com.RomeroVictor.myapplication1.data.remote.mapper.toRequestDto
import com.RomeroVictor.myapplication1.data.remote.safeApiCall
import com.RomeroVictor.myapplication1.domain.model.GarageDraft
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.ParkingStatus
import com.RomeroVictor.myapplication1.domain.repository.GarageRepository
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flow

@OptIn(ExperimentalCoroutinesApi::class)
class GarageRepositoryImpl(private val api: ParkingApiService) : GarageRepository {

    private val refresh = MutableStateFlow(0)

    override fun observeMyGarages(): Flow<List<Parking>> = refresh.flatMapLatest {
        flow {
            val r = safeApiCall { api.myParkings() }
            emit(if (r is AppResult.Success) r.data.map { it.toDomain() } else emptyList())
        }
    }

    override suspend fun getGarage(id: String): AppResult<Parking> = single { api.parking(id) }

    override suspend fun publish(draft: GarageDraft): AppResult<Parking> =
        mutating { api.publishParking(draft.toRequestDto()) }

    override suspend fun update(id: String, draft: GarageDraft, status: ParkingStatus): AppResult<Parking> =
        mutating { api.updateParking(id, draft.toRequestDto(status)) }

    override suspend fun setStatus(id: String, status: ParkingStatus): AppResult<Parking> =
        mutating { api.updateParkingStatus(id, UpdateStatusRequestDto(status.name)) }

    override suspend fun delete(id: String): AppResult<Unit> =
        safeApiCall { api.deleteParking(id) }.also { if (it is AppResult.Success) refresh.value++ }

    private suspend fun single(block: suspend () -> ParkingDto): AppResult<Parking> =
        when (val r = safeApiCall(block)) {
            is AppResult.Success -> AppResult.Success(r.data.toDomain())
            is AppResult.Failure -> r
        }

    private suspend fun mutating(block: suspend () -> ParkingDto): AppResult<Parking> =
        single(block).also { if (it is AppResult.Success) refresh.value++ }
}
