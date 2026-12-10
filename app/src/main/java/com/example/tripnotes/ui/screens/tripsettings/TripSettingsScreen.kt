package com.example.tripnotes.ui.screens.tripsettings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripnotes.ui.theme.OnBackground
import com.example.tripnotes.ui.widgets.EditDatesDialog
import com.example.tripnotes.ui.widgets.HeaderPlain
import com.example.tripnotes.ui.widgets.HeaderWithBack
import com.example.tripnotes.ui.widgets.SettingsRow
import com.example.tripnotes.util.formatIsoDate
import kotlinx.datetime.LocalDate

@Composable
fun TripSettingsScreen(
    tripId: String,
    onBackClick: () -> Unit = {},
    onTripDeleted: () -> Unit = {},
    viewModel: TripSettingsViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(tripId) { viewModel.loadTrip(tripId) }

    var showDeleteTripDialog by remember { mutableStateOf(false) }
    var showEditDatesDialog by remember { mutableStateOf(false) }

    if (state.isLoading) {
        Box(Modifier.fillMaxSize()) {
            CircularProgressIndicator(Modifier.align(Alignment.Center))
        }
        return
    }

    val trip = state.trip
    if (trip == null) {
        Box(Modifier.fillMaxSize()) {
            Text(state.error ?: "Поездка не найдена", Modifier.align(Alignment.Center))
        }
        return
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {
        HeaderWithBack (title = "Профиль", onBackClick=onBackClick)
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

            SettingsRow(
                label = "Город",
                value = trip.cityHint.city.ifBlank { "---" }
            )

            SettingsRow(
                label = "Даты",
                value = "${formatIsoDate(state.effectiveStartDate)} — ${formatIsoDate(state.effectiveEndDate)}"
            )

            Spacer(Modifier.height(8.dp))

            Button(
                onClick = { showEditDatesDialog = true },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                Text("Изменить даты")
            }

            Spacer(Modifier.weight(1f))

            Button(
                onClick = { viewModel.save(tripId) },
                enabled = state.hasChanges && !state.isSaving,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (state.isSaving) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(18.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text("Сохранить")
                }
            }

            OutlinedButton(
                onClick = { showDeleteTripDialog = true },
                enabled = !state.isSaving,
                modifier = Modifier.fillMaxWidth(),
                colors = ButtonDefaults.outlinedButtonColors(
                    contentColor = MaterialTheme.colorScheme.error
                )
            ) {
                Text("Удалить поездку")
            }
        }

        if (showEditDatesDialog) {
            EditDatesDialog(
                initialStart = LocalDate.parse(trip.startDate),
                initialEnd = LocalDate.parse(trip.endDate),
                onConfirm = { start, end ->
                    showEditDatesDialog = false
                    viewModel.setDates(start.toString(), end.toString())
                },
                onDismiss = { showEditDatesDialog = false }
            )
        }

        if (showDeleteTripDialog) {
            ConfirmDialog(
                title = "Удалить поездку?",
                message = "Поездка «${trip.title}» и все её активности будут удалены безвозвратно.",
                confirmText = "Удалить",
                onConfirm = {
                    showDeleteTripDialog = false
                    viewModel.deleteTrip(tripId) { onTripDeleted() }
                },
                onDismiss = { showDeleteTripDialog = false }
            )
        }

        state.error?.let { msg ->
            AlertDialog(
                onDismissRequest = { viewModel.clearError() },
                title = { Text("Ошибка") },
                text = { Text(msg) },
                confirmButton = {
                    TextButton(onClick = { viewModel.clearError() }) { Text("ОК") }
                }
            )
        }
    }
}


@Composable
fun ConfirmDialog(
    title: String,
    message: String,
    confirmText: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(title) },
        text = { Text(message) },
        confirmButton = {
            TextButton(onClick = onConfirm) {
                Text(confirmText, color = MaterialTheme.colorScheme.error)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Отмена") }
        }
    )
}