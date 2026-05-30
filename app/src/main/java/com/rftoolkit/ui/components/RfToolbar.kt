package com.rftoolkit.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.unit.dp
import com.rftoolkit.ui.theme.RfColors
import com.rftoolkit.ui.theme.RfTokens
import com.rftoolkit.ui.theme.RfType

@Composable
fun RfToolbar(
    title: String,
    showBack: Boolean = false,
    onBackClick: () -> Unit = {},
    rightContent: @Composable RowScope.() -> Unit = {},
    modifier: Modifier = Modifier
) {
    val borderColor = RfColors.borderDefault
    Row(
        modifier = modifier
            .fillMaxWidth()
            .height(RfTokens.toolbarHeight)
            .background(RfColors.toolbarBg)
            .drawBehind {
                drawLine(
                    color = borderColor,
                    start = Offset(0f, size.height),
                    end = Offset(size.width, size.height),
                    strokeWidth = 1.dp.toPx()
                )
            }
            .padding(horizontal = RfTokens.screenPadding),
        verticalAlignment = Alignment.CenterVertically
    ) {
        if (showBack) {
            Icon(
                imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                contentDescription = "Back",
                tint = RfColors.blue,
                modifier = Modifier
                    .size(16.dp)
                    .clickable(onClick = onBackClick)
            )
            Spacer(modifier = Modifier.width(8.dp))
        }

        Text(
            text = title.uppercase(),
            style = RfType.toolbarTitle,
            modifier = Modifier.weight(1f)
        )

        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            content = rightContent
        )
    }
}
