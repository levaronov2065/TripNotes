@file:JvmName("TripMapViewModelKt")

package com.example.tripnotes.ui.screens.tripmap

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripnotes.data.models.RouteItemType
import com.example.tripnotes.ui.theme.FromTo
import com.example.tripnotes.ui.theme.OnBackground
import com.example.tripnotes.ui.theme.TransportColor
import com.example.tripnotes.ui.theme.VisitAtPlaceColor
import com.example.tripnotes.ui.widgets.*
import kotlinx.datetime.LocalDate
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import kotlinx.datetime.daysUntil
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.maplibre.compose.camera.CameraPosition
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position
import org.maplibre.compose.camera.CameraFit
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.case
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.util.DpPadding
import org.maplibre.spatialk.geojson.BoundingBox

@Composable
fun TripMapScreen(
    tripId: String,
    onBackClick: () -> Unit = {},
    viewModel: TripMapViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val trip = state.trip

    LaunchedEffect(tripId) {
        viewModel.loadTrip(tripId)
    }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    if (state.error != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = state.error!!,
                color = MaterialTheme.colorScheme.error,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
            )
        }
        return
    }

    if (trip == null) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = "Поездка не найдена",
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(16.dp)
            )
        }
        return
    }


    val tripTitle = trip.title
    val startDate = LocalDate.parse(trip.startDate)
    val endDate = LocalDate.parse(trip.endDate)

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

    val tripPlan = remember(trip) {
        trip.routeItems
            .groupBy { it.dayIndex }
            .mapValues { (_, dayItems) ->
                dayItems.sortedBy { it.orderInDay }
            }
    }

    val currentDayItems = tripPlan[selectedDayIndex] ?: emptyList()

    val dayFeatures = remember(currentDayItems) {
        currentDayItems
            .mapNotNull { item ->
                val location = item.locations.firstOrNull()
                if (location == null || location.lat == 0.0 || location.lng == 0.0) {
                    null
                } else {
                    Feature(
                        geometry = Point(
                            Position(
                                location.lng,
                                location.lat
                            )
                        ),
                        properties = buildJsonObject {
                            put(
                                "type", when (item.type) {
                                    RouteItemType.VisitAtPlace -> "visit_at_place"
                                    RouteItemType.Transport -> "transport"
                                    RouteItemType.FromTo -> "from_to"
                                }
                            )
                        }
                    )
                }
            }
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
                    case(label = "visit_at_place", output = const(VisitAtPlaceColor)),
                    case(label = "transport", output = const(TransportColor)),
                    case(label = "from_to", output = const(FromTo)),
                    fallback = const(Color.Gray)
                ),
                strokeWidth = const(2.dp),
                strokeColor = const(Color.White)
            )
        }
    }

    // Логика обновления камеры и слоев при смене дня
    LaunchedEffect(selectedDayIndex, currentDayItems) {
        if (currentDayItems.isNotEmpty()) {
            val allLats = mutableListOf<Double>()
            val allLons = mutableListOf<Double>()

            currentDayItems.forEach { item ->
                item.locations.firstOrNull()?.let { start ->
                    allLats.add(start.lat)
                    allLons.add(start.lng)
                }
                item.locations.getOrNull(1)?.let { end ->
                    allLats.add(end.lat)
                    allLons.add(end.lng)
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
                    fit = CameraFit(fitPadding = padding)
                )
            }
        }
        else {
            val city = trip.cityHint

            if (city.lat != null && city.lng != null) {
                mapState.animateCamera(
                    update = CameraUpdate(
                        center = Position(
                            latitude = city.lat,
                            longitude = city.lng
                        ),
                        zoom = 12.0
                    )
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
                    text = "План на ${days.getOrNull(selectedDayIndex) ?: ""}: ${trip.cityHint.city}",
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
                        val startPlace = viewModel.getPlace(
                            itemId = item.id,
                            locationIndex = 0
                        )

                        val endPlace = viewModel.getPlace(
                            itemId = item.id,
                            locationIndex = 1
                        )

                        RouteItemCard(
                            item = item,
                            startLoc = startPlace!!,
                            endLoc = endPlace
                        )
                    }
                }
            }
        }
    }
}