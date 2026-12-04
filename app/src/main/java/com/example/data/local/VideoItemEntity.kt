package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

enum class VideoSourceType {
    LOCAL,
    STREAM,
    CURATED
}

@Entity(
    tableName = "video_items",
    indices = [Index(value = ["uri"], unique = true)]
)
data class VideoItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val subtitle: String = "",
    val uri: String,
    val sourceType: VideoSourceType = VideoSourceType.LOCAL,
    val folderName: String = "",
    val durationMs: Long = 0L,
    val lastPositionMs: Long = 0L,
    val lastPlayedAt: Long = 0L,
    val addedAt: Long = System.currentTimeMillis(),
    val playCount: Int = 0,
    val isFavorite: Boolean = false,
    val resolutionLabel: String = "",
    val codecLabel: String = "",
    val artworkKey: String = "",
    val externalSubtitleUri: String? = null
) {
    val progressFraction: Float
        get() = if (durationMs > 0L) {
            (lastPositionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
        } else {
            0f
        }
}
