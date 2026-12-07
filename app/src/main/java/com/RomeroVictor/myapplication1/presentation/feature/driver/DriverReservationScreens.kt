package com.RomeroVictor.myapplication1.presentation.feature.driver

import androidx.compose.foundation.background
import androidx.compose.foundation.border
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.HelpOutline
import androidx.compose.material.icons.filled.Bookmark
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Flag
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Lightbulb
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.RadioButton
import androidx.compose.material3.RadioButtonDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.CancelReason
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.AppDivider
import com.RomeroVictor.myapplication1.presentation.components.AppTopBar
import com.RomeroVictor.myapplication1.presentation.components.BrandLogo
import com.RomeroVictor.myapplication1.presentation.components.DangerButton
import com.RomeroVictor.myapplication1.presentation.components.EmptyState
import com.RomeroVictor.myapplication1.presentation.components.ErrorState
import com.RomeroVictor.myapplication1.presentation.components.IconBadge
import com.RomeroVictor.myapplication1.presentation.components.InfoBanner
import com.RomeroVictor.myapplication1.presentation.components.KeyValueRow
import com.RomeroVictor.myapplication1.presentation.components.LoadingState
import com.RomeroVictor.myapplication1.presentation.components.ParkingImage
import com.RomeroVictor.myapplication1.presentation.components.PlateBadge
import com.RomeroVictor.myapplication1.presentation.components.PrimaryButton
import com.RomeroVictor.myapplication1.presentation.components.ReservationStatusPill
import com.RomeroVictor.myapplication1.presentation.components.SecondaryButton
import com.RomeroVictor.myapplication1.presentation.components.SelectableChip
import com.RomeroVictor.myapplication1.presentation.components.StatusPill
import com.RomeroVictor.myapplication1.presentation.components.Tone
import com.RomeroVictor.myapplication1.presentation.components.TonalButton
import com.RomeroVictor.myapplication1.presentation.components.label
import com.RomeroVictor.myapplication1.presentation.feature.common.ReservationAction
import com.RomeroVictor.myapplication1.presentation.feature.common.ReservationViewModel
import com.RomeroVictor.myapplication1.presentation.util.Fmt
import com.RomeroVictor.myapplication1.presentation.util.LoadState
import kotlinx.coroutines.launch
import java.time.LocalDateTime

// =============================================================================================
// 4. Mis Reservas (pestaña)
// =============================================================================================

@Composable
fun MyReservationsScreen(
    onOpenReservation: (String) -> Unit,
    onSearch: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val vm: MyReservationsViewModel = viewModel(factory = appViewModelFactory { c, _ -> MyReservationsViewModel(c.useCases.observeDriverReservations) })
    val state by vm.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    Scaffold(
        topBar = {
            AppTopBar("Mis Reservas") {
                IconButton(onClick = onSearch) { Icon(Icons.Filled.Search, "Buscar cochera") }
                IconButton(onClick = onOpenProfile) { BrandLogo(size = 28.dp) }
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            state.nextActive?.let { next ->
                item {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.large)
                            .background(MaterialTheme.colorScheme.primaryContainer)
                            .clickable { onOpenReservation(next.id) }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Box(
                            Modifier.size(40.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Filled.DirectionsCar, null, tint = Color.White) }
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Próximo ingreso", style = MaterialTheme.typography.labelMedium, color = Color.White.copy(alpha = 0.85f))
                            Text(
                                "${next.parkingName.removePrefix("Cochera ").removePrefix("Privada ")} ${untilLabel(next)}",
                                style = MaterialTheme.typography.titleSmall,
                                color = Color.White,
                            )
                        }
                        Icon(Icons.Filled.Schedule, null, tint = Color.White)
                    }
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(DriverReservationFilter.entries.toList()) { f ->
                        SelectableChip("${f.label} (${state.count(f)})", state.filter == f, onClick = { vm.setFilter(f) })
                    }
                }
            }
            if (state.isLoading) {
                item { LoadingState(Modifier.height(200.dp)) }
            } else if (state.visible.isEmpty()) {
                item {
                    EmptyState(
                        Icons.Filled.EventBusy,
                        "Sin reservas en este estado",
                        "Revisa otras categorías o programa un nuevo estacionamiento.",
                        actionText = "Buscar cochera",
                        onAction = onSearch,
                    )
                }
            } else {
                items(state.visible, key = { it.id }) { r -> DriverReservationCard(r, onClick = { onOpenReservation(r.id) }) }
            }
            item {
                AppCard(color = MaterialTheme.colorScheme.surfaceContainerLow, border = false) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.SupportAgent, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("¿Necesitas asistencia en tu llegada?", style = MaterialTheme.typography.titleSmall)
                            Text("Soporte 24/7 disponible para reclamos o cambios de horario.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        IconButton(onClick = { scope.launch { snackbar.showSnackbar("Centro de ayuda: soporte@parking.pe") } }) {
                            Icon(Icons.AutoMirrored.Filled.HelpOutline, "Abrir centro de ayuda")
                        }
                    }
                }
            }
        }
    }
}

