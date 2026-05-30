package com.rftoolkit.ui.jam

import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.FlashOn
import androidx.compose.material3.Icon
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rftoolkit.ui.components.*
import com.rftoolkit.ui.theme.*

@Composable
fun JamScreen(
    onBack: () -> Unit,
    viewModel: JamViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showExitDialog by remember { mutableStateOf(false) }

    val handleBack = {
        if (uiState is JamUiState.Active) {
            showExitDialog = true
        } else {
            onBack()
        }
    }

    if (showExitDialog) {
        AlertDialog(
            onDismissRequest = { showExitDialog = false },
            title = { Text("Jam Ativo", style = RfType.captureMsg, color = RfColors.amber) },
            text = { Text("Parar antes de sair?", style = RfType.captureSub, color = RfColors.textPrimary) },
            confirmButton = {
                TextButton(onClick = {
                    showExitDialog = false
                    viewModel.stopJam()
                    onBack()
                }) {
                    Text("PARAR E SAIR", color = RfColors.red)
                }
            },
            dismissButton = {
                TextButton(onClick = { showExitDialog = false }) {
                    Text("CANCELAR", color = RfColors.textMuted)
                }
            },
            containerColor = RfColors.cardBg
        )
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RfColors.screenBg)
    ) {
        RfToolbar(
            title = "JAM 433MHz",
            showBack = true,
            onBackClick = { handleBack() },
            rightContent = {
                LedIndicators(
                    isRxActive = false,
                    isTxActive = uiState is JamUiState.Active,
                    txMode = TxMode.AMBER
                )
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(RfTokens.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            when (val state = uiState) {
                is JamUiState.Inactive -> InactiveContent()
                is JamUiState.Active -> ActiveContent(state)
                is JamUiState.Error -> {
                    Text(text = "[ERR]", style = RfType.captureMsg, color = RfColors.red)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = state.msg, style = RfType.captureSub)
                }
            }
        }

        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RfColors.toolbarBg)
                .padding(horizontal = RfTokens.screenPadding, vertical = 6.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RfButton(
                text = "VOLTAR",
                variant = RfButtonVariant.Blue,
                onClick = { handleBack() },
                modifier = Modifier.weight(1f)
            )

            when (uiState) {
                is JamUiState.Inactive, is JamUiState.Error -> {
                    RfButton(
                        text = "INICIAR JAM",
                        variant = RfButtonVariant.Amber,
                        onClick = { viewModel.startJam() },
                        modifier = Modifier.weight(1f)
                    )
                }
                is JamUiState.Active -> {
                    RfButton(
                        text = "PARAR",
                        variant = RfButtonVariant.Red,
                        onClick = { viewModel.stopJam() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun InactiveContent() {
    Icon(
        imageVector = Icons.Outlined.FlashOn,
        contentDescription = null,
        tint = RfColors.amberMid,
        modifier = Modifier.size(30.dp)
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(text = "433.92 MHz", style = RfType.modeLabel, color = RfColors.amber)
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = "INATIVO", style = RfType.captureMsg, color = RfColors.amberText)

    Spacer(modifier = Modifier.height(20.dp))

    NoiseBarRow(
        barCount = 20,
        isActive = false,
        activeColor = RfColors.amberNoiseFg,
        inactiveColor = RfColors.amberNoiseBg
    )

    Spacer(modifier = Modifier.height(20.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(label = "DURAÇÃO", value = "0.0s", valueColor = RfColors.textMuted, modifier = Modifier.weight(1f))
        StatCard(label = "PULSOS TX", value = "0", valueColor = RfColors.textMuted, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun ActiveContent(state: JamUiState.Active) {
    val infiniteTransition = rememberInfiniteTransition(label = "boltPulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "boltScale"
    )
    val alphaVal by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "boltAlpha"
    )

    Icon(
        imageVector = Icons.Outlined.FlashOn,
        contentDescription = null,
        tint = RfColors.amberBright,
        modifier = Modifier
            .size(30.dp)
            .scale(scale)
            .alpha(alphaVal)
    )
    Spacer(modifier = Modifier.height(8.dp))
    Text(text = "433.92 MHz", style = RfType.modeLabel, color = RfColors.amber)
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = "JAMMING", style = RfType.captureMsg, color = RfColors.redMid)

    Spacer(modifier = Modifier.height(20.dp))

    NoiseBarRow(
        barCount = 20,
        isActive = true,
        activeColor = RfColors.amberNoiseFg,
        inactiveColor = RfColors.amberNoiseBg
    )

    Spacer(modifier = Modifier.height(20.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            label = "DURAÇÃO",
            value = "%.1fs".format(state.elapsedSeconds),
            valueColor = RfColors.amber,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "PULSOS TX",
            value = "${state.pulseCount}",
            valueColor = RfColors.amber,
            modifier = Modifier.weight(1f)
        )
    }
}
