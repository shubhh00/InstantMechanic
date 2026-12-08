package com.app.instantmechanic.platform

import androidx.compose.runtime.Composable

// iOS: not implemented: there is no equivalent startup signal.
@Composable
actual fun ReportDrawnWhen(predicate: () -> Boolean) = Unit
