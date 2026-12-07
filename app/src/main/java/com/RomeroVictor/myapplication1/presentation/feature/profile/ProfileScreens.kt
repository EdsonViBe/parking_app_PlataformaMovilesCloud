package com.RomeroVictor.myapplication1.presentation.feature.profile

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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.Logout
import androidx.compose.material.icons.automirrored.filled.OpenInNew
import androidx.compose.material.icons.filled.AddLocationAlt
import androidx.compose.material.icons.filled.AssignmentTurnedIn
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.Call
import androidx.compose.material.icons.filled.CarRental
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.ColorLens
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Edit
import androidx.compose.material.icons.filled.EventAvailable
import androidx.compose.material.icons.filled.Gavel
import androidx.compose.material.icons.filled.HelpCenter
import androidx.compose.material.icons.filled.History
import androidx.compose.material.icons.filled.Hub
import androidx.compose.material.icons.filled.Info
import androidx.compose.material.icons.filled.Language
import androidx.compose.material.icons.filled.LightMode
import androidx.compose.material.icons.filled.LockReset
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.ManageAccounts
import androidx.compose.material.icons.filled.Palette
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhonelinkRing
import androidx.compose.material.icons.filled.PhotoCamera
import androidx.compose.material.icons.filled.Pin
import androidx.compose.material.icons.filled.Policy
import androidx.compose.material.icons.filled.PowerSettingsNew
import androidx.compose.material.icons.filled.SavedSearch
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Security
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.Smartphone
import androidx.compose.material.icons.filled.Straighten
import androidx.compose.material.icons.filled.SwapHoriz
import androidx.compose.material.icons.filled.Sync
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.TouchApp
import androidx.compose.material.icons.filled.Tune
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material.icons.outlined.Notifications
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.model.VehicleType
import com.RomeroVictor.myapplication1.domain.usecase.Field
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.AppTopBar
import com.RomeroVictor.myapplication1.presentation.components.BrandLogo
import com.RomeroVictor.myapplication1.presentation.components.ConfirmDialog
import com.RomeroVictor.myapplication1.presentation.components.DangerButton
import com.RomeroVictor.myapplication1.presentation.components.IconBadge
import com.RomeroVictor.myapplication1.presentation.components.InfoBanner
import com.RomeroVictor.myapplication1.presentation.components.InitialsAvatar
import com.RomeroVictor.myapplication1.presentation.components.LabeledTextField
import com.RomeroVictor.myapplication1.presentation.components.PrimaryButton
import com.RomeroVictor.myapplication1.presentation.components.SecondaryButton
import com.RomeroVictor.myapplication1.presentation.components.SelectableChip
import com.RomeroVictor.myapplication1.presentation.components.StatusPill
import com.RomeroVictor.myapplication1.presentation.components.Tone
import com.RomeroVictor.myapplication1.presentation.components.TonalButton
import com.RomeroVictor.myapplication1.presentation.theme.Success
import com.RomeroVictor.myapplication1.presentation.util.Fmt
import kotlinx.coroutines.launch

@Composable
private fun profileViewModel(): ProfileViewModel = viewModel(
    factory = appViewModelFactory { c, _ ->
        ProfileViewModel(c.useCases, c.preferences)
    }
)

// =============================================================================================
// 1. Mi perfil (pestaña, ambos roles)
// =============================================================================================

