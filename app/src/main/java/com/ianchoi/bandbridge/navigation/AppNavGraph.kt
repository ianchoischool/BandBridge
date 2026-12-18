package com.ianchoi.bandbridge.navigation

import androidx.compose.animation.AnimatedContentTransitionScope
import androidx.compose.animation.core.tween
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.navigation.NavHostController
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import com.ianchoi.bandbridge.ui.app.AppViewModel
import com.ianchoi.bandbridge.ui.deviceinfo.DeviceInfoScreen
import com.ianchoi.bandbridge.ui.devices.DevicesScreen
import com.ianchoi.bandbridge.ui.home.HomeScreen
import com.ianchoi.bandbridge.settings.SettingsScreen

@Composable
fun AppNavGraph(
    navController: NavHostController,
    appViewModel: AppViewModel,
    modifier: Modifier = Modifier,
) {
    NavHost(
        navController = navController,
        startDestination = AppDestination.Home.route,
        modifier = modifier,
        enterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(220),
            )
        },
        exitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.Start,
                animationSpec = tween(220),
            )
        },
        popEnterTransition = {
            slideIntoContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(220),
            )
        },
        popExitTransition = {
            slideOutOfContainer(
                AnimatedContentTransitionScope.SlideDirection.End,
                animationSpec = tween(220),
            )
        },
    ) {
        composable(AppDestination.Home.route) {
            HomeScreen(appViewModel = appViewModel)
        }
        composable(AppDestination.Devices.route) {
            DevicesScreen(appViewModel = appViewModel)
        }
        composable(AppDestination.DeviceInfo.route) {
            DeviceInfoScreen(appViewModel = appViewModel)
        }
        composable(AppDestination.Settings.route) {
            SettingsScreen(appViewModel = appViewModel)
        }
    }
}

