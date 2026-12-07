package com.RomeroVictor.myapplication1.presentation.feature.driver

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AllInclusive
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.ExpandMore
import androidx.compose.material.icons.filled.Key
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.Mic
import androidx.compose.material.icons.filled.Nightlight
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Roofing
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SearchOff
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material.icons.filled.WbTwilight
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.InputChip
import androidx.compose.material3.InputChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.District
import com.RomeroVictor.myapplication1.domain.model.PriceRange
import com.RomeroVictor.myapplication1.domain.model.SearchFilters
import com.RomeroVictor.myapplication1.domain.model.TimeSlot
import com.RomeroVictor.myapplication1.domain.model.VehicleType
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.AppTopBar
import com.RomeroVictor.myapplication1.presentation.components.EmptyState
import com.RomeroVictor.myapplication1.presentation.components.ErrorState
import com.RomeroVictor.myapplication1.presentation.components.HomeTopBar
import com.RomeroVictor.myapplication1.presentation.components.IconBadge
import com.RomeroVictor.myapplication1.presentation.components.LoadingState
import com.RomeroVictor.myapplication1.presentation.components.ParkingListCard
import com.RomeroVictor.myapplication1.presentation.components.PrimaryButton
import com.RomeroVictor.myapplication1.presentation.components.SelectableChip
import com.RomeroVictor.myapplication1.presentation.components.SelectableTile
import com.RomeroVictor.myapplication1.presentation.components.StatusPill
import com.RomeroVictor.myapplication1.presentation.components.Tone
import com.RomeroVictor.myapplication1.presentation.components.TonalButton
import com.RomeroVictor.myapplication1.presentation.components.icon
import com.RomeroVictor.myapplication1.presentation.util.Fmt
import com.RomeroVictor.myapplication1.presentation.util.LoadState
import kotlinx.coroutines.launch

// =============================================================================================
// 2. Buscar Cocheras (pestaña)
// =============================================================================================

@Composable
fun SearchScreen(
    onOpenParking: (String) -> Unit,
    onOpenFilters: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val vm: SearchViewModel = viewModel(factory = appViewModelFactory { c, _ -> SearchViewModel(c.useCases.searchParkings, c.useCases.observeFavorites, c.useCases.toggleFavorite, c.searchFilterStore) })
    val state by vm.state.collectAsState()
    val filters = state.filters
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = { HomeTopBar(title = "Buscar", eyebrow = "Lima, PE", onAvatarClick = onOpenProfile) },
        snackbarHost = { SnackbarHost(snackbar) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onOpenFilters,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Tune, null) },
                text = {
                    Text("Filtrar resultados" + if (filters.activeCount > 0) " (${filters.activeCount})" else "")
                },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                OutlinedTextField(
                    value = filters.query,
                    onValueChange = vm::onQueryChange,
                    modifier = Modifier.fillMaxWidth(),
                    placeholder = { Text("Buscar por ubicación o distrito...") },
                    leadingIcon = { Icon(Icons.Filled.Search, null) },
                    trailingIcon = {
                        Row {
                            IconButton(onClick = { scope.launch { snackbar.showSnackbar("Búsqueda por voz próximamente") } }) {
                                Icon(Icons.Filled.Mic, "Búsqueda por voz")
                            }
                            IconButton(onClick = onOpenFilters) {
                                BadgedBox(badge = { if (filters.activeCount > 0) Badge { Text("${filters.activeCount}") } }) {
                                    Icon(Icons.Filled.Tune, "Filtros de búsqueda", tint = MaterialTheme.colorScheme.primary)
                                }
                            }
                        }
                    },
                    singleLine = true,
                    shape = CircleShape,
                    colors = OutlinedTextFieldDefaults.colors(
                        unfocusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        focusedContainerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
                        unfocusedBorderColor = MaterialTheme.colorScheme.outlineVariant,
                    ),
                )
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { SelectableChip("Todos", filters.districts.isEmpty(), onClick = { vm.selectSingleDistrict(null) }) }
                    items(District.entries.toList()) { d ->
                        SelectableChip(
                            d.label,
                            filters.districts.size == 1 && d in filters.districts,
                            onClick = { vm.selectSingleDistrict(d) },
                        )
                    }
                }
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("Cocheras libres", style = MaterialTheme.typography.titleMedium)
                    Spacer(Modifier.width(8.dp))
                    val count = (state.results as? LoadState.Ready)?.data?.size
                    if (count != null) StatusPill("$count", tone = Tone.Primary, dot = false)
                    Spacer(Modifier.weight(1f))
                    Row(
                        Modifier.clip(CircleShape).clickable(onClick = vm::toggleSort).padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.SwapVert, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(filters.sort.label, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                        Icon(Icons.Filled.ExpandMore, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                    }
                }
            }
            parkingResults(
                state = state,
                onOpenParking = onOpenParking,
                onToggleFavorite = vm::toggleFavorite,
                onRetry = vm::retry,
                onClear = vm::clearAll,
                primaryCta = false,
            )
        }
    }
}

