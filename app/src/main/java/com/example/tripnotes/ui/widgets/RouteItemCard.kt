package com.example.tripnotes.ui.widgets

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.DirectionsBus
import androidx.compose.material.icons.filled.DirectionsWalk
import androidx.compose.material.icons.filled.Payments
import androidx.compose.material.icons.filled.Place
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.tripnotes.data.models.
import com.example.tripnotes.data.models.
import com.example.tripnotes.data.models.Location
import com.example.tripnotes.data.models.RouteItem
import com.example.tripnotes.ui.theme.Background
import com.example.tripnotes.ui.theme.FromAToBColor
import com.example.tripnotes.ui.theme.OnBackground
import com.example.tripnotes.ui.theme.Primary
import com.example.tripnotes.ui.theme.TransportColor
import com.example.tripnotes.ui.theme.VisitAtPlaceColor

@Composable
fun RouteItemCard(
    item: RouteItem,
    modifier: Modifier = Modifier
) {
    val (icon, iconColor) = when (item.type) {
        ActivityType.VisitAtPlace -> Pair(Icons.Default.Place, VisitAtPlaceColor)
        ActivityType.Transport -> Pair(Icons.Default.DirectionsBus, TransportColor)
        ActivityType.FromAToB -> Pair(Icons.Default.DirectionsWalk, FromAToBColor)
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
                    val timeText = if (item.endTime != null) {
                        "${item.startTime} – ${item.endTime}"
                    } else {
                        item.startTime
                    }

                    Text(
                        text = timeText,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = OnBackground
                    )
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = iconColor,
                        modifier = Modifier.size(18.dp)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Название стартовой локации
                Text(
                    text = item.customName ?: item.startLocation.title,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.SemiBold,
                    color = OnBackground,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Адрес стартовой локации
                Text(
                    text = item.startLocation.address,
                    style = MaterialTheme.typography.bodyMedium,
                    color = OnBackground.copy(alpha = 0.7f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                // Конечная локация (для транспорта и пеших прогулок)
                if (item.type != ActivityType.VisitAtPlace && item.endLocation != null) {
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
                        text = item.endLocation.title,
                        style = MaterialTheme.typography.bodyLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = OnBackground,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = item.endLocation.address,
                        style = MaterialTheme.typography.bodyMedium,
                        color = OnBackground.copy(alpha = 0.7f),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                // Цена
                if (item.price != null) {
                    Spacer(modifier = Modifier.height(12.dp))
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Payments,
                            contentDescription = "Стоимость",
                            tint = Primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = item.price,
                            style = MaterialTheme.typography.bodyMedium,
                            fontWeight = FontWeight.Medium,
                            color = Primary
                        )
                    }
                }
            }
        }
    }
}

@Preview(showBackground = true, backgroundColor = 0xFFFFFBFE)
@Composable
fun RouteItemCardPreview() {
    MaterialTheme {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // 1. Посещение места
            RouteItemCard(
                item = RouteItem(
                    startTime = "10:00",
                    endTime = "11:30",
                    type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        title = "Красная площадь",
                        address = "Москва, Красная площадь",
                        latitude = 55.7539,
                        longitude = 37.6208
                    ),
                    customName = "Прогулка по площади"
                )
            )

            // 2. Транспорт (такси)
            RouteItemCard(
                item = RouteItem(
                    startTime = "12:30",
                    endTime = "13:15",
                    type = ActivityType.Transport,
                    startLocation = Location(
                        title = "Автовокзал",
                        address = "Москва, Щёлковский автовокзал",
                        latitude = 55.8099,
                        longitude = 37.7754
                    ),
                    endLocation = Location(
                        title = "Музей космонавтики",
                        address = "Москва, проспект Мира, 111",
                        latitude = 55.8227,
                        longitude = 37.6396
                    ),
                    price = "150 ₽"
                )
            )

            // 3. Пешком (FromAToB)
            RouteItemCard(
                item = RouteItem(
                    startTime = "14:00",
                    type = ActivityType.FromAToB,
                    startLocation = Location(
                        title = "ВДНХ",
                        address = "Москва, проспект Мира, 119",
                        latitude = 55.8263,
                        longitude = 37.6377
                    ),
                    endLocation = Location(
                        title = "Останкинская башня",
                        address = "Москва, ул. Академика Королева, 15",
                        latitude = 55.8197,
                        longitude = 37.6118
                    )
                )
            )
        }
    }
}