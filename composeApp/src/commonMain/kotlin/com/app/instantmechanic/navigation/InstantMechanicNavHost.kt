package com.app.instantmechanic.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavBackStackEntry
import androidx.navigation.NavController
import androidx.navigation.NavDestination.Companion.hasRoute
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.toRoute
import com.app.domain.model.ServiceRequest
import com.app.instantmechanic.MechanicViewModel
import com.app.instantmechanic.ServiceRequestViewModel
import com.app.instantmechanic.platform.AnalyticsTracker
import com.app.instantmechanic.platform.FeatureFlags
import com.app.instantmechanic.platform.SyncScheduler
import com.app.instantmechanic.screens.MechanicDetailsScreen
import com.app.instantmechanic.screens.MechanicScreen
import com.app.instantmechanic.screens.MechanicUnavailableContent
import com.app.instantmechanic.screens.RequestServiceScreen
import com.app.instantmechanic.screens.SplashScreen
import org.koin.compose.koinInject
import org.koin.compose.viewmodel.koinViewModel

@Composable
fun InstantMechanicNavHost(
    pendingMechanicId: String?,
    onPendingHandled: () -> Unit,
    videoConsultationContent: (@Composable (onCallFinished: () -> Unit) -> Unit)?
) {
    val navController = rememberNavController()
    val mechanicViewModel: MechanicViewModel = koinViewModel()

    NavHost(
        navController = navController,
        startDestination = Splash
    ) {

        composable<Splash> { backStackEntry ->
            SplashScreen(
                onSplashFinished = {
                    // A deep link may already have replaced the splash screen.
                    navController.ifCurrent(backStackEntry) {
                        navigate(Home) {
                            popUpTo<Splash> {
                                inclusive = true
                            }
                        }
                    }
                }
            )
        }

        composable<Home> { backStackEntry ->
            val analytics: AnalyticsTracker = koinInject()
            // Injected here, not at the root, so the flags aren't fetched during startup.
            val featureFlags: FeatureFlags = koinInject()
            val videoConsultationEnabled by
                featureFlags.videoConsultationEnabled.collectAsState()

            // Sends requests left over from an upload that was cut short.
            val syncScheduler: SyncScheduler = koinInject()
            LaunchedEffect(syncScheduler) {
                syncScheduler.scheduleSync()
            }

            MechanicScreen(
                viewModel = mechanicViewModel,
                videoConsultationEnabled =
                    videoConsultationEnabled && videoConsultationContent != null,
                onMechanicClick = { mechanicId ->
                    navController.ifCurrent(backStackEntry) {
                        analytics.log(
                            event = "mechanic_opened",
                            params = mapOf("mechanic_id" to mechanicId)
                        )
                        navigate(Details(mechanicId))
                    }
                },
                onVideoConsultationClick = {
                    navController.ifCurrent(backStackEntry) {
                        navigate(VideoConsultation) {
                            launchSingleTop = true
                        }
                    }
                }
            )
        }

        if (videoConsultationContent != null) {
            composable<VideoConsultation> { backStackEntry ->
                videoConsultationContent {
                    navController.ifCurrent(backStackEntry) { popBackStack() }
                }
            }
        }

        composable<Details> { backStackEntry ->
            val mechanicId = backStackEntry.toRoute<Details>().mechanicId

            MechanicDetailsScreen(
                mechanicId = mechanicId,
                viewModel = mechanicViewModel,
                onBack = {
                    navController.ifCurrent(backStackEntry) { popBackStack() }
                },
                onRequestService = {
                    navController.ifCurrent(backStackEntry) {
                        navigate(Request(mechanicId))
                    }
                }
            )
        }

        composable<Request> { backStackEntry ->
            val serviceRequestViewModel: ServiceRequestViewModel = koinViewModel()
            val uiState by serviceRequestViewModel.uiState.collectAsState()
            val mechanicUiState by mechanicViewModel.uiState.collectAsState()

            val mechanicId = backStackEntry.toRoute<Request>().mechanicId
            val mechanic = mechanicUiState.mechanics.find { it.id == mechanicId }

            val onBack: () -> Unit = {
                navController.ifCurrent(backStackEntry) { popBackStack() }
            }

            if (mechanic == null) {
                MechanicUnavailableContent(
                    isLoading = mechanicUiState.isInitialLoading ||
                            mechanicUiState.isRefreshing,
                    onBack = onBack
                )
            } else {
                RequestServiceScreen(
                    mechanic = mechanic,
                    uiState = uiState,
                    onBack = onBack,
                    onSubmit = { name, phone, vehicle, service, problem ->
                        serviceRequestViewModel.submitRequest(
                            ServiceRequest(
                                mechanicId = mechanic.id,
                                customerName = name,
                                phoneNumber = phone,
                                vehicleNumber = vehicle,
                                selectedService = service,
                                problemDescription = problem
                            )
                        )
                    },
                    onSuccessDismiss = {
                        serviceRequestViewModel.resetState()

                        navController.popBackStack<Home>(inclusive = false)
                    },
                    onErrorDismiss = {
                        serviceRequestViewModel.resetState()
                    }
                )
            }
        }
    }

    LaunchedEffect(pendingMechanicId) {
        val mechanicId = pendingMechanicId ?: return@LaunchedEffect

        if (navController.currentDestination?.hasRoute<Splash>() == true) {
            navController.navigate(Home) {
                popUpTo<Splash> { inclusive = true }
                launchSingleTop = true
            }
        }

        navController.navigate(Details(mechanicId)) {
            launchSingleTop = true
        }

        onPendingHandled()
    }
}

/**
 * Runs [action] only while [entry] is the screen on top. A screen keeps taking taps while it
 * animates away, so without this a double tap on Back would also close the screen below.
 */
private inline fun NavController.ifCurrent(
    entry: NavBackStackEntry,
    action: NavController.() -> Unit
) {
    if (currentBackStackEntry?.id == entry.id) action()
}