@Composable
fun ProfileScreen(
    onEditProfile: () -> Unit,
    onVehicle: () -> Unit,
    onSwitchMode: () -> Unit,
    onSettings: () -> Unit,
    onLoggedOut: () -> Unit,
) {
    val vm = profileViewModel()
    val state by vm.state.collectAsState()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val isOwner = state.role == UserRole.OWNER
    val user = state.user

    LaunchedEffect(state.loggedOut) { if (state.loggedOut) onLoggedOut() }

    Scaffold(
        topBar = {
            AppTopBar("Mi Perfil") {
                IconButton(onClick = { scope.launch { snackbar.showSnackbar("No tienes notificaciones nuevas") } }) {
                    Icon(Icons.Outlined.Notifications, "Notificaciones")
                }
                BrandLogo(size = 32.dp, modifier = Modifier.padding(end = 12.dp))
            }
        },
        snackbarHost = { SnackbarHost(snackbar) },
    ) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp),
        ) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Success))
                Spacer(Modifier.width(6.dp))
                Text("Sincronizado", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant, modifier = Modifier.weight(1f))
                if (user?.isVerified == true) StatusPill("Verificado", tone = Tone.Primary, icon = Icons.Filled.Shield)
            }
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box {
                        InitialsAvatar(user?.initials ?: "?", size = 72.dp)
                        Box(
                            Modifier.align(Alignment.BottomEnd).size(26.dp).clip(CircleShape).background(MaterialTheme.colorScheme.surfaceContainerLowest).padding(3.dp),
                            contentAlignment = Alignment.Center,
                        ) {
                            Icon(if (isOwner) Icons.Filled.Warehouse else Icons.Filled.DirectionsCar, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                        }
                    }
                    Spacer(Modifier.width(16.dp))
                    Column {
                        Text(user?.fullName.orEmpty(), style = MaterialTheme.typography.titleLarge)
                        Text(user?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                        Text("+51 ${Fmt.phone(user?.phone.orEmpty())}", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(12.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    StatusPill(if (isOwner) "Modo Propietario" else "Modo Conductor", tone = Tone.Success)
                    Spacer(Modifier.weight(1f))
                    TonalButton("Editar perfil", onClick = onEditProfile, icon = Icons.Filled.Edit, height = 36.dp)
                }
            }
            // Banner de cambio de modo
            Row(
                Modifier
                    .fillMaxWidth()
                    .clip(MaterialTheme.shapes.extraLarge)
                    .background(Brush.linearGradient(listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)))
                    .clickable(onClick = onSwitchMode)
                    .padding(16.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(44.dp).clip(CircleShape).background(Color.White.copy(alpha = 0.2f)), contentAlignment = Alignment.Center) {
                    Icon(if (isOwner) Icons.Filled.DirectionsCar else Icons.Filled.Warehouse, null, tint = Color.White)
                }
                Spacer(Modifier.width(12.dp))
                Column(Modifier.weight(1f)) {
                    Text(
                        if (isOwner) "¿Necesitas estacionar?" else "¿Tienes un espacio libre?",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                    Text(if (isOwner) "Modo Conductor" else "Modo Propietario", style = MaterialTheme.typography.titleMedium, color = Color.White)
                    Text(
                        if (isOwner) "Busca y reserva cocheras seguras en Lima." else "Publica y administra tus cocheras vacías en Lima con reserva instantánea.",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color.White.copy(alpha = 0.85f),
                    )
                }
                Icon(Icons.Filled.SwapHoriz, null, tint = Color.White)
            }
            // Métricas
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                if (isOwner) {
                    ProfileMetric(Icons.Filled.Warehouse, "Cocheras", "${state.garagesCount} registradas", Modifier.weight(1f))
                    ProfileMetric(Icons.Filled.EventAvailable, "Reservas hechas", "${state.driverReservations.size}", Modifier.weight(1f))
                } else {
                    ProfileMetric(Icons.Filled.Schedule, "Estacionado", "${state.parkedHours} hrs", Modifier.weight(1f))
                    ProfileMetric(Icons.Filled.SavedSearch, "Lugares Guardados", "${state.favoritesCount} spots", Modifier.weight(1f))
                }
            }
            AppCard(contentPadding = 4.dp) {
                val vehicle = user?.vehicle
                SettingsRow(
                    Icons.Filled.DirectionsCar,
                    "Mi vehículo",
                    vehicle?.let { "${it.displayName} · ${it.plate}" } ?: "Agrégalo para poder reservar cocheras",
                    badge = if (vehicle == null) "Pendiente" else null,
                    onClick = onVehicle,
                )
                RowDivider()
                SettingsRow(Icons.Filled.Settings, "Configuración y sesión", "Seguridad, accesos directos y notificaciones", onClick = onSettings)
                RowDivider()
                SettingsRow(Icons.Filled.Badge, "Información personal", "Documentos de identidad y placas registradas", badge = "DNI", onClick = onEditProfile)
                RowDivider()
                SettingsRow(Icons.Filled.Gavel, "Términos y condiciones", "Políticas del servicio metropolitano de Lima") {
                    scope.launch { snackbar.showSnackbar("Términos y condiciones: parking.pe/terminos") }
                }
                RowDivider()
                SettingsRow(Icons.Filled.HelpCenter, "Ayuda y soporte técnico", "Atención 24/7 y preguntas frecuentes") {
                    scope.launch { snackbar.showSnackbar("Escríbenos a soporte@parking.pe") }
                }
            }
            DangerButton("Cerrar sesión", onClick = { confirmLogout = true }, icon = Icons.AutoMirrored.Filled.Logout, loading = state.isWorking)
            Text(
                "Versión 1.0.0 — Lima, PE",
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.outline,
                modifier = Modifier.align(Alignment.CenterHorizontally),
            )
        }
    }

    if (confirmLogout) LogoutDialog(onConfirm = { confirmLogout = false; vm.logout() }, onDismiss = { confirmLogout = false })
}

