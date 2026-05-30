package com.rftoolkit.ui.components

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material.icons.filled.Description
import androidx.compose.material.icons.filled.PlayArrow
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import com.rftoolkit.domain.model.Recording
import com.rftoolkit.ui.theme.RfColors
import com.rftoolkit.ui.theme.RfTokens
import com.rftoolkit.ui.theme.RfType
import java.time.format.DateTimeFormatter

private val dateFormatter = DateTimeFormatter.ofPattern("dd MMM yyyy")

@Composable
fun RecordingRow(
    recording: Recording,
    onPlayClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier,
    isDeleting: Boolean = false
) {
    val shape = RoundedCornerShape(RfTokens.rowRadius)
    val alphaAnim by animateFloatAsState(
        targetValue = if (isDeleting) 0f else 1f,
        animationSpec = tween(250),
        label = "deleteAlpha"
    )
    val scaleAnim by animateFloatAsState(
        targetValue = if (isDeleting) 0.8f else 1f,
        animationSpec = tween(250),
        label = "deleteScale"
    )

    Row(
        modifier = modifier
            .fillMaxWidth()
            .alpha(alphaAnim)
            .scale(1f, scaleAnim)
            .background(RfColors.cardBg, shape)
            .border(1.dp, RfColors.borderDefault, shape)
            .padding(horizontal = 6.dp, vertical = 8.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        // File icon
        Icon(
            imageVector = Icons.Default.Description,
            contentDescription = null,
            tint = RfColors.textMuted,
            modifier = Modifier.size(16.dp)
        )

        Spacer(modifier = Modifier.width(8.dp))

        // File info
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = recording.filename,
                style = RfType.listFileName
            )
            Text(
                text = "${recording.bitCount} bits · Sync ${recording.syncPulse}µs · ${recording.capturedAt.format(dateFormatter)}",
                style = RfType.metaText
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Play button
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    color = RfColors.greenTileBg,
                    shape = RoundedCornerShape(RfTokens.buttonRadius)
                )
                .border(1.dp, RfColors.greenTileBdr, RoundedCornerShape(RfTokens.buttonRadius))
                .clickable(onClick = onPlayClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.PlayArrow,
                contentDescription = "Play",
                tint = RfColors.green,
                modifier = Modifier.size(14.dp)
            )
        }

        Spacer(modifier = Modifier.width(4.dp))

        // Delete button
        Box(
            modifier = Modifier
                .size(28.dp)
                .background(
                    color = RfColors.redTileBg,
                    shape = RoundedCornerShape(RfTokens.buttonRadius)
                )
                .border(1.dp, RfColors.redCardBdr, RoundedCornerShape(RfTokens.buttonRadius))
                .clickable(onClick = onDeleteClick),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Delete,
                contentDescription = "Delete",
                tint = RfColors.red,
                modifier = Modifier.size(14.dp)
            )
        }
    }
}
