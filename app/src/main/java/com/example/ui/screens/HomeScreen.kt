package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.expandVertically
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.shrinkVertically
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.Mic
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Smartphone
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.MoreVert
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.zIndex
import com.example.R
import com.example.data.AllFileCategories
import com.example.data.FileCategoryId
import com.example.data.FileItem
import com.example.data.MyFilesUiState
import com.example.ui.components.CategoryTile
import com.example.ui.components.DottedDivider
import com.example.ui.components.ManageStoragePieIcon
import com.example.ui.components.MyFilesDivider
import com.example.ui.components.PillButton
import com.example.ui.components.SectionCard
import com.example.ui.components.SectionLabel
import com.example.ui.components.StorageRow
import com.example.ui.components.StorageShareFolderIcon
import com.example.ui.components.ThumbTile
import com.example.ui.theme.MyFilesThemeDefaults
import com.example.ui.theme.PlusJakartaSansFontFamily

@Composable
fun HomeScreen(
    state: MyFilesUiState,
    loadThumbnail: suspend (String, Boolean) -> ImageBitmap?,
    onCategoryClick: (FileCategoryId) -> Unit,
    onRecentHeaderClick: () -> Unit,
    onFileThumbClick: (FileItem) -> Unit,
    onAllowAccessClick: () -> Unit,
    onInternalStorageClick: () -> Unit,
    onStorageShareClick: () -> Unit,
    onManageStorageClick: () -> Unit,
    onRecycleBinClick: () -> Unit,
    onOverflowToggle: (Boolean) -> Unit,
    onToggleRecentFiles: () -> Unit,
    onOpenSettings: () -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onVoiceSearchClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val snapshot = state.storageSnapshot
    val categoryRows = remember { AllFileCategories.chunked(2) }
    val recentFiles = state.recentFiles

    BackHandler(enabled = state.overflowMenuExpanded || state.searchQuery.isNotBlank()) {
        if (state.overflowMenuExpanded) {
            onOverflowToggle(false)
        } else if (state.searchQuery.isNotBlank()) {
            onSearchQueryChange("")
        }
    }

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.pageBackground)
            .windowInsetsPadding(WindowInsets.statusBars),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp)
                .align(Alignment.TopCenter),
        ) {
            // Top bar: "My Files" on left, overflow menu button on right
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 20.dp, end = 6.dp, top = 8.dp, bottom = 6.dp),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = stringResource(R.string.home_title),
                    color = tokens.textPrimary,
                    fontSize = tokens.homeTitleSize,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.4).sp,
                )

                IconButton(
                    onClick = { onOverflowToggle(!state.overflowMenuExpanded) },
                    modifier = Modifier
                        .size(48.dp)
                        .testTag("home_overflow_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.MoreVert,
                        contentDescription = stringResource(R.string.more_options_description),
                        tint = tokens.textPrimary,
                        modifier = Modifier.size(26.dp),
                    )
                }
            }

            // Content area directly below TopBar so the overflow menu always aligns snugly under the 3 dots
            Box(
                modifier = Modifier
                    .weight(1f)
                    .fillMaxWidth(),
            ) {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxSize()
                        .testTag("home_scroll_list"),
                    contentPadding = PaddingValues(
                        start = 16.dp,
                        end = 16.dp,
                        top = 8.dp,
                        bottom = 112.dp,
                    ),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                ) {
                    // Card 1: Two-column grid of category shortcuts
                    item(key = "categories_card") {
                        SectionCard(modifier = Modifier.animateItem()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 16.dp, vertical = 20.dp),
                                verticalArrangement = Arrangement.spacedBy(20.dp),
                            ) {
                                categoryRows.forEach { pair ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth(),
                                        horizontalArrangement = Arrangement.spacedBy(12.dp),
                                    ) {
                                        pair.forEach { category ->
                                            CategoryTile(
                                                category = category,
                                                onClick = { onCategoryClick(category) },
                                                modifier = Modifier.weight(1f),
                                            )
                                        }
                                        if (pair.size == 1) {
                                            Spacer(modifier = Modifier.weight(1f))
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Card 2: Recent files (empty state with permission CTA until user grants access)
                    if (state.settings.showRecentFiles) {
                        item(key = "recent_card") {
                            SectionCard(modifier = Modifier.animateItem()) {
                                when {
                                    state.isScanning -> {
                                        Row(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 24.dp),
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.Center,
                                        ) {
                                            CircularProgressIndicator(
                                                modifier = Modifier.size(20.dp),
                                                strokeWidth = 2.5.dp,
                                                color = tokens.accent,
                                            )
                                            Spacer(modifier = Modifier.width(12.dp))
                                            Text(
                                                text = stringResource(R.string.empty_scanning),
                                                color = tokens.textSecondary,
                                                fontSize = 14.sp,
                                            )
                                        }
                                    }

                                    recentFiles.isEmpty() -> {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(horizontal = 20.dp, vertical = 18.dp),
                                        ) {
                                            Row(
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Box(
                                                    modifier = Modifier
                                                        .size(44.dp)
                                                        .clip(RoundedCornerShape(14.dp))
                                                        .background(tokens.iconBoxSurface),
                                                    contentAlignment = Alignment.Center,
                                                ) {
                                                    Icon(
                                                        imageVector = Icons.Outlined.FolderOpen,
                                                        contentDescription = null,
                                                        tint = tokens.accent,
                                                        modifier = Modifier.size(22.dp),
                                                    )
                                                }
                                                Spacer(modifier = Modifier.width(14.dp))
                                                Column(modifier = Modifier.weight(1f)) {
                                                    Text(
                                                        text = stringResource(R.string.empty_recent_title),
                                                        color = tokens.textPrimary,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                    )
                                                    Spacer(modifier = Modifier.height(2.dp))
                                                    Text(
                                                        text = stringResource(R.string.empty_recent_subtitle),
                                                        color = tokens.textSecondary,
                                                        fontSize = 13.sp,
                                                        lineHeight = 18.sp,
                                                    )
                                                }
                                            }
                                            Spacer(modifier = Modifier.height(12.dp))
                                            Box(
                                                modifier = Modifier.fillMaxWidth(),
                                                contentAlignment = Alignment.Center,
                                            ) {
                                                PillButton(
                                                    text = stringResource(R.string.pill_allow_access),
                                                    onClick = onAllowAccessClick,
                                                    testTag = "home_allow_access_pill",
                                                )
                                            }
                                        }
                                    }

                                    else -> {
                                        Column(
                                            modifier = Modifier
                                                .fillMaxWidth()
                                                .padding(top = 14.dp, bottom = 18.dp),
                                        ) {
                                            Row(
                                                modifier = Modifier
                                                    .fillMaxWidth()
                                                    .clickable(onClick = onRecentHeaderClick)
                                                    .padding(horizontal = 18.dp, vertical = 6.dp)
                                                    .heightIn(min = 40.dp)
                                                    .testTag("recent_files_header"),
                                                verticalAlignment = Alignment.CenterVertically,
                                            ) {
                                                Row(
                                                    modifier = Modifier.weight(1f),
                                                    verticalAlignment = Alignment.Top,
                                                ) {
                                                    Text(
                                                        text = "${recentFiles.size} recent file${if (recentFiles.size == 1) "" else "s"}",
                                                        color = tokens.textPrimary,
                                                        fontSize = 16.sp,
                                                        fontWeight = FontWeight.Bold,
                                                        maxLines = 1,
                                                        overflow = TextOverflow.Ellipsis,
                                                    )
                                                    Spacer(modifier = Modifier.width(3.dp))
                                                    Box(
                                                        modifier = Modifier
                                                            .padding(top = 2.dp)
                                                            .size(6.dp)
                                                            .clip(CircleShape)
                                                            .background(tokens.orangeDot),
                                                    )
                                                }
                                                Icon(
                                                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                                    contentDescription = null,
                                                    tint = tokens.textSecondary,
                                                    modifier = Modifier.size(22.dp),
                                                )
                                            }
                                            Spacer(modifier = Modifier.height(10.dp))
                                            LazyRow(
                                                contentPadding = PaddingValues(horizontal = 18.dp),
                                                horizontalArrangement = Arrangement.spacedBy(10.dp),
                                            ) {
                                                items(recentFiles, key = { it.id }) { file ->
                                                    ThumbTile(
                                                        item = file,
                                                        loadThumbnail = loadThumbnail,
                                                        onClick = { onFileThumbClick(file) },
                                                    )
                                                }
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }

                    // Section: Storage
                    item(key = "storage_section") {
                        Column(modifier = Modifier.animateItem()) {
                            SectionLabel(text = stringResource(R.string.section_storage))
                            SectionCard {
                                StorageRow(
                                    leading = {
                                        Icon(
                                            imageVector = Icons.Outlined.Smartphone,
                                            contentDescription = stringResource(R.string.storage_internal),
                                            tint = tokens.textPrimary,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    title = stringResource(R.string.storage_internal),
                                    subtitle = if (snapshot.totalFileCount == 0) {
                                        "0% ${stringResource(R.string.used_suffix)}"
                                    } else {
                                        "${snapshot.usedPercent}% ${stringResource(R.string.used_suffix)}"
                                    },
                                    subtitleAccent = true,
                                    trailingSummary = snapshot.summaryLabel,
                                    progress = if (snapshot.totalFileCount == 0) 0f else snapshot.usedPercent / 100f,
                                    onClick = onInternalStorageClick,
                                    testTag = "storage_internal_row",
                                )
                                MyFilesDivider()
                                StorageRow(
                                    leading = {
                                        StorageShareFolderIcon(
                                            tint = tokens.textPrimary,
                                            size = 24.dp,
                                        )
                                    },
                                    title = stringResource(R.string.storage_share),
                                    subtitle = stringResource(R.string.storage_share_subtitle),
                                    onClick = onStorageShareClick,
                                    testTag = "storage_share_row",
                                )
                            }
                        }
                    }

                    // Section: Utilities
                    item(key = "utilities_section") {
                        Column(modifier = Modifier.animateItem()) {
                            SectionLabel(text = stringResource(R.string.section_utilities))
                            SectionCard {
                                StorageRow(
                                    leading = {
                                        ManageStoragePieIcon(
                                            tint = tokens.textPrimary,
                                            size = 23.dp,
                                        )
                                    },
                                    title = stringResource(R.string.utility_manage_storage),
                                    onClick = onManageStorageClick,
                                    testTag = "utility_manage_storage_row",
                                )
                                MyFilesDivider()
                                StorageRow(
                                    leading = {
                                        Icon(
                                            imageVector = Icons.Outlined.Delete,
                                            contentDescription = stringResource(R.string.utility_recycle_bin),
                                            tint = tokens.textPrimary,
                                            modifier = Modifier.size(24.dp),
                                        )
                                    },
                                    title = stringResource(R.string.utility_recycle_bin),
                                    onClick = onRecycleBinClick,
                                    testTag = "utility_recycle_bin_row",
                                )
                            }
                        }
                    }
                }

                // Bottom floating search bar + live results panel
                Column(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth()
                        .navigationBarsPadding()
                        .imePadding()
                        .padding(start = 16.dp, end = 16.dp, bottom = 12.dp)
                        .zIndex(10f),
                    verticalArrangement = Arrangement.spacedBy(10.dp),
                ) {
                    AnimatedVisibility(
                        visible = state.searchQuery.isNotBlank(),
                        enter = fadeIn() + expandVertically(expandFrom = Alignment.Bottom),
                        exit = fadeOut() + shrinkVertically(shrinkTowards = Alignment.Bottom),
                    ) {
                        SearchResultsPanel(
                            query = state.searchQuery,
                            results = state.filteredSearchResults,
                            onFileClick = onFileThumbClick,
                        )
                    }

                    Box(
                        modifier = Modifier.fillMaxWidth(),
                        contentAlignment = Alignment.Center,
                    ) {
                        FloatingSearchBar(
                            query = state.searchQuery,
                            onQueryChange = onSearchQueryChange,
                            onVoiceClick = onVoiceSearchClick,
                            modifier = Modifier.widthIn(max = 310.dp),
                        )
                    }
                }

                // Overflow menu anchored right below the TopBar 3-dot button (never overlaps the button itself)
                if (state.overflowMenuExpanded) {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .zIndex(20f)
                            .clickable(
                                interactionSource = remember { MutableInteractionSource() },
                                indication = null,
                                onClick = { onOverflowToggle(false) },
                            ),
                    )
                    HomeOverflowCard(
                        showRecentFiles = state.settings.showRecentFiles,
                        onToggleRecentFiles = onToggleRecentFiles,
                        onOpenSettings = onOpenSettings,
                        modifier = Modifier
                            .align(Alignment.TopEnd)
                            .padding(top = 4.dp, end = 12.dp)
                            .zIndex(30f),
                    )
                }
            }
        }
    }
}

@Composable
private fun HomeOverflowCard(
    showRecentFiles: Boolean,
    onToggleRecentFiles: () -> Unit,
    onOpenSettings: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = MyFilesThemeDefaults.tokens

    Surface(
        modifier = modifier
            .width(228.dp)
            .clickable(
                interactionSource = remember { MutableInteractionSource() },
                indication = null,
                onClick = {},
            )
            .testTag("home_overflow_menu"),
        shape = RoundedCornerShape(22.dp),
        color = tokens.menuSurface,
        shadowElevation = 12.dp,
        border = BorderStroke(1.dp, tokens.menuBorder),
    ) {
        Column(modifier = Modifier.padding(vertical = 6.dp)) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(onClick = onToggleRecentFiles)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .testTag("menu_toggle_recent_item"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = if (showRecentFiles) {
                        stringResource(R.string.menu_hide_recent)
                    } else {
                        stringResource(R.string.menu_show_recent)
                    },
                    color = tokens.menuText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
            }

            Box(modifier = Modifier.padding(horizontal = 18.dp)) {
                DottedDivider(color = tokens.divider)
            }

            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(min = 52.dp)
                    .clickable(onClick = onOpenSettings)
                    .padding(horizontal = 20.dp, vertical = 14.dp)
                    .testTag("menu_settings_item"),
                contentAlignment = Alignment.CenterStart,
            ) {
                Text(
                    text = stringResource(R.string.menu_settings),
                    color = tokens.menuText,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Medium,
                )
            }
        }
    }
}

@Composable
private fun FloatingSearchBar(
    query: String,
    onQueryChange: (String) -> Unit,
    onVoiceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = MyFilesThemeDefaults.tokens

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .height(56.dp)
            .testTag("floating_search_bar"),
        shape = RoundedCornerShape(28.dp),
        color = tokens.searchBarSurface,
        shadowElevation = tokens.searchBarShadowElevation,
        border = BorderStroke(1.dp, tokens.searchBarBorder),
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(start = 18.dp, end = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Icon(
                imageVector = Icons.Outlined.Search,
                contentDescription = stringResource(R.string.search_icon_description),
                tint = tokens.textSecondary,
                modifier = Modifier.size(22.dp),
            )
            Spacer(modifier = Modifier.width(12.dp))
            Box(
                modifier = Modifier.weight(1f),
                contentAlignment = Alignment.CenterStart,
            ) {
                if (query.isEmpty()) {
                    Text(
                        text = stringResource(R.string.search_placeholder),
                        color = tokens.textSecondary,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                    )
                }
                BasicTextField(
                    value = query,
                    onValueChange = onQueryChange,
                    singleLine = true,
                    cursorBrush = SolidColor(tokens.accent),
                    textStyle = TextStyle(
                        color = tokens.textPrimary,
                        fontFamily = PlusJakartaSansFontFamily,
                        fontSize = 16.sp,
                        fontWeight = FontWeight.Normal,
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("search_text_input"),
                )
            }
            if (query.isNotEmpty()) {
                IconButton(
                    onClick = { onQueryChange("") },
                    modifier = Modifier.testTag("search_clear_button"),
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.close_description),
                        tint = tokens.textSecondary,
                        modifier = Modifier.size(20.dp),
                    )
                }
            } else {
                IconButton(
                    onClick = onVoiceClick,
                    modifier = Modifier.testTag("search_mic_button"),
                ) {
                    Icon(
                        imageVector = Icons.Outlined.Mic,
                        contentDescription = stringResource(R.string.search_voice_description),
                        tint = tokens.textSecondary,
                        modifier = Modifier.size(22.dp),
                    )
                }
            }
        }
    }
}

