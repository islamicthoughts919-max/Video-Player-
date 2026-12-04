package com.example.ui.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.Clear
import androidx.compose.material.icons.rounded.DeleteSweep
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.MovieFilter
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Stream
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.data.local.VideoItemEntity
import com.example.ui.VitroUiState
import com.example.ui.components.FeaturedHeroBannerCard
import com.example.ui.components.LiquidGlassChip
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassPillButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.LiquidVideoListRow
import com.example.ui.components.LiquidVideoPosterCard
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.LocalLiquidGlassStyle

@Composable
fun LibraryScreen(
    uiState: VitroUiState,
    isTvLayout: Boolean,
    onSearchChange: (String) -> Unit,
    onPlayVideo: (VideoItemEntity, List<VideoItemEntity>) -> Unit,
    onPickLocalVideo: () -> Unit,
    onImportFolder: () -> Unit,
    onOpenStreamDialog: () -> Unit,
    onToggleFavorite: (VideoItemEntity) -> Unit,
    onDeleteVideo: (VideoItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    val horizontalPad = if (isTvLayout) 36.dp else 18.dp
    val heroVideo = uiState.continueWatching.firstOrNull()
        ?: uiState.localVideos.firstOrNull()
        ?: uiState.curatedVideos.firstOrNull()

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("library_screen"),
        contentPadding = PaddingValues(
            top = if (isTvLayout) 20.dp else 12.dp,
            bottom = if (isTvLayout) 40.dp else 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(22.dp)
    ) {
        // Mobile Search + Quick Actions Bar
        if (!isTvLayout) {
            item {
                Column(
                    modifier = Modifier.padding(horizontal = horizontalPad),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    LiquidGlassSurface(
                        shape = RoundedCornerShape(999.dp),
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        OutlinedTextField(
                            value = uiState.searchQuery,
                            onValueChange = onSearchChange,
                            placeholder = {
                                Text(
                                    text = stringResource(R.string.action_search_hint),
                                    style = MaterialTheme.typography.bodyMedium
                                )
                            },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = null,
                                    tint = style.palette.primary
                                )
                            },
                            trailingIcon = {
                                if (uiState.searchQuery.isNotEmpty()) {
                                    LiquidGlassIconButton(
                                        icon = Icons.Rounded.Clear,
                                        contentDescription = "Clear search",
                                        onClick = { onSearchChange("") },
                                        size = 48.dp,
                                        iconSize = 18.dp
                                    )
                                }
                            },
                            singleLine = true,
                            colors = OutlinedTextFieldDefaults.colors(
                                focusedBorderColor = Color.Transparent,
                                unfocusedBorderColor = Color.Transparent,
                                focusedTextColor = MaterialTheme.colorScheme.onSurface,
                                unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
                                cursorColor = style.palette.primary
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("library_search_input")
                        )
                    }

                    // Quick Action Liquid Glass Strip (Zero-permission Photo Picker, SAF Folder, Network Stream)
                    LazyRow(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        item {
                            LiquidGlassPillButton(
                                onClick = onPickLocalVideo,
                                accent = true,
                                modifier = Modifier.testTag("open_local_video_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.VideoLibrary,
                                    contentDescription = null,
                                    tint = style.palette.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_pick_video),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        item {
                            LiquidGlassPillButton(
                                onClick = onImportFolder,
                                modifier = Modifier.testTag("import_folder_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.FolderOpen,
                                    contentDescription = null,
                                    tint = style.palette.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_pick_folder),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                        item {
                            LiquidGlassPillButton(
                                onClick = onOpenStreamDialog,
                                modifier = Modifier.testTag("open_stream_url_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.AddLink,
                                    contentDescription = null,
                                    tint = style.palette.primary,
                                    modifier = Modifier.size(18.dp)
                                )
                                Text(
                                    text = stringResource(R.string.action_add_stream),
                                    style = MaterialTheme.typography.labelLarge
                                )
                            }
                        }
                    }
                }
            }
        }

        // Featured Hero Banner
        if (heroVideo != null && uiState.searchQuery.isBlank()) {
            item {
                FeaturedHeroBannerCard(
                    video = heroVideo,
                    onPlayClick = { onPlayVideo(heroVideo, uiState.allVideos) },
                    onOpenLocalClick = onPickLocalVideo,
                    onOpenUrlClick = onOpenStreamDialog,
                    isTvLayout = isTvLayout,
                    modifier = Modifier.padding(horizontal = horizontalPad)
                )
            }
        }

        // Continue Watching Carousel
        if (uiState.continueWatching.isNotEmpty() && uiState.searchQuery.isBlank()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_continue_watching),
                    icon = Icons.Rounded.History,
                    modifier = Modifier.padding(horizontal = horizontalPad)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = horizontalPad),
                    horizontalArrangement = Arrangement.spacedBy(if (isTvLayout) 20.dp else 14.dp)
                ) {
                    items(uiState.continueWatching, key = { "cw_${it.id}" }) { video ->
                        LiquidVideoPosterCard(
                            video = video,
                            onClick = { onPlayVideo(video, uiState.continueWatching) },
                            cardWidth = if (isTvLayout) 290.dp else 236.dp
                        )
                    }
                }
            }
        }

        // Local Device Media & Folders
        item {
            SectionHeader(
                title = stringResource(R.string.section_local_library),
                icon = Icons.Rounded.FolderOpen,
                trailingLabel = "${uiState.localVideos.size} items",
                modifier = Modifier.padding(horizontal = horizontalPad)
            )
            Spacer(modifier = Modifier.height(12.dp))

            if (uiState.localVideos.isEmpty()) {
                LiquidGlassSurface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = horizontalPad),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(20.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MovieFilter,
                            contentDescription = null,
                            tint = style.palette.primary,
                            modifier = Modifier.size(36.dp)
                        )
                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Text(
                                text = stringResource(R.string.empty_local_title),
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = stringResource(R.string.empty_local_subtitle),
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        if (isTvLayout) {
                            LiquidGlassPillButton(onClick = onImportFolder, accent = true) {
                                Text(stringResource(R.string.action_pick_folder))
                            }
                        }
                    }
                }
            } else if (isTvLayout) {
                LazyRow(
                    contentPadding = PaddingValues(horizontal = horizontalPad),
                    horizontalArrangement = Arrangement.spacedBy(20.dp)
                ) {
                    items(uiState.localVideos, key = { "loc_${it.id}" }) { video ->
                        LiquidVideoPosterCard(
                            video = video,
                            onClick = { onPlayVideo(video, uiState.localVideos) },
                            cardWidth = 280.dp
                        )
                    }
                }
            } else {
                Column(
                    modifier = Modifier.padding(horizontal = horizontalPad),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    uiState.localVideos.forEach { video ->
                        LiquidVideoListRow(
                            video = video,
                            onPlay = { onPlayVideo(video, uiState.localVideos) },
                            onToggleFavorite = { onToggleFavorite(video) },
                            onDelete = { onDeleteVideo(video) }
                        )
                    }
                }
            }
        }

        // Featured Open-Source Cinema Streams (Playable immediately!)
        if (uiState.curatedVideos.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_featured_streams),
                    icon = Icons.Rounded.Stream,
                    trailingLabel = "HD Ready",
                    modifier = Modifier.padding(horizontal = horizontalPad)
                )
                Spacer(modifier = Modifier.height(12.dp))
                LazyRow(
                    contentPadding = PaddingValues(horizontal = horizontalPad),
                    horizontalArrangement = Arrangement.spacedBy(if (isTvLayout) 20.dp else 14.dp)
                ) {
                    items(uiState.curatedVideos, key = { "cur_${it.id}" }) { video ->
                        LiquidVideoPosterCard(
                            video = video,
                            onClick = { onPlayVideo(video, uiState.curatedVideos) },
                            cardWidth = if (isTvLayout) 295.dp else 250.dp
                        )
                    }
                }
            }
        }

        // User Saved Network Streams
        if (uiState.streamVideos.isNotEmpty()) {
            item {
                SectionHeader(
                    title = stringResource(R.string.section_saved_streams),
                    icon = Icons.Rounded.Link,
                    modifier = Modifier.padding(horizontal = horizontalPad)
                )
                Spacer(modifier = Modifier.height(12.dp))
                if (isTvLayout) {
                    LazyRow(
                        contentPadding = PaddingValues(horizontal = horizontalPad),
                        horizontalArrangement = Arrangement.spacedBy(20.dp)
                    ) {
                        items(uiState.streamVideos, key = { "str_${it.id}" }) { video ->
                            LiquidVideoPosterCard(
                                video = video,
                                onClick = { onPlayVideo(video, uiState.streamVideos) },
                                cardWidth = 280.dp
                            )
                        }
                    }
                } else {
                    Column(
                        modifier = Modifier.padding(horizontal = horizontalPad),
                        verticalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        uiState.streamVideos.forEach { video ->
                            LiquidVideoListRow(
                                video = video,
                                onPlay = { onPlayVideo(video, uiState.streamVideos) },
                                onToggleFavorite = { onToggleFavorite(video) },
                                onDelete = { onDeleteVideo(video) }
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun StreamsScreen(
    uiState: VitroUiState,
    isTvLayout: Boolean,
    onPlayVideo: (VideoItemEntity, List<VideoItemEntity>) -> Unit,
    onOpenStreamDialog: () -> Unit,
    onToggleFavorite: (VideoItemEntity) -> Unit,
    onDeleteVideo: (VideoItemEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    var favoritesOnly by remember { mutableStateOf(false) }
    val allStreams = remember(uiState.streamVideos, uiState.curatedVideos, favoritesOnly) {
        val merged = uiState.streamVideos + uiState.curatedVideos
        if (favoritesOnly) merged.filter { it.isFavorite } else merged
    }
    val horizontalPad = if (isTvLayout) 36.dp else 18.dp

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("streams_screen"),
        contentPadding = PaddingValues(
            start = horizontalPad,
            end = horizontalPad,
            top = 18.dp,
            bottom = if (isTvLayout) 40.dp else 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Text(
                        text = "Network Streams",
                        style = MaterialTheme.typography.headlineMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "HLS (.m3u8), MPEG-DASH (.mpd), MP4, MKV & LAN streams",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                LiquidGlassPillButton(
                    onClick = onOpenStreamDialog,
                    accent = true,
                    modifier = Modifier.testTag("streams_add_url_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddLink,
                        contentDescription = null,
                        tint = style.palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(stringResource(R.string.action_add_stream))
                }
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassChip(
                    label = "All Streams",
                    selected = !favoritesOnly,
                    onClick = { favoritesOnly = false }
                )
                LiquidGlassChip(
                    label = "Favorites",
                    selected = favoritesOnly,
                    onClick = { favoritesOnly = true }
                )
            }
        }

        if (allStreams.isEmpty()) {
            item {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(24.dp)
                ) {
                    Text(
                        text = if (favoritesOnly) "Tap the heart on any stream to pin it here." else "No streams yet.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
        } else {
            items(allStreams, key = { "stream_item_${it.id}" }) { video ->
                LiquidVideoListRow(
                    video = video,
                    onPlay = { onPlayVideo(video, allStreams) },
                    onToggleFavorite = { onToggleFavorite(video) },
                    onDelete = { onDeleteVideo(video) }
                )
            }
        }
    }
}

@Composable
fun HistoryScreen(
    uiState: VitroUiState,
    isTvLayout: Boolean,
    onPlayVideo: (VideoItemEntity, List<VideoItemEntity>) -> Unit,
    onToggleFavorite: (VideoItemEntity) -> Unit,
    onClearHistory: () -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    val horizontalPad = if (isTvLayout) 36.dp else 18.dp

    LazyColumn(
        modifier = modifier
            .fillMaxSize()
            .testTag("history_screen"),
        contentPadding = PaddingValues(
            start = horizontalPad,
            end = horizontalPad,
            top = 18.dp,
            bottom = if (isTvLayout) 40.dp else 112.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Watch History",
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                if (uiState.historyVideos.isNotEmpty()) {
                    LiquidGlassPillButton(
                        onClick = onClearHistory,
                        modifier = Modifier.testTag("clear_history_button")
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

        if (uiState.historyVideos.isEmpty()) {
            item {
                LiquidGlassSurface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(28.dp)
                ) {
                    Column(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = null,
                            tint = style.palette.primary,
                            modifier = Modifier.size(42.dp)
                        )
                        Text(
                            text = stringResource(R.string.empty_history_title),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = stringResource(R.string.empty_history_subtitle),
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        } else {
            items(uiState.historyVideos, key = { "hist_${it.id}" }) { video ->
                LiquidVideoListRow(
                    video = video,
                    onPlay = { onPlayVideo(video, uiState.historyVideos) },
                    onToggleFavorite = { onToggleFavorite(video) }
                )
            }
        }
    }
}

@Composable
private fun SectionHeader(
    title: String,
    icon: ImageVector,
    trailingLabel: String? = null,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(10.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = style.palette.primary,
                modifier = Modifier.size(20.dp)
            )
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
        }
        if (trailingLabel != null) {
            Text(
                text = trailingLabel,
                style = MaterialTheme.typography.labelMedium,
                color = GlassWhite.copy(alpha = 0.62f)
            )
        }
    }
}
