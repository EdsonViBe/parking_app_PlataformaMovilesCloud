package com.RomeroVictor.myapplication1.presentation.feature.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.AddBusiness
import androidx.compose.material.icons.filled.Analytics
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Build
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudDone
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.DoneAll
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventNote
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PendingActions
import androidx.compose.material.icons.filled.PlayCircle
import androidx.compose.material.icons.filled.Sensors
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.AppTopBar
import com.RomeroVictor.myapplication1.presentation.components.EmptyState
import com.RomeroVictor.myapplication1.presentation.components.HomeTopBar
import com.RomeroVictor.myapplication1.presentation.components.IconBadge
import com.RomeroVictor.myapplication1.presentation.components.ImageBadge
import com.RomeroVictor.myapplication1.presentation.components.InfoBanner
import com.RomeroVictor.myapplication1.presentation.components.InitialsAvatar
import com.RomeroVictor.myapplication1.presentation.components.LoadingState
import com.RomeroVictor.myapplication1.presentation.components.ParkingImage
import com.RomeroVictor.myapplication1.presentation.components.ReservationStatusPill
import com.RomeroVictor.myapplication1.presentation.components.SectionHeader
import com.RomeroVictor.myapplication1.presentation.components.SelectableChip
import com.RomeroVictor.myapplication1.presentation.components.StatusPill
import com.RomeroVictor.myapplication1.presentation.components.Tone
import com.RomeroVictor.myapplication1.presentation.components.colors
import com.RomeroVictor.myapplication1.presentation.theme.Success
import com.RomeroVictor.myapplication1.presentation.util.Fmt

// =============================================================================================
// 1. Dashboard del Propietario
// =============================================================================================

