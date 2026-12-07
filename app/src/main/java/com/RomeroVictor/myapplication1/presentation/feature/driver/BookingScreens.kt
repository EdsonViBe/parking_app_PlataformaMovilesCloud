package com.RomeroVictor.myapplication1.presentation.feature.driver

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.CalendarToday
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContentCopy
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EditCalendar
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Event
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.HourglassTop
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.MoreTime
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.Timelapse
import androidx.compose.material.icons.filled.Timer
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TimePicker
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberTimePickerState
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.AppDivider
import com.RomeroVictor.myapplication1.presentation.components.AppTopBar
import com.RomeroVictor.myapplication1.presentation.components.ErrorState
import com.RomeroVictor.myapplication1.presentation.components.Eyebrow
import com.RomeroVictor.myapplication1.presentation.components.IconBadge
import com.RomeroVictor.myapplication1.presentation.components.IconInfoRow
import com.RomeroVictor.myapplication1.presentation.components.InfoBanner
import com.RomeroVictor.myapplication1.presentation.components.KeyValueRow
import com.RomeroVictor.myapplication1.presentation.components.LoadingState
import com.RomeroVictor.myapplication1.presentation.components.ParkingImage
import com.RomeroVictor.myapplication1.presentation.components.PlateBadge
import com.RomeroVictor.myapplication1.presentation.components.PrimaryButton
import com.RomeroVictor.myapplication1.presentation.components.SecondaryButton
import com.RomeroVictor.myapplication1.presentation.components.SelectableChip
import com.RomeroVictor.myapplication1.presentation.components.StatusPill
import com.RomeroVictor.myapplication1.presentation.components.StepProgress
import com.RomeroVictor.myapplication1.presentation.components.Tone
import com.RomeroVictor.myapplication1.presentation.feature.common.ReservationViewModel
import com.RomeroVictor.myapplication1.presentation.util.Fmt
import com.RomeroVictor.myapplication1.presentation.util.LoadState
import java.time.Instant
import java.time.LocalDate
import java.time.LocalTime
import java.time.ZoneOffset

