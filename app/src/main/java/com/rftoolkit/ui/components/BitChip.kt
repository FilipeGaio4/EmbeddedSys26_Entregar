package com.rftoolkit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rftoolkit.domain.model.SignalBit
import com.rftoolkit.ui.theme.RfType

private data class ChipColors(val bg: Color, val text: Color)

private fun getChipColors(bit: SignalBit): ChipColors = when (bit) {
    SignalBit.ONE -> ChipColors(Color(0xFF08200C), Color(0xFF22CC77))
    SignalBit.ZERO -> ChipColors(Color(0xFF08101E), Color(0xFF3377EE))
    SignalBit.F -> ChipColors(Color(0xFF100820), Color(0xFF8855BB))
    SignalBit.X -> ChipColors(Color(0xFF181808), Color(0xFFAAAA33))
}

@Composable
fun BitChip(
    bit: SignalBit,
    modifier: Modifier = Modifier
) {
    val colors = getChipColors(bit)
    val shape = RoundedCornerShape(2.dp)
    Text(
        text = bit.toDisplayString(),
        style = RfType.badgeText,
        color = colors.text,
        modifier = modifier
            .background(colors.bg, shape)
            .padding(horizontal = 2.dp, vertical = 1.dp)
    )
}
