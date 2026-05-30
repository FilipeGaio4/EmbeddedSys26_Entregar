package com.rftoolkit.ui.recordings

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Storage
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rftoolkit.ui.components.*
import com.rftoolkit.ui.theme.*

@Composable
fun RecordingsScreen(
    onBack: () -> Unit,
    onNavigateToReplay: (filename: String, id: String) -> Unit,
    viewModel: RecordingsViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var deleteTargetId by remember { mutableStateOf<String?>(null) }

    // Delete confirmation dialog
    if (deleteTargetId != null) {
        AlertDialog(
            onDismissRequest = { deleteTargetId = null },
            title = { Text("Eliminar gravação?", style = RfType.captureMsg, color = RfColors.red) },
            text = { Text("Esta ação não pode ser revertida.", style = RfType.captureSub, color = RfColors.textPrimary) },
            confirmButton = {
                TextButton(onClick = {
                    deleteTargetId?.let { viewModel.deleteRecording(it) }
                    deleteTargetId = null
                }) {
                    Text("ELIMINAR", color = RfColors.red)
                }
            },
            dismissButton = {
                TextButton(onClick = { deleteTargetId = null }) {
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
        // Toolbar
        RfToolbar(
            title = "Gravações",
            showBack = true,
            onBackClick = onBack,
            rightContent = {
                Text(
                    text = "${uiState.recordings.size} ficheiros",
                    style = RfType.bodySmall,
                    color = RfColors.textMuted
                )
            }
        )

        if (uiState.recordings.isEmpty() && !uiState.isLoading) {
            // Empty state
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
                contentAlignment = Alignment.Center
            ) {
                Column(horizontalAlignment = Alignment.CenterHorizontally) {
                    Icon(
                        imageVector = Icons.Outlined.Storage,
                        contentDescription = null,
                        tint = RfColors.blueDimmer,
                        modifier = Modifier.size(28.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = "Nenhuma gravação",
                        style = RfType.captureMsg,
                        color = RfColors.textMuted
                    )
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Captura um sinal primeiro",
                        style = RfType.captureSub
                    )
                }
            }
        } else {
            LazyColumn(
                modifier = Modifier
                    .weight(1f)
                    .padding(horizontal = RfTokens.screenPadding),
                verticalArrangement = Arrangement.spacedBy(5.dp),
                contentPadding = PaddingValues(vertical = RfTokens.screenPadding)
            ) {
                items(
                    items = uiState.recordings,
                    key = { it.id }
                ) { recording ->
                    RecordingRow(
                        recording = recording,
                        onPlayClick = {
                            onNavigateToReplay(recording.filename, recording.id)
                        },
                        onDeleteClick = {
                            deleteTargetId = recording.id
                        },
                        isDeleting = uiState.deletingId == recording.id
                    )
                }
            }
        }

        // Bottom buttons
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .background(RfColors.toolbarBg)
                .padding(horizontal = RfTokens.screenPadding, vertical = 6.dp),
            horizontalArrangement = Arrangement.Center
        ) {
            RfButton(
                text = "VOLTAR",
                variant = RfButtonVariant.Blue,
                onClick = onBack,
                modifier = Modifier.fillMaxWidth()
            )
        }
    }
}
