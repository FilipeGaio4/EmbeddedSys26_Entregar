package com.rftoolkit.ui.menu

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.*
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rftoolkit.ui.components.*
import com.rftoolkit.ui.theme.*
import kotlinx.coroutines.delay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text

@OptIn(ExperimentalFoundationApi::class)
@Composable
fun MenuScreen(
    onNavigateToCaptureAuto: () -> Unit,
    onNavigateToCaptureManual: () -> Unit,
    onNavigateToJam: () -> Unit,
    onNavigateToRecordings: () -> Unit,
    onNavigateToSettings: () -> Unit,
    viewModel: MenuViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    var displayUptime by remember { mutableIntStateOf(0) }
    LaunchedEffect(uiState.uptimeSeconds) {
        displayUptime = uiState.uptimeSeconds
        while (true) {
            delay(1000)
            displayUptime++
        }
    }

    val uptimeFormatted = remember(displayUptime) {
        val m = displayUptime / 60
        val s = displayUptime % 60
        "%d:%02d".format(m, s)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RfColors.screenBg)
    ) {
        RfToolbar(
            title = "RF Toolkit",
            showBack = false,
            rightContent = {
                Text(
                    text = "433MHz",
                    style = RfType.bodySmall,
                    color = RfColors.textMuted
                )
                StatusDot(
                    color = if (uiState.isConnected) DotColor.Green else DotColor.Off
                )
            },
            modifier = Modifier.combinedClickable(
                onClick = {},
                onLongClick = onNavigateToSettings
            )
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(RfTokens.screenPadding),
            verticalArrangement = Arrangement.spacedBy(RfTokens.screenPadding)
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(RfTokens.screenPadding)
            ) {
                MenuTile(
                    icon = Icons.Outlined.Search,
                    label = "CAPTURA\nAUTO",
                    borderColor = RfColors.greenTileBdr,
                    textColor = RfColors.greenMid,
                    bgColor = RfColors.greenTileBg,
                    pressedBg = Color(0xFF0E1826),
                    onClick = onNavigateToCaptureAuto,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    icon = Icons.Outlined.Mic,
                    label = "CAPTURA\nMANUAL",
                    borderColor = RfColors.blueTileBdr,
                    textColor = RfColors.blueMid,
                    bgColor = RfColors.blueTileBg,
                    pressedBg = Color(0xFF0E1826),
                    onClick = onNavigateToCaptureManual,
                    modifier = Modifier.weight(1f)
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(RfTokens.screenPadding)
            ) {
                MenuTile(
                    icon = Icons.Outlined.FlashOn,
                    label = "JAM\n433MHz",
                    borderColor = RfColors.amberTileBdr,
                    textColor = RfColors.amberMid,
                    bgColor = RfColors.amberTileBg,
                    pressedBg = Color(0xFF1A1208),
                    onClick = onNavigateToJam,
                    modifier = Modifier.weight(1f)
                )
                MenuTile(
                    icon = Icons.Outlined.Storage,
                    label = "GRAVAÇÕES",
                    borderColor = RfColors.grayTileBdr,
                    textColor = RfColors.grayTileText,
                    bgColor = RfColors.grayTileBg,
                    pressedBg = Color(0xFF131318),
                    onClick = onNavigateToRecordings,
                    modifier = Modifier.weight(1f)
                )
            }

            Spacer(modifier = Modifier.weight(1f))
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(RfTokens.statusBarH)
                .background(RfColors.statusBarBg)
                .padding(horizontal = RfTokens.screenPadding),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val connLabel = if (uiState.isConnected) "WiFi [OK]" else "OFFLINE"
            Text(
                text = connLabel,
                style = RfType.bodySmall,
                color = RfColors.textMuted
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = uiState.frequency,
                style = RfType.bodySmall,
                color = Color(0xFF1A5A99)
            )
            Spacer(modifier = Modifier.weight(1f))
            Text(
                text = uptimeFormatted,
                style = RfType.bodySmall,
                color = RfColors.textMuted
            )
        }
    }
}

@Composable
private fun MenuTile(
    icon: ImageVector,
    label: String,
    borderColor: Color,
    textColor: Color,
    bgColor: Color,
    pressedBg: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (isPressed) 0.96f else 1f,
        animationSpec = spring(stiffness = 800f),
        label = "tileScale"
    )
    val shape = RoundedCornerShape(RfTokens.tileRadius)

    Box(
        modifier = modifier
            .aspectRatio(1f)
            .scale(scale)
            .background(if (isPressed) pressedBg else bgColor, shape)
            .border(1.dp, borderColor, shape)
            .clickable(
                interactionSource = interactionSource,
                indication = null,
                onClick = onClick
            )
            .padding(RfTokens.cardPadding),
        contentAlignment = Alignment.Center
    ) {
        Column(
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = textColor,
                modifier = Modifier.size(RfTokens.tileIconSize)
            )
            Spacer(modifier = Modifier.height(5.dp))
            Text(
                text = label,
                style = RfType.tileLabel,
                color = textColor,
                textAlign = androidx.compose.ui.text.style.TextAlign.Center
            )
        }
    }
}
