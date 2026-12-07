package com.RomeroVictor.myapplication1.presentation.feature.auth

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowForward
import androidx.compose.material.icons.filled.Apartment
import androidx.compose.material.icons.filled.Backspace
import androidx.compose.material.icons.filled.Badge
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.ContactSupport
import androidx.compose.material.icons.filled.DirectionsCar
import androidx.compose.material.icons.filled.Error
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.HowToReg
import androidx.compose.material.icons.filled.LocalParking
import androidx.compose.material.icons.filled.Lock
import androidx.compose.material.icons.filled.LocationOn
import androidx.compose.material.icons.filled.Mail
import androidx.compose.material.icons.filled.NearMe
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.PhoneIphone
import androidx.compose.material.icons.filled.PinDrop
import androidx.compose.material.icons.filled.Refresh
import androidx.compose.material.icons.filled.Schedule
import androidx.compose.material.icons.filled.Shield
import androidx.compose.material.icons.filled.SupportAgent
import androidx.compose.material.icons.filled.SyncAlt
import androidx.compose.material.icons.filled.Verified
import androidx.compose.material.icons.filled.VerifiedUser
import androidx.compose.material.icons.filled.Warehouse
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalUriHandler
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.presentation.components.AppCard
import com.RomeroVictor.myapplication1.presentation.components.AppTopBar
import com.RomeroVictor.myapplication1.presentation.components.BrandLogo
import com.RomeroVictor.myapplication1.presentation.components.DotsIndicator
import com.RomeroVictor.myapplication1.presentation.components.Eyebrow
import com.RomeroVictor.myapplication1.presentation.components.IconBadge
import com.RomeroVictor.myapplication1.presentation.components.InfoBanner
import com.RomeroVictor.myapplication1.presentation.components.LabeledTextField
import com.RomeroVictor.myapplication1.presentation.components.PrimaryButton
import com.RomeroVictor.myapplication1.presentation.components.SecondaryButton
import com.RomeroVictor.myapplication1.presentation.components.StatusPill
import com.RomeroVictor.myapplication1.presentation.components.StepProgress
import com.RomeroVictor.myapplication1.presentation.components.Tone
import com.RomeroVictor.myapplication1.presentation.theme.Success

// =============================================================================================
// 1. Splash Screen
// =============================================================================================

