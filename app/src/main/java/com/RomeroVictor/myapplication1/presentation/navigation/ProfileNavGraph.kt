package com.RomeroVictor.myapplication1.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.RomeroVictor.myapplication1.presentation.feature.profile.EditProfileScreen
import com.RomeroVictor.myapplication1.presentation.feature.profile.ProfileScreen
import com.RomeroVictor.myapplication1.presentation.feature.profile.SettingsScreen
import com.RomeroVictor.myapplication1.presentation.feature.profile.SwitchModeScreen
import com.RomeroVictor.myapplication1.presentation.feature.profile.VehicleScreen

fun NavGraphBuilder.profileGraph(nav: NavHostController) {
    composable<ProfileRoute> {
        ProfileScreen(
            onEditProfile = { nav.navigate(EditProfileRoute) },
            onVehicle = { nav.navigate(VehicleRoute) },
            onSwitchMode = { nav.navigate(SwitchModeRoute) },
            onSettings = { nav.navigate(SettingsRoute) },
            onLoggedOut = { nav.navigateClearingStack(WelcomeRoute) },
        )
    }
    composable<EditProfileRoute> { EditProfileScreen(onBack = { nav.popBackStack() }) }
    composable<VehicleRoute> { VehicleScreen(onBack = { nav.popBackStack() }) }
    composable<SwitchModeRoute> {
        SwitchModeScreen(
            onBack = { nav.popBackStack() },
            onSwitched = { role -> nav.navigateClearingStack(homeRouteFor(role)) },
        )
    }
    composable<SettingsRoute> {
        SettingsScreen(
            onBack = { nav.popBackStack() },
            onSwitchMode = { nav.navigate(SwitchModeRoute) },
            onLoggedOut = { nav.navigateClearingStack(WelcomeRoute) },
        )
    }
}