@Composable
private fun SearchResultsPanel(
    query: String,
    results: List<FileItem>,
    onFileClick: (FileItem) -> Unit,
) {
    val tokens = MyFilesThemeDefaults.tokens
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(max = 260.dp)
            .testTag("search_results_panel"),
        shape = RoundedCornerShape(20.dp),
        color = tokens.cardSurface,
        shadowElevation = tokens.cardShadowElevation,
        border = BorderStroke(1.dp, tokens.cardBorder),
    ) {
        if (results.isEmpty()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = "No files match \"$query\"",
                    color = tokens.textSecondary,
                    fontSize = 14.sp,
                )
            }
        } else {
            Column(modifier = Modifier.padding(vertical = 8.dp)) {
                results.take(4).forEachIndexed { index, item ->
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .clickable(onClick = { onFileClick(item) })
                            .padding(horizontal = 16.dp, vertical = 10.dp)
                            .heightIn(min = 48.dp),
                        verticalAlignment = Alignment.CenterVertically,
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.name,
                                color = tokens.textPrimary,
                                fontSize = 15.sp,
                                fontWeight = FontWeight.Medium,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                            Text(
                                text = "${item.folderPath} • ${item.dateLabel}",
                                color = tokens.textSecondary,
                                fontSize = 13.sp,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis,
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = item.sizeLabel,
                            color = tokens.accent,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.SemiBold,
                        )
                    }
                    if (index < results.take(4).lastIndex) {
                        MyFilesDivider(forceInset16 = true)
                    }
                }
            }
        }
    }
}
