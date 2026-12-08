package com.app.instantmechanic.platform

import androidx.compose.runtime.Composable

/** Tells Android when the first useful screen is drawn, for startup measurements. */
@Composable
expect fun ReportDrawnWhen(predicate: () -> Boolean)
