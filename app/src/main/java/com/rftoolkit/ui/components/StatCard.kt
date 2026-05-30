package com.rftoolkit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import com.rftoolkit.ui.theme.RfColors
import com.rftoolkit.ui.theme.RfTokens
import com.rftoolkit.ui.theme.RfType

@Composable
fun StatCard(
    label: String,
    value: String,
    valueColor: Color = RfColors.textPrimary,
    modifier: Modifier = Modifier
) {
    val shape = RoundedCornerShape(RfTokens.cardRadius)
    Column(
        modifier = modifier
            .height(RfTokens.statCardHeight)
            .background(RfColors.cardBg, shape)
            .border(1.dp, RfColors.borderDefault, shape)
            .padding(RfTokens.cardPadding),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Text(
            text = label.uppercase(),
            style = RfType.statLabel
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = value,
            style = RfType.statValue,
            color = valueColor
        )
    }
}
