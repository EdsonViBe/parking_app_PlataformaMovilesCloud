package com.RomeroVictor.myapplication1.domain.usecase

import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.Session
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.model.Vehicle
import com.RomeroVictor.myapplication1.domain.model.VehicleType
import com.RomeroVictor.myapplication1.domain.repository.AuthRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/** Reglas de validación compartidas por los casos de uso de autenticación y perfil. */
object AuthRules {
    private val EMAIL_REGEX = Regex("^[A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
    const val MIN_PASSWORD = 8

    fun isValidEmail(email: String) = EMAIL_REGEX.matches(email.trim())
    fun isValidPhone(phone: String) = phone.filter(Char::isDigit).length == 9

    /** 0..3: 1 débil, 2 media, 3 segura (>= 8, letras y números). */
    fun passwordStrength(password: String): Int {
        if (password.isEmpty()) return 0
        val hasNum = password.any(Char::isDigit)
        val hasAlpha = password.any(Char::isLetter)
        return when {
            password.length >= MIN_PASSWORD && hasNum && hasAlpha -> 3
            password.length >= 6 -> 2
            else -> 1
        }
    }
}

/** Claves de campo usadas en los mapas de errores de validación. */
object Field {
    const val NAME = "name"
    const val EMAIL = "email"
    const val PHONE = "phone"
    const val PASSWORD = "password"
    const val TERMS = "terms"
    const val ADDRESS = "address"
    const val PRICE = "price"
    const val VEHICLES = "vehicles"
    const val INSTRUCTIONS = "instructions"
    const val SCHEDULE = "schedule"
    const val BRAND = "brand"
    const val MODEL = "model"
    const val PLATE = "plate"
    const val COLOR = "color"
}

/** Sesión actual (null = sin autenticar). */
class ObserveSessionUseCase(private val auth: AuthRepository) {
    operator fun invoke(): Flow<Session?> = auth.session
    fun current(): Session? = auth.session.value
}

class ObserveUserRoleUseCase(private val auth: AuthRepository) {
    operator fun invoke(): Flow<UserRole?> = auth.session.map { it?.user?.role }
    fun current(): UserRole? = auth.session.value?.user?.role
}

class LoginUseCase(private val auth: AuthRepository) {
    fun validate(email: String, password: String): Map<String, String> = buildMap {
        when {
            email.isBlank() -> put(Field.EMAIL, "Ingresa tu correo electrónico")
            !AuthRules.isValidEmail(email) -> put(Field.EMAIL, "Formato de correo inválido (ejemplo: usuario@dominio.com)")
        }
        if (password.length < AuthRules.MIN_PASSWORD) put(Field.PASSWORD, "La contraseña debe contener al menos 8 caracteres")
    }

    suspend operator fun invoke(email: String, password: String): AppResult<User> {
        validate(email, password).values.firstOrNull()?.let { return AppResult.Failure(AppError.Validation(it)) }
        return auth.login(email.trim().lowercase(), password)
    }
}

class RegisterUseCase(private val auth: AuthRepository) {
    fun validate(fullName: String, email: String, phone: String, password: String, acceptedTerms: Boolean): Map<String, String> = buildMap {
        if (fullName.trim().length < 3) put(Field.NAME, "Ingresa tu nombre completo")
        if (!AuthRules.isValidEmail(email)) put(Field.EMAIL, "Formato de correo inválido")
        if (!AuthRules.isValidPhone(phone)) put(Field.PHONE, "El celular debe tener 9 dígitos")
        if (AuthRules.passwordStrength(password) < 3) put(Field.PASSWORD, "Mínimo 8 caracteres, alfanumérico")
        if (!acceptedTerms) put(Field.TERMS, "Debes aceptar los términos")
    }

    suspend operator fun invoke(fullName: String, email: String, phone: String, password: String, acceptedTerms: Boolean): AppResult<User> {
        validate(fullName, email, phone, password, acceptedTerms).values.firstOrNull()
            ?.let { return AppResult.Failure(AppError.Validation(it)) }
        return auth.register(fullName.trim(), email.trim().lowercase(), phone.filter(Char::isDigit), password)
    }
}

class SwitchRoleUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke(role: UserRole): AppResult<User> = auth.switchRole(role)
}

class UpdateProfileUseCase(private val auth: AuthRepository) {
    fun validate(fullName: String, email: String, phone: String): Map<String, String> = buildMap {
        if (fullName.trim().length < 3) put(Field.NAME, "Ingresa tu nombre completo")
        if (!AuthRules.isValidEmail(email)) put(Field.EMAIL, "Correo inválido")
        if (!AuthRules.isValidPhone(phone)) put(Field.PHONE, "El celular debe tener 9 dígitos")
    }

    suspend operator fun invoke(fullName: String, email: String, phone: String): AppResult<User> {
        validate(fullName, email, phone).values.firstOrNull()?.let { return AppResult.Failure(AppError.Validation(it)) }
        return auth.updateProfile(fullName.trim(), email.trim().lowercase(), phone.filter(Char::isDigit))
    }
}

/** Registra o reemplaza el vehículo del usuario (PUT /users/me/vehicle). */
class UpdateVehicleUseCase(private val auth: AuthRepository) {
    fun validate(brand: String, model: String, plate: String, color: String): Map<String, String> = buildMap {
        if (brand.isBlank()) put(Field.BRAND, "Ingresa la marca")
        if (model.isBlank()) put(Field.MODEL, "Ingresa el modelo")
        if (!isValidPlate(plate)) put(Field.PLATE, "Placa inválida (ejemplo: ABC-123)")
        if (color.isBlank()) put(Field.COLOR, "Ingresa el color")
    }

    suspend operator fun invoke(brand: String, model: String, plate: String, color: String, type: VehicleType): AppResult<User> {
        validate(brand, model, plate, color).values.firstOrNull()?.let { return AppResult.Failure(AppError.Validation(it)) }
        return auth.updateVehicle(
            Vehicle(brand.trim(), model.trim(), normalizePlate(plate), color.trim(), type)
        )
    }

    companion object {
        /** Placas peruanas: 6 caracteres alfanuméricos con guión opcional (ABC-123, F3G-214, 1234-AB). */
        private val PLATE_REGEX = Regex("^[A-Z0-9]{2,4}-?[A-Z0-9]{2,4}$")

        fun normalizePlate(plate: String): String = plate.trim().uppercase().replace(" ", "")

        fun isValidPlate(plate: String): Boolean {
            val p = normalizePlate(plate)
            return PLATE_REGEX.matches(p) && p.count(Char::isLetterOrDigit) == 6
        }
    }
}

class LogoutUseCase(private val auth: AuthRepository) {
    suspend operator fun invoke() = auth.logout()
}