@Composable
fun SplashScreen(onGoWelcome: () -> Unit, onGoHome: (UserRole) -> Unit) {
    val vm: SplashViewModel = viewModel(factory = appViewModelFactory { c, _ -> SplashViewModel(c.useCases.observeSession) })
    val destination by vm.destination.collectAsState()

    LaunchedEffect(destination) {
        when (val d = destination) {
            SplashDestination.Welcome -> onGoWelcome()
            is SplashDestination.Home -> onGoHome(d.role)
            null -> Unit
        }
    }

    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Spacer(Modifier.weight(1f))
        Box(contentAlignment = Alignment.Center) {
            Box(
                Modifier
                    .size(150.dp)
                    .clip(CircleShape)
                    .background(
                        Brush.radialGradient(
                            listOf(MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f), Color.Transparent)
                        )
                    )
            )
            Box(
                Modifier
                    .size(112.dp)
                    .clip(RoundedCornerShape(28.dp))
                    .background(MaterialTheme.colorScheme.inverseSurface),
                contentAlignment = Alignment.Center,
            ) {
                BrandLogo(size = 72.dp)
            }
        }
        Spacer(Modifier.height(20.dp))
        Text("Parking App", style = MaterialTheme.typography.headlineMedium)
        Text(
            "Tu cochera segura en Lima",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        Row(
            Modifier
                .clip(CircleShape)
                .background(MaterialTheme.colorScheme.surfaceContainerHigh)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(Icons.Filled.NearMe, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(14.dp))
            Spacer(Modifier.width(6.dp))
            Text("San Isidro • Miraflores • Surco", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        Spacer(Modifier.weight(1f))
        CircularProgressIndicator(Modifier.size(36.dp), color = MaterialTheme.colorScheme.primaryContainer, strokeWidth = 3.5.dp)
        Spacer(Modifier.height(16.dp))
        Text("Conectando cocheras en tiempo real", style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Text("Versión 1.0.0 • Lima, Perú", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
    }
}

// =============================================================================================
// 2. Bienvenida
// =============================================================================================

@Composable
fun WelcomeScreen(onLogin: () -> Unit, onRegister: () -> Unit) {
    Column(
        Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.surface)
            .statusBarsPadding()
            .navigationBarsPadding()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            BrandLogo(size = 36.dp)
            Spacer(Modifier.width(10.dp))
            Text("Parking App", style = MaterialTheme.typography.titleLarge, modifier = Modifier.weight(1f))
            StatusPill("Lima, Perú", tone = Tone.Primary, icon = Icons.Filled.LocationOn)
        }
        Spacer(Modifier.height(20.dp))
        // Ilustración
        Box(
            Modifier
                .fillMaxWidth()
                .height(260.dp)
                .clip(MaterialTheme.shapes.extraLarge)
                .background(
                    Brush.verticalGradient(
                        listOf(MaterialTheme.colorScheme.secondaryContainer, MaterialTheme.colorScheme.surfaceContainerLow)
                    )
                ),
        ) {
            Row(
                Modifier.align(Alignment.BottomCenter).padding(bottom = 24.dp),
                horizontalArrangement = Arrangement.spacedBy(12.dp),
                verticalAlignment = Alignment.Bottom,
            ) {
                IllustrationBlock(Icons.Filled.Apartment, 90)
                IllustrationBlock(Icons.Filled.Warehouse, 120)
                IllustrationBlock(Icons.Filled.LocalParking, 150, highlight = true)
                IllustrationBlock(Icons.Filled.DirectionsCar, 100)
            }
            Row(
                Modifier
                    .align(Alignment.TopEnd)
                    .padding(16.dp)
                    .clip(CircleShape)
                    .background(Color.White)
                    .padding(horizontal = 12.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Box(Modifier.size(8.dp).clip(CircleShape).background(Success))
                Spacer(Modifier.width(6.dp))
                Text("Espacios en tiempo real", style = MaterialTheme.typography.labelMedium, color = Color.Black)
            }
        }
        Spacer(Modifier.height(24.dp))
        Text(
            "Encuentra y comparte cocheras en Lima",
            style = MaterialTheme.typography.headlineMedium,
        )
        Spacer(Modifier.height(8.dp))
        Text(
            "Conectamos a conductores que necesitan parquear con propietarios de cocheras seguras por hora, día o mes.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
        )
        Spacer(Modifier.height(16.dp))
        DotsIndicator(count = 3, selected = 0)
        Spacer(Modifier.height(24.dp))
        PrimaryButton("Iniciar Sesión", onClick = onLogin, trailingIcon = Icons.AutoMirrored.Filled.ArrowForward)
        Spacer(Modifier.height(12.dp))
        SecondaryButton("Crear una Cuenta", onClick = onRegister)
        Spacer(Modifier.height(16.dp))
        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
            Icon(Icons.Filled.VerifiedUser, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
            Spacer(Modifier.width(6.dp))
            Text(
                "Cocheras y conductores verificados",
                style = MaterialTheme.typography.labelMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
            )
        }
    }
}

@Composable
private fun IllustrationBlock(icon: ImageVector, height: Int, highlight: Boolean = false) {
    Box(
        Modifier
            .width(56.dp)
            .height(height.dp)
            .clip(RoundedCornerShape(topStart = 12.dp, topEnd = 12.dp))
            .background(if (highlight) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceContainerLowest),
        contentAlignment = Alignment.TopCenter,
    ) {
        Icon(
            icon,
            null,
            tint = if (highlight) Color.White else MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(top = 12.dp).size(28.dp),
        )
    }
}

// =============================================================================================
// 3. Iniciar Sesión  +  6. Validación de Acceso (estado de error 401)
// =============================================================================================

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun LoginScreen(onBack: () -> Unit, onRegister: () -> Unit, onLoggedIn: (UserRole) -> Unit) {
    val vm: LoginViewModel = viewModel(factory = appViewModelFactory { c, _ -> LoginViewModel(c.useCases.login) })
    val state by vm.state.collectAsState()
    var showForgot by rememberSaveable { mutableStateOf(false) }
    val hasErrors = state.authError != null || state.emailError != null || state.passwordError != null

    LaunchedEffect(state.loggedInRole) { state.loggedInRole?.let(onLoggedIn) }

    Scaffold(topBar = { AppTopBar(title = "Iniciar Sesión", onBack = onBack) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            // Banner de error 401 (pantalla "Validación de Acceso")
            AnimatedVisibility(visible = state.authError != null) {
                AuthErrorBanner(
                    message = state.authError.orEmpty(),
                    onForgot = { showForgot = true },
                )
            }

            if (state.authError == null) {
                // Tarjeta de bienvenida
                Box(
                    Modifier
                        .fillMaxWidth()
                        .clip(MaterialTheme.shapes.extraLarge)
                        .background(
                            Brush.linearGradient(
                                listOf(MaterialTheme.colorScheme.primary, MaterialTheme.colorScheme.primaryContainer)
                            )
                        )
                        .padding(20.dp),
                ) {
                    Column {
                        Row(
                            Modifier
                                .clip(CircleShape)
                                .background(Color.White.copy(alpha = 0.18f))
                                .padding(horizontal = 10.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Icon(Icons.Filled.LocalParking, null, tint = Color.White, modifier = Modifier.size(14.dp))
                            Spacer(Modifier.width(4.dp))
                            Text("Acceso Seguro Lima", style = MaterialTheme.typography.labelMedium, color = Color.White)
                        }
                        Spacer(Modifier.height(12.dp))
                        Text("¡Hola de nuevo!", style = MaterialTheme.typography.headlineMedium, color = Color.White)
                        Spacer(Modifier.height(4.dp))
                        Text(
                            "Ingresa tus credenciales para acceder a tus reservas y cocheras.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = Color.White.copy(alpha = 0.9f),
                        )
                    }
                }
            } else {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("Validar credenciales", style = MaterialTheme.typography.titleLarge)
                        Text("Lima Metropolitana", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    IconBadge(Icons.Filled.Badge, tone = Tone.Error)
                }
            }

            LabeledTextField(
                label = "Correo electrónico",
                value = state.email,
                onValueChange = vm::onEmailChange,
                placeholder = "ejemplo@correo.pe",
                leadingIcon = Icons.Filled.Mail,
                keyboardType = KeyboardType.Email,
                errorText = state.emailError,
                labelTrailing = {
                    Text("Obligatorio", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
                },
            )
            LabeledTextField(
                label = "Contraseña",
                value = state.password,
                onValueChange = vm::onPasswordChange,
                placeholder = "••••••••••••",
                leadingIcon = Icons.Filled.Lock,
                isPassword = true,
                errorText = state.passwordError,
                labelTrailing = {
                    Text(
                        "¿Olvidaste tu contraseña?",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.clickable { showForgot = true },
                    )
                },
            )

            if (hasErrors) {
                PrimaryButton(
                    text = if (state.isLoading) "Autenticando..." else "Reintentar Acceso",
                    onClick = vm::submit,
                    icon = Icons.Filled.Refresh,
                    loading = state.isLoading,
                )
                Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                    SecondaryButton("Limpiar", onClick = vm::clear, icon = Icons.Filled.Backspace, modifier = Modifier.weight(1f))
                    SecondaryButton("Crear cuenta", onClick = onRegister, icon = Icons.Filled.HowToReg, modifier = Modifier.weight(1f))
                }
            } else {
                PrimaryButton(
                    text = if (state.isLoading) "Autenticando..." else "Iniciar Sesión",
                    onClick = vm::submit,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                    loading = state.isLoading,
                )
            }
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Filled.Shield, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                Spacer(Modifier.width(4.dp))
                Text("Autenticación segura JWT", style = MaterialTheme.typography.labelSmall, color = MaterialTheme.colorScheme.outline)
            }

            // Red metropolitana
            AppCard(contentPadding = 12.dp) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.Explore, size = 36.dp)
                    Spacer(Modifier.width(10.dp))
                    Column(Modifier.weight(1f)) {
                        Text("Red Metropolitana", style = MaterialTheme.typography.titleSmall)
                        Text("San Isidro, Miraflores y Cercado", style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
                    }
                    StatusPill("En línea", tone = Tone.Success)
                }
            }

            Column(Modifier.fillMaxWidth(), horizontalAlignment = Alignment.CenterHorizontally) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text("¿Aún no tienes cuenta?", style = MaterialTheme.typography.bodyMedium)
                    TextButton(onClick = onRegister) { Text("Regístrate", style = MaterialTheme.typography.labelLarge) }
                }
                Text(
                    "Gestión ágil de espacios vehiculares y tickets en tiempo real",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.outline,
                    textAlign = TextAlign.Center,
                )
            }
            Spacer(Modifier.height(16.dp))
        }
    }

    if (showForgot) {
        val uriHandler = LocalUriHandler.current
        ModalBottomSheet(
            onDismissRequest = { showForgot = false },
            sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true),
            containerColor = MaterialTheme.colorScheme.surfaceContainerLowest,
        ) {
            Column(Modifier.padding(horizontal = 24.dp).padding(bottom = 32.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBadge(Icons.Filled.ContactSupport, circle = true)
                    Spacer(Modifier.width(12.dp))
                    Text("Soporte y Acceso", style = MaterialTheme.typography.titleLarge)
                }
                Text(
                    "Comunícate con la central de atención o ingresa tu correo para enviarte un enlace de recuperación de contraseña cifrado.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
                SecondaryButton(
                    "Contactar Soporte (soporte@parking.pe)",
                    onClick = { runCatching { uriHandler.openUri("mailto:soporte@parking.pe") } },
                    icon = Icons.Filled.SupportAgent,
                )
                PrimaryButton("Entendido", onClick = { showForgot = false })
            }
        }
    }
}

