package com.RomeroVictor.myapplication1.presentation.feature.owner

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.AccessTime
import androidx.compose.material.icons.filled.AddAPhoto
import androidx.compose.material.icons.filled.AutoAwesome
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.CloudUpload
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.DeleteForever
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.Garage
import androidx.compose.material.icons.filled.Height
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Map
import androidx.compose.material.icons.filled.PauseCircle
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.RadioButtonChecked
import androidx.compose.material.icons.filled.RadioButtonUnchecked
import androidx.compose.material.icons.filled.Save
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Star
import androidx.compose.material.icons.filled.ToggleOn
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material.icons.filled.WbSunny
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.Amenity
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.ParkingStatus
import com.RomeroVictor.myapplication1.domain.usecase.Field
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.AppDivider
import com.RomeroVictor.myapplication1.presentation.components.AppTopBar
import com.RomeroVictor.myapplication1.presentation.components.DangerButton
import com.RomeroVictor.myapplication1.presentation.components.ErrorState
import com.RomeroVictor.myapplication1.presentation.components.FeatureTag
import com.RomeroVictor.myapplication1.presentation.components.IconBadge
import com.RomeroVictor.myapplication1.presentation.components.ImageBadge
import com.RomeroVictor.myapplication1.presentation.components.InfoBanner
import com.RomeroVictor.myapplication1.presentation.components.LabeledTextField
import com.RomeroVictor.myapplication1.presentation.components.LoadingState
import com.RomeroVictor.myapplication1.presentation.components.ParkingImage
import com.RomeroVictor.myapplication1.presentation.components.PrimaryButton
import com.RomeroVictor.myapplication1.presentation.components.SecondaryButton
import com.RomeroVictor.myapplication1.presentation.components.StatusPill
import com.RomeroVictor.myapplication1.presentation.components.StepProgress
import com.RomeroVictor.myapplication1.presentation.components.Tone
import com.RomeroVictor.myapplication1.presentation.components.TonalButton
import com.RomeroVictor.myapplication1.presentation.components.icon
import com.RomeroVictor.myapplication1.presentation.theme.Success
import com.RomeroVictor.myapplication1.presentation.util.Fmt
import com.RomeroVictor.myapplication1.presentation.util.LoadState
import kotlinx.coroutines.launch

