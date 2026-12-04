package com.example.ui.player

import androidx.compose.runtime.Immutable
import com.example.data.preferences.VideoAspectMode

enum class PlayerPanel {
    NONE,
    SPEED,
    TRACKS,
    ASPECT,
    FILTERS
}

enum class RepeatPlayMode(val label: String) {
    OFF("Loop Off"),
    ONE("Repeat One"),
    ALL("Repeat All")
}

@Immutable
data class TrackOption(
    val id: String,
    val label: String,
    val language: String,
    val groupIndex: Int,
    val trackIndex: Int,
    val isSelected: Boolean,
    val isOffOption: Boolean = false
)

@Immutable
data class AbLoopState(
    val pointAMs: Long? = null,
    val pointBMs: Long? = null
) {
    val isActive: Boolean get() = pointAMs != null && pointBMs != null
    val hasOnlyA: Boolean get() = pointAMs != null && pointBMs == null
}

@Immutable
data class VideoOpticsFilter(
    val nightDimmer: Float = 0f,
    val cinemaWarmth: Float = 0f
)

@Immutable
data class MpvTechnicalStats(
    val resolution: String = "—",
    val videoCodec: String = "—",
    val frameRate: String = "—",
    val videoBitrate: String = "—",
    val audioCodec: String = "—",
    val audioChannels: String = "—",
    val bufferAheadSec: Float = 0f,
    val speed: Float = 1f,
    val aspectMode: VideoAspectMode = VideoAspectMode.FIT
)

sealed interface GestureFeedback {
    data class Brightness(val fraction: Float) : GestureFeedback
    data class Volume(val fraction: Float) : GestureFeedback
    data class SeekPreview(val targetMs: Long, val deltaMs: Long) : GestureFeedback
    data class QuickSkip(val deltaSec: Int) : GestureFeedback
    data object SpeedBoost2x : GestureFeedback
}
