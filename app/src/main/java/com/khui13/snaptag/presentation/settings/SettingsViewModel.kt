package com.khui13.snaptag.presentation.settings

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khui13.snaptag.data.local.datastore.AppPreferencesDataStore
import com.khui13.snaptag.domain.usecase.tag.GetAllTagsUseCase
import com.khui13.snaptag.domain.usecase.tag.GetFavoriteTagsUseCase
import com.khui13.snaptag.domain.usecase.tag.ToggleFavoriteTagUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

@HiltViewModel
class SettingsViewModel @Inject constructor(
    private val preferences: AppPreferencesDataStore,
    private val getAllTagsUseCase: GetAllTagsUseCase,
    private val getFavoriteTagsUseCase: GetFavoriteTagsUseCase,
    private val toggleFavoriteTagUseCase: ToggleFavoriteTagUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SettingsUiState())
    val uiState = _uiState.asStateFlow()

    init {
        viewModelScope.launch {
            combine(
                preferences.isAutoDetectEnabled,
                preferences.notificationDismissSeconds,
                getAllTagsUseCase(),
                getFavoriteTagsUseCase()
            ) { autoDetect, dismissSeconds, allTags, favoriteTags ->
                _uiState.update {
                    it.copy(
                        isAutoDetectEnabled = autoDetect,
                        notificationDismissSeconds = dismissSeconds,
                        allTags = allTags,
                        favoriteTags = favoriteTags
                    )
                }
            }.collect { }
        }
    }

    fun onEvent(event: SettingsUiEvent) {
        when (event) {
            is SettingsUiEvent.ToggleAutoDetect -> viewModelScope.launch {
                preferences.setAutoDetectEnabled(event.enabled)
            }
            is SettingsUiEvent.SetNotificationDismissTime -> viewModelScope.launch {
                preferences.setNotificationDismissSeconds(event.seconds)
            }
            is SettingsUiEvent.ToggleFavoriteTag -> viewModelScope.launch {
                val state = _uiState.value
                if (!event.tag.isFavorite && state.favoriteTags.size >= 3) return@launch
                toggleFavoriteTagUseCase(event.tag)
            }
        }
    }
}
