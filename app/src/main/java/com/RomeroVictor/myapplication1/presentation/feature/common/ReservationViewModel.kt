package com.RomeroVictor.myapplication1.presentation.feature.common

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.usecase.ApproveReservationUseCase
import com.RomeroVictor.myapplication1.domain.usecase.CancelReservationUseCase
import com.RomeroVictor.myapplication1.domain.usecase.GetReservationUseCase
import com.RomeroVictor.myapplication1.domain.usecase.RejectReservationUseCase
import com.RomeroVictor.myapplication1.domain.usecase.UseCases
import com.RomeroVictor.myapplication1.presentation.util.LoadState
import com.RomeroVictor.myapplication1.presentation.util.toLoadState
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class ReservationUiState(
    val reservation: LoadState<Reservation> = LoadState.Loading,
    val isSubmitting: Boolean = false,
    /** Última acción completada con éxito (para mostrar feedback / navegar). */
    val completedAction: ReservationAction? = null,
    val error: String? = null,
)

enum class ReservationAction { CANCELLED, APPROVED, REJECTED }

/**
 * ViewModel compartido por todas las pantallas que muestran/gestionan UNA reserva
 * (conductor: registrada, detalle, cancelar; propietario: detalle recibido, gestionar solicitud).
 * Lee el argumento de ruta "reservationId".
 */
class ReservationViewModel(
    handle: SavedStateHandle,
    private val getReservation: GetReservationUseCase,
    private val cancelReservation: CancelReservationUseCase,
    private val approveReservation: ApproveReservationUseCase,
    private val rejectReservation: RejectReservationUseCase,
) : ViewModel() {

    constructor(handle: SavedStateHandle, useCases: UseCases) : this(
        handle,
        useCases.getReservation,
        useCases.cancelReservation,
        useCases.approveReservation,
        useCases.rejectReservation,
    )

    private val reservationId: String = checkNotNull(handle["reservationId"])

    private val _state = MutableStateFlow(ReservationUiState())
    val state: StateFlow<ReservationUiState> = _state.asStateFlow()

    init { load() }

    fun load() {
        if (_state.value.reservation !is LoadState.Ready) _state.update { it.copy(reservation = LoadState.Loading) }
        viewModelScope.launch {
            val result = getReservation(reservationId)
            _state.update { it.copy(reservation = result.toLoadState()) }
        }
    }

    fun cancel(reason: String?) = runAction(ReservationAction.CANCELLED) { cancelReservation(reservationId, reason) }

    fun approve() = runAction(ReservationAction.APPROVED) { approveReservation(reservationId) }

    fun reject() = runAction(ReservationAction.REJECTED) { rejectReservation(reservationId) }

    private fun runAction(action: ReservationAction, block: suspend () -> AppResult<Reservation>) {
        if (_state.value.isSubmitting) return
        _state.update { it.copy(isSubmitting = true, error = null) }
        viewModelScope.launch {
            when (val r = block()) {
                is AppResult.Success -> _state.update {
                    it.copy(isSubmitting = false, reservation = LoadState.Ready(r.data), completedAction = action)
                }
                is AppResult.Failure -> _state.update { it.copy(isSubmitting = false, error = r.error.message) }
            }
        }
    }
}