private fun untilLabel(r: Reservation): String {
    val start = LocalDateTime.of(r.date, r.startTime)
    val minutes = java.time.Duration.between(LocalDateTime.now(), start).toMinutes()
    return when {
        r.status == ReservationStatus.IN_PROGRESS -> "• en curso"
        minutes in 0..59 -> "en $minutes min"
        minutes in 60..(24 * 60) -> "en ${minutes / 60} h"
        minutes < 0 -> "• ${Fmt.relativeDate(r.date)}"
        else -> "• ${Fmt.relativeDate(r.date)}"
    }
}

@Composable
private fun DriverReservationCard(r: Reservation, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ReservationStatusPill(r.status)
            Spacer(Modifier.weight(1f))
            Text(r.code, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
        }
        Spacer(Modifier.height(12.dp))
        Row {
            ParkingImage(r.parkingImageUrl, Modifier.size(64.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(r.parkingName, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                    Text("${r.district.label}, Lima", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.CalendarToday, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(2.dp))
                    Text(
                        "${Fmt.relativeDate(r.date)} • ${Fmt.timeRange(r)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                    )
                }
            }
        }
        AppDivider()
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(Modifier.weight(1f)) {
                Text(
                    when (r.status) {
                        ReservationStatus.PENDING -> "Monto estimado"
                        ReservationStatus.FINISHED -> "Pagado"
                        ReservationStatus.CANCELLED, ReservationStatus.REJECTED -> "Sin cargo"
                        else -> "Tarifa fijada"
                    },
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Text(Fmt.money(r.estimatedTotal), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
            }
            TonalButton("Ver detalle", onClick = onClick, trailingIcon = Icons.AutoMirrored.Filled.ArrowForward, height = 40.dp)
        }
    }
}

// =============================================================================================
// 5. Detalle de Reserva (conductor)
// =============================================================================================

@Composable
fun ReservationDetailScreen(
    onBack: () -> Unit,
    onCancel: () -> Unit,
    onOpenMap: (parkingId: String) -> Unit,
) {
    val vm: ReservationViewModel = viewModel(factory = appViewModelFactory { c, h -> ReservationViewModel(h, c.useCases) })
    val state by vm.state.collectAsState()
    val clipboard = LocalClipboardManager.current
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    // Refresca al volver de "Cancelar reserva"
    LaunchedEffect(Unit) { vm.load() }

    Scaffold(topBar = { AppTopBar("Detalle de Reserva", onBack) }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        when (val s = state.reservation) {
            LoadState.Loading -> LoadingState(Modifier.padding(padding))
            is LoadState.Error -> ErrorState(s.message, vm::load, Modifier.padding(padding))
            is LoadState.Ready -> {
                val r = s.data
                Column(
                    Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            ReservationStatusPill(r.status, text = "Estado: ${r.status.label}")
                            Spacer(Modifier.weight(1f))
                            Text(Fmt.timeAgo(r.createdAt), style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Identificador único", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(r.code, style = MaterialTheme.typography.titleLarge)
                            }
                            IconButton(onClick = {
                                clipboard.setText(AnnotatedString(r.code))
                                scope.launch { snackbar.showSnackbar("Código copiado al portapapeles") }
                            }) { Icon(Icons.Filled.ContentCopy, "Copiar código de reserva", tint = MaterialTheme.colorScheme.primary) }
                        }
                    }
                    AppCard {
                        Row {
                            ParkingImage(r.parkingImageUrl, Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)))
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(r.parkingName, style = MaterialTheme.typography.titleMedium)
                                Text("${r.parkingAddress}, ${r.district.label}, Lima", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                r.spotLabel?.let {
                                    Spacer(Modifier.height(4.dp))
                                    StatusPill(it, tone = Tone.Primary, dot = false)
                                }
                            }
                        }
                        Spacer(Modifier.height(12.dp))
                        TonalButton("Ver ubicación en mapa", onClick = { onOpenMap(r.parkingId) }, icon = Icons.Filled.LocationOn, modifier = Modifier.fillMaxWidth())
                    }
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.CalendarToday, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Horario Programado", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            StatusPill("${Fmt.duration(r.durationMinutes)} est.", tone = Tone.Neutral, dot = false)
                        }
                        Spacer(Modifier.height(6.dp))
                        Text(Fmt.longDate(r.date), style = MaterialTheme.typography.bodyMedium)
                        Spacer(Modifier.height(10.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            TimeTile("Ingreso", Icons.Filled.Schedule, r.startTime, Modifier.weight(1f))
                            TimeTile("Salida estimada", Icons.Filled.Flag, r.endTime, Modifier.weight(1f))
                        }
                    }
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.DirectionsCar, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Conductor y Vehículo", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        KeyValueRow("Conductor registrado", r.driverName)
                        KeyValueRow("Vehículo", r.vehicle.displayName)
                        Row(Modifier.fillMaxWidth().padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Text("Número de placa", style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            Box(modifier = Modifier.width(100.dp)) {
                                PlateBadge(r.vehicle.plate)
                            }
                        }
                    }
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Payments, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
                            Spacer(Modifier.width(8.dp))
                            Text("Tarifa y Monto Estimado", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(6.dp))
                        KeyValueRow("Tarifa regular por hora", "${Fmt.money(r.pricePerHour)} / h")
                        KeyValueRow("Duración cotizada (${Fmt.duration(r.durationMinutes)})", Fmt.money(r.estimatedTotal))
                        AppDivider()
                        KeyValueRow("Importe total estimado", Fmt.money(r.estimatedTotal), emphasize = true)
                        Spacer(Modifier.height(6.dp))
                        InfoBanner("El monto final se liquida al concluir el servicio según el tiempo efectivo registrado en garita.")
                    }
                    AppCard(color = MaterialTheme.colorScheme.surfaceContainerLow, border = false) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Policy, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Políticas de cancelación", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Puedes cancelar sin penalidad con al menos 30 minutos de anticipación al horario de ingreso previsto (hasta las ${Fmt.time(r.startTime.minusMinutes(30))}).",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    if (r.status == ReservationStatus.PENDING || r.status == ReservationStatus.CONFIRMED) {
                        DangerButton("Cancelar reserva", onClick = onCancel, icon = Icons.Filled.Cancel)
                    }
                    SecondaryButton("Volver a mis reservas", onClick = onBack, icon = Icons.AutoMirrored.Filled.ArrowBack)
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }
}

