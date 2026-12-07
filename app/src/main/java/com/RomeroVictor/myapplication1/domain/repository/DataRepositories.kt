package com.RomeroVictor.myapplication1.domain.repository

import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.CreateReservationRequest
import com.RomeroVictor.myapplication1.domain.model.GarageDraft
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.ParkingStatus
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.model.SearchFilters
import com.RomeroVictor.myapplication1.domain.model.Session
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.model.Vehicle
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.StateFlow

/*
 * Definición de repositorios (capa domain). Solo los UseCases dependen de estas interfaces.
 *
 * Implementaciones (capa data):
 *  - data.fake (FakeXxxRepository)        -> datos en memoria (BuildConfig.USE_FAKE_BACKEND = true)
 *  - data.repository (XxxRepositoryImpl)  -> API real en AWS vía data.remote.ParkingApiService
 * La elección se hace en di/AppContainer.kt.
 */

interface AuthRepository {
    /** Sesión actual; null si no hay usuario autenticado. */
    val session: StateFlow<Session?>

    /** POST /auth/login */
    suspend fun login(email: String, password: String): AppResult<User>

    /** POST /auth/register */
    suspend fun register(fullName: String, email: String, phone: String, password: String): AppResult<User>

    /** PATCH /users/me  { role } */
    suspend fun switchRole(role: UserRole): AppResult<User>

    /** PUT /users/me */
    suspend fun updateProfile(fullName: String, email: String, phone: String): AppResult<User>

    /** PUT /users/me/vehicle  (crea o reemplaza el vehículo del usuario) */
    suspend fun updateVehicle(vehicle: Vehicle): AppResult<User>

    /** POST /auth/logout */
    suspend fun logout()
}

interface ParkingRepository {
    /** IDs de cocheras guardadas como favoritas por el conductor. */
    val favorites: StateFlow<Set<String>>

    /** GET /parkings/featured */
    suspend fun getFeatured(): AppResult<List<Parking>>

    /** GET /parkings?q=&district=&maxPrice=&vehicle=... */
    suspend fun search(filters: SearchFilters): AppResult<List<Parking>>

    /** GET /parkings/{id} */
    suspend fun getParking(id: String): AppResult<Parking>

    /** POST|DELETE /users/me/favorites/{id} */
    suspend fun toggleFavorite(id: String)
}

interface ReservationRepository {
    /** GET /reservations?role=driver  (reservas hechas por el usuario) */
    fun observeDriverReservations(): Flow<List<Reservation>>

    /** GET /reservations?role=owner  (reservas recibidas en mis cocheras) */
    fun observeOwnerReservations(): Flow<List<Reservation>>

    /** GET /reservations/{id} */
    suspend fun getReservation(id: String): AppResult<Reservation>

    /** POST /reservations */
    suspend fun create(request: CreateReservationRequest): AppResult<Reservation>

    /** POST /reservations/{id}/cancel */
    suspend fun cancel(id: String, reason: String?): AppResult<Reservation>

    /** PATCH /reservations/{id}  { status }  (aprobar / rechazar por el propietario) */
    suspend fun updateStatus(id: String, status: ReservationStatus): AppResult<Reservation>
}

interface GarageRepository {
    /** GET /owners/me/parkings */
    fun observeMyGarages(): Flow<List<Parking>>

    /** GET /parkings/{id} */
    suspend fun getGarage(id: String): AppResult<Parking>

    /** POST /parkings */
    suspend fun publish(draft: GarageDraft): AppResult<Parking>

    /** PUT /parkings/{id} */
    suspend fun update(id: String, draft: GarageDraft, status: ParkingStatus): AppResult<Parking>

    /** PATCH /parkings/{id}  { status } */
    suspend fun setStatus(id: String, status: ParkingStatus): AppResult<Parking>

    /** DELETE /parkings/{id} */
    suspend fun delete(id: String): AppResult<Unit>
}
