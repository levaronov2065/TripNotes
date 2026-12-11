package com.example.tripnotes.ui.screens.createtrip

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.capitalize
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripnotes.api.CitySuggestionYandex
import com.example.tripnotes.ui.widgets.CreateTripFooter
import com.example.tripnotes.ui.widgets.HeaderPlain
import com.example.tripnotes.ui.widgets.DatesPickerCard
import com.example.tripnotes.util.tomorrowUtcDayStart
import com.example.tripnotes.util.utcDayStart
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripScreen(
    onBackClick: () -> Unit = {},
    viewModel: CreateTripViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()

    val keyboardController = LocalSoftwareKeyboardController.current

    LaunchedEffect(state.isSaved) {
        if (state.isSaved) {
            onBackClick()
        }
    }

    var startDate by remember { mutableStateOf<Long?>(null) }
    var endDate by remember { mutableStateOf<Long?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }

    Column(
        modifier = Modifier
            .fillMaxWidth()
            .background(MaterialTheme.colorScheme.background)
    ) {
        HeaderPlain("Новое путешествие")

        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            OutlinedTextField(
                value = state.query,
                onValueChange = viewModel::onQueryChanged,
                label = {
                    Text(text = "Локация")
                },
                placeholder = {
                    Text(text = "Введите название города")
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    imeAction = ImeAction.Search
                ),
                keyboardActions = KeyboardActions(
                    onSearch = {
                        viewModel.searchCities()
                    }
                ),
                trailingIcon = {
                    if (state.isLoading) {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    } else if (state.areSuggestionsVisible) {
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
                modifier = Modifier.fillMaxWidth()
            )

            state.error?.let { error ->
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (
                !state.isLoading &&
                state.selectedCity == null &&
                state.suggestions.isEmpty() &&
                state.query.length >= 2 &&
                state.error == null
            ) {
                Text(
                    text = "Ничего не нашли :( попробуйте написать название на английском языке или проверить на ошибки",
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodySmall
                )
            }

            if (state.areSuggestionsVisible && state.suggestions.isNotEmpty()) {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    state.suggestions.forEach { suggestion ->
                        android.util.Log.d(
                            "CitySearch",
                            suggestion.toString()
                        )
                        CitySuggestionItem(
                            suggestion = suggestion,
                            onClick = {
                                keyboardController?.hide()
                                viewModel.onSuggestionSelected(suggestion)
                            }
                        )
                    }
                }
            }

            state.selectedCity?.let { city ->
                Text(
                    text = "Выбрано:",
                    modifier = Modifier.padding(top = 4.dp)
                )

                Text(
                    text = city.displayName(),
                    style = MaterialTheme.typography.titleMedium
                )
            }

            DatesPickerCard(
                startDate = startDate,
                endDate = endDate,
                onClick = { showDatePicker = true }
            )

            if (state.isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }
        }

        CreateTripFooter(
            onBackClick = onBackClick,
            onConfirmClick = {
                val city = state.selectedCity

                if (
                    !state.isSaving &&
                    city != null &&
                    startDate != null &&
                    endDate != null
                ) {
                    viewModel.createTrip(
                        city = city,
                        startMillis = startDate!!,
                        endMillis = endDate!!
                    )
                }
            }
        )
    }

    if (showDatePicker) {
        val minDate = remember { tomorrowUtcDayStart() }

        val pickerState = rememberDateRangePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean =
                    utcDayStart(utcTimeMillis) >= minDate

                override fun isSelectableYear(year: Int): Boolean =
                    year >= LocalDate.now().year
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val s = pickerState.selectedStartDateMillis
                    val e = pickerState.selectedEndDateMillis
                    if (s != null && e != null && utcDayStart(s) >= minDate) {
                        startDate = s
                        endDate = e
                    }
                    showDatePicker = false
                }) { Text("Готово") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Отмена") }
            }
        ) {
            DateRangePicker(state = pickerState)
        }
    }
}

@Composable
private fun CitySuggestionItem(
    suggestion: CitySuggestionYandex,
    onClick: () -> Unit
) {
    Column(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() }
            .padding(vertical = 8.dp, horizontal = 4.dp)
    ) {
        Text(
            text = suggestion.city,
            style = MaterialTheme.typography.bodyLarge
        )

        val subtitle = listOfNotNull(
            suggestion.state.capitalize(),
            suggestion.country.capitalize()
        )
            .filter { it.isNotBlank() }
            .joinToString(", ")

        android.util.Log.d(
            "CitySearch",
            "subtitle: $subtitle"
        )

        if (subtitle.isNotBlank()) {
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}