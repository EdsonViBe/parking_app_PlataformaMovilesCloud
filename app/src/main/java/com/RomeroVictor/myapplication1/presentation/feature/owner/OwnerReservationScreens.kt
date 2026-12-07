package com.RomeroVictor.myapplication1.presentation.feature.owner

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ViewList
import androidx.compose.material.icons.filled.Block
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.Cancel
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.EventBusy
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.HistoryToggleOff
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.NotificationImportant
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.PriorityHigh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.TaskAlt
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.FilledTonalIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.AppDivider
import com.RomeroVictor.myapplication1.presentation.components.AppTopBar
import com.RomeroVictor.myapplication1.presentation.components.ConfirmDialog
import com.RomeroVictor.myapplication1.presentation.components.DangerButton
import com.RomeroVictor.myapplication1.presentation.components.EmptyState
import com.RomeroVictor.myapplication1.presentation.components.ErrorState
import com.RomeroVictor.myapplication1.presentation.components.Eyebrow
import com.RomeroVictor.myapplication1.presentation.components.HomeTopBar
import com.RomeroVictor.myapplication1.presentation.components.IconBadge
import com.RomeroVictor.myapplication1.presentation.components.IconInfoRow
import com.RomeroVictor.myapplication1.presentation.components.InfoBanner
import com.RomeroVictor.myapplication1.presentation.components.InitialsAvatar
import com.RomeroVictor.myapplication1.presentation.components.KeyValueRow
import com.RomeroVictor.myapplication1.presentation.components.LoadingState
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
import java.time.Duration
import java.time.LocalDateTime

private fun Reservation.initials() = driverName.split(" ").mapNotNull { it.firstOrNull()?.uppercase() }.take(2).joinToString("")

// =============================================================================================
// 1. Reservas Recibidas (pestaña)
// =============================================================================================

@Composable
fun OwnerReservationsScreen(
    onOpenReservation: (Reservation) -> Unit,
    onOpenPending: () -> Unit,
    onOpenHistory: () -> Unit,
    onOpenProfile: () -> Unit,
) {
    val vm: OwnerReservationsViewModel = viewModel(factory = appViewModelFactory { c, _ -> OwnerReservationsViewModel(c.useCases) })
    val state by vm.state.collectAsState()

    Scaffold(topBar = { HomeTopBar("Reservas Recibidas", "PROPIETARIO", onAvatarClick = onOpenProfile, eyebrowIsLocation = false) }) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Eyebrow("Panel Propietario", Modifier.weight(1f))
                    StatusPill("Sincronizado", tone = Tone.Success)
                }
                Spacer(Modifier.height(4.dp))
                Text("Reservas recibidas", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Supervisa las reservas activas y pendientes en tus cocheras registradas",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (state.pending.isNotEmpty()) {
                item {
                    AppCard(color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.5f), border = false, onClick = onOpenPending) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Filled.PriorityHigh, tone = Tone.Error, circle = true)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Atención requerida", style = MaterialTheme.typography.titleSmall)
                                Text(
                                    "Tienes ${state.pending.size} solicitudes pendientes de respuesta",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                                )
                            }
                            TonalButton("Revisar", onClick = onOpenPending, trailingIcon = Icons.AutoMirrored.Filled.ArrowForward, tone = Tone.Error, height = 36.dp)
                        }
                    }
                }
            }
            item {
                AppCard(onClick = onOpenHistory, contentPadding = 12.dp) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Filled.HistoryToggleOff)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Historial de reservas", style = MaterialTheme.typography.titleSmall)
                            Text("Consulta turnos concluidos y cancelados", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        StatusPill("${state.historyCount} previas", tone = Tone.Neutral, dot = false)
                    }
                }
            }
            item {
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(OwnerReservationFilter.entries.toList()) { f ->
                        SelectableChip("${f.label} (${state.count(f)})", state.filter == f, onClick = { vm.setFilter(f) })
                    }
                }
            }
            if (state.isLoading) item { LoadingState(Modifier.height(200.dp)) }
            else if (state.visible.isEmpty()) {
                item { EmptyState(Icons.Filled.EventBusy, "No hay reservas en este estado", "Puedes cambiar de pestaña o revisar las solicitudes activas de tus conductores.") }
            }
            items(state.visible, key = { it.id }) { r -> ReceivedReservationCard(r, onClick = { onOpenReservation(r) }) }
            item {
                InfoBanner("Las reservas pendientes expiran si no se confirman antes del horario solicitado por el conductor.")
                Spacer(Modifier.height(10.dp))
                SecondaryButton("Consultar historial completo de reservas", onClick = onOpenHistory, icon = Icons.Filled.History)
            }
        }
    }
}

