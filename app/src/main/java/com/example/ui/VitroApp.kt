package com.example.ui

import android.app.UiModeManager
import android.content.Context
import android.content.pm.PackageManager
import android.content.res.Configuration
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.Crossfade
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Stream
import androidx.compose.material.icons.outlined.VideoLibrary
import androidx.compose.material.icons.rounded.AddLink
import androidx.compose.material.icons.rounded.FolderOpen
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Stream
import androidx.compose.material.icons.rounded.Tv
import androidx.compose.material.icons.rounded.VideoLibrary
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.R
import com.example.ui.components.AddStreamGlassDialog
import com.example.ui.components.LiquidAuroraBackground
import com.example.ui.components.LiquidGlassIconButton
import com.example.ui.components.LiquidGlassPillButton
import com.example.ui.components.LiquidGlassSurface
import com.example.ui.player.VitroPlayerScreen
import com.example.ui.screens.HistoryScreen
import com.example.ui.screens.LibraryScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.StreamsScreen
import com.example.ui.theme.LocalLiquidGlassStyle
import com.example.ui.theme.VitroXTheme
import kotlinx.coroutines.delay

@Composable
fun VitroApp(
    viewModel: VitroViewModel,
    isInPipMode: Boolean,
    onEnterPip: () -> Unit
) {
    val context = LocalContext.current
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var showStreamDialog by remember { mutableStateOf(false) }

    val isHardwareTv = remember(context) { detectAndroidTv(context) }

    // Zero-permission Photo Picker (mobile) & SAF OpenDocument (TV / file picker)
    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) viewModel.importLocalVideo(uri, autoPlay = true)
    }

    val documentVideoLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri ->
        if (uri != null) viewModel.importLocalVideo(uri, autoPlay = true)
    }

    val folderPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocumentTree()
    ) { treeUri ->
        if (treeUri != null) viewModel.importFolder(treeUri)
    }

    fun launchPickVideo(useTvSaf: Boolean) {
        if (useTvSaf) {
            documentVideoLauncher.launch(arrayOf("video/*"))
        } else {
            runCatching {
                photoPickerLauncher.launch(
                    PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.VideoOnly)
                )
            }.onFailure {
                documentVideoLauncher.launch(arrayOf("video/*"))
            }
        }
    }

    // Auto-dismiss transient glass status banner
    LaunchedEffect(uiState.statusBanner) {
        if (uiState.statusBanner != null) {
            delay(2800L)
            viewModel.dismissBanner()
        }
    }

    BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
        val isWideScreen = maxWidth >= 760.dp
        val isTvLayout = isHardwareTv || uiState.settings.forceTvMode || isWideScreen

        VitroXTheme(
            auroraPreset = uiState.settings.auroraTheme,
            frostLevel = uiState.settings.glassFrost,
            isTvMode = isTvLayout
        ) {
            val activeVideo = uiState.activePlaybackVideo

            if (activeVideo != null) {
                VitroPlayerScreen(
                    video = activeVideo,
                    playlist = uiState.activePlaylist,
                    settings = uiState.settings,
                    isInPipMode = isInPipMode,
                    onSelectVideo = { next -> viewModel.playVideo(next, uiState.activePlaylist) },
                    onSaveProgress = viewModel::savePlaybackProgress,
                    onAttachSubtitle = viewModel::attachExternalSubtitle,
                    onEnterPip = onEnterPip,
                    onExitPlayer = viewModel::closePlayer
                )
            } else {
                // Return to Library tab before exiting app
                BackHandler(enabled = uiState.selectedTab != MainNavTab.LIBRARY) {
                    viewModel.selectTab(MainNavTab.LIBRARY)
                }

                LiquidAuroraBackground {
                    if (isTvLayout) {
                        // 10-FOOT ANDROID TV / TABLET ADAPTIVE RAIL SHELL
                        Row(
                            modifier = Modifier
                                .fillMaxSize()
                                .statusBarsPadding()
                                .navigationBarsPadding()
                                .padding(horizontal = 24.dp, vertical = 18.dp),
                            horizontalArrangement = Arrangement.spacedBy(18.dp)
                        ) {
                            TvLiquidGlassNavRail(
                                selectedTab = uiState.selectedTab,
                                isHardwareTv = isHardwareTv,
                                isForcedTv = uiState.settings.forceTvMode,
                                onSelectTab = viewModel::selectTab,
                                onPickVideo = { launchPickVideo(useTvSaf = true) },
                                onOpenStreamDialog = { showStreamDialog = true },
                                onToggleTvPreview = {
                                    viewModel.setForceTvMode(!uiState.settings.forceTvMode)
                                }
                            )

                            Box(modifier = Modifier.weight(1f).fillMaxHeight()) {
                                MainTabContent(
                                    uiState = uiState,
                                    isHardwareTv = isHardwareTv,
                                    isTvLayout = true,
                                    viewModel = viewModel,
                                    onPickLocalVideo = { launchPickVideo(useTvSaf = true) },
                                    onImportFolder = { folderPickerLauncher.launch(null) },
                                    onOpenStreamDialog = { showStreamDialog = true }
                                )
                            }
                        }
                    } else {
                        // COMPACT HANDHELD LIQUID GLASS SHELL
                        Box(modifier = Modifier.fillMaxSize()) {
                            Column(
                                modifier = Modifier
                                    .fillMaxSize()
                                    .statusBarsPadding()
                            ) {
                                MobileGlassTopBar(
                                    onOpenStreamDialog = { showStreamDialog = true },
                                    onEnableTvPreview = { viewModel.setForceTvMode(true) }
                                )

                                Box(modifier = Modifier.weight(1f).fillMaxWidth()) {
                                    MainTabContent(
                                        uiState = uiState,
                                        isHardwareTv = isHardwareTv,
                                        isTvLayout = false,
                                        viewModel = viewModel,
                                        onPickLocalVideo = { launchPickVideo(useTvSaf = false) },
                                        onImportFolder = { folderPickerLauncher.launch(null) },
                                        onOpenStreamDialog = { showStreamDialog = true }
                                    )
                                }
                            }

                            // Floating Liquid Glass Bottom Navigation Dock (explicit navigationBarsPadding!)
                            MobileLiquidGlassBottomBar(
                                selectedTab = uiState.selectedTab,
                                onSelectTab = viewModel::selectTab,
                                modifier = Modifier
                                    .align(Alignment.BottomCenter)
                                    .navigationBarsPadding()
                                    .padding(horizontal = 18.dp, vertical = 12.dp)
                            )
                        }
                    }

                    // Transient Liquid Glass Status Toast
                    AnimatedVisibility(
                        visible = uiState.statusBanner != null,
                        enter = fadeIn(),
                        exit = fadeOut(),
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                            .padding(top = 14.dp)
                    ) {
                        uiState.statusBanner?.let { msg ->
                            LiquidGlassSurface(
                                shape = RoundedCornerShape(999.dp),
                                highlighted = true,
                                contentPadding = PaddingValues(horizontal = 20.dp, vertical = 10.dp)
                            ) {
                                Text(
                                    text = msg,
                                    style = MaterialTheme.typography.labelLarge,
                                    color = LocalLiquidGlassStyle.current.palette.primary
                                )
                            }
                        }
                    }
                }
            }

            if (showStreamDialog) {
                AddStreamGlassDialog(
                    onDismiss = { showStreamDialog = false },
                    onConfirm = { url, title ->
                        showStreamDialog = false
                        viewModel.addAndPlayStream(url, title)
                    }
                )
            }
        }
    }
}

