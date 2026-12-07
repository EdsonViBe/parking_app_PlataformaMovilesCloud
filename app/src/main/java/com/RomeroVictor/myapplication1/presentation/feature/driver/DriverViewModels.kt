package com.RomeroVictor.myapplication1.presentation.feature.driver

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.core.state.SearchFilterStore
import com.RomeroVictor.myapplication1.domain.model.CreateReservationRequest
import com.RomeroVictor.myapplication1.domain.model.District
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.model.SearchFilters
import com.RomeroVictor.myapplication1.domain.model.SortOption
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.domain.usecase.CreateReservationUseCase
import com.RomeroVictor.myapplication1.domain.usecase.GetFeaturedParkingsUseCase
import com.RomeroVictor.myapplication1.domain.usecase.GetParkingDetailUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveDriverReservationsUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveFavoritesUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveSessionUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ReservationRules
import com.RomeroVictor.myapplication1.domain.usecase.SearchParkingsUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ToggleFavoriteUseCase
import com.RomeroVictor.myapplication1.presentation.util.LoadState
import com.RomeroVictor.myapplication1.presentation.util.dataOrNull
import com.RomeroVictor.myapplication1.presentation.util.toLoadState
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.LocalTime

// =============================================================================================
// Inicio del conductor
// =============================================================================================

data class DriverHomeUiState(
    val user: User? = null,
    val selectedDistrict: District? = null,
    val parkings: LoadState<List<Parking>> = LoadState.Loading,
)

class DriverHomeViewModel(
    observeSession: ObserveSessionUseCase,
    private val getFeatured: GetFeaturedParkingsUseCase,
    private val searchParkings: SearchParkingsUseCase,
    private val filterStore: SearchFilterStore,
) : ViewModel() {
    private val _state = MutableStateFlow(DriverHomeUiState(user = observeSession.current()?.user))
    val state: StateFlow<DriverHomeUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { observeSession().collect { s -> _state.update { it.copy(user = s?.user) } } }
        load()
    }

    fun selectDistrict(district: District?) {
        _state.update { it.copy(selectedDistrict = district) }
        load()
    }

    fun load() {
        _state.update { it.copy(parkings = LoadState.Loading) }
        viewModelScope.launch {
            val district = _state.value.selectedDistrict
            val result = if (district == null) getFeatured()
            else searchParkings(SearchFilters(districts = setOf(district)))
            _state.update { it.copy(parkings = result.toLoadState()) }
        }
    }

    /** Prepara filtros compartidos antes de navegar a Resultados (accesos rápidos / buscador). */
    fun prepareSearch(transform: (SearchFilters) -> SearchFilters) = filterStore.set(transform(SearchFilters()))
}

// =============================================================================================
// Buscar cocheras + Resultados (comparten ViewModel y filtros)
// =============================================================================================

data class SearchUiState(
    val filters: SearchFilters = SearchFilters(),
    val results: LoadState<List<Parking>> = LoadState.Loading,
    val favorites: Set<String> = emptySet(),
)

class SearchViewModel(
    private val searchParkings: SearchParkingsUseCase,
    observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
    private val filterStore: SearchFilterStore,
) : ViewModel() {
    private val results = MutableStateFlow<LoadState<List<Parking>>>(LoadState.Loading)

    val state: StateFlow<SearchUiState> =
        combine(filterStore.filters, results, observeFavorites()) { f, r, fav -> SearchUiState(f, r, fav) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), SearchUiState())

    init {
        viewModelScope.launch {
            filterStore.filters.collectLatest { filters ->
                results.value = LoadState.Loading
                delay(250) // debounce del texto de búsqueda
                results.value = searchParkings(filters).toLoadState()
            }
        }
    }

    fun onQueryChange(query: String) = filterStore.update { it.copy(query = query) }

    fun selectSingleDistrict(district: District?) =
        filterStore.update { it.copy(districts = district?.let { d -> setOf(d) } ?: emptySet()) }

    fun removeDistrict(district: District) = filterStore.update { it.copy(districts = it.districts - district) }
    fun clearVehicles() = filterStore.update { it.copy(vehicleTypes = emptySet()) }
    fun clearPrice() = filterStore.update { it.copy(maxPricePerHour = SearchFilters.MAX_PRICE) }
    fun clearAll() = filterStore.update { SearchFilters(query = it.query) }

    fun toggleSort() = filterStore.update {
        it.copy(sort = if (it.sort == SortOption.DISTANCE) SortOption.PRICE else SortOption.DISTANCE)
    }

    fun toggleFavorite(id: String) {
        viewModelScope.launch { toggleFavoriteUseCase(id) }
    }

    fun retry() {
        viewModelScope.launch {
            results.value = LoadState.Loading
            results.value = searchParkings(filterStore.filters.value).toLoadState()
        }
    }
}

