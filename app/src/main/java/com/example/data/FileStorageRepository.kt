package com.example.data

import android.content.Context
import android.content.Intent
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.os.Environment
import android.os.StatFs
import android.provider.DocumentsContract
import android.provider.OpenableColumns
import android.util.LruCache
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.ImageBitmap
import androidx.compose.ui.graphics.asImageBitmap
import androidx.core.net.toUri
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

/**
 * Pure Android SDK file repository using zero-permission SAF (OpenDocumentTree /
 * OpenMultipleDocuments) and Android Photo Picker (PickMultipleVisualMedia).
 * All I/O and thumbnail decoding execute on Dispatchers.IO.
 */
class FileStorageRepository(context: Context) {

    private val appContext = context.applicationContext
    private val prefs = appContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val thumbnailCache = object : LruCache<String, ImageBitmap>(60) {}

    fun getGrantedTreeUris(): List<String> {
        val raw = prefs.getStringSet(KEY_TREE_URIS, emptySet()).orEmpty()
        return raw.filter { uriStr ->
            appContext.contentResolver.persistedUriPermissions.any {
                it.uri.toString() == uriStr && it.isReadPermission
            }
        }
    }

    fun getPickedFileUris(): List<String> {
        return prefs.getStringSet(KEY_PICKED_URIS, emptySet()).orEmpty().toList()
    }

    fun saveTreeUri(uri: Uri) {
        try {
            appContext.contentResolver.takePersistableUriPermission(
                uri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION,
            )
        } catch (_: SecurityException) {
            // Provider refused persistable grant; skip storing permanently.
            return
        }
        val current = prefs.getStringSet(KEY_TREE_URIS, emptySet()).orEmpty().toMutableSet()
        current.add(uri.toString())
        prefs.edit().putStringSet(KEY_TREE_URIS, current).apply()
    }

    fun savePickedUris(uris: List<Uri>) {
        if (uris.isEmpty()) return
        val current = prefs.getStringSet(KEY_PICKED_URIS, emptySet()).orEmpty().toMutableSet()
        uris.forEach { uri ->
            try {
                appContext.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
                current.add(uri.toString())
            } catch (_: SecurityException) {
                // Temporary picker URI works for the current session even if not persistable.
            }
        }
        prefs.edit().putStringSet(KEY_PICKED_URIS, current).apply()
    }

    fun clearAllAccess() {
        val all = (prefs.getStringSet(KEY_TREE_URIS, emptySet()).orEmpty() +
            prefs.getStringSet(KEY_PICKED_URIS, emptySet()).orEmpty())
        all.forEach { uriStr ->
            try {
                appContext.contentResolver.releasePersistableUriPermission(
                    uriStr.toUri(),
                    Intent.FLAG_GRANT_READ_URI_PERMISSION,
                )
            } catch (_: SecurityException) {
                // Already released.
            }
        }
        prefs.edit()
            .remove(KEY_TREE_URIS)
            .remove(KEY_PICKED_URIS)
            .apply()
        thumbnailCache.evictAll()
    }

    fun hasAnyPersistedAccess(): Boolean {
        return getGrantedTreeUris().isNotEmpty() || getPickedFileUris().isNotEmpty()
    }

    suspend fun scanAllFiles(
        sessionExtraUris: List<Uri> = emptyList(),
    ): Pair<List<FileItem>, StorageSnapshot> = withContext(Dispatchers.IO) {
        val collected = LinkedHashMap<String, FileItem>()

        // 1. Scan all persisted SAF folders
        getGrantedTreeUris().forEach { treeUriStr ->
            if (collected.size >= MAX_FILES) return@forEach
            val treeUri = treeUriStr.toUri()
            val rootDocId = try {
                DocumentsContract.getTreeDocumentId(treeUri)
            } catch (_: Exception) {
                return@forEach
            }
            val rootFolderName = queryDisplayName(treeUri).ifBlank {
                rootDocId.substringAfterLast(':').substringAfterLast('/').ifBlank { "Folder" }
            }
            scanDirectoryRecursive(
                treeUri = treeUri,
                parentDocumentId = rootDocId,
                currentPath = rootFolderName,
                depth = 0,
                out = collected,
            )
        }

        // 2. Query persisted picked URIs + current session picker URIs
        val singleUris = (getPickedFileUris().map { it.toUri() } + sessionExtraUris).distinctBy { it.toString() }
        singleUris.forEach { uri ->
            if (collected.size >= MAX_FILES) return@forEach
            querySingleFile(uri)?.let { item ->
                collected[item.uriString] = item
            }
        }

        val items = collected.values.sortedByDescending { it.lastModifiedMillis }
        val snapshot = computeSnapshot(items)
        items to snapshot
    }

