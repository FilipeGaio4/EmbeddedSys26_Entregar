package com.rftoolkit.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import com.rftoolkit.ui.theme.RfColors

@Composable
fun NoiseBarRow(
    barCount: Int = 16,
    isActive: Boolean = true,
    activeColor: Color = RfColors.amberNoiseFg,
    inactiveColor: Color = RfColors.amberNoiseBg,
    modifier: Modifier = Modifier
) {
    val barHeights = remember {
        List(barCount) { (6..30).random().dp }
    }
    val barDurations = remember {
        List(barCount) { (70..140).random() }
    }
    val barOffsets = remember {
        List(barCount) { (0..200).random() }
    }

    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(36.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        verticalAlignment = Alignment.Bottom
    ) {
        for (i in 0 until barCount) {
            NoiseBar(
                maxHeight = barHeights[i],
                durationMs = barDurations[i],
                offsetMs = barOffsets[i],
                isActive = isActive,
                activeColor = activeColor,
                inactiveColor = inactiveColor
            )
        }
    }
}

@Composable
private fun NoiseBar(
    maxHeight: Dp,
    durationMs: Int,
    offsetMs: Int,
    isActive: Boolean,
    activeColor: Color,
    inactiveColor: Color
) {
    val infiniteTransition = rememberInfiniteTransition(label = "noiseBar")

    val scaleY by if (isActive) {
        infiniteTransition.animateFloat(
            initialValue = 0.25f,
            targetValue = 1f,
            animationSpec = infiniteRepeatable(
                animation = tween(
                    durationMillis = durationMs,
                    easing = LinearEasing
                ),
                repeatMode = RepeatMode.Reverse,
                initialStartOffset = StartOffset(offsetMs)
            ),
            label = "barScale"
        )
    } else {
        remember { mutableFloatStateOf(0.25f) }
    }

    Box(
        modifier = Modifier
            .width(4.dp)
            .height(maxHeight)
            .graphicsLayer(scaleY = scaleY, transformOrigin = androidx.compose.ui.graphics.TransformOrigin(0.5f, 1f))
            .clip(RoundedCornerShape(2.dp))
            .background(if (isActive) activeColor else inactiveColor)
    )
}