private fun androidx.compose.foundation.lazy.LazyListScope.parkingResults(
    state: SearchUiState,
    onOpenParking: (String) -> Unit,
    onToggleFavorite: (String) -> Unit,
    onRetry: () -> Unit,
    onClear: () -> Unit,
    primaryCta: Boolean,
) {
    when (val r = state.results) {
        LoadState.Loading -> item { LoadingState(Modifier.height(240.dp)) }
        is LoadState.Error -> item { ErrorState(r.message, onRetry = onRetry, modifier = Modifier.height(280.dp)) }
        is LoadState.Ready -> {
            if (r.data.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Filled.SearchOff,
                        "No encontramos cocheras",
                        "Ajusta los filtros o prueba con otro distrito de Lima.",
                        actionText = "Limpiar filtros",
                        onAction = onClear,
                    )
                }
            }
            items(r.data, key = { it.id }) { parking ->
                ParkingListCard(
                    parking = parking,
                    isFavorite = parking.id in state.favorites,
                    onClick = { onOpenParking(parking.id) },
                    onToggleFavorite = { onToggleFavorite(parking.id) },
                    primaryCta = primaryCta,
                )
            }
        }
    }
}

// =============================================================================================
// 3. Resultados de Búsqueda
// =============================================================================================

@Composable
fun SearchResultsScreen(
    onBack: () -> Unit,
    onOpenParking: (String) -> Unit,
    onOpenFilters: () -> Unit,
) {
    val vm: SearchViewModel = viewModel(factory = appViewModelFactory { c, _ -> SearchViewModel(c.useCases.searchParkings, c.useCases.observeFavorites, c.useCases.toggleFavorite, c.searchFilterStore) })
    val state by vm.state.collectAsState()
    val f = state.filters
    val count = (state.results as? LoadState.Ready)?.data?.size
    val title = when {
        f.districts.size == 1 -> "Resultados en ${f.districts.first().label}"
        f.query.isNotBlank() -> "Resultados para \"${f.query}\""
        else -> "Resultados en Lima"
    }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            AppTopBar(title = title, onBack = onBack) {
                IconButton(onClick = onOpenFilters) {
                    BadgedBox(badge = { if (f.activeCount > 0) Badge() }) { Icon(Icons.Filled.Tune, "Modificar filtros") }
                }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Text(
                    if (count == null) "Buscando cocheras..." else "$count cocheras seguras encontradas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (f.activeCount > 0 || f.query.isNotBlank()) {
                item {
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (f.query.isNotBlank()) item { RemovableChip("\"${f.query}\"") { vm.onQueryChange("") } }
                        items(f.districts.toList()) { d -> RemovableChip(d.label) { vm.removeDistrict(d) } }
                        if (f.vehicleTypes.isNotEmpty()) {
                            item { RemovableChip(f.vehicleTypes.joinToString(" y ") { it.label.substringBefore(" ") }, onRemove = vm::clearVehicles) }
                        }
                        if (f.maxPricePerHour < SearchFilters.MAX_PRICE) {
                            item { RemovableChip("Hasta ${Fmt.money(f.maxPricePerHour)}/h", onRemove = vm::clearPrice) }
                        }
                        item { TextButton(onClick = vm::clearAll) { Text("Limpiar filtros") } }
                    }
                }
            }
            parkingResults(
                state = state,
                onOpenParking = onOpenParking,
                onToggleFavorite = vm::toggleFavorite,
                onRetry = vm::retry,
                onClear = vm::clearAll,
                primaryCta = true,
            )
            item {
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Filled.Map)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("¿Prefieres ver el mapa?", style = MaterialTheme.typography.titleSmall)
                            Text("Explora espacios libres por cuadra", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TonalButton("Ver mapa", onClick = { scope.launch { snackbar.showSnackbar("El mapa estará disponible próximamente") } }, height = 36.dp)
                    }
                }
            }
        }
    }
}

