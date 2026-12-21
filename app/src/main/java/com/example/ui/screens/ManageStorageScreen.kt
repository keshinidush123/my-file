package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.FileCopy
import androidx.compose.material.icons.outlined.UploadFile
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FileItem
import com.example.data.MyFilesUiState
import com.example.ui.components.CompressedFolderBadge
import com.example.ui.components.FrostedBackButton
import com.example.ui.components.MyFilesDivider
import com.example.ui.components.PillButton
import com.example.ui.components.SectionCard
import com.example.ui.components.StorageProgressBar
import com.example.ui.components.ThumbTile
import com.example.ui.theme.MyFilesThemeDefaults

@Composable
fun ManageStorageScreen(
    state: MyFilesUiState,
    loadThumbnail: suspend (String, Boolean) -> ImageBitmap?,
    onBack: () -> Unit,
    onAllowAccessClick: () -> Unit,
    onClearStorageClick: () -> Unit,
    onLargeFilesClick: () -> Unit,
    onDuplicateFilesClick: () -> Unit,
    onRecycleBinClick: () -> Unit,
    onReviewOldMediaClick: () -> Unit,
    onReviewCompressedClick: () -> Unit,
    onThumbClick: (FileItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val tokens = MyFilesThemeDefaults.tokens
    val snapshot = state.storageSnapshot
    val oldMedia = state.oldMediaFiles
    val compressed = state.compressedFiles

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(tokens.pageBackground)
            .windowInsetsPadding(WindowInsets.statusBars)
            .navigationBarsPadding(),
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 600.dp),
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(horizontal = 6.dp, vertical = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FrostedBackButton(
                    onClick = onBack,
                    showCircleBackground = false,
                    testTag = "manage_storage_back_button",
                )
                Spacer(modifier = Modifier.width(2.dp))
                Text(
                    text = stringResource(R.string.utility_manage_storage),
                    color = tokens.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("manage_storage_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                // Card 1: Internal storage breakdown (real scanned metrics, 0 B when empty)
                item(key = "internal_breakdown_card") {
                    SectionCard {
                        Column(modifier = Modifier.fillMaxWidth()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .clickable(onClick = onAllowAccessClick)
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.CenterVertically,
                                ) {
                                    Text(
                                        text = stringResource(R.string.storage_internal),
                                        color = tokens.textPrimary,
                                        fontSize = 17.sp,
                                        fontWeight = FontWeight.SemiBold,
                                    )
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                                        contentDescription = null,
                                        tint = tokens.textSecondary,
                                        modifier = Modifier.size(22.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(10.dp))
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.SpaceBetween,
                                    verticalAlignment = Alignment.Bottom,
                                ) {
                                    Row(verticalAlignment = Alignment.Bottom) {
                                        Text(
                                            text = "${snapshot.usedPercent}%",
                                            color = tokens.textPrimary,
                                            fontSize = 34.sp,
                                            lineHeight = 36.sp,
                                            fontWeight = FontWeight.Bold,
                                            letterSpacing = (-0.8).sp,
                                        )
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text(
                                            text = stringResource(R.string.used_suffix),
                                            color = tokens.textSecondary,
                                            fontSize = 15.sp,
                                            fontWeight = FontWeight.Medium,
                                            modifier = Modifier.padding(bottom = 4.dp),
                                        )
                                    }
                                    Text(
                                        text = snapshot.summaryLabel,
                                        color = tokens.textPrimary,
                                        fontSize = 14.sp,
                                        fontWeight = FontWeight.Medium,
                                        modifier = Modifier.padding(bottom = 5.dp),
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                                StorageProgressBar(
                                    progress = if (snapshot.totalFileCount == 0) 0f else snapshot.usedPercent / 100f,
                                    height = 14.dp,
                                    modifier = Modifier.fillMaxWidth(),
                                )
                            }

                            MyFilesDivider(forceInset16 = true)

                            BreakdownMetricRow(
                                icon = Icons.Outlined.UploadFile,
                                label = stringResource(R.string.manage_large_files),
                                value = snapshot.largeFilesSize,
                                onClick = onLargeFilesClick,
                                testTag = "manage_large_files_row",
                            )
                            MyFilesDivider(startInsetLight = 58.dp)
                            BreakdownMetricRow(
                                icon = Icons.Outlined.FileCopy,
                                label = stringResource(R.string.manage_duplicate_files),
                                value = snapshot.duplicateFilesSize,
                                onClick = onDuplicateFilesClick,
                                testTag = "manage_duplicate_files_row",
                            )
                            MyFilesDivider(startInsetLight = 58.dp)
                            BreakdownMetricRow(
                                icon = Icons.Outlined.Delete,
                                label = stringResource(R.string.utility_recycle_bin),
                                value = snapshot.recycleBinSize,
                                onClick = onRecycleBinClick,
                                testTag = "manage_recycle_bin_row",
                            )
                        }
                    }
                }

                // Card 2: Old media files
                item(key = "old_media_card") {
                    SectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.manage_old_media),
                                    color = tokens.textPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = snapshot.oldMediaSize,
                                    color = tokens.accent,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.height(12.dp))
                            if (oldMedia.isEmpty()) {
                                Text(
                                    text = stringResource(R.string.empty_old_media),
                                    color = tokens.textSecondary,
                                    fontSize = 14.sp,
                                )
                            } else {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    oldMedia.take(5).forEach { file ->
                                        ThumbTile(
                                            item = file,
                                            loadThumbnail = loadThumbnail,
                                            size = 58.dp,
                                            cornerRadius = 12.dp,
                                            onClick = { onThumbClick(file) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f),
                                        )
                                    }
                                    repeat((5 - oldMedia.size).coerceAtLeast(0)) {
                                        Spacer(modifier = Modifier.weight(1f))
                                    }
                                }
                                Spacer(modifier = Modifier.height(14.dp))
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    PillButton(
                                        text = stringResource(R.string.pill_review_files),
                                        onClick = onReviewOldMediaClick,
                                        testTag = "review_old_media_pill",
                                    )
                                }
                            }
                        }
                    }
                }

                // Card 3: Compressed files
                item(key = "compressed_files_card") {
                    SectionCard {
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 20.dp, vertical = 18.dp),
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Text(
                                    text = stringResource(R.string.manage_compressed_files),
                                    color = tokens.textPrimary,
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.SemiBold,
                                )
                                Text(
                                    text = snapshot.compressedFilesSize,
                                    color = tokens.accent,
                                    fontSize = 15.sp,
                                    fontWeight = FontWeight.Bold,
                                )
                            }
                            Spacer(modifier = Modifier.height(14.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically,
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(56.dp)
                                        .clip(RoundedCornerShape(14.dp))
                                        .background(tokens.iconBoxSurface),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CompressedFolderBadge(size = 36.dp)
                                }
                                Spacer(modifier = Modifier.width(14.dp))
                                Text(
                                    text = if (compressed.isEmpty()) {
                                        stringResource(R.string.manage_compressed_empty)
                                    } else {
                                        "Found ${compressed.size} compressed file${if (compressed.size == 1) "" else "s"}."
                                    },
                                    color = tokens.textPrimary.copy(alpha = 0.85f),
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    modifier = Modifier.weight(1f),
                                )
                            }
                            if (compressed.isNotEmpty()) {
                                Spacer(modifier = Modifier.height(14.dp))
                                Box(
                                    modifier = Modifier.fillMaxWidth(),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    PillButton(
                                        text = stringResource(R.string.pill_review_files),
                                        onClick = onReviewCompressedClick,
                                        testTag = "review_compressed_pill",
                                    )
                                }
                            }
                        }
                    }
                }

                // Action pill: Allow access OR Clear storage
                item(key = "storage_action_pill") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp),
                        horizontalArrangement = Arrangement.spacedBy(12.dp, Alignment.CenterHorizontally),
                    ) {
                        PillButton(
                            text = stringResource(R.string.pill_allow_access),
                            onClick = onAllowAccessClick,
                            testTag = "manage_allow_access_pill",
                        )
                        if (state.hasStorageAccess) {
                            PillButton(
                                text = stringResource(R.string.action_clear_storage),
                                onClick = onClearStorageClick,
                                testTag = "manage_clear_storage_pill",
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun BreakdownMetricRow(
    icon: ImageVector,
    label: String,
    value: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val tokens = MyFilesThemeDefaults.tokens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .heightIn(min = 54.dp)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 12.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = tokens.textPrimary.copy(alpha = 0.82f),
            modifier = Modifier.size(22.dp),
        )
        Spacer(modifier = Modifier.width(16.dp))
        Text(
            text = label,
            color = tokens.textPrimary,
            fontSize = 16.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Text(
            text = value,
            color = tokens.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Bold,
        )
    }
}
