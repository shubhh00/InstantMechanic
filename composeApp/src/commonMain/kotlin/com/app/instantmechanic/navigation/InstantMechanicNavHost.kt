package com.app.instantmechanic.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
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
import com.app.instantmechanic.screens.MechanicDetailsScreen
import com.app.instantmechanic.screens.MechanicScreen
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

        composable<Splash> {
            SplashScreen(
                onSplashFinished = {
                    navController.navigate(Home) {
                        popUpTo<Splash> {
                            inclusive = true
                        }
                    }
                }
            )
        }

        composable<Home> {
            val analytics: AnalyticsTracker = koinInject()
            // Injected here, not at the root, so the flags aren't fetched during startup.
            val featureFlags: FeatureFlags = koinInject()
            val videoConsultationEnabled by
                featureFlags.videoConsultationEnabled.collectAsState()

            MechanicScreen(
                viewModel = mechanicViewModel,
                videoConsultationEnabled =
                    videoConsultationEnabled && videoConsultationContent != null,
                onMechanicClick = { mechanicId ->
                    analytics.log(
                        event = "mechanic_opened",
                        params = mapOf("mechanic_id" to mechanicId)
                    )
                    navController.navigate(Details(mechanicId))
                },
                onVideoConsultationClick = {
                    navController.navigate(VideoConsultation) {
                        launchSingleTop = true
                    }
                }
            )
        }

        if (videoConsultationContent != null) {
            composable<VideoConsultation> {
                videoConsultationContent {
                    navController.popBackStack()
                }
            }
        }

        composable<Details> { backStackEntry ->
            val mechanicId = backStackEntry.toRoute<Details>().mechanicId

            MechanicDetailsScreen(
                mechanicId = mechanicId,
                viewModel = mechanicViewModel,
                onBack = {
                    navController.popBackStack()
                },
                onRequestService = {
                    navController.navigate(Request(mechanicId))
                }
            )
        }

        composable<Request> { backStackEntry ->
            val serviceRequestViewModel: ServiceRequestViewModel = koinViewModel()
            val uiState by serviceRequestViewModel.uiState.collectAsState()

            val mechanicId = backStackEntry.toRoute<Request>().mechanicId

            val mechanic = mechanicViewModel.getMechanicById(mechanicId)

            if (mechanic != null) {
                RequestServiceScreen(
                    mechanic = mechanic,
                    uiState = uiState,
                    onBack = {
                        navController.popBackStack()
                    },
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
