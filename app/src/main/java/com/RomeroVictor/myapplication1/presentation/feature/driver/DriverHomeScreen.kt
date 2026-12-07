package com.RomeroVictor.myapplication1.presentation.feature.driver

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Bolt
import androidx.compose.material.icons.filled.ElectricCar
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.District
import com.RomeroVictor.myapplication1.domain.model.SortOption
import com.RomeroVictor.myapplication1.presentation.components.EmptyState
import com.RomeroVictor.myapplication1.presentation.components.ErrorState
import com.RomeroVictor.myapplication1.presentation.components.Eyebrow
import com.RomeroVictor.myapplication1.presentation.components.FeaturedParkingCard
import com.RomeroVictor.myapplication1.presentation.components.HomeTopBar
import com.RomeroVictor.myapplication1.presentation.components.LoadingState
import com.RomeroVictor.myapplication1.presentation.components.SectionHeader
import com.RomeroVictor.myapplication1.presentation.components.SelectableChip
import com.RomeroVictor.myapplication1.presentation.components.StatusPill
import com.RomeroVictor.myapplication1.presentation.components.Tone
import com.RomeroVictor.myapplication1.presentation.util.LoadState
import kotlinx.coroutines.launch

/** Distritos mostrados como chips rápidos en Inicio. */
private val homeDistricts = listOf(District.MIRAFLORES, District.SAN_ISIDRO, District.SURCO, District.SAN_BORJA, District.BARRANCO)

// =============================================================================================
// 1. Inicio del Conductor
// =============================================================================================

@Composable
fun DriverHomeScreen(
    onOpenParking: (String) -> Unit,
    onOpenResults: () -> Unit,
    onOpenFilters: () -> Unit,
    onOpenSearchTab: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val vm: DriverHomeViewModel = viewModel(
        factory = appViewModelFactory { c, _ -> DriverHomeViewModel(c.useCases.observeSession, c.useCases.getFeaturedParkings, c.useCases.searchParkings, c.searchFilterStore) }
    )
    val state by vm.state.collectAsState()
    var query by rememberSaveable { mutableStateOf("") }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { HomeTopBar(title = "Inicio", eyebrow = "Lima, PE", onAvatarClick = onOpenProfile) },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            modifier = Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Bienvenida
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)))
                        .padding(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Eyebrow("Conductor verificado", color = Color.White.copy(alpha = 0.85f))
                            Text(
                                "¡Hola, ${state.user?.firstName ?: "conductor"}!",
                                style = MaterialTheme.typography.headlineMedium,
                                color = Color.White,
                            )
                        }
                        state.user?.vehicle?.let { v ->
                            Row(
                                Modifier
                                    .clip(CircleShape)
                                    .background(Color.White.copy(alpha = 0.18f))
                                    .padding(horizontal = 12.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Icon(Icons.Filled.ElectricCar, null, tint = Color.White, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(6.dp))
                                Text(v.plate, style = MaterialTheme.typography.labelLarge, color = Color.White)
                            }
                        }
                    }
                }
            }
            // Buscador
            item {
                OutlinedTextField(
                    value = query,
                    onValueChange = { query = it },
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar por distrito, avenida o referencia...") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        IconButton(onClick = onOpenFilters) { Icon(Icons.Filled.Tune, "Filtro avanzado", tint = MaterialTheme.colorScheme.primary) }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
                    keyboardActions = KeyboardActions(onSearch = {
                        vm.prepareSearch { it.copy(query = query) }
                        onOpenResults()
                    }),
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )
            }
            // Chips de distrito
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item {
                        SelectableChip("Todos", state.selectedDistrict == null, onClick = { vm.selectDistrict(null) })
                    }
                    items(homeDistricts) { d ->
                        SelectableChip(d.label, state.selectedDistrict == d, onClick = { vm.selectDistrict(d) })
                    }
                }
            }
            // Accesos rápidos
            item {
                Column {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Accesos rápidos", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusPill("Prioritarios", tone = Tone.Primary, icon = Icons.Filled.Bolt)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        QuickAccess(Icons.Filled.NearMe, "Cercanas", Modifier.weight(1f)) {
                            vm.prepareSearch { it.copy(sort = SortOption.DISTANCE, onlyAvailableNow = true) }; onOpenResults()
                        }
                        QuickAccess(Icons.Filled.Schedule, "Por horas", Modifier.weight(1f)) {
                            vm.prepareSearch { it.copy(sort = SortOption.PRICE) }; onOpenResults()
                        }
                        QuickAccess(Icons.Filled.Garage, "Techadas", Modifier.weight(1f)) {
                            vm.prepareSearch { it.copy(onlyRoofed = true) }; onOpenResults()
                        }
                        QuickAccess(Icons.Filled.Timer, "24 Horas", Modifier.weight(1f)) {
                            vm.prepareSearch { it.copy(only24Hours = true) }; onOpenResults()
                        }
                    }
                }
            }
            item {
                SectionHeader(
                    title = if (state.selectedDistrict == null) "Espacios destacados en Lima" else "Cocheras en ${state.selectedDistrict!!.label}",
                    subtitle = "Disponibilidad en tiempo real",
                    actionText = "Ver todo",
                    onAction = onOpenSearchTab,
                )
            }
            when (val p = state.parkings) {
                LoadState.Loading -> item { LoadingState(Modifier.height(200.dp)) }
                is LoadState.Error -> item { ErrorState(p.message, onRetry = vm::load, modifier = Modifier.height(260.dp)) }
                is LoadState.Ready -> {
                    if (p.data.isEmpty()) {
                        item {
                            EmptyState(Icons.Filled.SearchOff, "Sin cocheras disponibles", "Prueba con otro distrito o revisa los filtros.")
                        }
                    }
                    items(p.data, key = { it.id }) { parking ->
                        FeaturedParkingCard(parking, onClick = { onOpenParking(parking.id) })
                    }
                }
            }
            // Mapa
            item {
                Row(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.large)
                        .background(MaterialTheme.colorScheme.inverseSurface)
                        .clickable { scope.launch { snackbar.showSnackbar("El mapa interactivo estará disponible próximamente") } }
                        .padding(20.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Column(Modifier.weight(1f)) {
                        Eyebrow("Modo radar", color = MaterialTheme.colorScheme.inversePrimary)
                        Text("Explorar cocheras en el mapa", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.inverseOnSurface)
                        Text("Ubica disponibilidad inmediata en tu ruta", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.inverseOnSurface.copy(alpha = 0.8f))
                    }
                    Box(
                        Modifier.size(48.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.Map, null, tint = Color.White) }
                }
            }
        }
    }
}

@Composable
private fun QuickAccess(icon: ImageVector, label: String, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Box(
            Modifier.size(44.dp).clip(CircleShape).background(MaterialTheme.colorScheme.secondaryContainer),
            contentAlignment = Alignment.Center,
        ) { Icon(icon, null, tint = MaterialTheme.colorScheme.primary) }
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelMedium)
    }
}
