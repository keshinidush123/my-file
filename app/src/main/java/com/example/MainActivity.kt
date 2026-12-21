package com.example

import android.content.Intent
import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInHorizontally
import androidx.compose.animation.slideOutHorizontally
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Snackbar
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.core.net.toUri
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppScreen
import com.example.data.MyFilesViewModel
import com.example.data.buildReviewPayload
import com.example.ui.screens.CategoryDetailScreen
import com.example.ui.screens.EditHomeBottomSheet
import com.example.ui.screens.GrantAccessBottomSheet
import com.example.ui.screens.HomeScreen
import com.example.ui.screens.ManageStorageScreen
import com.example.ui.screens.ReviewFilesBottomSheet
import com.example.ui.screens.SettingsInfoDialog
import com.example.ui.screens.SettingsScreen
import com.example.ui.theme.MyFilesTheme
import com.example.ui.theme.MyFilesThemeDefaults
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.launch

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            val viewModel: MyFilesViewModel = viewModel()
            val themeModeFlow = remember(viewModel) {
                viewModel.uiState.map { it.settings.themeMode }.distinctUntilChanged()
            }
            val themeMode by themeModeFlow.collectAsStateWithLifecycle(
                initialValue = viewModel.uiState.value.settings.themeMode,
            )

            MyFilesTheme(themeMode = themeMode) {
                MyFilesApp(viewModel = viewModel)
            }
        }
    }
}

