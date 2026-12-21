package com.example.data

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.ui.theme.ThemeMode
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

sealed interface AppScreen {
    data object Home : AppScreen
    data object ManageStorage : AppScreen
    data class CategoryDetail(val category: FileCategoryId) : AppScreen
    data object Settings : AppScreen
}

data class MyFilesSettingsState(
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val showRecentFiles: Boolean = true,
    val showHiddenSystemFiles: Boolean = false,
    val showCloudFilesInCategories: Boolean = true,
    val useInAppViewer: Boolean = true,
    val selectTextFromPdfImages: Boolean = false,
    val customizationServiceOn: Boolean = true,
)

data class MyFilesUiState(
    val backStack: List<AppScreen> = listOf(AppScreen.Home),
    val settings: MyFilesSettingsState = MyFilesSettingsState(),
    val searchQuery: String = "",
    val overflowMenuExpanded: Boolean = false,
    val activeSheet: ReviewSheetPayload? = null,
    val infoSheetTitle: String? = null,
    val infoSheetBody: String? = null,
    val editHomeSheetVisible: Boolean = false,
    val accessSheetVisible: Boolean = false,
    // Real permission-gated storage state (starts completely empty)
    val hasStorageAccess: Boolean = false,
    val isScanning: Boolean = false,
    val allFiles: List<FileItem> = emptyList(),
    val storageSnapshot: StorageSnapshot = StorageSnapshot.Empty,
) {
    val currentScreen: AppScreen
        get() = backStack.lastOrNull() ?: AppScreen.Home

    val recentFiles: List<FileItem>
        get() = allFiles.take(10)

    fun filesForCategory(category: FileCategoryId): List<FileItem> {
        return allFiles.filter { it.category == category }
    }

    val largeFiles: List<FileItem>
        get() = allFiles.filter { it.sizeBytes >= FileStorageRepository.LARGE_FILE_THRESHOLD_BYTES }

    val duplicateFiles: List<FileItem>
        get() = allFiles
            .groupBy { "${it.name.lowercase()}_${it.sizeBytes}" }
            .values
            .filter { it.size > 1 && it.first().sizeBytes > 0L }
            .flatten()

    val compressedFiles: List<FileItem>
        get() = allFiles.filter { it.kind == ThumbKind.ARCHIVE }

    val oldMediaFiles: List<FileItem>
        get() {
            val thirtyDaysAgo = System.currentTimeMillis() - (30L * 86_400_000L)
            return allFiles.filter {
                (it.kind == ThumbKind.PHOTO || it.kind == ThumbKind.VIDEO) &&
                    it.lastModifiedMillis in 1..thirtyDaysAgo
            }
        }

    val filteredSearchResults: List<FileItem>
        get() {
            val q = searchQuery.trim()
            if (q.isEmpty()) return emptyList()
            return allFiles.filter {
                it.name.contains(q, ignoreCase = true) ||
                    it.folderPath.contains(q, ignoreCase = true) ||
                    it.category.title.contains(q, ignoreCase = true)
            }
        }
}

class MyFilesViewModel(application: Application) : AndroidViewModel(application) {

    val repository = FileStorageRepository(application)

    private val sessionPickedUris = mutableListOf<Uri>()

    private val _uiState = MutableStateFlow(MyFilesUiState())
    val uiState: StateFlow<MyFilesUiState> = _uiState.asStateFlow()

    init {
        if (repository.hasAnyPersistedAccess()) {
            refreshStorage()
        }
    }

    fun onFolderAccessGranted(treeUri: Uri?) {
        _uiState.update { it.copy(accessSheetVisible = false) }
        if (treeUri == null) return
        repository.saveTreeUri(treeUri)
        refreshStorage()
    }

    fun onMediaOrFilesPicked(uris: List<Uri>) {
        _uiState.update { it.copy(accessSheetVisible = false) }
        if (uris.isEmpty()) return
        sessionPickedUris.addAll(uris)
        repository.savePickedUris(uris)
        refreshStorage()
    }

    fun refreshStorage() {
        viewModelScope.launch {
            _uiState.update { it.copy(isScanning = true) }
            val (items, snapshot) = repository.scanAllFiles(sessionExtraUris = sessionPickedUris.toList())
            val hasAccess = repository.hasAnyPersistedAccess() || sessionPickedUris.isNotEmpty()
            _uiState.update {
                it.copy(
                    isScanning = false,
                    hasStorageAccess = hasAccess,
                    allFiles = items,
                    storageSnapshot = snapshot,
                )
            }
        }
    }

    fun clearAllStorage() {
        sessionPickedUris.clear()
        repository.clearAllAccess()
        _uiState.update {
            it.copy(
                hasStorageAccess = false,
                isScanning = false,
                allFiles = emptyList(),
                storageSnapshot = StorageSnapshot.Empty,
                searchQuery = "",
                activeSheet = null,
            )
        }
    }

    fun navigateTo(screen: AppScreen) {
        _uiState.update { state ->
            if (state.currentScreen == screen) state
            else state.copy(
                backStack = state.backStack + screen,
                overflowMenuExpanded = false,
            )
        }
    }

    fun navigateBack(): Boolean {
        val current = _uiState.value
        if (current.backStack.size <= 1) return false
        _uiState.update { state ->
            state.copy(
                backStack = state.backStack.dropLast(1),
                overflowMenuExpanded = false,
            )
        }
        return true
    }

    fun setOverflowMenuExpanded(expanded: Boolean) {
        _uiState.update { it.copy(overflowMenuExpanded = expanded) }
    }

    fun toggleRecentFilesVisibility() {
        _uiState.update { state ->
            state.copy(
                settings = state.settings.copy(showRecentFiles = !state.settings.showRecentFiles),
                overflowMenuExpanded = false,
            )
        }
    }

    fun setThemeMode(mode: ThemeMode) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(themeMode = mode))
        }
    }

    fun setShowHiddenSystemFiles(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(showHiddenSystemFiles = enabled))
        }
    }

    fun setShowCloudFilesInCategories(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(showCloudFilesInCategories = enabled))
        }
    }

    fun setUseInAppViewer(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(useInAppViewer = enabled))
        }
    }

    fun setSelectTextFromPdfImages(enabled: Boolean) {
        _uiState.update { state ->
            state.copy(settings = state.settings.copy(selectTextFromPdfImages = enabled))
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun showReviewSheet(payload: ReviewSheetPayload) {
        _uiState.update { it.copy(activeSheet = payload) }
    }

    fun dismissReviewSheet() {
        _uiState.update { it.copy(activeSheet = null) }
    }

    fun showInfoSheet(title: String, body: String) {
        _uiState.update { it.copy(infoSheetTitle = title, infoSheetBody = body) }
    }

    fun dismissInfoSheet() {
        _uiState.update { it.copy(infoSheetTitle = null, infoSheetBody = null) }
    }

    fun setEditHomeSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(editHomeSheetVisible = visible) }
    }

    fun setAccessSheetVisible(visible: Boolean) {
        _uiState.update { it.copy(accessSheetVisible = visible, overflowMenuExpanded = false) }
    }
}
