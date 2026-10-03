package com.example.tripnotes

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import java.time.LocalDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CreateTripScreen(onContinue: () -> Unit) {
    var cities by remember { mutableStateOf(listOf("")) }
    var startDate by remember { mutableStateOf<LocalDate?>(null) }
    var endDate by remember { mutableStateOf<LocalDate?>(null) }
    var peopleCount by remember { mutableStateOf("1") }
    var budget by remember { mutableStateOf("") }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .padding(16.dp)
            .verticalScroll(rememberScrollState()),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = "Привет! Создадим новую поездку?",
            style = MaterialTheme.typography.headlineSmall
        )

        // Города
        cities.forEachIndexed { index, city ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                OutlinedTextField(
                    value = city,
                    onValueChange = {
                        cities = cities.toMutableList().apply { this[index] = it }
                    },
                    label = { Text("Город") },
                    modifier = Modifier.weight(1f)
                )

                if (index == cities.lastIndex) {
                    IconButton(onClick = {
                        cities = cities + ""
                    }) {
                        Text("+", style = MaterialTheme.typography.titleLarge)
                    }
                }
            }
        }

        // Дата начала
        DatePickerField(
            label = "Дата начала",
            selectedDate = startDate,
            onDateSelected = { startDate = it }
        )

        // Дата конца
        DatePickerField(
            label = "Дата конца",
            selectedDate = endDate,
            onDateSelected = { endDate = it }
        )

        // Количество человек
        OutlinedTextField(
            value = peopleCount,
            onValueChange = { peopleCount = it },
            label = { Text("Количество человек") },
            singleLine = true
        )

        // Бюджет
        OutlinedTextField(
            value = budget,
            onValueChange = { budget = it },
            label = { Text("Бюджет") },
            singleLine = true
        )

        Spacer(modifier = Modifier.height(16.dp))

        Button(
            onClick = onContinue,
            modifier = Modifier.fillMaxWidth()
        ) {
            Text("Далее")
        }
    }
}

@Composable
private fun DatePickerField(
    label: String,
    selectedDate: LocalDate?,
    onDateSelected: (LocalDate?) -> Unit
) {
    var showPicker by remember { mutableStateOf(false) }

    OutlinedTextField(
        value = selectedDate?.toString() ?: "",
        onValueChange = {},
        label = { Text(label) },
        readOnly = true,
        singleLine = true,
        modifier = Modifier.fillMaxWidth()
    )

    if (showPicker) {
        // Для простоты пока без реального пикера, просто ставим сегодня
        onDateSelected(LocalDate.now())
        showPicker = false
    }
}