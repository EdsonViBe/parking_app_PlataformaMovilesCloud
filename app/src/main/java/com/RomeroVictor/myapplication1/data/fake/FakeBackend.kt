package com.RomeroVictor.myapplication1.data.fake

import com.RomeroVictor.myapplication1.domain.model.Parking
import com.RomeroVictor.myapplication1.domain.model.Reservation
import com.RomeroVictor.myapplication1.domain.model.Session
import com.RomeroVictor.myapplication1.domain.model.User
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow

/**
 * "Base de datos" en memoria compartida por todos los repositorios Fake, para que lo que hace
 * el conductor (reservar) se vea del lado del propietario (aprobar) y viceversa.
 * Se reemplazará por el backend real en AWS.
 */
class FakeBackend {
    val accounts = mutableMapOf(
        SampleData.carlos.email to (SampleData.carlos to SampleData.DEMO_PASSWORD),
        SampleData.manuel.email to (SampleData.manuel to SampleData.DEMO_PASSWORD),
    )
    val session = MutableStateFlow<Session?>(null)
    val parkings = MutableStateFlow(SampleData.parkings())
    val reservations = MutableStateFlow(SampleData.reservations())
    val favorites = MutableStateFlow(setOf("p-caminoreal"))

    val currentUser: User? get() = session.value?.user

    fun parking(id: String): Parking? = parkings.value.firstOrNull { it.id == id }
    fun reservation(id: String): Reservation? = reservations.value.firstOrNull { it.id == id }

    /** Simula la latencia de red de API Gateway. */
    suspend fun networkDelay(ms: Long = 600) = delay(ms)
}
