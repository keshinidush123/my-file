package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.animateDpAsState
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.R
import com.example.data.FileCategoryId
import com.example.data.FileItem
import com.example.data.ThumbKind
import com.example.ui.theme.MyFilesThemeDefaults

@Composable
fun SectionLabel(
    text: String,
    modifier: Modifier = Modifier,
    topPadding: Dp = 4.dp,
    useSettingsStyle: Boolean = false,
) {
    val tokens = MyFilesThemeDefaults.tokens
    Text(
        text = text,
        color = if (useSettingsStyle) tokens.settingsSectionLabelColor else tokens.sectionLabelColor,
        fontSize = tokens.sectionLabelSize,
        fontWeight = if (useSettingsStyle) FontWeight.SemiBold else FontWeight.Medium,
        letterSpacing = tokens.sectionLabelLetterSpacing,
        modifier = modifier
            .padding(start = 16.dp, top = topPadding, bottom = tokens.sectionLabelBottomGap),
    )
}

@Composable
fun SectionCard(
    modifier: Modifier = Modifier,
    cornerRadius: Dp? = null,
    onClick: (() -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val radius = cornerRadius ?: tokens.homeCardCornerRadius
    val clickModifier = if (onClick != null) Modifier.clickable(onClick = onClick) else Modifier

    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(radius),
        color = tokens.cardSurface,
        shadowElevation = tokens.cardShadowElevation,
        border = BorderStroke(1.dp, tokens.cardBorder),
    ) {
        Column(modifier = clickModifier, content = content)
    }
}

@Composable
fun FrostedBackButton(
    onClick: () -> Unit,
    showCircleBackground: Boolean,
    modifier: Modifier = Modifier,
    testTag: String = "back_button",
) {
    val tokens = MyFilesThemeDefaults.tokens
    Box(
        modifier = modifier
            .size(48.dp)
            .clip(CircleShape)
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .size(40.dp)
                .clip(CircleShape)
                .background(if (showCircleBackground) tokens.navCircleSurface else Color.Transparent),
            contentAlignment = Alignment.Center,
        ) {
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                contentDescription = stringResource(R.string.back_description),
                tint = tokens.textPrimary,
                modifier = Modifier.size(28.dp),
            )
        }
    }
}

@Composable
fun CategoryTile(
    category: FileCategoryId,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val bgColor = if (tokens.categoryIconUseDarkSurface) {
        tokens.darkCategoryCircleBg
    } else {
        category.iconBg
    }

    Row(
        modifier = modifier
            .clip(RoundedCornerShape(16.dp))
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .padding(vertical = 2.dp, horizontal = 2.dp)
            .heightIn(min = 48.dp)
            .testTag("category_tile_${category.name.lowercase()}"),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier
                .size(46.dp)
                .clip(CircleShape)
                .background(bgColor),
            contentAlignment = Alignment.Center,
        ) {
            CategoryIconGlyph(
                category = category,
                isDark = tokens.isDark,
            )
        }
        Spacer(modifier = Modifier.width(12.dp))
        Text(
            text = category.title,
            color = tokens.textPrimary,
            fontSize = 15.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
        )
    }
}