@Composable
private fun MyFilesApp(viewModel: MyFilesViewModel) {
    val state by viewModel.uiState.collectAsStateWithLifecycle()
    val tokens = MyFilesThemeDefaults.tokens
    val context = LocalContext.current
    val snackbarHostState = remember { SnackbarHostState() }
    val scope = rememberCoroutineScope()

    val noDevicesMessage = stringResource(R.string.storage_share_snackbar)
    val cannotOpenMessage = stringResource(R.string.cannot_open_file)
    val clearedMessage = stringResource(R.string.storage_cleared_message)

    fun showMessage(text: String) {
        scope.launch {
            snackbarHostState.currentSnackbarData?.dismiss()
            snackbarHostState.showSnackbar(text)
        }
    }

    fun openFileUri(uriString: String, mimeType: String) {
        try {
            val intent = Intent(Intent.ACTION_VIEW).apply {
                setDataAndType(uriString.toUri(), mimeType.ifBlank { "*/*" })
                addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
            }
            context.startActivity(intent)
        } catch (_: Exception) {
            showMessage(cannotOpenMessage)
        }
    }

    // Zero-permission Android system launchers (Google Play Policy compliant)
    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree(),
    ) { treeUri ->
        viewModel.onFolderAccessGranted(treeUri)
    }

    val mediaPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickMultipleVisualMedia(maxItems = 50),
    ) { uris ->
        viewModel.onMediaOrFilesPicked(uris)
    }

    val documentPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenMultipleDocuments(),
    ) { uris ->
        viewModel.onMediaOrFilesPicked(uris)
    }

    val loadThumbnail: suspend (String, Boolean) -> androidx.compose.ui.graphics.ImageBitmap? = remember(viewModel) {
        { uriStr, isVideo -> viewModel.repository.loadThumbnail(uriStr, isVideo) }
    }

    Box(modifier = Modifier.fillMaxSize()) {
        AnimatedContent(
            targetState = state.currentScreen,
            transitionSpec = {
                val isForward = targetState != AppScreen.Home && initialState == AppScreen.Home
                if (isForward) {
                    (slideInHorizontally(tween(200)) { it / 4 } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(200)) { -it / 8 } + fadeOut(tween(180)))
                } else {
                    (slideInHorizontally(tween(200)) { -it / 8 } + fadeIn(tween(200))) togetherWith
                        (slideOutHorizontally(tween(200)) { it / 4 } + fadeOut(tween(180)))
                }
            },
            label = "app_screen_transition",
        ) { screen ->
            when (screen) {
                AppScreen.Home -> HomeScreen(
                    state = state,
                    loadThumbnail = loadThumbnail,
                    onCategoryClick = { category ->
                        viewModel.navigateTo(AppScreen.CategoryDetail(category))
                    },
                    onRecentHeaderClick = {
                        viewModel.showReviewSheet(
                            buildReviewPayload(
                                title = "Recent files",
                                subtitle = "No recent files yet.",
                                items = state.recentFiles,
                            ),
                        )
                    },
                    onFileThumbClick = { item ->
                        openFileUri(item.uriString, item.mimeType)
                    },
                    onAllowAccessClick = {
                        viewModel.setAccessSheetVisible(true)
                    },
                    onInternalStorageClick = {
                        viewModel.navigateTo(AppScreen.ManageStorage)
                    },
                    onStorageShareClick = {
                        showMessage(noDevicesMessage)
                    },
                    onManageStorageClick = {
                        viewModel.navigateTo(AppScreen.ManageStorage)
                    },
                    onRecycleBinClick = {
                        viewModel.showReviewSheet(
                            buildReviewPayload(
                                title = "Recycle bin",
                                subtitle = "Recycle bin is empty.",
                                items = emptyList(),
                            ),
                        )
                    },
                    onOverflowToggle = { expanded ->
                        viewModel.setOverflowMenuExpanded(expanded)
                    },
                    onToggleRecentFiles = {
                        viewModel.toggleRecentFilesVisibility()
                    },
                    onOpenSettings = {
                        viewModel.navigateTo(AppScreen.Settings)
                    },
                    onSearchQueryChange = { query ->
                        viewModel.updateSearchQuery(query)
                    },
                    onVoiceSearchClick = {
                        showMessage("Voice search requires microphone permission")
                    },
                )

                AppScreen.ManageStorage -> ManageStorageScreen(
                    state = state,
                    loadThumbnail = loadThumbnail,
                    onBack = { viewModel.navigateBack() },
                    onAllowAccessClick = { viewModel.setAccessSheetVisible(true) },
                    onClearStorageClick = {
                        viewModel.clearAllStorage()
                        showMessage(clearedMessage)
                    },
                    onLargeFilesClick = {
                        viewModel.showReviewSheet(
                            buildReviewPayload(
                                title = "Large files",
                                subtitle = "No large files (10 MB+) found.",
                                items = state.largeFiles,
                            ),
                        )
                    },
                    onDuplicateFilesClick = {
                        viewModel.showReviewSheet(
                            buildReviewPayload(
                                title = "Duplicate files",
                                subtitle = "No duplicate files found.",
                                items = state.duplicateFiles,
                            ),
                        )
                    },
                    onRecycleBinClick = {
                        viewModel.showReviewSheet(
                            buildReviewPayload(
                                title = "Recycle bin",
                                subtitle = "Recycle bin is empty.",
                                items = emptyList(),
                            ),
                        )
                    },
                    onReviewOldMediaClick = {
                        viewModel.showReviewSheet(
                            buildReviewPayload(
                                title = "Old media files",
                                subtitle = "No old media files found.",
                                items = state.oldMediaFiles,
                            ),
                        )
                    },
                    onReviewCompressedClick = {
                        viewModel.showReviewSheet(
                            buildReviewPayload(
                                title = "Compressed files",
                                subtitle = "No compressed files found.",
                                items = state.compressedFiles,
                            ),
                        )
                    },
                    onThumbClick = { item ->
                        openFileUri(item.uriString, item.mimeType)
                    },
                )

                is AppScreen.CategoryDetail -> {
                    val category = screen.category
                    val categoryFiles = state.filesForCategory(category)
                    CategoryDetailScreen(
                        category = category,
                        files = categoryFiles,
                        loadThumbnail = loadThumbnail,
                        onBack = { viewModel.navigateBack() },
                        onAllowAccessClick = { viewModel.setAccessSheetVisible(true) },
                        onPickMediaClick = {
                            val type = when (category) {
                                com.example.data.FileCategoryId.IMAGES -> ActivityResultContracts.PickVisualMedia.ImageOnly
                                com.example.data.FileCategoryId.VIDEOS -> ActivityResultContracts.PickVisualMedia.VideoOnly
                                else -> ActivityResultContracts.PickVisualMedia.ImageAndVideo
                            }
                            mediaPickerLauncher.launch(PickVisualMediaRequest(type))
                        },
                        onReviewCategoryClick = {
                            viewModel.showReviewSheet(
                                buildReviewPayload(
                                    title = category.title,
                                    subtitle = "No ${category.detailTitle} found.",
                                    items = categoryFiles,
                                ),
                            )
                        },
                        onFileClick = { item ->
                            openFileUri(item.uriString, item.mimeType)
                        },
                    )
                }

                AppScreen.Settings -> SettingsScreen(
                    settings = state.settings,
                    hasStorageAccess = state.hasStorageAccess,
                    onBack = { viewModel.navigateBack() },
                    onPermissionsClick = { viewModel.setAccessSheetVisible(true) },
                    onClearStorageClick = {
                        viewModel.clearAllStorage()
                        showMessage(clearedMessage)
                    },
                    onPlainRowClick = { title, body ->
                        viewModel.showInfoSheet(title, body)
                    },
                    onEditHomeClick = {
                        viewModel.setEditHomeSheetVisible(true)
                    },
                    onShowHiddenChange = { viewModel.setShowHiddenSystemFiles(it) },
                    onShowCloudChange = { viewModel.setShowCloudFilesInCategories(it) },
                    onInAppViewerChange = { viewModel.setUseInAppViewer(it) },
                    onSelectPdfTextChange = { viewModel.setSelectTextFromPdfImages(it) },
                    onThemeModeChange = { viewModel.setThemeMode(it) },
                )
            }
        }

        SnackbarHost(
            hostState = snackbarHostState,
            modifier = Modifier
                .align(Alignment.BottomCenter)
                .navigationBarsPadding()
                .padding(
                    start = 16.dp,
                    end = 16.dp,
                    bottom = if (state.currentScreen == AppScreen.Home) 80.dp else 16.dp,
                ),
        ) { data ->
            Snackbar(
                snackbarData = data,
                containerColor = tokens.menuSurface,
                contentColor = tokens.menuText,
                shape = RoundedCornerShape(14.dp),
            )
        }
    }

    // Active sheets & dialogs
    state.activeSheet?.let { payload ->
        ReviewFilesBottomSheet(
            payload = payload,
            loadThumbnail = loadThumbnail,
            onRowClick = { row ->
                row.uriString?.let { openFileUri(it, row.mimeType) }
            },
            onDismiss = { viewModel.dismissReviewSheet() },
        )
    }

    if (state.accessSheetVisible) {
        GrantAccessBottomSheet(
            hasStorageAccess = state.hasStorageAccess,
            onPickFolder = {
                viewModel.setAccessSheetVisible(false)
                folderPickerLauncher.launch(null)
            },
            onPickMedia = {
                viewModel.setAccessSheetVisible(false)
                mediaPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageAndVideo),
                )
            },
            onPickDocuments = {
                viewModel.setAccessSheetVisible(false)
                documentPickerLauncher.launch(arrayOf("*/*"))
            },
            onClearAll = {
                viewModel.clearAllStorage()
                showMessage(clearedMessage)
            },
            onDismiss = { viewModel.setAccessSheetVisible(false) },
        )
    }

    if (state.editHomeSheetVisible) {
        EditHomeBottomSheet(
            showRecentFiles = state.settings.showRecentFiles,
            onToggleRecentFiles = { checked ->
                if (checked != state.settings.showRecentFiles) {
                    viewModel.toggleRecentFilesVisibility()
                }
            },
            onDismiss = { viewModel.setEditHomeSheetVisible(false) },
        )
    }

    val infoTitle = state.infoSheetTitle
    val infoBody = state.infoSheetBody
    if (infoTitle != null && infoBody != null) {
        SettingsInfoDialog(
            title = infoTitle,
            body = infoBody,
            onDismiss = { viewModel.dismissInfoSheet() },
        )
    }
}
