package com.precioluz.app.ui.settings

import androidx.compose.runtime.Immutable

@Immutable
data class SettingsUiState(
    val notifyTomorrow: Boolean = true,
    val notifyDaily: Boolean = true,
)
