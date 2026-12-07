package com.RomeroVictor.myapplication1.presentation.navigation

import androidx.navigation.NavGraphBuilder
import androidx.navigation.NavHostController
import androidx.navigation.compose.composable
import com.RomeroVictor.myapplication1.presentation.feature.auth.AccountTypeScreen
import com.RomeroVictor.myapplication1.presentation.feature.auth.LoginScreen
import com.RomeroVictor.myapplication1.presentation.feature.auth.RegisterScreen
import com.RomeroVictor.myapplication1.presentation.feature.auth.SplashScreen
import com.RomeroVictor.myapplication1.presentation.feature.auth.WelcomeScreen

fun NavGraphBuilder.authGraph(nav: NavHostController) {
    composable<SplashRoute> {
        SplashScreen(
            onGoWelcome = { nav.navigateClearingStack(WelcomeRoute) },
            onGoHome = { role -> nav.navigateClearingStack(homeRouteFor(role)) },
        )
    }
    composable<WelcomeRoute> {
        WelcomeScreen(
            onLogin = { nav.navigate(LoginRoute) },
            onRegister = { nav.navigate(RegisterRoute) },
        )
    }
    composable<LoginRoute> {
        LoginScreen(
            onBack = { nav.popBackStack() },
            onRegister = { nav.navigate(RegisterRoute) { popUpTo(WelcomeRoute) } },
            onLoggedIn = { role -> nav.navigateClearingStack(homeRouteFor(role)) },
        )
    }
    composable<RegisterRoute> {
        RegisterScreen(
            onBack = { nav.popBackStack() },
            onLogin = { nav.navigate(LoginRoute) { popUpTo(WelcomeRoute) } },
            onRegistered = { nav.navigate(AccountTypeRoute) { popUpTo(WelcomeRoute) } },
        )
    }
    composable<AccountTypeRoute> {
        AccountTypeScreen(
            onBack = { nav.popBackStack() },
            onDone = { role -> nav.navigateClearingStack(homeRouteFor(role)) },
        )
    }
}
