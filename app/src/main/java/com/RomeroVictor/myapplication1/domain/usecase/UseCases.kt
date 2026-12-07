package com.RomeroVictor.myapplication1.domain.usecase

import com.RomeroVictor.myapplication1.domain.repository.AuthRepository
import com.RomeroVictor.myapplication1.domain.repository.GarageRepository
import com.RomeroVictor.myapplication1.domain.repository.ParkingRepository
import com.RomeroVictor.myapplication1.domain.repository.ReservationRepository

/**
 * Agrupa todos los casos de uso de la app. Los ViewModels reciben solo los que necesitan
 * (vía di/ViewModelFactory). Si migran a Hilt, cada caso de uso se vuelve @Inject constructor.
 */
class UseCases(
    auth: AuthRepository,
    parkings: ParkingRepository,
    reservations: ReservationRepository,
    garages: GarageRepository,
) {
    // Auth / perfil
    val observeSession = ObserveSessionUseCase(auth)
    val observeUserRole = ObserveUserRoleUseCase(auth)
    val login = LoginUseCase(auth)
    val register = RegisterUseCase(auth)
    val switchRole = SwitchRoleUseCase(auth)
    val updateProfile = UpdateProfileUseCase(auth)
    val updateVehicle = UpdateVehicleUseCase(auth)
    val logout = LogoutUseCase(auth)

    // Cocheras (conductor)
    val getFeaturedParkings = GetFeaturedParkingsUseCase(parkings)
    val searchParkings = SearchParkingsUseCase(parkings)
    val getParkingDetail = GetParkingDetailUseCase(parkings)
    val observeFavorites = ObserveFavoritesUseCase(parkings)
    val toggleFavorite = ToggleFavoriteUseCase(parkings)

    // Reservas
    val observeDriverReservations = ObserveDriverReservationsUseCase(reservations)
    val observeOwnerReservations = ObserveOwnerReservationsUseCase(reservations)
    val getReservation = GetReservationUseCase(reservations)
    val createReservation = CreateReservationUseCase(reservations)
    val cancelReservation = CancelReservationUseCase(reservations)
    val approveReservation = ApproveReservationUseCase(reservations)
    val rejectReservation = RejectReservationUseCase(reservations)

    // Cocheras (propietario)
    val validateGarageDraft = ValidateGarageDraftUseCase()
    val observeMyGarages = ObserveMyGaragesUseCase(garages)
    val getGarage = GetGarageUseCase(garages)
    val publishGarage = PublishGarageUseCase(garages, validateGarageDraft)
    val updateGarage = UpdateGarageUseCase(garages, validateGarageDraft)
    val setGarageStatus = SetGarageStatusUseCase(garages)
    val deleteGarage = DeleteGarageUseCase(garages)
}
