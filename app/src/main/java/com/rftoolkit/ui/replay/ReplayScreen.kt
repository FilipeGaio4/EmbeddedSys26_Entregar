package com.rftoolkit.ui.replay

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.PlayArrow
import androidx.compose.material.icons.outlined.Refresh
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.NavController
import com.rftoolkit.ui.components.*
import com.rftoolkit.ui.theme.RfColors
import com.rftoolkit.ui.theme.RfTokens
import com.rftoolkit.ui.theme.RfType

@Composable
fun ReplayScreen(
    onBack: () -> Unit,
    viewModel: ReplayViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val rawTimings by viewModel.rawTimings.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RfColors.screenBg)
    ) {
        RfToolbar(
            title = "REPLAY",
            showBack = true,
            onBackClick = onBack,
            rightContent = {
                val dotColor = if (uiState is ReplayUiState.Transmitting) DotColor.Green else DotColor.Off
                StatusDot(color = dotColor)
            }
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(RfTokens.screenPadding)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = viewModel.filename,
                style = RfType.screenSub,
                color = RfColors.blueDim,
                modifier = Modifier.align(Alignment.Start)
            )
            
            Spacer(modifier = Modifier.height(16.dp))
            
            // Waveform from raw timings
            WaveformCanvas(
                bits = rawTimings.map { if (it > 600) 1 else 0 },
                strokeColor = RfColors.blue
            )
            
            Spacer(modifier = Modifier.height(32.dp))
            
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                val repsText = when (val state = uiState) {
                    is ReplayUiState.Transmitting -> "${state.currentRep} / ${state.totalReps}"
                    is ReplayUiState.Done -> "${state.repsCompleted} / ${state.repsCompleted}"
                    else -> "0 / 5"
                }
                
                val statusText = when (uiState) {
                    is ReplayUiState.Transmitting -> "TX..."
                    is ReplayUiState.Done -> "CONCLUIDO"
                    is ReplayUiState.Error -> "ERRO"
                    else -> "AGUARDAR"
                }
                
                val statusColor = when (uiState) {
                    is ReplayUiState.Transmitting -> RfColors.green
                    is ReplayUiState.Done -> RfColors.green
                    is ReplayUiState.Error -> RfColors.red
                    else -> RfColors.blue
                }

                StatCard(label = "REPETICOES", value = repsText, modifier = Modifier.weight(1f))
                StatCard(
                    label = "ESTADO", 
                    value = statusText, 
                    valueColor = statusColor,
                    modifier = Modifier.weight(1f)
                )
            }
            
            Spacer(modifier = Modifier.height(32.dp))
            
            val progressFraction = (uiState as? ReplayUiState.Transmitting)?.progressFraction ?: if (uiState is ReplayUiState.Done) 1f else 0f
            val animatedProgress by animateFloatAsState(
                targetValue = progressFraction,
                animationSpec = tween(durationMillis = 300),
                label = "progress"
            )
            
            LinearProgressIndicator(
                progress = animatedProgress,
                modifier = Modifier
                    .fillMaxWidth()
                    .height(4.dp)
                    .clip(RoundedCornerShape(2.dp)),
                color = RfColors.blue,
                trackColor = RfColors.cardBg,
            )
        }
        
        // Bottom Action Bar
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(RfTokens.screenPadding),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            RfButton(
                text = "VOLTAR",
                variant = RfButtonVariant.Disabled,
                onClick = onBack,
                modifier = Modifier.weight(1f)
            )
            
            val buttonText = if (uiState is ReplayUiState.Done) "REPETIR" else "TRANSMITIR"
            val buttonIcon = if (uiState is ReplayUiState.Done) Icons.Outlined.Refresh else Icons.Outlined.PlayArrow
            
            RfButton(
                text = buttonText,
                variant = if (uiState is ReplayUiState.Transmitting) RfButtonVariant.Disabled else RfButtonVariant.Blue,
                icon = buttonIcon,
                onClick = { if (uiState !is ReplayUiState.Transmitting) viewModel.startReplay(5) },
                modifier = Modifier.weight(1f)
            )
        }
    }
}