@Composable
private fun MainTabContent(
    uiState: VitroUiState,
    isHardwareTv: Boolean,
    isTvLayout: Boolean,
    viewModel: VitroViewModel,
    onPickLocalVideo: () -> Unit,
    onImportFolder: () -> Unit,
    onOpenStreamDialog: () -> Unit
) {
    Crossfade(targetState = uiState.selectedTab, label = "main_tab_crossfade") { tab ->
        when (tab) {
            MainNavTab.LIBRARY -> LibraryScreen(
                uiState = uiState,
                isTvLayout = isTvLayout,
                onSearchChange = viewModel::updateSearchQuery,
                onPlayVideo = viewModel::playVideo,
                onPickLocalVideo = onPickLocalVideo,
                onImportFolder = onImportFolder,
                onOpenStreamDialog = onOpenStreamDialog,
                onToggleFavorite = viewModel::toggleFavorite,
                onDeleteVideo = viewModel::deleteVideo
            )
            MainNavTab.STREAMS -> StreamsScreen(
                uiState = uiState,
                isTvLayout = isTvLayout,
                onPlayVideo = viewModel::playVideo,
                onOpenStreamDialog = onOpenStreamDialog,
                onToggleFavorite = viewModel::toggleFavorite,
                onDeleteVideo = viewModel::deleteVideo
            )
            MainNavTab.HISTORY -> HistoryScreen(
                uiState = uiState,
                isTvLayout = isTvLayout,
                onPlayVideo = viewModel::playVideo,
                onToggleFavorite = viewModel::toggleFavorite,
                onClearHistory = viewModel::clearHistory
            )
            MainNavTab.SETTINGS -> SettingsScreen(
                settings = uiState.settings,
                isHardwareTv = isHardwareTv,
                isTvLayout = isTvLayout,
                onSelectGlassFrost = viewModel::setGlassFrost,
                onSelectAuroraTheme = viewModel::setAuroraTheme,
                onSelectSeekStep = viewModel::setSeekStepSeconds,
                onSelectDefaultAspect = viewModel::setDefaultAspectMode,
                onToggleAutoResume = viewModel::setAutoResume,
                onToggleGestures = viewModel::setGesturesEnabled,
                onToggleDoubleTapSeek = viewModel::setDoubleTapSeek,
                onToggleLongPressBoost = viewModel::setLongPressBoost,
                onToggleForceTvMode = viewModel::setForceTvMode,
                onClearHistory = viewModel::clearHistory
            )
        }
    }
}

