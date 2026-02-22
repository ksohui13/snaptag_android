# Step 4 — UI (Jetpack Compose, 화면별 구현)

> **전제조건**: Step 3의 ViewModel이 완성된 상태에서 진행합니다.  
> 화면을 한 번에 모두 요청하지 말고, **화면 하나씩** 프롬프트를 나눠서 진행하세요.  
> 아래 프롬프트는 화면별로 독립적으로 사용할 수 있습니다.

---

## 공통 프롬프트 접두사 (매 화면 요청 시 앞에 붙이기)

```
아래 조건을 기반으로 Jetpack Compose UI를 작성해줘.

[공통 조건]
- Compose + Material Design 3
- UiState는 collectAsStateWithLifecycle()로 수집
- 에러 메시지(SharedFlow)는 LaunchedEffect로 수집하여 Snackbar 표시
- 이미지 로딩은 Coil 3 (AsyncImage)
- 불필요한 Recomposition 방지: 람다는 remember { } 또는 stable 참조 사용
- 화면 최상단 컴포저블은 Screen suffix, 내부 UI는 Content suffix로 분리
- Preview 어노테이션 포함
```

---

## [4-1] 메인 화면 — 태그 폴더 뷰

### 프롬프트

```
[화면 설명]
태그별 폴더 카드를 LazyVerticalGrid(2열)로 표시하는 메인 화면.
상단에 태그 필터 탭(전체 / 미분류 / 즐겨찾기 / 각 태그명).
폴더 카드 탭 → 폴더 내 그리드 화면으로 이동.

[컴포넌트 목록]
- MainScreen(navController, viewModel)
- TagFilterTabRow(tags, selectedTag, onTagSelected)
- TagFolderGrid(folders, onFolderClick)
- TagFolderCard(folder: TagFolder, onClick)

[MainViewModel UiState]
data class MainUiState(
    val tagFolders: List<TagFolder>,
    val selectedTag: String?,
    val screenshots: List<Screenshot>,
    val isLoading: Boolean
)

[네비게이션]
폴더 카드 클릭 시 → "folder/{tagName}" 라우트로 이동
```

---

## [4-2] 태그 입력 화면

### 프롬프트

```
[화면 설명]
스크린샷 감지 후 진입하는 태그 입력 화면.
상단 스크린샷 이미지, 하단 태그 입력창 + 자동완성 + 최근 태그 칩.

[컴포넌트 목록]
- TagInputScreen(navController, screenshotUri, viewModel)
- ScreenshotPreview(uri: String)              // Coil AsyncImage
- TagInputField(inputText, onTextChange, onTagCreate)
- TagAutoCompleteList(tags, onTagSelect)
- RecentTagChips(tags, selectedTags, onToggle)
- SelectedTagChips(tags, onRemove)            // 선택된 태그 (최대 3개, X버튼)
- SaveButtonRow(onSave, onSaveUntagged)

[태그 3개 초과 시]
입력창 비활성화 + Snackbar("태그는 최대 3개까지 선택 가능해요")

[저장 완료 시]
isSaved == true → navController.popBackStack()

[TagInputViewModel UiState]
(Step 3 파일 참고)
```

---

## [4-3] 검색 화면

### 프롬프트

```
[화면 설명]
태그명 키워드 실시간 검색 화면.
검색창 입력 → 즉시 결과 필터링(ViewModel에서 300ms 디바운스).

[컴포넌트 목록]
- SearchScreen(navController, viewModel)
- SearchBar(query, onQueryChange, onClear)
- SearchResultGrid(screenshots, onScreenshotClick)
- EmptySearchResult()                        // 결과 없을 때

[SearchViewModel UiState]
data class SearchUiState(
    val query: String,
    val results: List<Screenshot>,
    val isSearching: Boolean,
    val isEmpty: Boolean
)
```

---

## [4-4] 설정 화면

### 프롬프트

```
[화면 설명]
자동감지 토글, 즐겨찾기 태그 설정, 알림 dismiss 시간 선택, 태그 관리.

[컴포넌트 목록]
- SettingsScreen(navController, viewModel)
- SettingsSectionHeader(title)
- AutoDetectToggleItem(enabled, onToggle)
- NotificationTimePicker(selected, options, onSelect)  // 10/30/60초 SegmentedButton
- FavoriteTagSelector(allTags, favoriteTags, onToggle) // 최대 3개 선택
- TagManagementList(tags, onDelete, onColorChange)

[SettingsViewModel UiState]
(Step 3 파일 참고)
```

---

## 네비게이션 설계

```kotlin
// NavGraph 전체 구조 예시
@Composable
fun SnapTagNavGraph(navController: NavHostController) {
    NavHost(navController, startDestination = "main") {
        composable("main") { MainScreen(navController) }
        composable(
            "folder/{tagName}",
            arguments = listOf(navArgument("tagName") { type = NavType.StringType })
        ) { backStackEntry ->
            FolderDetailScreen(
                tagName = backStackEntry.arguments?.getString("tagName") ?: "",
                navController = navController
            )
        }
        composable(
            "tag_input?uri={uri}",
            arguments = listOf(navArgument("uri") { nullable = true })
        ) { TagInputScreen(navController) }
        composable("search") { SearchScreen(navController) }
        composable("settings") { SettingsScreen(navController) }
    }
}
```

---

## 공통 컴포넌트 (재사용)

```
presentation/
└── component/
    ├── SnapTagTopBar.kt          // 공통 상단 앱바
    ├── ScreenshotGridItem.kt     // 그리드 이미지 아이템
    ├── TagChip.kt                // 태그 칩 (색상, 선택 상태)
    ├── LoadingOverlay.kt         // 로딩 스피너
    └── ErrorSnackbarHost.kt      // 에러 메시지 스낵바 호스트
```

---

## 완료 체크리스트

- [ ] 화면 4개 + 컴포넌트 파일 작성 완료
- [ ] 각 Screen에서 `collectAsStateWithLifecycle()` 사용 확인
- [ ] 에러 메시지 SharedFlow → LaunchedEffect → Snackbar 연결 확인
- [ ] 태그 3개 초과 UX 동작 확인
- [ ] Preview 어노테이션 전체 화면 포함
- [ ] 불필요한 람다 재생성 없음 확인 (remember 활용)
- [ ] 다크 모드 Preview 포함

---

## 다음 단계

→ **[Step 5] Service & 알림** 으로 이동
