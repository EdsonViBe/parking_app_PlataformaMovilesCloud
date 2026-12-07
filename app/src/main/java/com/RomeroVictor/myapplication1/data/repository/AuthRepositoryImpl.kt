package com.RomeroVictor.myapplication1.data.repository

import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.data.remote.ParkingApiService
import com.RomeroVictor.myapplication1.data.remote.TokenStore
import com.RomeroVictor.myapplication1.data.remote.dto.AuthResponseDto
import com.RomeroVictor.myapplication1.data.remote.dto.LoginRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.RegisterRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.UpdateProfileRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.UpdateRoleRequestDto
import com.RomeroVictor.myapplication1.data.remote.dto.UserDto
import com.RomeroVictor.myapplication1.data.remote.mapper.toDomain
import com.RomeroVictor.myapplication1.data.remote.mapper.toDto
import com.RomeroVictor.myapplication1.data.remote.safeApiCall
import com.RomeroVictor.myapplication1.domain.model.Session
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.model.Vehicle
import com.RomeroVictor.myapplication1.domain.repository.AuthRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/** Implementación real contra el API de AWS (Lambda de auth / Cognito detrás de API Gateway). */
class AuthRepositoryImpl(
    private val api: ParkingApiService,
    private val tokenStore: TokenStore,
) : AuthRepository {

    private val _session = MutableStateFlow<Session?>(null)
    override val session: StateFlow<Session?> = _session.asStateFlow()

    override suspend fun login(email: String, password: String): AppResult<User> =
        authCall { api.login(LoginRequestDto(email, password)) }

    override suspend fun register(fullName: String, email: String, phone: String, password: String): AppResult<User> =
        authCall { api.register(RegisterRequestDto(fullName, email, phone, password)) }

    override suspend fun switchRole(role: UserRole): AppResult<User> =
        userCall { api.updateRole(UpdateRoleRequestDto(role.name)) }

    override suspend fun updateProfile(fullName: String, email: String, phone: String): AppResult<User> =
        userCall { api.updateProfile(UpdateProfileRequestDto(fullName, email, phone)) }

    override suspend fun updateVehicle(vehicle: Vehicle): AppResult<User> =
        userCall { api.updateVehicle(vehicle.toDto()) }

    override suspend fun logout() {
        safeApiCall { api.logout() } // si falla, igual se cierra la sesión localmente
        tokenStore.accessToken = null
        _session.value = null
    }

    private suspend fun authCall(block: suspend () -> AuthResponseDto): AppResult<User> =
        when (val r = safeApiCall(block)) {
            is AppResult.Success -> {
                val user = r.data.user.toDomain()
                tokenStore.accessToken = r.data.accessToken
                _session.value = Session(user, r.data.accessToken)
                AppResult.Success(user)
            }
            is AppResult.Failure -> r
        }

    private suspend fun userCall(block: suspend () -> UserDto): AppResult<User> {
        val current = _session.value ?: return AppResult.Failure(AppError.Unauthorized())
        return when (val r = safeApiCall(block)) {
            is AppResult.Success -> {
                val user = r.data.toDomain()
                _session.value = current.copy(user = user)
                AppResult.Success(user)
            }
            is AppResult.Failure -> r
        }
    }
}