@Composable
private fun LogoutDialog(onConfirm: () -> Unit, onDismiss: () -> Unit) {
    ConfirmDialog(
        icon = Icons.AutoMirrored.Filled.Logout,
        title = "¿Cerrar sesión?",
        message = "Tendrás que volver a ingresar tus credenciales para acceder a tus reservas y datos de cochera.",
        confirmText = "Salir",
        destructive = true,
        onConfirm = onConfirm,
        onDismiss = onDismiss,
    )
}

@Composable
private fun ProfileMetric(icon: ImageVector, label: String, value: String, modifier: Modifier) {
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
private fun RowDivider() = HorizontalDivider(Modifier.padding(horizontal = 12.dp), color = MaterialTheme.colorScheme.outlineVariant.copy(alpha = 0.4f))

@Composable
private fun SettingsRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    badge: String? = null,
    trailing: (@Composable () -> Unit)? = null,
    onClick: (() -> Unit)? = null,
) {
    Row(
        Modifier
            .fillMaxWidth()
            .then(if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier)
            .padding(12.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        IconBadge(icon, tone = Tone.Neutral, size = 38.dp)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(title, style = MaterialTheme.typography.titleSmall)
                if (badge != null) {
                    Spacer(Modifier.width(6.dp))
                    StatusPill(badge, tone = Tone.Primary, dot = false)
                }
            }
            Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        when {
            trailing != null -> trailing()
            onClick != null -> Icon(Icons.Filled.ChevronRight, null, tint = MaterialTheme.colorScheme.outline)
        }
    }
}

// =============================================================================================
// 2. Editar perfil
// =============================================================================================