@Composable
fun OwnerDashboardScreen(
    onOpenGarage: (String) -> Unit,
    onPublish: () -> Unit,
    onSeeAllGarages: () -> Unit,
    onOpenReservation: (String) -> Unit,
    onOpenSummary: () -> Unit,
    onOpenProfile: () -> Unit,
    onSwitchedToDriver: () -> Unit,
) {
    val vm: OwnerDashboardViewModel = viewModel(
        factory = appViewModelFactory { c, _ -> OwnerDashboardViewModel(c.useCases) }
    )
    val state by vm.state.collectAsState()
    LaunchedEffect(state.switchedToDriver) { if (state.switchedToDriver) onSwitchedToDriver() }

    Scaffold(
        topBar = { HomeTopBar(title = "Inicio", eyebrow = "PROPIETARIO", eyebrowIsLocation = false, onAvatarClick = onOpenProfile) },
    ) { padding ->
        if (state.isLoading) {
            LoadingState(Modifier.padding(padding)); return@Scaffold
        }
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(state.user?.initials ?: "P", size = 52.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("¡Hola, ${state.user?.firstName ?: ""}!", style = MaterialTheme.typography.headlineSmall)
                        StatusPill("Propietario verificado", tone = Tone.Primary, icon = Icons.Filled.Verified)
                    }
                    FilledTonalButton(onClick = vm::switchToDriver, shape = CircleShape) {
                        Icon(Icons.Filled.SwapHoriz, null, Modifier.size(18.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("Conductor")
                    }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(Icons.Filled.Garage, "Registradas", "${state.garages.size}", "Cocheras totales", Modifier.weight(1f), onClick = onSeeAllGarages)
                        MetricCard(Icons.Filled.Sensors, "En vivo", "${state.activeGarages}", "Disponibles ahora", Modifier.weight(1f), tone = Tone.Success, onClick = onSeeAllGarages)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(Icons.Filled.CalendarToday, "HOY", "${state.todayReservations}", "Reservas del día", Modifier.weight(1f), onClick = onOpenSummary)
                        MetricCard(Icons.Filled.LocalParking, "Capacidad", "${state.totalSpots}", "Plazas vehiculares", Modifier.weight(1f), onClick = onOpenSummary)
                    }
                }
            }
            item {
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.inverseSurface, MaterialTheme.colorScheme.primary)))
                        .padding(20.dp),
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.AddBusiness, null, tint = MaterialTheme.colorScheme.inversePrimary, modifier = Modifier.size(16.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Expande tu espacio", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.inversePrimary)
                            }
                            Text("¿Tienes un nuevo espacio disponible?", style = MaterialTheme.typography.titleMedium, color = Color.White)
                            Text("Monetiza tu cochera en San Isidro o Miraflores.", style = MaterialTheme.typography.bodySmall, color = Color.White.copy(alpha = 0.8f))
                        }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalButton(onClick = onPublish, shape = MaterialTheme.shapes.medium) {
                            Icon(Icons.Filled.Add, null, Modifier.size(18.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Publicar")
                        }
                    }
                }
            }
            item {
                SectionHeader("Mis cocheras", icon = Icons.Filled.Apartment, actionText = "Ver todas (${state.garages.size})", onAction = onSeeAllGarages)
            }
            if (state.garages.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Filled.Warehouse,
                        "Aún no tienes cocheras",
                        "Publica tu primer espacio y empieza a recibir reservas de conductores verificados.",
                        actionText = "Publicar cochera",
                        onAction = onPublish,
                    )
                }
            }
            items(state.garages.take(3), key = { it.id }) { g ->
                DashboardGarageRow(g, state.todayCountFor(g.id), onClick = { onOpenGarage(g.id) })
            }
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    SectionHeader("Actividad de reservas", icon = Icons.Filled.History, modifier = Modifier.weight(1f))
                    StatusPill("Tiempo real", tone = Tone.Success)
                }
            }
            if (state.recentActivity.isEmpty()) {
                item { InfoBanner("Sin reservas activas por ahora.", tone = Tone.Neutral) }
            }
            items(state.recentActivity, key = { "act-" + it.id }) { r ->
                AppCard(onClick = { onOpenReservation(r.id) }, contentPadding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Filled.DirectionsCar, size = 40.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text(r.vehicle.displayName, style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.width(6.dp))
                                Text(r.vehicle.plate, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                            }
                            Text(
                                "${r.parkingName.removePrefix("Cochera ").removePrefix("Privada ")} • ${r.spotLabel ?: Fmt.relativeDate(r.date)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Fmt.time(r.startTime), style = MaterialTheme.typography.labelMedium)
                            Spacer(Modifier.height(2.dp))
                            ReservationStatusPill(
                                r.status,
                                text = when (r.status) {
                                    ReservationStatus.IN_PROGRESS -> "En cochera"
                                    ReservationStatus.CONFIRMED -> "Programada"
                                    else -> "Pendiente"
                                },
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun MetricCard(
    icon: ImageVector,
    tag: String,
    value: String,
    caption: String,
    modifier: Modifier = Modifier,
    tone: Tone = Tone.Primary,
    onClick: (() -> Unit)? = null,
) {
    AppCard(modifier = modifier, onClick = onClick, contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, tone = tone, size = 36.dp)
            Spacer(Modifier.weight(1f))
            Text(tag.uppercase(), style = MaterialTheme.typography.labelSmall, color = tone.colors().content)
        }
        Spacer(Modifier.height(10.dp))
        Text(value, style = MaterialTheme.typography.headlineLarge)
        Text(caption, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
    }
}

@Composable
private fun DashboardGarageRow(g: Parking, todayCount: Int, onClick: () -> Unit) {
    AppCard(onClick = onClick, contentPadding = 12.dp) {
        Row {
            ParkingImage(g.coverImage, Modifier.size(76.dp).clip(RoundedCornerShape(12.dp))) {
                ImageBadge(
                    if (g.isActive) "Activa" else "Pausa",
                    dotColor = if (g.isActive) Success else MaterialTheme.colorScheme.outline,
                    modifier = Modifier.align(Alignment.BottomCenter).padding(4.dp),
                )
            }
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Row {
                    Text(g.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                    Text("${Fmt.money(g.pricePerHour)}/h", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                    Text("${g.district.label}, Lima", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(6.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (g.isActive) {
                        Icon(Icons.Filled.HowToReg, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("$todayCount en curso hoy", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                        Text(
                            "${g.availableSpots} ${if (g.availableSpots == 1) "plaza libre" else "plazas libres"}",
                            style = MaterialTheme.typography.labelMedium,
                            color = Success,
                        )
                    } else {
                        Icon(Icons.Filled.Build, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                        Spacer(Modifier.width(4.dp))
                        Text("En pausa / mantenimiento", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                        Text("0 libres", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                    }
                }
            }
        }
    }
}

// =============================================================================================
// 2. Mis Cocheras
// =============================================================================================

@Composable
fun MyGaragesScreen(
    onOpenGarage: (String) -> Unit,
    onEditGarage: (String) -> Unit,
    onDeleteGarage: (String) -> Unit,
    onPublish: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val vm: MyGaragesViewModel = viewModel(factory = appViewModelFactory { c, _ -> MyGaragesViewModel(c.useCases.observeMyGarages, c.useCases.setGarageStatus) })
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = { HomeTopBar(title = "Mis Cocheras", eyebrow = "PROPIETARIO", eyebrowIsLocation = false, onAvatarClick = onOpenProfile) },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = onPublish,
                containerColor = MaterialTheme.colorScheme.primaryContainer,
                contentColor = Color.White,
                icon = { Icon(Icons.Filled.Add, null) },
                text = { Text("Nueva cochera") },
            )
        },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 96.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Column {
                    Text("Mis Cocheras Registradas", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "${state.garages.size} cocheras bajo tu administración en Lima",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(GarageFilter.entries.toList()) { f ->
                        SelectableChip("${f.label} (${state.count(f)})", state.filter == f, onClick = { vm.setFilter(f) })
                    }
                }
            }
            item {
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    MiniStat(Icons.Filled.LocalParking, "Espacios Totales", "${state.totalSpots} plazas", Modifier.weight(1f))
                    MiniStat(Icons.Filled.Analytics, "Ocupación Hoy", "${state.occupancyPercent}%", Modifier.weight(1f))
                }
            }
            if (state.isLoading) item { LoadingState(Modifier.height(200.dp)) }
            else if (state.visible.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Filled.Warehouse,
                        "No hay cocheras en este estado",
                        "Cambia el filtro superior para ver las demás cocheras registradas.",
                        actionText = if (state.garages.isEmpty()) "Publicar cochera" else "Ver todas las cocheras",
                        onAction = { if (state.garages.isEmpty()) onPublish() else vm.setFilter(GarageFilter.ALL) },
                    )
                }
            }
            items(state.visible, key = { it.id }) { g ->
                GarageCard(
                    g,
                    onOpen = { onOpenGarage(g.id) },
                    onEdit = { onEditGarage(g.id) },
                    onDelete = { onDeleteGarage(g.id) },
                    onReactivate = { vm.reactivate(g.id) },
                )
            }
        }
    }
}

@Composable
private fun MiniStat(icon: ImageVector, label: String, value: String, modifier: Modifier) {
    AppCard(modifier = modifier, contentPadding = 12.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column {
                Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(value, style = MaterialTheme.typography.titleMedium)
            }
        }
    }
}

@Composable
private fun GarageCard(g: Parking, onOpen: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit, onReactivate: () -> Unit) {
    AppCard(onClick = onOpen, contentPadding = 0.dp) {
        ParkingImage(g.coverImage, Modifier.fillMaxWidth().height(130.dp)) {
            ImageBadge(
                if (g.isActive) "Activa • Visible para conductores" else "En pausa • No visible",
                dotColor = if (g.isActive) Success else MaterialTheme.colorScheme.outline,
                modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
            )
            ImageBadge("${Fmt.money(g.pricePerHour)} / hora", dark = true, modifier = Modifier.align(Alignment.BottomEnd).padding(12.dp))
        }
        Column(Modifier.padding(16.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(g.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                if (g.isActive) StatusPill("${g.rating}", tone = Tone.Warning, icon = Icons.Filled.Star)
                else StatusPill("Pausada", tone = Tone.Neutral, icon = Icons.Filled.PauseCircle)
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                Text("${g.address}, ${g.district.label}, Lima", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(12.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.DirectionsCar, null, tint = MaterialTheme.colorScheme.secondary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(4.dp))
                Text("Capacidad de planta", style = MaterialTheme.typography.labelMedium, modifier = Modifier.weight(1f))
                Text("${g.totalSpots} espacios (${g.occupiedSpots} ocupados)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Spacer(Modifier.height(6.dp))
            LinearProgressIndicator(
                progress = { if (g.isActive) g.occupancyRatio else 0f },
                modifier = Modifier.fillMaxWidth().height(6.dp).clip(CircleShape),
                color = if (g.occupancyRatio > 0.75f) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.primaryContainer,
                trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                drawStopIndicator = {},
            )
            Spacer(Modifier.height(6.dp))
            Row {
                Text(
                    if (g.isActive) "${g.availableSpots} plazas disponibles ahora" else "Pausado temporalmente por el propietario",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    when {
                        !g.isActive -> "Reactivar pronto"
                        g.occupancyRatio > 0.75f -> "Alta demanda"
                        else -> "Generando ingresos"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                )
            }
            Spacer(Modifier.height(8.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (g.isActive) {
                    TextButton(onClick = onOpen) {
                        Icon(Icons.Filled.Visibility, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Ver detalles")
                    }
                } else {
                    TextButton(onClick = onReactivate) {
                        Icon(Icons.Filled.PlayCircle, null, Modifier.size(18.dp)); Spacer(Modifier.width(6.dp)); Text("Reactivar cochera")
                    }
                }
                Spacer(Modifier.weight(1f))
                IconButton(onClick = onEdit) { Icon(Icons.Filled.Edit, "Editar ${g.name}", tint = MaterialTheme.colorScheme.primary) }
                IconButton(onClick = onDelete) { Icon(Icons.Filled.Delete, "Eliminar ${g.name}", tint = MaterialTheme.colorScheme.error) }
            }
        }
    }
}

// =============================================================================================
// 6. Resumen de Actividad
// =============================================================================================

@Composable
fun ActivitySummaryScreen(onBack: () -> Unit, onOpenReservation: (String) -> Unit, onSeeHistory: () -> Unit) {
    val vm: HistoryViewModel = viewModel(factory = appViewModelFactory { c, _ -> HistoryViewModel(c.useCases.observeOwnerReservations, c.useCases.observeMyGarages) })
    val state by vm.state.collectAsState()

    Scaffold(topBar = { AppTopBar("Resumen de Actividad", onBack) }) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            item {
                Column {
                    StatusPill("Panel Propietario", tone = Tone.Primary, icon = Icons.Filled.Analytics)
                    Spacer(Modifier.height(8.dp))
                    Text("Resumen de Actividad", style = MaterialTheme.typography.headlineSmall)
                    Text(
                        "Métricas operativas basadas en las reservas registradas en tus espacios",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Period.entries.toList()) { p -> SelectableChip(p.label, state.period == p, onClick = { vm.setPeriod(p) }) }
                }
            }
            item {
                Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(Icons.Filled.EventNote, "Total", "${state.metricTotal}", "Reservas totales", Modifier.weight(1f))
                        MetricCard(Icons.Filled.HourglassTop, "Requiere acción", "${state.metricPending}", "Pendientes por revisar", Modifier.weight(1f), tone = Tone.Warning)
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        MetricCard(Icons.Filled.CheckCircle, "En curso / OK", "${state.metricActive}", "Activas", Modifier.weight(1f), tone = Tone.Success)
                        val rate = if (state.metricTotal == 0) 0.0 else state.metricCancelled * 100.0 / state.metricTotal
                        MetricCard(Icons.Filled.Cancel, "Canceladas", "${state.metricCancelled}", String.format(java.util.Locale.US, "%.1f%% de tasa", rate), Modifier.weight(1f), tone = Tone.Error)
                    }
                }
            }
            item {
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        SectionHeader("Distribución por cochera", icon = Icons.Filled.Garage, modifier = Modifier.weight(1f))
                        Text("${state.garages.count { it.isActive }} activas", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    val total = state.distribution.sumOf { it.second }.coerceAtLeast(1)
                    state.distribution.forEachIndexed { i, (g, count) ->
                        Spacer(Modifier.height(12.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(g.name, style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f), maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text("$count", style = MaterialTheme.typography.titleSmall)
                            Text("  (${count * 100 / total}%)", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Spacer(Modifier.height(4.dp))
                        LinearProgressIndicator(
                            progress = { count.toFloat() / total },
                            modifier = Modifier.fillMaxWidth().height(8.dp).clip(CircleShape),
                            color = listOf(MaterialTheme.colorScheme.primaryContainer, MaterialTheme.colorScheme.tertiary, MaterialTheme.colorScheme.secondary)[i % 3],
                            trackColor = MaterialTheme.colorScheme.surfaceContainerHigh,
                            drawStopIndicator = {},
                        )
                        Row {
                            Text(g.district.label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline, modifier = Modifier.weight(1f))
                            if (i == 0 && count > 0) Text("Mayor demanda", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            item { SectionHeader("Actividad reciente", icon = Icons.Filled.History, actionText = "Ver todas", onAction = onSeeHistory) }
            val recent = state.periodReservations.sortedByDescending { it.createdAt }.take(4)
            items(recent, key = { "tl-" + it.id }) { r ->
                Row(Modifier.fillMaxWidth().clickable { onOpenReservation(r.id) }) {
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        IconBadge(
                            when (r.status) {
                                ReservationStatus.PENDING -> Icons.Filled.PendingActions
                                ReservationStatus.CONFIRMED, ReservationStatus.IN_PROGRESS -> Icons.Filled.TaskAlt
                                else -> Icons.Filled.DoneAll
                            },
                            circle = true,
                            size = 36.dp,
                        )
                        Box(Modifier.width(2.dp).height(40.dp).background(MaterialTheme.colorScheme.outlineVariant))
                    }
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f).fillMaxHeight()) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(Fmt.timeAgo(r.createdAt), style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            ReservationStatusPill(r.status)
                        }
                        Text(
                            when (r.status) {
                                ReservationStatus.PENDING -> "Solicitud recibida de ${r.driverName}"
                                ReservationStatus.CONFIRMED -> "Reserva confirmada para ${r.driverName}"
                                ReservationStatus.IN_PROGRESS -> "${r.driverName} ingresó a la cochera"
                                ReservationStatus.FINISHED -> "Reserva finalizada con éxito"
                                ReservationStatus.CANCELLED -> "${r.driverName} canceló su reserva"
                                ReservationStatus.REJECTED -> "Solicitud de ${r.driverName} rechazada"
                            },
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            "${r.parkingName.removePrefix("Cochera ").removePrefix("Privada ")} • ${Fmt.duration(r.durationMinutes)} reservadas",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CloudDone, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Métricas sincronizadas con el registro de reservas del backend", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }
}
