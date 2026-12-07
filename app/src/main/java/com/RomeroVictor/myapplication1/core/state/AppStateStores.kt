package com.RomeroVictor.myapplication1.core.state

import com.RomeroVictor.myapplication1.domain.model.SearchFilters
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

/**
 * Filtros de búsqueda compartidos entre Inicio, Buscar, Filtros y Resultados.
 * Vive en el AppContainer para sobrevivir a la navegación entre pantallas.
 */
class SearchFilterStore {
    private val _filters = MutableStateFlow(SearchFilters())
    val filters: StateFlow<SearchFilters> = _filters.asStateFlow()

    fun update(transform: (SearchFilters) -> SearchFilters) = _filters.update(transform)
    fun set(filters: SearchFilters) { _filters.value = filters }
    fun reset() { _filters.value = SearchFilters() }
}

/** Preferencias de la app. TODO: persistir con DataStore. */
class AppPreferences {
    private val _darkTheme = MutableStateFlow(false)
    val darkTheme: StateFlow<Boolean> = _darkTheme.asStateFlow()

    fun setDarkTheme(enabled: Boolean) { _darkTheme.value = enabled }
    
    fun toggleDarkTheme() {
    _darkTheme.update { !it }
}
}
