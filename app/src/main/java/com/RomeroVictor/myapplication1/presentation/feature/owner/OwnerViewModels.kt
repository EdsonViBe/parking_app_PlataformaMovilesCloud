package com.RomeroVictor.myapplication1.presentation.feature.owner

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.GarageDraft
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.ParkingStatus
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.usecase.ApproveReservationUseCase
import com.RomeroVictor.myapplication1.domain.usecase.DeleteGarageUseCase
import com.RomeroVictor.myapplication1.domain.usecase.GetGarageUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveMyGaragesUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveOwnerReservationsUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveSessionUseCase
import com.RomeroVictor.myapplication1.domain.usecase.PublishGarageUseCase
import com.RomeroVictor.myapplication1.domain.usecase.RejectReservationUseCase
import com.RomeroVictor.myapplication1.domain.usecase.SetGarageStatusUseCase
import com.RomeroVictor.myapplication1.domain.usecase.SwitchRoleUseCase
import com.RomeroVictor.myapplication1.domain.usecase.UpdateGarageUseCase
import com.RomeroVictor.myapplication1.domain.usecase.UseCases
import com.RomeroVictor.myapplication1.domain.usecase.ValidateGarageDraftUseCase
import com.RomeroVictor.myapplication1.presentation.util.LoadState
import com.RomeroVictor.myapplication1.presentation.util.toLoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate

private val activeNow = setOf(ReservationStatus.CONFIRMED, ReservationStatus.IN_PROGRESS, ReservationStatus.PENDING)

// =============================================================================================
// Dashboard del propietario
// =============================================================================================

data class OwnerDashboardUiState(
    val user: User? = null,
    val garages: List<Parking> = emptyList(),
    val reservations: List<Reservation> = emptyList(),
    val isLoading: Boolean = true,
    val switchedToDriver: Boolean = false,
) {
    val activeGarages: Int get() = garages.count { it.isActive }
    val todayReservations: Int get() = reservations.count { it.date == LocalDate.now() && it.status in activeNow }
    val totalSpots: Int get() = garages.sumOf { it.totalSpots }
    val recentActivity: List<Reservation> get() = reservations.filter { it.status.isActive }.take(3)
    fun todayCountFor(parkingId: String) = reservations.count { it.parkingId == parkingId && it.date == LocalDate.now() && it.status in activeNow }
}

class OwnerDashboardViewModel(
    observeSession: ObserveSessionUseCase,
    observeMyGarages: ObserveMyGaragesUseCase,
    observeOwnerReservations: ObserveOwnerReservationsUseCase,
    private val switchRole: SwitchRoleUseCase,
) : ViewModel() {
    constructor(u: UseCases) : this(u.observeSession, u.observeMyGarages, u.observeOwnerReservations, u.switchRole)

    private val switched = MutableStateFlow(false)

    val state: StateFlow<OwnerDashboardUiState> = combine(
        observeSession(), observeMyGarages(), observeOwnerReservations(), switched,
    ) { session, g, r, sw ->
        OwnerDashboardUiState(session?.user, g, r, isLoading = false, switchedToDriver = sw)
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OwnerDashboardUiState())

    fun switchToDriver() {
        viewModelScope.launch {
            if (switchRole(UserRole.DRIVER) is AppResult.Success) switched.value = true
        }
    }
}

// =============================================================================================
// Mis cocheras
// =============================================================================================

enum class GarageFilter(val label: String) { ALL("Todas"), ACTIVE("Activas"), PAUSED("Inactivas / Pausadas") }

data class MyGaragesUiState(
    val garages: List<Parking> = emptyList(),
    val filter: GarageFilter = GarageFilter.ALL,
    val isLoading: Boolean = true,
) {
    private fun GarageFilter.matches(p: Parking) = when (this) {
        GarageFilter.ALL -> true
        GarageFilter.ACTIVE -> p.isActive
        GarageFilter.PAUSED -> !p.isActive
    }
    val visible: List<Parking> get() = garages.filter { filter.matches(it) }
    fun count(f: GarageFilter) = garages.count { f.matches(it) }
    val totalSpots: Int get() = garages.sumOf { it.totalSpots }
    val occupancyPercent: Int
        get() = if (totalSpots == 0) 0 else (garages.sumOf { it.occupiedSpots } * 100 / totalSpots)
}

