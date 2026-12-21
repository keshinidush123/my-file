package com.example.data

import androidx.compose.ui.graphics.Color
import com.example.ui.theme.CategoryPalette
import java.text.DecimalFormat
import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

enum class FileCategoryId(
    val title: String,
    val detailTitle: String,
    val iconBg: Color,
    val iconTint: Color,
    val isApkBadge: Boolean = false,
) {
    DOWNLOADS(
        title = "Downloads",
        detailTitle = "downloads",
        iconBg = CategoryPalette.DownloadsBg,
        iconTint = CategoryPalette.DownloadsIcon,
    ),
    DOCS(
        title = "Docs",
        detailTitle = "docs",
        iconBg = CategoryPalette.DocsBg,
        iconTint = CategoryPalette.DocsIcon,
    ),
    IMAGES(
        title = "Images",
        detailTitle = "images",
        iconBg = CategoryPalette.ImagesBg,
        iconTint = CategoryPalette.ImagesIcon,
    ),
    AUDIO(
        title = "Audio",
        detailTitle = "audio",
        iconBg = CategoryPalette.AudioBg,
        iconTint = CategoryPalette.AudioIcon,
    ),
    VIDEOS(
        title = "Videos",
        detailTitle = "videos",
        iconBg = CategoryPalette.VideosBg,
        iconTint = CategoryPalette.VideosIcon,
    ),
    INSTALL_FILES(
        title = "Install files",
        detailTitle = "install files",
        iconBg = CategoryPalette.InstallFilesBg,
        iconTint = CategoryPalette.InstallFilesIcon,
        isApkBadge = true,
    ),
}

enum class ThumbKind {
    PHOTO,
    VIDEO,
    DOCUMENT,
    AUDIO,
    ARCHIVE,
    APK,
}

data class FileItem(
    val id: String,
    val name: String,
    val uriString: String,
    val mimeType: String,
    val sizeBytes: Long,
    val lastModifiedMillis: Long,
    val folderPath: String,
    val category: FileCategoryId,
    val kind: ThumbKind,
    val accentBg: Color = Color(0xFF3A4556),
) {
    val sizeLabel: String
        get() = formatFileSize(sizeBytes)

    val dateLabel: String
        get() = formatFileDate(lastModifiedMillis)
}

data class StorageSnapshot(
    val usedPercent: Int,
    val usedBytes: Long,
    val capacityBytes: Long,
    val summaryLabel: String,
    val totalFileCount: Int,
    val largeFilesBytes: Long,
    val duplicateFilesBytes: Long,
    val recycleBinBytes: Long,
    val oldMediaBytes: Long,
    val compressedFilesBytes: Long,
) {
    val largeFilesSize: String get() = formatFileSize(largeFilesBytes)
    val duplicateFilesSize: String get() = formatFileSize(duplicateFilesBytes)
    val recycleBinSize: String get() = formatFileSize(recycleBinBytes)
    val oldMediaSize: String get() = formatFileSize(oldMediaBytes)
    val compressedFilesSize: String get() = formatFileSize(compressedFilesBytes)

    companion object {
        val Empty = StorageSnapshot(
            usedPercent = 0,
            usedBytes = 0L,
            capacityBytes = 0L,
            summaryLabel = "0 B",
            totalFileCount = 0,
            largeFilesBytes = 0L,
            duplicateFilesBytes = 0L,
            recycleBinBytes = 0L,
            oldMediaBytes = 0L,
            compressedFilesBytes = 0L,
        )
    }
}

data class ReviewSheetPayload(
    val title: String,
    val subtitle: String,
    val totalSize: String,
    val rows: List<ReviewRowItem>,
)

data class ReviewRowItem(
    val id: String,
    val title: String,
    val meta: String,
    val sizeLabel: String,
    val uriString: String? = null,
    val mimeType: String = "*/*",
    val isVideo: Boolean = false,
    val badgeBg: Color = Color(0xFF4A90F7),
    val badgeLetter: String = "F",
)

val AllFileCategories: List<FileCategoryId> = listOf(
    FileCategoryId.DOWNLOADS,
    FileCategoryId.DOCS,
    FileCategoryId.IMAGES,
    FileCategoryId.AUDIO,
    FileCategoryId.VIDEOS,
    FileCategoryId.INSTALL_FILES,
)

fun formatFileSize(bytes: Long): String {
    if (bytes <= 0L) return "0 B"
    val kb = 1024.0
    val mb = kb * 1024.0
    val gb = mb * 1024.0
    val df = DecimalFormat("0.##")
    return when {
        bytes >= gb -> "${df.format(bytes / gb)} GB"
        bytes >= mb -> "${df.format(bytes / mb)} MB"
        bytes >= kb -> "${df.format(bytes / kb)} KB"
        else -> "$bytes B"
    }
}

fun formatFileDate(millis: Long): String {
    if (millis <= 0L) return "Unknown date"
    val now = System.currentTimeMillis()
    val diff = now - millis
    val oneHour = 3_600_000L
    val oneDay = 86_400_000L
    return when {
        diff in 0 until oneHour -> "Just now"
        diff in oneHour until oneDay -> "Today"
        diff in oneDay until (2 * oneDay) -> "Yesterday"
        else -> SimpleDateFormat("d MMM", Locale.getDefault()).format(Date(millis))
    }
}

fun buildReviewPayload(
    title: String,
    subtitle: String,
    items: List<FileItem>,
): ReviewSheetPayload {
    val total = items.sumOf { it.sizeBytes }
    return ReviewSheetPayload(
        title = title,
        subtitle = if (items.isEmpty()) subtitle else "${items.size} file${if (items.size == 1) "" else "s"}",
        totalSize = formatFileSize(total),
        rows = items.map { item ->
            ReviewRowItem(
                id = item.id,
                title = item.name,
                meta = "${item.folderPath} • ${item.dateLabel}",
                sizeLabel = item.sizeLabel,
                uriString = item.uriString,
                mimeType = item.mimeType,
                isVideo = item.kind == ThumbKind.VIDEO,
                badgeBg = item.accentBg,
                badgeLetter = when (item.kind) {
                    ThumbKind.APK -> "APK"
                    ThumbKind.ARCHIVE -> "Z"
                    ThumbKind.AUDIO -> "♪"
                    ThumbKind.DOCUMENT -> "D"
                    else -> item.name.take(1).uppercase()
                },
            )
        },
    )
}
