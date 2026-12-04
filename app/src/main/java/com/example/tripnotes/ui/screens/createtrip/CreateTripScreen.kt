package com.example.tripnotes.ui.screens.createtrip

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SelectableDates
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tripnotes.data.models.CityHint
import com.example.tripnotes.ui.theme.TripNotesTheme
import com.example.tripnotes.ui.widgets.CityAutocompleteField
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
    isSaving: Boolean = false,
    error: String? = null,
    onTripCreated: (city: CityHint, startDate: Long, endDate: Long) -> Unit
) {
    var cityText by remember { mutableStateOf("") }
    var selectedCity by remember { mutableStateOf<CityHint?>(null) }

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
                value = cityText,
                onValueChange = { cityText = it },
                onCitySelected = { city ->
                    cityText = city.displayName()
                    selectedCity = city
                },
                modifier = Modifier.fillMaxWidth()
            )

            DatesPickerCard(
                startDate = startDate,
                endDate = endDate,
                onClick = { showDatePicker = true }
            )

            if (isSaving) {
                CircularProgressIndicator(modifier = Modifier.size(24.dp))
            }

            if (error != null) {
                Text(
                    text = error,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }

        CreateTripFooter(
            onBackClick = onBackClick,
            onConfirmClick = {
                val city = selectedCity

                if (!isSaving && city != null && startDate != null && endDate != null) {
                    onTripCreated(
                        city,
                        startDate!!,
                        endDate!!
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
//
//@Preview(showBackground = true, showSystemUi = true)
//@Composable
//fun CreateTripScreenPreview() {
//    TripNotesTheme {
//        CreateTripScreen()
//    }
//}