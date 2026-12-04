package com.example.data.repository

import android.content.Context
import android.content.Intent
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.provider.OpenableColumns
import androidx.documentfile.provider.DocumentFile
import com.example.data.local.VideoDao
import com.example.data.local.VideoItemEntity
import com.example.data.local.VideoSourceType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.withContext

class MediaRepository(
    private val context: Context,
    private val videoDao: VideoDao
) {
    val allVideos: Flow<List<VideoItemEntity>> = videoDao.observeAllVideos()
    val watchHistory: Flow<List<VideoItemEntity>> = videoDao.observeHistory()

    suspend fun seedCuratedOpenStreamsIfEmpty() = withContext(Dispatchers.IO) {
        if (videoDao.countAll() > 0) return@withContext
        val now = System.currentTimeMillis()
        val curated = listOf(
            VideoItemEntity(
                title = "Big Buck Bunny",
                subtitle = "Blender Open Movie • 1080p MP4 Stream",
                uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/BigBuckBunny.mp4",
                sourceType = VideoSourceType.CURATED,
                folderName = "Open Cinema",
                durationMs = 596_000L,
                addedAt = now - 1000L,
                resolutionLabel = "1080p",
                codecLabel = "H.264",
                artworkKey = "hero"
            ),
            VideoItemEntity(
                title = "Tears of Steel",
                subtitle = "Blender Foundation Sci-Fi • 1080p Stream",
                uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/TearsOfSteel.mp4",
                sourceType = VideoSourceType.CURATED,
                folderName = "Open Cinema",
                durationMs = 734_000L,
                addedAt = now - 2000L,
                resolutionLabel = "1080p",
                codecLabel = "H.264",
                artworkKey = "scifi"
            ),
            VideoItemEntity(
                title = "Sintel",
                subtitle = "Blender Open Fantasy Short • HD Stream",
                uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/Sintel.mp4",
                sourceType = VideoSourceType.CURATED,
                folderName = "Open Cinema",
                durationMs = 888_000L,
                addedAt = now - 3000L,
                resolutionLabel = "720p",
                codecLabel = "H.264",
                artworkKey = "nature"
            ),
            VideoItemEntity(
                title = "Elephants Dream",
                subtitle = "Blender Open Cinema Classic • HD Stream",
                uri = "https://commondatastorage.googleapis.com/gtv-videos-bucket/sample/ElephantsDream.mp4",
                sourceType = VideoSourceType.CURATED,
                folderName = "Open Cinema",
                durationMs = 653_000L,
                addedAt = now - 4000L,
                resolutionLabel = "720p",
                codecLabel = "H.264",
                artworkKey = "scifi"
            )
        )
        curated.forEach { videoDao.insertIgnore(it) }
    }

    suspend fun importLocalVideoUri(uri: Uri, folderName: String = "Local Device"): VideoItemEntity =
        withContext(Dispatchers.IO) {
            runCatching {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            }
            val uriString = uri.toString()
            val existing = videoDao.getByUri(uriString)
            if (existing != null) return@withContext existing

            val metadata = extractLocalMetadata(uri)
            val entity = VideoItemEntity(
                title = metadata.title,
                subtitle = "$folderName • Local Video",
                uri = uriString,
                sourceType = VideoSourceType.LOCAL,
                folderName = folderName,
                durationMs = metadata.durationMs,
                resolutionLabel = metadata.resolutionLabel,
                codecLabel = metadata.codecLabel
            )
            val newId = videoDao.upsert(entity)
            entity.copy(id = newId)
        }

    suspend fun importFolderTree(treeUri: Uri): Int = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                treeUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        val rootDoc = DocumentFile.fromTreeUri(context, treeUri) ?: return@withContext 0
        val folderTitle = rootDoc.name ?: "Imported Folder"
        var importedCount = 0
        val files = rootDoc.listFiles()
        for (doc in files) {
            if (!doc.isFile) continue
            val mime = doc.type.orEmpty()
            val name = doc.name.orEmpty()
            val isVideo = mime.startsWith("video/") ||
                VIDEO_EXTENSIONS.any { name.endsWith(it, ignoreCase = true) }
            if (!isVideo) continue

            val existing = videoDao.getByUri(doc.uri.toString())
            if (existing == null) {
                val meta = extractLocalMetadata(doc.uri, fallbackName = name)
                videoDao.insertIgnore(
                    VideoItemEntity(
                        title = meta.title,
                        subtitle = "$folderTitle • Local File",
                        uri = doc.uri.toString(),
                        sourceType = VideoSourceType.LOCAL,
                        folderName = folderTitle,
                        durationMs = meta.durationMs,
                        resolutionLabel = meta.resolutionLabel,
                        codecLabel = meta.codecLabel
                    )
                )
                importedCount++
            }
        }
        importedCount
    }

    suspend fun addNetworkStream(url: String, customTitle: String?): VideoItemEntity =
        withContext(Dispatchers.IO) {
            val trimmed = url.trim()
            val existing = videoDao.getByUri(trimmed)
            if (existing != null) return@withContext existing

            val parsedUri = Uri.parse(trimmed)
            val guessedName = customTitle?.trim()?.takeIf { it.isNotEmpty() }
                ?: parsedUri.lastPathSegment?.substringBeforeLast('.')?.replace('_', ' ')
                    ?.replace('-', ' ')
                    ?.takeIf { it.isNotBlank() }
                ?: parsedUri.host
                ?: "Network Stream"

            val streamKind = when {
                trimmed.contains(".m3u8", ignoreCase = true) -> "HLS Live/VOD"
                trimmed.contains(".mpd", ignoreCase = true) -> "MPEG-DASH"
                trimmed.contains(".mkv", ignoreCase = true) -> "MKV Stream"
                trimmed.startsWith("rtsp://", ignoreCase = true) -> "RTSP Stream"
                else -> "Network Stream"
            }

            val entity = VideoItemEntity(
                title = guessedName,
                subtitle = "$streamKind • ${parsedUri.host.orEmpty()}",
                uri = trimmed,
                sourceType = VideoSourceType.STREAM,
                folderName = "Network",
                codecLabel = streamKind.substringBefore(' '),
                artworkKey = "hero"
            )
            val id = videoDao.upsert(entity)
            entity.copy(id = id)
        }

    suspend fun recordPlayStart(id: Long) = withContext(Dispatchers.IO) {
        videoDao.recordPlayStart(id, System.currentTimeMillis())
    }

    suspend fun saveProgress(
        id: Long,
        positionMs: Long,
        durationMs: Long,
        resolutionLabel: String = "",
        codecLabel: String = ""
    ) = withContext(Dispatchers.IO) {
        val safePos = if (durationMs > 10_000L && positionMs >= durationMs - 3_000L) 0L else positionMs.coerceAtLeast(0L)
        videoDao.updatePlaybackProgress(
            id = id,
            positionMs = safePos,
            durationMs = durationMs,
            playedAt = System.currentTimeMillis(),
            resolutionLabel = resolutionLabel,
            codecLabel = codecLabel
        )
    }

    suspend fun toggleFavorite(id: Long, isFavorite: Boolean) = withContext(Dispatchers.IO) {
        videoDao.setFavorite(id, isFavorite)
    }

    suspend fun attachSubtitle(id: Long, subtitleUri: Uri) = withContext(Dispatchers.IO) {
        runCatching {
            context.contentResolver.takePersistableUriPermission(
                subtitleUri,
                Intent.FLAG_GRANT_READ_URI_PERMISSION
            )
        }
        videoDao.setExternalSubtitle(id, subtitleUri.toString())
    }

    suspend fun deleteVideo(id: Long) = withContext(Dispatchers.IO) {
        videoDao.deleteById(id)
    }

    suspend fun clearHistory() = withContext(Dispatchers.IO) {
        videoDao.clearHistory()
    }

    private data class LocalMetadata(
        val title: String,
        val durationMs: Long,
        val resolutionLabel: String,
        val codecLabel: String
    )

    private fun extractLocalMetadata(uri: Uri, fallbackName: String = ""): LocalMetadata {
        var displayName = fallbackName
        if (displayName.isBlank()) {
            runCatching {
                context.contentResolver.query(uri, arrayOf(OpenableColumns.DISPLAY_NAME), null, null, null)
                    ?.use { cursor ->
                        if (cursor.moveToFirst()) {
                            displayName = cursor.getString(0).orEmpty()
                        }
                    }
            }
        }
        val cleanTitle = displayName
            .substringBeforeLast('.')
            .replace('_', ' ')
            .ifBlank { uri.lastPathSegment?.substringBeforeLast('.') ?: "Local Video" }

        var durationMs = 0L
        var resolution = ""
        val retriever = MediaMetadataRetriever()
        try {
            retriever.setDataSource(context, uri)
            durationMs = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_DURATION)
                ?.toLongOrNull() ?: 0L
            val height = retriever.extractMetadata(MediaMetadataRetriever.METADATA_KEY_VIDEO_HEIGHT)
                ?.toIntOrNull() ?: 0
            if (height > 0) {
                resolution = when {
                    height >= 2100 -> "4K"
                    height >= 1400 -> "1440p"
                    height >= 1000 -> "1080p"
                    height >= 700 -> "720p"
                    else -> "${height}p"
                }
            }
        } catch (_: Throwable) {
            // Some content providers restrict retriever; Media3 will read metadata on playback
        } finally {
            runCatching { retriever.release() }
        }

        val ext = displayName.substringAfterLast('.', "").uppercase()
        return LocalMetadata(
            title = cleanTitle,
            durationMs = durationMs,
            resolutionLabel = resolution,
            codecLabel = if (ext.length in 2..4) ext else "MEDIA"
        )
    }

    companion object {
        private val VIDEO_EXTENSIONS = listOf(".mp4", ".mkv", ".webm", ".mov", ".avi", ".m4v", ".ts", ".flv", ".3gp")
    }
}