@Composable
private fun RemovableChip(text: String, onRemove: () -> Unit) {
    InputChip(
        selected = true,
        onClick = onRemove,
        label = { Text(text) },
        trailingIcon = { Icon(Icons.Filled.Close, "Quitar", Modifier.size(16.dp)) },
        shape = CircleShape,
        colors = InputChipDefaults.inputChipColors(
            selectedContainerColor = MaterialTheme.colorScheme.secondaryContainer,
            selectedLabelColor = MaterialTheme.colorScheme.primary,
            selectedTrailingIconColor = MaterialTheme.colorScheme.primary,
        ),
        border = null,
    )
}

// =============================================================================================
// 4. Filtros de Búsqueda
// =============================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun FiltersScreen(onClose: () -> Unit, onApplied: () -> Unit) {
    val vm: FiltersViewModel = viewModel(factory = appViewModelFactory { c, _ -> FiltersViewModel(c.useCases.searchParkings, c.searchFilterStore) })
    val state by vm.state.collectAsState()
    val d = state.draft

    Scaffold(
        topBar = {
            AppTopBar(title = "Filtros de búsqueda", onBack = onClose) {
                TextButton(onClick = vm::reset) { Text("Restablecer") }
            }
        },
        bottomBar = {
            Row(
                Modifier
                    .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                    .navigationBarsPadding()
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                TextButton(onClick = vm::reset) { Text("Limpiar todo") }
                Spacer(Modifier.width(8.dp))
                PrimaryButton(
                    text = "Aplicar filtros" + (state.matchingCount?.let { " ($it)" } ?: ""),
                    onClick = { vm.apply(); onApplied() },
                    icon = Icons.Filled.Search,
                    modifier = Modifier.weight(1f),
                )
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Resumen
            AppCard(color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), border = false) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Tune, size = 40.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("${d.activeCount} filtros aplicados", style = MaterialTheme.typography.titleSmall)
                        Text(
                            state.matchingCount?.let { "Aproximadamente $it cocheras en Lima" } ?: "Calculando...",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    StatusPill("Lima Centro & Sur", tone = Tone.Primary, dot = false)
                }
            }

            FilterSection(Icons.Filled.LocationOn, "Distrito de Lima", "Filtra por zonas de alta demanda y estacionamientos verificados",
                trailing = if (d.districts.isEmpty()) null else "${d.districts.size} seleccionados") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    SelectableChip("Todos", d.districts.isEmpty(), onClick = { vm.edit { it.copy(districts = emptySet()) } })
                    District.entries.forEach { district ->
                        SelectableChip(district.label, district in d.districts, onClick = {
                            vm.edit { it.copy(districts = if (district in it.districts) it.districts - district else it.districts + district) }
                        })
                    }
                }
            }

            FilterSection(Icons.Filled.Payments, "Precio por hora (PEN)", null, trailing = "S/ 3.00 - S/ 12.00") {
                Row(
                    Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerLow).padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Text("Tope tarifario seleccionado:", style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text("Hasta ${Fmt.money(d.maxPricePerHour)} / hora", style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                }
                Slider(
                    value = d.maxPricePerHour.toFloat(),
                    onValueChange = { v -> vm.edit { it.copy(maxPricePerHour = (Math.round(v * 2) / 2.0)) } },
                    valueRange = SearchFilters.MIN_PRICE.toFloat()..SearchFilters.MAX_PRICE.toFloat(),
                    steps = 17,
                    colors = SliderDefaults.colors(thumbColor = MaterialTheme.colorScheme.primaryContainer, activeTrackColor = MaterialTheme.colorScheme.primaryContainer),
                )
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    listOf("S/ 3.00", "S/ 6.00", "S/ 9.00", "S/ 12.00").forEach {
                        Text(it, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Text("Sugerencias rápidas", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(6.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    PriceRange.entries.forEach { range ->
                        val selected = d.maxPricePerHour == range.maxPrice
                        Column(
                            Modifier
                                .weight(1f)
                                .clip(MaterialTheme.shapes.medium)
                                .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainer)
                                .clickable { vm.edit { it.copy(maxPricePerHour = range.maxPrice) } }
                                .padding(vertical = 10.dp),
                            horizontalAlignment = Alignment.CenterHorizontally,
                        ) {
                            Text(range.label, style = MaterialTheme.typography.labelLarge, color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface)
                            Text(range.hint, style = MaterialTheme.typography.labelSmall, color = if (selected) Color.White.copy(alpha = 0.8f) else MaterialTheme.colorScheme.secondary)
                        }
                    }
                }
            }

            FilterSection(Icons.Filled.DirectionsCar, "Tipo de vehículo admitido", "Asegura el gálibo y dimensiones exactas para tu unidad") {
                val types = VehicleType.entries
                types.chunked(2).forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.padding(bottom = 8.dp)) {
                        row.forEach { t ->
                            SelectableTile(t.label, t.icon, t in d.vehicleTypes, onClick = {
                                vm.edit { it.copy(vehicleTypes = if (t in it.vehicleTypes) it.vehicleTypes - t else it.vehicleTypes + t) }
                            }, modifier = Modifier.weight(1f))
                        }
                    }
                }
            }

            FilterSection(Icons.Filled.VerifiedUser, "Disponibilidad y características", "Servicios de seguridad e infraestructura garantizada") {
                AppCard(contentPadding = 8.dp) {
                    SwitchRow(Icons.Filled.CheckCircle, "Disponible en este momento", "Muestra solo espacios libres para ingreso inmediato", d.onlyAvailableNow) { v -> vm.edit { it.copy(onlyAvailableNow = v) } }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    SwitchRow(Icons.Filled.Roofing, "Cochera techada", "Protección contra radiación solar y lluvia ligera", d.onlyRoofed) { v -> vm.edit { it.copy(onlyRoofed = v) } }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    SwitchRow(Icons.Filled.Shield, "Seguridad / Vigilancia 24/7", "CCTV permanente y personal en garita de control", d.onlySecurity24h) { v -> vm.edit { it.copy(onlySecurity24h = v) } }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))
                    SwitchRow(Icons.Filled.Key, "Acceso sin llave / Portón remoto", "Apertura con código QR o Bluetooth en app", d.onlyRemoteAccess) { v -> vm.edit { it.copy(onlyRemoteAccess = v) } }
                }
            }

            FilterSection(Icons.Filled.Schedule, "Horario preferido", "Franja horaria para calcular disponibilidad estimada") {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    TimeSlot.entries.forEach { slot ->
                        val icon = when (slot) {
                            TimeSlot.ANY -> Icons.Filled.AllInclusive
                            TimeSlot.MORNING -> Icons.Filled.WbSunny
                            TimeSlot.AFTERNOON -> Icons.Filled.WbTwilight
                            TimeSlot.NIGHT -> Icons.Filled.Nightlight
                        }
                        SelectableChip(slot.label, d.timeSlot == slot, icon = icon, onClick = {
                            vm.edit { it.copy(timeSlot = slot, only24Hours = slot == TimeSlot.NIGHT) }
                        })
                    }
                }
            }
            Spacer(Modifier.height(8.dp))
        }
    }
}

@Composable
private fun FilterSection(
    icon: ImageVector,
    title: String,
    subtitle: String?,
    trailing: String? = null,
    content: @Composable () -> Unit,
) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            if (trailing != null) Text(trailing, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
        }
        if (subtitle != null) {
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
fun SwitchRow(icon: ImageVector, title: String, subtitle: String, checked: Boolean, onChange: (Boolean) -> Unit) {
    Row(
        Modifier.fillMaxWidth().clickable { onChange(!checked) }.padding(8.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, tone = if (checked) Tone.Primary else Tone.Neutral, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.width(8.dp))
        Switch(
            checked = checked,
            onCheckedChange = onChange,
            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
        )
    }
}