    private fun scanDirectoryRecursive(
        treeUri: Uri,
        parentDocumentId: String,
        currentPath: String,
        depth: Int,
        out: MutableMap<String, FileItem>,
    ) {
        if (depth > MAX_DEPTH || out.size >= MAX_FILES) return

        val childrenUri = try {
            DocumentsContract.buildChildDocumentsUriUsingTree(treeUri, parentDocumentId)
        } catch (_: Exception) {
            return
        }

        val projection = arrayOf(
            DocumentsContract.Document.COLUMN_DOCUMENT_ID,
            DocumentsContract.Document.COLUMN_DISPLAY_NAME,
            DocumentsContract.Document.COLUMN_MIME_TYPE,
            DocumentsContract.Document.COLUMN_SIZE,
            DocumentsContract.Document.COLUMN_LAST_MODIFIED,
        )

        try {
            appContext.contentResolver.query(childrenUri, projection, null, null, null)?.use { cursor ->
                val idCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DOCUMENT_ID)
                val nameCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_DISPLAY_NAME)
                val mimeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_MIME_TYPE)
                val sizeCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_SIZE)
                val modCol = cursor.getColumnIndexOrThrow(DocumentsContract.Document.COLUMN_LAST_MODIFIED)

                while (cursor.moveToNext() && out.size < MAX_FILES) {
                    val docId = cursor.getString(idCol) ?: continue
                    val name = cursor.getString(nameCol) ?: "Unnamed"
                    if (name.startsWith(".")) continue
                    val mime = cursor.getString(mimeCol) ?: "application/octet-stream"

                    if (mime == DocumentsContract.Document.MIME_TYPE_DIR) {
                        scanDirectoryRecursive(
                            treeUri = treeUri,
                            parentDocumentId = docId,
                            currentPath = "$currentPath/$name",
                            depth = depth + 1,
                            out = out,
                        )
                    } else {
                        val size = if (cursor.isNull(sizeCol)) 0L else cursor.getLong(sizeCol).coerceAtLeast(0L)
                        val modified = if (cursor.isNull(modCol)) 0L else cursor.getLong(modCol)
                        val docUri = DocumentsContract.buildDocumentUriUsingTree(treeUri, docId)
                        val (category, kind, accent) = classifyFile(name, mime, currentPath)
                        out[docUri.toString()] = FileItem(
                            id = docUri.toString(),
                            name = name,
                            uriString = docUri.toString(),
                            mimeType = mime,
                            sizeBytes = size,
                            lastModifiedMillis = modified,
                            folderPath = currentPath,
                            category = category,
                            kind = kind,
                            accentBg = accent,
                        )
                    }
                }
            }
        } catch (_: Exception) {
            // Gracefully ignore unreadable subfolders
        }
    }

    private fun querySingleFile(uri: Uri): FileItem? {
        return try {
            val resolver = appContext.contentResolver
            val mime = resolver.getType(uri) ?: "application/octet-stream"
            var name = "Selected file"
            var size = 0L
            var modified = System.currentTimeMillis()

            val projection = arrayOf(
                OpenableColumns.DISPLAY_NAME,
                OpenableColumns.SIZE,
                DocumentsContract.Document.COLUMN_LAST_MODIFIED,
            )
            resolver.query(uri, projection, null, null, null)?.use { cursor ->
                if (cursor.moveToFirst()) {
                    val nameIdx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                    val sizeIdx = cursor.getColumnIndex(OpenableColumns.SIZE)
                    val modIdx = cursor.getColumnIndex(DocumentsContract.Document.COLUMN_LAST_MODIFIED)
                    if (nameIdx >= 0 && !cursor.isNull(nameIdx)) name = cursor.getString(nameIdx)
                    if (sizeIdx >= 0 && !cursor.isNull(sizeIdx)) size = cursor.getLong(sizeIdx).coerceAtLeast(0L)
                    if (modIdx >= 0 && !cursor.isNull(modIdx)) modified = cursor.getLong(modIdx)
                }
            }

            val (category, kind, accent) = classifyFile(name, mime, "Selected")
            FileItem(
                id = uri.toString(),
                name = name,
                uriString = uri.toString(),
                mimeType = mime,
                sizeBytes = size,
                lastModifiedMillis = modified,
                folderPath = "Selected",
                category = category,
                kind = kind,
                accentBg = accent,
            )
        } catch (_: Exception) {
            null
        }
    }

    private fun queryDisplayName(uri: Uri): String {
        return try {
            appContext.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                ?.use { cursor ->
                    if (cursor.moveToFirst()) {
                        val idx = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME)
                        if (idx >= 0 && !cursor.isNull(idx)) cursor.getString(idx) else ""
                    } else {
                        ""
                    }
                }.orEmpty()
        } catch (_: Exception) {
            ""
        }
    }

    private fun classifyFile(
        name: String,
        mimeType: String,
        folderPath: String,
    ): Triple<FileCategoryId, ThumbKind, Color> {
        val ext = name.substringAfterLast('.', "").lowercase()
        val mime = mimeType.lowercase()

        return when {
            ext == "apk" || mime == "application/vnd.android.package-archive" ->
                Triple(FileCategoryId.INSTALL_FILES, ThumbKind.APK, Color(0xFF6BA82B))
            mime.startsWith("image/") || ext in IMAGE_EXTS ->
                Triple(FileCategoryId.IMAGES, ThumbKind.PHOTO, Color(0xFFF0567A))
            mime.startsWith("video/") || ext in VIDEO_EXTS ->
                Triple(FileCategoryId.VIDEOS, ThumbKind.VIDEO, Color(0xFF7C3AED))
            mime.startsWith("audio/") || ext in AUDIO_EXTS ->
                Triple(FileCategoryId.AUDIO, ThumbKind.AUDIO, Color(0xFF7B5CF0))
            ext in ARCHIVE_EXTS || mime.contains("zip") || mime.contains("rar") || mime.contains("tar") ->
                Triple(FileCategoryId.DOWNLOADS, ThumbKind.ARCHIVE, Color(0xFFE5A100))
            ext in DOC_EXTS || mime.startsWith("text/") || mime.contains("pdf") || mime.contains("document") || mime.contains("sheet") || mime.contains("presentation") ->
                Triple(FileCategoryId.DOCS, ThumbKind.DOCUMENT, Color(0xFFE8873A))
            folderPath.contains("download", ignoreCase = true) ->
                Triple(FileCategoryId.DOWNLOADS, ThumbKind.DOCUMENT, Color(0xFF12A67A))
            else ->
                Triple(FileCategoryId.DOWNLOADS, ThumbKind.DOCUMENT, Color(0xFF12A67A))
        }
    }

    private fun computeSnapshot(items: List<FileItem>): StorageSnapshot {
        if (items.isEmpty()) return StorageSnapshot.Empty

        val totalBytes = items.sumOf { it.sizeBytes }
        val capacityBytes = try {
            val stat = StatFs(Environment.getDataDirectory().path)
            stat.totalBytes.coerceAtLeast(1L)
        } catch (_: Exception) {
            0L
        }

        val usedPercent = if (capacityBytes > 0L) {
            ((totalBytes.toDouble() / capacityBytes.toDouble()) * 100.0).toInt().coerceIn(if (totalBytes > 0L) 1 else 0, 100)
        } else {
            0
        }

        val summary = if (capacityBytes > 0L) {
            "${formatFileSize(totalBytes)} / ${formatFileSize(capacityBytes)}"
        } else {
            formatFileSize(totalBytes)
        }

        val largeBytes = items.filter { it.sizeBytes >= LARGE_FILE_THRESHOLD_BYTES }.sumOf { it.sizeBytes }
        val compressedBytes = items.filter { it.kind == ThumbKind.ARCHIVE }.sumOf { it.sizeBytes }

        val thirtyDaysAgo = System.currentTimeMillis() - (30L * 86_400_000L)
        val oldMediaBytes = items.filter {
            (it.kind == ThumbKind.PHOTO || it.kind == ThumbKind.VIDEO) &&
                it.lastModifiedMillis in 1..thirtyDaysAgo
        }.sumOf { it.sizeBytes }

        val dupGroups = items.groupBy { "${it.name.lowercase()}_${it.sizeBytes}" }
            .values
            .filter { it.size > 1 && it.first().sizeBytes > 0L }
        val duplicateBytes = dupGroups.sumOf { group ->
            group.drop(1).sumOf { it.sizeBytes }
        }

        return StorageSnapshot(
            usedPercent = usedPercent,
            usedBytes = totalBytes,
            capacityBytes = capacityBytes,
            summaryLabel = summary,
            totalFileCount = items.size,
            largeFilesBytes = largeBytes,
            duplicateFilesBytes = duplicateBytes,
            recycleBinBytes = 0L,
            oldMediaBytes = oldMediaBytes,
            compressedFilesBytes = compressedBytes,
        )
    }

    suspend fun loadThumbnail(uriString: String, isVideo: Boolean): ImageBitmap? {
        thumbnailCache.get(uriString)?.let { return it }
        return withContext(Dispatchers.IO) {
            val bitmap = try {
                val uri = uriString.toUri()
                if (isVideo) {
                    val retriever = MediaMetadataRetriever()
                    try {
                        retriever.setDataSource(appContext, uri)
                        retriever.getFrameAtTime(0)?.let { frame ->
                            Bitmap.createScaledBitmap(frame, 160, 160, true)
                        }
                    } finally {
                        retriever.release()
                    }
                } else {
                    decodeSampledBitmap(uri, reqSize = 180)
                }
            } catch (_: Exception) {
                null
            }
            val img = bitmap?.asImageBitmap()
            if (img != null) {
                thumbnailCache.put(uriString, img)
            }
            img
        }
    }

    private fun decodeSampledBitmap(uri: Uri, reqSize: Int): Bitmap? {
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        appContext.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, bounds)
        }
        if (bounds.outWidth <= 0 || bounds.outHeight <= 0) return null

        var sampleSize = 1
        while (bounds.outWidth / sampleSize > reqSize * 2 && bounds.outHeight / sampleSize > reqSize * 2) {
            sampleSize *= 2
        }

        val decodeOpts = BitmapFactory.Options().apply {
            inSampleSize = sampleSize
            inPreferredConfig = Bitmap.Config.RGB_565
        }
        return appContext.contentResolver.openInputStream(uri)?.use { stream ->
            BitmapFactory.decodeStream(stream, null, decodeOpts)
        }
    }

    companion object {
        private const val PREFS_NAME = "files_app_access_prefs"
        private const val KEY_TREE_URIS = "granted_tree_uris"
        private const val KEY_PICKED_URIS = "picked_file_uris"
        private const val MAX_DEPTH = 6
        private const val MAX_FILES = 1000
        const val LARGE_FILE_THRESHOLD_BYTES = 10L * 1024L * 1024L

        private val IMAGE_EXTS = setOf("jpg", "jpeg", "png", "webp", "gif", "heic", "heif", "bmp")
        private val VIDEO_EXTS = setOf("mp4", "mkv", "mov", "avi", "webm", "3gp", "m4v")
        private val AUDIO_EXTS = setOf("mp3", "wav", "aac", "m4a", "ogg", "flac", "opus")
        private val ARCHIVE_EXTS = setOf("zip", "rar", "7z", "tar", "gz", "bz2")
        private val DOC_EXTS = setOf("pdf", "doc", "docx", "xls", "xlsx", "ppt", "pptx", "txt", "csv", "rtf", "md")
    }
}