@Composable
fun ThumbTile(
    item: FileItem,
    loadThumbnail: suspend (String, Boolean) -> androidx.compose.ui.graphics.ImageBitmap?,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    size: Dp = 80.dp,
    cornerRadius: Dp = 14.dp,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val scrimBrush = remember(tokens.thumbScrimBottom) {
        Brush.verticalGradient(colors = listOf(Color.Transparent, tokens.thumbScrimBottom))
    }

    val isVisualMedia = item.kind == ThumbKind.PHOTO || item.kind == ThumbKind.VIDEO
    val bitmapState = androidx.compose.runtime.produceState<androidx.compose.ui.graphics.ImageBitmap?>(
        initialValue = null,
        key1 = item.uriString,
        key2 = isVisualMedia,
    ) {
        if (isVisualMedia) {
            value = loadThumbnail(item.uriString, item.kind == ThumbKind.VIDEO)
        }
    }

    Box(
        modifier = modifier
            .size(size)
            .clip(RoundedCornerShape(cornerRadius))
            .background(item.accentBg.copy(alpha = if (bitmapState.value != null) 1f else 0.22f))
            .clickable(onClick = onClick)
            .testTag("thumb_tile_${item.id}"),
    ) {
        val loadedBitmap = bitmapState.value
        if (loadedBitmap != null) {
            Image(
                bitmap = loadedBitmap,
                contentDescription = item.name,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize(),
            )
        } else {
            val glyph = when (item.kind) {
                ThumbKind.APK -> "APK"
                ThumbKind.ARCHIVE -> "ZIP"
                ThumbKind.AUDIO -> "♪"
                ThumbKind.VIDEO -> "MP4"
                ThumbKind.PHOTO -> "IMG"
                ThumbKind.DOCUMENT -> item.name.substringAfterLast('.', "DOC").take(4).uppercase()
            }
            Text(
                text = glyph,
                color = item.accentBg,
                fontSize = if (size < 68.dp) 12.sp else 14.sp,
                fontWeight = FontWeight.Bold,
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(bottom = 12.dp),
            )
        }

        // Bottom dark scrim for legible filename overlay
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(size * 0.42f)
                .align(Alignment.BottomCenter)
                .background(scrimBrush),
        )

        if (item.kind == ThumbKind.VIDEO && loadedBitmap != null) {
            Box(
                modifier = Modifier
                    .size(if (size < 68.dp) 20.dp else 26.dp)
                    .align(Alignment.Center)
                    .clip(CircleShape)
                    .background(Color(0xE0F4F6F8)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PlayArrow,
                    contentDescription = stringResource(R.string.video_play_description),
                    tint = Color(0xFF101418),
                    modifier = Modifier.size(if (size < 68.dp) 13.dp else 16.dp),
                )
            }
        }

        Text(
            text = item.name,
            color = tokens.thumbTextOnScrim,
            fontSize = if (size < 68.dp) 9.sp else 10.sp,
            lineHeight = 11.sp,
            fontWeight = FontWeight.Medium,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier
                .align(Alignment.BottomStart)
                .padding(horizontal = 5.dp, vertical = 4.dp),
        )
    }
}

@Composable
fun PillButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "pill_button",
) {
    val tokens = MyFilesThemeDefaults.tokens

    Box(
        modifier = modifier
            .heightIn(min = 48.dp)
            .clip(RoundedCornerShape(24.dp))
            .clickable(
                role = Role.Button,
                onClick = onClick,
            )
            .testTag(testTag),
        contentAlignment = Alignment.Center,
    ) {
        Box(
            modifier = Modifier
                .height(40.dp)
                .clip(RoundedCornerShape(20.dp))
                .background(tokens.pillFill)
                .padding(horizontal = 24.dp),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = text,
                color = tokens.pillText,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1,
            )
        }
    }
}

@Composable
fun StorageProgressBar(
    progress: Float,
    modifier: Modifier = Modifier,
    height: Dp = 10.dp,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val clamped = progress.coerceIn(0f, 1f)
    val animatedProgress by animateFloatAsState(
        targetValue = clamped,
        animationSpec = tween(durationMillis = 280),
        label = "storage_progress",
    )

    val progressBrush = remember(tokens.progressFillStart, tokens.progressFillEnd) {
        Brush.horizontalGradient(
            colors = listOf(tokens.progressFillStart, tokens.progressFillEnd),
        )
    }

    Box(
        modifier = modifier
            .height(height)
            .clip(RoundedCornerShape(height / 2))
            .background(tokens.progressTrack),
    ) {
        if (animatedProgress > 0f) {
            Box(
                modifier = Modifier
                    .fillMaxWidth(fraction = animatedProgress.coerceAtLeast(0.045f))
                    .height(height)
                    .clip(RoundedCornerShape(height / 2))
                    .background(progressBrush),
            )
        }
    }
}

@Composable
fun StorageRow(
    leading: @Composable () -> Unit,
    title: String,
    subtitle: String? = null,
    subtitleAccent: Boolean = false,
    trailingSummary: String? = null,
    progress: Float? = null,
    progressHeight: Dp = 9.dp,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    testTag: String = "storage_row",
) {
    val tokens = MyFilesThemeDefaults.tokens
    Row(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 14.dp)
            .heightIn(min = 48.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Box(
            modifier = Modifier.size(28.dp),
            contentAlignment = Alignment.Center,
        ) {
            leading()
        }
        Spacer(modifier = Modifier.width(16.dp))

        // Left title + optional subtitle
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = tokens.textPrimary,
                fontSize = 16.sp,
                fontWeight = FontWeight.Medium,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = if (subtitleAccent) tokens.accent else tokens.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                    fontWeight = if (subtitleAccent) FontWeight.Medium else FontWeight.Normal,
                )
            }
        }

        // Right column: GB summary stacked above compact pill progress bar (matching reference screenshots!)
        if (trailingSummary != null || progress != null) {
            Spacer(modifier = Modifier.width(10.dp))
            Column(
                horizontalAlignment = Alignment.End,
                verticalArrangement = Arrangement.Center,
            ) {
                if (trailingSummary != null) {
                    Text(
                        text = trailingSummary,
                        color = tokens.textPrimary,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Medium,
                    )
                }
                if (progress != null) {
                    Spacer(modifier = Modifier.height(6.dp))
                    StorageProgressBar(
                        progress = progress,
                        height = progressHeight,
                        modifier = Modifier.width(92.dp),
                    )
                }
            }
        }
    }
}