// =============================================================================================
// 5. Detalle de mi Cochera
// =============================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun GarageDetailScreen(onBack: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val vm: GarageViewModel = viewModel(factory = appViewModelFactory { c, h -> GarageViewModel(h, c.useCases) })
    val state by vm.state.collectAsState()

    Scaffold(
        topBar = { AppTopBar("Detalle de mi Cochera", onBack) },
        bottomBar = {
            if (state.garage is LoadState.Ready) {
                Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 8.dp) {
                    Row(Modifier.navigationBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                        DangerButton("Eliminar", onClick = onDelete, icon = Icons.Filled.Delete, modifier = Modifier.weight(1f))
                        PrimaryButton("Editar cochera", onClick = onEdit, icon = Icons.Filled.Edit, modifier = Modifier.weight(1.4f))
                    }
                }
            }
        },
    ) { padding ->
        when (val s = state.garage) {
            LoadState.Loading -> LoadingState(Modifier.padding(padding))
            is LoadState.Error -> ErrorState(s.message, null, Modifier.padding(padding))
            is LoadState.Ready -> {
                val g = s.data
                Column(Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState())) {
                    ParkingImage(g.coverImage, Modifier.fillMaxWidth().height(220.dp)) {
                        Box(Modifier.matchParentSize().background(Brush.verticalGradient(listOf(Color.Transparent, Color.Black.copy(alpha = 0.6f)))))
                        ImageBadge(
                            if (g.isActive) "Activa y visible" else "Pausada",
                            dotColor = if (g.isActive) Success else MaterialTheme.colorScheme.outline,
                            modifier = Modifier.align(Alignment.TopStart).padding(12.dp),
                        )
                        ImageBadge("ID #${g.id.uppercase()}", icon = Icons.Filled.LocalParking, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp))
                        Column(Modifier.align(Alignment.BottomStart).padding(16.dp)) {
                            Text(g.name, style = MaterialTheme.typography.headlineSmall, color = Color.White)
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Verified, null, tint = Color.White, modifier = Modifier.size(14.dp))
                                Spacer(Modifier.width(4.dp))
                                Text("Espacio verificado por soporte", style = MaterialTheme.typography.labelMedium, color = Color.White)
                            }
                        }
                    }
                    Column(Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        AppCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                IconBadge(Icons.Filled.PauseCircle, tone = if (g.isActive) Tone.Neutral else Tone.Warning)
                                Spacer(Modifier.width(12.dp))
                                Column(Modifier.weight(1f)) {
                                    Text("Pausar temporalmente", style = MaterialTheme.typography.titleSmall)
                                    Text(
                                        if (g.isActive) "Visible para nuevos conductores" else "Pausada temporalmente para reservas",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (g.isActive) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.error,
                                    )
                                }
                                Switch(
                                    checked = !g.isActive,
                                    onCheckedChange = { vm.togglePause() },
                                    colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                                )
                            }
                        }
                        AppCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Ubicación registrada", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.primary)
                            }
                            Text(g.address, style = MaterialTheme.typography.titleMedium)
                            Text("${g.district.label}, Lima Metropolitana", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            if (g.accessInstructions.isNotBlank()) {
                                Spacer(Modifier.height(8.dp))
                                InfoBanner(g.accessInstructions)
                            }
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            PriceTile("Tarifa por Hora", Icons.Filled.Schedule, g.pricePerHour, "Cobro fraccionado", Modifier.weight(1f))
                            PriceTile("Tarifa por Día", Icons.Filled.WbSunny, g.pricePerDay, "Jornada de 24 horas", Modifier.weight(1f))
                        }
                        AppCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Horarios y Capacidad", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Icon(Icons.Filled.Tune, null, tint = MaterialTheme.colorScheme.outline)
                            }
                            DetailRow(Icons.Filled.AccessTime, "Lunes a Domingo", if (g.is24Hours) "24 horas continuas" else "${g.openTime} - ${g.closeTime} hrs continuas")
                            DetailRow(Icons.Filled.DirectionsCar, "${g.totalSpots} plazas registradas", "${g.availableSpots} libres ahora • ${g.occupiedSpots} ocupadas")
                            g.maxHeightMeters?.let { DetailRow(Icons.Filled.Height, "Gálibo / Altura máxima", "${Fmt.plainMoney(it)} m") }
                        }
                        Column {
                            Text("Vehículos permitidos", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(8.dp))
                            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                g.vehicleTypes.forEach { FeatureTag(it.label, it.icon) }
                            }
                        }
                        if (g.amenities.isNotEmpty()) {
                            Column {
                                Text("Características activas", style = MaterialTheme.typography.titleSmall)
                                Spacer(Modifier.height(8.dp))
                                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                                    g.amenities.forEach { a ->
                                        Column(
                                            Modifier
                                                .width(104.dp)
                                                .clip(MaterialTheme.shapes.medium)
                                                .background(MaterialTheme.colorScheme.surfaceContainerLowest)
                                                .padding(10.dp),
                                            horizontalAlignment = Alignment.CenterHorizontally,
                                        ) {
                                            IconBadge(a.icon, size = 36.dp)
                                            Spacer(Modifier.height(6.dp))
                                            Text(a.label, style = MaterialTheme.typography.labelMedium, textAlign = TextAlign.Center)
                                        }
                                    }
                                }
                            }
                        }
                        AppCard {
                            Text("Descripción y facilidades", style = MaterialTheme.typography.titleSmall)
                            Spacer(Modifier.height(6.dp))
                            Text(g.description.ifBlank { "Sin descripción" }, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        AppCard {
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Text("Rendimiento Operativo", style = MaterialTheme.typography.titleSmall, modifier = Modifier.weight(1f))
                                Text("Historial total", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                                StatTile(Icons.Filled.CheckCircle, "${g.completedReservations}", "Reservas completadas", Tone.Success, Modifier.weight(1f))
                                StatTile(Icons.Filled.Shield, "${g.incidents}", "Incidencias reportadas", Tone.Primary, Modifier.weight(1f))
                            }
                            AppDivider()
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Filled.Star, null, tint = Color(0xFFFFB300), modifier = Modifier.size(18.dp))
                                Spacer(Modifier.width(6.dp))
                                Text("Calificación promedio", style = MaterialTheme.typography.bodyMedium, modifier = Modifier.weight(1f))
                                Text(if (g.rating > 0) "${g.rating} / 5.0" else "Nuevo", style = MaterialTheme.typography.titleSmall)
                            }
                        }
                        Spacer(Modifier.height(8.dp))
                    }
                }
            }
        }
    }
}

