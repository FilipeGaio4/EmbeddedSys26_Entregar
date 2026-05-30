package com.rftoolkit.ui.capture_auto

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.scale
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rftoolkit.ui.components.*
import com.rftoolkit.ui.theme.*

@Composable
fun CaptureAutoScreen(
    onBack: () -> Unit,
    onNavigateToReplay: (filename: String, id: String) -> Unit,
    viewModel: CaptureAutoViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RfColors.screenBg)
    ) {
        // Toolbar
        RfToolbar(
            title = "Captura Auto",
            showBack = true,
            onBackClick = onBack,
            rightContent = {
                LedIndicators(
                    isRxActive = uiState is CaptureAutoUiState.Listening,
                    isTxActive = false
                )
            }
        )

        // Content
        Column(
            modifier = Modifier
                .weight(1f)
                .verticalScroll(rememberScrollState())
                .padding(RfTokens.screenPadding)
        ) {
            when (val state = uiState) {
                is CaptureAutoUiState.Listening -> ListeningContent()
                is CaptureAutoUiState.Captured -> CapturedContent(state)
                is CaptureAutoUiState.Saving -> SavingContent()
                is CaptureAutoUiState.Saved -> SavedContent(state.filename)
                is CaptureAutoUiState.Error -> ErrorContent(state.msg)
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
            when (uiState) {
                is CaptureAutoUiState.Listening -> {
                    RfButton(
                        text = "CANCELAR",
                        variant = RfButtonVariant.Red,
                        onClick = onBack,
                        modifier = Modifier.weight(1f)
                    )
                }
                is CaptureAutoUiState.Captured -> {
                    RfButton(
                        text = "GUARDAR",
                        variant = RfButtonVariant.Green,
                        onClick = { viewModel.saveCapture() },
                        modifier = Modifier.weight(1f)
                    )
                    RfButton(
                        text = "REPLAY",
                        variant = RfButtonVariant.Blue,
                        onClick = {
                            viewModel.triggerImmediateReplay()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    RfButton(
                        text = "NOVO",
                        variant = RfButtonVariant.Amber,
                        onClick = { viewModel.resetCapture() },
                        modifier = Modifier.weight(1f)
                    )
                }
                is CaptureAutoUiState.Saving -> {
                    RfButton(
                        text = "A GUARDAR...",
                        variant = RfButtonVariant.Disabled,
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(1f)
                    )
                }
                is CaptureAutoUiState.Saved -> {
                    val savedState = uiState as CaptureAutoUiState.Saved
                    RfButton(
                        text = "GUARDADO",
                        variant = RfButtonVariant.Disabled,
                        onClick = {},
                        enabled = false,
                        modifier = Modifier.weight(1f)
                    )
                    RfButton(
                        text = "REPLAY",
                        variant = RfButtonVariant.Blue,
                        onClick = {
                            viewModel.triggerImmediateReplay()
                        },
                        modifier = Modifier.weight(1f)
                    )
                    RfButton(
                        text = "NOVO",
                        variant = RfButtonVariant.Amber,
                        onClick = { viewModel.resetCapture() },
                        modifier = Modifier.weight(1f)
                    )
                }
                is CaptureAutoUiState.Error -> {
                    RfButton(
                        text = "TENTAR NOVAMENTE",
                        variant = RfButtonVariant.Amber,
                        onClick = { viewModel.resetCapture() },
                        modifier = Modifier.weight(1f)
                    )
                    RfButton(
                        text = "VOLTAR",
                        variant = RfButtonVariant.Blue,
                        onClick = onBack,
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }
    }
}

@Composable
private fun ListeningContent() {
    val infiniteTransition = rememberInfiniteTransition(label = "pulse")
    val scale by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 1.25f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseScale"
    )
    val alphaVal by infiniteTransition.animateFloat(
        initialValue = 1f,
        targetValue = 0.65f,
        animationSpec = infiniteRepeatable(
            animation = tween(550, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    Spacer(modifier = Modifier.height(40.dp))

    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Outlined.Wifi,
            contentDescription = null,
            tint = RfColors.green,
            modifier = Modifier
                .size(32.dp)
                .scale(scale)
                .alpha(alphaVal)
        )
        Spacer(modifier = Modifier.height(12.dp))
        Text(
            text = "À ESCUTA...",
            style = RfType.captureMsg,
            color = RfColors.green
        )
        Spacer(modifier = Modifier.height(4.dp))
        Text(
            text = "A aguardar pulso de sincronismo > 4000µs",
            style = RfType.captureSub
        )
    }

    Spacer(modifier = Modifier.height(32.dp))

    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            label = "Sync",
            value = "--",
            valueColor = RfColors.textMuted,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Bits",
            value = "--",
            valueColor = RfColors.textMuted,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Duração",
            value = "--",
            valueColor = RfColors.textMuted,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun CapturedContent(state: CaptureAutoUiState.Captured) {
    Spacer(modifier = Modifier.height(8.dp))

    // Header
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(text = "CAPTURA EFETUADA", style = RfType.captureMsg, color = RfColors.green)
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = "Sync: ${state.syncPulse}µs | ${state.bitCount} bits",
            style = RfType.captureSub
        )
    }

    Spacer(modifier = Modifier.height(12.dp))

    // Waveform
    WaveformCanvas(
        bits = state.bits.map { if (it == com.rftoolkit.domain.model.SignalBit.ONE || it == com.rftoolkit.domain.model.SignalBit.F) 1 else 0 },
        strokeColor = RfColors.green
    )

    Spacer(modifier = Modifier.height(12.dp))

    // Raw Pulse List (Replacing the endless bit chips)
    Text(
        text = "RAW PULSES (µs)",
        style = RfType.statLabel,
        modifier = Modifier.padding(bottom = 4.dp)
    )
    PulseList(timings = state.rawTimings)

    Spacer(modifier = Modifier.height(16.dp))

    // Stats
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        StatCard(
            label = "Sync",
            value = "${state.syncPulse}µs",
            valueColor = RfColors.green,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Bits",
            value = "${state.bitCount}",
            valueColor = RfColors.green,
            modifier = Modifier.weight(1f)
        )
        StatCard(
            label = "Duração",
            value = "${state.durationMs}ms",
            valueColor = RfColors.green,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun PulseList(timings: List<Int>) {
    Box(
        modifier = Modifier
            .fillMaxWidth()
            .height(120.dp)
            .background(RfColors.sectionBg, RoundedCornerShape(RfTokens.cardRadius))
            .padding(RfTokens.cardPadding)
    ) {
        val scrollState = rememberScrollState()
        val chunkedTimings = timings.chunked(6)
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(scrollState)
        ) {
            chunkedTimings.forEach { row ->
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    row.forEach { timing ->
                        Text(
                            text = timing.toString(),
                            style = RfType.bodySmall.copy(
                                fontSize = 10.sp,
                                color = if (timing > 600) RfColors.green else RfColors.blueDim
                            ),
                            modifier = Modifier.weight(1f)
                        )
                    }
                    // Padding if row is incomplete
                    repeat(6 - row.size) {
                        Spacer(modifier = Modifier.weight(1f))
                    }
                }
            }
        }
    }
}

@Composable
private fun SavingContent() {
    Spacer(modifier = Modifier.height(60.dp))
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "A GUARDAR...", style = RfType.captureMsg, color = RfColors.blue)
    }
}

@Composable
private fun SavedContent(filename: String) {
    Spacer(modifier = Modifier.height(60.dp))
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "GUARDADO", style = RfType.captureMsg, color = RfColors.green)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = filename, style = RfType.captureSub)
    }
}

@Composable
private fun ErrorContent(msg: String) {
    Spacer(modifier = Modifier.height(60.dp))
    Column(
        modifier = Modifier.fillMaxWidth(),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(text = "Erro", style = RfType.captureMsg, color = RfColors.red)
        Spacer(modifier = Modifier.height(4.dp))
        Text(text = msg, style = RfType.captureSub)
    }
}
