package ru.aronovla.tripnotes.ui.widgets

import androidx.compose.animation.core.animateDpAsState
import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.LocalConfiguration
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import ru.aronovla.tripnotes.ui.theme.Background

enum class PanelState { Collapsed, Half, Expanded }

@Composable
fun TripBottomPanel(
    modifier: Modifier = Modifier,
    topContentHeight: Dp,
    content: @Composable () -> Unit
) {
    var currentState by remember { mutableStateOf(PanelState.Collapsed) }
    var dragAmount by remember { mutableFloatStateOf(0f) }

    val configuration = LocalConfiguration.current
    val screenHeight = configuration.screenHeightDp.dp

    // Высота панели в каждом состоянии
    val panelHeight = when (currentState) {
        PanelState.Collapsed -> 180.dp
        PanelState.Half -> screenHeight / 2
        PanelState.Expanded -> screenHeight - topContentHeight + 50.dp
    }

    val animatedHeight by animateDpAsState(
        targetValue = panelHeight,
        label = "panelHeight"
    )

    Box(modifier = modifier.fillMaxSize()) {
        Box(
            modifier = Modifier
                .align(Alignment.BottomCenter) // Прижимаем к низу
                .fillMaxWidth()
                .height(animatedHeight)
                .clip(RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp))
                .background(Background)
        ) {
            Column(
                modifier = Modifier.fillMaxSize(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                // Ручка
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(30.dp)
                        .pointerInput(Unit) {
                            detectVerticalDragGestures(
                                onDragStart = { dragAmount = 0f },
                                onDragEnd = {
                                    if (dragAmount < -50f) {
                                        currentState = when (currentState) {
                                            PanelState.Collapsed -> PanelState.Half
                                            PanelState.Half -> PanelState.Expanded
                                            PanelState.Expanded -> PanelState.Expanded
                                        }
                                    } else if (dragAmount > 50f) {
                                        currentState = when (currentState) {
                                            PanelState.Expanded -> PanelState.Half
                                            PanelState.Half -> PanelState.Collapsed
                                            PanelState.Collapsed -> PanelState.Collapsed
                                        }
                                    }
                                },
                                onVerticalDrag = { change, drag ->
                                    dragAmount += drag
                                    change.consume()
                                }
                            )
                        },
                    contentAlignment = Alignment.Center
                ) {
                    Box(
                        modifier = Modifier
                            .width(32.dp)
                            .height(4.dp)
                            .clip(RoundedCornerShape(2.dp))
                            .background(Color.Gray.copy(alpha = 0.5f))
                    )
                }

                // Контент
                Box(modifier = Modifier.weight(1f)) {
                    content()
                }
            }
        }
    }
}