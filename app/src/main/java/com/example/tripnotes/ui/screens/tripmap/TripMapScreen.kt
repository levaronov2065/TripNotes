package com.example.tripnotes.ui.screens.tripmap

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Explore
import androidx.compose.material.icons.filled.Navigation
import androidx.compose.material3.Button
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.tripnotes.data.models.RouteItemType
import com.example.tripnotes.ui.theme.FromTo
import com.example.tripnotes.ui.theme.OnBackground
import com.example.tripnotes.ui.theme.TransportColor
import com.example.tripnotes.ui.theme.VisitAtPlaceColor
import com.example.tripnotes.ui.widgets.*
import kotlinx.coroutines.launch
import kotlinx.datetime.LocalDate
import kotlinx.datetime.DateTimeUnit
import kotlinx.datetime.plus
import kotlinx.datetime.daysUntil
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put
import org.maplibre.compose.camera.CameraAnimation
import org.maplibre.compose.camera.CameraFit
import org.maplibre.compose.camera.CameraUpdate
import org.maplibre.compose.expressions.dsl.asString
import org.maplibre.compose.expressions.dsl.case
import org.maplibre.compose.expressions.dsl.const
import org.maplibre.compose.expressions.dsl.feature
import org.maplibre.compose.expressions.dsl.switch
import org.maplibre.compose.layers.CircleLayer
import org.maplibre.compose.layers.SymbolLayer
import org.maplibre.compose.map.MaplibreMap
import org.maplibre.compose.map.rememberMapState
import org.maplibre.compose.sources.GeoJsonData
import org.maplibre.compose.sources.rememberGeoJsonSource
import org.maplibre.compose.style.BaseStyle
import org.maplibre.compose.util.DpPadding
import org.maplibre.spatialk.geojson.BoundingBox
import org.maplibre.spatialk.geojson.Feature
import org.maplibre.spatialk.geojson.FeatureCollection
import org.maplibre.spatialk.geojson.Point
import org.maplibre.spatialk.geojson.Position
import sh.calvin.reorderable.ReorderableItem
import sh.calvin.reorderable.rememberReorderableLazyListState
import kotlin.math.abs
import kotlin.time.Duration.Companion.milliseconds

@Composable