@Composable
private fun AuthErrorBanner(message: String, onForgot: () -> Unit) {
    Row(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.large)
            .background(MaterialTheme.colorScheme.errorContainer)
            .padding(16.dp),
    ) {
        Icon(Icons.Filled.Error, null, tint = MaterialTheme.colorScheme.error)
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Text(
                    "Error de autenticación (401)",
                    style = MaterialTheme.typography.titleSmall,
                    color = MaterialTheme.colorScheme.onErrorContainer,
                    modifier = Modifier.weight(1f),
                )
                StatusPill("Error", tone = Tone.Error, dot = false)
            }
            Spacer(Modifier.height(4.dp))
            Text(message, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onErrorContainer)
            Spacer(Modifier.height(6.dp))
            Text(
                "¿Olvidaste tu contraseña? ›",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier.clickable(onClick = onForgot),
            )
        }
    }
}

// =============================================================================================
// 4. Registrarse
// =============================================================================================

@Composable
fun RegisterScreen(onBack: () -> Unit, onLogin: () -> Unit, onRegistered: () -> Unit) {
    val vm: RegisterViewModel = viewModel(factory = appViewModelFactory { c, _ -> RegisterViewModel(c.useCases.register) })
    val state by vm.state.collectAsState()

    LaunchedEffect(state.registered) { if (state.registered) onRegistered() }

    Scaffold(topBar = { AppTopBar(title = "Crear cuenta", onBack = onBack) }) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            Column {
                StatusPill("ESTACIONA INTELIGENTE", tone = Tone.Primary, icon = Icons.Filled.LocalParking)
                Spacer(Modifier.height(10.dp))
                Text("Empieza con Parking App", style = MaterialTheme.typography.headlineMedium)
                Text(
                    "Crea tu cuenta para buscar cochera o rentar tu espacio en Lima.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            state.generalError?.let { InfoBanner(it, tone = Tone.Error, icon = Icons.Filled.Error) }
            LabeledTextField(
                label = "Nombre completo",
                value = state.fullName,
                onValueChange = vm::onNameChange,
                placeholder = "Ej. Carlos Mendoza",
                leadingIcon = Icons.Filled.Person,
                errorText = state.errors["name"],
            )
            LabeledTextField(
                label = "Correo electrónico",
                value = state.email,
                onValueChange = vm::onEmailChange,
                placeholder = "carlos@dominio.com",
                leadingIcon = Icons.Filled.Mail,
                keyboardType = KeyboardType.Email,
                errorText = state.errors["email"],
            )
            LabeledTextField(
                label = "Teléfono celular",
                value = state.phone,
                onValueChange = vm::onPhoneChange,
                placeholder = "987 654 321",
                leadingIcon = Icons.Filled.PhoneIphone,
                prefix = "+51",
                keyboardType = KeyboardType.Phone,
                errorText = state.errors["phone"],
            )
            Column {
                LabeledTextField(
                    label = "Contraseña",
                    value = state.password,
                    onValueChange = vm::onPasswordChange,
                    placeholder = "••••••••",
                    leadingIcon = Icons.Filled.Lock,
                    isPassword = true,
                    errorText = state.errors["password"],
                    supportingText = "Mínimo 8 caracteres, alfanumérico",
                )
                if (state.password.isNotEmpty()) {
                    Spacer(Modifier.height(6.dp))
                    PasswordStrengthMeter(state.passwordStrength)
                }
            }
            Row(verticalAlignment = Alignment.CenterVertically) {
                Checkbox(
                    checked = state.acceptedTerms,
                    onCheckedChange = vm::onTermsChange,
                    colors = CheckboxDefaults.colors(checkedColor = MaterialTheme.colorScheme.primaryContainer),
                )
                Text(
                    buildAnnotatedString {
                        append("Acepto los ")
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) { append("Términos y Condiciones") }
                        append(" y la ")
                        withStyle(SpanStyle(color = MaterialTheme.colorScheme.primary, fontWeight = FontWeight.SemiBold)) { append("Política de Privacidad") }
                        append(" de Parking App Perú.")
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = if (state.errors.containsKey("terms")) MaterialTheme.colorScheme.error else MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            PrimaryButton(
                text = if (state.isLoading) "Creando cuenta..." else "Registrarme",
                onClick = vm::submit,
                icon = Icons.Filled.HowToReg,
                loading = state.isLoading,
            )
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                Text("¿Ya tienes una cuenta?", style = MaterialTheme.typography.bodyMedium)
                TextButton(onClick = onLogin) { Text("Iniciar Sesión", style = MaterialTheme.typography.labelLarge) }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PasswordStrengthMeter(strength: Int) {
    val color = when (strength) {
        3 -> MaterialTheme.colorScheme.primary
        2 -> MaterialTheme.colorScheme.secondary
        else -> MaterialTheme.colorScheme.error
    }
    val label = when (strength) {
        3 -> "Segura"
        2 -> "Media"
        else -> "Débil"
    }
    Row(verticalAlignment = Alignment.CenterVertically) {
        repeat(3) { i ->
            Box(
                Modifier
                    .padding(end = 4.dp)
                    .width(24.dp)
                    .height(4.dp)
                    .clip(CircleShape)
                    .background(if (i < strength) color else MaterialTheme.colorScheme.surfaceContainerHighest)
            )
        }
        Spacer(Modifier.width(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = color)
    }
}

// =============================================================================================
// 5. Seleccionar Tipo de Cuenta
// =============================================================================================

@Composable
fun AccountTypeScreen(onBack: () -> Unit, onDone: (UserRole) -> Unit) {
    val vm: AccountTypeViewModel = viewModel(factory = appViewModelFactory { c, _ -> AccountTypeViewModel(c.useCases.switchRole) })
    val state by vm.state.collectAsState()

    LaunchedEffect(state.doneRole) { state.doneRole?.let(onDone) }

    Scaffold(
        topBar = { AppTopBar(title = "Tipo de cuenta", onBack = onBack) },
        bottomBar = {
            Column(Modifier.background(MaterialTheme.colorScheme.surface).navigationBarsPadding().padding(20.dp)) {
                PrimaryButton(
                    text = if (state.selected == UserRole.DRIVER) "Continuar como Conductor" else "Continuar como Propietario",
                    onClick = vm::confirm,
                    trailingIcon = Icons.AutoMirrored.Filled.ArrowForward,
                    loading = state.isLoading,
                )
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.Center, verticalAlignment = Alignment.CenterVertically) {
                    Icon(Icons.Filled.SyncAlt, null, tint = MaterialTheme.colorScheme.outline, modifier = Modifier.size(14.dp))
                    Spacer(Modifier.width(4.dp))
                    Text(
                        "Puedes cambiar de perfil o añadir cocheras en cualquier momento.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.outline,
                    )
                }
            }
        },
    ) { padding ->
        Column(
            Modifier
                .padding(padding)
                .fillMaxSize()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp, vertical = 8.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp),
        ) {
            StepProgress(step = "Paso 2 de 2 • Configuración inicial", title = null, progress = 1f)
            Column {
                Text("¿Cómo deseas usar Parking App?", style = MaterialTheme.typography.headlineMedium)
                Spacer(Modifier.height(4.dp))
                Text(
                    "Elige tu perfil principal. Podrás alternar o gestionar ambos roles más adelante desde tu perfil.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                )
            }
            RoleCard(
                selected = state.selected == UserRole.DRIVER,
                onClick = { vm.select(UserRole.DRIVER) },
                icon = Icons.Filled.DirectionsCar,
                eyebrow = "Soy Conductor",
                title = "Quiero estacionar mi vehículo",
                description = "Encuentra cocheras techadas, seguras y al paso en Miraflores, San Isidro, Surco y más distritos de Lima. Paga por horas o alquila mensual.",
                benefits = listOf(
                    Icons.Filled.CheckCircle to "Reserva anticipada garantizada",
                    Icons.Filled.CheckCircle to "Tarifas transparentes por minuto/hora",
                    Icons.Filled.CheckCircle to "Navegación GPS directa al espacio",
                ),
            )
            RoleCard(
                selected = state.selected == UserRole.OWNER,
                onClick = { vm.select(UserRole.OWNER) },
                icon = Icons.Filled.Warehouse,
                eyebrow = "Soy Propietario",
                title = "Tengo una cochera disponible",
                description = "Monetiza tu cochera privada, edificio o local mientras no la usas. Define tus horarios, precios y recibe pagos automáticos.",
                benefits = listOf(
                    Icons.Filled.Verified to "Ingresos adicionales seguros vía Yape/Plin",
                    Icons.Filled.Schedule to "Control total de días y horarios",
                    Icons.Filled.VerifiedUser to "Calificación de conductores verificados (DNI/Placa)",
                ),
            )
            InfoBanner(
                text = "Más de 4,200 cocheras activas hoy en Lima Metropolitana.",
                icon = Icons.Filled.PinDrop,
            )
            state.error?.let { InfoBanner(it, tone = Tone.Error, icon = Icons.Filled.Error) }
        }
    }
}

@Composable
private fun RoleCard(
    selected: Boolean,
    onClick: () -> Unit,
    icon: ImageVector,
    eyebrow: String,
    title: String,
    description: String,
    benefits: List<Pair<ImageVector, String>>,
) {
    val borderColor = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.outlineVariant
    Column(
        Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.extraLarge)
            .background(
                if (selected) {
                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.5f), MaterialTheme.colorScheme.surfaceContainerLowest))
                } else {
                    Brush.verticalGradient(listOf(MaterialTheme.colorScheme.surfaceContainerLowest, MaterialTheme.colorScheme.surfaceContainerLowest))
                }
            )
            .border(if (selected) 2.dp else 1.dp, borderColor, MaterialTheme.shapes.extraLarge)
            .clickable(onClick = onClick)
            .padding(16.dp),
    ) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBadge(icon, tone = if (selected) Tone.Primary else Tone.Neutral, size = 48.dp)
            Spacer(Modifier.width(12.dp))
            Column(Modifier.weight(1f)) {
                Eyebrow(eyebrow)
                Text(title, style = MaterialTheme.typography.titleMedium)
            }
            Box(
                Modifier
                    .size(24.dp)
                    .clip(CircleShape)
                    .background(if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceContainerHighest),
                contentAlignment = Alignment.Center,
            ) {
                if (selected) Box(Modifier.size(10.dp).clip(CircleShape).background(Color.White))
            }
        }
        Spacer(Modifier.height(10.dp))
        Text(description, style = MaterialTheme.typography.bodyMedium, color = MaterialTheme.colorScheme.onSurfaceVariant)
        Spacer(Modifier.height(10.dp))
        benefits.forEach { (benefitIcon, text) ->
            Row(Modifier.padding(vertical = 3.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(benefitIcon, null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(16.dp))
                Spacer(Modifier.width(8.dp))
                Text(text, style = MaterialTheme.typography.bodySmall)
            }
        }
    }
}
