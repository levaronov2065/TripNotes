package com.example.tripnotes.ui.widgets

import androidx.compose.foundation.layout.padding
import androidx.compose.material3.*
import androidx.compose.material3.TabRowDefaults.tabIndicatorOffset
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.tripnotes.ui.theme.Border
import com.example.tripnotes.ui.theme.Primary

@Composable
fun DayTabs(
    days: List<String>,
    selectedDayIndex: Int,
    onDaySelected: (Int) -> Unit,
    modifier: Modifier = Modifier
) {
    // Общий блок для индикатора и разделителя, чтобы не дублировать код
    val indicator = @Composable { tabPositions: List<androidx.compose.material3.TabPosition> ->
        if (selectedDayIndex < tabPositions.size) {
            TabRowDefaults.SecondaryIndicator(
                modifier = Modifier.tabIndicatorOffset(tabPositions[selectedDayIndex]),
                height = 3.dp,
                color = Primary
            )
        }
    }

    val divider: @Composable () -> Unit = {
        HorizontalDivider(thickness = 1.dp, color = Border)
    }

    if (days.size <= 4) {
        // Если дней мало - растягиваем на всю ширину
        TabRow(
            selectedTabIndex = selectedDayIndex,
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            indicator = indicator,
            divider = divider
        ) {
            days.forEachIndexed { index, dayTitle ->
                Tab(
                    selected = selectedDayIndex == index,
                    onClick = { onDaySelected(index) },
                    text = {
                        Text(text = dayTitle, style = MaterialTheme.typography.titleSmall)
                    },
                    selectedContentColor = Primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    } else {
        // Если дней много - делаем прокручиваемыми
        ScrollableTabRow(
            selectedTabIndex = selectedDayIndex,
            modifier = modifier,
            containerColor = MaterialTheme.colorScheme.background,
            contentColor = MaterialTheme.colorScheme.onBackground,
            edgePadding = 8.dp,
            indicator = indicator,
            divider = divider
        ) {
            days.forEachIndexed { index, dayTitle ->
                Tab(
                    selected = selectedDayIndex == index,
                    onClick = { onDaySelected(index) },
                    text = {
                        Text(text = dayTitle, style = MaterialTheme.typography.titleSmall)
                    },
                    selectedContentColor = Primary,
                    unselectedContentColor = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}