package com.example.tripnotes.ui.screens.home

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
import com.example.tripnotes.data.models.Trip
import com.example.tripnotes.ui.theme.TripNotesTheme
import com.example.tripnotes.ui.widgets.ExpandableSection
import com.example.tripnotes.ui.widgets.FooterWithPrimaryButton
import com.example.tripnotes.ui.widgets.HeaderWithProfile
import com.example.tripnotes.ui.widgets.TripCard

@Composable
fun HomeScreen(
    state: HomeUiState,
    onProfileClick: () -> Unit = {},
    onCreateTripClick: () -> Unit = {},
    onTripClick: (String) -> Unit = {},
    onRetryClick: () -> Unit = {}
) {
    val currentTrips = state.currentTrips
    val plannedTrips = state.plannedTrips
    val pastTrips = state.pastTrips

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderWithProfile(
            title = "Ваши поездки",
            onProfileClick = onProfileClick
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 16.dp)
        ) {
            when {
                state.isLoading -> {
                    Text(
                        text = "Загрузка...",
                        modifier = Modifier.padding(vertical = 24.dp),
                        style = MaterialTheme.typography.bodyMedium
                    )
                }

                state.error != null -> {
                    Text(
                        text = "Ошибка: ${state.error}",
                        modifier = Modifier.padding(vertical = 24.dp),
                        color = MaterialTheme.colorScheme.error
                    )

                    Text(
                        text = "Повторить",
                        modifier = Modifier.padding(bottom = 24.dp),
                        color = MaterialTheme.colorScheme.primary,
                    )
                }

                else -> {
                    ExpandableSection(
                        title = "Прошедшие",
                        initiallyExpanded = false
                    ) {
                        TripList(
                            trips = pastTrips,
                            onTripClick = onTripClick
                        )
                    }

                    ExpandableSection(title = "Текущие") {
                        TripList(
                            trips = currentTrips,
                            onTripClick = onTripClick
                        )
                    }

                    ExpandableSection(
                        title = "В планах"
                    ) {
                        TripList(
                            trips = plannedTrips,
                            onTripClick = onTripClick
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

@Composable
private fun TripList(
    trips: List<Trip>,
    onTripClick: (String) -> Unit
) {
    if (trips.isEmpty()) {
        Text(
            text = "Пока пусто",
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    } else {
        trips.forEach { trip ->
            TripCard(
                trip = trip,
                onClick = { onTripClick(trip.id) }
            )
        }
    }
}

@Preview(showBackground = true, showSystemUi = true)
@Composable
fun HomeScreenPreview() {
    TripNotesTheme {
        HomeScreen(
            state = HomeUiState(
                trips = listOf(
                    Trip(
                        id = "1",
                        userId = "user",
                        title = "Поездка в Казань",
                        startDate = "2026-12-01",
                        endDate = "2026-12-05"
                    )
                )
            )
        )
    }
}