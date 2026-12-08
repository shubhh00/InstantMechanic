package com.app.instantmechanic.screens

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import com.app.domain.model.OpeningStatus

internal const val HOURS_UNAVAILABLE = "Hours unavailable"
internal const val OPEN_24_HOURS = "Open 24 hours"

@Composable
internal fun OpeningStatusBadge(
    status: OpeningStatus,
    text: String,
    contentPadding: PaddingValues
) {
    Surface(
        shape = RoundedCornerShape(50),
        color = when (status) {
            OpeningStatus.OPEN -> Color(0xFFEAF7E6)
            OpeningStatus.CLOSED -> Color(0xFFFFECEA)
            OpeningStatus.UNKNOWN -> Color(0xFFF3EEEA)
        }
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(contentPadding),
            color = when (status) {
                OpeningStatus.OPEN -> Color(0xFF2E7D32)
                OpeningStatus.CLOSED -> Color(0xFFC62828)
                OpeningStatus.UNKNOWN -> Color(0xFF746A63)
            },
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