@Composable
private fun ReceivedReservationCard(r: Reservation, onClick: () -> Unit) {
    AppCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            ReservationStatusPill(
                r.status,
                text = when (r.status) {
                    ReservationStatus.PENDING -> "Pendiente • ${Fmt.timeAgo(r.createdAt)}"
                    ReservationStatus.CONFIRMED -> "Confirmada" + (r.spotLabel?.let { " • ${it.substringBefore(" •")}" } ?: "")
                    ReservationStatus.IN_PROGRESS -> "En cochera • Ingreso ${Fmt.time(r.startTime)}"
                    else -> r.status.label
                },
            )
            Spacer(Modifier.weight(1f))
            Column(horizontalAlignment = Alignment.End) {
                Text("Monto est.", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                Text(Fmt.money(r.estimatedTotal), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
            }
        }
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(r.parkingName, style = MaterialTheme.typography.titleMedium)
        }
        Text("${r.district.label}, Lima", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        Row(
            Modifier.fillMaxWidth().clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerLow).padding(10.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            InitialsAvatar(r.initials(), size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(r.driverName, style = MaterialTheme.typography.titleSmall)
                    Spacer(Modifier.width(4.dp))
                    Icon(Icons.Filled.Verified, "Conductor verificado", tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
                }
                Text("${r.vehicle.displayName} • ${r.vehicle.plate}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        Spacer(Modifier.height(8.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(if (r.status == ReservationStatus.IN_PROGRESS) Icons.Filled.Timer else Icons.Filled.Schedule, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(4.dp))
            Text(
                "${Fmt.relativeDate(r.date)} • ${Fmt.timeRange(r)} (${Fmt.shortDuration(r.durationMinutes)})",
                style = MaterialTheme.typography.bodySmall,
            )
        }
        Spacer(Modifier.height(10.dp))
        TonalButton(
            when (r.status) {
                ReservationStatus.PENDING -> "Gestionar solicitud"
                ReservationStatus.IN_PROGRESS -> "Ver estado de estancia"
                else -> "Ver detalle de reserva"
            },
            onClick = onClick,
            trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
            tone = if (r.status == ReservationStatus.PENDING) Tone.Primary else Tone.Neutral,
            modifier = Modifier.fillMaxWidth(),
        )
    }
}

// =============================================================================================
// 3. Reservas Pendientes (aprobación rápida)
// =============================================================================================

@Composable
fun PendingRequestsScreen(onBack: () -> Unit, onOpenRequest: (String) -> Unit) {
    val vm: OwnerReservationsViewModel = viewModel(factory = appViewModelFactory { c, _ -> OwnerReservationsViewModel(c.useCases) })
    val state by vm.state.collectAsState()
    val message by vm.message.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var confirming by remember { mutableStateOf<Pair<Reservation, Boolean>?>(null) }

    LaunchedEffect(message) { message?.let { snackbar.showSnackbar(it); vm.consumeMessage() } }

    Scaffold(topBar = { AppTopBar("Solicitudes Pendientes", onBack) }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Eyebrow("Panel Propietario", Modifier.weight(1f))
                    StatusPill("${state.pending.size} Activas", tone = Tone.Warning)
                }
                Spacer(Modifier.height(4.dp))
                Text("Solicitudes Pendientes", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "${state.pending.size} reservas requieren tu confirmación para reservar el espacio.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            item {
                InfoBanner(
                    title = "Atención prioritaria",
                    text = "Las solicitudes expiran automáticamente si no se responden antes de 30 minutos del horario solicitado.",
                    icon = Icons.Filled.Timer,
                    tone = Tone.Warning,
                )
            }
            if (!state.isLoading && state.pending.isEmpty()) {
                item { EmptyState(Icons.Filled.TaskAlt, "¡Todo al día!", "No tienes solicitudes pendientes por responder.") }
            }
            items(state.pending, key = { it.id }) { r ->
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        StatusPill("Por confirmar • ${Fmt.timeAgo(r.createdAt)}", tone = Tone.Warning)
                        Spacer(Modifier.weight(1f))
                        Text(r.code, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text(r.parkingName, style = MaterialTheme.typography.titleMedium)
                            Text("${r.district.label}, Lima", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Total estimado", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text(Fmt.money(r.estimatedTotal), style = MaterialTheme.typography.titleMedium, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                    AppDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        InitialsAvatar(r.initials(), size = 40.dp)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(r.driverName, style = MaterialTheme.typography.titleSmall)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, null, tint = MaterialTheme.colorScheme.tertiary, modifier = Modifier.size(14.dp))
                                Text(" ${r.driverRating} (${r.driverTrips} viajes)", style = MaterialTheme.typography.bodySmall)
                            }
                        }
                        StatusPill(r.vehicle.displayName, tone = Tone.Neutral, icon = Icons.Filled.DirectionsCar)
                    }
                    Spacer(Modifier.height(8.dp))
                    Row {
                        IconInfoRow(Icons.Filled.CalendarToday, "Fecha solicitada", Fmt.relativeDate(r.date), Modifier.weight(1f))
                        IconInfoRow(Icons.Filled.Schedule, "Horario (${Fmt.shortDuration(r.durationMinutes)})", Fmt.timeRange(r), Modifier.weight(1.2f))
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        FilledTonalIconButton(
                            onClick = { confirming = r to false },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.errorContainer, contentColor = MaterialTheme.colorScheme.error),
                        ) { Icon(Icons.Filled.Close, "Rechazar solicitud") }
                        Spacer(Modifier.width(8.dp))
                        FilledTonalIconButton(
                            onClick = { confirming = r to true },
                            colors = IconButtonDefaults.filledTonalIconButtonColors(containerColor = MaterialTheme.colorScheme.primaryContainer, contentColor = MaterialTheme.colorScheme.onPrimary),
                        ) { Icon(Icons.Filled.Check, "Aceptar inmediatamente") }
                        Spacer(Modifier.width(8.dp))
                        TonalButton("Ver solicitud", onClick = { onOpenRequest(r.id) }, trailingIcon = Icons.AutoMirrored.Filled.ArrowForward, modifier = Modifier.weight(1f))
                    }
                }
            }
            item {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.Security, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(16.dp))
                    Spacer(Modifier.width(6.dp))
                    Text("Cobro garantizado automáticamente al confirmar", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.outline)
                }
            }
        }
    }

    confirming?.let { (r, approve) ->
        ConfirmDialog(
            icon = if (approve) Icons.Filled.TaskAlt else Icons.Filled.Block,
            title = if (approve) "¿Aprobar esta reserva?" else "¿Rechazar reserva?",
            message = if (approve) "Se asignará la plaza a ${r.driverName} y se le notificará para iniciar su ruta."
            else "La plaza quedará libre para otros conductores. Esta solicitud será archivada sin penalización.",
            confirmText = if (approve) "Sí, aprobar" else "Sí, rechazar",
            destructive = !approve,
            onConfirm = { vm.quickDecision(r, approve); confirming = null },
            onDismiss = { confirming = null },
        )
    }
}

