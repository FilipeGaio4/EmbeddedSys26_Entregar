package com.rftoolkit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import com.rftoolkit.ui.theme.RfColors
import com.rftoolkit.ui.theme.RfTokens

enum class DotColor {
    Green, Amber, Red, Off
}

@Composable
fun StatusDot(
    color: DotColor,
    modifier: Modifier = Modifier
) {
    val dotColor = when (color) {
        DotColor.Green -> RfColors.green
        DotColor.Amber -> RfColors.amber
        DotColor.Red -> RfColors.red
        DotColor.Off -> Color(0xFF152030)
    }
    Box(
        modifier = modifier
            .size(RfTokens.dotSize)
            .clip(CircleShape)
            .background(dotColor)
    )
}
