package com.RomeroVictor.myapplication1.domain.usecase

import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.SearchFilters
import com.RomeroVictor.myapplication1.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.Flow

/** Cocheras destacadas para el Inicio del conductor. */
class GetFeaturedParkingsUseCase(private val parkings: ParkingRepository) {
    suspend operator fun invoke(): AppResult<List<Parking>> = parkings.getFeatured()
}

/** Búsqueda con filtros. Normaliza el texto y el tope de precio antes de consultar. */
class SearchParkingsUseCase(private val parkings: ParkingRepository) {
    suspend operator fun invoke(filters: SearchFilters): AppResult<List<Parking>> =
        parkings.search(
            filters.copy(
                query = filters.query.trim(),
                maxPricePerHour = filters.maxPricePerHour.coerceIn(SearchFilters.MIN_PRICE, SearchFilters.MAX_PRICE),
            )
        )
}

class GetParkingDetailUseCase(private val parkings: ParkingRepository) {
    suspend operator fun invoke(id: String): AppResult<Parking> = parkings.getParking(id)
}

class ObserveFavoritesUseCase(private val parkings: ParkingRepository) {
    operator fun invoke(): Flow<Set<String>> = parkings.favorites
}

class ToggleFavoriteUseCase(private val parkings: ParkingRepository) {
    suspend operator fun invoke(id: String) = parkings.toggleFavorite(id)
}
