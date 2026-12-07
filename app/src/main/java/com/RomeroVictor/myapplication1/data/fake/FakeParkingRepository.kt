package com.RomeroVictor.myapplication1.data.fake

import com.RomeroVictor.myapplication1.core.common.AppError
import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.domain.model.Amenity
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.SearchFilters
import com.RomeroVictor.myapplication1.domain.model.SortOption
import com.RomeroVictor.myapplication1.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.StateFlow
import java.text.Normalizer

class FakeParkingRepository(private val backend: FakeBackend) : ParkingRepository {

    override val favorites: StateFlow<Set<String>> = backend.favorites

    override suspend fun getFeatured(): AppResult<List<Parking>> {
        backend.networkDelay(500)
        return AppResult.Success(
            backend.parkings.value.filter { it.isActive }.sortedByDescending { it.rating }.take(3)
        )
    }

    override suspend fun search(filters: SearchFilters): AppResult<List<Parking>> {
        backend.networkDelay(500)
        val query = filters.query.normalized()
        val result = backend.parkings.value
            .asSequence()
            .filter { it.isActive }
            .filter {
                query.isBlank() || it.name.normalized().contains(query) ||
                    it.address.normalized().contains(query) || it.district.label.normalized().contains(query)
            }
            .filter { filters.districts.isEmpty() || it.district in filters.districts }
            .filter { it.pricePerHour <= filters.maxPricePerHour }
            .filter { filters.vehicleTypes.isEmpty() || it.vehicleTypes.any { v -> v in filters.vehicleTypes } }
            .filter { !filters.onlyAvailableNow || it.availableSpots > 0 }
            .filter { !filters.onlyRoofed || Amenity.ROOFED in it.amenities }
            .filter { !filters.onlySecurity24h || Amenity.CCTV in it.amenities || Amenity.SECURITY_GUARD in it.amenities }
            .filter { !filters.onlyRemoteAccess || Amenity.REMOTE_ACCESS in it.amenities || Amenity.ELECTRIC_GATE in it.amenities }
            .filter { !filters.only24Hours || it.is24Hours }
            .toList()
        val sorted = when (filters.sort) {
            SortOption.DISTANCE -> result.sortedBy { it.distanceMeters ?: Int.MAX_VALUE }
            SortOption.PRICE -> result.sortedBy { it.pricePerHour }
        }
        return AppResult.Success(sorted)
    }

    override suspend fun getParking(id: String): AppResult<Parking> {
        backend.networkDelay(400)
        return backend.parking(id)?.let { AppResult.Success(it) }
            ?: AppResult.Failure(AppError.NotFound("La cochera ya no está disponible"))
    }

    override suspend fun toggleFavorite(id: String) {
        val current = backend.favorites.value
        backend.favorites.value = if (id in current) current - id else current + id
    }

    private fun String.normalized(): String =
        Normalizer.normalize(this.lowercase().trim(), Normalizer.Form.NFD)
            .replace("\\p{Mn}+".toRegex(), "")
}
