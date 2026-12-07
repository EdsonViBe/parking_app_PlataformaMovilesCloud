package com.RomeroVictor.myapplication1.data.fake

import com.RomeroVictor.myapplication1.domain.model.Amenity
import com.RomeroVictor.myapplication1.domain.model.District
import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.ParkingStatus
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.domain.model.User
import com.RomeroVictor.myapplication1.domain.model.UserRole
import com.RomeroVictor.myapplication1.domain.model.Vehicle
import com.RomeroVictor.myapplication1.domain.model.VehicleType
import java.time.LocalDate
import java.time.LocalDateTime
import java.time.LocalTime

/**
 * Datos de demostración tomados de los diseños de Stitch.
 * Cuentas demo (contraseña: parking123):
 *  - carlos.mendoza@email.pe  -> Conductor
 *  - manuel.rojas@email.pe    -> Propietario (dueño de Las Begonias, Schell y El Polo)
 */
object SampleData {
    const val DEMO_PASSWORD = "parking123"

    // Imágenes generadas en Stitch (pueden expirar; la UI muestra un placeholder si fallan)
    private const val IMG_INDOOR_SAN_ISIDRO =
        "https://lh3.googleusercontent.com/aida/ALJJyrC4LWk7t26kOwsfmm735vYlMTEvJ_892TrtDWtOiGQYliQjykS_JmgiFF8feMvs5wfpzWvxrRdWZyYXq0x5vriLePZpAXxo8I2iOxIB_mU2f7ZbmM_ND53DxhTmh6Gt1RxcyPQ_fVhGD_uNBumLhlRTFUNsxhLnpsp1De6nEgJoZOyjrWP-x69ZsGOCQWBhxsFdylY4f3tJqtoyH2nFkSjuJC9DERDm9t0hAfLHqC-cHSQs"
    private const val IMG_LARCO =
        "https://lh3.googleusercontent.com/aida/ALJJyrDVxNTjyL_d_skpbjB5gPcV4R806XJySlIi2g2dG54OIsUtXviVbMAX_awEqaRpWgv3tky5ln1A3WEuf2LT3YKvxmTK1y25nNmnLlKzBtv_AZHASccircexVx8E9O_zhjgIAOyZhH9ZjN5BZkKWLkPhY0tfVxoFiPuQrWHYekzIAALRUjYPXNan2zZooEmMPXSNrttd-u_HSucYR23q8uWoSWq-bb07G7N5Mtq43-2L7Gnzfg"
    private const val IMG_EL_POLO =
        "https://lh3.googleusercontent.com/aida/ALJJyrDBMgn32-w7JmbNu1gpg9z8wGef-FG-R6Y8sGfSQFMsiOn33CoV9K8DZFaEZG7mbC1yGZCgbj2qySEIAtdTcPgbvyjvBAGa8X4Y4mV_8dQkdlZRHX7QxSHWcfp9w_AfrxTi0ldTsOG1JaDZ8b7Or_toJWeGnPcdso0-96xeW4FdvzLOsEFRXXS8xTFU5Py28v4ofPQk3dUeGO5oyUfD1kxB4sfVeX8ouSv3tZlW8GPijkaGng"
    private const val IMG_CAMINO_REAL =
        "https://lh3.googleusercontent.com/aida/ALJJyrCacN74WlqPq8uRzsQxKSPT53sFy-mmYAX9jkw2F49sUgPTx_DyW_puImPy_UKNgv36AYjGJDQAAUnNWZqssyRI4SmmfXKPHvg5n40BWFuhFaWR2SZZ0vN-Zg2VFlAJmFmX_6gKGm9FeL5icqYp_5qUbuSBtzgCMuN1_Jr7OkxKSHFKIYcFCSJOnDJhDc6CbPnmwBskOWeWJMb5yhvOa8EusXerei679gJVYlWSkXOIKbGo"
    private const val IMG_CENTRO_FINANCIERO =
        "https://lh3.googleusercontent.com/aida/ALJJyrAO0aYKFhTt9ZhHEql8T9ytbujuGReCWDvUhmg6fVrUeWEREtM3oge5aZj-X0oDAptIgjj79U4M6zSIh_OtgeB19_jK2NWq9vSFwrEM5tjXQu2rwrcSiou3Tjsa3U8uSpgl840tMnkByOMdMxGzVFJqjYdwiFdbXgXyF5KOjcunkx3qT-bj9HvfHuu05k-h3uBULGy2Q7MCeOZKE9RHVuPSekl2MCfjRizV1AuUmheFh7715Q"
    private const val IMG_PRIMAVERA =
        "https://lh3.googleusercontent.com/aida/ALJJyrAwLRK9r5yqIX_L1qEg0Iq_kQHlF8-121fHBjkXRbMcbHaA_pxblorc_0P8YtjXMvlrfyatyVNcfyiNNumkzQtDFrtzPsfbf198YBndLsZB2oFIj2ugocYI6Gjs6Tru0a9sNHdHM-aUgG9sP5jRKzm3ByHXieI2E2X1pI4O_XWKfopBWofKQPK4KhXo4yqGZQ68UKLIbmJJx3jAHOY-Wa5p1iWp2nEif5qvS9P4KbJl7r9xKA"
    private const val IMG_SCHELL =
        "https://lh3.googleusercontent.com/aida/ALJJyrAvZjWl0STCuAtH0o-_9Jfqc1uClcF9idhiS-btog5o5sX-HN7pALuV2y91kUyHiJ2IA02NyMa0UydB4VYEgEM2EWOgV2ASzMzLT4LjsQnTfNtoaDTAXze_OQWS7whcaL033GCY2T_9wRcohNqCszetHezyABLWnRBtise2EoGGxAcu3FE9NOSd63ggRQRu2OccJjSg1crj7nEuevzjNLdzuO3kugmxonEiKNnF00X10u7_GQ"
    private const val IMG_PARDO =
        "https://lh3.googleusercontent.com/aida/ALJJyrAOzcjK-T8L7FAAcoEBA2G_1KGVqPBj_pxJkeIqV4O4fStzvCTXckGllg8iekYSAMjuy9wbzYPyar9xUIDWSmtPHjW-UBIAwbIzvJpWe7c5cmio1PWZlIBhMl6WPMedyXLqgx5epjhz3g_nwAv5LXrDE3pKr_SnQuOFWJPkIClJ9n5KNJVjubYMH_B8HgjtJIU1XvJYJ_Xshw-UxKdwPMHwwQyEp2twU1fFFrLASfVL-wED"

