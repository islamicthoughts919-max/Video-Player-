package com.example.ui.components

import android.graphics.Bitmap
import android.media.MediaMetadataRetriever
import android.net.Uri
import android.util.LruCache
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.Link
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Stream
import androidx.compose.material.icons.rounded.VideoFile
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.asImageBitmap
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.window.Dialog
import com.example.R
import com.example.data.local.VideoItemEntity
import com.example.data.local.VideoSourceType
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.LocalLiquidGlassStyle
import com.example.ui.theme.ObsidianVoid
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext

private object LocalThumbnailCache {
    val cache = LruCache<String, Bitmap>(24)
}

@Composable
fun VideoThumbnailArtwork(
    video: VideoItemEntity,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var localBitmap by remember(video.uri) {
        mutableStateOf(
            if (video.sourceType == VideoSourceType.LOCAL) {
                LocalThumbnailCache.cache.get(video.uri)
            } else {
                null
            }
        )
    }

    LaunchedEffect(video.uri, video.sourceType) {
        if (video.sourceType == VideoSourceType.LOCAL && localBitmap == null) {
            val extracted = withContext(Dispatchers.IO) {
                val retriever = MediaMetadataRetriever()
                try {
                    retriever.setDataSource(context, Uri.parse(video.uri))
                    retriever.getFrameAtTime(1_000_000L, MediaMetadataRetriever.OPTION_CLOSEST_SYNC)
                } catch (_: Throwable) {
                    null
                } finally {
                    runCatching { retriever.release() }
                }
            }
            if (extracted != null) {
                LocalThumbnailCache.cache.put(video.uri, extracted)
                localBitmap = extracted
            }
        }
    }

    val bmp = localBitmap
    if (bmp != null) {
        Image(
            bitmap = bmp.asImageBitmap(),
            contentDescription = video.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    } else {
        Image(
            painter = painterResource(id = artworkDrawableForKey(video.artworkKey)),
            contentDescription = video.title,
            contentScale = ContentScale.Crop,
            modifier = modifier
        )
    }
}

@Composable
fun FeaturedHeroBannerCard(
    video: VideoItemEntity,
    onPlayClick: () -> Unit,
    onOpenLocalClick: () -> Unit,
    onOpenUrlClick: () -> Unit,
    isTvLayout: Boolean,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    val bannerHeight = if (isTvLayout) 300.dp else 232.dp

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .testTag("featured_hero_card"),
        shape = RoundedCornerShape(30.dp),
        highlighted = true
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            VideoThumbnailArtwork(
                video = video,
                modifier = Modifier.fillMaxSize()
            )

            // Cinema vignette scrim for razor-sharp typography over artwork
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.88f),
                                ObsidianVoid.copy(alpha = 0.56f),
                                Color.Transparent
                            )
                        )
                    )
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Transparent,
                                ObsidianVoid.copy(alpha = 0.78f)
                            )
                        )
                    )
            )

            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(if (isTvLayout) 0.68f else 1f)
                    .padding(if (isTvLayout) 28.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Row(
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    GlassMetaBadge(
                        text = if (video.lastPositionMs > 3_000L) "CONTINUE WATCHING" else "FEATURED CINEMA",
                        accent = true
                    )
                    if (video.resolutionLabel.isNotBlank()) {
                        GlassMetaBadge(text = video.resolutionLabel)
                    }
                    if (video.codecLabel.isNotBlank()) {
                        GlassMetaBadge(text = video.codecLabel)
                    }
                }

                Text(
                    text = video.title,
                    style = if (isTvLayout) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                Text(
                    text = video.subtitle.ifBlank { "Hardware-accelerated Media3 playback with Liquid Glass optics" },
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )

                if (video.progressFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(0.6f)
                            .height(4.dp)
                            .clip(RoundedCornerShape(999.dp))
                            .background(GlassWhite.copy(alpha = 0.22f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(video.progressFraction)
                                .height(4.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(style.palette.accent, style.palette.primary)
                                    )
                                )
                        )
                    }
                }

                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassPillButton(
                        onClick = onPlayClick,
                        accent = true,
                        modifier = Modifier.testTag("hero_play_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = style.palette.primary,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = if (video.lastPositionMs > 3_000L) {
                                stringResource(R.string.action_resume)
                            } else {
                                stringResource(R.string.action_play_now)
                            },
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }

                    if (isTvLayout) {
                        LiquidGlassPillButton(
                            onClick = onOpenLocalClick,
                            modifier = Modifier.testTag("hero_open_local_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_pick_video),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                        LiquidGlassPillButton(
                            onClick = onOpenUrlClick,
                            modifier = Modifier.testTag("hero_open_url_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Link,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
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
}

@Composable
fun EmptyLibraryHeroCard(
    onOpenLocalClick: () -> Unit,
    onImportFolderClick: () -> Unit,
    onOpenUrlClick: () -> Unit,
    isTvLayout: Boolean,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    val bannerHeight = if (isTvLayout) 280.dp else 224.dp

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .height(bannerHeight)
            .testTag("empty_library_hero_card"),
        shape = RoundedCornerShape(30.dp),
        highlighted = true
    ) {
        Box(modifier = Modifier.fillMaxSize()) {
            Image(
                painter = painterResource(id = R.drawable.img_hero_cinema_1796414932612),
                contentDescription = null,
                contentScale = ContentScale.Crop,
                modifier = Modifier.fillMaxSize()
            )
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.horizontalGradient(
                            colors = listOf(
                                ObsidianVoid.copy(alpha = 0.90f),
                                ObsidianVoid.copy(alpha = 0.68f),
                                ObsidianVoid.copy(alpha = 0.32f)
                            )
                        )
                    )
            )
            Column(
                modifier = Modifier
                    .align(Alignment.BottomStart)
                    .fillMaxWidth(if (isTvLayout) 0.76f else 1f)
                    .padding(if (isTvLayout) 28.dp else 20.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                GlassMetaBadge(text = "VITROX LIQUID GLASS PLAYER", accent = true)
                Text(
                    text = "Your Cinema, Ready",
                    style = if (isTvLayout) MaterialTheme.typography.displaySmall else MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Open a video from your device, import a folder, or stream any HLS, DASH, MP4, or MKV URL.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 2,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassPillButton(
                        onClick = onOpenLocalClick,
                        accent = true,
                        modifier = Modifier.testTag("empty_hero_open_video_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.VideoFile,
                            contentDescription = null,
                            tint = style.palette.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_pick_video),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    LiquidGlassPillButton(
                        onClick = onOpenUrlClick,
                        modifier = Modifier.testTag("empty_hero_open_url_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Link,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = stringResource(R.string.action_add_stream),
                            style = MaterialTheme.typography.labelLarge
                        )
                    }
                    if (isTvLayout) {
                        LiquidGlassPillButton(
                            onClick = onImportFolderClick,
                            modifier = Modifier.testTag("empty_hero_import_folder_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FolderOpen,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(18.dp)
                            )
                            Text(
                                text = stringResource(R.string.action_pick_folder),
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
fun LiquidVideoPosterCard(
    video: VideoItemEntity,
    onClick: () -> Unit,
    cardWidth: Dp = 250.dp,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current

    LiquidGlassSurface(
        modifier = modifier
            .width(cardWidth)
            .testTag("video_poster_card_${video.id}"),
        shape = RoundedCornerShape(22.dp),
        onClick = onClick
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(topStart = 22.dp, topEnd = 22.dp))
            ) {
                VideoThumbnailArtwork(
                    video = video,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.verticalGradient(
                                colors = listOf(Color.Transparent, ObsidianVoid.copy(alpha = 0.72f))
                            )
                        )
                )

                // Source & resolution pill
                Row(
                    modifier = Modifier
                        .align(Alignment.TopStart)
                        .padding(10.dp),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (video.resolutionLabel.isNotBlank()) {
                        GlassMetaBadge(text = video.resolutionLabel)
                    }
                    if (video.sourceType == VideoSourceType.STREAM) {
                        GlassMetaBadge(text = "STREAM", accent = true)
                    }
                }

                // Duration monospace pill
                if (video.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(10.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(ObsidianVoid.copy(alpha = 0.72f))
                            .padding(horizontal = 8.dp, vertical = 4.dp)
                    ) {
                        Text(
                            text = formatDurationMs(video.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                // Luminous progress bar at bottom edge of poster
                if (video.progressFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(3.5.dp)
                            .background(GlassWhite.copy(alpha = 0.18f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(video.progressFraction)
                                .height(3.5.dp)
                                .background(
                                    Brush.horizontalGradient(
                                        listOf(style.palette.accent, style.palette.primary)
                                    )
                                )
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                verticalArrangement = Arrangement.spacedBy(3.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = video.subtitle.ifBlank { video.folderName },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun LiquidVideoListRow(
    video: VideoItemEntity,
    onPlay: () -> Unit,
    onToggleFavorite: () -> Unit,
    onDelete: (() -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("video_row_card_${video.id}"),
        shape = RoundedCornerShape(22.dp),
        onClick = onPlay,
        contentPadding = PaddingValues(12.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Box(
                modifier = Modifier
                    .width(124.dp)
                    .aspectRatio(16f / 9f)
                    .clip(RoundedCornerShape(14.dp))
            ) {
                VideoThumbnailArtwork(
                    video = video,
                    modifier = Modifier.fillMaxSize()
                )
                Box(
                    modifier = Modifier
                        .align(Alignment.Center)
                        .size(34.dp)
                        .clip(CircleShape)
                        .background(ObsidianVoid.copy(alpha = 0.58f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PlayArrow,
                        contentDescription = null,
                        tint = style.palette.primary,
                        modifier = Modifier.size(20.dp)
                    )
                }
                if (video.durationMs > 0L) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomEnd)
                            .padding(6.dp)
                            .clip(RoundedCornerShape(6.dp))
                            .background(ObsidianVoid.copy(alpha = 0.78f))
                            .padding(horizontal = 6.dp, vertical = 2.dp)
                    ) {
                        Text(
                            text = formatDurationMs(video.durationMs),
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
                if (video.progressFraction > 0.01f) {
                    Box(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .fillMaxWidth()
                            .height(3.dp)
                            .background(GlassWhite.copy(alpha = 0.2f))
                    ) {
                        Box(
                            modifier = Modifier
                                .fillMaxWidth(video.progressFraction)
                                .height(3.dp)
                                .background(style.palette.primary)
                        )
                    }
                }
            }

            Column(
                modifier = Modifier.weight(1f),
                verticalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Text(
                    text = video.title,
                    style = MaterialTheme.typography.titleMedium,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = video.subtitle.ifBlank { video.folderName },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Row(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = if (video.sourceType == VideoSourceType.LOCAL) {
                            Icons.Rounded.VideoFile
                        } else {
                            Icons.Rounded.Stream
                        },
                        contentDescription = null,
                        tint = style.palette.primary,
                        modifier = Modifier.size(14.dp)
                    )
                    val meta = listOfNotNull(
                        video.resolutionLabel.takeIf { it.isNotBlank() },
                        video.codecLabel.takeIf { it.isNotBlank() },
                        if (video.lastPositionMs > 3_000L) "At ${formatDurationMs(video.lastPositionMs)}" else null
                    ).joinToString(" • ")
                    Text(
                        text = meta.ifBlank { video.sourceType.name },
                        style = MaterialTheme.typography.labelSmall,
                        color = style.palette.primary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                LiquidGlassIconButton(
                    icon = if (video.isFavorite) Icons.Rounded.Favorite else Icons.Rounded.FavoriteBorder,
                    contentDescription = stringResource(R.string.cd_favorite),
                    onClick = onToggleFavorite,
                    size = 48.dp,
                    iconSize = 20.dp,
                    highlighted = video.isFavorite
                )
                if (onDelete != null) {
                    LiquidGlassIconButton(
                        icon = Icons.Rounded.DeleteOutline,
                        contentDescription = stringResource(R.string.cd_delete),
                        onClick = onDelete,
                        size = 48.dp,
                        iconSize = 20.dp
                    )
                }
            }
        }
    }
}

@Composable
fun GlassMetaBadge(
    text: String,
    accent: Boolean = false
) {
    val style = LocalLiquidGlassStyle.current
    Box(
        modifier = Modifier
            .clip(RoundedCornerShape(999.dp))
            .background(
                if (accent) style.palette.accent.copy(alpha = 0.28f)
                else ObsidianVoid.copy(alpha = 0.65f)
            )
            .padding(horizontal = 9.dp, vertical = 4.dp)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            color = if (accent) style.palette.primary else MaterialTheme.colorScheme.onSurface
        )
    }
}

@Composable
fun AddStreamGlassDialog(
    onDismiss: () -> Unit,
    onConfirm: (url: String, title: String?) -> Unit
) {
    val style = LocalLiquidGlassStyle.current
    var urlInput by remember { mutableStateOf("") }
    var titleInput by remember { mutableStateOf("") }
    var showError by remember { mutableStateOf(false) }

    val fieldColors = OutlinedTextFieldDefaults.colors(
        focusedBorderColor = style.palette.primary,
        unfocusedBorderColor = GlassWhite.copy(alpha = 0.24f),
        focusedTextColor = MaterialTheme.colorScheme.onSurface,
        unfocusedTextColor = MaterialTheme.colorScheme.onSurface,
        focusedLabelColor = style.palette.primary,
        unfocusedLabelColor = MaterialTheme.colorScheme.onSurfaceVariant,
        cursorColor = style.palette.primary
    )

    Dialog(onDismissRequest = onDismiss) {
        LiquidGlassSurface(
            modifier = Modifier
                .fillMaxWidth()
                .testTag("add_stream_dialog"),
            shape = RoundedCornerShape(28.dp),
            highlighted = true,
            contentPadding = PaddingValues(22.dp)
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                Text(
                    text = stringResource(R.string.dialog_stream_title),
                    style = MaterialTheme.typography.headlineMedium,
                    color = MaterialTheme.colorScheme.onSurface
                )

                OutlinedTextField(
                    value = urlInput,
                    onValueChange = {
                        urlInput = it
                        showError = false
                    },
                    label = { Text(stringResource(R.string.dialog_stream_url_label)) },
                    placeholder = { Text("https://example.com/stream.m3u8") },
                    singleLine = true,
                    isError = showError,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_url_input")
                )

                if (showError) {
                    Text(
                        text = stringResource(R.string.error_invalid_url),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }

                OutlinedTextField(
                    value = titleInput,
                    onValueChange = { titleInput = it },
                    label = { Text(stringResource(R.string.dialog_stream_name_label)) },
                    singleLine = true,
                    colors = fieldColors,
                    shape = RoundedCornerShape(16.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("stream_title_input")
                )

                Spacer(modifier = Modifier.height(4.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    LiquidGlassPillButton(
                        onClick = onDismiss,
                        modifier = Modifier.testTag("stream_dialog_cancel")
                    ) {
                        Text(stringResource(R.string.dialog_cancel))
                    }
                    Spacer(modifier = Modifier.width(10.dp))
                    LiquidGlassPillButton(
                        onClick = {
                            val trimmed = urlInput.trim()
                            val valid = trimmed.startsWith("http://", true) ||
                                trimmed.startsWith("https://", true) ||
                                trimmed.startsWith("rtsp://", true)
                            if (valid) {
                                onConfirm(trimmed, titleInput.trim().ifBlank { null })
                            } else {
                                showError = true
                            }
                        },
                        accent = true,
                        modifier = Modifier.testTag("stream_dialog_play")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PlayArrow,
                            contentDescription = null,
                            tint = style.palette.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(stringResource(R.string.dialog_stream_play))
                    }
                }
            }
        }
    }
}
