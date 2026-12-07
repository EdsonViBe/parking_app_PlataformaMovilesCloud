package com.RomeroVictor.myapplication1.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.toRoute
import com.RomeroVictor.myapplication1.presentation.feature.driver.CancelReservationScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.ConfirmReservationScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.CreateReservationScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.DriverHomeScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.FiltersScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.MyReservationsScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.ParkingDetailScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.ParkingGalleryScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.ReservationDetailScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.ReservationSuccessScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.SearchResultsScreen
import com.RomeroVictor.myapplication1.presentation.feature.driver.SearchScreen

fun NavGraphBuilder.driverGraph(nav: NavHostController) {
    // ----- Pestañas -----
    composable<DriverHomeRoute> {
        DriverHomeScreen(
            onOpenParking = { nav.navigate(ParkingDetailRoute(it)) },
            onOpenResults = { nav.navigate(SearchResultsRoute) },
            onOpenFilters = { nav.navigate(FiltersRoute) },
            onOpenSearchTab = { nav.navigateToTab(SearchRoute) },
            onOpenProfile = { nav.navigateToTab(ProfileRoute) },
        )
    }
    composable<SearchRoute> {
        SearchScreen(
            onOpenParking = { nav.navigate(ParkingDetailRoute(it)) },
            onOpenFilters = { nav.navigate(FiltersRoute) },
            onOpenProfile = { nav.navigateToTab(ProfileRoute) },
        )
    }
    composable<MyReservationsRoute> {
        MyReservationsScreen(
            onOpenReservation = { nav.navigate(ReservationDetailRoute(it)) },
            onSearch = { nav.navigateToTab(SearchRoute) },
            onOpenProfile = { nav.navigateToTab(ProfileRoute) },
        )
    }

    // ----- Búsqueda -----
    composable<FiltersRoute> {
        FiltersScreen(
            onClose = { nav.popBackStack() },
            onApplied = {
                nav.navigate(SearchResultsRoute) {
                    popUpTo<FiltersRoute> { inclusive = true }
                    launchSingleTop = true
                }
            },
        )
    }
    composable<SearchResultsRoute> {
        SearchResultsScreen(
            onBack = { nav.popBackStack() },
            onOpenParking = { nav.navigate(ParkingDetailRoute(it)) },
            onOpenFilters = { nav.navigate(FiltersRoute) },
        )
    }

    // ----- Cochera -----
    composable<ParkingDetailRoute> { entry ->
        val route = entry.toRoute<ParkingDetailRoute>()
        ParkingDetailScreen(
            onBack = { nav.popBackStack() },
            onOpenGallery = { onLocation -> nav.navigate(ParkingGalleryRoute(route.parkingId, onLocation)) },
            onReserve = { nav.navigate(CreateReservationRoute(route.parkingId)) },
        )
    }
    composable<ParkingGalleryRoute> { entry ->
        val route = entry.toRoute<ParkingGalleryRoute>()
        ParkingGalleryScreen(
            startOnLocation = route.startOnLocation,
            onBack = { nav.popBackStack() },
            onReserve = { nav.navigate(CreateReservationRoute(route.parkingId)) },
        )
    }

    // ----- Reserva -----
    composable<CreateReservationRoute> {
        CreateReservationScreen(
            onBack = { nav.popBackStack() },
            onContinue = { id, day, start, end -> nav.navigate(ConfirmReservationRoute(id, day, start, end)) },
        )
    }
    composable<ConfirmReservationRoute> {
        ConfirmReservationScreen(
            onBack = { nav.popBackStack() },
            onCreated = { reservationId ->
                nav.navigate(ReservationSuccessRoute(reservationId)) {
                    // El flujo de reserva ya terminó: no se debe poder volver a "Confirmar"
                    popUpTo<DriverHomeRoute>()
                }
            },
        )
    }
    composable<ReservationSuccessRoute> {
        ReservationSuccessScreen(
            onGoReservations = { nav.navigateToTab(MyReservationsRoute) },
            onGoHome = { nav.navigateToTab(DriverHomeRoute) },
        )
    }
    composable<ReservationDetailRoute> { entry ->
        val route = entry.toRoute<ReservationDetailRoute>()
        ReservationDetailScreen(
            onBack = { nav.popBackStack() },
            onCancel = { nav.navigate(CancelReservationRoute(route.reservationId)) },
            onOpenMap = { parkingId -> nav.navigate(ParkingGalleryRoute(parkingId, startOnLocation = true)) },
        )
    }
    composable<CancelReservationRoute> {
        CancelReservationScreen(
            onBack = { nav.popBackStack() },
            onSearchAnother = { nav.navigateToTab(SearchRoute) },
            onGoReservations = { nav.navigateToTab(MyReservationsRoute) },
        )
    }
}
