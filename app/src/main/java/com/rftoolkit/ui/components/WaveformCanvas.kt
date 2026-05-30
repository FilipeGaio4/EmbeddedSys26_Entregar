package com.rftoolkit.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.unit.dp
import com.rftoolkit.ui.theme.RfColors
import com.rftoolkit.ui.theme.RfTokens

@Composable
fun WaveformCanvas(
    bits: List<Int>,
    strokeColor: Color = RfColors.green,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RfTokens.cardRadius)
    Box(
        modifier = modifier
            .fillMaxWidth()
            .height(RfTokens.waveHeight)
            .background(RfColors.sectionBg, shape)
            .border(1.dp, RfColors.borderSubtle, shape)
    ) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(RfTokens.waveHeight)
        ) {
            if (bits.isEmpty()) return@Canvas

            val strokeWidth = 1.5.dp.toPx()
            val highY = size.height * 0.15f
            val lowY = size.height * 0.85f
            val bitWidth = size.width / bits.size

            var prevY = if (bits.first() == 1) highY else lowY

            for (i in bits.indices) {
                val currentY = if (bits[i] == 1) highY else lowY
                val x = i * bitWidth

                // Vertical transition
                if (currentY != prevY) {
                    drawLine(
                        color = strokeColor,
                        start = Offset(x, prevY),
                        end = Offset(x, currentY),
                        strokeWidth = strokeWidth,
                        cap = StrokeCap.Round
                    )
                }

                // Horizontal segment
                drawLine(
                    color = strokeColor,
                    start = Offset(x, currentY),
                    end = Offset(x + bitWidth, currentY),
                    strokeWidth = strokeWidth,
                    cap = StrokeCap.Round
                )

                prevY = currentY
            }
        }
    }
}