// =============================================================================================
// Filtros de búsqueda (trabaja sobre un borrador hasta "Aplicar")
// =============================================================================================

data class FiltersUiState(
    val draft: SearchFilters = SearchFilters(),
    val matchingCount: Int? = null,
)

class FiltersViewModel(
    private val searchParkings: SearchParkingsUseCase,
    private val filterStore: SearchFilterStore,
) : ViewModel() {
    private val _state = MutableStateFlow(FiltersUiState(draft = filterStore.filters.value))
    val state: StateFlow<FiltersUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch {
            _state.map { it.draft }.collectLatest { draft ->
                delay(200)
                val count = (searchParkings(draft) as? AppResult.Success)?.data?.size
                _state.update { it.copy(matchingCount = count) }
            }
        }
    }

    fun edit(transform: (SearchFilters) -> SearchFilters) = _state.update { it.copy(draft = transform(it.draft)) }
    fun reset() = _state.update { it.copy(draft = SearchFilters(query = it.draft.query)) }
    fun apply() = filterStore.set(_state.value.draft)
}

// =============================================================================================
// Detalle de cochera + Galería (lee "parkingId")
// =============================================================================================

data class ParkingDetailUiState(
    val parking: LoadState<Parking> = LoadState.Loading,
    val isFavorite: Boolean = false,
)

class ParkingDetailViewModel(
    handle: SavedStateHandle,
    private val getParkingDetail: GetParkingDetailUseCase,
    observeFavorites: ObserveFavoritesUseCase,
    private val toggleFavoriteUseCase: ToggleFavoriteUseCase,
) : ViewModel() {
    private val parkingId: String = checkNotNull(handle["parkingId"])
    private val parking = MutableStateFlow<LoadState<Parking>>(LoadState.Loading)

    val state: StateFlow<ParkingDetailUiState> =
        combine(parking, observeFavorites()) { p, fav -> ParkingDetailUiState(p, parkingId in fav) }
            .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ParkingDetailUiState())

    init { load() }

    fun load() {
        parking.value = LoadState.Loading
        viewModelScope.launch { parking.value = getParkingDetail(parkingId).toLoadState() }
    }

    fun toggleFavorite() {
        viewModelScope.launch { toggleFavoriteUseCase(parkingId) }
    }
}

// =============================================================================================
// Crear reserva (fecha + horario)
// =============================================================================================

data class CreateReservationUiState(
    val parking: LoadState<Parking> = LoadState.Loading,
    val user: User? = null,
    val date: LocalDate = LocalDate.now(),
    val start: LocalTime = LocalTime.of(8, 30),
    val end: LocalTime = LocalTime.of(12, 30),
) {
    val durationMinutes: Long get() = ReservationRules.durationMinutes(start, end)
    /** Mensaje de la regla de negocio que se incumple, o null si se puede continuar. */
    val validationMessage: String? get() = ReservationRules.validate(parking.dataOrNull, date, start, end)
    val estimatedTotal: Double get() = ReservationRules.estimatedTotal(start, end, parking.dataOrNull?.pricePerHour ?: 0.0)
}

