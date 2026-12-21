package com.example.ui.components

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.size
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Description
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.MusicNote
import androidx.compose.material.icons.rounded.SmartDisplay
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.StrokeJoin
import androidx.compose.ui.graphics.drawscope.Fill
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.FileCategoryId

@Composable
fun ManageStoragePieIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Manage storage" },
    ) {
        val stroke = 1.8.dp.toPx()
        val r = (this.size.minDimension - stroke) / 2f
        val center = Offset(this.size.width / 2f, this.size.height / 2f)

        drawCircle(
            color = tint,
            radius = r,
            center = center,
            style = Stroke(width = stroke),
        )
        // Top-right pie wedge lines (matching Samsung My Files reference)
        drawLine(
            color = tint,
            start = center,
            end = Offset(center.x, center.y - r),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = center,
            end = Offset(center.x + r * 0.86f, center.y + r * 0.48f),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
        drawLine(
            color = tint,
            start = center,
            end = Offset(center.x - r * 0.1f, center.y),
            strokeWidth = stroke,
            cap = StrokeCap.Round,
        )
    }
}

@Composable
fun StorageShareFolderIcon(
    tint: Color,
    modifier: Modifier = Modifier,
    size: Dp = 24.dp,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Storage Share" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val stroke = 1.8.dp.toPx()

        val folder = Path().apply {
            moveTo(w * 0.12f, h * 0.24f)
            lineTo(w * 0.42f, h * 0.24f)
            lineTo(w * 0.50f, h * 0.34f)
            lineTo(w * 0.88f, h * 0.34f)
            lineTo(w * 0.88f, h * 0.80f)
            lineTo(w * 0.12f, h * 0.80f)
            close()
        }
        drawPath(folder, color = tint, style = Stroke(width = stroke, join = StrokeJoin.Round))

        // Wireless cast arcs inside bottom-left
        val origin = Offset(w * 0.26f, h * 0.68f)
        drawCircle(color = tint, radius = stroke * 0.65f, center = origin)
        drawArc(
            color = tint,
            startAngle = -90f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(origin.x - w * 0.13f, origin.y - w * 0.13f),
            size = Size(w * 0.26f, w * 0.26f),
            style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round),
        )
        drawArc(
            color = tint,
            startAngle = -90f,
            sweepAngle = 90f,
            useCenter = false,
            topLeft = Offset(origin.x - w * 0.24f, origin.y - w * 0.24f),
            size = Size(w * 0.48f, w * 0.48f),
            style = Stroke(width = stroke * 0.8f, cap = StrokeCap.Round),
        )
    }
}

@Composable
fun CategoryIconGlyph(
    category: FileCategoryId,
    isDark: Boolean = false,
    modifier: Modifier = Modifier,
) {
    val vibrantTint = if (isDark) {
        when (category) {
            FileCategoryId.DOWNLOADS -> Color(0xFF4CD6AC)
            FileCategoryId.DOCS -> Color(0xFFF4A950)
            FileCategoryId.IMAGES -> Color(0xFFFF5E7E)
            FileCategoryId.AUDIO -> Color(0xFFB39DFF)
            FileCategoryId.VIDEOS -> Color(0xFFA26DFF)
            FileCategoryId.INSTALL_FILES -> Color(0xFFB8E946)
        }
    } else {
        category.iconTint
    }

    if (category.isApkBadge) {
        Text(
            text = "APK",
            color = vibrantTint,
            fontSize = 12.sp,
            fontWeight = FontWeight.ExtraBold,
            letterSpacing = 0.sp,
            modifier = modifier,
        )
    } else {
        val icon = when (category) {
            FileCategoryId.DOWNLOADS -> Icons.Rounded.Download
            FileCategoryId.DOCS -> Icons.Rounded.Description
            FileCategoryId.IMAGES -> Icons.Rounded.Image
            FileCategoryId.AUDIO -> Icons.Rounded.MusicNote
            FileCategoryId.VIDEOS -> Icons.Rounded.SmartDisplay
            FileCategoryId.INSTALL_FILES -> Icons.Rounded.Description
        }
        Icon(
            imageVector = icon,
            contentDescription = category.title,
            tint = vibrantTint,
            modifier = modifier.size(22.dp),
        )
    }
}

@Composable
fun CompressedFolderBadge(
    modifier: Modifier = Modifier,
    size: Dp = 36.dp,
) {
    Canvas(
        modifier = modifier
            .size(size)
            .semantics { contentDescription = "Compressed folder" },
    ) {
        val w = this.size.width
        val h = this.size.height
        val folderPath = Path().apply {
            moveTo(w * 0.08f, h * 0.22f)
            lineTo(w * 0.40f, h * 0.22f)
            lineTo(w * 0.48f, h * 0.31f)
            lineTo(w * 0.92f, h * 0.31f)
            lineTo(w * 0.92f, h * 0.80f)
            lineTo(w * 0.08f, h * 0.80f)
            close()
        }
        drawPath(
            path = folderPath,
            color = Color(0xFFFFD400),
            style = Fill,
        )
        drawPath(
            path = folderPath,
            color = Color(0xFFE5B400),
            style = Stroke(width = 1.dp.toPx(), join = StrokeJoin.Round),
        )
        // Zip tab on left side
        for (i in 0..2) {
            val y = h * (0.37f + i * 0.09f)
            drawRoundRect(
                color = Color(0xFFFDFDFD),
                topLeft = Offset(if (i % 2 == 0) w * 0.22f else w * 0.27f, y),
                size = Size(w * 0.065f, h * 0.055f),
                cornerRadius = CornerRadius(1.dp.toPx(), 1.dp.toPx()),
            )
        }
    }
}
