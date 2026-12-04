package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.TouchApp
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.preferences.AuroraThemePreset
import com.example.data.preferences.GlassFrostLevel
import com.example.data.preferences.PlayerSettings
import com.example.data.preferences.VideoAspectMode
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassPillButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.LocalLiquidGlassStyle
import com.example.ui.theme.ObsidianVoid
import com.example.ui.theme.toPalette

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun SettingsScreen(
    settings: PlayerSettings,
    isHardwareTv: Boolean,
    isTvLayout: Boolean,
    onSelectGlassFrost: (GlassFrostLevel) -> Unit,
    onSelectAuroraTheme: (AuroraThemePreset) -> Unit,
    onSelectSeekStep: (Int) -> Unit,
    onSelectDefaultAspect: (VideoAspectMode) -> Unit,
    onToggleAutoResume: (Boolean) -> Unit,
    onToggleGestures: (Boolean) -> Unit,
    onToggleDoubleTapSeek: (Boolean) -> Unit,
    onToggleLongPressBoost: (Boolean) -> Unit,
    onToggleForceTvMode: (Boolean) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    val horizontalPad = if (isTvLayout) 36.dp else 18.dp

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(
            start = horizontalPad,
            end = horizontalPad,
            top = 18.dp,
            bottom = if (isTvLayout) 40.dp else 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(18.dp)
    ) {
        item {
            Text(
                text = "VitroX Settings",
                style = MaterialTheme.typography.headlineMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
        }

        // Liquid Glass Optics Section
        item {
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AutoAwesome,
                            contentDescription = null,
                            tint = style.palette.primary
                        )
                        Text(
                            text = stringResource(R.string.settings_liquid_glass),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "Aurora Refractive Palette",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        AuroraThemePreset.entries.forEach { preset ->
                            val presetPalette = preset.toPalette()
                            val selected = settings.auroraTheme == preset
                            LiquidGlassPillButton(
                                onClick = { onSelectAuroraTheme(preset) },
                                accent = selected,
                                contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                modifier = Modifier.testTag("theme_preset_${preset.name.lowercase()}")
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(14.dp)
                                        .clip(CircleShape)
                                        .background(presetPalette.accent)
                                )
                                Text(
                                    text = preset.label,
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }

                    HorizontalDivider(color = GlassWhite.copy(alpha = 0.10f))

                    Text(
                        text = "Glass Frost Depth",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        GlassFrostLevel.entries.forEach { level ->
                            LiquidGlassChip(
                                label = level.label,
                                selected = settings.glassFrost == level,
                                onClick = { onSelectGlassFrost(level) },
                                leadingIcon = if (settings.glassFrost == level) Icons.Rounded.Check else null,
                                modifier = Modifier.testTag("frost_level_${level.name.lowercase()}")
                            )
                        }
                    }
                }
            }
        }

        // mpv Engine & Gestures Section
        item {
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TouchApp,
                            contentDescription = null,
                            tint = style.palette.primary
                        )
                        Text(
                            text = stringResource(R.string.settings_playback),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = "Seek Jump Step (Double-Tap & TV D-Pad)",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        listOf(5, 10, 15, 30).forEach { seconds ->
                            LiquidGlassChip(
                                label = "${seconds}s",
                                selected = settings.seekStepSeconds == seconds,
                                onClick = { onSelectSeekStep(seconds) },
                                modifier = Modifier.testTag("seek_step_$seconds")
                            )
                        }
                    }

                    Text(
                        text = "Default Aspect Ratio",
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        VideoAspectMode.entries.forEach { mode ->
                            LiquidGlassChip(
                                label = mode.label,
                                selected = settings.defaultAspectMode == mode,
                                onClick = { onSelectDefaultAspect(mode) }
                            )
                        }
                    }

                    HorizontalDivider(color = GlassWhite.copy(alpha = 0.10f))

                    SettingToggleRow(
                        title = "Auto-Resume Playback",
                        subtitle = "Continue local files and streams from your exact last timestamp",
                        checked = settings.autoResume,
                        onCheckedChange = onToggleAutoResume,
                        testTag = "toggle_auto_resume"
                    )
                    SettingToggleRow(
                        title = "mpv Touch Gestures",
                        subtitle = "Swipe left for brightness, right for volume, horizontal to scrub",
                        checked = settings.gesturesEnabled,
                        onCheckedChange = onToggleGestures,
                        testTag = "toggle_gestures"
                    )
                    SettingToggleRow(
                        title = "Double-Tap to Seek",
                        subtitle = "Double-tap left or right edge of the video to jump",
                        checked = settings.doubleTapSeekEnabled,
                        onCheckedChange = onToggleDoubleTapSeek,
                        testTag = "toggle_double_tap"
                    )
                    SettingToggleRow(
                        title = "Hold for 2.0× Speed Boost",
                        subtitle = "Long-press anywhere on the video for instant temporary 2× playback",
                        checked = settings.longPressBoostEnabled,
                        onCheckedChange = onToggleLongPressBoost,
                        testTag = "toggle_long_press_2x"
                    )
                }
            }
        }

        // Android TV & Big Screen Section
        item {
            LiquidGlassSurface(
                modifier = Modifier
                    .fillMaxWidth()
                    .widthIn(max = 760.dp),
                shape = RoundedCornerShape(26.dp),
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                    Row(
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tv,
                            contentDescription = null,
                            tint = style.palette.primary
                        )
                        Text(
                            text = stringResource(R.string.settings_tv_display),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    Text(
                        text = if (isHardwareTv) {
                            "Android TV Leanback hardware detected — 10-foot interface and D-pad focus active."
                        } else {
                            "Supports Android TV Leanback automatically on TV devices. You can also preview the 10-foot TV layout below."
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )

                    SettingToggleRow(
                        title = "10-Foot Android TV Interface",
                        subtitle = "Switches to TV side glass rail, horizontal carousels, overscan padding & focus halos",
                        checked = settings.forceTvMode || isHardwareTv,
                        onCheckedChange = { if (!isHardwareTv) onToggleForceTvMode(it) },
                        testTag = "toggle_tv_mode"
                    )

                    HorizontalDivider(color = GlassWhite.copy(alpha = 0.10f))

                    LiquidGlassPillButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("settings_clear_history_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteSweep,
                            contentDescription = null,
                            tint = style.palette.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(stringResource(R.string.settings_clear_history))
                    }
                }
            }
        }
    }
}

@Composable
private fun SettingToggleRow(
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    testTag: String
) {
    val style = LocalLiquidGlassStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(vertical = 2.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .padding(end = 14.dp),
            verticalArrangement = Arrangement.spacedBy(2.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Switch(
            checked = checked,
            onCheckedChange = onCheckedChange,
            colors = SwitchDefaults.colors(
                checkedThumbColor = ObsidianVoid,
                checkedTrackColor = style.palette.primary,
                uncheckedThumbColor = GlassWhite.copy(alpha = 0.72f),
                uncheckedTrackColor = GlassWhite.copy(alpha = 0.14f),
                uncheckedBorderColor = GlassWhite.copy(alpha = 0.25f)
            ),
            modifier = Modifier.testTag(testTag)
        )
    }
}
