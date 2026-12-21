package com.example.ui.screens

import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.FolderOpen
import androidx.compose.material.icons.outlined.PhotoLibrary
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.produceState
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.ReviewRowItem
import com.example.data.ReviewSheetPayload
import com.example.ui.components.MyFilesDivider
import com.example.ui.components.PillButton
import com.example.ui.components.ToggleRow
import com.example.ui.theme.MyFilesThemeDefaults

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ReviewFilesBottomSheet(
    payload: ReviewSheetPayload,
    loadThumbnail: suspend (String, Boolean) -> ImageBitmap?,
    onRowClick: (ReviewRowItem) -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = tokens.cardSurface,
        contentColor = tokens.textPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 20.dp)
                .testTag("review_files_sheet"),
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = payload.title,
                    color = tokens.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = payload.totalSize,
                    color = tokens.accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = payload.subtitle,
                color = tokens.textSecondary,
                fontSize = 13.sp,
            )
            Spacer(modifier = Modifier.height(14.dp))

            if (payload.rows.isEmpty()) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 28.dp),
                    contentAlignment = Alignment.Center,
                ) {
                    Text(
                        text = stringResource(R.string.empty_no_files_yet),
                        color = tokens.textSecondary,
                        fontSize = 14.sp,
                        textAlign = TextAlign.Center,
                    )
                }
            } else {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .heightIn(max = 360.dp),
                ) {
                    itemsIndexed(payload.rows, key = { _, r -> r.id }) { index, row ->
                        ReviewSheetListRow(
                            item = row,
                            loadThumbnail = loadThumbnail,
                            onClick = { onRowClick(row) },
                        )
                        if (index < payload.rows.lastIndex) {
                            MyFilesDivider(forceInset16 = true)
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                PillButton(
                    text = stringResource(R.string.action_done),
                    onClick = onDismiss,
                    testTag = "review_sheet_done_button",
                )
            }
        }
    }
}