@Composable
private fun MobileGlassTopBar(
    onOpenStreamDialog: () -> Unit,
    onEnableTvPreview: () -> Unit
) {
    val style = LocalLiquidGlassStyle.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 18.dp, vertical = 10.dp),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Row(
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Image(
                painter = painterResource(id = R.drawable.ic_vitrox_foreground_1796414929825),
                contentDescription = stringResource(R.string.app_name),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .size(38.dp)
                    .clip(RoundedCornerShape(12.dp))
            )
            Column {
                Text(
                    text = stringResource(R.string.app_name),
                    style = MaterialTheme.typography.titleLarge,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "LIQUID GLASS MEDIA ENGINE",
                    style = MaterialTheme.typography.labelSmall,
                    color = style.palette.primary
                )
            }
        }

        Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
            LiquidGlassIconButton(
                icon = Icons.Rounded.Tv,
                contentDescription = stringResource(R.string.cd_tv_mode),
                onClick = onEnableTvPreview,
                modifier = Modifier.testTag("top_tv_mode_button")
            )
            LiquidGlassIconButton(
                icon = Icons.Rounded.AddLink,
                contentDescription = stringResource(R.string.action_add_stream),
                onClick = onOpenStreamDialog,
                highlighted = true,
                modifier = Modifier.testTag("top_add_stream_button")
            )
        }
    }
}

