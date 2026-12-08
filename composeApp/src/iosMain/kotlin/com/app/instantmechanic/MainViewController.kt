package com.app.instantmechanic

import androidx.compose.ui.window.ComposeUIViewController
import platform.UIKit.UIViewController

// Called from ContentView.swift.
@Suppress("FunctionName")
fun MainViewController(): UIViewController = ComposeUIViewController { PlaceholderApp() }