class CreateReservationViewModel(
    handle: SavedStateHandle,
    private val getParkingDetail: GetParkingDetailUseCase,
    observeSession: ObserveSessionUseCase,
) : ViewModel() {
    private val parkingId: String = checkNotNull(handle["parkingId"])
    private val _state = MutableStateFlow(CreateReservationUiState(user = observeSession.current()?.user))
    val state: StateFlow<CreateReservationUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { _state.update { it.copy(parking = getParkingDetail(parkingId).toLoadState()) } }
    }

    fun setDate(date: LocalDate) = _state.update { it.copy(date = date) }
    fun setStart(time: LocalTime) = _state.update { it.copy(start = time) }
    fun setEnd(time: LocalTime) = _state.update { it.copy(end = time) }
}

// =============================================================================================
// Confirmar reserva (paso 2) -> CreateReservationUseCase -> POST /reservations
// =============================================================================================

data class ConfirmReservationUiState(
    val parking: LoadState<Parking> = LoadState.Loading,
    val user: User? = null,
    val request: CreateReservationRequest,
    val isSubmitting: Boolean = false,
    val created: Reservation? = null,
    val error: String? = null,
) {
    val durationMinutes: Long get() = ReservationRules.durationMinutes(request.startTime, request.endTime)
}

class ConfirmReservationViewModel(
    handle: SavedStateHandle,
    private val getParkingDetail: GetParkingDetailUseCase,
    private val createReservation: CreateReservationUseCase,
    observeSession: ObserveSessionUseCase,
) : ViewModel() {
    private val request = CreateReservationRequest(
        parkingId = checkNotNull(handle["parkingId"]),
        date = LocalDate.ofEpochDay(checkNotNull(handle.get<Long>("epochDay"))),
        startTime = LocalTime.ofSecondOfDay(checkNotNull(handle.get<Int>("startMinute")) * 60L),
        endTime = LocalTime.ofSecondOfDay(checkNotNull(handle.get<Int>("endMinute")) * 60L),
    )
    private val _state = MutableStateFlow(ConfirmReservationUiState(user = observeSession.current()?.user, request = request))
    val state: StateFlow<ConfirmReservationUiState> = _state.asStateFlow()

    init {
        viewModelScope.launch { _state.update { it.copy(parking = getParkingDetail(request.parkingId).toLoadState()) } }
    }

    fun confirm() {
        if (_state.value.isSubmitting) return
        _state.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            when (val r = createReservation(request, _state.value.parking.dataOrNull)) {
                is AppResult.Success -> _state.update { it.copy(isSubmitting = false, created = r.data) }
                is AppResult.Failure -> _state.update { it.copy(isSubmitting = false, error = r.error.message) }
            }
        }
    }

    fun dismissError() = _state.update { it.copy(error = null) }
}

// =============================================================================================
// Mis reservas
// =============================================================================================

enum class DriverReservationFilter(val label: String) {
    ALL("Todas"), ACTIVE("Activas / Pendientes"), FINISHED("Finalizadas"), CANCELLED("Canceladas");

    fun matches(status: ReservationStatus): Boolean = when (this) {
        ALL -> true
        ACTIVE -> status.isActive
        FINISHED -> status == ReservationStatus.FINISHED
        CANCELLED -> status == ReservationStatus.CANCELLED || status == ReservationStatus.REJECTED
    }
}

data class MyReservationsUiState(
    val all: List<Reservation> = emptyList(),
    val filter: DriverReservationFilter = DriverReservationFilter.ACTIVE,
    val isLoading: Boolean = true,
) {
    val visible: List<Reservation> get() = all.filter { filter.matches(it.status) }
    fun count(f: DriverReservationFilter) = all.count { f.matches(it.status) }
    val nextActive: Reservation?
        get() = all.filter { it.status.isActive }.minByOrNull { it.date.toEpochDay() * 1440 + it.startTime.toSecondOfDay() / 60 }
}

class MyReservationsViewModel(observeDriverReservations: ObserveDriverReservationsUseCase) : ViewModel() {
    private val filter = MutableStateFlow(DriverReservationFilter.ACTIVE)

    val state: StateFlow<MyReservationsUiState> =
        combine(observeDriverReservations(), filter) { list, f ->
            MyReservationsUiState(all = list, filter = f, isLoading = false)
        }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), MyReservationsUiState())

    fun setFilter(f: DriverReservationFilter) { filter.value = f }
}
