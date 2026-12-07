package com.RomeroVictor.myapplication1

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.core.state.AppPreferences
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.usecase.ObserveUserRoleUseCase
import com.RomeroVictor.myapplication1.presentation.navigation.AppNavHost
import com.RomeroVictor.myapplication1.presentation.theme.Proyecto_finalTheme
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
/**
 * Actividad principal de Parking App.
 * Inicializa la interfaz y observa las preferencias
 * del tema y el rol del usuario.
 */
class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val appViewModel: AppViewModel = viewModel(
                factory = appViewModelFactory { c, _ -> AppViewModel(c.useCases.observeUserRole, c.preferences) }
            )
            val darkTheme by appViewModel.darkTheme.collectAsState()
            val role by appViewModel.role.collectAsState()
            Proyecto_finalTheme(darkTheme = darkTheme) {
                AppNavHost(role = role)
            }
        }
    }
}

/** Estado global: rol de la sesión (define la barra inferior) y tema. */
class AppViewModel(observeUserRole: ObserveUserRoleUseCase, preferences: AppPreferences) : ViewModel() {
    val role: StateFlow<UserRole?> = observeUserRole()
        .stateIn(viewModelScope, SharingStarted.Eagerly, observeUserRole.current())

    val darkTheme: StateFlow<Boolean> = preferences.darkTheme
}
