package com.RomeroVictor.myapplication1.data.fake

import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.Session
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.model.Vehicle
import com.RomeroVictor.myapplication1.domain.repository.AuthRepository
import kotlinx.coroutines.flow.StateFlow
import java.util.UUID

class FakeAuthRepository(private val backend: FakeBackend) : AuthRepository {

    override val session: StateFlow<Session?> = backend.session

    override suspend fun login(email: String, password: String): AppResult<User> {
        backend.networkDelay(900)
        val account = backend.accounts[email.trim().lowercase()]
        if (account == null || account.second != password) {
            return AppResult.Failure(
                AppError.Unauthorized(
                    "El correo electrónico o la contraseña ingresados no coinciden con nuestros registros. Por favor, verifica tus datos."
                )
            )
        }
        startSession(account.first)
        return AppResult.Success(account.first)
    }

    override suspend fun register(
        fullName: String,
        email: String,
        phone: String,
        password: String,
    ): AppResult<User> {
        backend.networkDelay(1000)
        val key = email.trim().lowercase()
        if (backend.accounts.containsKey(key)) {
            return AppResult.Failure(AppError.Conflict("Ya existe una cuenta con este correo"))
        }
        val user = User(
            id = "usr-" + UUID.randomUUID().toString().take(6),
            fullName = fullName.trim(),
            email = key,
            phone = phone.filter { it.isDigit() },
            role = UserRole.DRIVER,
        )
        backend.accounts[key] = user to password
        startSession(user)
        return AppResult.Success(user)
    }

    override suspend fun switchRole(role: UserRole): AppResult<User> {
        backend.networkDelay(500)
        val current = backend.currentUser ?: return AppResult.Failure(AppError.Unauthorized())
        return AppResult.Success(saveUser(current.copy(role = role)))
    }

    override suspend fun updateProfile(fullName: String, email: String, phone: String): AppResult<User> {
        backend.networkDelay(700)
        val current = backend.currentUser ?: return AppResult.Failure(AppError.Unauthorized())
        val updated = current.copy(
            fullName = fullName.trim(),
            email = email.trim().lowercase(),
            phone = phone.filter { it.isDigit() },
        )
        return AppResult.Success(saveUser(updated, previousEmail = current.email))
    }

    override suspend fun updateVehicle(vehicle: Vehicle): AppResult<User> {
        backend.networkDelay(600)
        val current = backend.currentUser ?: return AppResult.Failure(AppError.Unauthorized())
        return AppResult.Success(saveUser(current.copy(vehicle = vehicle)))
    }

    override suspend fun logout() {
        backend.networkDelay(300)
        backend.session.value = null
    }

    private fun startSession(user: User) {
        backend.session.value = Session(user = user, accessToken = "fake-jwt-" + UUID.randomUUID())
    }

    private fun saveUser(user: User, previousEmail: String = user.email): User {
        val password = backend.accounts.remove(previousEmail)?.second.orEmpty()
        backend.accounts[user.email] = user to password
        backend.session.value = backend.session.value?.copy(user = user)
        return user
    }
}
