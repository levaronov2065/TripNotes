package com.example.tripnotes.ui.screens.home

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.tripnotes.data.models.Trip
import com.example.tripnotes.ui.theme.TripNotesTheme
import com.example.tripnotes.ui.widgets.ExpandableSection
import com.example.tripnotes.ui.widgets.FooterWithPrimaryButton
import com.example.tripnotes.ui.widgets.HeaderWithProfile
import com.example.tripnotes.ui.widgets.TripCard
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.TextButton

@Composable
fun HomeScreen(
    state: HomeUiState,
    onProfileClick: () -> Unit = {},
    onCreateTripClick: () -> Unit = {},
    onTripClick: (String) -> Unit = {},
    onRetryClick: () -> Unit = {},
    onTripSettingsClick: (String) -> Unit = {},
    onDeleteTrip: (String) -> Unit = {}
) {
    val currentTrips = state.currentTrips
    val plannedTrips = state.plannedTrips
    val pastTrips = state.pastTrips

    var tripToDelete by remember { mutableStateOf<Trip?>(null) }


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
                            onTripClick = onTripClick,
                            onSettingsClick = onTripSettingsClick,
                            onDeleteClick = { trip ->
                                tripToDelete = trip
                            }
                        )
                    }

                    ExpandableSection(title = "Текущие") {
                        TripList(
                            trips = currentTrips,
                            onTripClick = onTripClick,
                            onSettingsClick = onTripSettingsClick,
                            onDeleteClick = { trip ->
                                tripToDelete = trip
                            }
                        )
                    }

                    ExpandableSection(
                        title = "В планах"
                    ) {
                        TripList(
                            trips = plannedTrips,
                            onTripClick = onTripClick,
                            onSettingsClick = onTripSettingsClick,
                            onDeleteClick = { trip ->
                                tripToDelete = trip
                            }
                        )
                    }
                }
            }
        }

        FooterWithPrimaryButton(
            buttonText = "Создать",
            onButtonClick = onCreateTripClick
        )

        tripToDelete?.let { trip ->
            AlertDialog(
                onDismissRequest = {
                    tripToDelete = null
                },
                title = {
                    Text(text = "Удалить поездку?")
                },
                text = {
                    Text(
                        text = "Поездка в ${trip.cityHint.city} будет удалена безвозвратно."
                    )
                },
                confirmButton = {
                    TextButton(
                        onClick = {
                            onDeleteTrip(trip.id)
                            tripToDelete = null
                        }
                    ) {
                        Text(
                            text = "Удалить",
                            color = MaterialTheme.colorScheme.error
                        )
                    }
                },
                dismissButton = {
                    TextButton(
                        onClick = {
                            tripToDelete = null
                        }
                    ) {
                        Text(text = "Отмена")
                    }
                }
            )
        }

    }
}

@Composable
private fun TripList(
    trips: List<Trip>,
    onTripClick: (String) -> Unit,
    onSettingsClick: (String) -> Unit,
    onDeleteClick: (Trip) -> Unit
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
                onClick = { onTripClick(trip.id) },
                onSettingsClick = { onSettingsClick(trip.id)},
                onDeleteClick = {
                    onDeleteClick(trip)
                }
            )
        }
    }
}

//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun HomeScreenPreview() {
//    TripNotesTheme {
//        HomeScreen(
//            state = HomeUiState(
//                trips = listOf(
//                    Trip(
//                        id = "1",
//                        userId = "user",
//                        title = "Поездка в Казань",
//                        startDate = "2026-12-01",
//                        endDate = "2026-12-05"
//                    )
//                )
//            )
//        )
//    }
//}