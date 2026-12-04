package com.example.ui.player

import android.app.Activity
import android.content.Context
import android.content.pm.ActivityInfo
import android.media.AudioManager
import android.net.Uri
import android.os.Build
import android.view.KeyEvent as AndroidKeyEvent
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.annotation.OptIn
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.focusable
import androidx.compose.foundation.gestures.detectDragGestures
import androidx.compose.foundation.gestures.detectHorizontalDragGestures
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.VolumeUp
import androidx.compose.material.icons.rounded.AspectRatio
import androidx.compose.material.icons.rounded.Brightness6
import androidx.compose.material.icons.rounded.FastForward
import androidx.compose.material.icons.rounded.FastRewind
import androidx.compose.material.icons.rounded.Forward10
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.LockOpen
import androidx.compose.material.icons.rounded.Pause
import androidx.compose.material.icons.rounded.PictureInPictureAlt
import androidx.compose.material.icons.rounded.PlayArrow
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.Replay10
import androidx.compose.material.icons.rounded.ScreenRotation
import androidx.compose.material.icons.rounded.SkipNext
import androidx.compose.material.icons.rounded.SkipPrevious
import androidx.compose.material.icons.rounded.Speed
import androidx.compose.material.icons.rounded.Subtitles
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableFloatStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.graphicsLayer
import androidx.compose.ui.input.key.KeyEventType
import androidx.compose.ui.input.key.onPreviewKeyEvent
import androidx.compose.ui.input.key.type
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.layout.onSizeChanged
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.IntSize
import androidx.compose.ui.unit.dp
import androidx.compose.ui.viewinterop.AndroidView
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.core.view.WindowInsetsControllerCompat
import androidx.media3.common.C
import androidx.media3.common.MediaItem
import androidx.media3.common.MimeTypes
import androidx.media3.common.PlaybackException
import androidx.media3.common.Player
import androidx.media3.common.TrackSelectionOverride
import androidx.media3.common.Tracks
import androidx.media3.common.util.UnstableApi
import androidx.media3.exoplayer.ExoPlayer
import androidx.media3.ui.AspectRatioFrameLayout
import androidx.media3.ui.PlayerView
import com.example.R
import com.example.data.local.VideoItemEntity
import com.example.data.preferences.PlayerSettings
import com.example.data.preferences.VideoAspectMode
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassPillButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.components.formatDurationMs
import com.example.ui.theme.GlassWhite
import com.example.ui.theme.LocalLiquidGlassStyle
import java.util.Locale
import kotlin.math.abs
import kotlinx.coroutines.delay

