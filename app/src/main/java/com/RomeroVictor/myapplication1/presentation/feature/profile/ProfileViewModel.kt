package com.RomeroVictor.myapplication1.presentation.feature.profile

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.core.state.AppPreferences
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.model.VehicleType
import com.RomeroVictor.myapplication1.domain.usecase.Field
import com.RomeroVictor.myapplication1.domain.usecase.LogoutUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveDriverReservationsUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveFavoritesUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveMyGaragesUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveSessionUseCase
import com.RomeroVictor.myapplication1.domain.usecase.SwitchRoleUseCase
import com.RomeroVictor.myapplication1.domain.usecase.UpdateProfileUseCase
import com.RomeroVictor.myapplication1.domain.usecase.UpdateVehicleUseCase
import com.RomeroVictor.myapplication1.domain.usecase.UseCases
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ProfileUiState(
    val user: User? = null,
    val driverReservations: List<Reservation> = emptyList(),
    val favoritesCount: Int = 0,
    val garagesCount: Int = 0,
    val darkTheme: Boolean = false,
    val isWorking: Boolean = false,
    val loggedOut: Boolean = false,
    /** Rol al que se acaba de cambiar (evento para navegar al nuevo inicio). */
    val switchedTo: UserRole? = null,
    val error: String? = null,
) {
    val role: UserRole get() = user?.role ?: UserRole.DRIVER
    val parkedHours: Long
        get() = driverReservations.filter { it.status == ReservationStatus.FINISHED || it.status == ReservationStatus.IN_PROGRESS }
            .sumOf { it.durationMinutes } / 60
}

private data class ProfileEvents(
    val isWorking: Boolean = false,
    val loggedOut: Boolean = false,
    val switchedTo: UserRole? = null,
    val error: String? = null,
)

/**
 * ViewModel del módulo Perfil (Mi perfil, Cambiar modo, Configuración).
 */
class ProfileViewModel(
    observeSession: ObserveSessionUseCase,
    observeDriverReservations: ObserveDriverReservationsUseCase,
    observeFavorites: ObserveFavoritesUseCase,
    observeMyGarages: ObserveMyGaragesUseCase,
    private val switchRoleUseCase: SwitchRoleUseCase,
    private val logoutUseCase: LogoutUseCase,
    private val preferences: AppPreferences,
) : ViewModel() {

    constructor(u: UseCases, preferences: AppPreferences) : this(
        u.observeSession, u.observeDriverReservations, u.observeFavorites, u.observeMyGarages,
        u.switchRole, u.logout, preferences,
    )

    private val events = MutableStateFlow(ProfileEvents())

    val state: StateFlow<ProfileUiState> = combine(
        observeSession(),
        observeDriverReservations(),
        observeFavorites(),
        combine(observeMyGarages(), preferences.darkTheme) { g, d -> g.size to d },
        events,
    ) { session, res, fav, (garageCount, dark), ev ->
        ProfileUiState(
            user = session?.user,
            driverReservations = res,
            favoritesCount = fav.size,
            garagesCount = garageCount,
            darkTheme = dark,
            isWorking = ev.isWorking,
            loggedOut = ev.loggedOut,
            switchedTo = ev.switchedTo,
            error = ev.error,
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ProfileUiState(user = observeSession.current()?.user))

    fun setDarkTheme(enabled: Boolean) = preferences.setDarkTheme(enabled)

    fun switchRole(role: UserRole) {
        events.update { it.copy(isWorking = true, error = null) }
        viewModelScope.launch {
            when (val r = switchRoleUseCase(role)) {
                is AppResult.Success -> events.update { it.copy(isWorking = false, switchedTo = r.data.role) }
                is AppResult.Failure -> events.update { it.copy(isWorking = false, error = r.error.message) }
            }
        }
    }

    fun logout() {
        events.update { it.copy(isWorking = true) }
        viewModelScope.launch {
            logoutUseCase()
            events.update { it.copy(isWorking = false, loggedOut = true) }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Editar perfil
// ---------------------------------------------------------------------------------------------

data class EditProfileUiState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val errors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
)

class EditProfileViewModel(
    observeSession: ObserveSessionUseCase,
    private val updateProfile: UpdateProfileUseCase,
) : ViewModel() {
    private val user = observeSession.current()?.user
    private val _state = MutableStateFlow(
        EditProfileUiState(fullName = user?.fullName.orEmpty(), email = user?.email.orEmpty(), phone = user?.phone.orEmpty())
    )
    val state: StateFlow<EditProfileUiState> = _state.asStateFlow()

    fun onName(v: String) = _state.update { it.copy(fullName = v, errors = it.errors - Field.NAME, saved = false) }
    fun onEmail(v: String) = _state.update { it.copy(email = v, errors = it.errors - Field.EMAIL, saved = false) }
    fun onPhone(v: String) = _state.update { it.copy(phone = v.filter(Char::isDigit).take(9), errors = it.errors - Field.PHONE, saved = false) }

    fun save() {
        val s = _state.value
        val errors = updateProfile.validate(s.fullName, s.email, s.phone)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }; return
        }
        _state.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            when (val r = updateProfile(s.fullName, s.email, s.phone)) {
                is AppResult.Success -> _state.update { it.copy(isSaving = false, saved = true) }
                is AppResult.Failure -> _state.update { it.copy(isSaving = false, error = r.error.message) }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Mi vehículo
// ---------------------------------------------------------------------------------------------

data class VehicleUiState(
    val brand: String = "",
    val model: String = "",
    val plate: String = "",
    val color: String = "",
    val type: VehicleType = VehicleType.SEDAN,
    /** true si el usuario aún no tenía vehículo registrado. */
    val isNew: Boolean = true,
    val errors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
)

class VehicleViewModel(
    observeSession: ObserveSessionUseCase,
    private val updateVehicle: UpdateVehicleUseCase,
) : ViewModel() {
    private val vehicle = observeSession.current()?.user?.vehicle
    private val _state = MutableStateFlow(
        VehicleUiState(
            brand = vehicle?.brand.orEmpty(),
            model = vehicle?.model.orEmpty(),
            plate = vehicle?.plate.orEmpty(),
            color = vehicle?.color.orEmpty(),
            type = vehicle?.type ?: VehicleType.SEDAN,
            isNew = vehicle == null,
        )
    )
    val state: StateFlow<VehicleUiState> = _state.asStateFlow()

    fun onBrand(v: String) = _state.update { it.copy(brand = v, errors = it.errors - Field.BRAND, saved = false) }
    fun onModel(v: String) = _state.update { it.copy(model = v, errors = it.errors - Field.MODEL, saved = false) }
    fun onPlate(v: String) = _state.update { it.copy(plate = v.uppercase().take(8), errors = it.errors - Field.PLATE, saved = false) }
    fun onColor(v: String) = _state.update { it.copy(color = v, errors = it.errors - Field.COLOR, saved = false) }
    fun onType(t: VehicleType) = _state.update { it.copy(type = t, saved = false) }

    fun save() {
        val s = _state.value
        val errors = updateVehicle.validate(s.brand, s.model, s.plate, s.color)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }; return
        }
        _state.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            when (val r = updateVehicle(s.brand, s.model, s.plate, s.color, s.type)) {
                is AppResult.Success -> _state.update {
                    it.copy(isSaving = false, saved = true, isNew = false, plate = r.data.vehicle?.plate ?: it.plate)
                }
                is AppResult.Failure -> _state.update { it.copy(isSaving = false, error = r.error.message) }
            }
        }
    }
}
