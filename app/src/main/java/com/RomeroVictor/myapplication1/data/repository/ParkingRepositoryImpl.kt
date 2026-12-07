package com.RomeroVictor.myapplication1.data.repository

import com.RomeroVictor.myapplication1.core.common.AppResult
import com.RomeroVictor.myapplication1.data.remote.ParkingApiService
import com.RomeroVictor.myapplication1.data.remote.mapper.toDomain
import com.RomeroVictor.myapplication1.data.remote.safeApiCall
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.SearchFilters
import com.RomeroVictor.myapplication1.domain.repository.ParkingRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

class ParkingRepositoryImpl(private val api: ParkingApiService) : ParkingRepository {

    private val _favorites = MutableStateFlow<Set<String>>(emptySet())
    override val favorites: StateFlow<Set<String>> = _favorites.asStateFlow()
    private var favoritesLoaded = false

    override suspend fun getFeatured(): AppResult<List<Parking>> {
        loadFavoritesOnce()
        return mapList { api.featuredParkings() }
    }

    override suspend fun search(filters: SearchFilters): AppResult<List<Parking>> {
        loadFavoritesOnce()
        return mapList {
            api.searchParkings(
                query = filters.query.ifBlank { null },
                districts = filters.districts.map { it.name }.ifEmpty { null },
                maxPrice = filters.maxPricePerHour.takeIf { it < SearchFilters.MAX_PRICE },
                vehicles = filters.vehicleTypes.map { it.name }.ifEmpty { null },
                onlyAvailable = filters.onlyAvailableNow.takeIf { it },
                onlyRoofed = filters.onlyRoofed.takeIf { it },
                onlySecurity = filters.onlySecurity24h.takeIf { it },
                onlyRemoteAccess = filters.onlyRemoteAccess.takeIf { it },
                only24Hours = filters.only24Hours.takeIf { it },
                sort = filters.sort.name,
            )
        }
    }

    override suspend fun getParking(id: String): AppResult<Parking> =
        when (val r = safeApiCall { api.parking(id) }) {
            is AppResult.Success -> AppResult.Success(r.data.toDomain())
            is AppResult.Failure -> r
        }

    override suspend fun toggleFavorite(id: String) {
        val wasFavorite = id in _favorites.value
        _favorites.value = if (wasFavorite) _favorites.value - id else _favorites.value + id // optimista
        val r = safeApiCall { if (wasFavorite) api.removeFavorite(id) else api.addFavorite(id) }
        if (r is AppResult.Failure) {
            _favorites.value = if (wasFavorite) _favorites.value + id else _favorites.value - id // revertir
        }
    }

    private suspend fun loadFavoritesOnce() {
        if (favoritesLoaded) return
        val r = safeApiCall { api.favorites() }
        if (r is AppResult.Success) {
            _favorites.value = r.data.toSet()
            favoritesLoaded = true
        }
    }

    private suspend fun mapList(block: suspend () -> List<com.RomeroVictor.myapplication1.data.remote.dto.ParkingDto>): AppResult<List<Parking>> =
        when (val r = safeApiCall(block)) {
            is AppResult.Success -> AppResult.Success(r.data.map { it.toDomain() })
            is AppResult.Failure -> r
        }
}
