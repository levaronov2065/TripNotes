package com.example.tripnotes.ui.widgets

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.PopupProperties
import com.example.tripnotes.BuildConfig
import com.example.tripnotes.api.CitySuggestionPhoton
import com.example.tripnotes.api.CitySuggestionYandex
//import com.example.tripnotes.api.photonapi.CitySuggestion
import com.example.tripnotes.api.photonapi.PhotonApi
import com.example.tripnotes.api.yandexgeo.YandexGeocoderApi
import com.example.tripnotes.data.models.CityHint
import kotlinx.coroutines.delay

@Composable
fun CityAutocompleteField(
    value: String,
    onValueChange: (String) -> Unit,
    onCitySelected: (CityHint) -> Unit,
    modifier: Modifier = Modifier
) {
    val label = "Локация"
    val placeholder = "Введите название города"
    var suggestions by remember { mutableStateOf<List<CitySuggestionPhoton>>(emptyList()) }
    var isLoading by remember { mutableStateOf(false) }
    var showDropdown by remember { mutableStateOf(false) }
    // Флаг, чтобы после выбора подсказки не дёргать API повторно
    var suppressNextFetch by remember { mutableStateOf(false) }
    var citySelected by remember { mutableStateOf(false) }

    LaunchedEffect(value) {
        if (suppressNextFetch) {
            suppressNextFetch = false
            return@LaunchedEffect
        }

        citySelected = false

        val trimmed = value.trim()
        if (trimmed.length < 2) {
            suggestions = emptyList()
            showDropdown = false
            return@LaunchedEffect
        }
        isLoading = true

        delay(350) // debounce
        suggestions = PhotonApi.searchCities(trimmed)
        isLoading = false
        showDropdown = suggestions.isNotEmpty()
    }


    Column(modifier = modifier.fillMaxWidth()) {
        Box(modifier = modifier.fillMaxWidth()) {
            OutlinedTextField(
                value = value,
                onValueChange = {
                    onValueChange(it)
                    showDropdown = true
                },
                label = { Text("$label: ${suggestions.size}") },
                placeholder = { Text(placeholder) },
                singleLine = true,
                trailingIcon = if (isLoading) {
                    {
                        CircularProgressIndicator(
                            modifier = Modifier.size(18.dp),
                            strokeWidth = 2.dp
                        )
                    }
                } else null,
                modifier = Modifier.fillMaxWidth()
            )

            DropdownMenu(
                expanded = showDropdown && suggestions.isNotEmpty(),
                onDismissRequest = { showDropdown = false },
                properties = PopupProperties(
                    focusable = false
                ),
                modifier = Modifier
                    .fillMaxWidth(0.92f)
                    .heightIn(max = 280.dp)
            ) {
                suggestions.forEach { s ->
                    DropdownMenuItem(
                        text = {
                            Column {
                                Text(
                                    s.city,
                                    style = MaterialTheme.typography.bodyLarge
                                )
                                val subtitle = listOfNotNull(
                                    s.state,
                                    s.country
                                )
                                    .filter { it.isNotBlank() }
                                    .joinToString(", ")

                                if (subtitle.isNotBlank()) {
                                    Text(
                                        text = subtitle,
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                        },
                        onClick = {
                            suppressNextFetch = true
                            citySelected = true

                            val cityHint = CityHint(
                                city = s.city,
                                country = s.country,
                                lat = s.latitude,
                                lng = s.longitude
                            )

                            onValueChange(cityHint.displayName())
                            onCitySelected(cityHint)

                            showDropdown = false
                            suggestions = emptyList()
                        }
                    )
                }
                HorizontalDivider(
                    thickness = 0.5.dp,
                    color = MaterialTheme.colorScheme.outlineVariant
                )
                Text(
                    text = "Не нашли свой город? Попробуйте написать название на английском языке",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.error,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
            }
        }

        if (!citySelected && !isLoading && suggestions.isEmpty() && value.trim().length >= 2)
            Text(
                text = "Ничего не нашли :( попробуйте написать название на английском языке или проверить на ошибки",
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.padding(top = 4.dp)
            )
    }
}