@Composable
private fun PriceTile(label: String, icon: ImageVector, price: Double?, caption: String, modifier: Modifier) {
    AppCard(modifier = modifier, contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(label, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
        }
        Text(price?.let { Fmt.money(it) } ?: "—", style = MaterialTheme.typography.headlineSmall, color = MaterialTheme.colorScheme.primary)
        Text(caption, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
    }
}

@Composable
private fun DetailRow(icon: ImageVector, title: String, subtitle: String) {
    Row(Modifier.padding(top = 10.dp), verticalAlignment = Alignment.CenterVertically) {
        IconBadge(icon, size = 36.dp)
        Spacer(Modifier.width(12.dp))
        Column {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun StatTile(icon: ImageVector, value: String, label: String, tone: Tone, modifier: Modifier) {
    Row(
        modifier.clip(MaterialTheme.shapes.medium).background(MaterialTheme.colorScheme.surfaceContainerLow).padding(10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, tone = tone, size = 32.dp)
        Spacer(Modifier.width(8.dp))
        Column {
            Text(value, style = MaterialTheme.typography.titleLarge)
            Text(label, style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

// =============================================================================================
// 7. Confirmar Eliminación (destino de tipo diálogo)
// =============================================================================================

@Composable
fun DeleteGarageDialog(onDismiss: () -> Unit, onDeleted: () -> Unit) {
    val vm: GarageViewModel = viewModel(factory = appViewModelFactory { c, h -> GarageViewModel(h, c.useCases) })
    val state by vm.state.collectAsState()
    val garage = (state.garage as? LoadState.Ready)?.data

    LaunchedEffect(state.deleted) {
        if (state.deleted) {
            kotlinx.coroutines.delay(1200)
            onDeleted()
        }
    }

    Card(
        shape = MaterialTheme.shapes.extraLarge,
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surfaceContainerLowest),
        modifier = Modifier.fillMaxWidth(),
    ) {
        Column(Modifier.padding(24.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            if (state.deleted) {
                IconBadge(Icons.Filled.CheckCircle, tone = Tone.Success, size = 64.dp, circle = true)
                Spacer(Modifier.height(12.dp))
                Text("Cochera eliminada correctamente", style = MaterialTheme.typography.titleMedium, textAlign = TextAlign.Center)
                Text("Volviendo a Mis cocheras...", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                Spacer(Modifier.height(12.dp))
                CircularProgressIndicator(Modifier.size(24.dp), strokeWidth = 2.dp)
                return@Column
            }
            IconBadge(Icons.Filled.DeleteForever, tone = Tone.Error, size = 64.dp, circle = true)
            Spacer(Modifier.height(12.dp))
            Text("¿Eliminar esta cochera?", style = MaterialTheme.typography.headlineSmall, textAlign = TextAlign.Center)
            Spacer(Modifier.height(6.dp))
            StatusPill(
                garage?.let { "${it.name} (${it.district.label})" } ?: "Cargando...",
                tone = Tone.Neutral,
                icon = Icons.Filled.Garage,
            )
            Spacer(Modifier.height(12.dp))
            Text(
                "Esta acción eliminará el estacionamiento del catálogo público de Lima. No podrás recuperar este registro.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
            )
            Spacer(Modifier.height(12.dp))
            if (state.activeReservations > 0 || state.error != null) {
                InfoBanner(
                    title = "No se puede eliminar todavía",
                    text = state.error ?: "Existen ${state.activeReservations} reservas activas o pendientes. Pausa la cochera y gestiónalas primero.",
                    icon = Icons.Filled.Warning,
                    tone = Tone.Error,
                )
            } else {
                InfoBanner(
                    title = "Verificación del sistema",
                    text = "No existen reservas activas ni pendientes. El espacio puede eliminarse de forma segura.",
                    icon = Icons.Filled.VerifiedUser,
                    tone = Tone.Success,
                )
            }
            Spacer(Modifier.height(16.dp))
            PrimaryButton("Conservar cochera", onClick = onDismiss, icon = Icons.Filled.Garage)
            Spacer(Modifier.height(8.dp))
            DangerButton(
                "Eliminar cochera",
                onClick = vm::delete,
                icon = Icons.Filled.Delete,
                loading = state.isSubmitting,
            )
        }
    }
}

// =============================================================================================
// 6. Editar Cochera
// =============================================================================================

@Composable
fun EditGarageScreen(onBack: () -> Unit) {
    val vm: EditGarageViewModel = viewModel(factory = appViewModelFactory { c, h -> EditGarageViewModel(h, c.useCases.getGarage, c.useCases.validateGarageDraft, c.useCases.updateGarage) })
    val state by vm.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    LaunchedEffect(state.saved, state.error) {
        when {
            state.saved -> { snackbar.showSnackbar("Los cambios de la cochera se guardaron exitosamente."); vm.consumeSaved() }
            state.error != null -> { snackbar.showSnackbar(state.error!!); vm.consumeSaved() }
        }
    }

    Scaffold(
        topBar = { AppTopBar("Editar Cochera", onBack) },
        snackbarHost = { SnackbarHost(snackbar) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 8.dp) {
                Row(Modifier.navigationBarsPadding().padding(16.dp), horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SecondaryButton("Cancelar", onClick = onBack, modifier = Modifier.weight(1f))
                    PrimaryButton(
                        if (state.isSaving) "Guardando..." else "Guardar cambios",
                        onClick = vm::save,
                        icon = Icons.Filled.Save,
                        loading = state.isSaving,
                        modifier = Modifier.weight(1.5f),
                    )
                }
            }
        },
    ) { padding ->
        when (val o = state.original) {
            LoadState.Loading -> LoadingState(Modifier.padding(padding))
            is LoadState.Error -> ErrorState(o.message, null, Modifier.padding(padding))
            is LoadState.Ready -> Column(
                Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                InfoBanner(
                    title = "Modo de edición activa",
                    text = "Modificando ${o.data.name}. Los cambios se actualizarán de inmediato para nuevos conductores.",
                )
                LabeledTextField(
                    label = "Nombre comercial del espacio",
                    value = state.draft.name,
                    onValueChange = { v -> vm.edit { it.copy(name = v) } },
                    leadingIcon = Icons.Filled.Badge,
                    errorText = state.errors["name"],
                )
                LabeledTextField(
                    label = "Descripción y accesos",
                    value = state.draft.description,
                    onValueChange = { v -> vm.edit { it.copy(description = v) } },
                    singleLine = false,
                    minLines = 3,
                )
                LabeledTextField(
                    label = "Dirección física",
                    value = state.draft.address,
                    onValueChange = { v -> vm.edit { it.copy(address = v) } },
                    leadingIcon = Icons.Filled.LocationOn,
                    errorText = state.errors["address"],
                    trailingContent = {
                        IconButton(onClick = { scope.launch { snackbar.showSnackbar("Verificación en mapa disponible próximamente") } }) {
                            Icon(Icons.Filled.Map, "Verificar ubicación en mapa")
                        }
                    },
                )
                GaragePricingSection(state.draft, state.errors, vm::edit)
                GarageScheduleSection(state.draft, vm::edit, state.errors[Field.SCHEDULE])
                // Estado de publicación
                AppCard {
                    FormSectionTitle(Icons.Filled.ToggleOn, "Estado de publicación")
                    Text("Define si tu plaza aparece inmediatamente en el mapa de conductores.", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    Spacer(Modifier.height(10.dp))
                    StatusOption(
                        selected = state.status == ParkingStatus.ACTIVE,
                        icon = Icons.Filled.CheckCircle,
                        title = "Activa y visible",
                        subtitle = "Disponible para reservas ahora",
                        onClick = { vm.setStatus(ParkingStatus.ACTIVE) },
                    )
                    Spacer(Modifier.height(8.dp))
                    StatusOption(
                        selected = state.status == ParkingStatus.PAUSED,
                        icon = Icons.Filled.PauseCircle,
                        title = "En mantenimiento / Pausada",
                        subtitle = "Oculta temporalmente a usuarios",
                        onClick = { vm.setStatus(ParkingStatus.PAUSED) },
                    )
                }
                GarageSpotsSection(state.draft, vm::edit)
                GarageVehiclesSection(state.draft, state.errors, vm::edit)
                AppCard {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(Icons.Filled.PhotoCamera)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text("Fotografías del garaje", style = MaterialTheme.typography.titleSmall)
                            Text("${o.data.imageUrls.size} fotos subidas y verificadas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        TonalButton("Gestionar", onClick = { scope.launch { snackbar.showSnackbar("La carga de fotos (S3) llegará en la próxima versión") } }, height = 36.dp)
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
        }
    }
}

@Composable
private fun StatusOption(selected: Boolean, icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .background(if (selected) MaterialTheme.colorScheme.secondaryContainer else MaterialTheme.colorScheme.surface)
            .clickable(onClick = onClick)
            .padding(14.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(icon, null, tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary)
        Spacer(Modifier.width(10.dp))
        Column(Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.titleSmall)
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Icon(
            if (selected) Icons.Filled.RadioButtonChecked else Icons.Filled.RadioButtonUnchecked,
            null,
            tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.secondary,
        )
    }
}

// =============================================================================================
// 3. Publicar Cochera (paso 1)  /  4. Características de Cochera (paso 2)
// =============================================================================================

@Composable
fun PublishStep1Screen(vm: PublishGarageViewModel, onCancel: () -> Unit, onContinue: () -> Unit) {
    val state by vm.state.collectAsState()
    Scaffold(
        topBar = { AppTopBar("Publicar Cochera", onCancel) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 8.dp) {
                Row(Modifier.navigationBarsPadding().padding(16.dp), verticalAlignment = Alignment.CenterVertically) {
                    TextButton(onClick = onCancel) { Text("Cancelar") }
                    Spacer(Modifier.width(8.dp))
                    PrimaryButton(
                        "Continuar al Paso 2",
                        onClick = { if (vm.validateStep1()) onContinue() },
                        trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                        modifier = Modifier.weight(1f),
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StepProgress("Paso 1 de 2", "Información básica del espacio", 0.5f, trailing = "50% completado")
            GarageBasicsSection(state.draft, state.errors, vm::edit)
            GaragePricingSection(state.draft, state.errors, vm::edit)
            GarageScheduleSection(state.draft, vm::edit, state.errors[Field.SCHEDULE])
            GarageSpotsSection(state.draft, vm::edit)
            GarageVehiclesSection(state.draft, state.errors, vm::edit)
            InfoBanner(
                title = "Geolocalización optimizada",
                text = "En el siguiente paso podrás configurar servicios, condiciones de acceso y previsualizar tu publicación.",
                icon = Icons.Filled.Map,
            )
            Spacer(Modifier.height(8.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PublishStep2Screen(vm: PublishGarageViewModel, onBack: () -> Unit, onPublished: (Parking) -> Unit) {
    val state by vm.state.collectAsState()
    val d = state.draft
    LaunchedEffect(state.published) { state.published?.let(onPublished) }

    Scaffold(
        topBar = { AppTopBar("Publicar Cochera", onBack) },
        bottomBar = {
            Surface(color = MaterialTheme.colorScheme.surfaceContainerLowest, shadowElevation = 8.dp) {
                Column(Modifier.navigationBarsPadding().padding(16.dp)) {
                    PrimaryButton(
                        if (state.isPublishing) "Publicando espacio..." else "Publicar cochera",
                        onClick = vm::publish,
                        icon = Icons.Filled.CloudUpload,
                        loading = state.isPublishing,
                    )
                    Spacer(Modifier.height(6.dp))
                    Text(
                        "Al publicar, aceptas los Términos de servicio para anfitriones en Lima.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StepProgress("Paso 2 de 2", "Características y verificación", 1f)
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Garage)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(d.name, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "${d.district.label} • ${d.spots} ${if (d.spots == 1) "espacio" else "espacios"} • S/ ${d.pricePerHour}/h",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                        )
                    }
                    IconButton(onClick = onBack) { Icon(Icons.Filled.Edit, "Modificar datos del paso anterior", tint = MaterialTheme.colorScheme.primary) }
                }
            }
            // Amenidades
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Servicios y seguridad", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusPill("${d.amenities.size} activos", tone = Tone.Primary, dot = false)
            }
            AppCard(contentPadding = 8.dp) {
                Amenity.entries.filter { it != Amenity.EV_CHARGER && it != Amenity.REMOTE_ACCESS }.forEachIndexed { i, a ->
                    if (i > 0) AppDivider()
                    Row(Modifier.fillMaxWidth().clickable {
                        vm.edit { it.copy(amenities = if (a in it.amenities) it.amenities - a else it.amenities + a) }
                    }.padding(8.dp), verticalAlignment = Alignment.CenterVertically) {
                        IconBadge(a.icon, tone = if (a in d.amenities) Tone.Primary else Tone.Neutral, size = 36.dp)
                        Spacer(Modifier.width(12.dp))
                        Column(Modifier.weight(1f)) {
                            Text(a.label, style = MaterialTheme.typography.titleSmall)
                            Text(a.description, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        }
                        Switch(
                            checked = a in d.amenities,
                            onCheckedChange = { on -> vm.edit { it.copy(amenities = if (on) it.amenities + a else it.amenities - a) } },
                            colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                        )
                    }
                }
            }
            // Condiciones de acceso
            Text("Condiciones de acceso", style = MaterialTheme.typography.titleMedium)
            LabeledTextField(
                label = "Instrucciones para el conductor",
                value = d.accessInstructions,
                onValueChange = { v -> vm.edit { it.copy(accessInstructions = v) } },
                placeholder = "Ej: Tocar el timbre del dpto 101 o accionar sensor en reja",
                leadingIcon = Icons.Filled.Info,
                singleLine = false,
                minLines = 2,
                errorText = state.errors["instructions"],
                supportingText = "Estas indicaciones se compartirán al conductor solo cuando su reserva esté confirmada.",
                labelTrailing = { Text("Requerido", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.error) },
            )
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Height)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Gálibo / Altura máxima", style = MaterialTheme.typography.titleSmall)
                        Text("Importante para SUVs y camionetas", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    LabeledTextField(
                        label = "",
                        value = d.maxHeight,
                        onValueChange = { v -> vm.edit { it.copy(maxHeight = v.filter { c -> c.isDigit() || c == '.' }) } },
                        suffix = "m",
                        keyboardType = androidx.compose.ui.text.input.KeyboardType.Decimal,
                        modifier = Modifier.width(110.dp),
                    )
                }
            }
            // Fotos (próximamente)
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Fotografías del estacionamiento", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusPill("Pronto", tone = Tone.Warning, dot = false)
            }
            Column(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.large)
                    .border(2.dp, MaterialTheme.colorScheme.outlineVariant, MaterialTheme.shapes.large)
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                IconBadge(Icons.Filled.AddAPhoto, size = 56.dp, circle = true)
                Spacer(Modifier.height(8.dp))
                Text("Área para capturar fachada e interior", style = MaterialTheme.typography.titleSmall)
                Text(
                    "En la próxima versión podrás subir fotos tomadas al instante con tu cámara para atraer 3x más conductores.",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    textAlign = TextAlign.Center,
                )
                Spacer(Modifier.height(8.dp))
                StatusPill("Verificación visual automática", tone = Tone.Primary, icon = Icons.Filled.AutoAwesome)
            }
            // Vista previa
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text("Vista previa de la publicación", style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                StatusPill("Listado en vivo", tone = Tone.Success)
            }
            AppCard(contentPadding = 0.dp) {
                ParkingImage(null, Modifier.fillMaxWidth().height(130.dp)) {
                    ImageBadge("${d.spots} disponible${if (d.spots > 1) "s" else ""}", dotColor = Success, modifier = Modifier.align(Alignment.TopStart).padding(12.dp))
                    ImageBadge("S/ ${d.pricePerHour} / hora", dark = true, modifier = Modifier.align(Alignment.TopEnd).padding(12.dp))
                    if (d.maxHeight.isNotBlank()) {
                        ImageBadge("Gálibo ${d.maxHeight} m", icon = Icons.Filled.Height, modifier = Modifier.align(Alignment.BottomStart).padding(12.dp))
                    }
                }
                Column(Modifier.padding(16.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(d.name, style = MaterialTheme.typography.titleMedium, modifier = Modifier.weight(1f))
                        StatusPill("Nuevo", tone = Tone.Warning, icon = Icons.Filled.Star)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Filled.LocationOn, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                        Text("${d.district.label} • ${d.address}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    Spacer(Modifier.height(8.dp))
                    FlowRow(horizontalArrangement = Arrangement.spacedBy(6.dp), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        d.amenities.take(3).forEach { FeatureTag(it.label, it.icon) }
                    }
                }
            }
            state.error?.let { InfoBanner(it, tone = Tone.Error, icon = Icons.Filled.Warning) }
            Spacer(Modifier.height(8.dp))
        }
    }
}
