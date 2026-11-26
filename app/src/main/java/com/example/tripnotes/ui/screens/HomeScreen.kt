package com.example.tripnotes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tripnotes.domain.model.Trip
import com.example.tripnotes.ui.theme.TripNotesTheme
import com.example.tripnotes.ui.widgets.ExpandableSection
import com.example.tripnotes.ui.widgets.FooterWithPrimaryButton
import com.example.tripnotes.ui.widgets.HeaderWithProfile
import com.example.tripnotes.ui.widgets.TripCard

@Composable
fun HomeScreen(
    onProfileClick: () -> Unit = {},
    onCreateTripClick: () -> Unit = {},
    onTripClick: (Int) -> Unit = {},
) {
    val currentTrips = emptyList<Trip>()
    val plannedTrips = emptyList<Trip>()
    val pastTrips = emptyList<Trip>()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderWithProfile(
            title = "Ваши поездки",
            onProfileClick = onProfileClick,

        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            ExpandableSection(title = "Прошедшие", initiallyExpanded = false) {
                if (pastTrips.isEmpty()) {
                    Text(
                        "Пока пусто",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    pastTrips.forEach { trip ->
                        TripCard(
                            trip = trip,
                            onClick = { onTripClick(trip.id) },
                        )
                    }
                }
            }

            ExpandableSection(title = "Текущие") {
                if (currentTrips.isEmpty()) {
                    Text(
                        "Пока пусто",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    currentTrips.forEach { trip ->
                        TripCard(
                            trip = trip,
                            onClick = { onTripClick(trip.id) },
                        )
                    }
                }
            }

            ExpandableSection(title = "В планах", initiallyExpanded = false) {
                if (plannedTrips.isEmpty()) {
                    Text(
                        "Пока пусто",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                } else {
                    plannedTrips.forEach { trip ->
                        TripCard(
                            trip = trip,
                            onClick = { onTripClick(trip.id) },
                        )
                    }
                }
            }
        }

        FooterWithPrimaryButton(
            buttonText = "Создать",
            onButtonClick = onCreateTripClick
        )
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    TripNotesTheme {
        HomeScreen()
    }
}