fun TripMapScreen(
    tripId: String,
    dayIndex: Int = 0,
    onBackClick: () -> Unit = {},
    onSettingsClick: (String) -> Unit = {},
    onAddPlaceClick: (dayIndex: Int, lastEndTime: Int?) -> Unit = { _, _ -> },
    viewModel: TripMapViewModel
) {
    val state by viewModel.state.collectAsStateWithLifecycle()
    val trip = state.trip

    LaunchedEffect(tripId) {
        viewModel.loadTrip(
            tripId = tripId,
            initialDayIndex = dayIndex,
//            forceReload = true
        )
    }

    if (state.isLoading) {
        Box(modifier = Modifier.fillMaxSize()) {
            CircularProgressIndicator(
                modifier = Modifier.align(Alignment.Center)
            )
        }
        return
    }

    if (state.fatalError != null) {
        Box(modifier = Modifier.fillMaxSize()) {
            Text(
                text = state.fatalError!!,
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

    var selectedDayIndex = state.selectedDayIndex
        .coerceIn(0, (days.size - 1).coerceAtLeast(0))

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
            .mapIndexedNotNull { index, item ->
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
                            put("order", (index + 1).toString())
                            put(
                                "type",
                                when (item.type) {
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
        baseStyle = BaseStyle.Uri("https://tiles.openfreemap.org/styles/liberty")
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

            SymbolLayer(
                id = "day-marker-numbers-$selectedDayIndex",
                source = source,
                textField = feature["order"].asString().cast(),
                textSize = const(12.sp),
                textColor = const(Color.White),
                textHaloColor = const(Color.Black),
                textHaloWidth = const(2.dp),
                textFont = const(listOf("Noto Sans Regular")),
                textAllowOverlap = const(true),
                iconAllowOverlap = const(true)
            )
        }
    }

    LaunchedEffect(selectedDayIndex, currentDayItems) {
        val points = currentDayItems
            .flatMap { item ->
                item.locations
            }
            .filter { location ->
                location.lat != 0.0 && location.lng != 0.0
            }
            .map { location ->
                Position(
                    location.lng,
                    location.lat
                )
            }

        if (points.isEmpty()) {
            val city = trip.cityHint

            mapState.animateCamera(
                update = CameraUpdate(
                    center = Position(
                        latitude = city.lat,
                        longitude = city.lng
                    ),
                    zoom = 12.0
                ),
                animation = CameraAnimation.Ease {
                    duration = 100.milliseconds

                }
            )

            return@LaunchedEffect
        }

        if (points.size == 1) {
            mapState.animateCamera(
                update = CameraUpdate(
                    center = points.first(),
                    zoom = 14.0
                ),
                animation = CameraAnimation.Ease {
                    duration = 100.milliseconds

                }
            )

            return@LaunchedEffect
        }

        val minLat = points.minOf { it.latitude }
        val maxLat = points.maxOf { it.latitude }
        val minLng = points.minOf { it.longitude }
        val maxLng = points.maxOf { it.longitude }

        val boundingBox = BoundingBox(
            southwest = Position(
                minLng,
                minLat
            ),
            northeast = Position(
                maxLng,
                maxLat
            )
        )

        val padding = DpPadding(
            left = 50.dp,
            top = 300.dp,
            right = 50.dp,
            bottom = 300.dp
        )

        mapState.animateCameraToBounds(
            boundingBox = boundingBox,
            fit = CameraFit(fitPadding = padding),
            animation = CameraAnimation.Ease {
                duration = 100.milliseconds

            }
        )
    }

    Box(modifier = Modifier.fillMaxSize()) {
        MaplibreMap(
            modifier = Modifier.fillMaxSize(),
            state = mapState,
            overlay = {
                Box(modifier = Modifier.fillMaxSize()) {
                    Column(modifier = Modifier.fillMaxWidth()) {
                        HeaderWithSettings(
                            title = tripTitle,
                            onSettingsClick = {
                                onSettingsClick(tripId)
                            }
                        )
                        DayTabs(
                            days = days,
                            selectedDayIndex = selectedDayIndex,
                            onDaySelected = viewModel::selectDay
                        )
                    }

                    val bearing = mapState.cameraPosition.bearing
                    val scope = rememberCoroutineScope()

                    if (abs(bearing) > 0.5) {
                        FilledIconButton(
                            onClick = {
                                scope.launch {
                                    mapState.animateCamera(
                                        update = CameraUpdate(bearing = 0.0),
                                        animation = CameraAnimation.Ease {
                                            duration = 300.milliseconds
                                        }
                                    )
                                }
                            },
                            modifier = Modifier
                                .align(Alignment.TopEnd)
                                .padding(top = 140.dp, end = 16.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Filled.Explore,
                                contentDescription = "Выровнять на север",
                                modifier = Modifier.rotate(-bearing.toFloat())
                            )
                        }
                    }
                }
            }
        )

        TripBottomPanel(topContentHeight = 80.dp + 48.dp) {
            Column(modifier = Modifier.fillMaxSize()) {
                Text(
                    text = "План на ${days.getOrNull(selectedDayIndex) ?: ""}: ${trip.cityHint.city}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = OnBackground,
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 8.dp)
                )
                val lazyListState = rememberLazyListState()

                val reorderableState = rememberReorderableLazyListState(lazyListState) { from, to ->
                    viewModel.reorderRouteItem(
                        tripId = tripId,
                        dayIndex = selectedDayIndex,
                        fromIndex = from.index,
                        toIndex = to.index
                    )
                }

                LazyColumn(
                    state = lazyListState,
                    modifier = Modifier.weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 8.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    itemsIndexed(
                        currentDayItems,
                        key = { _, item -> item.id }
                    ) { indexInDay, item ->
                        val startPlace = viewModel.getPlace(
                            itemId = item.id,
                            locationIndex = 0
                        )

                        val endPlace = viewModel.getPlace(
                            itemId = item.id,
                            locationIndex = 1
                        )

                        ReorderableItem(
                            state = reorderableState,
                            key = item.id
                        ) { isDragging ->
                            RouteItemCard(
                                item = item,
                                startLoc = startPlace!!,
                                endLoc = endPlace,
                                modifier = Modifier.animateItem(),
                                days = days,
                                indexInDay = indexInDay + 1,
                                currentDayIndex = selectedDayIndex,
                                reorderScope = this,
                                onMoveToDay = { targetDayIndex ->
                                    viewModel.moveRouteItemToDay(
                                        tripId = tripId,
                                        routeItemId = item.id,
                                        targetDayIndex = targetDayIndex,
                                        startTime = item.startTime,
                                        endTime = item.endTime
                                    )
                                },
                                onDeleteClick = {
                                    viewModel.deleteRouteItem(
                                        tripId = tripId,
                                        routeItemId = item.id
                                    )
                                },
                                onEditTimeClick = {
                                    viewModel.startEditingTime(item)
                                },
                            )
                        }
                    }
                }

                Button(
                    onClick = {
                        val lastEndTime = viewModel.getLastEndTime(selectedDayIndex)

                        onAddPlaceClick(
                            selectedDayIndex,
                            lastEndTime
                        )
                    },
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp)
                ) {
                    Text(text = "Добавить локацию")
                }
            }
        }

        state.pendingMove?.let { pendingMove ->
            MoveTimeDialog(
                message = pendingMove.conflictMessage,
                startTime = pendingMove.startTime,
                endTime = pendingMove.endTime,
                onStartTimeChanged = { startTime ->
                    viewModel.onMoveTimeChanged(
                        startTime = startTime,
                        endTime = pendingMove.endTime
                    )
                },
                onEndTimeChanged = { endTime ->
                    viewModel.onMoveTimeChanged(
                        startTime = pendingMove.startTime,
                        endTime = endTime
                    )
                },
                onConfirm = {
                    viewModel.confirmPendingMove(tripId)
                },
                onDismiss = viewModel::cancelMove
            )
        }
    }
}