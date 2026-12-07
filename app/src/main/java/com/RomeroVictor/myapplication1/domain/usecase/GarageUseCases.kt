package com.RomeroVictor.myapplication1.domain.usecase

import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.GarageDraft
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.ParkingStatus
import com.RomeroVictor.myapplication1.domain.repository.GarageRepository
import kotlinx.coroutines.flow.Flow

/** Validación del formulario de cochera (paso 1 de publicar / editar). */
class ValidateGarageDraftUseCase {
    fun basics(d: GarageDraft): Map<String, String> = buildMap {
        if (d.name.isBlank()) put(Field.NAME, "Ingresa el nombre de la cochera")
        if (d.address.isBlank()) put(Field.ADDRESS, "Ingresa la dirección exacta")
        if ((d.pricePerHour.toDoubleOrNull() ?: 0.0) <= 0.0) put(Field.PRICE, "Tarifa inválida")
        if (d.vehicleTypes.isEmpty()) put(Field.VEHICLES, "Selecciona al menos un tipo de vehículo")
        if (!d.is24Hours && d.openTime >= d.closeTime) put(Field.SCHEDULE, "La hora de cierre debe ser posterior a la apertura")
    }

    /** Validación completa (paso 2: condiciones de acceso). */
    fun full(d: GarageDraft): Map<String, String> = basics(d) + buildMap {
        if (d.accessInstructions.isBlank()) put(Field.INSTRUCTIONS, "Indica cómo ingresar a la cochera")
    }
}

class ObserveMyGaragesUseCase(private val repo: GarageRepository) {
    operator fun invoke(): Flow<List<Parking>> = repo.observeMyGarages()
}

class GetGarageUseCase(private val repo: GarageRepository) {
    suspend operator fun invoke(id: String): AppResult<Parking> = repo.getGarage(id)
}

class PublishGarageUseCase(private val repo: GarageRepository, private val validate: ValidateGarageDraftUseCase) {
    suspend operator fun invoke(draft: GarageDraft): AppResult<Parking> {
        validate.full(draft).values.firstOrNull()?.let { return AppResult.Failure(AppError.Validation(it)) }
        return repo.publish(draft)
    }
}

class UpdateGarageUseCase(private val repo: GarageRepository, private val validate: ValidateGarageDraftUseCase) {
    suspend operator fun invoke(id: String, draft: GarageDraft, status: ParkingStatus): AppResult<Parking> {
        validate.basics(draft).values.firstOrNull()?.let { return AppResult.Failure(AppError.Validation(it)) }
        return repo.update(id, draft, status)
    }
}

class SetGarageStatusUseCase(private val repo: GarageRepository) {
    suspend operator fun invoke(id: String, status: ParkingStatus): AppResult<Parking> = repo.setStatus(id, status)
}

/** Elimina la cochera. La regla "no eliminar con reservas activas" la valida el backend (409). */
class DeleteGarageUseCase(private val repo: GarageRepository) {
    suspend operator fun invoke(id: String): AppResult<Unit> = repo.delete(id)
}
