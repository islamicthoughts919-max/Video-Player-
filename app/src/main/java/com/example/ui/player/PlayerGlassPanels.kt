package com.example.ui.player

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Audiotrack
import androidx.compose.material.icons.rounded.Bedtime
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RepeatOne
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.VideoAspectMode
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassPillButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.LocalLiquidGlassStyle
import java.util.Locale

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PlayerSettingsGlassSheet(
    activePanel: PlayerPanel,
    playbackSpeed: Float,
    aspectMode: VideoAspectMode,
    audioTracks: List<TrackOption>,
    subtitleTracks: List<TrackOption>,
    opticsFilter: VideoOpticsFilter,
    repeatMode: RepeatPlayMode,
    sleepTimerRemainingSec: Int?,
    onDismiss: () -> Unit,
    onSelectSpeed: (Float) -> Unit,
    onSelectAspectMode: (VideoAspectMode) -> Unit,
    onSelectAudioTrack: (TrackOption) -> Unit,
    onSelectSubtitleTrack: (TrackOption) -> Unit,
    onPickExternalSubtitle: () -> Unit,
    onUpdateOptics: (VideoOpticsFilter) -> Unit,
    onSelectRepeatMode: (RepeatPlayMode) -> Unit,
    onSelectSleepTimerMin: (Int?) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    val title = when (activePanel) {
        PlayerPanel.SPEED -> stringResource(R.string.panel_speed_title)
        PlayerPanel.TRACKS -> stringResource(R.string.panel_tracks_title)
        PlayerPanel.ASPECT -> stringResource(R.string.panel_aspect_title)
        PlayerPanel.FILTERS -> stringResource(R.string.panel_filters_title)
        PlayerPanel.NONE -> ""
    }
    val headerIcon = when (activePanel) {
        PlayerPanel.SPEED -> Icons.Rounded.Speed
        PlayerPanel.TRACKS -> Icons.Rounded.Subtitles
        PlayerPanel.ASPECT -> Icons.Rounded.AspectRatio
        PlayerPanel.FILTERS -> Icons.Rounded.Tune
        PlayerPanel.NONE -> Icons.Rounded.Tune
    }

    LiquidGlassSurface(
        modifier = modifier
            .widthIn(min = 300.dp, max = 440.dp)
            .padding(16.dp)
            .testTag("player_glass_sheet"),
        shape = RoundedCornerShape(28.dp),
        highlighted = true,
        contentPadding = PaddingValues(20.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = headerIcon,
                        contentDescription = null,
                        tint = style.palette.primary,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
                LiquidGlassIconButton(
                    icon = Icons.Rounded.Close,
                    contentDescription = "Close panel",
                    onClick = onDismiss,
                    size = 48.dp,
                    iconSize = 20.dp,
                    modifier = Modifier.testTag("close_player_sheet_button")
                )
            }

            HorizontalDivider(color = GlassWhite.copy(alpha = 0.12f))

            when (activePanel) {
                PlayerPanel.SPEED -> {
                    Text(
                        text = String.format(Locale.US, "%.2f×", playbackSpeed),
                        style = MaterialTheme.typography.headlineLarge,
                        color = style.palette.primary
                    )
                    Slider(
                        value = playbackSpeed,
                        onValueChange = { onSelectSpeed((it * 20f).toInt() / 20f) },
                        valueRange = 0.25f..4.0f,
                        colors = SliderDefaults.colors(
                            thumbColor = style.palette.primary,
                            activeTrackColor = style.palette.accent,
                            inactiveTrackColor = GlassWhite.copy(alpha = 0.18f)
                        ),
                        modifier = Modifier.testTag("speed_slider")
                    )
                    val presets = listOf(0.5f, 0.75f, 1.0f, 1.25f, 1.5f, 1.75f, 2.0f, 3.0f)
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        presets.forEach { preset ->
                            val isSelected = kotlin.math.abs(playbackSpeed - preset) < 0.03f
                            LiquidGlassChip(
                                label = "${preset}×",
                                selected = isSelected,
                                onClick = { onSelectSpeed(preset) },
                                modifier = Modifier.testTag("speed_preset_$preset")
                            )
                        }
                    }
                }

                PlayerPanel.ASPECT -> {
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VideoAspectMode.entries.forEach { mode ->
                            LiquidGlassChip(
                                label = mode.label,
                                selected = aspectMode == mode,
                                onClick = { onSelectAspectMode(mode) },
                                leadingIcon = if (aspectMode == mode) Icons.Rounded.Check else null,
                                modifier = Modifier.testTag("aspect_mode_${mode.name.lowercase()}")
                            )
                        }
                    }
                    Text(
                        text = "Tip: Double-tap sides to seek, hold anywhere on touch screens for instant 2× speed.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                PlayerPanel.TRACKS -> {
                    Text(
                        text = "Audio Tracks",
                        style = MaterialTheme.typography.titleSmall,
                        color = style.palette.primary
                    )
                    if (audioTracks.isEmpty()) {
                        Text(
                            text = "Default stream audio active",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            audioTracks.forEach { track ->
                                LiquidGlassChip(
                                    label = track.label,
                                    selected = track.isSelected,
                                    onClick = { onSelectAudioTrack(track) },
                                    leadingIcon = Icons.Rounded.Audiotrack
                                )
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = "Subtitles / Captions",
                        style = MaterialTheme.typography.titleSmall,
                        color = style.palette.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        subtitleTracks.forEach { track ->
                            LiquidGlassChip(
                                label = track.label,
                                selected = track.isSelected,
                                onClick = { onSelectSubtitleTrack(track) },
                                leadingIcon = if (track.isSelected) Icons.Rounded.Check else Icons.Rounded.Subtitles
                            )
                        }
                    }

                    LiquidGlassPillButton(
                        onClick = onPickExternalSubtitle,
                        accent = true,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("load_external_subtitle_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.UploadFile,
                            contentDescription = null,
                            tint = style.palette.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_load_subtitle),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                PlayerPanel.FILTERS -> {
                    Text(
                        text = "Night Dimmer (${(opticsFilter.nightDimmer * 100).toInt()}%)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = opticsFilter.nightDimmer,
                        onValueChange = { onUpdateOptics(opticsFilter.copy(nightDimmer = it)) },
                        valueRange = 0f..0.7f,
                        colors = SliderDefaults.colors(
                            thumbColor = style.palette.primary,
                            activeTrackColor = style.palette.accent,
                            inactiveTrackColor = GlassWhite.copy(alpha = 0.18f)
                        )
                    )

                    Text(
                        text = "Cinema Warmth Filter (${(opticsFilter.cinemaWarmth * 100).toInt()}%)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Slider(
                        value = opticsFilter.cinemaWarmth,
                        onValueChange = { onUpdateOptics(opticsFilter.copy(cinemaWarmth = it)) },
                        valueRange = 0f..0.35f,
                        colors = SliderDefaults.colors(
                            thumbColor = style.palette.primary,
                            activeTrackColor = style.palette.accent,
                            inactiveTrackColor = GlassWhite.copy(alpha = 0.18f)
                        )
                    )

                    Text(
                        text = "Loop Mode",
                        style = MaterialTheme.typography.titleSmall,
                        color = style.palette.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        RepeatPlayMode.entries.forEach { mode ->
                            LiquidGlassChip(
                                label = mode.label,
                                selected = repeatMode == mode,
                                onClick = { onSelectRepeatMode(mode) },
                                leadingIcon = if (mode == RepeatPlayMode.ONE) {
                                    Icons.Rounded.RepeatOne
                                } else {
                                    Icons.Rounded.Repeat
                                }
                            )
                        }
                    }

                    Text(
                        text = if (sleepTimerRemainingSec != null) {
                            "Sleep Timer (${formatDurationMs(sleepTimerRemainingSec * 1000L)} left)"
                        } else {
                            "Sleep Timer"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        color = style.palette.primary
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        val timerOptions = listOf(null to "Off", 15 to "15m", 30 to "30m", 60 to "60m")
                        timerOptions.forEach { (minutes, label) ->
                            val selected = (minutes == null && sleepTimerRemainingSec == null) ||
                                (minutes != null && sleepTimerRemainingSec != null &&
                                    sleepTimerRemainingSec in ((minutes - 1) * 60 + 1)..(minutes * 60))
                            LiquidGlassChip(
                                label = label,
                                selected = selected,
                                onClick = { onSelectSleepTimerMin(minutes) },
                                leadingIcon = Icons.Rounded.Bedtime
                            )
                        }
                    }
                }

                PlayerPanel.NONE -> Unit
            }
        }
    }
}

@Composable
fun MpvStatsOverlayCard(
    stats: MpvTechnicalStats,
    abLoop: AbLoopState,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    LiquidGlassSurface(
        modifier = modifier
            .widthIn(min = 240.dp, max = 330.dp)
            .testTag("mpv_stats_overlay"),
        shape = RoundedCornerShape(18.dp),
        contentPadding = PaddingValues(14.dp)
    ) {
        Column(verticalArrangement = Arrangement.spacedBy(5.dp)) {
            Text(
                text = "VITROX ENGINE STATS",
                style = MaterialTheme.typography.labelMedium,
                color = style.palette.primary
            )
            StatLine("Video", "${stats.resolution} • ${stats.videoCodec}")
            StatLine("Frame Rate", stats.frameRate)
            StatLine("Bitrate", stats.videoBitrate)
            StatLine("Audio", "${stats.audioCodec} • ${stats.audioChannels}")
            StatLine(
                "Buffer",
                String.format(Locale.US, "+%.1fs ahead", stats.bufferAheadSec)
            )
            StatLine(
                "Playback",
                String.format(Locale.US, "%.2f× • %s", stats.speed, stats.aspectMode.label)
            )
            if (abLoop.pointAMs != null) {
                val a = formatDurationMs(abLoop.pointAMs)
                val b = abLoop.pointBMs?.let { formatDurationMs(it) } ?: "…"
                StatLine("A-B Loop", "$a → $b")
            }
        }
    }
}

@Composable
private fun StatLine(label: String, value: String) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = value,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurface
        )
    }
}
