package com.app.instantmechanic.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.domain.model.Mechanic
import com.app.domain.model.OpeningStatus
import com.app.domain.model.openingStatusNow

@Composable
fun MechanicCard(
    mechanic: Mechanic,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val openingStatus = mechanic.openingStatusNow()

    Card(
        onClick = onClick,
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(
            containerColor = Color.White
        ),
        border = BorderStroke(
            1.dp,
            Color(0xFFE7DDD3)
        )
    ) {
        Column(
            modifier = Modifier.padding(18.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Text(
                    text = mechanic.name,
                    modifier = Modifier.weight(1f),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color(0xFF1C1917)
                )

                OpeningStatusBadge(
                    status = openingStatus,
                    text = when (openingStatus) {
                        OpeningStatus.OPEN -> "Open"
                        OpeningStatus.CLOSED -> "Closed"
                        OpeningStatus.UNKNOWN -> HOURS_UNAVAILABLE
                    },
                    contentPadding = PaddingValues(
                        horizontal = 10.dp,
                        vertical = 4.dp
                    )
                )
            }

            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(5.dp)
            ) {
                Text(
                    text = "★",
                    color = Color(0xFFFF6B0B)
                )

                Text(
                    text = "${mechanic.rating}",
                    color = Color(0xFF1C1917),
                    fontWeight = FontWeight.Medium
                )

                Text(
                    text = "(${mechanic.reviewCount})",
                    color = Color(0xFF746A63)
                )

                Text(
                    text = "•",
                    color = Color(0xFFAAA09A)
                )

                Text(
                    text = "${mechanic.distanceKm} km",
                    color = Color(0xFF1C1917)
                )
            }

            Text(
                text = mechanic.location,
                style = MaterialTheme.typography.bodyMedium,
                color = Color(0xFF746A63)
            )

            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                mechanic.services.sorted().forEach { service ->
                    ServiceChip(
                        service = service
                    )
                }
            }
        }
    }
}