// =============================================================================================
// 2. Detalle de Reserva Recibida (pendiente o confirmada)
// =============================================================================================

@Composable
fun ReceivedReservationDetailScreen(onBack: () -> Unit, onManage: (String) -> Unit) {
    val vm: ReservationViewModel = viewModel(factory = appViewModelFactory { c, h -> ReservationViewModel(h, c.useCases) })
    val state by vm.state.collectAsState()
    val context = LocalContext.current
    var confirmCancel by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(Unit) { vm.load() } // refresca al volver de "Gestionar solicitud"

    Scaffold(
        topBar = { AppTopBar("Detalle de Reserva Recibida", onBack) },
        bottomBar = {
            val r = (state.reservation as? LoadState.Ready)?.data
            if (r?.status == ReservationStatus.PENDING) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 8.dp) {
                    Column(Modifier.navigationBarsPadding().padding(16.dp)) {
                        PrimaryButton("Gestionar solicitud", onClick = { onManage(r.id) }, icon = Icons.Filled.Tune)
                        Text(
                            "Podrás aprobar o rechazar esta solicitud en el siguiente paso",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(top = 6.dp),
                        )
                    }
                }
            }
        },
    ) { padding ->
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
                            Column(Modifier.weight(1f)) {
                                Text("Identificador • ${Fmt.timeAgo(r.createdAt)}", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(r.code, style = MaterialTheme.typography.titleLarge)
                            }
                            ReservationStatusPill(r.status, text = if (r.status == ReservationStatus.PENDING) "Pendiente de aprobación" else r.status.label)
                        }
                        Spacer(Modifier.height(8.dp))
                        if (r.status == ReservationStatus.PENDING) {
                            InfoBanner(
                                "Esta solicitud requiere tu confirmación antes de las ${Fmt.time(r.startTime.minusMinutes(30))} para asegurar la reserva.",
                                icon = Icons.Filled.NotificationImportant,
                                tone = Tone.Warning,
                            )
                        } else {
                            InfoBanner("Acceso vehicular programado con validación automática por lectura de placa.", icon = Icons.Filled.Security)
                        }
                    }
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Cochera asignada", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(r.parkingName, style = MaterialTheme.typography.titleMedium)
                                Text("${r.parkingAddress}, ${r.district.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            IconBadge(Icons.Filled.Garage)
                        }
                        AppDivider()
                        KeyValueRow("Plaza / Sector", r.spotLabel ?: "Por asignar")
                        KeyValueRow("Tarifa regular", "${Fmt.money(r.pricePerHour)} / hora")
                    }
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Conductor solicitante", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                            StatusPill("Conductor verificado", tone = Tone.Primary, icon = Icons.Filled.Verified)
                        }
                        Spacer(Modifier.height(10.dp))
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            InitialsAvatar(r.initials(), size = 52.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(r.driverName, style = MaterialTheme.typography.titleMedium)
                                Text("${r.driverTrips} reservas previas • DNI validado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text("+51 ${Fmt.phone(r.driverPhone)}", style = MaterialTheme.typography.bodySmall)
                            }
                            FilledTonalIconButton(onClick = {
                                context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:+51${r.driverPhone}")))
                            }) { Icon(Icons.Filled.Call, "Llamar a ${r.driverName}") }
                        }
                        AppDivider()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Vehículo registrado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(r.vehicle.displayName, style = MaterialTheme.typography.titleSmall)
                                Text("Color: ${r.vehicle.color}", style = MaterialTheme.typography.bodySmall)
                            }
                            Box(modifier = Modifier.width(100.dp)) {
                                PlateBadge(r.vehicle.plate)
                            }
                        }
                    }
                    AppCard {
                        Text("Horario y Permanencia", style = MaterialTheme.typography.titleSmall)
                        IconInfoRow(Icons.Filled.CalendarToday, "Fecha programada", Fmt.longDate(r.date))
                        IconInfoRow(Icons.Filled.Schedule, "Ventana horaria (Hora Lima)", "${Fmt.time(r.startTime)} → ${Fmt.time(r.endTime)}")
                        IconInfoRow(Icons.Filled.Timelapse, "Duración total estimada", "${Fmt.duration(r.durationMinutes)} continuas")
                    }
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Payments, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Desglose económico", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            StatusPill("Estimado", tone = Tone.Neutral, dot = false)
                        }
                        KeyValueRow("Tarifa base por plaza", "${Fmt.money(r.pricePerHour)} / hora")
                        KeyValueRow("Tiempo reservado", Fmt.duration(r.durationMinutes))
                        AppDivider()
                        KeyValueRow("Ingreso total estimado", Fmt.money(r.estimatedTotal), emphasize = true)
                        Spacer(Modifier.height(6.dp))
                        InfoBanner("El importe final se calcula según el tiempo efectivo registrado al concluir la estancia. Liquidación presencial directa según acuerdo entre las partes.")
                    }
                    if (r.status == ReservationStatus.CONFIRMED || r.status == ReservationStatus.IN_PROGRESS) {
                        DangerButton("Reportar incidencia / Cancelar por emergencia", onClick = { confirmCancel = true }, icon = Icons.Filled.Warning)
                        Text(
                            "Utiliza esta opción solo en casos excepcionales como plaza inhabilitada o falta de acceso.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                        SecondaryButton("Volver a Reservas", onClick = onBack, icon = Icons.AutoMirrored.Filled.ViewList)
                    }
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }

    if (confirmCancel) {
        ConfirmDialog(
            icon = Icons.Filled.Warning,
            title = "¿Cancelar por emergencia?",
            message = "Se notificará al conductor y la reserva quedará cancelada. Úsalo solo si la plaza no puede usarse.",
            confirmText = "Cancelar reserva",
            destructive = true,
            onConfirm = { vm.cancel("Cancelada por el propietario (emergencia)"); confirmCancel = false },
            onDismiss = { confirmCancel = false },
        )
    }
}

