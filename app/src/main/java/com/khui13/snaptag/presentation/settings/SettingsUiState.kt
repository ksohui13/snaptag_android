package com.khui13.snaptag.presentation.settings

import com.khui13.snaptag.domain.model.Tag

data class SettingsUiState(
    val isAutoDetectEnabled: Boolean = true,
    val favoriteTags: List<Tag> = emptyList(),
    val notificationDismissSeconds: Int = 30,
    val allTags: List<Tag> = emptyList(),
    val isLoading: Boolean = false
)

sealed class SettingsUiEvent {
    data class ToggleAutoDetect(val enabled: Boolean) : SettingsUiEvent()
    data class SetNotificationDismissTime(val seconds: Int) : SettingsUiEvent()
    data class ToggleFavoriteTag(val tag: Tag) : SettingsUiEvent()
}
