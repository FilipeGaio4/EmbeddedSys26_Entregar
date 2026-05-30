package com.rftoolkit.ui.capture_manual

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rftoolkit.ui.components.*
import com.rftoolkit.ui.theme.*

@Composable
fun CaptureManualScreen(
    onBack: () -> Unit,
    viewModel: CaptureManualViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RfColors.screenBg)
    ) {
        // Toolbar
        RfToolbar(
            title = "Captura Manual",
            showBack = true,
            onBackClick = onBack,
            rightContent = {
                LedIndicators(
                    isRxActive = uiState is CaptureManualUiState.Recording,
                    isTxActive = false
                )
            }
        )

        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(RfTokens.screenPadding),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.height(32.dp))

            when (val state = uiState) {
                is CaptureManualUiState.Idle -> IdleContent()
                is CaptureManualUiState.Recording -> RecordingContent(state)
                is CaptureManualUiState.Stopped -> StoppedContent(state)
                is CaptureManualUiState.Saved -> {
                    Text(text = "GUARDADO", style = RfType.captureMsg, color = RfColors.green)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = state.filename, style = RfType.captureSub)
                }
                is CaptureManualUiState.Error -> {
                    Text(text = "ERRO", style = RfType.captureMsg, color = RfColors.red)
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(text = state.msg, style = RfType.captureSub)
                }
            }
        }

        // Bottom buttons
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
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )

            when (uiState) {
                is CaptureManualUiState.Idle -> {
                    RfButton(
                        text = "GRAVAR",
                        variant = RfButtonVariant.Red,
                        onClick = { viewModel.startRecording() },
                        modifier = Modifier.weight(1f)
                    )
                }
                is CaptureManualUiState.Recording -> {
                    RfButton(
                        text = "PARAR",
                        variant = RfButtonVariant.Red,
                        onClick = { viewModel.stopRecording() },
                        modifier = Modifier.weight(1f)
                    )
                }
                is CaptureManualUiState.Stopped -> {
                    RfButton(
                        text = "GUARDAR",
                        variant = RfButtonVariant.Green,
                        onClick = { viewModel.saveRecording() },
                        modifier = Modifier.weight(1f)
                    )
                }
                is CaptureManualUiState.Saved, is CaptureManualUiState.Error -> {
                    RfButton(
                        text = "NOVO",
                        variant = RfButtonVariant.Amber,
                        onClick = { viewModel.reset() },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun IdleContent() {
    Icon(
        imageVector = Icons.Outlined.Mic,
        contentDescription = null,
        tint = RfColors.blue,
        modifier = Modifier.size(32.dp)
    )
    Spacer(modifier = Modifier.height(12.dp))
    Text(text = "PRONTO", style = RfType.captureMsg, color = RfColors.blue)
    Spacer(modifier = Modifier.height(4.dp))
    Text(text = "Captura de dados raw sem filtragem de sincronismo", style = RfType.captureSub)

    Spacer(modifier = Modifier.height(32.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(label = "Amostras", value = "0", valueColor = RfColors.textMuted, modifier = Modifier.weight(1f))
        StatCard(label = "Duração", value = "0.0s", valueColor = RfColors.textMuted, modifier = Modifier.weight(1f))
        StatCard(label = "Buffer", value = "0%", valueColor = RfColors.textMuted, modifier = Modifier.weight(1f))
    }
}

@Composable
private fun RecordingContent(state: CaptureManualUiState.Recording) {
    // Pulsing recording indicator
    val infiniteTransition = rememberInfiniteTransition(label = "recPulse")
    val alpha by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.4f,
        animationSpec = infiniteRepeatable(
            animation = tween(600, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "recAlpha"
    )

    Text(
        text = "GRAVAÇÃO RAW EM CURSO...",
        style = RfType.captureMsg,
        color = RfColors.red,
        modifier = Modifier.alpha(alpha)
    )

    Spacer(modifier = Modifier.height(16.dp))

    // Noise bars
    NoiseBarRow(
        barCount = 16,
        isActive = true,
        activeColor = RfColors.red,
        inactiveColor = RfColors.redTileBg
    )

    Spacer(modifier = Modifier.height(24.dp))

    // Stats
    val bufferColor = when {
        state.bufferPercent > 85 -> RfColors.red
        state.bufferPercent > 60 -> RfColors.amber
        else -> RfColors.green
    }

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            label = "Amostras",
            value = "${state.samples}",
            valueColor = RfColors.green,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Duração",
            value = "%.1fs".format(state.elapsedSeconds),
            valueColor = RfColors.green,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Buffer",
            value = "${state.bufferPercent}%",
            valueColor = bufferColor,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun StoppedContent(state: CaptureManualUiState.Stopped) {
    Text(text = "CAPTURA CONCLUÍDA", style = RfType.captureMsg, color = RfColors.green)
    Spacer(modifier = Modifier.height(4.dp))
    Text(
        text = "${state.samples} amostras · %.1fs".format(state.elapsedSeconds),
        style = RfType.captureSub
    )

    Spacer(modifier = Modifier.height(24.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            label = "Amostras",
            value = "${state.samples}",
            valueColor = RfColors.green,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Duração",
            value = "%.1fs".format(state.elapsedSeconds),
            valueColor = RfColors.green,
            modifier = Modifier.weight(1f)
        )
    }
}