// =============================================================================================
// 3/4. Gestionar Solicitud (aprobar / rechazar con confirmación)
// =============================================================================================

@Composable
fun ManageRequestScreen(onBack: () -> Unit, onDone: () -> Unit) {
    val vm: ReservationViewModel = viewModel(factory = appViewModelFactory { c, h -> ReservationViewModel(h, c.useCases) })
    val state by vm.state.collectAsState()
    var pendingAction by remember { mutableStateOf<Boolean?>(null) } // true = aprobar

    Scaffold(topBar = { AppTopBar("Gestionar Solicitud", onBack) }) { padding ->
        when (val s = state.reservation) {
            LoadState.Loading -> LoadingState(Modifier.padding(padding))
            is LoadState.Error -> ErrorState(s.message, vm::load, Modifier.padding(padding))
            is LoadState.Ready -> {
                val r = s.data
                val start = LocalDateTime.of(r.date, r.startTime).minusMinutes(30)
                val minutesLeft = Duration.between(LocalDateTime.now(), start).toMinutes().coerceAtLeast(0)
                Column(
                    Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp),
                ) {
                    when (state.completedAction) {
                        ReservationAction.APPROVED -> InfoBanner(
                            title = "Reserva aprobada con éxito",
                            text = "Reserva ${r.code} confirmada. El espacio ha quedado reservado y se notificó al conductor.",
                            icon = Icons.Filled.CheckCircle,
                            tone = Tone.Success,
                        )
                        ReservationAction.REJECTED -> InfoBanner(
                            title = "Reserva rechazada",
                            text = "La plaza quedó libre para otros conductores.",
                            icon = Icons.Filled.Block,
                            tone = Tone.Neutral,
                        )
                        else -> Unit
                    }
                    state.error?.let {
                        InfoBanner(title = "Error al actualizar estado", text = it, icon = Icons.Filled.Warning, tone = Tone.Error)
                    }
                    if (r.status == ReservationStatus.PENDING) {
                        AppCard(color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f), border = false) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(Icons.Filled.Timer, tone = Tone.Error, circle = true)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Tiempo límite para responder", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(
                                        if (minutesLeft > 0) "Expira en ${Fmt.duration(minutesLeft)}" else "Por expirar",
                                        style = MaterialTheme.typography.titleSmall,
                                    )
                                }
                                StatusPill("Urgente", tone = Tone.Error, dot = false)
                            }
                        }
                    }
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Solicitud de Entrada", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(r.code, style = MaterialTheme.typography.titleLarge)
                            }
                            ReservationStatusPill(r.status)
                        }
                        AppDivider()
                        IconInfoRow(Icons.Filled.Garage, "Ubicación de la cochera", "${r.parkingName} • ${r.spotLabel ?: r.district.label}")
                        Row(Modifier.padding(vertical = 6.dp), verticalAlignment = Alignment.CenterVertically) {
                            InitialsAvatar(r.initials(), size = 36.dp)
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text(r.driverName, style = MaterialTheme.typography.titleSmall)
                                Text("${r.vehicle.displayName} • ${r.vehicle.color} • ★ ${r.driverRating}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Box(modifier = Modifier.width(100.dp)) {
                                PlateBadge(r.vehicle.plate)
                            }
                        }
                        IconInfoRow(Icons.Filled.CalendarToday, "Fecha y horario", "${Fmt.relativeDate(r.date)} • ${Fmt.timeRange(r)} (${Fmt.shortDuration(r.durationMinutes)})")
                        AppDivider()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Payments, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Ganancia estimada", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(Fmt.money(r.estimatedTotal), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                                Text("Tarifa: ${Fmt.money(r.pricePerHour)} / hora", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            }
                        }
                    }
                    InfoBanner(
                        "Al aprobar, se reservará la plaza en tu cochera y se informará el estado al conductor mediante el backend.",
                        icon = Icons.Filled.Info,
                    )
                    if (r.status == ReservationStatus.PENDING) {
                        PrimaryButton("Aprobar reserva", onClick = { pendingAction = true }, icon = Icons.Filled.CheckCircle, loading = state.isSubmitting)
                        DangerButton("Rechazar reserva", onClick = { pendingAction = false }, icon = Icons.Filled.Cancel)
                    } else {
                        PrimaryButton("Volver a reservas", onClick = onDone, icon = Icons.AutoMirrored.Filled.ViewList)
                    }
                }
            }
        }
    }

    pendingAction?.let { approve ->
        val r = (state.reservation as? LoadState.Ready)?.data
        ConfirmDialog(
            icon = if (approve) Icons.Filled.TaskAlt else Icons.Filled.Block,
            title = if (approve) "¿Aprobar esta reserva?" else "¿Rechazar reserva?",
            message = if (approve) {
                "Al aprobar, se reservará la plaza y el conductor ${r?.driverName.orEmpty()} será notificado para ingresar a las ${r?.let { Fmt.time(it.startTime) }.orEmpty()}."
            } else {
                "La plaza quedará libre para otros conductores. Esta solicitud será archivada sin penalización."
            },
            confirmText = if (approve) "Sí, aprobar" else "Sí, rechazar",
            dismissText = "Volver a revisar",
            destructive = !approve,
            onConfirm = {
                if (approve) vm.approve() else vm.reject()
                pendingAction = null
            },
            onDismiss = { pendingAction = null },
            extraContent = r?.let {
                {
                    Row(Modifier.fillMaxWidth()) {
                        Column(Modifier.weight(1f)) {
                            Text("Vehículo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text(it.vehicle.plate, style = MaterialTheme.typography.titleSmall)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Monto a cobrar", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text(Fmt.money(it.estimatedTotal), style = MaterialTheme.typography.titleSmall)
                        }
                    }
                }
            },
        )
    }
}

