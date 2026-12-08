package com.app.instantmechanic.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

/** Shown while the garage is still loading, or when it isn't in the list. */
@Composable
internal fun MechanicUnavailableContent(
    isLoading: Boolean,
    onBack: () -> Unit
) {
    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF3))
            .safeDrawingPadding()
            .padding(16.dp)
    ) {
        TextButton(
            onClick = onBack
        ) {
            Text(
                text = "← Back",
                color = Color(0xFFFF6B0B)
            )
        }

        Box(
            modifier = Modifier.align(Alignment.Center)
        ) {
            if (isLoading) {
                CircularProgressIndicator(color = Color(0xFFFF6B0B))
            } else {
                Text(
                    text = "Mechanic not found",
                    color = Color(0xFF1C1917)
                )
            }
        }
    }
}