class MyGaragesViewModel(
    observeMyGarages: ObserveMyGaragesUseCase,
    private val setGarageStatus: SetGarageStatusUseCase,
) : ViewModel() {
    private val filter = MutableStateFlow(GarageFilter.ALL)

    val state: StateFlow<MyGaragesUiState> =
        combine(observeMyGarages(), filter) { g, f -> MyGaragesUiState(g, f, isLoading = false) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyGaragesUiState())

    fun setFilter(f: GarageFilter) { filter.value = f }

    fun reactivate(id: String) {
        viewModelScope.launch { setGarageStatus(id, ParkingStatus.ACTIVE) }
    }
}

// =============================================================================================
// Detalle de mi cochera + Confirmar eliminación (lee "garageId")
// =============================================================================================

data class GarageUiState(
    val garage: LoadState<Parking> = LoadState.Loading,
    val activeReservations: Int = 0,
    val isSubmitting: Boolean = false,
    val deleted: Boolean = false,
    val error: String? = null,
)

class GarageViewModel(
    handle: SavedStateHandle,
    observeMyGarages: ObserveMyGaragesUseCase,
    observeOwnerReservations: ObserveOwnerReservationsUseCase,
    private val setGarageStatus: SetGarageStatusUseCase,
    private val deleteGarage: DeleteGarageUseCase,
) : ViewModel() {
    constructor(handle: SavedStateHandle, u: UseCases) :
        this(handle, u.observeMyGarages, u.observeOwnerReservations, u.setGarageStatus, u.deleteGarage)

    private val garageId: String = checkNotNull(handle["garageId"])
    private val ui = MutableStateFlow(GarageUiState())

    val state: StateFlow<GarageUiState> =
        combine(observeMyGarages(), observeOwnerReservations(), ui) { list, res, u ->
            val g = list.firstOrNull { it.id == garageId }
            u.copy(
                garage = when {
                    g != null -> LoadState.Ready(g)
                    u.deleted -> u.garage
                    else -> LoadState.Error("La cochera no existe o fue eliminada")
                },
                activeReservations = res.count { it.parkingId == garageId && it.status.isActive },
            )
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), GarageUiState())

    fun togglePause() {
        val g = (state.value.garage as? LoadState.Ready)?.data ?: return
        viewModelScope.launch {
            setGarageStatus(g.id, if (g.isActive) ParkingStatus.PAUSED else ParkingStatus.ACTIVE)
        }
    }

    fun delete() {
        if (ui.value.isSubmitting) return
        ui.update { it.copy(isSubmitting = true, error = null, garage = state.value.garage) }
        viewModelScope.launch {
            when (val r = deleteGarage(garageId)) {
                is AppResult.Success -> ui.update { it.copy(isSubmitting = false, deleted = true) }
                is AppResult.Failure -> ui.update { it.copy(isSubmitting = false, error = r.error.message) }
            }
        }
    }
}

// =============================================================================================
// Publicar cochera (paso 1 y 2 comparten este ViewModel vía grafo anidado)
// =============================================================================================

data class PublishGarageUiState(
    val draft: GarageDraft = GarageDraft(),
    val errors: Map<String, String> = emptyMap(),
    val isPublishing: Boolean = false,
    val published: Parking? = null,
    val error: String? = null,
)

class PublishGarageViewModel(
    private val validate: ValidateGarageDraftUseCase,
    private val publishGarage: PublishGarageUseCase,
) : ViewModel() {
    private val _state = MutableStateFlow(PublishGarageUiState())
    val state: StateFlow<PublishGarageUiState> = _state.asStateFlow()

    fun edit(transform: (GarageDraft) -> GarageDraft) = _state.update { it.copy(draft = transform(it.draft), errors = emptyMap()) }

    /** Valida el paso 1; devuelve true si se puede continuar. */
    fun validateStep1(): Boolean {
        val errors = validate.basics(_state.value.draft)
        _state.update { it.copy(errors = errors) }
        return errors.isEmpty()
    }

    fun publish() {
        val errors = validate.full(_state.value.draft)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            return
        }
        _state.update { it.copy(isPublishing = true, error = null) }
        viewModelScope.launch {
            when (val r = publishGarage(_state.value.draft)) {
                is AppResult.Success -> _state.update { it.copy(isPublishing = false, published = r.data) }
                is AppResult.Failure -> _state.update { it.copy(isPublishing = false, error = r.error.message) }
            }
        }
    }
}