@Composable
fun EditProfileScreen(onBack: () -> Unit) {
    val vm: EditProfileViewModel = viewModel(factory = appViewModelFactory { c, _ -> EditProfileViewModel(c.useCases.observeSession, c.useCases.updateProfile) })
    val state by vm.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }
    var showSyncBanner by rememberSaveable { mutableStateOf(true) }

    LaunchedEffect(state.saved, state.error) {
        if (state.saved) snackbar.showSnackbar("¡Perfil actualizado con éxito!")
        state.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(topBar = { AppTopBar("Editar Perfil", onBack) }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (showSyncBanner) {
                AppCard(color = MaterialTheme.colorScheme.secondaryContainer, border = false, contentPadding = 12.dp) {
                    Row(verticalAlignment = Alignment.Top) {
                        Icon(Icons.Filled.CheckCircle, null, tint = MaterialTheme.colorScheme.primary)
                        Spacer(Modifier.width(10.dp))
                        Column(Modifier.weight(1f)) {
                            Text(if (state.saved) "¡Perfil actualizado con éxito!" else "Información sincronizada", style = MaterialTheme.typography.titleSmall)
                            Text("Tus datos vehiculares y de contacto están al día con la red de cocheras.", style = MaterialTheme.typography.bodySmall)
                        }
                        IconButton(onClick = { showSyncBanner = false }, modifier = Modifier.size(24.dp)) {
                            Icon(Icons.Filled.Check, "Cerrar notificación", Modifier.size(16.dp))
                        }
                    }
                }
            }
            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Box {
                    InitialsAvatar(
                        state.fullName.split(" ").filter { it.isNotBlank() }.take(2).joinToString("") { it.first().uppercase() }.ifBlank { "?" },
                        size = 96.dp,
                    )
                    Box(
                        Modifier.align(Alignment.BottomEnd).size(34.dp).clip(CircleShape).background(MaterialTheme.colorScheme.primary)
                            .border(2.dp, MaterialTheme.colorScheme.surface, CircleShape),
                        contentAlignment = Alignment.Center,
                    ) { Icon(Icons.Filled.PhotoCamera, "Cambiar foto de perfil", tint = Color.White, modifier = Modifier.size(18.dp)) }
                }
                Spacer(Modifier.height(8.dp))
                StatusPill("Usuario Verificado", tone = Tone.Primary, icon = Icons.Filled.Verified)
            }
            LabeledTextField(
                label = "Nombre completo",
                value = state.fullName,
                onValueChange = vm::onName,
                placeholder = "Nombres y Apellidos",
                leadingIcon = Icons.Filled.Person,
                errorText = state.errors["name"],
                supportingText = "Tal como figura en tu DNI",
            )
            LabeledTextField(
                label = "Correo electrónico",
                value = state.email,
                onValueChange = vm::onEmail,
                placeholder = "tu.correo@ejemplo.com",
                leadingIcon = Icons.Filled.Mail,
                keyboardType = KeyboardType.Email,
                errorText = state.errors["email"],
                supportingText = "Correo verificado para boletas y tickets electrónicos",
                trailingContent = { Icon(Icons.Filled.Verified, "Correo verificado", tint = MaterialTheme.colorScheme.primary) },
            )
            LabeledTextField(
                label = "Número telefónico",
                value = state.phone,
                onValueChange = vm::onPhone,
                placeholder = "900 000 000",
                leadingIcon = Icons.Filled.Call,
                prefix = "+51",
                keyboardType = KeyboardType.Phone,
                errorText = state.errors["phone"],
                supportingText = "Utilizado para avisos SMS de tiempo por vencer y reservas",
            )
            InfoBanner(
                "Los cambios se actualizarán en tu cuenta y en las solicitudes de reserva activas en San Isidro, Miraflores y distritos metropolitanos.",
                icon = Icons.Filled.Sync,
            )
            InfoBanner(
                title = "Seguridad y credenciales",
                text = "Para cambio de contraseña o seguridad avanzada, contacta con soporte o utiliza la recuperación de acceso oficial.",
                icon = Icons.Filled.Security,
                tone = Tone.Neutral,
            )
            PrimaryButton(if (state.isSaving) "Guardando..." else "Guardar cambios", onClick = vm::save, icon = Icons.Filled.Check, loading = state.isSaving)
            SecondaryButton("Cancelar", onClick = onBack)
        }
    }
}

// =============================================================================================
// 3. Cambiar modo de usuario
// =============================================================================================

