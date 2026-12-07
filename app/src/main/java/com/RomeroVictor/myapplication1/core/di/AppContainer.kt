package com.RomeroVictor.myapplication1.di

import com.RomeroVictor.myapplication1.BuildConfig
import com.RomeroVictor.myapplication1.core.state.AppPreferences
import com.RomeroVictor.myapplication1.core.state.SearchFilterStore
import com.RomeroVictor.myapplication1.data.fake.FakeAuthRepository
import com.RomeroVictor.myapplication1.data.fake.FakeBackend
import com.RomeroVictor.myapplication1.data.fake.FakeGarageRepository
import com.RomeroVictor.myapplication1.data.fake.FakeParkingRepository
import com.RomeroVictor.myapplication1.data.fake.FakeReservationRepository
import com.RomeroVictor.myapplication1.data.remote.NetworkModule
import com.RomeroVictor.myapplication1.data.remote.TokenStore
import com.RomeroVictor.myapplication1.data.repository.AuthRepositoryImpl
import com.RomeroVictor.myapplication1.data.repository.GarageRepositoryImpl
import com.RomeroVictor.myapplication1.data.repository.ParkingRepositoryImpl
import com.RomeroVictor.myapplication1.data.repository.ReservationRepositoryImpl
import com.RomeroVictor.myapplication1.domain.repository.AuthRepository
import com.RomeroVictor.myapplication1.domain.repository.GarageRepository
import com.RomeroVictor.myapplication1.domain.repository.ParkingRepository
import com.RomeroVictor.myapplication1.domain.repository.ReservationRepository
import com.RomeroVictor.myapplication1.domain.usecase.UseCases

/**
 * Contenedor de dependencias (inyección manual).
 *
 * presentation (ViewModel) -> domain (UseCases -> interfaces de repositorio) -> data (Impl -> ApiService -> AWS)
 *
 * El origen de datos se elige con BuildConfig.USE_FAKE_BACKEND (app/build.gradle.kts):
 *  - true  -> repositorios Fake en memoria (para desarrollar sin backend).
 *  - false -> repositorios reales que consumen el API Gateway en BuildConfig.API_BASE_URL.
 */
interface AppContainer {
    val useCases: UseCases
    val searchFilterStore: SearchFilterStore
    val preferences: AppPreferences
}

class DefaultAppContainer(useFakeBackend: Boolean = BuildConfig.USE_FAKE_BACKEND) : AppContainer {

    private val authRepository: AuthRepository
    private val parkingRepository: ParkingRepository
    private val reservationRepository: ReservationRepository
    private val garageRepository: GarageRepository

    init {
        if (useFakeBackend) {
            val fake = FakeBackend()
            authRepository = FakeAuthRepository(fake)
            parkingRepository = FakeParkingRepository(fake)
            reservationRepository = FakeReservationRepository(fake)
            garageRepository = FakeGarageRepository(fake)
        } else {
            val tokenStore = TokenStore()
            val api = NetworkModule.createApi(tokenStore)
            authRepository = AuthRepositoryImpl(api, tokenStore)
            parkingRepository = ParkingRepositoryImpl(api)
            reservationRepository = ReservationRepositoryImpl(api)
            garageRepository = GarageRepositoryImpl(api)
        }
    }

    override val useCases = UseCases(authRepository, parkingRepository, reservationRepository, garageRepository)
    override val searchFilterStore = SearchFilterStore()
    override val preferences = AppPreferences()
}