@Composable
private fun TimeTile(label: String, icon: androidx.compose.ui.graphics.vector.ImageVector, time: java.time.LocalTime, modifier: Modifier) {
    Column(
        modifier.clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerLow).padding(12.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(4.dp))
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Row(verticalAlignment = Alignment.Bottom) {
            Text(Fmt.clock(time), style = MaterialTheme.typography.headlineSmall)
            Spacer(Modifier.width(4.dp))
            Text(Fmt.amPm(time), style = MaterialTheme.typography.labelMedium, modifier = Modifier.padding(bottom = 3.dp))
        }
    }
}

// =============================================================================================
// 6. Cancelar Reserva
// =============================================================================================

@Composable
fun CancelReservationScreen(
    onBack: () -> Unit,
    onSearchAnother: () -> Unit,
    onGoReservations: () -> Unit,
) {
    val vm: ReservationViewModel = viewModel(factory = appViewModelFactory { c, h -> ReservationViewModel(h, c.useCases) })
    val state by vm.state.collectAsState()
    var reason by rememberSaveable { mutableStateOf(CancelReason.CHANGE_OF_PLANS) }
    val cancelled = state.completedAction == ReservationAction.CANCELLED

    Scaffold(topBar = { AppTopBar(if (cancelled) "Reserva cancelada" else "Cancelar Reserva", onBack = if (cancelled) null else onBack) }) { padding ->
        when (val s = state.reservation) {
            LoadState.Loading -> LoadingState(Modifier.padding(padding))
            is LoadState.Error -> ErrorState(s.message, vm::load, Modifier.padding(padding))
            is LoadState.Ready -> {
                val r = s.data
                Column(
                    Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    if (!cancelled) {
                        Row(
                            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.large).background(MaterialTheme.colorScheme.errorContainer).padding(16.dp),
                        ) {
                            IconBadge(Icons.Filled.Warning, tone = Tone.Error, circle = true)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text("¿Deseas cancelar esta reserva?", style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.onErrorContainer)
                                Text(
                                    "Estás a punto de anular tu reserva para ${r.parkingName}. Esta acción liberará la plaza para otros conductores inmediatamente.",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onErrorContainer,
                                )
                            }
                        }
                        AppCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                StatusPill("Reserva activa", tone = Tone.Primary, icon = Icons.Filled.LocalParking)
                                Spacer(Modifier.weight(1f))
                                Text(r.code, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                            }
                            Spacer(Modifier.height(10.dp))
                            Text(r.parkingName, style = MaterialTheme.typography.titleMedium)
                            Text(
                                "${r.district.label}, Lima" + (r.spotLabel?.let { " • $it" } ?: ""),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                            )
                            AppDivider()
                            Row {
                                Column(Modifier.weight(1f)) {
                                    Text("Horario programado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Fmt.relativeDate(r.date), style = MaterialTheme.typography.titleSmall)
                                    Text("${Fmt.timeRange(r)} (${Fmt.shortDuration(r.durationMinutes)})", style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text("Importe a anular", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Fmt.money(r.estimatedTotal), style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                    Text("estimado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            InfoBanner("Sin penalidad al cancelar con más de 30 minutos de anticipación.", icon = Icons.Filled.VerifiedUser, tone = Tone.Success)
                        }
                        Column {
                            Text("Motivo de cancelación (opcional)", style = MaterialTheme.typography.titleSmall)
                            Text("Ayúdanos a mejorar el servicio en ${r.district.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Spacer(Modifier.height(8.dp))
                            CancelReason.entries.forEach { option ->
                                val selected = option == reason
                                Row(
                                    Modifier
                                        .fillMaxWidth()
                                        .padding(vertical = 4.dp)
                                        .clip(MaterialTheme.shapes.medium)
                                        .border(1.dp, if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                                        .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                        .clickable { reason = option }
                                        .padding(horizontal = 8.dp, vertical = 4.dp),
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    RadioButton(selected = selected, onClick = { reason = option }, colors = RadioButtonDefaults.colors(selectedColor = MaterialTheme.colorScheme.primary))
                                    Text(option.label, style = MaterialTheme.typography.bodyMedium)
                                }
                            }
                        }
                        state.error?.let { InfoBanner(it, tone = Tone.Error, icon = Icons.Filled.Warning) }
                        PrimaryButton("Conservar mi reserva", onClick = onBack, icon = Icons.Filled.Bookmark)
                        DangerButton("Confirmar cancelación", onClick = { vm.cancel(reason.label) }, icon = Icons.Filled.Cancel, loading = state.isSubmitting)
                    } else {
                        AppCard {
                            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                                IconBadge(Icons.Filled.EventBusy, tone = Tone.Neutral, size = 64.dp, circle = true)
                                Spacer(Modifier.height(12.dp))
                                StatusPill("Estado: Cancelada", tone = Tone.Neutral)
                                Spacer(Modifier.height(8.dp))
                                Text("Reserva cancelada", style = MaterialTheme.typography.headlineSmall)
                                Text(
                                    "La reserva ${r.code} ha sido anulada exitosamente y la cochera ha sido liberada.",
                                    style = MaterialTheme.typography.bodyMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                )
                            }
                        }
                        PrimaryButton("Buscar otra cochera", onClick = onSearchAnother, icon = Icons.Filled.Search)
                        SecondaryButton("Ir a Mis reservas", onClick = onGoReservations, icon = Icons.Filled.CalendarMonth)
                    }
                    InfoBanner(
                        title = "¿Cambiaste de horario?",
                        text = "Puedes volver a reservar en ${r.parkingName.removePrefix("Cochera ")} o explorar más cocheras con tarifa por fracción en ${r.district.label}.",
                        icon = Icons.Filled.Lightbulb,
                        tone = Tone.Warning,
                    )
                }
            }
        }
    }
}
