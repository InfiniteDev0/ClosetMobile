package com.closet.core.navigation

import androidx.compose.runtime.Composable
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import com.closet.domain.model.User
import com.closet.domain.model.UserStatus
import com.closet.feature.auth.AuthScreen
import com.closet.feature.loading.LoggingOutLoadingScreen
import com.closet.feature.loading.RedirectingLoadingScreen
import com.closet.feature.loading.SettingUpClosetLoadingScreen
import com.closet.feature.onboarding.OnboardingScreen
import com.closet.feature.wardrobe.WardrobeScreen

/**
 * Top-level navigation graph for the app. Each feature screen is a composable destination.
 * Navigation logic stays here — screens don't know about each other.
 */
@Composable
fun ClosetApp(startDestination: String) {
    val navController = rememberNavController()

    NavHost(navController = navController, startDestination = startDestination) {
        composable(Routes.AUTH) {
            AuthScreen(
                    onSignedIn = { user: User ->
                        // Always go to redirecting loading after sign-in
                        navController.navigate(Routes.REDIRECTING_LOADING) {
                            popUpTo(Routes.AUTH) { inclusive = true }
                        }
                    }
            )
        }
        composable(Routes.REDIRECTING_LOADING) {
            RedirectingLoadingScreen(
                    onRedirect = { user: User ->
                        when {
                            user.status == UserStatus.NEW || user.gender == null -> {
                                // Incomplete onboarding: Go back to auth (as per rule 1)
                                navController.navigate(Routes.AUTH) {
                                    popUpTo(Routes.REDIRECTING_LOADING) { inclusive = true }
                                }
                            }
                            else -> {
                                // Complete: Go to wardrobe
                                navController.navigate(Routes.WARDROBE) {
                                    popUpTo(Routes.REDIRECTING_LOADING) { inclusive = true }
                                }
                            }
                        }
                    }
            )
        }
        composable(Routes.ONBOARDING) {
            OnboardingScreen(
                    onOnboarded = {
                        // Go to setting up closet loading
                        navController.navigate(Routes.SETTING_UP_CLOSET_LOADING) {
                            popUpTo(Routes.ONBOARDING) { inclusive = true }
                        }
                    }
            )
        }
        composable(Routes.SETTING_UP_CLOSET_LOADING) {
            SettingUpClosetLoadingScreen(
                    onSetupComplete = {
                        // Go to wardrobe
                        navController.navigate(Routes.WARDROBE) {
                            popUpTo(Routes.SETTING_UP_CLOSET_LOADING) { inclusive = true }
                        }
                    }
            )
        }
        composable(Routes.WARDROBE) {
            WardrobeScreen(
                    onSignedOut = {
                        // Go to logging out loading
                        navController.navigate(Routes.LOGGING_OUT_LOADING) {
                            popUpTo(Routes.WARDROBE) { inclusive = true }
                        }
                    }
            )
        }
        composable(Routes.LOGGING_OUT_LOADING) {
            LoggingOutLoadingScreen(
                    onLoggedOut = {
                        // Go to auth
                        navController.navigate(Routes.AUTH) {
                            popUpTo(Routes.LOGGING_OUT_LOADING) { inclusive = true }
                        }
                    }
            )
        }
    }
}