@OptIn(UnstableApi::class)
@Composable
fun VitroPlayerScreen(
    video: VideoItemEntity,
    playlist: List<VideoItemEntity>,
    settings: PlayerSettings,
    isInPipMode: Boolean,
    onSelectVideo: (VideoItemEntity) -> Unit,
    onSaveProgress: (Long, Long, Long, String, String) -> Unit,
    onAttachSubtitle: (Long, Uri) -> Unit,
    onEnterPip: () -> Unit,
    onExitPlayer: () -> Unit
) {
    val context = LocalContext.current
    val activity = context as? Activity
    val style = LocalLiquidGlassStyle.current

    val audioManager = remember {
        context.getSystemService(Context.AUDIO_SERVICE) as AudioManager
    }

    val exoPlayer = remember(context) {
        ExoPlayer.Builder(context)
            .setSeekBackIncrementMs(settings.seekStepSeconds * 1000L)
            .setSeekForwardIncrementMs(settings.seekStepSeconds * 1000L)
            .build()
    }

    var isPlaying by remember { mutableStateOf(true) }
    var isBuffering by remember { mutableStateOf(true) }
    var playbackError by remember { mutableStateOf<String?>(null) }
    var currentPosMs by remember { mutableLongStateOf(video.lastPositionMs) }
    var bufferedPosMs by remember { mutableLongStateOf(0L) }
    var durationMs by remember { mutableLongStateOf(video.durationMs) }
    var showRemainingTime by remember { mutableStateOf(false) }

    var controlsVisible by remember { mutableStateOf(true) }
    var isLocked by remember { mutableStateOf(false) }
    var showStats by remember { mutableStateOf(false) }
    var activePanel by remember { mutableStateOf(PlayerPanel.NONE) }
    var lastInteractionTick by remember { mutableLongStateOf(System.currentTimeMillis()) }

    var playbackSpeed by remember { mutableFloatStateOf(1.0f) }
    var isBoost2xActive by remember { mutableStateOf(false) }
    var aspectMode by remember { mutableStateOf(settings.defaultAspectMode) }
    var repeatMode by remember { mutableStateOf(RepeatPlayMode.OFF) }
    var abLoop by remember { mutableStateOf(AbLoopState()) }
    var opticsFilter by remember { mutableStateOf(VideoOpticsFilter()) }
    var sleepTimerSec by remember { mutableStateOf<Int?>(null) }

    var audioTracks by remember { mutableStateOf<List<TrackOption>>(emptyList()) }
    var subtitleTracks by remember { mutableStateOf<List<TrackOption>>(emptyList()) }
    var stats by remember { mutableStateOf(MpvTechnicalStats()) }
    var gestureFeedback by remember { mutableStateOf<GestureFeedback?>(null) }
    var containerSize by remember { mutableStateOf(IntSize.Zero) }

    val rootFocusRequester = remember { FocusRequester() }
    val currentIndex = remember(video.id, playlist) {
        playlist.indexOfFirst { it.id == video.id }
    }
    val hasPrev = currentIndex > 0
    val hasNext = currentIndex >= 0 && currentIndex < playlist.lastIndex

    fun pokeHud() {
        lastInteractionTick = System.currentTimeMillis()
    }

    fun buildMediaItem(item: VideoItemEntity, externalSubUri: Uri?): MediaItem {
        val builder = MediaItem.Builder()
            .setUri(Uri.parse(item.uri))
        val subUri = externalSubUri ?: item.externalSubtitleUri?.let { Uri.parse(it) }
        if (subUri != null) {
            val mime = if (subUri.toString().endsWith(".vtt", ignoreCase = true)) {
                MimeTypes.TEXT_VTT
            } else {
                MimeTypes.APPLICATION_SUBRIP
            }
            val subConfig = MediaItem.SubtitleConfiguration.Builder(subUri)
                .setMimeType(mime)
                .setSelectionFlags(C.SELECTION_FLAG_DEFAULT)
                .setLabel("External Subtitle")
                .build()
            builder.setSubtitleConfigurations(listOf(subConfig))
        }
        return builder.build()
    }

    val subtitlePicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) {
            onAttachSubtitle(video.id, uri)
            val resumePos = exoPlayer.currentPosition
            val shouldPlay = exoPlayer.playWhenReady
            exoPlayer.setMediaItem(buildMediaItem(video, uri))
            exoPlayer.prepare()
            exoPlayer.seekTo(resumePos)
            exoPlayer.playWhenReady = shouldPlay
        }
    }

    // Immersive full-screen bars while playing
    DisposableEffect(activity) {
        val window = activity?.window
        val controller = window?.let { WindowCompat.getInsetsController(it, it.decorView) }
        controller?.systemBarsBehavior =
            WindowInsetsControllerCompat.BEHAVIOR_SHOW_TRANSIENT_BARS_BY_SWIPE
        controller?.hide(WindowInsetsCompat.Type.systemBars())
        window?.addFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
        onDispose {
            controller?.show(WindowInsetsCompat.Type.systemBars())
            window?.clearFlags(android.view.WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON)
            activity?.requestedOrientation = ActivityInfo.SCREEN_ORIENTATION_UNSPECIFIED
        }
    }

    // Load video into Media3 ExoPlayer whenever active video changes
    LaunchedEffect(video.id, video.uri) {
        playbackError = null
        abLoop = AbLoopState()
        val mediaItem = buildMediaItem(video, null)
        exoPlayer.setMediaItem(mediaItem)
        exoPlayer.prepare()
        if (settings.autoResume && video.lastPositionMs > 3_000L) {
            exoPlayer.seekTo(video.lastPositionMs)
        }
        exoPlayer.setPlaybackSpeed(playbackSpeed)
        exoPlayer.playWhenReady = true
        runCatching { rootFocusRequester.requestFocus() }
    }

    // Listen to ExoPlayer events & track changes
    DisposableEffect(exoPlayer, video.id) {
        val listener = object : Player.Listener {
            override fun onIsPlayingChanged(playing: Boolean) {
                isPlaying = playing
            }

            override fun onPlaybackStateChanged(playbackState: Int) {
                isBuffering = playbackState == Player.STATE_BUFFERING
                if (playbackState == Player.STATE_READY) {
                    durationMs = exoPlayer.duration.coerceAtLeast(0L)
                    playbackError = null
                } else if (playbackState == Player.STATE_ENDED) {
                    when (repeatMode) {
                        RepeatPlayMode.ONE -> {
                            exoPlayer.seekTo(0L)
                            exoPlayer.playWhenReady = true
                        }
                        RepeatPlayMode.ALL -> {
                            if (hasNext) {
                                onSelectVideo(playlist[currentIndex + 1])
                            } else if (playlist.isNotEmpty()) {
                                onSelectVideo(playlist.first())
                            }
                        }
                        RepeatPlayMode.OFF -> {
                            controlsVisible = true
                        }
                    }
                }
            }

            override fun onPlayerError(error: PlaybackException) {
                isBuffering = false
                playbackError = error.localizedMessage ?: "Unable to play this video source."
                controlsVisible = true
            }

            override fun onTracksChanged(tracks: Tracks) {
                val parsedAudio = mutableListOf<TrackOption>()
                val parsedSubs = mutableListOf<TrackOption>()
                var anySubSelected = false

                tracks.groups.forEachIndexed { groupIdx, group ->
                    if (group.type == C.TRACK_TYPE_AUDIO) {
                        for (tIdx in 0 until group.length) {
                            val fmt = group.getTrackFormat(tIdx)
                            val lang = fmt.language?.uppercase(Locale.US) ?: "Track ${parsedAudio.size + 1}"
                            val channels = if (fmt.channelCount > 0) "${fmt.channelCount}ch" else ""
                            val label = listOfNotNull(
                                fmt.label?.takeIf { it.isNotBlank() } ?: lang,
                                channels.takeIf { it.isNotBlank() }
                            ).joinToString(" • ")
                            parsedAudio.add(
                                TrackOption(
                                    id = "a_${groupIdx}_$tIdx",
                                    label = label,
                                    language = lang,
                                    groupIndex = groupIdx,
                                    trackIndex = tIdx,
                                    isSelected = group.isTrackSelected(tIdx)
                                )
                            )
                        }
                    } else if (group.type == C.TRACK_TYPE_TEXT) {
                        for (tIdx in 0 until group.length) {
                            val fmt = group.getTrackFormat(tIdx)
                            val isSel = group.isTrackSelected(tIdx)
                            if (isSel) anySubSelected = true
                            val label = fmt.label?.takeIf { it.isNotBlank() }
                                ?: fmt.language?.uppercase(Locale.US)
                                ?: "Subtitle ${parsedSubs.size + 1}"
                            parsedSubs.add(
                                TrackOption(
                                    id = "s_${groupIdx}_$tIdx",
                                    label = label,
                                    language = fmt.language.orEmpty(),
                                    groupIndex = groupIdx,
                                    trackIndex = tIdx,
                                    isSelected = isSel
                                )
                            )
                        }
                    }
                }
                audioTracks = parsedAudio
                subtitleTracks = listOf(
                    TrackOption(
                        id = "s_off",
                        label = "Off",
                        language = "",
                        groupIndex = -1,
                        trackIndex = -1,
                        isSelected = !anySubSelected,
                        isOffOption = true
                    )
                ) + parsedSubs
            }
        }
        exoPlayer.addListener(listener)
        onDispose {
            val vf = exoPlayer.videoFormat
            val res = vf?.let { if (it.height > 0) "${it.height}p" else "" }.orEmpty()
            val codec = vf?.sampleMimeType?.substringAfter('/')?.uppercase(Locale.US).orEmpty()
            onSaveProgress(
                video.id,
                exoPlayer.currentPosition.coerceAtLeast(0L),
                exoPlayer.duration.coerceAtLeast(0L),
                res,
                codec
            )
            exoPlayer.removeListener(listener)
        }
    }

    // Release ExoPlayer when leaving player screen
    DisposableEffect(Unit) {
        onDispose {
            exoPlayer.release()
        }
    }

    // Poll playback position, A-B loop, stats, and auto-save progress
    LaunchedEffect(exoPlayer, video.id, abLoop, aspectMode, playbackSpeed, isBoost2xActive) {
        var saveCounter = 0
        while (true) {
            val pos = exoPlayer.currentPosition.coerceAtLeast(0L)
            val dur = exoPlayer.duration.coerceAtLeast(0L)
            val buf = exoPlayer.bufferedPosition.coerceAtLeast(pos)
            currentPosMs = pos
            if (dur > 0L) durationMs = dur
            bufferedPosMs = buf

            // Enforce mpv A-B Loop
            val pointA = abLoop.pointAMs
            val pointB = abLoop.pointBMs
            if (pointA != null && pointB != null && pos >= pointB) {
                exoPlayer.seekTo(pointA)
            }

            // Update Stats for Nerds telemetry
            val vf = exoPlayer.videoFormat
            val af = exoPlayer.audioFormat
            stats = MpvTechnicalStats(
                resolution = if (vf != null && vf.width > 0) "${vf.width}×${vf.height}" else "—",
                videoCodec = vf?.codecs ?: vf?.sampleMimeType?.substringAfter('/')?.uppercase(Locale.US) ?: "—",
                frameRate = if (vf != null && vf.frameRate > 0f) {
                    String.format(Locale.US, "%.2f fps", vf.frameRate)
                } else "—",
                videoBitrate = if (vf != null && vf.bitrate > 0) {
                    String.format(Locale.US, "%.2f Mbps", vf.bitrate / 1_000_000f)
                } else "Auto",
                audioCodec = af?.codecs ?: af?.sampleMimeType?.substringAfter('/')?.uppercase(Locale.US) ?: "—",
                audioChannels = if (af != null && af.channelCount > 0) "${af.channelCount} ch" else "—",
                bufferAheadSec = ((buf - pos).coerceAtLeast(0L)) / 1000f,
                speed = if (isBoost2xActive) 2.0f else playbackSpeed,
                aspectMode = aspectMode
            )

            saveCounter++
            if (saveCounter >= 20 && dur > 0L) {
                saveCounter = 0
                val res = vf?.let { if (it.height > 0) "${it.height}p" else "" }.orEmpty()
                val codec = vf?.sampleMimeType?.substringAfter('/')?.uppercase(Locale.US).orEmpty()
                onSaveProgress(video.id, pos, dur, res, codec)
            }
            delay(250L)
        }
    }

    // Sleep timer countdown
    LaunchedEffect(sleepTimerSec != null) {
        while (sleepTimerSec != null) {
            delay(1000L)
            val current = sleepTimerSec ?: break
            if (current <= 1) {
                sleepTimerSec = null
                exoPlayer.pause()
                controlsVisible = true
            } else {
                sleepTimerSec = current - 1
            }
        }
    }

    // Auto-hide HUD after inactivity
    LaunchedEffect(controlsVisible, lastInteractionTick, isPlaying, activePanel, isLocked) {
        if (controlsVisible && isPlaying && activePanel == PlayerPanel.NONE && !isLocked) {
            delay(3800L)
            controlsVisible = false
        }
    }

    // Auto-clear transient quick-skip feedback
    LaunchedEffect(gestureFeedback) {
        if (gestureFeedback is GestureFeedback.QuickSkip) {
            delay(850L)
            gestureFeedback = null
        }
    }

    BackHandler {
        when {
            activePanel != PlayerPanel.NONE -> activePanel = PlayerPanel.NONE
            isLocked -> {
                controlsVisible = true
                pokeHud()
            }
            controlsVisible && style.isTvMode -> controlsVisible = false
            else -> onExitPlayer()
        }
    }

    val effectiveScale = if (aspectMode == VideoAspectMode.ZOOM_125) 1.25f else 1f
    val resizeMode = when (aspectMode) {
        VideoAspectMode.FIT -> AspectRatioFrameLayout.RESIZE_MODE_FIT
        VideoAspectMode.CROP -> AspectRatioFrameLayout.RESIZE_MODE_ZOOM
        VideoAspectMode.STRETCH -> AspectRatioFrameLayout.RESIZE_MODE_FILL
        VideoAspectMode.ZOOM_125 -> AspectRatioFrameLayout.RESIZE_MODE_FIT
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Color.Black)
            .focusRequester(rootFocusRequester)
            .focusable()
            .onSizeChanged { containerSize = it }
            .onPreviewKeyEvent { keyEvent ->
                if (keyEvent.type != KeyEventType.KeyDown) return@onPreviewKeyEvent false
                val code = keyEvent.nativeKeyEvent.keyCode
                when (code) {
                    AndroidKeyEvent.KEYCODE_MEDIA_PLAY_PAUSE,
                    AndroidKeyEvent.KEYCODE_SPACE -> {
                        if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                        controlsVisible = true
                        pokeHud()
                        true
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_CENTER,
                    AndroidKeyEvent.KEYCODE_ENTER -> {
                        if (!controlsVisible) {
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            controlsVisible = true
                            pokeHud()
                            true
                        } else {
                            pokeHud()
                            false // let focused Compose button handle click!
                        }
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_LEFT,
                    AndroidKeyEvent.KEYCODE_MEDIA_REWIND -> {
                        if (!controlsVisible || code == AndroidKeyEvent.KEYCODE_MEDIA_REWIND) {
                            val stepMs = settings.seekStepSeconds * 1000L
                            exoPlayer.seekTo((exoPlayer.currentPosition - stepMs).coerceAtLeast(0L))
                            gestureFeedback = GestureFeedback.QuickSkip(-settings.seekStepSeconds)
                            pokeHud()
                            true
                        } else {
                            pokeHud()
                            false
                        }
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_RIGHT,
                    AndroidKeyEvent.KEYCODE_MEDIA_FAST_FORWARD -> {
                        if (!controlsVisible || code == AndroidKeyEvent.KEYCODE_MEDIA_FAST_FORWARD) {
                            val stepMs = settings.seekStepSeconds * 1000L
                            val target = (exoPlayer.currentPosition + stepMs).coerceAtMost(durationMs.coerceAtLeast(0L))
                            exoPlayer.seekTo(target)
                            gestureFeedback = GestureFeedback.QuickSkip(settings.seekStepSeconds)
                            pokeHud()
                            true
                        } else {
                            pokeHud()
                            false
                        }
                    }
                    AndroidKeyEvent.KEYCODE_DPAD_UP,
                    AndroidKeyEvent.KEYCODE_DPAD_DOWN -> {
                        if (!controlsVisible) {
                            controlsVisible = true
                            pokeHud()
                            true
                        } else {
                            pokeHud()
                            false
                        }
                    }
                    else -> false
                }
            }
            .testTag("vitro_player_screen")
    ) {
        // Real Media3 Video Surface
        AndroidView(
            factory = { ctx ->
                PlayerView(ctx).apply {
                    player = exoPlayer
                    useController = false
                    setShowBuffering(PlayerView.SHOW_BUFFERING_NEVER)
                    keepScreenOn = true
                }
            },
            update = { view ->
                if (view.player !== exoPlayer) view.player = exoPlayer
                view.resizeMode = resizeMode
            },
            modifier = Modifier
                .fillMaxSize()
                .graphicsLayer {
                    scaleX = effectiveScale
                    scaleY = effectiveScale
                }
        )

        // Real-time mpv Visual Optics Overlays (Night Dimmer + Cinema Warmth)
        if (opticsFilter.nightDimmer > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color.Black.copy(alpha = opticsFilter.nightDimmer))
            )
        }
        if (opticsFilter.cinemaWarmth > 0.01f) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(Color(0xFFFF9E44).copy(alpha = opticsFilter.cinemaWarmth))
            )
        }

        // mpvEx Touch Gesture Layer (disabled in PiP or while side panel open)
        if (!isInPipMode && activePanel == PlayerPanel.NONE) {
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .pointerInput(isLocked, settings.doubleTapSeekEnabled, settings.longPressBoostEnabled) {
                        detectTapGestures(
                            onTap = {
                                controlsVisible = !controlsVisible
                                pokeHud()
                            },
                            onDoubleTap = { offset ->
                                if (isLocked || !settings.doubleTapSeekEnabled) return@detectTapGestures
                                val isRight = offset.x > size.width / 2f
                                val deltaSec = if (isRight) settings.seekStepSeconds else -settings.seekStepSeconds
                                val target = (exoPlayer.currentPosition + deltaSec * 1000L)
                                    .coerceIn(0L, durationMs.coerceAtLeast(0L))
                                exoPlayer.seekTo(target)
                                gestureFeedback = GestureFeedback.QuickSkip(deltaSec)
                                pokeHud()
                            },
                            onLongPress = {
                                if (isLocked || !settings.longPressBoostEnabled) return@detectTapGestures
                                isBoost2xActive = true
                                exoPlayer.setPlaybackSpeed(2.0f)
                                gestureFeedback = GestureFeedback.SpeedBoost2x
                            },
                            onPress = {
                                tryAwaitRelease()
                                if (isBoost2xActive) {
                                    isBoost2xActive = false
                                    exoPlayer.setPlaybackSpeed(playbackSpeed)
                                    if (gestureFeedback == GestureFeedback.SpeedBoost2x) {
                                        gestureFeedback = null
                                    }
                                }
                            }
                        )
                    }
                    .pointerInput(isLocked, settings.gesturesEnabled, durationMs) {
                        if (isLocked || !settings.gesturesEnabled) return@pointerInput
                        var dragMode = 0 // 0=none, 1=brightness, 2=volume, 3=seek
                        var startBrightness = 0.5f
                        var startVolume = 0.5f
                        var startPos = 0L
                        var cumulativeX = 0f
                        var cumulativeY = 0f

                        detectDragGestures(
                            onDragStart = { startOffset ->
                                dragMode = 0
                                cumulativeX = 0f
                                cumulativeY = 0f
                                startPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                                val winAttrs = activity?.window?.attributes
                                startBrightness = (winAttrs?.screenBrightness ?: -1f)
                                    .let { if (it < 0f) 0.5f else it }
                                val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                    .coerceAtLeast(1)
                                startVolume = audioManager.getStreamVolume(AudioManager.STREAM_MUSIC)
                                    .toFloat() / maxVol.toFloat()
                                // Track side for vertical gesture
                                dragMode = if (startOffset.x < size.width * 0.5f) -1 else -2
                            },
                            onDragEnd = {
                                if (dragMode == 3) {
                                    val preview = gestureFeedback as? GestureFeedback.SeekPreview
                                    if (preview != null) {
                                        exoPlayer.seekTo(preview.targetMs)
                                    }
                                }
                                dragMode = 0
                                gestureFeedback = null
                            },
                            onDragCancel = {
                                dragMode = 0
                                gestureFeedback = null
                            },
                            onDrag = { change, dragAmount ->
                                change.consume()
                                cumulativeX += dragAmount.x
                                cumulativeY += dragAmount.y
                                if (dragMode < 0 && (abs(cumulativeX) > 22f || abs(cumulativeY) > 22f)) {
                                    dragMode = if (abs(cumulativeX) > abs(cumulativeY)) {
                                        3
                                    } else if (dragMode == -1) {
                                        1
                                    } else {
                                        2
                                    }
                                }
                                when (dragMode) {
                                    1 -> {
                                        val delta = -cumulativeY / (size.height.coerceAtLeast(1) * 0.65f)
                                        val next = (startBrightness + delta).coerceIn(0.02f, 1f)
                                        activity?.window?.let { win ->
                                            val lp = win.attributes
                                            lp.screenBrightness = next
                                            win.attributes = lp
                                        }
                                        gestureFeedback = GestureFeedback.Brightness(next)
                                    }
                                    2 -> {
                                        val delta = -cumulativeY / (size.height.coerceAtLeast(1) * 0.65f)
                                        val next = (startVolume + delta).coerceIn(0f, 1f)
                                        val maxVol = audioManager.getStreamMaxVolume(AudioManager.STREAM_MUSIC)
                                            .coerceAtLeast(1)
                                        audioManager.setStreamVolume(
                                            AudioManager.STREAM_MUSIC,
                                            (next * maxVol).toInt().coerceIn(0, maxVol),
                                            0
                                        )
                                        gestureFeedback = GestureFeedback.Volume(next)
                                    }
                                    3 -> {
                                        val width = size.width.coerceAtLeast(1).toFloat()
                                        val seekDeltaMs = ((cumulativeX / width) * 90_000f).toLong()
                                        val target = (startPos + seekDeltaMs)
                                            .coerceIn(0L, durationMs.coerceAtLeast(0L))
                                        gestureFeedback = GestureFeedback.SeekPreview(
                                            targetMs = target,
                                            deltaMs = target - startPos
                                        )
                                    }
                                }
                            }
                        )
                    }
            )
        }

        // Buffering liquid glass spinner
        if (isBuffering && playbackError == null && !isInPipMode) {
            LiquidGlassSurface(
                modifier = Modifier.align(Alignment.Center),
                shape = RoundedCornerShape(999.dp),
                contentPadding = PaddingValues(18.dp)
            ) {
                CircularProgressIndicator(
                    color = style.palette.primary,
                    strokeWidth = 3.dp,
                    modifier = Modifier.size(34.dp)
                )
            }
        }

        // Error card
        if (playbackError != null && !isInPipMode) {
            LiquidGlassSurface(
                modifier = Modifier
                    .align(Alignment.Center)
                    .padding(24.dp)
                    .widthIn(max = 420.dp),
                shape = RoundedCornerShape(24.dp),
                highlighted = true,
                contentPadding = PaddingValues(20.dp)
            ) {
                Column(
                    verticalArrangement = Arrangement.spacedBy(12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Text(
                        text = "Playback Error",
                        style = MaterialTheme.typography.titleLarge,
                        color = MaterialTheme.colorScheme.error
                    )
                    Text(
                        text = playbackError.orEmpty(),
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        LiquidGlassPillButton(
                            onClick = {
                                playbackError = null
                                exoPlayer.prepare()
                                exoPlayer.play()
                            },
                            accent = true
                        ) {
                            Text("Retry", style = MaterialTheme.typography.labelLarge)
                        }
                        LiquidGlassPillButton(onClick = onExitPlayer) {
                            Text("Back", style = MaterialTheme.typography.labelLarge)
                        }
                    }
                }
            }
        }

        // Gesture & 2x Boost Floating Liquid Glass HUD Indicator
        AnimatedVisibility(
            visible = gestureFeedback != null && !isInPipMode,
            enter = fadeIn() + scaleIn(initialScale = 0.92f),
            exit = fadeOut() + scaleOut(targetScale = 0.92f),
            modifier = Modifier
                .align(Alignment.TopCenter)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(top = 84.dp)
        ) {
            gestureFeedback?.let { feedback ->
                GestureFeedbackGlassPill(feedback = feedback)
            }
        }

        // mpv-style Stats for Nerds Overlay
        AnimatedVisibility(
            visible = showStats && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.TopStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(start = 18.dp, top = 84.dp)
        ) {
            MpvStatsOverlayCard(stats = stats, abLoop = abLoop)
        }

        // Screen Locked Minimal Unlock Pill
        AnimatedVisibility(
            visible = isLocked && controlsVisible && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier
                .align(Alignment.CenterStart)
                .windowInsetsPadding(WindowInsets.safeDrawing)
                .padding(24.dp)
        ) {
            LiquidGlassPillButton(
                onClick = {
                    isLocked = false
                    pokeHud()
                },
                accent = true,
                modifier = Modifier.testTag("unlock_player_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.LockOpen,
                    contentDescription = stringResource(R.string.cd_unlock_screen),
                    tint = style.palette.primary
                )
                Text(
                    text = "Unlock Controls",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }

        // Main Floating Liquid Glass Player HUD
        AnimatedVisibility(
            visible = controlsVisible && !isLocked && !isInPipMode,
            enter = fadeIn(),
            exit = fadeOut(),
            modifier = Modifier.fillMaxSize()
        ) {
            val tvOverscanH = if (style.isTvMode) 44.dp else 16.dp
            val tvOverscanV = if (style.isTvMode) 26.dp else 14.dp

            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .background(
                        Brush.verticalGradient(
                            colors = listOf(
                                Color.Black.copy(alpha = 0.62f),
                                Color.Transparent,
                                Color.Transparent,
                                Color.Black.copy(alpha = 0.72f)
                            )
                        )
                    )
                    .windowInsetsPadding(WindowInsets.safeDrawing)
                    .padding(horizontal = tvOverscanH, vertical = tvOverscanV)
            ) {
                // TOP FLOATING GLASS BAR
                LiquidGlassSurface(
                    modifier = Modifier
                        .align(Alignment.TopCenter)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(24.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        LiquidGlassIconButton(
                            icon = Icons.AutoMirrored.Rounded.ArrowBack,
                            contentDescription = stringResource(R.string.cd_back),
                            onClick = onExitPlayer,
                            modifier = Modifier.testTag("player_back_button")
                        )

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = video.title,
                                style = MaterialTheme.typography.titleMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            val badgeText = listOfNotNull(
                                stats.resolution.takeIf { it != "—" } ?: video.resolutionLabel.takeIf { it.isNotBlank() },
                                stats.videoCodec.takeIf { it != "—" } ?: video.codecLabel.takeIf { it.isNotBlank() },
                                if (abLoop.isActive) "A-B LOOP" else if (abLoop.hasOnlyA) "A SET" else null,
                                sleepTimerSec?.let { "SLEEP ${formatDurationMs(it * 1000L)}" }
                            ).joinToString(" • ")
                            if (badgeText.isNotBlank()) {
                                Text(
                                    text = badgeText,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = style.palette.primary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }

                        LiquidGlassIconButton(
                            icon = Icons.Rounded.Info,
                            contentDescription = stringResource(R.string.cd_stats),
                            onClick = {
                                showStats = !showStats
                                pokeHud()
                            },
                            highlighted = showStats,
                            modifier = Modifier.testTag("player_stats_button")
                        )

                        if (!style.isTvMode) {
                            LiquidGlassIconButton(
                                icon = Icons.Rounded.ScreenRotation,
                                contentDescription = stringResource(R.string.cd_rotate),
                                onClick = {
                                    activity?.let { act ->
                                        val isLand = containerSize.width > containerSize.height
                                        act.requestedOrientation = if (isLand) {
                                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_PORTRAIT
                                        } else {
                                            ActivityInfo.SCREEN_ORIENTATION_SENSOR_LANDSCAPE
                                        }
                                    }
                                    pokeHud()
                                },
                                modifier = Modifier.testTag("player_rotate_button")
                            )

                            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
                                LiquidGlassIconButton(
                                    icon = Icons.Rounded.PictureInPictureAlt,
                                    contentDescription = stringResource(R.string.cd_pip),
                                    onClick = onEnterPip,
                                    modifier = Modifier.testTag("player_pip_button")
                                )
                            }

                            LiquidGlassIconButton(
                                icon = Icons.Rounded.Lock,
                                contentDescription = stringResource(R.string.cd_lock_screen),
                                onClick = {
                                    isLocked = true
                                    activePanel = PlayerPanel.NONE
                                    pokeHud()
                                },
                                modifier = Modifier.testTag("player_lock_button")
                            )
                        }
                    }
                }

                // CENTER FLOATING LIQUID GLASS TRANSPORT ORBS
                Row(
                    modifier = Modifier.align(Alignment.Center),
                    horizontalArrangement = Arrangement.spacedBy(if (style.isTvMode) 24.dp else 16.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    if (hasPrev) {
                        LiquidGlassIconButton(
                            icon = Icons.Rounded.SkipPrevious,
                            contentDescription = stringResource(R.string.cd_previous),
                            onClick = {
                                onSelectVideo(playlist[currentIndex - 1])
                                pokeHud()
                            },
                            size = 52.dp,
                            iconSize = 26.dp,
                            modifier = Modifier.testTag("player_prev_button")
                        )
                    }

                    LiquidGlassIconButton(
                        icon = Icons.Rounded.Replay10,
                        contentDescription = stringResource(R.string.cd_rewind),
                        onClick = {
                            val step = settings.seekStepSeconds * 1000L
                            exoPlayer.seekTo((exoPlayer.currentPosition - step).coerceAtLeast(0L))
                            pokeHud()
                        },
                        size = 56.dp,
                        iconSize = 28.dp,
                        modifier = Modifier.testTag("player_rewind_button")
                    )

                    LiquidGlassIconButton(
                        icon = if (isPlaying) Icons.Rounded.Pause else Icons.Rounded.PlayArrow,
                        contentDescription = stringResource(
                            if (isPlaying) R.string.cd_pause else R.string.cd_play
                        ),
                        onClick = {
                            if (exoPlayer.isPlaying) exoPlayer.pause() else exoPlayer.play()
                            pokeHud()
                        },
                        size = 74.dp,
                        iconSize = 38.dp,
                        highlighted = true,
                        modifier = Modifier.testTag("player_play_pause_button")
                    )

                    LiquidGlassIconButton(
                        icon = Icons.Rounded.Forward10,
                        contentDescription = stringResource(R.string.cd_forward),
                        onClick = {
                            val step = settings.seekStepSeconds * 1000L
                            exoPlayer.seekTo(
                                (exoPlayer.currentPosition + step)
                                    .coerceAtMost(durationMs.coerceAtLeast(0L))
                            )
                            pokeHud()
                        },
                        size = 56.dp,
                        iconSize = 28.dp,
                        modifier = Modifier.testTag("player_forward_button")
                    )

                    if (hasNext) {
                        LiquidGlassIconButton(
                            icon = Icons.Rounded.SkipNext,
                            contentDescription = stringResource(R.string.cd_next),
                            onClick = {
                                onSelectVideo(playlist[currentIndex + 1])
                                pokeHud()
                            },
                            size = 52.dp,
                            iconSize = 26.dp,
                            modifier = Modifier.testTag("player_next_button")
                        )
                    }
                }

                // BOTTOM FLOATING LIQUID GLASS DOCK (Scrubber + mpvEx Action Strip)
                LiquidGlassSurface(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .fillMaxWidth(),
                    shape = RoundedCornerShape(26.dp),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        // Timestamp row + Liquid Glass Scrub Bar
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            Text(
                                text = formatDurationMs(currentPosMs),
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            LiquidGlassScrubBar(
                                positionMs = currentPosMs,
                                bufferedMs = bufferedPosMs,
                                durationMs = durationMs,
                                abLoop = abLoop,
                                onSeekTo = { targetMs ->
                                    exoPlayer.seekTo(targetMs)
                                    currentPosMs = targetMs
                                    pokeHud()
                                },
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("player_scrub_bar")
                            )
                            Text(
                                text = if (showRemainingTime && durationMs > 0L) {
                                    "-${formatDurationMs((durationMs - currentPosMs).coerceAtLeast(0L))}"
                                } else {
                                    formatDurationMs(durationMs)
                                },
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.clickable {
                                    showRemainingTime = !showRemainingTime
                                    pokeHud()
                                }
                            )
                        }

                        // mpvEx Quick-Action Liquid Glass Strip
                        LazyRow(
                            horizontalArrangement = Arrangement.spacedBy(10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            item {
                                LiquidGlassPillButton(
                                    onClick = {
                                        activePanel = if (activePanel == PlayerPanel.SPEED) PlayerPanel.NONE else PlayerPanel.SPEED
                                        pokeHud()
                                    },
                                    accent = activePanel == PlayerPanel.SPEED || abs(playbackSpeed - 1f) > 0.03f,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("player_speed_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Speed,
                                        contentDescription = stringResource(R.string.cd_speed),
                                        tint = style.palette.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = String.format(Locale.US, "%.2g×", playbackSpeed),
                                        style = MaterialTheme.typography.labelMedium,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            item {
                                LiquidGlassPillButton(
                                    onClick = {
                                        activePanel = if (activePanel == PlayerPanel.TRACKS) PlayerPanel.NONE else PlayerPanel.TRACKS
                                        pokeHud()
                                    },
                                    accent = activePanel == PlayerPanel.TRACKS,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("player_tracks_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Subtitles,
                                        contentDescription = stringResource(R.string.cd_tracks),
                                        tint = style.palette.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Tracks",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            item {
                                LiquidGlassPillButton(
                                    onClick = {
                                        activePanel = if (activePanel == PlayerPanel.ASPECT) PlayerPanel.NONE else PlayerPanel.ASPECT
                                        pokeHud()
                                    },
                                    accent = activePanel == PlayerPanel.ASPECT || aspectMode != VideoAspectMode.FIT,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("player_aspect_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AspectRatio,
                                        contentDescription = stringResource(R.string.cd_aspect),
                                        tint = style.palette.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = aspectMode.label,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            item {
                                // Classic mpv A-B Loop toggle
                                val abLabel = when {
                                    abLoop.isActive -> "A-B On"
                                    abLoop.hasOnlyA -> "Set B"
                                    else -> "A-B Loop"
                                }
                                LiquidGlassPillButton(
                                    onClick = {
                                        val nowPos = exoPlayer.currentPosition.coerceAtLeast(0L)
                                        abLoop = when {
                                            abLoop.pointAMs == null -> AbLoopState(pointAMs = nowPos)
                                            abLoop.pointBMs == null -> {
                                                val a = abLoop.pointAMs ?: 0L
                                                if (nowPos > a + 500L) {
                                                    AbLoopState(pointAMs = a, pointBMs = nowPos)
                                                } else {
                                                    AbLoopState()
                                                }
                                            }
                                            else -> AbLoopState()
                                        }
                                        pokeHud()
                                    },
                                    accent = abLoop.pointAMs != null,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("player_ab_loop_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Repeat,
                                        contentDescription = stringResource(R.string.cd_ab_loop),
                                        tint = style.palette.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = abLabel,
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                            item {
                                LiquidGlassPillButton(
                                    onClick = {
                                        activePanel = if (activePanel == PlayerPanel.FILTERS) PlayerPanel.NONE else PlayerPanel.FILTERS
                                        pokeHud()
                                    },
                                    accent = activePanel == PlayerPanel.FILTERS ||
                                        opticsFilter.nightDimmer > 0.01f ||
                                        opticsFilter.cinemaWarmth > 0.01f ||
                                        sleepTimerSec != null,
                                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                                    modifier = Modifier.testTag("player_filters_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Tune,
                                        contentDescription = stringResource(R.string.cd_filters),
                                        tint = style.palette.primary,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Text(
                                        text = "Optics",
                                        style = MaterialTheme.typography.labelLarge,
                                        color = MaterialTheme.colorScheme.onSurface
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }

        // Active mpvEx Glass Side Panel (Speed, Tracks, Aspect, Filters)
        AnimatedVisibility(
            visible = activePanel != PlayerPanel.NONE && !isInPipMode,
            enter = fadeIn() + scaleIn(initialScale = 0.94f),
            exit = fadeOut() + scaleOut(targetScale = 0.94f),
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .windowInsetsPadding(WindowInsets.safeDrawing)
        ) {
            PlayerSettingsGlassSheet(
                activePanel = activePanel,
                playbackSpeed = playbackSpeed,
                aspectMode = aspectMode,
                audioTracks = audioTracks,
                subtitleTracks = subtitleTracks,
                opticsFilter = opticsFilter,
                repeatMode = repeatMode,
                sleepTimerRemainingSec = sleepTimerSec,
                onDismiss = {
                    activePanel = PlayerPanel.NONE
                    pokeHud()
                },
                onSelectSpeed = { newSpeed ->
                    playbackSpeed = newSpeed
                    exoPlayer.setPlaybackSpeed(newSpeed)
                    pokeHud()
                },
                onSelectAspectMode = { mode ->
                    aspectMode = mode
                    pokeHud()
                },
                onSelectAudioTrack = { track ->
                    val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex)
                    if (group != null) {
                        exoPlayer.trackSelectionParameters = exoPlayer.trackSelectionParameters
                            .buildUpon()
                            .setOverrideForType(
                                TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex)
                            )
                            .build()
                    }
                    pokeHud()
                },
                onSelectSubtitleTrack = { track ->
                    val builder = exoPlayer.trackSelectionParameters.buildUpon()
                    if (track.isOffOption) {
                        builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, true)
                    } else {
                        builder.setTrackTypeDisabled(C.TRACK_TYPE_TEXT, false)
                        val group = exoPlayer.currentTracks.groups.getOrNull(track.groupIndex)
                        if (group != null) {
                            builder.setOverrideForType(
                                TrackSelectionOverride(group.mediaTrackGroup, track.trackIndex)
                            )
                        }
                    }
                    exoPlayer.trackSelectionParameters = builder.build()
                    pokeHud()
                },
                onPickExternalSubtitle = {
                    subtitlePicker.launch(arrayOf("text/*", "application/x-subrip", "*/*"))
                },
                onUpdateOptics = {
                    opticsFilter = it
                    pokeHud()
                },
                onSelectRepeatMode = {
                    repeatMode = it
                    pokeHud()
                },
                onSelectSleepTimerMin = { min ->
                    sleepTimerSec = min?.times(60)
                    pokeHud()
                }
            )
        }
    }
}

@Composable
private fun LiquidGlassScrubBar(
    positionMs: Long,
    bufferedMs: Long,
    durationMs: Long,
    abLoop: AbLoopState,
    onSeekTo: (Long) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    var barWidthPx by remember { mutableFloatStateOf(1f) }
    var draggingFraction by remember { mutableStateOf<Float?>(null) }

    val progressFraction = draggingFraction ?: if (durationMs > 0L) {
        (positionMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    val bufferedFraction = if (durationMs > 0L) {
        (bufferedMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f)
    } else 0f

    Box(
        modifier = modifier
            .height(34.dp)
            .onSizeChanged { barWidthPx = it.width.coerceAtLeast(1).toFloat() }
            .pointerInput(durationMs) {
                detectTapGestures { offset ->
                    if (durationMs > 0L) {
                        val frac = (offset.x / barWidthPx).coerceIn(0f, 1f)
                        onSeekTo((frac * durationMs).toLong())
                    }
                }
            }
            .pointerInput(durationMs) {
                detectHorizontalDragGestures(
                    onDragStart = { offset ->
                        if (durationMs > 0L) {
                            draggingFraction = (offset.x / barWidthPx).coerceIn(0f, 1f)
                        }
                    },
                    onDragEnd = {
                        draggingFraction?.let { frac ->
                            if (durationMs > 0L) onSeekTo((frac * durationMs).toLong())
                        }
                        draggingFraction = null
                    },
                    onDragCancel = { draggingFraction = null },
                    onHorizontalDrag = { change, _ ->
                        change.consume()
                        if (durationMs > 0L) {
                            draggingFraction = (change.position.x / barWidthPx).coerceIn(0f, 1f)
                        }
                    }
                )
            },
        contentAlignment = Alignment.Center
    ) {
        Canvas(modifier = Modifier.fillMaxWidth().height(24.dp)) {
            val trackHeight = 7.dp.toPx()
            val topY = (size.height - trackHeight) / 2f
            val corner = CornerRadius(trackHeight / 2f, trackHeight / 2f)

            // Frosted Glass Track Base
            drawRoundRect(
                color = GlassWhite.copy(alpha = 0.16f),
                topLeft = Offset(0f, topY),
                size = Size(size.width, trackHeight),
                cornerRadius = corner
            )

            // Buffered Shimmer Segment
            if (bufferedFraction > 0f) {
                drawRoundRect(
                    color = GlassWhite.copy(alpha = 0.30f),
                    topLeft = Offset(0f, topY),
                    size = Size(size.width * bufferedFraction, trackHeight),
                    cornerRadius = corner
                )
            }

            // A-B Loop Highlight Region
            if (durationMs > 0L && abLoop.pointAMs != null) {
                val aX = (abLoop.pointAMs.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) * size.width
                val bX = abLoop.pointBMs?.let {
                    (it.toFloat() / durationMs.toFloat()).coerceIn(0f, 1f) * size.width
                } ?: (aX + 8f).coerceAtMost(size.width)
                drawRoundRect(
                    color = style.palette.orbThree.copy(alpha = 0.65f),
                    topLeft = Offset(aX, topY - 2.dp.toPx()),
                    size = Size((bX - aX).coerceAtLeast(6f), trackHeight + 4.dp.toPx()),
                    cornerRadius = corner
                )
            }

            // Active Luminous Liquid Progress
            val activeWidth = (size.width * progressFraction).coerceAtLeast(0f)
            if (activeWidth > 0f) {
                drawRoundRect(
                    brush = Brush.horizontalGradient(
                        colors = listOf(style.palette.accent, style.palette.primary)
                    ),
                    topLeft = Offset(0f, topY),
                    size = Size(activeWidth, trackHeight),
                    cornerRadius = corner
                )
            }

            // Specular Playhead Orb
            val thumbCenter = Offset(activeWidth.coerceIn(8.dp.toPx(), size.width - 8.dp.toPx()), size.height / 2f)
            drawCircle(
                color = style.palette.primary.copy(alpha = 0.32f),
                radius = if (draggingFraction != null) 14.dp.toPx() else 10.dp.toPx(),
                center = thumbCenter
            )
            drawCircle(
                color = GlassWhite,
                radius = if (draggingFraction != null) 7.5.dp.toPx() else 6.dp.toPx(),
                center = thumbCenter
            )
        }
    }
}

@Composable
private fun GestureFeedbackGlassPill(feedback: GestureFeedback) {
    val style = LocalLiquidGlassStyle.current
    LiquidGlassSurface(
        shape = RoundedCornerShape(999.dp),
        highlighted = true,
        contentPadding = PaddingValues(horizontal = 20.dp, vertical = 12.dp)
    ) {
        when (feedback) {
            is GestureFeedback.Brightness -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Brightness6,
                        contentDescription = null,
                        tint = style.palette.primary
                    )
                    LinearProgressIndicator(
                        progress = { feedback.fraction },
                        color = style.palette.primary,
                        trackColor = GlassWhite.copy(alpha = 0.2f),
                        modifier = Modifier
                            .width(120.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Text(
                        text = "${(feedback.fraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            is GestureFeedback.Volume -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.VolumeUp,
                        contentDescription = null,
                        tint = style.palette.primary
                    )
                    LinearProgressIndicator(
                        progress = { feedback.fraction },
                        color = style.palette.primary,
                        trackColor = GlassWhite.copy(alpha = 0.2f),
                        modifier = Modifier
                            .width(120.dp)
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp))
                    )
                    Text(
                        text = "${(feedback.fraction * 100).toInt()}%",
                        style = MaterialTheme.typography.labelMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            is GestureFeedback.SeekPreview -> {
                val sign = if (feedback.deltaMs >= 0L) "+" else "-"
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Icon(
                        imageVector = if (feedback.deltaMs >= 0L) Icons.Rounded.FastForward else Icons.Rounded.FastRewind,
                        contentDescription = null,
                        tint = style.palette.primary
                    )
                    Text(
                        text = "${formatDurationMs(feedback.targetMs)}  ($sign${formatDurationMs(abs(feedback.deltaMs))})",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
            is GestureFeedback.QuickSkip -> {
                val sign = if (feedback.deltaSec > 0) "+" else ""
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = if (feedback.deltaSec > 0) Icons.Rounded.FastForward else Icons.Rounded.FastRewind,
                        contentDescription = null,
                        tint = style.palette.primary
                    )
                    Text(
                        text = "${sign}${feedback.deltaSec}s",
                        style = MaterialTheme.typography.titleMedium,
                        color = style.palette.primary
                    )
                }
            }
            GestureFeedback.SpeedBoost2x -> {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FastForward,
                        contentDescription = null,
                        tint = style.palette.primary
                    )
                    Text(
                        text = stringResource(R.string.speed_boost_badge),
                        style = MaterialTheme.typography.labelLarge,
                        color = style.palette.primary
                    )
                }
            }
        }
    }
}
