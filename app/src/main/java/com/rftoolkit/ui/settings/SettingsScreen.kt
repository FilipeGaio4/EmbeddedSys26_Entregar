package com.rftoolkit.ui.settings

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rftoolkit.ui.components.*
import com.rftoolkit.ui.theme.*

@Composable
fun SettingsScreen(
    onBack: () -> Unit,
    viewModel: SettingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(RfColors.screenBg)
    ) {
        RfToolbar(
            title = "Configuração",
            showBack = true,
            onBackClick = onBack
        )

        Column(
            modifier = Modifier
                .weight(1f)
                .padding(RfTokens.screenPadding)
        ) {
            Spacer(modifier = Modifier.height(16.dp))

            Text(
                text = "IP DO DISPOSITIVO:",
                style = RfType.statLabel
            )
            Spacer(modifier = Modifier.height(6.dp))

            BasicTextField(
                value = uiState.ipAddress,
                onValueChange = { viewModel.updateIpAddress(it) },
                textStyle = RfType.captureMsg.copy(color = RfColors.textPrimary),
                cursorBrush = SolidColor(RfColors.blue),
                singleLine = true,
                modifier = Modifier
                    .fillMaxWidth()
                    .background(RfColors.cardBg, RoundedCornerShape(RfTokens.cardRadius))
                    .border(1.dp, RfColors.borderDefault, RoundedCornerShape(RfTokens.cardRadius))
                    .padding(horizontal = 10.dp, vertical = 8.dp)
            )

            Spacer(modifier = Modifier.height(4.dp))

            Text(
                text = "Ex: 192.168.4.1 (AP) ou 192.168.1.x",
                style = RfType.metaText
            )

            Spacer(modifier = Modifier.height(20.dp))

            Text(
                text = "MODO DE LIGAÇÃO:",
                style = RfType.statLabel
            )
            Spacer(modifier = Modifier.height(6.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                Text(
                    text = "[ONLINE] WiFi",
                    style = RfType.captureMsg,
                    color = RfColors.green
                )
                Text(
                    text = "[OFF] Serial (futuro)",
                    style = RfType.captureMsg,
                    color = RfColors.textMuted
                )
            }

            Spacer(modifier = Modifier.height(20.dp))

            // Test result
            if (uiState.testResult != null) {
                val color = if (uiState.testResult!!.contains("Ligado")) RfColors.green else RfColors.red
                Text(
                    text = uiState.testResult!!,
                    style = RfType.captureMsg,
                    color = color
                )
                Spacer(modifier = Modifier.height(8.dp))
            }

            if (uiState.isTesting) {
                Text(
                    text = "A testar ligação...",
                    style = RfType.captureMsg,
                    color = RfColors.blue
                )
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
                text = "GUARDAR",
                variant = RfButtonVariant.Green,
                onClick = {
                    viewModel.saveSettings()
                    onBack()
                },
                modifier = Modifier.weight(1f)
            )
            RfButton(
                text = "TESTAR LIGAÇÃO",
                variant = RfButtonVariant.Blue,
                onClick = {
                    viewModel.saveSettings()
                    viewModel.testConnection()
                },
                enabled = !uiState.isTesting,
                modifier = Modifier.weight(1f)
            )
        }
    }
}