// =============================================================================================
// 4/5. Historial de Reservas
// =============================================================================================

@Composable
fun ReservationHistoryScreen(onBack: () -> Unit, onOpenReservation: (String) -> Unit) {
    val vm: HistoryViewModel = viewModel(factory = appViewModelFactory { c, _ -> HistoryViewModel(c.useCases.observeOwnerReservations, c.useCases.observeMyGarages) })
    val state by vm.state.collectAsState()

    Scaffold(topBar = { AppTopBar("Historial de Reservas", onBack) }) { padding ->
        LazyColumn(
            Modifier.padding(padding).fillMaxSize(),
            contentPadding = PaddingValues(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            item {
                StatusPill("Módulo Propietario", tone = Tone.Primary, icon = Icons.Filled.History)
                Spacer(Modifier.height(6.dp))
                Text("Historial de Reservas", style = MaterialTheme.typography.headlineSmall)
                Text(
                    "Registro histórico de reservas atendidas, concluidas y canceladas en tus cocheras.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                Spacer(Modifier.height(10.dp))
                InfoBanner(
                    title = "Tarifas estimadas y cobro directo",
                    text = "Los importes corresponden a la tarifa horaria estimada según el tiempo de permanencia acordado. Liquidación directa presencial.",
                )
            }
            item {
                FilterRowLabel("Período")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(Period.entries.toList()) { p -> SelectableChip(p.label, state.period == p, onClick = { vm.setPeriod(p) }) }
                }
            }
            item {
                FilterRowLabel("Cochera")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    item { SelectableChip("Todas las cocheras", state.garageId == null, onClick = { vm.setGarage(null) }) }
                    items(state.garages) { g ->
                        SelectableChip(g.name.removePrefix("Cochera ").removePrefix("Estacionamiento "), state.garageId == g.id, onClick = { vm.setGarage(g.id) })
                    }
                }
            }
            item {
                FilterRowLabel("Estado de reserva")
                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    items(HistoryStatusFilter.entries.toList()) { f ->
                        SelectableChip("${f.label} (${state.count(f)})", state.status == f, onClick = { vm.setStatus(f) })
                    }
                }
            }
            item {
                Text(
                    "Mostrando ${state.visible.size} de ${state.totalHistory} reservas",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            if (state.isLoading) item { LoadingState(Modifier.height(200.dp)) }
            else if (state.visible.isEmpty()) {
                item { EmptyState(Icons.Filled.History, "Sin registros", "No hay reservas para los filtros seleccionados.") }
            }
            items(state.visible, key = { it.id }) { r ->
                AppCard(onClick = { onOpenReservation(r.id) }) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        ReservationStatusPill(
                            r.status,
                            text = when (r.status) {
                                ReservationStatus.FINISHED -> "Finalizada con éxito"
                                ReservationStatus.CANCELLED -> "Cancelada por conductor"
                                ReservationStatus.REJECTED -> "Rechazada por anfitrión"
                                else -> r.status.label
                            },
                        )
                        Spacer(Modifier.weight(1f))
                        Text("Ticket #BK-${r.code.substringAfterLast('-')}", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                    }
                    Spacer(Modifier.height(8.dp))
                    Text(r.parkingName, style = MaterialTheme.typography.titleMedium)
                    Text("${r.district.label}, Lima", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    AppDivider()
                    Row {
                        Column(Modifier.weight(1f)) {
                            Text("Conductor", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text(r.driverName, style = MaterialTheme.typography.titleSmall)
                        }
                        Column(Modifier.weight(1f)) {
                            Text("Vehículo", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                            Text(r.vehicle.plate, style = MaterialTheme.typography.titleSmall)
                        }
                    }
                    Spacer(Modifier.height(8.dp))
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(
                            "${Fmt.shortDate(r.date)} • ${Fmt.clock(r.startTime)} - ${Fmt.clock(r.endTime)} (${Fmt.duration(r.durationMinutes)})",
                            style = MaterialTheme.typography.bodySmall,
                            modifier = Modifier.weight(1f),
                        )
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                when (r.status) {
                                    ReservationStatus.FINISHED -> "Importe de referencia"
                                    ReservationStatus.CANCELLED -> "Sin liquidar"
                                    else -> "No devengado"
                                },
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.outline,
                            )
                            Text(Fmt.money(r.estimatedTotal), style = MaterialTheme.typography.titleSmall, color = MaterialTheme.colorScheme.primary)
                        }
                    }
                }
            }
            item {
                Column(Modifier.fillMaxWidth().clickable(enabled = false) {}, horizontalAlignment = Alignment.CenterHorizontally) {
                    IconBadge(Icons.Filled.Verified, tone = Tone.Success, circle = true)
                    Text("Registro completo", style = MaterialTheme.typography.titleSmall)
                    Text("Has revisado todos los movimientos del período seleccionado.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@Composable
private fun FilterRowLabel(text: String) {
    Text(text, style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 6.dp))
}
