package com.example.tripnotes.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.tripnotes.data.models.ActivityType
import com.example.tripnotes.data.models.Location
import com.example.tripnotes.data.models.RouteItem
import com.example.tripnotes.ui.theme.FromAToBColor
import com.example.tripnotes.ui.theme.OnBackground
import com.example.tripnotes.ui.theme.Primary
import com.example.tripnotes.ui.theme.TransportColor
import com.example.tripnotes.ui.theme.VisitAtPlaceColor
import com.example.tripnotes.ui.widgets.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import kotlinx.datetime.daysUntil
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position
import kotlinx.coroutines.launch
import org.maplibre.compose.camera.CameraFit
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.case
import org.maplibre.compose.expressions.dsl.eq
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.format
import org.maplibre.compose.expressions.dsl.span
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.util.DpPadding
import org.maplibre.spatialk.geojson.BoundingBox

@Composable
fun MapScreen() {
    val tripTitle = "Поездка в Санкт-Петербург"
    val startDate = LocalDate(2027, 5, 12)
    val endDate = LocalDate(2027, 5, 14)

    val days = remember(startDate, endDate) {
        val totalDays = startDate.daysUntil(endDate) + 1
        (0 until totalDays).map { offset ->
            val date = startDate.plus(offset, DateTimeUnit.DAY)
            val dayStr = date.dayOfMonth.toString().padStart(2, '0')
            val monthStr = date.monthNumber.toString().padStart(2, '0')
            "$dayStr.$monthStr"
        }
    }

    var selectedDayIndex by remember { mutableIntStateOf(0) }
//    val scope = rememberCoroutineScope()

    val tripPlan = remember {
        mapOf(
            0 to listOf(
                RouteItem(
                    startTime = "10:00", endTime = "12:00", type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        "Государственный Эрмитаж",
                        "Санкт-Петербург, Дворцовая площадь, 2",
                        59.9398,
                        30.3146
                    )
                ),
                RouteItem(
                    startTime = "12:15", endTime = "13:30", type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        "Дворцовая площадь",
                        "Санкт-Петербург, Дворцовая площадь",
                        59.9387,
                        30.3162
                    )
                ),
                RouteItem(
                    startTime = "13:30", endTime = "15:00", type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        "Кафе 'Северянин'",
                        "Санкт-Петербург, Невский проспект, 44",
                        59.9348,
                        30.3381
                    ),
                    customName = "Обед", price = "600 ₽"
                ),
                RouteItem(
                    startTime = "15:20", endTime = "17:00", type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        "Спас на Крови",
                        "Санкт-Петербург, набережная реки Мойки, 2",
                        59.9401,
                        30.3290
                    ),
                    price = "450 ₽"
                )
            ),
            1 to listOf(
                RouteItem(
                    startTime = "10:00", endTime = "12:00", type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        "Петропавловская крепость",
                        "Санкт-Петербург, Петропавловская крепость, 3",
                        59.9500,
                        30.3167
                    )
                ),
                RouteItem(
                    startTime = "12:00", endTime = "12:30", type = ActivityType.FromAToB,
                    startLocation = Location(
                        "Петропавловская крепость",
                        "Санкт-Петербург, Петропавловская крепость, 3",
                        59.9500,
                        30.3167
                    ),
                    endLocation = Location(
                        "Исаакиевский собор",
                        "Санкт-Петербург, Исаакиевская площадь, 4",
                        59.9342,
                        30.3061
                    )
                ),
                RouteItem(
                    startTime = "12:30", endTime = "14:00", type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        "Исаакиевский собор",
                        "Санкт-Петербург, Исаакиевская площадь, 4",
                        59.9342,
                        30.3061
                    ),
                    customName = "Исаакий (смотровая площадка)", price = "600 ₽"
                ),
                RouteItem(
                    startTime = "14:00", endTime = "14:15", type = ActivityType.Transport,
                    startLocation = Location(
                        "Исаакиевский собор",
                        "Санкт-Петербург, Исаакиевская площадь, 4",
                        59.9342,
                        30.3061
                    ),
                    endLocation = Location(
                        "Русский музей",
                        "Санкт-Петербург, ул. Инженерная, 4",
                        59.9386,
                        30.3324
                    ),
                    price = "250 ₽ (такси)"
                ),
                RouteItem(
                    startTime = "14:15", endTime = "16:30", type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        "Русский музей",
                        "Санкт-Петербург, ул. Инженерная, 4",
                        59.9386,
                        30.3324
                    ),
                    price = "700 ₽"
                )
            ),
            2 to listOf(
                RouteItem(
                    startTime = "09:00", endTime = "10:00", type = ActivityType.Transport,
                    startLocation = Location(
                        "Балтийский вокзал",
                        "Санкт-Петербург, набережная Обводного канала, 120",
                        59.9068,
                        30.3068
                    ),
                    endLocation = Location(
                        "Петергоф (Нижний парк)",
                        "Санкт-Петербург, г. Петергоф, Разводная ул., 2",
                        59.8847,
                        29.9080
                    ),
                    price = "150 ₽ (электричка)"
                ),
                RouteItem(
                    startTime = "10:00", endTime = "13:00", type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        "Петергоф (Нижний парк)",
                        "Санкт-Петербург, г. Петергоф, Разводная ул., 2",
                        59.8847,
                        29.9080
                    ),
                    price = "1 000 ₽"
                ),
                RouteItem(
                    startTime = "13:00", endTime = "14:00", type = ActivityType.VisitAtPlace,
                    startLocation = Location(
                        "Обед в Петергофе",
                        "Санкт-Петербург, г. Петергоф, Санкт-Петербургский проспект, 20",
                        59.8835,
                        29.9090
                    ),
                    price = "800 ₽"
                ),
                RouteItem(
                    startTime = "14:00", endTime = "15:00", type = ActivityType.Transport,
                    startLocation = Location(
                        "Петергоф (Нижний парк)",
                        "Санкт-Петербург, г. Петергоф, Разводная ул., 2",
                        59.8847,
                        29.9080
                    ),
                    endLocation = Location(
                        "Аэропорт Пулково",
                        "Санкт-Петербург, Пулковское шоссе, 41",
                        59.8003,
                        30.2625
                    ),
                    price = "1 200 ₽"
                )
            )
        )
    }

    val currentDayItems = tripPlan[selectedDayIndex] ?: emptyList()

    val dayFeatures = remember(currentDayItems) {
        val features = mutableListOf<Feature<Point, JsonObject>>()

        currentDayItems.forEach { item ->
            features.add(
                Feature(
                    geometry = Point(
                        Position(
                            item.startLocation.longitude,
                            item.startLocation.latitude
                        )
                    ),
                    properties = buildJsonObject {
                        put("type", item.type.name)
                    }
                )
            )
        }
        features
    }

    val mapState = rememberMapState(
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty"),
        initialCameraPosition = CameraPosition(
            center = Position(latitude = 59.9343, longitude = 30.3351),
            zoom = 10.0
        )
    ) {
        if (dayFeatures.isNotEmpty()) {
            val source = rememberGeoJsonSource(
                data = GeoJsonData.Features(FeatureCollection(dayFeatures))
            )

            CircleLayer(
                id = "day-markers-$selectedDayIndex",
                source = source,
                radius = const(8.dp),
                color = switch(
                    input = feature["type"].asString(),
                    case(label = "VisitAtPlace", output = const(VisitAtPlaceColor)),
                    case(label = "Transport", output = const(TransportColor)),
                    case(label = "FromAToB", output = const(FromAToBColor)),
                    fallback = const(Color.Gray)
                ),
                strokeWidth = const(2.dp),
                strokeColor = const(Color.White)
            )
        }
    }

    // Логика обновления камеры и слоев при смене дня
    LaunchedEffect(selectedDayIndex) {
        if (currentDayItems.isNotEmpty()) {
            val allLats = mutableListOf<Double>()
            val allLons = mutableListOf<Double>()

            currentDayItems.forEach { item ->
                allLats.add(item.startLocation.latitude)
                allLons.add(item.startLocation.longitude)
                item.endLocation?.let {
                    allLats.add(it.latitude)
                    allLons.add(it.longitude)
                }
            }

            if (allLats.isNotEmpty()) {
                val minLat = allLats.minOrNull() ?: 0.0
                val maxLat = allLats.maxOrNull() ?: 0.0
                val minLon = allLons.minOrNull() ?: 0.0
                val maxLon = allLons.maxOrNull() ?: 0.0

                // Создаем BoundingBox из spatial-k
                val boundingBox = BoundingBox(
                    southwest = Position(minLon, minLat),
                    northeast = Position(maxLon, maxLat)
                )

                val padding = DpPadding(
                    left = 50.dp,
                    top = 100.dp,
                    right = 50.dp,
                    bottom = 300.dp
                )

                // Анимируем камеру
                mapState.animateCameraToBounds(
                    boundingBox = boundingBox,

                    // Отступы (padding) в Dp, чтобы точки не прилипали к краям
                    fit = CameraFit(fitPadding = padding)
                )
            }
        }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState,
            overlay = {
                Column(modifier = Modifier.fillMaxWidth()) {
                    HeaderWithSettings(
                        title = tripTitle,
                        onSettingsClick = {}
                    )
                    DayTabs(
                        days = days,
                        selectedDayIndex = selectedDayIndex,
                        onDaySelected = { selectedDayIndex = it }
                    )
                }
            }
        )

        // Нижняя панель
        TripBottomPanel(topContentHeight = 80.dp + 48.dp) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "План на ${days.getOrNull(selectedDayIndex) ?: ""}:",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )

                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    items(currentDayItems) { item ->
                        RouteItemCard(item = item)
                    }
                }
            }
        }
    }
}