// =============================================================================================
// Editar cochera
// =============================================================================================

data class EditGarageUiState(
    val original: LoadState<Parking> = LoadState.Loading,
    val draft: GarageDraft = GarageDraft(),
    val status: ParkingStatus = ParkingStatus.ACTIVE,
    val errors: Map<String, String> = emptyMap(),
    val isSaving: Boolean = false,
    val saved: Boolean = false,
    val error: String? = null,
)

class EditGarageViewModel(
    handle: SavedStateHandle,
    getGarage: GetGarageUseCase,
    private val validate: ValidateGarageDraftUseCase,
    private val updateGarage: UpdateGarageUseCase,
) : ViewModel() {
    private val garageId: String = checkNotNull(handle["garageId"])
    private val _state = MutableStateFlow(EditGarageUiState())
    val state: StateFlow<EditGarageUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            val r = getGarage(garageId)
            _state.update {
                if (r is AppResult.Success) it.copy(original = LoadState.Ready(r.data), draft = GarageDraft.from(r.data), status = r.data.status)
                else it.copy(original = r.toLoadState())
            }
        }
    }

    fun edit(transform: (GarageDraft) -> GarageDraft) = _state.update { it.copy(draft = transform(it.draft), errors = emptyMap(), saved = false) }
    fun setStatus(status: ParkingStatus) = _state.update { it.copy(status = status, saved = false) }
    fun consumeSaved() = _state.update { it.copy(saved = false, error = null) }

    fun save() {
        val errors = validate.basics(_state.value.draft)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            return
        }
        _state.update { it.copy(isSaving = true, error = null) }
        viewModelScope.launch {
            when (val r = updateGarage(garageId, _state.value.draft, _state.value.status)) {
                is AppResult.Success -> _state.update { it.copy(isSaving = false, saved = true, original = LoadState.Ready(r.data)) }
                is AppResult.Failure -> _state.update { it.copy(isSaving = false, error = r.error.message) }
            }
        }
    }
}

// =============================================================================================
// Reservas recibidas / pendientes
// =============================================================================================

enum class OwnerReservationFilter(val label: String) {
    ALL("Todas"), PENDING("Pendientes"), CONFIRMED("Confirmadas"), IN_PROGRESS("En curso");

    fun matches(s: ReservationStatus) = when (this) {
        ALL -> s.isActive
        PENDING -> s == ReservationStatus.PENDING
        CONFIRMED -> s == ReservationStatus.CONFIRMED
        IN_PROGRESS -> s == ReservationStatus.IN_PROGRESS
    }
}

data class OwnerReservationsUiState(
    val all: List<Reservation> = emptyList(),
    val filter: OwnerReservationFilter = OwnerReservationFilter.ALL,
    val isLoading: Boolean = true,
) {
    val visible get() = all.filter { filter.matches(it.status) }
    fun count(f: OwnerReservationFilter) = all.count { f.matches(it.status) }
    val historyCount get() = all.count { !it.status.isActive }
    val pending get() = all.filter { it.status == ReservationStatus.PENDING }
}

