package com.RomeroVictor.myapplication1.di

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.ViewModelProvider.AndroidViewModelFactory.Companion.APPLICATION_KEY
import androidx.lifecycle.createSavedStateHandle
import androidx.lifecycle.viewmodel.initializer
import androidx.lifecycle.viewmodel.viewModelFactory
import com.RomeroVictor.myapplication1.ParkingApp

/**
 * Crea un factory de ViewModel con acceso al [AppContainer] y al [SavedStateHandle]
 * (donde Navigation deja los argumentos de la ruta).
 *
 * Uso: viewModel(factory = appViewModelFactory { container, handle -> MiViewModel(container.repo) })
 * Si luego migran a Hilt, solo cambia este archivo y las llamadas a viewModel().
 */
inline fun <reified VM : ViewModel> appViewModelFactory(
    crossinline create: (container: AppContainer, handle: SavedStateHandle) -> VM,
): ViewModelProvider.Factory = viewModelFactory {
    initializer {
        val app = this[APPLICATION_KEY] as ParkingApp
        create(app.container, createSavedStateHandle())
    }
}
