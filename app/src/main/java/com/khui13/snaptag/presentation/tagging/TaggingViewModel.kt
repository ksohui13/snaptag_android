package com.khui13.snaptag.presentation.tagging

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.khui13.snaptag.domain.model.Screenshot
import com.khui13.snaptag.domain.model.Tag
import com.khui13.snaptag.domain.usecase.screenshot.SaveScreenshotUseCase
import com.khui13.snaptag.domain.usecase.screenshot.SaveUnclassifiedScreenshotUseCase
import com.khui13.snaptag.domain.usecase.tag.CreateTagUseCase
import com.khui13.snaptag.domain.usecase.tag.GetAllTagsUseCase
import com.khui13.snaptag.domain.util.Result
import com.khui13.snaptag.presentation.navigation.SnapTagNavRoute
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

private const val MAX_TAGS = 3

@HiltViewModel
class TaggingViewModel @Inject constructor(
    savedStateHandle: SavedStateHandle,
    private val saveScreenshotUseCase: SaveScreenshotUseCase,
    private val saveUnclassifiedScreenshotUseCase: SaveUnclassifiedScreenshotUseCase,
    private val getAllTagsUseCase: GetAllTagsUseCase,
    private val createTagUseCase: CreateTagUseCase
) : ViewModel() {

    private val screenshotUri: String? = savedStateHandle.get<String>(SnapTagNavRoute.Tagging.ARG_URI)

    private val _uiState = MutableStateFlow(TaggingUiState())
    val uiState = _uiState.asStateFlow()

    private val _errorMessage = MutableSharedFlow<String>()
    val errorMessage = _errorMessage.asSharedFlow()

    init {
        initPendingScreenshot()
        loadTagsAndFilterByInput()
    }

    fun onEvent(event: TaggingUiEvent) {
        when (event) {
            is TaggingUiEvent.UpdateInput -> _uiState.update { it.copy(inputText = event.text) }
            is TaggingUiEvent.SelectTag -> handleSelectTag(event.tag)
            is TaggingUiEvent.RemoveTag -> _uiState.update { state ->
                state.copy(selectedTags = state.selectedTags - event.tag)
            }
            is TaggingUiEvent.CreateNewTag -> handleCreateNewTag(event.name)
            is TaggingUiEvent.SaveWithTags -> handleSaveWithTags()
            is TaggingUiEvent.SaveAsUntagged -> handleSaveAsUntagged()
        }
    }

    private fun initPendingScreenshot() {
        val uri = screenshotUri ?: return
        val now = System.currentTimeMillis()
        _uiState.update {
            it.copy(
                screenshot = Screenshot(
                    id = 0,
                    mediaStoreUri = uri,
                    filePath = "",
                    capturedAt = now,
                    createdAt = now,
                    tags = emptyList()
                )
            )
        }
    }

    private fun loadTagsAndFilterByInput() {
        viewModelScope.launch {
            combine(
                getAllTagsUseCase(),
                _uiState.map { it.inputText }
            ) { allTags, input ->
                val recent = allTags.take(10)
                val filtered = if (input.isBlank()) recent
                else allTags.filter { it.name.contains(input, ignoreCase = true) }
                _uiState.update {
                    it.copy(
                        availableTags = filtered,
                        recentTags = recent
                    )
                }
            }.collect { }
        }
    }

    private fun handleSelectTag(tag: Tag) {
        val state = _uiState.value
        if (state.selectedTags.size >= MAX_TAGS) {
            viewModelScope.launch {
                _errorMessage.emit("태그는 최대 3개까지 선택 가능해요")
            }
            return
        }
        if (tag in state.selectedTags) return
        _uiState.update { it.copy(selectedTags = it.selectedTags + tag) }
    }

    private fun handleCreateNewTag(name: String) {
        val trimmed = name.trim()
        if (trimmed.isBlank()) return
        viewModelScope.launch {
            when (val result = createTagUseCase(trimmed)) {
                is Result.Success -> handleSelectTag(result.data)
                is Result.Error -> _errorMessage.emit(result.exception.message ?: "태그 생성 실패")
            }
        }
    }

    private fun handleSaveWithTags() {
        val state = _uiState.value
        val screenshot = state.screenshot ?: run {
            viewModelScope.launch { _errorMessage.emit("스크린샷 정보가 없습니다") }
            return
        }
        val tagNames = state.selectedTags.map { it.name }
        if (tagNames.size > MAX_TAGS) {
            viewModelScope.launch { _errorMessage.emit("태그는 최대 3개까지 선택 가능해요") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = saveScreenshotUseCase(screenshot.copy(tags = tagNames))) {
                is Result.Success -> _uiState.update {
                    it.copy(isSaving = false, isSaved = true)
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _errorMessage.emit(result.exception.message ?: "저장 실패")
                }
            }
        }
    }

    private fun handleSaveAsUntagged() {
        val screenshot = _uiState.value.screenshot ?: run {
            viewModelScope.launch { _errorMessage.emit("스크린샷 정보가 없습니다") }
            return
        }
        viewModelScope.launch {
            _uiState.update { it.copy(isSaving = true) }
            when (val result = saveUnclassifiedScreenshotUseCase(screenshot)) {
                is Result.Success -> _uiState.update {
                    it.copy(isSaving = false, isSaved = true)
                }
                is Result.Error -> {
                    _uiState.update { it.copy(isSaving = false) }
                    _errorMessage.emit(result.exception.message ?: "저장 실패")
                }
            }
        }
    }
}