// =============================================================================================
// 1. Crear Reserva (fecha y horario)
// =============================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateReservationScreen(
    onBack: () -> Unit,
    onContinue: (parkingId: String, epochDay: Long, startMinute: Int, endMinute: Int) -> Unit,
) {
    val vm: CreateReservationViewModel = viewModel(
        factory = appViewModelFactory { c, h -> CreateReservationViewModel(h, c.useCases.getParkingDetail, c.useCases.observeSession) }
    )
    val state by vm.state.collectAsState()
    var showDate by rememberSaveable { mutableStateOf(false) }
    var editingStart by rememberSaveable { mutableStateOf<Boolean?>(null) }

    val parking = (state.parking as? LoadState.Ready)?.data
    // Las reglas viven en domain (ReservationRules); la pantalla solo muestra el resultado
    val canContinue = parking != null && state.validationMessage == null

    Scaffold(
        topBar = { AppTopBar("Crear Reserva", onBack) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 8.dp) {
                Box(Modifier.navigationBarsPadding().padding(16.dp)) {
                    PrimaryButton(
                        "Continuar",
                        onClick = {
                            parking?.let {
                                onContinue(it.id, state.date.toEpochDay(), state.start.toSecondOfDay() / 60, state.end.toSecondOfDay() / 60)
                            }
                        },
                        trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                        enabled = canContinue,
                    )
                }
            }
        },
    ) { padding ->
        when (val p = state.parking) {
            LoadState.Loading -> LoadingState(Modifier.padding(padding))
            is LoadState.Error -> ErrorState(p.message, null, Modifier.padding(padding))
            is LoadState.Ready -> Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                ParkingSummaryCard(p.data, state.user)
                // Paso 1: fecha
                StepSection(Icons.Filled.CalendarMonth, "Fecha de estacionamiento", "Paso 1") {
                    Row(
                        Modifier
                            .fillMaxWidth()
                            .clip(MaterialTheme.shapes.medium)
                            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.medium)
                            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                            .clickable { showDate = true }
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Icon(Icons.Filled.Event, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Día seleccionado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            Text(
                                (if (state.date == LocalDate.now()) "Hoy, " else "") + Fmt.longDate(state.date).substringAfter(", "),
                                style = MaterialTheme.typography.titleSmall,
                            )
                        }
                        Icon(Icons.Filled.EditCalendar, "Cambiar fecha", tint = MaterialTheme.colorScheme.primary)
                    }
                    Spacer(Modifier.height(10.dp))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        val today = LocalDate.now()
                        SelectableChip("Hoy", state.date == today, onClick = { vm.setDate(today) })
                        SelectableChip("Mañana", state.date == today.plusDays(1), onClick = { vm.setDate(today.plusDays(1)) })
                        SelectableChip(
                            "Elegir otra fecha",
                            state.date.isAfter(today.plusDays(1)),
                            icon = Icons.Filled.MoreTime,
                            onClick = { showDate = true },
                        )
                    }
                }
                // Paso 2: horario
                StepSection(Icons.Filled.Schedule, "Horario de permanencia", "Paso 2") {
                    Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        TimeBox("Ingreso", state.start, Modifier.weight(1f)) { editingStart = true }
                        TimeBox("Salida estimada", state.end, Modifier.weight(1f)) { editingStart = false }
                    }
                    Spacer(Modifier.height(10.dp))
                    val problem = state.validationMessage
                    if (problem != null) {
                        InfoBanner(problem, icon = Icons.Filled.Warning, tone = Tone.Error)
                    } else {
                        InfoBanner("Bloque continuo garantizado en ${p.data.district.label}", icon = Icons.AutoMirrored.Filled.ArrowForward)
                    }
                }
                // Resumen
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("Duración estimada", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                        StatusPill(Fmt.duration(state.durationMinutes.coerceAtLeast(0)), tone = Tone.Primary, icon = Icons.Filled.Timer)
                    }
                    KeyValueRow("Cálculo base", "${Fmt.duration(state.durationMinutes.coerceAtLeast(0))} × ${Fmt.money(p.data.pricePerHour)}")
                    KeyValueRow("Tasa de servicio municipal", "Bonificada", valueColor = MaterialTheme.colorScheme.primary)
                    AppDivider()
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text("Importe total estimado", style = MaterialTheme.typography.titleSmall)
                            Text("Liquidación final según permanencia real", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Text(
                            Fmt.money(state.estimatedTotal),
                            style = MaterialTheme.typography.headlineSmall,
                            color = MaterialTheme.colorScheme.primary,
                        )
                    }
                }
                val freeCancel = state.start.minusMinutes(30)
                InfoBanner(
                    title = "Cancelación gratuita",
                    text = "Puedes cancelar sin costo hasta 30 minutos antes de la hora acordada (${Fmt.time(freeCancel)}).",
                    icon = Icons.Filled.VerifiedUser,
                    tone = Tone.Success,
                )
            }
        }
    }

    if (showDate) {
        val todayMillis = LocalDate.now().atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        val dateState = rememberDatePickerState(
            initialSelectedDateMillis = state.date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli(),
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long) = utcTimeMillis >= todayMillis
            },
        )
        DatePickerDialog(
            onDismissRequest = { showDate = false },
            confirmButton = {
                TextButton(onClick = {
                    dateState.selectedDateMillis?.let {
                        vm.setDate(Instant.ofEpochMilli(it).atZone(ZoneOffset.UTC).toLocalDate())
                    }
                    showDate = false
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { showDate = false }) { Text("Cancelar") } },
        ) { DatePicker(state = dateState) }
    }

    editingStart?.let { isStart ->
        val initial = if (isStart) state.start else state.end
        val timeState = rememberTimePickerState(initialHour = initial.hour, initialMinute = initial.minute, is24Hour = false)
        AlertDialog(
            onDismissRequest = { editingStart = null },
            title = { Text(if (isStart) "Hora de ingreso" else "Hora de salida") },
            text = { TimePicker(state = timeState) },
            confirmButton = {
                TextButton(onClick = {
                    val t = LocalTime.of(timeState.hour, timeState.minute)
                    if (isStart) vm.setStart(t) else vm.setEnd(t)
                    editingStart = null
                }) { Text("Aceptar") }
            },
            dismissButton = { TextButton(onClick = { editingStart = null }) { Text("Cancelar") } },
        )
    }
}

@Composable
private fun StepSection(icon: androidx.compose.ui.graphics.vector.ImageVector, title: String, step: String, content: @Composable () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(20.dp))
            Spacer(Modifier.width(8.dp))
            Text(title, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
            StatusPill(step, tone = Tone.Neutral, dot = false)
        }
        Spacer(Modifier.height(10.dp))
        content()
    }
}