class OwnerReservationsViewModel(
    observeOwnerReservations: ObserveOwnerReservationsUseCase,
    private val approveReservation: ApproveReservationUseCase,
    private val rejectReservation: RejectReservationUseCase,
) : ViewModel() {
    constructor(u: UseCases) : this(u.observeOwnerReservations, u.approveReservation, u.rejectReservation)

    private val filter = MutableStateFlow(OwnerReservationFilter.ALL)
    private val feedback = MutableStateFlow<String?>(null)

    val state: StateFlow<OwnerReservationsUiState> =
        combine(observeOwnerReservations(), filter) { list, f ->
            OwnerReservationsUiState(list, f, isLoading = false)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), OwnerReservationsUiState())

    /** Mensaje de resultado para Snackbar (aprobaciones rápidas en "Reservas pendientes"). */
    val message: StateFlow<String?> = feedback.asStateFlow()

    fun setFilter(f: OwnerReservationFilter) { filter.value = f }
    fun consumeMessage() { feedback.value = null }

    fun quickDecision(reservation: Reservation, approve: Boolean) {
        viewModelScope.launch {
            val r = if (approve) approveReservation(reservation.id) else rejectReservation(reservation.id)
            feedback.value = when (r) {
                is AppResult.Success -> if (approve) "Reserva ${reservation.code} aprobada" else "Reserva ${reservation.code} rechazada"
                is AppResult.Failure -> r.error.message
            }
        }
    }
}

// =============================================================================================
// Historial + Resumen de actividad
// =============================================================================================

enum class Period(val label: String) { THIS_MONTH("Este mes"), LAST_MONTH("Mes anterior"), ALL("Todo el historial") }

enum class HistoryStatusFilter(val label: String) {
    ALL("Todas"), FINISHED("Finalizadas"), CANCELLED("Canceladas"), REJECTED("Rechazadas");

    fun matches(s: ReservationStatus) = when (this) {
        ALL -> !s.isActive
        FINISHED -> s == ReservationStatus.FINISHED
        CANCELLED -> s == ReservationStatus.CANCELLED
        REJECTED -> s == ReservationStatus.REJECTED
    }
}

data class HistoryUiState(
    val reservations: List<Reservation> = emptyList(),
    val garages: List<Parking> = emptyList(),
    val period: Period = Period.ALL,
    val garageId: String? = null,
    val status: HistoryStatusFilter = HistoryStatusFilter.ALL,
    val isLoading: Boolean = true,
) {
    private fun inPeriod(r: Reservation): Boolean {
        val now = LocalDate.now()
        return when (period) {
            Period.THIS_MONTH -> r.date.year == now.year && r.date.month == now.month
            Period.LAST_MONTH -> now.minusMonths(1).let { r.date.year == it.year && r.date.month == it.month }
            Period.ALL -> true
        }
    }
    private val base get() = reservations.filter { inPeriod(it) && (garageId == null || it.parkingId == garageId) }
    val visible get() = base.filter { status.matches(it.status) }.sortedByDescending { it.date }
    fun count(f: HistoryStatusFilter) = base.count { f.matches(it.status) }
    val totalHistory get() = reservations.count { !it.status.isActive }

    // ---- Métricas para "Resumen de actividad" ----
    val periodReservations get() = reservations.filter { inPeriod(it) }
    val metricTotal get() = periodReservations.size
    val metricPending get() = periodReservations.count { it.status == ReservationStatus.PENDING }
    val metricActive get() = periodReservations.count { it.status == ReservationStatus.CONFIRMED || it.status == ReservationStatus.IN_PROGRESS }
    val metricCancelled get() = periodReservations.count { it.status == ReservationStatus.CANCELLED || it.status == ReservationStatus.REJECTED }
    val distribution: List<Pair<Parking, Int>>
        get() = garages.map { g -> g to periodReservations.count { it.parkingId == g.id } }.sortedByDescending { it.second }
}

class HistoryViewModel(
    observeOwnerReservations: ObserveOwnerReservationsUseCase,
    observeMyGarages: ObserveMyGaragesUseCase,
) : ViewModel() {
    private val filters = MutableStateFlow(Triple(Period.ALL, null as String?, HistoryStatusFilter.ALL))

    val state: StateFlow<HistoryUiState> =
        combine(observeOwnerReservations(), observeMyGarages(), filters) { r, g, (p, gid, s) ->
            HistoryUiState(r, g, p, gid, s, isLoading = false)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), HistoryUiState())

    fun setPeriod(p: Period) = filters.update { it.copy(first = p) }
    fun setGarage(id: String?) = filters.update { it.copy(second = id) }
    fun setStatus(s: HistoryStatusFilter) = filters.update { it.copy(third = s) }
}
