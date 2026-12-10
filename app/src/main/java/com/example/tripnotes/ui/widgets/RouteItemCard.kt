package com.example.tripnotes.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.draggable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.DragHandle
import androidx.compose.material.icons.filled.MoreHoriz
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tripnotes.api.PlaceResult
import com.example.tripnotes.data.models.RouteItemType
import com.example.tripnotes.data.models.Location
import com.example.tripnotes.data.models.RouteItem
import com.example.tripnotes.ui.theme.Background
import com.example.tripnotes.ui.theme.FromTo
import com.example.tripnotes.ui.theme.OnBackground
import com.example.tripnotes.ui.theme.Primary
import com.example.tripnotes.ui.theme.TransportColor
import com.example.tripnotes.ui.theme.VisitAtPlaceColor
import androidx.compose.runtime.getValue
import androidx.compose.runtime.setValue
import com.example.tripnotes.util.parseTimeToMinutes
import sh.calvin.reorderable.ReorderableCollectionItemScope

@Composable
fun RouteItemCard(
    item: RouteItem,
    startLoc: PlaceResult,
    endLoc: PlaceResult? = null,
    modifier: Modifier = Modifier,
    days: List<String> = emptyList(),
    indexInDay: Int,
    currentDayIndex: Int = 0,
    onMoveToDay: (Int) -> Unit = {},
    onDeleteClick: () -> Unit = {},
    onEditTimeClick: () -> Unit = {},
    reorderScope: ReorderableCollectionItemScope? = null,
    onMove: () -> Unit = {}
) {
    var menuExpanded by remember { mutableStateOf(false) }
    var showDayMenu by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }

    var (icon, iconColor) = when (item.type) {
        RouteItemType.VisitAtPlace -> Pair(Icons.Default.Place, VisitAtPlaceColor)
        RouteItemType.Transport -> Pair(Icons.Default.DirectionsBus, TransportColor)
        RouteItemType.FromTo -> Pair(Icons.Default.DirectionsWalk, FromTo)
    }

    if (endLoc == null) {
        icon = Icons.Default.Place
        iconColor = VisitAtPlaceColor
    }

    val timeText = "${item.startTime} – ${item.endTime}"

    val durationText = remember(item.startTime, item.endTime) {
        val start = parseTimeToMinutes(item.startTime)
        var end = parseTimeToMinutes(item.endTime)

        if (start < 0 || end < 0) {
            null
        } else {
            if (end <= start) {
                end += 24 * 60
            }

            val totalMinutes = end - start
            val hours = totalMinutes / 60
            val minutes = totalMinutes % 60

            when {
                hours > 0 && minutes > 0 -> "$hours ч $minutes мин"
                hours > 0 -> "$hours ч"
                else -> "$minutes мин"
            }
        }
    }


    Card(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(12.dp),
        colors = CardDefaults.cardColors(containerColor = Background),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(IntrinsicSize.Min)
        ) {
            // Левая цветная полоса
            Box(
                modifier = Modifier
                    .width(6.dp)
                    .fillMaxHeight()
                    .background(iconColor)
            )

            Column(
                modifier = Modifier
                    .weight(1f)
                    .padding(16.dp)
            ) {
                // Верхняя строка: Время и Иконка
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {

                    Text(
                        text = "$indexInDay.",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnBackground
                    )

                    if (timeText.isNotBlank()) {
                        Text(
                            text = timeText,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = OnBackground
                        )
                    }

                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )

                    durationText?.let { duration ->
                        Text(
                            text = duration,
                            style = MaterialTheme.typography.bodySmall,
                            color = OnBackground.copy(alpha = 0.7f)
                        )
                    }
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Название стартовой локации
                Text(
                    text = item.title ?: startLoc.name,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Адрес стартовой локации
                Text(
                    text = startLoc.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackground.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Конечная локация (для транспорта и пеших прогулок)
                endLoc?.let { end ->
                    Spacer(modifier = Modifier.height(12.dp))

                    Icon(
                        imageVector = Icons.Default.ArrowDownward,
                        contentDescription = "Далее",
                        tint = OnBackground.copy(alpha = 0.5f),
                        modifier = Modifier
                            .size(16.dp)
                            .padding(start = 4.dp)
                    )

                    Spacer(modifier = Modifier.height(8.dp))

                    Text(
                        text = endLoc.name,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = OnBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = endLoc.address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnBackground.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = onMove,
                    modifier = reorderScope?.let { scope ->
                        with(scope) {
                            Modifier.draggableHandle()
                        }
                    } ?: Modifier
                ) {
                    Icon(
                        imageVector = Icons.Default.DragHandle,
                        contentDescription = "Переместить"
                    )
                }

                Box {
                    IconButton(
                        onClick = { menuExpanded = true }
                    ) {
                        Icon(
                            imageVector = Icons.Default.MoreHoriz,
                            contentDescription = "Действия"
                        )
                    }

                    DropdownMenu(
                        expanded = menuExpanded,
                        onDismissRequest = {
                            menuExpanded = false
                            showDayMenu = false
                        }
                    ) {
                        DropdownMenuItem(
                            text = { Text("Перенести время") },
                            onClick = {
                                menuExpanded = false
                                onEditTimeClick()
                            }
                        )

                        DropdownMenuItem(
                            text = { Text("Перенести на другой день") },
                            onClick = {
                                showDayMenu = true
                            },
                            enabled = days.size > 1
                        )

                        DropdownMenuItem(
                            text = { Text("Удалить") },
                            onClick = {
                                menuExpanded = false
                                showDeleteDialog = true
                            }
                        )
                    }

                    DropdownMenu(
                        expanded = showDayMenu,
                        onDismissRequest = {
                            showDayMenu = false
                        }
                    ) {
                        days.forEachIndexed { index, dayLabel ->
                            if (index != currentDayIndex) {
                                DropdownMenuItem(
                                    text = {
                                        Text("День ${index + 1}, $dayLabel")
                                    },
                                    onClick = {
                                        menuExpanded = false
                                        showDayMenu = false
                                        onMoveToDay(index)
                                    }
                                )
                            }
                        }
                    }
                }

            }
        }
    }

    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = {
                Text(text = "Удалить локацию?")
            },
            text = {
                Text(
                    text = "Позиция будет удалена из маршрута. Это действие нельзя отменить."
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteDialog = false
                        onDeleteClick()
                    }
                ) {
                    Text(text = "Удалить")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = { showDeleteDialog = false }
                ) {
                    Text(text = "Отмена")
                }
            }
        )
    }
}