@Composable
fun SettingsRow(
    title: String,
    modifier: Modifier = Modifier,
    subtitle: String? = null,
    leading: (@Composable () -> Unit)? = null,
    trailing: (@Composable () -> Unit)? = null,
    isTwoLine: Boolean = false,
    onClick: () -> Unit,
    testTag: String = "settings_row",
) {
    val tokens = MyFilesThemeDefaults.tokens
    val minHeight = if (isTwoLine || subtitle != null) 70.dp else 58.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clickable(onClick = onClick)
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        if (leading != null) {
            Box(
                modifier = Modifier.size(28.dp),
                contentAlignment = Alignment.Center,
            ) {
                leading()
            }
            Spacer(modifier = Modifier.width(18.dp))
        }
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                color = tokens.textPrimary,
                fontSize = 16.sp,
                lineHeight = 22.sp,
                fontWeight = FontWeight.Medium,
            )
            if (subtitle != null) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    color = tokens.textSecondary,
                    fontSize = 13.sp,
                    lineHeight = 17.sp,
                )
            }
        }
        if (trailing != null) {
            Spacer(modifier = Modifier.width(12.dp))
            trailing()
        }
    }
}

@Composable
fun ToggleRow(
    title: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    isTwoLine: Boolean = false,
    testTag: String = "toggle_row",
) {
    val tokens = MyFilesThemeDefaults.tokens
    val minHeight = if (isTwoLine) 72.dp else 58.dp

    Row(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = minHeight)
            .clickable(
                role = Role.Switch,
                onClick = { onCheckedChange(!checked) },
            )
            .padding(horizontal = 20.dp, vertical = 10.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Text(
            text = title,
            color = tokens.textPrimary,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            fontWeight = FontWeight.Medium,
            modifier = Modifier.weight(1f),
        )
        Spacer(modifier = Modifier.width(16.dp))
        CustomToggleSwitch(checked = checked)
    }
}

@Composable
fun CustomToggleSwitch(
    checked: Boolean,
    modifier: Modifier = Modifier,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val trackColor by animateColorAsState(
        targetValue = if (checked) tokens.toggleActiveTrack else tokens.toggleInactiveTrack,
        animationSpec = tween(durationMillis = 150),
        label = "toggle_track_color",
    )
    val knobOffset by animateDpAsState(
        targetValue = if (checked) 22.dp else 2.dp,
        animationSpec = tween(durationMillis = 150),
        label = "toggle_knob_offset",
    )

    Box(
        modifier = modifier
            .size(width = 44.dp, height = 24.dp)
            .clip(RoundedCornerShape(12.dp))
            .background(trackColor)
            .semantics {
                contentDescription = if (checked) "On" else "Off"
            },
        contentAlignment = Alignment.CenterStart,
    ) {
        Box(
            modifier = Modifier
                .offset(x = knobOffset)
                .size(20.dp)
                .clip(CircleShape)
                .background(tokens.toggleKnob),
        )
    }
}

@Composable
fun MyFilesDivider(
    modifier: Modifier = Modifier,
    startInsetLight: Dp = 64.dp,
    forceInset16: Boolean = false,
) {
    val tokens = MyFilesThemeDefaults.tokens
    val startPadding = if (forceInset16 || tokens.dividerInsetFromLeft) 20.dp else startInsetLight
    HorizontalDivider(
        modifier = modifier.padding(start = startPadding, end = if (forceInset16) 20.dp else 16.dp),
        thickness = 1.dp,
        color = tokens.divider,
    )
}

@Composable
fun DottedDivider(
    color: Color,
    modifier: Modifier = Modifier,
) {
    Canvas(
        modifier = modifier
            .fillMaxWidth()
            .height(2.dp),
    ) {
        drawLine(
            color = color,
            start = Offset(0f, size.height / 2f),
            end = Offset(size.width, size.height / 2f),
            strokeWidth = 1.2.dp.toPx(),
            pathEffect = PathEffect.dashPathEffect(floatArrayOf(4f, 6f), 0f),
        )
    }
}