@Composable
private fun ReviewSheetListRow(
    item: ReviewRowItem,
    loadThumbnail: suspend (String, Boolean) -> ImageBitmap?,
    onClick: () -> Unit,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val isVisual = item.uriString != null && (item.mimeType.startsWith("image/") || item.mimeType.startsWith("video/") || item.isVideo)

    val bitmapState = produceState<ImageBitmap?>(
        initialValue = null,
        key1 = item.uriString,
        key2 = isVisual,
    ) {
        if (isVisual && item.uriString != null) {
            value = loadThumbnail(item.uriString, item.isVideo)
        }
    }

    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(enabled = item.uriString != null, onClick = onClick)
            .padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        val loaded = bitmapState.value
        if (loaded != null) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp)),
                contentAlignment = Alignment.Center,
            ) {
                Image(
                    bitmap = loaded,
                    contentDescription = item.title,
                    contentScale = ContentScale.Crop,
                    modifier = Modifier.size(44.dp),
                )
                if (item.isVideo) {
                    Box(
                        modifier = Modifier
                            .size(18.dp)
                            .clip(CircleShape)
                            .background(Color(0xE6F4F6F8)),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = Color(0xFF101418),
                            modifier = Modifier.size(12.dp),
                        )
                    }
                }
            }
        } else {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(item.badgeBg),
                contentAlignment = Alignment.Center,
            ) {
                Text(
                    text = item.badgeLetter.take(3),
                    color = Color(0xFFF4F6F8),
                    fontSize = if (item.badgeLetter.length > 2) 10.sp else 16.sp,
                    fontWeight = FontWeight.Bold,
                )
            }
        }

        Spacer(modifier = Modifier.width(14.dp))

        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = item.title,
                color = tokens.textPrimary,
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = item.meta,
                color = tokens.textSecondary,
                fontSize = 13.sp,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
        }

        Spacer(modifier = Modifier.width(10.dp))

        Text(
            text = item.sizeLabel,
            color = tokens.textPrimary,
            fontSize = 14.sp,
            fontWeight = FontWeight.SemiBold,
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun GrantAccessBottomSheet(
    hasStorageAccess: Boolean,
    onPickFolder: () -> Unit,
    onPickMedia: () -> Unit,
    onPickDocuments: () -> Unit,
    onClearAll: () -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = tokens.cardSurface,
        contentColor = tokens.textPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 20.dp)
                .testTag("grant_access_sheet"),
        ) {
            Text(
                text = stringResource(R.string.permission_sheet_title),
                color = tokens.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            Text(
                text = stringResource(R.string.permission_sheet_desc),
                color = tokens.textSecondary,
                fontSize = 13.sp,
                lineHeight = 19.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))

            AccessOptionRow(
                icon = Icons.Outlined.FolderOpen,
                title = stringResource(R.string.permission_folder_title),
                subtitle = stringResource(R.string.permission_folder_subtitle),
                onClick = onPickFolder,
                testTag = "grant_folder_access_row",
            )
            MyFilesDivider(forceInset16 = true)
            AccessOptionRow(
                icon = Icons.Outlined.PhotoLibrary,
                title = stringResource(R.string.permission_media_title),
                subtitle = stringResource(R.string.permission_media_subtitle),
                onClick = onPickMedia,
                testTag = "pick_media_access_row",
            )
            MyFilesDivider(forceInset16 = true)
            AccessOptionRow(
                icon = Icons.Outlined.Description,
                title = stringResource(R.string.permission_docs_title),
                subtitle = stringResource(R.string.permission_docs_subtitle),
                onClick = onPickDocuments,
                testTag = "pick_docs_access_row",
            )

            if (hasStorageAccess) {
                Spacer(modifier = Modifier.height(14.dp))
                Box(
                    modifier = Modifier.fillMaxWidth(),
                    contentAlignment = Alignment.Center,
                ) {
                    PillButton(
                        text = stringResource(R.string.action_clear_storage),
                        onClick = {
                            onClearAll()
                            onDismiss()
                        },
                        testTag = "clear_storage_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun AccessOptionRow(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String,
) {
    val tokens = MyFilesThemeDefaults.tokens
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .testTag(testTag),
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
                imageVector = icon,
                contentDescription = title,
                tint = tokens.accent,
                modifier = Modifier.size(22.dp),
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = tokens.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
                color = tokens.textSecondary,
                fontSize = 13.sp,
                lineHeight = 17.sp,
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditHomeBottomSheet(
    showRecentFiles: Boolean,
    onToggleRecentFiles: (Boolean) -> Unit,
    onDismiss: () -> Unit,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = tokens.cardSurface,
        contentColor = tokens.textPrimary,
        shape = RoundedCornerShape(topStart = 24.dp, topEnd = 24.dp),
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 20.dp),
        ) {
            Text(
                text = stringResource(R.string.settings_edit_home),
                color = tokens.textPrimary,
                fontSize = 20.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            Text(
                text = "Choose which sections appear on the Home screen.",
                color = tokens.textSecondary,
                fontSize = 13.sp,
                modifier = Modifier.padding(horizontal = 20.dp, vertical = 4.dp),
            )
            Spacer(modifier = Modifier.height(8.dp))
            ToggleRow(
                title = "Show Recent files list",
                checked = showRecentFiles,
                onCheckedChange = onToggleRecentFiles,
                testTag = "edit_home_recent_toggle",
            )
            Spacer(modifier = Modifier.height(12.dp))
            Box(
                modifier = Modifier.fillMaxWidth(),
                contentAlignment = Alignment.Center,
            ) {
                PillButton(
                    text = stringResource(R.string.action_done),
                    onClick = onDismiss,
                )
            }
        }
    }
}

@Composable
fun SettingsInfoDialog(
    title: String,
    body: String,
    onDismiss: () -> Unit,
) {
    val tokens = MyFilesThemeDefaults.tokens

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = tokens.cardSurface,
        titleContentColor = tokens.textPrimary,
        textContentColor = tokens.textSecondary,
        title = {
            Text(
                text = title,
                fontWeight = FontWeight.Bold,
                fontSize = 18.sp,
            )
        },
        text = {
            Text(
                text = body,
                fontSize = 14.sp,
                lineHeight = 20.sp,
            )
        },
        confirmButton = {
            TextButton(onClick = onDismiss) {
                Text(
                    text = stringResource(R.string.action_done),
                    color = tokens.accent,
                    fontWeight = FontWeight.SemiBold,
                )
            }
        },
    )
}
