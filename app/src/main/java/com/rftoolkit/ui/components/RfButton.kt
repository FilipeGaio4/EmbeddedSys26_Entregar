package com.rftoolkit.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.rftoolkit.ui.theme.RfTokens
import com.rftoolkit.ui.theme.RfType

enum class RfButtonVariant {
    Blue, Green, Red, Amber, Disabled
}

private data class ButtonColors(val bg: Color, val border: Color, val text: Color)

private fun getButtonColors(variant: RfButtonVariant): ButtonColors = when (variant) {
    RfButtonVariant.Blue -> ButtonColors(Color(0xFF08182A), Color(0xFF1A4A7A), Color(0xFF4A88BB))
    RfButtonVariant.Green -> ButtonColors(Color(0xFF08180C), Color(0xFF1A5A22), Color(0xFF33AA55))
    RfButtonVariant.Red -> ButtonColors(Color(0xFF180808), Color(0xFF7A1A1A), Color(0xFFBB4444))
    RfButtonVariant.Amber -> ButtonColors(Color(0xFF181208), Color(0xFF7A5A1A), Color(0xFFBB8833))
    RfButtonVariant.Disabled -> ButtonColors(Color(0xFF0E0E16), Color(0xFF20203A), Color(0xFF3A3A6A))
}

@Composable
fun RfButton(
    text: String,
    variant: RfButtonVariant,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    enabled: Boolean = true
) {
    val effectiveVariant = if (enabled) variant else RfButtonVariant.Disabled
    val colors = getButtonColors(effectiveVariant)
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()

    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 800f),
        label = "buttonScale"
    )
    val alpha by animateFloatAsState(
        targetValue = if (isPressed) 0.7f else 1f,
        animationSpec = spring(stiffness = 800f),
        label = "buttonAlpha"
    )

    val shape = RoundedCornerShape(RfTokens.buttonRadius)

    Row(
        modifier = modifier
            .height(32.dp)
            .scale(scale)
            .alpha(alpha)
            .background(colors.bg, shape)
            .border(1.dp, colors.border, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                enabled = enabled,
                onClick = onClick
            )
            .padding(horizontal = 12.dp),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.Center
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = colors.text,
                modifier = Modifier.size(12.dp)
            )
            Spacer(modifier = Modifier.width(3.dp))
        }
        Text(
            text = text.uppercase(),
            style = RfType.tileLabel,
            color = colors.text
        )
    }
}
