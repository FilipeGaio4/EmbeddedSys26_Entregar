package com.rftoolkit.ui.recordings

import com.rftoolkit.domain.model.Recording

data class RecordingsUiState(
    val recordings: List<Recording> = emptyList(),
    val isLoading: Boolean = false,
    val deletingId: String? = null
)
