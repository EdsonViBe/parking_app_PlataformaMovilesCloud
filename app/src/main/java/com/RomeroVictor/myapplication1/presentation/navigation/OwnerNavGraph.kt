package com.RomeroVictor.myapplication1.presentation.navigation

import androidx.compose.runtime.remember
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import androidx.navigation.compose.dialog
import androidx.navigation.compose.navigation
import androidx.navigation.toRoute
import com.RomeroVictor.myapplication1.di.appViewModelFactory
import com.RomeroVictor.myapplication1.domain.model.ReservationStatus
import com.RomeroVictor.myapplication1.presentation.feature.owner.ActivitySummaryScreen
import com.RomeroVictor.myapplication1.presentation.feature.owner.DeleteGarageDialog
import com.RomeroVictor.myapplication1.presentation.feature.owner.EditGarageScreen
import com.RomeroVictor.myapplication1.presentation.feature.owner.GarageDetailScreen
import com.RomeroVictor.myapplication1.presentation.feature.owner.ManageRequestScreen
import com.RomeroVictor.myapplication1.presentation.feature.owner.MyGaragesScreen
import com.RomeroVictor.myapplication1.presentation.feature.owner.OwnerDashboardScreen
import com.RomeroVictor.myapplication1.presentation.feature.owner.OwnerReservationsScreen
import com.RomeroVictor.myapplication1.presentation.feature.owner.PendingRequestsScreen
import com.RomeroVictor.myapplication1.presentation.feature.owner.PublishGarageViewModel
import com.RomeroVictor.myapplication1.presentation.feature.owner.PublishStep1Screen
import com.RomeroVictor.myapplication1.presentation.feature.owner.PublishStep2Screen
import com.RomeroVictor.myapplication1.presentation.feature.owner.ReceivedReservationDetailScreen
import com.RomeroVictor.myapplication1.presentation.feature.owner.ReservationHistoryScreen

fun NavGraphBuilder.ownerGraph(nav: NavHostController) {
    // ----- Pestañas -----
    composable<OwnerDashboardRoute> {
        OwnerDashboardScreen(
            onOpenGarage = { nav.navigate(GarageDetailRoute(it)) },
            onPublish = { nav.navigate(PublishGarageGraph) },
            onSeeAllGarages = { nav.navigateToTab(MyGaragesRoute) },
            onOpenReservation = { nav.navigate(ReceivedReservationDetailRoute(it)) },
            onOpenSummary = { nav.navigate(ActivitySummaryRoute) },
            onOpenProfile = { nav.navigateToTab(ProfileRoute) },
            onSwitchedToDriver = { nav.navigateClearingStack(DriverHomeRoute) },
        )
    }
    composable<MyGaragesRoute> {
        MyGaragesScreen(
            onOpenGarage = { nav.navigate(GarageDetailRoute(it)) },
            onEditGarage = { nav.navigate(EditGarageRoute(it)) },
            onDeleteGarage = { nav.navigate(DeleteGarageRoute(it)) },
            onPublish = { nav.navigate(PublishGarageGraph) },
            onOpenProfile = { nav.navigateToTab(ProfileRoute) },
        )
    }
    composable<OwnerReservationsRoute> {
        OwnerReservationsScreen(
            onOpenReservation = { r ->
                if (r.status == ReservationStatus.PENDING) nav.navigate(ManageRequestRoute(r.id))
                else nav.navigate(ReceivedReservationDetailRoute(r.id))
            },
            onOpenPending = { nav.navigate(PendingRequestsRoute) },
            onOpenHistory = { nav.navigate(ReservationHistoryRoute) },
            onOpenProfile = { nav.navigateToTab(ProfileRoute) },
        )
    }

    // ----- Cocheras -----
    composable<GarageDetailRoute> { entry ->
        val id = entry.toRoute<GarageDetailRoute>().garageId
        GarageDetailScreen(
            onBack = { nav.popBackStack() },
            onEdit = { nav.navigate(EditGarageRoute(id)) },
            onDelete = { nav.navigate(DeleteGarageRoute(id)) },
        )
    }
    composable<EditGarageRoute> { EditGarageScreen(onBack = { nav.popBackStack() }) }
    dialog<DeleteGarageRoute> {
        DeleteGarageDialog(
            onDismiss = { nav.popBackStack() },
            onDeleted = {
                nav.navigate(MyGaragesRoute) {
                    popUpTo<OwnerDashboardRoute>()
                    launchSingleTop = true
                }
            },
        )
    }

    // Grafo anidado: el PublishGarageViewModel vive mientras dure el flujo (pasos 1 y 2)
    navigation<PublishGarageGraph>(startDestination = PublishStep1Route) {
        composable<PublishStep1Route> { entry ->
            val parent = remember(entry) { nav.getBackStackEntry(PublishGarageGraph) }
            val vm: PublishGarageViewModel = viewModel(parent, factory = appViewModelFactory { c, _ -> PublishGarageViewModel(c.useCases.validateGarageDraft, c.useCases.publishGarage) })
            PublishStep1Screen(vm, onCancel = { nav.popBackStack() }, onContinue = { nav.navigate(PublishStep2Route) })
        }
        composable<PublishStep2Route> { entry ->
            val parent = remember(entry) { nav.getBackStackEntry(PublishGarageGraph) }
            val vm: PublishGarageViewModel = viewModel(parent, factory = appViewModelFactory { c, _ -> PublishGarageViewModel(c.useCases.validateGarageDraft, c.useCases.publishGarage) })
            PublishStep2Screen(
                vm,
                onBack = { nav.popBackStack() },
                onPublished = { parking ->
                    nav.navigate(GarageDetailRoute(parking.id)) {
                        popUpTo<PublishGarageGraph> { inclusive = true }
                    }
                },
            )
        }
    }

    // ----- Reservas recibidas -----
    composable<PendingRequestsRoute> {
        PendingRequestsScreen(onBack = { nav.popBackStack() }, onOpenRequest = { nav.navigate(ManageRequestRoute(it)) })
    }
    composable<ReceivedReservationDetailRoute> {
        ReceivedReservationDetailScreen(onBack = { nav.popBackStack() }, onManage = { nav.navigate(ManageRequestRoute(it)) })
    }
    composable<ManageRequestRoute> {
        ManageRequestScreen(onBack = { nav.popBackStack() }, onDone = { nav.popBackStack() })
    }
    composable<ReservationHistoryRoute> {
        ReservationHistoryScreen(onBack = { nav.popBackStack() }, onOpenReservation = { nav.navigate(ReceivedReservationDetailRoute(it)) })
    }
    composable<ActivitySummaryRoute> {
        ActivitySummaryScreen(
            onBack = { nav.popBackStack() },
            onOpenReservation = { nav.navigate(ReceivedReservationDetailRoute(it)) },
            onSeeHistory = { nav.navigate(ReservationHistoryRoute) },
        )
    }
}
