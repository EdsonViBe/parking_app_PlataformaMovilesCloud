package com.RomeroVictor.myapplication1.presentation.util

import com.RomeroVictor.myapplication1.core.common.AppResult

/** Estado genérico de carga para pantallas de detalle. */
sealed interface LoadState<out T> {
    data object Loading : LoadState<Nothing>
    data class Error(val message: String) : LoadState<Nothing>
    data class Ready<T>(val data: T) : LoadState<T>
}

fun <T> AppResult<T>.toLoadState(): LoadState<T> = when (this) {
    is AppResult.Success -> LoadState.Ready(data)
    is AppResult.Failure -> LoadState.Error(error.message)
}

val <T> LoadState<T>.dataOrNull: T? get() = (this as? LoadState.Ready)?.data