@Composable
private fun TimeBox(label: String, time: LocalTime, modifier: Modifier, onEdit: () -> Unit) {
    Column(
        modifier
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(1.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
            .clickable(onClick = onEdit)
            .padding(14.dp),
    ) {
        Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Row(verticalAlignment = Alignment.Bottom) {
            Text(Fmt.clock(time), style = MaterialTheme.typography.headlineMedium)
            Spacer(Modifier.width(4.dp))
            Text(Fmt.amPm(time), style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.padding(bottom = 4.dp))
        }
        Text("Modificar", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
    }
}

@Composable
private fun ParkingSummaryCard(parking: Parking, user: User?) {
    AppCard {
        Row {
            ParkingImage(parking.coverImage, Modifier.size(72.dp).clip(RoundedCornerShape(12.dp)))
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(parking.name, style = MaterialTheme.typography.titleMedium)
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                    Text("${parking.address}, ${parking.district.label}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
                Spacer(Modifier.height(4.dp))
                StatusPill("${Fmt.money(parking.pricePerHour)} / h", tone = Tone.Primary, icon = Icons.Filled.Schedule)
            }
        }
        AppDivider()
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(Icons.Filled.DirectionsCar, size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Column(Modifier.weight(1f)) {
                Text("Vehículo asignado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(
                    user?.vehicle?.let { "${it.displayName} • ${it.plate}" } ?: "Registra tu vehículo en tu perfil",
                    style = MaterialTheme.typography.titleSmall,
                )
            }
        }
    }
}

// =============================================================================================
// 2. Confirmar Reserva (verificación previa) -> POST /reservations
// =============================================================================================

@Composable
fun ConfirmReservationScreen(
    onBack: () -> Unit,
    onCreated: (reservationId: String) -> Unit,
) {
    val vm: ConfirmReservationViewModel = viewModel(
        factory = appViewModelFactory { c, h -> ConfirmReservationViewModel(h, c.useCases.getParkingDetail, c.useCases.createReservation, c.useCases.observeSession) }
    )
    val state by vm.state.collectAsState()
    val request = state.request
    val vehicle = state.user?.vehicle

    Scaffold(topBar = { AppTopBar("Confirmar Reserva", onBack) }) { padding ->
        when (val p = state.parking) {
            LoadState.Loading -> LoadingState(Modifier.padding(padding))
            is LoadState.Error -> ErrorState(p.message, null, Modifier.padding(padding))
            is LoadState.Ready -> {
                val parking = p.data
                val total = state.durationMinutes / 60.0 * parking.pricePerHour
                Column(
                    Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    StepProgress("Paso 2 de 2: Verificación previa", null, 1f, trailing = "Final")
                    MapPreview(parking, height = 120)
                    AppCard {
                        Row {
                            Column(Modifier.weight(1f)) {
                                StatusPill(
                                    "Reserva para " + Fmt.relativeDate(request.date).substringBefore(",").lowercase(),
                                    tone = Tone.Success,
                                )
                                Spacer(Modifier.height(6.dp))
                                Text(parking.name, style = MaterialTheme.typography.titleLarge)
                            }
                            IconBadge(Icons.Filled.LocalParking, size = 44.dp)
                        }
                        Row(Modifier.padding(top = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                            Text("${parking.address}, ${parking.district.label}, Lima", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        AppDivider()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            IconBadge(Icons.Filled.DirectionsCar, size = 36.dp)
                            Spacer(Modifier.width(10.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Vehículo asignado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Text(vehicle?.let { "${it.plate} (${it.displayName} ${it.color})" } ?: "Sin vehículo registrado", style = MaterialTheme.typography.titleSmall)
                            }
                            Icon(Icons.Filled.Verified, null, tint = MaterialTheme.colorScheme.primary)
                        }
                        AppDivider()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Programación del espacio", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            TextButton(onClick = onBack) {
                                Text("Modificar horario")
                                Spacer(Modifier.width(4.dp))
                                Icon(Icons.Filled.Edit, null, Modifier.size(16.dp))
                            }
                        }
                        IconInfoRow(Icons.Filled.CalendarToday, "Fecha", Fmt.longDate(request.date))
                        IconInfoRow(Icons.Filled.Schedule, "Horario programado", "${Fmt.time(request.startTime)} — ${Fmt.time(request.endTime)}")
                        IconInfoRow(Icons.Filled.Timelapse, "Duración prevista", Fmt.duration(state.durationMinutes))
                    }
                    AppCard {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text("Desglose económico estimado", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                            StatusPill("Tarifa oficial", tone = Tone.Neutral, dot = false)
                        }
                        Spacer(Modifier.height(6.dp))
                        KeyValueRow("Tarifa base", "${Fmt.money(parking.pricePerHour)} por hora")
                        KeyValueRow("Horas calculadas", Fmt.duration(state.durationMinutes))
                        AppDivider()
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Column(Modifier.weight(1f)) {
                                Text("Importe estimado", style = MaterialTheme.typography.titleSmall)
                                Text("Sujeto a tiempo real en cochera", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Text(Fmt.money(total), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                        }
                        Spacer(Modifier.height(8.dp))
                        InfoBanner("No se cobra nada en este paso. El pago se gestiona según las condiciones del estacionamiento al finalizar la permanencia.")
                    }
                    InfoBanner(
                        title = "Reserva Inmediata con Confirmación",
                        text = "Tu espacio quedará pre-reservado en el sistema con estado Pendiente de Aprobación por el anfitrión.",
                        icon = Icons.Filled.VerifiedUser,
                        tone = Tone.Success,
                    )
                    AppCard(contentPadding = 12.dp) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                Modifier.size(40.dp).clip(CircleShape).background(MaterialTheme.colorScheme.inverseSurface),
                                contentAlignment = Alignment.Center,
                            ) { Text(parking.ownerName.take(2).uppercase(), color = Color.White, style = MaterialTheme.typography.labelLarge) }
                            Spacer(Modifier.width(12.dp))
                            Column(Modifier.weight(1f)) {
                                Text("Anfitrión: ${parking.ownerName}", style = MaterialTheme.typography.titleSmall)
                            }
                            StatusPill("${parking.rating}", tone = Tone.Warning, icon = Icons.Filled.Star)
                        }
                    }
                    PrimaryButton("Confirmar reserva", onClick = vm::confirm, icon = Icons.Filled.CheckCircle, loading = state.isSubmitting)
                    SecondaryButton("Regresar y editar", onClick = onBack, icon = Icons.AutoMirrored.Filled.ArrowBack)
                    Spacer(Modifier.height(8.dp))
                }
            }
        }
    }

    state.created?.let { created ->
        AlertDialog(
            onDismissRequest = {},
            icon = { IconBadge(Icons.Filled.HourglassTop, tone = Tone.Warning, size = 56.dp, circle = true) },
            title = { Text("¡Solicitud enviada!", textAlign = TextAlign.Center) },
            text = {
                Text(
                    "La cochera ${created.parkingName} ha recibido tu solicitud. Te notificaremos en cuanto el anfitrión confirme la plaza.",
                    textAlign = TextAlign.Center,
                )
            },
            confirmButton = {
                PrimaryButton("Entendido", onClick = { onCreated(created.id) })
            },
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        )
    }
    state.error?.let { msg ->
        AlertDialog(
            onDismissRequest = vm::dismissError,
            icon = { IconBadge(Icons.Filled.Error, tone = Tone.Error, circle = true) },
            title = { Text("No se pudo reservar") },
            text = { Text(msg) },
            confirmButton = { TextButton(onClick = vm::dismissError) { Text("Entendido") } },
        )
    }
}

// =============================================================================================
// 3. Reserva Registrada
// =============================================================================================

@Composable
fun ReservationSuccessScreen(onGoReservations: () -> Unit, onGoHome: () -> Unit) {
    val vm: ReservationViewModel = viewModel(factory = appViewModelFactory { c, h -> ReservationViewModel(h, c.useCases) })
    val state by vm.state.collectAsState()
    val clipboard = LocalClipboardManager.current
    var copied by remember { mutableStateOf(false) }

    LaunchedEffect(copied) {
        if (copied) {
            kotlinx.coroutines.delay(2000)
            copied = false
        }
    }

    Scaffold(topBar = { AppTopBar("Reserva Registrada") }) { padding ->
        when (val r = state.reservation) {
            LoadState.Loading -> LoadingState(Modifier.padding(padding))
            is LoadState.Error -> ErrorState(r.message, vm::load, Modifier.padding(padding))
            is LoadState.Ready -> {
                val res = r.data
                Column(
                    Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    horizontalAlignment = Alignment.CenterHorizontally,
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Box(
                            Modifier.size(120.dp).clip(CircleShape)
                                .background(Brush.radialGradient(listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.3f), Color.Transparent)))
                        )
                        Box(
                            Modifier.size(72.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center,
                        ) { Icon(Icons.Filled.CheckCircle, null, tint = Color.White, modifier = Modifier.size(40.dp)) }
                    }
                    Eyebrow("Confirmación de Ingreso")
                    Text("¡Reserva Solicitada con Éxito!", style = MaterialTheme.typography.headlineMedium, textAlign = TextAlign.Center)
                    Text(
                        "Tu solicitud ha sido registrada en el sistema de Parking App.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                    )
                    // Ticket
                    AppCard(contentPadding = 0.dp) {
                        Row(
                            Modifier.fillMaxWidth().background(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f)).padding(16.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Column(Modifier.weight(1f)) {
                                Text("Código de Reserva", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(res.code, style = MaterialTheme.typography.titleLarge, color = MaterialTheme.colorScheme.primary)
                                    IconButton(onClick = { clipboard.setText(AnnotatedString(res.code)); copied = true }) {
                                        Icon(if (copied) Icons.Filled.Check else Icons.Filled.ContentCopy, "Copiar código de reserva", tint = MaterialTheme.colorScheme.primary)
                                    }
                                }
                            }
                            StatusPill(if (res.status.name == "PENDING") "Pendiente de confirmación" else "Confirmada", tone = Tone.Warning)
                        }
                        Column(Modifier.padding(16.dp)) {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(Icons.Filled.LocalParking)
                                Spacer(Modifier.width(12.dp))
                                Column {
                                    Text(res.parkingName, style = MaterialTheme.typography.titleMedium)
                                    Text("${res.parkingAddress}, ${res.district.label}, Lima", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                            }
                            AppDivider()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.DirectionsCar, null, tint = MaterialTheme.colorScheme.primary)
                                Spacer(Modifier.width(8.dp))
                                Column(Modifier.weight(1f)) {
                                    Text(res.vehicle.displayName, style = MaterialTheme.typography.titleSmall)
                                    Text("Vehículo asignado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                }
                                Spacer(Modifier.width(12.dp))
                                Box(
                                    modifier = Modifier.width(120.dp),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    PlateBadge(res.vehicle.plate)
                                }
                            }
                            AppDivider()
                            Row {
                                Column(Modifier.weight(1f)) {
                                    Text("Fecha de reserva", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Fmt.shortDate(res.date) + " " + res.date.year, style = MaterialTheme.typography.titleSmall)
                                }
                                Column(Modifier.weight(1f)) {
                                    Text("Horario (${Fmt.shortDuration(res.durationMinutes)})", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                                    Text(Fmt.timeRange(res), style = MaterialTheme.typography.titleSmall)
                                }
                            }
                            AppDivider()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Importe estimado", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text("PEN ", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                                Text(Fmt.money(res.estimatedTotal), style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
                            }
                        }
                    }
                    AppCard(color = MaterialTheme.colorScheme.surfaceContainerLow, border = false) {
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Filled.Info, null, tint = MaterialTheme.colorScheme.primary)
                            Spacer(Modifier.width(8.dp))
                            Text("Próximos pasos", style = MaterialTheme.typography.titleSmall)
                        }
                        Spacer(Modifier.height(8.dp))
                        NextStep(1, "Recibirás una notificación push cuando el propietario apruebe o confirme tu ingreso vehicular.")
                        NextStep(2, "Podrás revisar el estado en tiempo real, mapas y accesos desde la pestaña Mis reservas.")
                    }
                    PrimaryButton("Ver mis reservas", onClick = onGoReservations, icon = Icons.AutoMirrored.Filled.ReceiptLong)
                    SecondaryButton("Volver al inicio", onClick = onGoHome, icon = Icons.Filled.Home)
                }
            }
        }
    }
}

@Composable
private fun NextStep(number: Int, text: String) {
    Row(Modifier.padding(vertical = 4.dp)) {
        Box(
            Modifier.size(24.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primaryContainer),
            contentAlignment = Alignment.Center,
        ) { Text("$number", style = MaterialTheme.typography.labelMedium, color = Color.White) }
        Spacer(Modifier.width(10.dp))
        Text(text, style = MaterialTheme.typography.bodySmall)
    }
}

