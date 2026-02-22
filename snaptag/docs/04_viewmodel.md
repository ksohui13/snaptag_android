# Step 3 — ViewModel (화면별 상태 관리)

> **전제조건**: Step 2의 UseCase 레이어가 완성된 상태에서 진행합니다.  
> ViewModel은 UI State를 단일 StateFlow로 노출하고, 사용자 이벤트를 처리합니다.

---

## 프롬프트 (AI에게 그대로 붙여넣기)

```
아래 기획을 바탕으로 Android MVVM의 ViewModel 레이어를 작성해줘.
UseCase는 이미 완성되어 있고, Hilt로 주입됩니다.

[앱 개요]
스크린샷 태그 관리 앱 "SnapTag".
화면은 총 4개: 메인(폴더 뷰), 태그 입력, 검색, 설정.

[요구사항]
1. 각 화면별 ViewModel 1개씩 총 4개 작성
2. UI State는 단일 data class로 정의 (UiState sealed class 패턴)
3. StateFlow<UiState>로 UI에 노출
4. 사용자 이벤트는 sealed class UiEvent로 정의 (onEvent 함수 하나로 처리)
5. 에러 메시지는 SharedFlow<String>으로 노출 (스낵바/토스트용)
6. viewModelScope + Coroutines 사용, 라이프사이클 안전하게 처리
7. Hilt @HiltViewModel 사용

[화면별 ViewModel 목록]
- MainViewModel       // 태그 폴더 목록 + 폴더 내 사진 그리드
- TagInputViewModel   // 스크린샷 태그 입력 + 저장
- SearchViewModel     // 태그명 실시간 검색
- SettingsViewModel   // 즐겨찾기 태그, 자동감지 토글, 알림 시간 설정

각 ViewModel의 UiState, UiEvent, 주요 로직을 모두 포함해줘.
```

---

## 예상 파일 구조

```
presentation/
├── main/
│   ├── MainViewModel.kt
│   └── MainUiState.kt
├── taginput/
│   ├── TagInputViewModel.kt
│   └── TagInputUiState.kt
├── search/
│   ├── SearchViewModel.kt
│   └── SearchUiState.kt
└── settings/
    ├── SettingsViewModel.kt
    └── SettingsUiState.kt
```

---

## 화면별 State & Event 설계

### MainViewModel

```kotlin
data class MainUiState(
    val tagFolders: List<TagFolder> = emptyList(), // 태그별 폴더 (태그명 + 사진 수)
    val selectedTag: String? = null,               // null = 전체 보기
    val screenshots: List<Screenshot> = emptyList(),
    val isLoading: Boolean = false
)

sealed class MainUiEvent {
    data class SelectTag(val tagName: String?) : MainUiEvent()
    data class DeleteScreenshot(val screenshot: Screenshot) : MainUiEvent()
}
```

### TagInputViewModel

```kotlin
data class TagInputUiState(
    val screenshot: Screenshot? = null,
    val selectedTags: List<Tag> = emptyList(),       // 최대 3개
    val availableTags: List<Tag> = emptyList(),      // 자동완성 후보
    val inputText: String = "",
    val recentTags: List<Tag> = emptyList(),
    val isSaving: Boolean = false,
    val isSaved: Boolean = false                     // 저장 완료 → 화면 닫기 트리거
)

sealed class TagInputUiEvent {
    data class UpdateInput(val text: String) : TagInputUiEvent()
    data class SelectTag(val tag: Tag) : TagInputUiEvent()
    data class RemoveTag(val tag: Tag) : TagInputUiEvent()
    data class CreateNewTag(val name: String) : TagInputUiEvent()
    object SaveWithTags : TagInputUiEvent()
    object SaveAsUntagged : TagInputUiEvent()
}
```

### SearchViewModel

```kotlin
data class SearchUiState(
    val query: String = "",
    val results: List<Screenshot> = emptyList(),
    val isSearching: Boolean = false,
    val isEmpty: Boolean = false
)

sealed class SearchUiEvent {
    data class UpdateQuery(val query: String) : SearchUiEvent()
    object ClearQuery : SearchUiEvent()
}
```

### SettingsViewModel

```kotlin
data class SettingsUiState(
    val isAutoDetectEnabled: Boolean = true,
    val favoriteTags: List<Tag> = emptyList(),       // 최대 3개
    val notificationDismissSeconds: Int = 30,        // 10 / 30 / 60
    val allTags: List<Tag> = emptyList()
)

sealed class SettingsUiEvent {
    data class ToggleAutoDetect(val enabled: Boolean) : SettingsUiEvent()
    data class SetNotificationDismissTime(val seconds: Int) : SettingsUiEvent()
    data class UpdateFavoriteTag(val tag: Tag, val isFavorite: Boolean) : SettingsUiEvent()
    data class DeleteTag(val tag: Tag) : SettingsUiEvent()
}
```

---

## 핵심 설계 포인트

### 단일 StateFlow 패턴
```kotlin
@HiltViewModel
class TagInputViewModel @Inject constructor(
    private val saveScreenshotWithTagsUseCase: SaveScreenshotWithTagsUseCase,
    private val getAllTagsUseCase: GetAllTagsUseCase,
) : ViewModel() {

    private val _uiState = MutableStateFlow(TagInputUiState())
    val uiState: StateFlow<TagInputUiState> = _uiState.asStateFlow()

    private val _errorMessage = MutableSharedFlow<String>()
    val errorMessage: SharedFlow<String> = _errorMessage.asSharedFlow()

    fun onEvent(event: TagInputUiEvent) {
        when (event) {
            is TagInputUiEvent.SelectTag -> handleSelectTag(event.tag)
            is TagInputUiEvent.SaveWithTags -> handleSave()
            // ...
        }
    }

    private fun handleSelectTag(tag: Tag) {
        if (_uiState.value.selectedTags.size >= 3) {
            viewModelScope.launch {
                _errorMessage.emit("태그는 최대 3개까지 선택 가능해요")
            }
            return
        }
        _uiState.update { it.copy(selectedTags = it.selectedTags + tag) }
    }
}
```

### 검색 디바운싱 (SearchViewModel)
```kotlin
// 입력마다 DB 쿼리하지 않도록 300ms 디바운스 적용
init {
    viewModelScope.launch {
        snapshotFlow { _uiState.value.query }
            .debounce(300)
            .distinctUntilChanged()
            .collectLatest { query ->
                // 검색 실행
            }
    }
}
```

---

## 완료 체크리스트

- [ ] ViewModel 4개 + UiState 4개 작성
- [ ] 각 ViewModel에 `errorMessage: SharedFlow<String>` 노출
- [ ] 태그 3개 초과 선택 시 에러 메시지 처리 확인
- [ ] `SearchViewModel` 디바운스(300ms) 적용 확인
- [ ] Hilt `@HiltViewModel` 어노테이션 누락 없이 빌드 성공
- [ ] `viewModelScope` 외부에서 코루틴 실행 없음 확인

---

## 다음 단계

→ **[Step 4] UI (Compose)** 로 이동
