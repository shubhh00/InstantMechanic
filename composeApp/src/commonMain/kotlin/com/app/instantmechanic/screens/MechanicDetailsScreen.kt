package com.app.instantmechanic.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.app.domain.model.OpeningStatus
import com.app.domain.model.isOpenAllDay
import com.app.domain.model.openingStatusNow
import com.app.instantmechanic.MechanicViewModel
import com.app.instantmechanic.utils.formatTimeTo12Hour

@Composable
fun MechanicDetailsScreen(
    mechanicId: String,
    viewModel: MechanicViewModel,
    onBack: () -> Unit,
    onRequestService: () -> Unit
) {
    val uiState by viewModel.uiState.collectAsState()
    val mechanic = uiState.mechanics.find { it.id == mechanicId }

    if (mechanic == null) {
        MechanicUnavailableContent(
            isLoading = uiState.isInitialLoading || uiState.isRefreshing,
            onBack = onBack
        )
        return
    }

    val openingStatus = mechanic.openingStatusNow()
    val isOpenAllDay = mechanic.isOpenAllDay()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(Color(0xFFFFFBF3))
            .safeDrawingPadding()
            .verticalScroll(rememberScrollState())
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {

        TextButton(
            onClick = onBack
        ) {
            Text(
                text = "← Back",
                color = Color(0xFFFF6B0B)
            )
        }

        Text(
            text = mechanic.name,
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            color = Color(0xFF1C1917)
        )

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
                text = if (mechanic.reviewCount == 0) {
                    "No reviews"
                } else {
                    "(${mechanic.reviewCount} reviews)"
                },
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

        OpeningStatusBadge(
            status = openingStatus,
            text = when (openingStatus) {
                OpeningStatus.OPEN -> if (isOpenAllDay) {
                    OPEN_24_HOURS
                } else {
                    "Open until ${formatTimeTo12Hour(mechanic.closeTime)}"
                }

                OpeningStatus.CLOSED ->
                    "Closed • Opens ${formatTimeTo12Hour(mechanic.openTime)}"

                OpeningStatus.UNKNOWN -> HOURS_UNAVAILABLE
            },
            contentPadding = PaddingValues(
                horizontal = 12.dp,
                vertical = 5.dp
            )
        )

        HorizontalDivider(
            color = Color(0xFFE8E0D9)
        )

        DetailSection(
            title = "Address"
        ) {
            Text(
                text = mechanic.address.ifBlank {
                    "Address unavailable"
                },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1C1917)
            )
        }

        HorizontalDivider(
            color = Color(0xFFE8E0D9)
        )

        DetailSection(
            title = "Working hours"
        ) {
            Text(
                text = when {
                    openingStatus == OpeningStatus.UNKNOWN -> HOURS_UNAVAILABLE
                    isOpenAllDay -> OPEN_24_HOURS
                    else -> "${formatTimeTo12Hour(mechanic.openTime)} - ${formatTimeTo12Hour(mechanic.closeTime)}"
                },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = Color(0xFF1C1917)
            )
        }

        HorizontalDivider(
            color = Color(0xFFE8E0D9)
        )

        DetailSection(
            title = "Phone number"
        ) {
            Text(
                text = mechanic.phoneNumber.ifBlank {
                    "Phone number unavailable"
                },
                style = MaterialTheme.typography.bodyLarge,
                fontWeight = FontWeight.SemiBold,
                color = if (mechanic.phoneNumber.isBlank()) {
                    Color(0xFF746A63)
                } else {
                    Color(0xFFFF6B0B)
                }
            )
        }

        HorizontalDivider(
            color = Color(0xFFE8E0D9)
        )

        DetailSection(
            title = "Services"
        ) {
            if (mechanic.services.isEmpty()) {
                Text(
                    text = "No services listed",
                    style = MaterialTheme.typography.bodyMedium,
                    color = Color(0xFF746A63)
                )
            } else {
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    mechanic.services
                        .sortedBy { it.lowercase() }
                        .forEach { service ->
                            ServiceChip(
                                service = service
                            )
                        }
                }
            }
        }

        Button(
            onClick = onRequestService,
            modifier = Modifier
                .fillMaxWidth()
                .height(52.dp),
            shape = RoundedCornerShape(14.dp),
            colors = ButtonDefaults.buttonColors(
                containerColor = Color(0xFFFF6B0B)
            )
        ) {
            Text(
                text = "Request Service",
                color = Color.White,
                fontWeight = FontWeight.Bold
            )
        }
    }
}

@Composable
private fun DetailSection(
    title: String,
    content: @Composable () -> Unit
) {
    Column(
        modifier = Modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(5.dp)
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.labelMedium,
            color = Color(0xFF8B817A)
        )

        content()
    }
}