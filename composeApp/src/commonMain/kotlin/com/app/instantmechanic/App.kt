package com.app.instantmechanic

import androidx.compose.runtime.Composable
import com.app.instantmechanic.navigation.InstantMechanicNavHost
import com.app.instantmechanic.ui.theme.InstantMechanicTheme

/**
 * The shared app. Koin must be started first.
 *
 * @param pendingMechanicId a garage to open, from a deep link or notification
 * @param videoConsultationContent the platform's video call screen, or null to hide the feature
 */
@Composable
fun App(
    pendingMechanicId: String?,
    onPendingHandled: () -> Unit,
    videoConsultationContent: (@Composable (onCallFinished: () -> Unit) -> Unit)?
) {
    InstantMechanicTheme {
        InstantMechanicNavHost(
            pendingMechanicId = pendingMechanicId,
            onPendingHandled = onPendingHandled,
            videoConsultationContent = videoConsultationContent
        )
    }
}