@Composable
fun SwitchModeScreen(onBack: () -> Unit, onSwitched: (UserRole) -> Unit) {
    val vm = profileViewModel()
    val state by vm.state.collectAsState()
    val current = state.role
    var selected by rememberSaveable { mutableStateOf<UserRole?>(null) }
    val target = selected ?: if (current == UserRole.DRIVER) UserRole.OWNER else UserRole.DRIVER

    LaunchedEffect(state.switchedTo) { state.switchedTo?.let(onSwitched) }

    Scaffold(topBar = { AppTopBar("Cambiar Modo de Usuario", onBack) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StatusPill("Perfil dual unificado", tone = Tone.Primary, icon = Icons.Filled.SyncAlt)
            Text("¿Cómo deseas operar hoy?", style = MaterialTheme.typography.headlineMedium)
            Text(
                "Alterna tu experiencia entre buscar estacionamientos seguros o monetizar tus espacios libres en Lima.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
            ModeCard(
                icon = Icons.Filled.DirectionsCar,
                title = "Modo Conductor",
                subtitle = "Uso diario y movilidad urbana",
                features = listOf(
                    Icons.Filled.Search to "Buscar cocheras disponibles en tiempo real en Lima metropolitana.",
                    Icons.Filled.EventAvailable to "Crear y programar reservas de estacionamiento al instante.",
                    Icons.Filled.History to "Consultar historial de reservas y seguimiento activo de estancias.",
                ),
                inUse = current == UserRole.DRIVER,
                selected = target == UserRole.DRIVER,
                onClick = { selected = UserRole.DRIVER },
            )
            ModeCard(
                icon = Icons.Filled.Warehouse,
                title = "Modo Propietario",
                subtitle = "Gestión y arriendo de cocheras",
                features = listOf(
                    Icons.Filled.AddLocationAlt to "Publicar cocheras y plazas de parqueo en tu zona o edificio.",
                    Icons.Filled.Tune to "Administrar espacios libres, horarios de acceso y tarifas por hora.",
                    Icons.Filled.AssignmentTurnedIn to "Gestionar solicitudes de reservas recibidas de conductores.",
                ),
                inUse = current == UserRole.OWNER,
                selected = target == UserRole.OWNER,
                onClick = { selected = UserRole.OWNER },
            )
            InfoBanner(
                title = "Transición instantánea y segura",
                text = "El cambio conserva tu sesión, vehículos y credenciales. La navegación inferior se adaptará automáticamente.",
                icon = Icons.Filled.VerifiedUser,
                tone = Tone.Success,
            )
            state.error?.let { InfoBanner(it, tone = Tone.Error) }
            PrimaryButton(
                text = when {
                    state.isWorking -> "Cambiando entorno..."
                    target == current -> "Mantener ${if (current == UserRole.DRIVER) "Modo Conductor" else "Modo Propietario"}"
                    target == UserRole.OWNER -> "Activar Modo Propietario"
                    else -> "Activar Modo Conductor"
                },
                onClick = { if (target == current) onBack() else vm.switchRole(target) },
                icon = Icons.Filled.SwapHoriz,
                loading = state.isWorking,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.LockReset, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Puedes regresar al modo anterior en cualquier momento", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.outline)
            }
        }
    }
}

@Composable
private fun ModeCard(
    icon: ImageVector,
    title: String,
    subtitle: String,
    features: List<Pair<ImageVector, String>>,
    inUse: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
) {
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(MaterialTheme.colorScheme.surfaceContainerLowest)
            .border(
                if (selected) 2.dp else 1.dp,
                if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.outlineVariant,
                MaterialTheme.shapes.extraLarge,
            )
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, tone = if (selected) Tone.Primary else Tone.Neutral, size = 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleMedium)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            when {
                inUse -> StatusPill("En uso", tone = Tone.Success, icon = Icons.Filled.CheckCircle)
                selected -> StatusPill("Seleccionado", tone = Tone.Primary, icon = Icons.Filled.CheckCircle)
                else -> StatusPill("Disponible", tone = Tone.Neutral, icon = Icons.Filled.TouchApp)
            }
        }
        Spacer(Modifier.height(10.dp))
        features.forEach { (fIcon, text) ->
            Row(Modifier.padding(vertical = 4.dp), verticalAlignment = Alignment.CenterVertically) {
                IconBadge(fIcon, tone = Tone.Primary, size = 28.dp)
                Spacer(Modifier.width(10.dp))
                Text(text, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}

// =============================================================================================
// 4. Configuración y sesión
// =============================================================================================

@Composable
fun SettingsScreen(onBack: () -> Unit, onSwitchMode: () -> Unit, onLoggedOut: () -> Unit) {
    val vm = profileViewModel()
    val state by vm.state.collectAsState()
    var confirmLogout by rememberSaveable { mutableStateOf(false) }
    val snackbar = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()
    val user = state.user

    LaunchedEffect(state.loggedOut) { if (state.loggedOut) onLoggedOut() }

    Scaffold(topBar = { AppTopBar("Configuración y Sesión", onBack) }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            AppCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    InitialsAvatar(user?.initials ?: "?", size = 48.dp)
                    Spacer(Modifier.width(12.dp))
                    Column(Modifier.weight(1f)) {
                        Text(user?.fullName.orEmpty(), style = MaterialTheme.typography.titleMedium)
                        Text(user?.email.orEmpty(), style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill("Activo", tone = Tone.Success)
                }
            }
            SettingsGroup(Icons.Filled.ManageAccounts, "Información de la cuenta") {
                SettingsRow(Icons.Filled.Badge, "ID de usuario", "#${user?.id?.uppercase().orEmpty()}", trailing = {
                    StatusPill("Verificada", tone = Tone.Primary, icon = Icons.Filled.Verified)
                })
                RowDivider()
                SettingsRow(
                    if (state.role == UserRole.OWNER) Icons.Filled.Warehouse else Icons.Filled.DirectionsCar,
                    "Modo actual",
                    if (state.role == UserRole.OWNER) "Propietario" else "Conductor",
                    trailing = { TonalButton("Cambiar", onClick = onSwitchMode, trailingIcon = Icons.Filled.SwapHoriz, height = 34.dp) },
                )
                RowDivider()
                SettingsRow(Icons.Filled.Security, "Sesión activa", "Token JWT sincronizado en este dispositivo", trailing = {
                    Icon(Icons.Filled.PhonelinkRing, null, tint = MaterialTheme.colorScheme.primary)
                })
            }
            SettingsGroup(Icons.Filled.Palette, "Preferencias visuales y de uso") {
                SettingsRow(Icons.Filled.LightMode, "Tema de la aplicación", if (state.darkTheme) "Oscuro" else "Claro (Predeterminado)", trailing = {
                    Switch(
                        checked = state.darkTheme,
                        onCheckedChange = vm::setDarkTheme,
                        colors = SwitchDefaults.colors(checkedTrackColor = MaterialTheme.colorScheme.primary),
                    )
                })
                RowDivider()
                SettingsRow(Icons.Filled.Language, "Idioma", "Español (Perú)") {
                    scope.launch { snackbar.showSnackbar("Por ahora la app solo está disponible en español") }
                }
                RowDivider()
                SettingsRow(Icons.Filled.Straighten, "Unidades de distancia", "Metros y kilómetros", trailing = {
                    Text("m / km", style = MaterialTheme.typography.labelLarge, color = MaterialTheme.colorScheme.primary)
                })
            }
            SettingsGroup(Icons.Filled.Info, "Acerca de Parking App") {
                SettingsRow(Icons.Filled.Smartphone, "Versión de la aplicación", "v1.0.0", trailing = {
                    StatusPill("Oficial", tone = Tone.Neutral, dot = false)
                })
                RowDivider()
                SettingsRow(Icons.Filled.Policy, "Términos del servicio y privacidad", "Documento legal y uso de datos", trailing = {
                    Icon(Icons.AutoMirrored.Filled.OpenInNew, null, tint = MaterialTheme.colorScheme.outline)
                }) { scope.launch { snackbar.showSnackbar("parking.pe/terminos") } }
                RowDivider()
                SettingsRow(Icons.Filled.Hub, "Servicio y estado", "Operativo en Lima Metropolitana", trailing = {
                    Box(Modifier.size(10.dp).clip(CircleShape).background(Success))
                })
            }
            AppCard(color = MaterialTheme.colorScheme.errorContainer.copy(alpha = 0.4f), border = false) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.AutoMirrored.Filled.Logout, null, tint = MaterialTheme.colorScheme.error)
                    Spacer(Modifier.width(10.dp))
                    Column {
                        Text("Finalizar sesión activa", style = MaterialTheme.typography.titleSmall)
                        Text("Mantén segura tu cuenta al compartir el dispositivo", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                }
                Spacer(Modifier.height(12.dp))
                DangerButton("Cerrar sesión", onClick = { confirmLogout = true }, icon = Icons.Filled.PowerSettingsNew, filled = true, loading = state.isWorking)
            }
        }
    }

    if (confirmLogout) {
        ConfirmDialog(
            icon = Icons.AutoMirrored.Filled.Logout,
            title = "¿Deseas cerrar tu sesión?",
            message = "Deberás ingresar nuevamente con tu correo y contraseña para acceder a tus reservas y cocheras.",
            confirmText = "Cerrar sesión",
            destructive = true,
            onConfirm = { confirmLogout = false; vm.logout() },
            onDismiss = { confirmLogout = false },
        )
    }
}