    val carlosVehicle = Vehicle("Toyota", "RAV4", "ABC-789", "Gris Plata", VehicleType.SUV)

    val carlos = User(
        id = "usr-9024",
        fullName = "Carlos Mendoza Rivera",
        email = "carlos.mendoza@email.pe",
        phone = "987654321",
        role = UserRole.DRIVER,
        vehicle = carlosVehicle,
    )

    val manuel = User(
        id = "usr-7311",
        fullName = "Manuel Rojas",
        email = "manuel.rojas@email.pe",
        phone = "912345678",
        role = UserRole.OWNER,
        vehicle = Vehicle("Kia", "Sportage", "BHT-552", "Blanco", VehicleType.SUV),
    )

    private const val OTHER_OWNER = "usr-5120"

    fun parkings(): List<Parking> = listOf(
        Parking(
            id = "p-begonias", ownerId = manuel.id, ownerName = "Manuel R.",
            name = "Cochera Privada Las Begonias",
            description = "Espacio amplio ubicado en el primer sótano de edificio residencial con seguridad permanente y portería. Ideal para personas que laboran en el Centro Financiero de San Isidro. Fácil acceso para maniobrar y altura libre de 2.20 metros.",
            address = "Calle Las Begonias 380", district = District.SAN_ISIDRO,
            pricePerHour = 6.50, pricePerDay = 45.0, openTime = "06:00", closeTime = "23:00",
            totalSpots = 4, occupiedSpots = 1,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.SUV, VehicleType.MOTO),
            amenities = setOf(Amenity.ROOFED, Amenity.CCTV, Amenity.ELECTRIC_GATE, Amenity.LED_LIGHTING),
            maxHeightMeters = 2.20, rating = 4.9, reviewsCount = 42, distanceMeters = 450,
            imageUrls = listOf(IMG_INDOOR_SAN_ISIDRO, IMG_CAMINO_REAL, IMG_CENTRO_FINANCIERO),
            accessInstructions = "Ingreso por la rampa derecha del portón azul. Tocar timbre 102 para apertura de portón si no cuenta con código digital en la aplicación.",
            level = "Sótano 1",
            references = listOf(
                "Estación Canaval y Moreyra|A 150 metros (Metropolitano) • 2 min a pie",
                "Edificio Interbank|Directamente al frente cruzando la vía principal",
                "Av. Javier Prado Este|A solo 2 cuadras • Conexión directa a vía expresa",
            ),
            completedReservations = 14, incidents = 0,
        ),
        Parking(
            id = "p-schell", ownerId = manuel.id, ownerName = "Manuel R.",
            name = "Estacionamiento Schell",
            description = "Cochera residencial con portón automático y acceso directo desde la calle. A pasos del Parque Kennedy.",
            address = "Calle Schell 452", district = District.MIRAFLORES,
            pricePerHour = 7.00, pricePerDay = 50.0, openTime = "07:00", closeTime = "23:00",
            totalSpots = 5, occupiedSpots = 4,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.SUV, VehicleType.MOTO),
            amenities = setOf(Amenity.ROOFED, Amenity.CCTV, Amenity.ELECTRIC_GATE),
            maxHeightMeters = 2.10, rating = 4.8, reviewsCount = 87, distanceMeters = 250,
            imageUrls = listOf(IMG_SCHELL), level = "Piso 1",
            accessInstructions = "Portón negro con sensor. Indicar el código de reserva al conserje.",
            completedReservations = 9,
        ),
        Parking(
            id = "p-elpolo", ownerId = manuel.id, ownerName = "Manuel R.",
            name = "Cochera Residencial El Polo",
            description = "Cochera privada en condominio con áreas verdes y vigilancia permanente.",
            address = "Av. El Polo 120", district = District.SURCO,
            pricePerHour = 5.00, pricePerDay = 30.0, openTime = "07:00", closeTime = "22:00",
            totalSpots = 2, occupiedSpots = 0,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.SUV),
            amenities = setOf(Amenity.SECURITY_GUARD, Amenity.LED_LIGHTING),
            rating = 4.6, reviewsCount = 21, distanceMeters = 2800,
            imageUrls = listOf(IMG_EL_POLO), status = ParkingStatus.PAUSED,
            accessInstructions = "Identificarse en garita con DNI.",
            completedReservations = 2,
        ),
        Parking(
            id = "p-kennedy", ownerId = OTHER_OWNER, ownerName = "Lucía P.",
            name = "Cochera Parque Kennedy",
            description = "A media cuadra del Parque Kennedy, ideal para visitas cortas en Miraflores.",
            address = "Av. Larco 450", district = District.MIRAFLORES,
            pricePerHour = 6.00, openTime = "07:00", closeTime = "23:00",
            totalSpots = 3, occupiedSpots = 1,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.SUV, VehicleType.MOTO),
            amenities = setOf(Amenity.CCTV), rating = 4.8, reviewsCount = 142, distanceMeters = 450,
            imageUrls = listOf(IMG_LARCO),
        ),
        Parking(
            id = "p-caminoreal", ownerId = OTHER_OWNER, ownerName = "Lucía P.",
            name = "Estacionamiento Camino Real",
            description = "Sótano techado con seguridad, abierto las 24 horas.",
            address = "Calle Choquehuanca 120", district = District.SAN_ISIDRO,
            pricePerHour = 7.50, is24Hours = true, totalSpots = 6, occupiedSpots = 2,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.PICKUP),
            amenities = setOf(Amenity.ROOFED, Amenity.CCTV, Amenity.SECURITY_GUARD),
            maxHeightMeters = 2.20, rating = 4.9, reviewsCount = 210, distanceMeters = 900,
            imageUrls = listOf(IMG_CAMINO_REAL),
        ),
        Parking(
            id = "p-centro", ownerId = OTHER_OWNER, ownerName = "Jorge V.",
            name = "Cochera Centro Financiero",
            description = "Estacionamiento con videovigilancia junto a las torres empresariales de San Isidro.",
            address = "Calle Las Begonias 415", district = District.SAN_ISIDRO,
            pricePerHour = 8.00, openTime = "06:00", closeTime = "22:00", totalSpots = 8, occupiedSpots = 5,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.SUV),
            amenities = setOf(Amenity.CCTV, Amenity.SECURITY_GUARD, Amenity.ROOFED, Amenity.REMOTE_ACCESS),
            rating = 4.7, reviewsCount = 98, distanceMeters = 700,
            imageUrls = listOf(IMG_CENTRO_FINANCIERO),
        ),
        Parking(
            id = "p-primavera", ownerId = OTHER_OWNER, ownerName = "Rosa M.",
            name = "Estacionamiento Primavera",
            description = "Opción económica con punto de carga para vehículos eléctricos.",
            address = "Av. Primavera 780", district = District.SURCO,
            pricePerHour = 5.50, openTime = "08:00", closeTime = "20:00", totalSpots = 10, occupiedSpots = 3,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.MOTO, VehicleType.PICKUP),
            amenities = setOf(Amenity.EV_CHARGER, Amenity.LED_LIGHTING),
            rating = 4.5, reviewsCount = 64, distanceMeters = 2800,
            imageUrls = listOf(IMG_PRIMAVERA),
        ),
        Parking(
            id = "p-pardo", ownerId = OTHER_OWNER, ownerName = "Jorge V.",
            name = "Estacionamiento Pardo Express",
            description = "Servicio 24 horas con valet opcional sobre la Av. José Pardo.",
            address = "Av. José Pardo 620", district = District.MIRAFLORES,
            pricePerHour = 7.00, is24Hours = true, totalSpots = 12, occupiedSpots = 7,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.SUV),
            amenities = setOf(Amenity.ROOFED, Amenity.CCTV, Amenity.SECURITY_GUARD),
            maxHeightMeters = 2.10, rating = 4.7, reviewsCount = 75, distanceMeters = 480,
            imageUrls = listOf(IMG_PARDO),
        ),
        Parking(
            id = "p-balta", ownerId = OTHER_OWNER, ownerName = "Rosa M.",
            name = "Cochera Balta",
            description = "Cochera al aire libre frente al malecón, tarifa económica.",
            address = "Malecón Balta 115", district = District.MIRAFLORES,
            pricePerHour = 5.00, openTime = "07:00", closeTime = "21:00", totalSpots = 4, occupiedSpots = 1,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.MOTO),
            amenities = setOf(Amenity.LED_LIGHTING), rating = 4.4, reviewsCount = 33, distanceMeters = 850,
            imageUrls = listOf(IMG_PRIMAVERA),
        ),
        Parking(
            id = "p-larco", ownerId = OTHER_OWNER, ownerName = "Lucía P.",
            name = "Estacionamiento Larco",
            description = "Acceso fácil con portón automático sobre la Av. José Larco.",
            address = "Av. José Larco 780", district = District.MIRAFLORES,
            pricePerHour = 7.00, openTime = "06:00", closeTime = "23:30", totalSpots = 6, occupiedSpots = 2,
            vehicleTypes = setOf(VehicleType.SEDAN, VehicleType.PICKUP, VehicleType.MOTO),
            amenities = setOf(Amenity.ELECTRIC_GATE, Amenity.CCTV), rating = 4.6, reviewsCount = 51,
            distanceMeters = 1200, imageUrls = listOf(IMG_LARCO),
        ),
    )

    fun reservations(): List<Reservation> {
        val today = LocalDate.now()
        val now = LocalDateTime.now()
        val ps = parkings().associateBy { it.id }
        fun res(
            id: String, parkingId: String, driverId: String, driverName: String, phone: String,
            vehicle: Vehicle, date: LocalDate, start: String, end: String,
            status: ReservationStatus, createdMinutesAgo: Long, spot: String? = null, trips: Int = 12,
        ): Reservation {
            val p = ps.getValue(parkingId)
            return Reservation(
                id = id, code = "#RES-2024-$id", parkingId = p.id, parkingName = p.name,
                parkingAddress = p.address, district = p.district, parkingImageUrl = p.coverImage,
                spotLabel = spot, driverId = driverId, driverName = driverName, driverPhone = phone,
                driverTrips = trips, vehicle = vehicle, date = date,
                startTime = LocalTime.parse(start), endTime = LocalTime.parse(end),
                pricePerHour = p.pricePerHour, status = status,
                createdAt = now.minusMinutes(createdMinutesAgo),
            )
        }

        val mariana = Vehicle("Honda", "Civic", "F3G-214", "Azul Noche", VehicleType.SEDAN)
        val jorge = Vehicle("Hyundai", "Tucson", "BMZ-412", "Blanca", VehicleType.SUV)
        val valeria = Vehicle("Mazda", "CX-5", "D4K-902", "Rojo", VehicleType.SUV)
        val rodrigo = Vehicle("Nissan", "Sentra", "B8X-551", "Gris", VehicleType.SEDAN)
        val luis = Vehicle("Chevrolet", "Onix", "AKL-310", "Negro", VehicleType.SEDAN)

        return listOf(
            // Reservas del conductor demo (Carlos)
            res("8841", "p-begonias", carlos.id, "Carlos Mendoza", carlos.phone, carlosVehicle, today, "08:30", "12:30", ReservationStatus.PENDING, 12, "Plaza A-14 • Sótano 1", 18),
            res("7910", "p-pardo", carlos.id, "Carlos Mendoza", carlos.phone, carlosVehicle, today.plusDays(1), "10:00", "14:00", ReservationStatus.CONFIRMED, 600, "Plaza B-03"),
            res("6502", "p-balta", carlos.id, "Carlos Mendoza", carlos.phone, carlosVehicle, today.minusDays(3), "09:00", "11:00", ReservationStatus.FINISHED, 5000),
            res("6377", "p-kennedy", carlos.id, "Carlos Mendoza", carlos.phone, carlosVehicle, today.minusDays(5), "15:00", "17:00", ReservationStatus.CANCELLED, 8000),
            // Reservas recibidas por el propietario demo (Manuel)
            res("7915", "p-schell", "drv-mariana", "Mariana Solís", "955111222", mariana, today, "14:00", "17:00", ReservationStatus.CONFIRMED, 120, "Plaza A-02", 25),
            res("9108", "p-elpolo", "drv-jorge", "Jorge Díaz", "944333555", jorge, today.plusDays(1), "09:00", "13:00", ReservationStatus.PENDING, 25, "Plaza 1", 1),
            res("9110", "p-begonias", "drv-valeria", "Valeria Castro", "933777888", valeria, today, "08:00", "11:00", ReservationStatus.IN_PROGRESS, 200, "Plaza B-02", 7),
            res("8821", "p-begonias", "drv-mariana", "Mariana Solís", "955111222", mariana, today.minusDays(2), "09:00", "13:00", ReservationStatus.FINISHED, 4000, "Plaza A-14", 25),
            res("8794", "p-schell", "drv-rodrigo", "Rodrigo Paredes", "966222444", rodrigo, today.minusDays(4), "14:00", "16:30", ReservationStatus.FINISHED, 7000, "Plaza A-01", 4),
            res("8750", "p-begonias", "drv-valeria", "Valeria Castro", "933777888", valeria, today.minusDays(6), "10:00", "12:00", ReservationStatus.CANCELLED, 9500, null, 7),
            res("8702", "p-elpolo", "drv-luis", "Luis Ramírez", "922888999", luis, today.minusDays(9), "08:00", "11:00", ReservationStatus.REJECTED, 14000, null, 2),
        )
    }
}
