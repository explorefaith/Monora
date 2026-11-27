package com.monora.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.gestures.detectVerticalDragGestures
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import com.monora.ui.theme.MonoraTheme
import kotlin.math.roundToInt

@Composable
fun VerticalSlider(
    value: Float,
    onValueChange: (Float) -> Unit,
    valueRange: ClosedFloatingPointRange<Float>
) {
    val colors = MonoraTheme.colors
    var areaSize by remember { mutableFloatStateOf(0f) }
    var dragging by remember { mutableStateOf<Float?>(null) }

    val shown = dragging ?: value

    Box(
        modifier = Modifier
            .width(38.dp)
            .height(190.dp)
            .pointerInput(valueRange) {
                fun fractionFrom(position: androidx.compose.ui.geometry.Offset): Float {
                    val range = valueRange.endInclusive - valueRange.start
                    val fraction = 1f - (position.y / size.height).coerceIn(0f, 1f)
                    return valueRange.start + fraction * range
                }
                detectVerticalDragGestures(
                    onDragStart = { offset ->
                        val next = fractionFrom(offset)
                        dragging = next
                        onValueChange(next)
                    },
                    onVerticalDrag = { change, _ ->
                        change.consume()
                        val next = fractionFrom(change.position)
                        dragging = next
                        onValueChange(next)
                    },
                    onDragEnd = { dragging = null },
                    onDragCancel = { dragging = null }
                )
            }
            .onSizeChanged { areaSize = it.height.toFloat() }
    ) {
        Box(
            modifier = Modifier
                .align(Alignment.CenterStart)
                .width(3.dp)
                .fillMaxHeight()
                .clip(RoundedCornerShape(2.dp))
                .background(colors.outline)
        )
        val fraction = ((shown - valueRange.start) / (valueRange.endInclusive - valueRange.start)).coerceIn(0f, 1f)
        Box(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .width(3.dp)
                .fillMaxHeight(fraction)
                .clip(RoundedCornerShape(2.dp))
                .background(colors.accent)
        )
        val thumbOffset = (1f - fraction) * areaSize
        Box(
            modifier = Modifier
                .align(Alignment.TopStart)
                .width(14.dp)
                .height(14.dp)
                .background(colors.accent, RoundedCornerShape(7.dp))
                .offset { androidx.compose.ui.unit.IntOffset(0, thumbOffset.roundToInt() - 7) }
        )
    }
}