@Composable
private fun MobileLiquidGlassBottomBar(
    selectedTab: MainNavTab,
    onSelectTab: (MainNavTab) -> Unit,
    modifier: Modifier = Modifier
) {
    val style = LocalLiquidGlassStyle.current
    val items = listOf(
        NavSpec(MainNavTab.LIBRARY, stringResource(R.string.nav_library), Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary),
        NavSpec(MainNavTab.STREAMS, stringResource(R.string.nav_streams), Icons.Rounded.Stream, Icons.Outlined.Stream),
        NavSpec(MainNavTab.HISTORY, stringResource(R.string.nav_history), Icons.Rounded.History, Icons.Outlined.History),
        NavSpec(MainNavTab.SETTINGS, stringResource(R.string.nav_settings), Icons.Rounded.Settings, Icons.Outlined.Settings)
    )

    LiquidGlassSurface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("mobile_glass_bottom_bar"),
        shape = RoundedCornerShape(30.dp),
        highlighted = true,
        contentPadding = PaddingValues(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically
        ) {
            items.forEach { item ->
                val active = selectedTab == item.tab
                LiquidGlassSurface(
                    modifier = Modifier
                        .defaultMinSize(minWidth = 64.dp, minHeight = 48.dp)
                        .testTag("nav_tab_${item.tab.name.lowercase()}"),
                    shape = RoundedCornerShape(22.dp),
                    tintColor = if (active) style.palette.accent.copy(alpha = 0.36f) else null,
                    highlighted = active,
                    onClick = { onSelectTab(item.tab) },
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 8.dp)
                ) {
                    Column(
                        modifier = Modifier.align(Alignment.Center),
                        horizontalAlignment = Alignment.CenterHorizontally,
                        verticalArrangement = Arrangement.spacedBy(2.dp)
                    ) {
                        Icon(
                            imageVector = if (active) item.selectedIcon else item.unselectedIcon,
                            contentDescription = item.label,
                            tint = if (active) style.palette.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(21.dp)
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelSmall,
                            color = if (active) style.palette.primary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun TvLiquidGlassNavRail(
    selectedTab: MainNavTab,
    isHardwareTv: Boolean,
    isForcedTv: Boolean,
    onSelectTab: (MainNavTab) -> Unit,
    onPickVideo: () -> Unit,
    onOpenStreamDialog: () -> Unit,
    onToggleTvPreview: () -> Unit
) {
    val style = LocalLiquidGlassStyle.current
    val items = listOf(
        NavSpec(MainNavTab.LIBRARY, stringResource(R.string.nav_library), Icons.Rounded.VideoLibrary, Icons.Outlined.VideoLibrary),
        NavSpec(MainNavTab.STREAMS, stringResource(R.string.nav_streams), Icons.Rounded.Stream, Icons.Outlined.Stream),
        NavSpec(MainNavTab.HISTORY, stringResource(R.string.nav_history), Icons.Rounded.History, Icons.Outlined.History),
        NavSpec(MainNavTab.SETTINGS, stringResource(R.string.nav_settings), Icons.Rounded.Settings, Icons.Outlined.Settings)
    )

    LiquidGlassSurface(
        modifier = Modifier
            .width(210.dp)
            .fillMaxHeight()
            .testTag("tv_glass_nav_rail"),
        shape = RoundedCornerShape(30.dp),
        highlighted = true,
        contentPadding = PaddingValues(16.dp)
    ) {
        Column(
            modifier = Modifier.fillMaxSize(),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                // Brand Badge
                Row(
                    modifier = Modifier.padding(bottom = 10.dp),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.ic_vitrox_foreground_1796414929825),
                        contentDescription = stringResource(R.string.app_name),
                        contentScale = ContentScale.Crop,
                        modifier = Modifier
                            .size(42.dp)
                            .clip(CircleShape)
                    )
                    Column {
                        Text(
                            text = stringResource(R.string.app_name),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = if (isHardwareTv) "ANDROID TV" else "10-FT MODE",
                            style = MaterialTheme.typography.labelSmall,
                            color = style.palette.primary
                        )
                    }
                }

                items.forEach { item ->
                    val active = selectedTab == item.tab
                    LiquidGlassPillButton(
                        onClick = { onSelectTab(item.tab) },
                        accent = active,
                        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("tv_nav_${item.tab.name.lowercase()}")
                    ) {
                        Icon(
                            imageVector = if (active) item.selectedIcon else item.unselectedIcon,
                            contentDescription = null,
                            tint = if (active) style.palette.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = item.label,
                            style = MaterialTheme.typography.labelLarge,
                            color = if (active) style.palette.primary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LiquidGlassPillButton(
                    onClick = onPickVideo,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.FolderOpen,
                        contentDescription = null,
                        tint = style.palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.action_pick_video),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                }
                LiquidGlassPillButton(
                    onClick = onOpenStreamDialog,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AddLink,
                        contentDescription = null,
                        tint = style.palette.primary,
                        modifier = Modifier.size(18.dp)
                    )
                    Text(
                        text = stringResource(R.string.action_add_stream),
                        style = MaterialTheme.typography.labelLarge,
                        modifier = Modifier.weight(1f)
                    )
                }
                if (!isHardwareTv && isForcedTv) {
                    LiquidGlassPillButton(
                        onClick = onToggleTvPreview,
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("exit_tv_preview_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PhoneAndroid,
                            contentDescription = stringResource(R.string.cd_mobile_mode),
                            tint = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Text(
                            text = "Touch UI",
                            style = MaterialTheme.typography.labelLarge,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }
    }
}

private data class NavSpec(
    val tab: MainNavTab,
    val label: String,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector
)

private fun detectAndroidTv(context: Context): Boolean {
    val uiModeManager = context.getSystemService(Context.UI_MODE_SERVICE) as? UiModeManager
    val isTvMode = uiModeManager?.currentModeType == Configuration.UI_MODE_TYPE_TELEVISION
    val hasLeanback = context.packageManager.hasSystemFeature(PackageManager.FEATURE_LEANBACK)
    return isTvMode || hasLeanback
}