// =============================================================================================
// 5. Mi vehículo
// =============================================================================================

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun VehicleScreen(onBack: () -> Unit) {
    val vm: VehicleViewModel = viewModel(factory = appViewModelFactory { c, _ -> VehicleViewModel(c.useCases.observeSession, c.useCases.updateVehicle) })
    val state by vm.state.collectAsState()
    val snackbar = remember { SnackbarHostState() }

    LaunchedEffect(state.saved, state.error) {
        if (state.saved) snackbar.showSnackbar("¡Vehículo guardado!")
        state.error?.let { snackbar.showSnackbar(it) }
    }

    Scaffold(topBar = { AppTopBar("Mi vehículo", onBack) }, snackbarHost = { SnackbarHost(snackbar) }) { padding ->
        Column(
            Modifier.padding(padding).fillMaxSize().imePadding().verticalScroll(rememberScrollState()).padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            if (state.isNew) {
                InfoBanner(
                    title = "Registra tu vehículo",
                    text = "El propietario de la cochera verá la marca, el modelo y la placa en tu solicitud de reserva.",
                    icon = Icons.Filled.Info,
                )
            }
            Text("Tipo de vehículo", style = MaterialTheme.typography.titleSmall)
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                VehicleType.entries.forEach { t ->
                    SelectableChip(t.label, selected = state.type == t, onClick = { vm.onType(t) })
                }
            }
            LabeledTextField(
                label = "Marca",
                value = state.brand,
                onValueChange = vm::onBrand,
                placeholder = "Ej. Toyota",
                leadingIcon = Icons.Filled.DirectionsCar,
                errorText = state.errors[Field.BRAND],
            )
            LabeledTextField(
                label = "Modelo",
                value = state.model,
                onValueChange = vm::onModel,
                placeholder = "Ej. RAV4",
                leadingIcon = Icons.Filled.CarRental,
                errorText = state.errors[Field.MODEL],
            )
            LabeledTextField(
                label = "Placa",
                value = state.plate,
                onValueChange = vm::onPlate,
                placeholder = "ABC-123",
                leadingIcon = Icons.Filled.Pin,
                errorText = state.errors[Field.PLATE],
                supportingText = "Tal como figura en la placa de rodaje",
            )
            LabeledTextField(
                label = "Color",
                value = state.color,
                onValueChange = vm::onColor,
                placeholder = "Ej. Gris plata",
                leadingIcon = Icons.Filled.ColorLens,
                errorText = state.errors[Field.COLOR],
            )
            PrimaryButton(
                if (state.isSaving) "Guardando..." else if (state.isNew) "Registrar vehículo" else "Guardar cambios",
                onClick = vm::save,
                icon = Icons.Filled.Check,
                loading = state.isSaving,
            )
            SecondaryButton("Volver", onClick = onBack)
        }
    }
}

@Composable
private fun SettingsGroup(icon: ImageVector, title: String, content: @Composable () -> Unit) {
    Column {
        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.padding(bottom = 8.dp)) {
            Icon(icon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(18.dp))
            Spacer(Modifier.width(6.dp))
            Text(title, style = MaterialTheme.typography.titleSmall)
        }
        AppCard(contentPadding = 4.dp) { content() }
    }
}
