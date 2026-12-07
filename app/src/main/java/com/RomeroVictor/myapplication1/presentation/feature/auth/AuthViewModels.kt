package com.RomeroVictor.myapplication1.presentation.feature.auth

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.usecase.AuthRules
import com.RomeroVictor.myapplication1.domain.usecase.Field
import com.RomeroVictor.myapplication1.domain.usecase.LoginUseCase
import com.RomeroVictor.myapplication1.domain.usecase.ObserveSessionUseCase
import com.RomeroVictor.myapplication1.domain.usecase.RegisterUseCase
import com.RomeroVictor.myapplication1.domain.usecase.SwitchRoleUseCase
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

// ---------------------------------------------------------------------------------------------
// Splash
// ---------------------------------------------------------------------------------------------

sealed interface SplashDestination {
    data object Welcome : SplashDestination
    data class Home(val role: UserRole) : SplashDestination
}

class SplashViewModel(private val observeSession: ObserveSessionUseCase) : ViewModel() {
    private val _destination = MutableStateFlow<SplashDestination?>(null)
    val destination: StateFlow<SplashDestination?> = _destination.asStateFlow()

    init {
        viewModelScope.launch {
            delay(1600) // TODO: validar/renovar aquí el token guardado contra el backend
            val user = observeSession.current()?.user
            _destination.value = if (user == null) SplashDestination.Welcome else SplashDestination.Home(user.role)
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Login (incluye estado de error "Validación de Acceso")
// ---------------------------------------------------------------------------------------------

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val emailError: String? = null,
    val passwordError: String? = null,
    val isLoading: Boolean = false,
    /** Error devuelto por el backend (HTTP 401). */
    val authError: String? = null,
    val loggedInRole: UserRole? = null,
)

class LoginViewModel(private val login: LoginUseCase) : ViewModel() {
    private val _state = MutableStateFlow(LoginUiState())
    val state: StateFlow<LoginUiState> = _state.asStateFlow()

    fun onEmailChange(value: String) = _state.update { it.copy(email = value, emailError = null) }
    fun onPasswordChange(value: String) = _state.update { it.copy(password = value, passwordError = null) }
    fun clear() = _state.update { LoginUiState() }

    fun submit() {
        val s = _state.value
        val errors = login.validate(s.email, s.password)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(emailError = errors[Field.EMAIL], passwordError = errors[Field.PASSWORD]) }
            return
        }
        _state.update { it.copy(isLoading = true, authError = null) }
        viewModelScope.launch {
            when (val result = login(s.email, s.password)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, loggedInRole = result.data.role) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, authError = result.error.message) }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Registro
// ---------------------------------------------------------------------------------------------

data class RegisterUiState(
    val fullName: String = "",
    val email: String = "",
    val phone: String = "",
    val password: String = "",
    val acceptedTerms: Boolean = false,
    val errors: Map<String, String> = emptyMap(),
    val isLoading: Boolean = false,
    val generalError: String? = null,
    val registered: Boolean = false,
) {
    /** 0..3 barras del medidor de seguridad. */
    val passwordStrength: Int get() = AuthRules.passwordStrength(password)
}

class RegisterViewModel(private val register: RegisterUseCase) : ViewModel() {
    private val _state = MutableStateFlow(RegisterUiState())
    val state: StateFlow<RegisterUiState> = _state.asStateFlow()

    fun onNameChange(v: String) = _state.update { it.copy(fullName = v, errors = it.errors - Field.NAME) }
    fun onEmailChange(v: String) = _state.update { it.copy(email = v, errors = it.errors - Field.EMAIL) }
    fun onPhoneChange(v: String) = _state.update { it.copy(phone = v.filter(Char::isDigit).take(9), errors = it.errors - Field.PHONE) }
    fun onPasswordChange(v: String) = _state.update { it.copy(password = v, errors = it.errors - Field.PASSWORD) }
    fun onTermsChange(v: Boolean) = _state.update { it.copy(acceptedTerms = v, errors = it.errors - Field.TERMS) }

    fun submit() {
        val s = _state.value
        val errors = register.validate(s.fullName, s.email, s.phone, s.password, s.acceptedTerms)
        if (errors.isNotEmpty()) {
            _state.update { it.copy(errors = errors) }
            return
        }
        _state.update { it.copy(isLoading = true, generalError = null) }
        viewModelScope.launch {
            when (val r = register(s.fullName, s.email, s.phone, s.password, s.acceptedTerms)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, registered = true) }
                is AppResult.Failure -> _state.update {
                    it.copy(
                        isLoading = false,
                        generalError = r.error.message,
                        errors = if (r.error is AppError.Conflict) it.errors + (Field.EMAIL to r.error.message) else it.errors,
                    )
                }
            }
        }
    }
}

// ---------------------------------------------------------------------------------------------
// Tipo de cuenta
// ---------------------------------------------------------------------------------------------

data class AccountTypeUiState(
    val selected: UserRole = UserRole.DRIVER,
    val isLoading: Boolean = false,
    val doneRole: UserRole? = null,
    val error: String? = null,
)

class AccountTypeViewModel(private val switchRole: SwitchRoleUseCase) : ViewModel() {
    private val _state = MutableStateFlow(AccountTypeUiState())
    val state: StateFlow<AccountTypeUiState> = _state.asStateFlow()

    fun select(role: UserRole) = _state.update { it.copy(selected = role) }

    fun confirm() {
        val role = _state.value.selected
        _state.update { it.copy(isLoading = true) }
        viewModelScope.launch {
            when (val r = switchRole(role)) {
                is AppResult.Success -> _state.update { it.copy(isLoading = false, doneRole = r.data.role) }
                is AppResult.Failure -> _state.update { it.copy(isLoading = false, error = r.error.message) }
            }
        }
    }
}
