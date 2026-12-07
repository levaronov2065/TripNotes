package com.example.tripnotes.ui.screens.addplace

import android.app.TimePickerDialog
import android.content.Context
import android.content.ContextWrapper
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.fragment.app.FragmentActivity
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripnotes.api.PlaceSuggestionYandex
import com.example.tripnotes.ui.widgets.HeaderPlain
import com.example.tripnotes.ui.widgets.PlaceSuggestionItem
import com.example.tripnotes.ui.widgets.TimeRow
import com.example.tripnotes.ui.widgets.showTimePicker

@Composable
fun AddPlaceScreen(
    tripId: String,
    dayIndex: Int,
    onBackClick: () -> Unit = {},
    viewModel: AddPlaceViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            onBackClick()
        }
    }

    val context = LocalContext.current

    val keyboardController = LocalSoftwareKeyboardController.current

    Column(
        modifier = Modifier
            .fillMaxSize()
    ) {

        HeaderPlain(
            title = "Добавьте локацию",
        )

        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(16.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChanged,
                label = {
                    Text(text = "Поиск места")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        viewModel.searchPlaces()
                    }
                ),
                trailingIcon = {
                    if (state.areSuggestionsVisible) {
                        IconButton(
                            onClick = viewModel::hideSuggestions
                        ) {
                            Icon(
                                imageVector = Icons.Default.Close,
                                contentDescription = "Скрыть подсказки"
                            )
                        }
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 16.dp)
            )

            if (state.isLoading) {
                CircularProgressIndicator(
                    modifier = Modifier
                        .padding(top = 16.dp)
                )
            }

            state.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .padding(top = 4.dp)
                )
            }

            if (
                !state.isLoading &&
                state.selectedPlace == null &&
                state.suggestions.isEmpty() &&
                state.query.length >= 2 &&
                state.error == null
            ) {
                Text(
                    text = "Ничего не найдено",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall,
                    modifier = Modifier
                        .padding(top = 4.dp)
                )
            }

            if (state.areSuggestionsVisible) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 8.dp),
                    contentPadding = PaddingValues(vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    items(state.suggestions) { suggestion ->
                        PlaceSuggestionItem (
                            suggestion = suggestion,
                            onClick = {
                                keyboardController?.hide()
                                viewModel.onSuggestionSelected(suggestion)
                            },
                        )
                    }
                }
            }

            state.selectedPlace?.let { place ->
                Text(
                    text = "Выбрано:",
                    modifier = Modifier.padding(top = 4.dp)
                )

                Text(
                    text = place.name,
                    style = MaterialTheme.typography.titleMedium
                )

                Text(
                    text = place.address,
                    modifier = Modifier.padding(top = 4.dp)
                )
            }

            TimeRow (
                label = "Начало",
                time = state.startTime,
                onClick = {
                    showTimePicker(
                        context = context,
                        initialTime = state.startTime,
                        onTimeSelected = viewModel::onStartTimeChanged
                    )
                }
            )

            TimeRow(
                label = "Окончание",
                time = state.endTime,
                onClick = {
                    showTimePicker(
                        context = context,
                        initialTime = state.endTime,
                        onTimeSelected = viewModel::onEndTimeChanged
                    )
                }
            )

            Button(
                onClick = {
                    viewModel.savePlace()
                },
                enabled = !state.isLoading,
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(16.dp)
            ) {
                if (state.isLoading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp
                    )
                } else {
                    Text(text = "Добавить")
                }
            }
        }
    }
}

