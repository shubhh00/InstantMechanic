package com.app.instantmechanic

import androidx.compose.ui.window.ComposeUIViewController
import com.app.instantmechanic.di.initKoin
import platform.UIKit.UIViewController

// Called from ContentView.swift. Deep links, notifications and video calls aren't
// available on iOS yet, so there's no pending garage and no video screen.
@Suppress("FunctionName")
fun MainViewController(): UIViewController {
    initKoin()

    return ComposeUIViewController {
        App(
            pendingMechanicId = null,
            onPendingHandled = {},
            videoConsultationContent = null
        )
    }
}
