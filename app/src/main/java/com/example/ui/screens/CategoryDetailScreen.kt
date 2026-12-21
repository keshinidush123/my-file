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
import androidx.compose.foundation.lazy.itemsIndexed
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FileCategoryId
import com.example.data.FileItem
import com.example.data.formatFileSize
import com.example.ui.components.CategoryIconGlyph
import com.example.ui.components.FrostedBackButton
import com.example.ui.components.MyFilesDivider
import com.example.ui.components.PillButton
import com.example.ui.components.SectionCard
import com.example.ui.components.ThumbTile
import com.example.ui.theme.MyFilesThemeDefaults

@Composable
fun CategoryDetailScreen(
    category: FileCategoryId,
    files: List<FileItem>,
    loadThumbnail: suspend (String, Boolean) -> ImageBitmap?,
    onBack: () -> Unit,
    onAllowAccessClick: () -> Unit,
    onPickMediaClick: () -> Unit,
    onReviewCategoryClick: () -> Unit,
    onFileClick: (FileItem) -> Unit,
    modifier: Modifier = Modifier,
) {
    BackHandler(onBack = onBack)

    val tokens = MyFilesThemeDefaults.tokens
    val totalBytes = files.sumOf { it.sizeBytes }
    val isMediaCategory = category == FileCategoryId.IMAGES || category == FileCategoryId.VIDEOS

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
            // Top bar: frosted circle back chevron, lowercase title, right-aligned real total size
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 8.dp, end = 20.dp, top = 6.dp, bottom = 6.dp),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                FrostedBackButton(
                    onClick = onBack,
                    showCircleBackground = true,
                    testTag = "category_detail_back_button",
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = category.detailTitle,
                    color = tokens.textPrimary,
                    fontSize = 20.sp,
                    fontWeight = FontWeight.Bold,
                    letterSpacing = (-0.3).sp,
                    modifier = Modifier.weight(1f),
                )
                Text(
                    text = formatFileSize(totalBytes),
                    color = tokens.accent,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                )
            }

            LazyColumn(
                modifier = Modifier
                    .fillMaxSize()
                    .testTag("category_detail_list"),
                contentPadding = PaddingValues(start = 16.dp, end = 16.dp, top = 8.dp, bottom = 28.dp),
                verticalArrangement = Arrangement.spacedBy(16.dp),
            ) {
                if (files.isEmpty()) {
                    item(key = "empty_category_card") {
                        SectionCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 24.dp, vertical = 32.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                            ) {
                                val bg = if (tokens.categoryIconUseDarkSurface) {
                                    tokens.darkCategoryCircleBg
                                } else {
                                    category.iconBg
                                }
                                Box(
                                    modifier = Modifier
                                        .size(64.dp)
                                        .clip(CircleShape)
                                        .background(bg),
                                    contentAlignment = Alignment.Center,
                                ) {
                                    CategoryIconGlyph(category = category, isDark = tokens.isDark)
                                }
                                Spacer(modifier = Modifier.height(16.dp))
                                Text(
                                    text = "No ${category.detailTitle} yet",
                                    color = tokens.textPrimary,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.Bold,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(6.dp))
                                Text(
                                    text = "Grant access on your phone to display your ${category.detailTitle} here.",
                                    color = tokens.textSecondary,
                                    fontSize = 14.sp,
                                    lineHeight = 20.sp,
                                    textAlign = TextAlign.Center,
                                )
                                Spacer(modifier = Modifier.height(18.dp))
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(10.dp, Alignment.CenterHorizontally),
                                ) {
                                    if (isMediaCategory) {
                                        PillButton(
                                            text = stringResource(R.string.pill_pick_media),
                                            onClick = onPickMediaClick,
                                            testTag = "category_pick_media_pill",
                                        )
                                    }
                                    PillButton(
                                        text = stringResource(R.string.pill_allow_access),
                                        onClick = onAllowAccessClick,
                                        testTag = "category_allow_access_pill",
                                    )
                                }
                            }
                        }
                    }
                } else {
                    // Card 1: Top 5 thumbnails + Review files pill
                    item(key = "cat_thumbs_card") {
                        SectionCard {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 20.dp, vertical = 18.dp),
                            ) {
                                Row(
                                    modifier = Modifier.fillMaxWidth(),
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                ) {
                                    files.take(5).forEach { file ->
                                        ThumbTile(
                                            item = file,
                                            loadThumbnail = loadThumbnail,
                                            size = 58.dp,
                                            cornerRadius = 12.dp,
                                            onClick = { onFileClick(file) },
                                            modifier = Modifier
                                                .weight(1f)
                                                .aspectRatio(1f),
                                        )
                                    }
                                    repeat((5 - files.size).coerceAtLeast(0)) {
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
                                        onClick = onReviewCategoryClick,
                                        testTag = "review_category_pill",
                                    )
                                }
                            }
                        }
                    }

                    // Card 2: Real files list
                    item(key = "cat_all_files_card") {
                        SectionCard {
                            Column(modifier = Modifier.fillMaxWidth()) {
                                files.forEachIndexed { index, item ->
                                    Row(
                                        modifier = Modifier
                                            .fillMaxWidth()
                                            .clickable { onFileClick(item) }
                                            .padding(horizontal = 20.dp, vertical = 12.dp)
                                            .heightIn(min = 52.dp),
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
                                            Spacer(modifier = Modifier.height(2.dp))
                                            Text(
                                                text = "${item.folderPath} • ${item.dateLabel}",
                                                color = tokens.textSecondary,
                                                fontSize = 13.sp,
                                                maxLines = 1,
                                                overflow = TextOverflow.Ellipsis,
                                            )
                                        }
                                        Spacer(modifier = Modifier.width(12.dp))
                                        Text(
                                            text = item.sizeLabel,
                                            color = tokens.accent,
                                            fontSize = 14.sp,
                                            fontWeight = FontWeight.SemiBold,
                                        )
                                    }
                                    if (index < files.lastIndex) {
                                        MyFilesDivider(forceInset16 = true)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
