package com.RomeroVictor.myapplication1.domain.model

enum class District(val label: String) {
    SAN_ISIDRO("San Isidro"),
    MIRAFLORES("Miraflores"),
    SURCO("Santiago de Surco"),
    SAN_BORJA("San Borja"),
    BARRANCO("Barranco"),
    LA_MOLINA("La Molina"),
    MAGDALENA("Magdalena del Mar"),
    CERCADO("Cercado de Lima"),
}

enum class VehicleType(val label: String) {
    SEDAN("Auto sedán"),
    SUV("Camioneta / SUV"),
    MOTO("Motocicleta"),
    PICKUP("Van / Pickup"),
}

enum class Amenity(val label: String, val description: String) {
    ROOFED("Cochera techada", "Protección contra lluvia y sol intenso"),
    CCTV("Cámaras 24/7", "Circuito cerrado CCTV con grabación"),
    ELECTRIC_GATE("Portón eléctrico", "Apertura con control o sensor"),
    SECURITY_GUARD("Vigilancia presencial", "Personal de seguridad en el ingreso"),
    LED_LIGHTING("Iluminación LED", "Área y rampa totalmente iluminada"),
    EV_CHARGER("Punto carga EV", "Cargador para vehículos eléctricos"),
    REMOTE_ACCESS("Acceso sin llave", "Apertura con código QR o Bluetooth en app"),
}

enum class ParkingStatus { ACTIVE, PAUSED }

data class Parking(
    val id: String,
    val ownerId: String,
    val ownerName: String,
    val name: String,
    val description: String,
    val address: String,
    val district: District,
    val pricePerHour: Double,
    val pricePerDay: Double? = null,
    /** Formato "HH:mm". Se ignoran cuando [is24Hours] es true. */
    val openTime: String = "06:00",
    val closeTime: String = "23:00",
    val is24Hours: Boolean = false,
    val totalSpots: Int = 1,
    val occupiedSpots: Int = 0,
    val vehicleTypes: Set<VehicleType> = setOf(VehicleType.SEDAN),
    val amenities: Set<Amenity> = emptySet(),
    val maxHeightMeters: Double? = null,
    val rating: Double = 0.0,
    val reviewsCount: Int = 0,
    /** Distancia al usuario (la calculará el backend o el cliente con la ubicación). */
    val distanceMeters: Int? = null,
    val imageUrls: List<String> = emptyList(),
    val status: ParkingStatus = ParkingStatus.ACTIVE,
    val accessInstructions: String = "",
    val level: String? = null,
    /** Puntos de referencia con formato "Título|Detalle". */
    val references: List<String> = emptyList(),
    val completedReservations: Int = 0,
    val incidents: Int = 0,
) {
    val availableSpots: Int get() = (totalSpots - occupiedSpots).coerceAtLeast(0)
    val isActive: Boolean get() = status == ParkingStatus.ACTIVE
    val isAvailableNow: Boolean get() = isActive && availableSpots > 0
    val coverImage: String? get() = imageUrls.firstOrNull()
    val scheduleLabel: String get() = if (is24Hours) "Abierto 24 horas" else "$openTime - $closeTime"
    val occupancyRatio: Float get() = if (totalSpots == 0) 0f else occupiedSpots.toFloat() / totalSpots
}

enum class PriceRange(val label: String, val hint: String, val maxPrice: Double) {
    ECONOMIC("Económico", "< S/ 5", 5.0),
    STANDARD("Estándar", "S/ 5 - 8", 8.0),
    PREMIUM("Premium", "> S/ 8", 12.0),
}

enum class TimeSlot(val label: String) {
    ANY("Cualquier horario"),
    MORNING("Mañana"),
    AFTERNOON("Tarde"),
    NIGHT("Noche / 24 Horas"),
}

enum class SortOption(val label: String) { DISTANCE("Cercanía"), PRICE("Menor precio") }

/** Criterios de búsqueda. Se mapean 1:1 a query params de GET /parkings. */
data class SearchFilters(
    val query: String = "",
    val districts: Set<District> = emptySet(),
    val maxPricePerHour: Double = MAX_PRICE,
    val vehicleTypes: Set<VehicleType> = emptySet(),
    val onlyAvailableNow: Boolean = false,
    val onlyRoofed: Boolean = false,
    val onlySecurity24h: Boolean = false,
    val onlyRemoteAccess: Boolean = false,
    val only24Hours: Boolean = false,
    val timeSlot: TimeSlot = TimeSlot.ANY,
    val sort: SortOption = SortOption.DISTANCE,
) {
    val activeCount: Int
        get() = listOf(
            districts.isNotEmpty(),
            maxPricePerHour < MAX_PRICE,
            vehicleTypes.isNotEmpty(),
            onlyAvailableNow,
            onlyRoofed,
            onlySecurity24h,
            onlyRemoteAccess,
            only24Hours,
            timeSlot != TimeSlot.ANY,
        ).count { it }

    companion object {
        const val MIN_PRICE = 3.0
        const val MAX_PRICE = 12.0
    }
}

/** Datos del formulario "Publicar / Editar cochera". Se envían en POST|PUT /parkings. */
data class GarageDraft(
    val name: String = "",
    val description: String = "",
    val address: String = "",
    val district: District = District.SAN_ISIDRO,
    val pricePerHour: String = "7.00",
    val pricePerDay: String = "35.00",
    val is24Hours: Boolean = false,
    val openTime: String = "07:00",
    val closeTime: String = "23:00",
    val spots: Int = 1,
    val vehicleTypes: Set<VehicleType> = setOf(VehicleType.SEDAN, VehicleType.SUV),
    val amenities: Set<Amenity> = setOf(Amenity.ROOFED, Amenity.CCTV, Amenity.ELECTRIC_GATE, Amenity.LED_LIGHTING),
    val accessInstructions: String = "",
    val maxHeight: String = "2.20",
) {
    companion object {
        fun from(p: Parking) = GarageDraft(
            name = p.name,
            description = p.description,
            address = p.address,
            district = p.district,
            pricePerHour = "%.2f".format(java.util.Locale.US, p.pricePerHour),
            pricePerDay = p.pricePerDay?.let { "%.2f".format(java.util.Locale.US, it) }.orEmpty(),
            is24Hours = p.is24Hours,
            openTime = p.openTime,
            closeTime = p.closeTime,
            spots = p.totalSpots,
            vehicleTypes = p.vehicleTypes,
            amenities = p.amenities,
            accessInstructions = p.accessInstructions,
            maxHeight = p.maxHeightMeters?.let { "%.2f".format(java.util.Locale.US, it) }.orEmpty(),
        )
    }
}
