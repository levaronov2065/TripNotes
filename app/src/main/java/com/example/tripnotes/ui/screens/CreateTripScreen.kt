package com.example.tripnotes.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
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
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tripnotes.ui.theme.TripNotesTheme
import com.example.tripnotes.ui.widgets.CityAutocompleteField
import com.example.tripnotes.ui.widgets.CreateTripFooter
import com.example.tripnotes.ui.widgets.DocumentRow
import com.example.tripnotes.ui.widgets.HeaderPlain
import com.example.tripnotes.ui.widgets.DatesPickerCard
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripScreen(
    onBackClick: () -> Unit = {},
    onTripCreated: (city: String, startDate: Long, endDate: Long) -> Unit = { _, _, _ -> }
) {
    var city by remember { mutableStateOf("") }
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

            CityAutocompleteField(
                value = city,
                onValueChange = { city = it },
                modifier = Modifier.fillMaxWidth()
            )

            DatesPickerCard(
                startDate = startDate,
                endDate = endDate,
                onClick = { showDatePicker = true }
            )
        }

        CreateTripFooter(
            onBackClick = onBackClick,
            onConfirmClick = {
                if (city.isNotBlank() && startDate != null && endDate != null) {
                    onTripCreated(city.trim(), startDate!!, endDate!!)
                }
            }
        )
    }

    if (showDatePicker) {
        val today = remember {
            Calendar.getInstance().apply {
                set(Calendar.HOUR_OF_DAY, 0)
                set(Calendar.MINUTE, 0)
                set(Calendar.SECOND, 0)
                set(Calendar.MILLISECOND, 0)
            }.timeInMillis
        }

        val tomorrow = remember(today) {
            Calendar.getInstance().apply {
                timeInMillis = today
                add(Calendar.DAY_OF_MONTH, 1)
            }.timeInMillis
        }

        val pickerState = rememberDateRangePickerState(
            selectableDates = object : SelectableDates {
                override fun isSelectableDate(utcTimeMillis: Long): Boolean {
                    return utcDayStart(utcTimeMillis) >= utcDayStart(tomorrow)
                }

                override fun isSelectableYear(year: Int): Boolean {
                    val currentYear = Calendar.getInstance().get(Calendar.YEAR)
                    return year >= currentYear
                }
            }
        )

        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(onClick = {
                    val s = pickerState.selectedStartDateMillis
                    val e = pickerState.selectedEndDateMillis
                    if (s != null && e != null && utcDayStart(s) >= utcDayStart(tomorrow)) {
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

private fun utcDayStart(millis: Long): Long {
    val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC")).apply {
        timeInMillis = millis
        set(Calendar.HOUR_OF_DAY, 0)
        set(Calendar.MINUTE, 0)
        set(Calendar.SECOND, 0)
        set(Calendar.MILLISECOND, 0)
    }
    return cal.timeInMillis
}


@Preview(showBackground = true, showSystemUi = true)
@Composable
fun CreateTripScreenPreview() {
    TripNotesTheme {
        CreateTripScreen()
    }
}