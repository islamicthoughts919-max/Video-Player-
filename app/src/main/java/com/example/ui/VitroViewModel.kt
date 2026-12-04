package com.example.ui

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.local.VideoItemEntity
import com.example.data.local.VideoSourceType
import com.example.data.local.VitroDatabase
import com.example.data.preferences.AuroraThemePreset
import com.example.data.preferences.GlassFrostLevel
import com.example.data.preferences.PlayerPreferencesRepository
import com.example.data.preferences.PlayerSettings
import com.example.data.preferences.VideoAspectMode
import com.example.data.repository.MediaRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class MainNavTab {
    LIBRARY,
    STREAMS,
    HISTORY,
    SETTINGS
}

data class VitroUiState(
    val selectedTab: MainNavTab = MainNavTab.LIBRARY,
    val searchQuery: String = "",
    val allVideos: List<VideoItemEntity> = emptyList(),
    val continueWatching: List<VideoItemEntity> = emptyList(),
    val localVideos: List<VideoItemEntity> = emptyList(),
    val streamVideos: List<VideoItemEntity> = emptyList(),
    val curatedVideos: List<VideoItemEntity> = emptyList(),
    val historyVideos: List<VideoItemEntity> = emptyList(),
    val activePlaybackVideo: VideoItemEntity? = null,
    val activePlaylist: List<VideoItemEntity> = emptyList(),
    val settings: PlayerSettings = PlayerSettings(),
    val statusBanner: String? = null
)

class VitroViewModel(application: Application) : AndroidViewModel(application) {

    private val database = VitroDatabase.getInstance(application)
    private val mediaRepository = MediaRepository(application, database.videoDao())
    private val prefsRepository = PlayerPreferencesRepository(application)

    private val selectedTab = MutableStateFlow(MainNavTab.LIBRARY)
    private val searchQuery = MutableStateFlow("")
    private val activePlaybackVideo = MutableStateFlow<VideoItemEntity?>(null)
    private val activePlaylist = MutableStateFlow<List<VideoItemEntity>>(emptyList())
    private val statusBanner = MutableStateFlow<String?>(null)

    private data class NavSelectionState(
        val tab: MainNavTab,
        val query: String,
        val activeVideo: VideoItemEntity?,
        val playlist: List<VideoItemEntity>,
        val banner: String?
    )

    private val navFlow = combine(
        selectedTab,
        searchQuery,
        activePlaybackVideo,
        activePlaylist,
        statusBanner
    ) { tab, query, active, queue, banner ->
        NavSelectionState(tab, query, active, queue, banner)
    }

    val uiState: StateFlow<VitroUiState> = combine(
        mediaRepository.allVideos,
        mediaRepository.watchHistory,
        prefsRepository.settingsFlow,
        navFlow
    ) { all, history, settings, nav ->
        val q = nav.query.trim()
        val filtered = if (q.isEmpty()) {
            all
        } else {
            all.filter {
                it.title.contains(q, ignoreCase = true) ||
                    it.subtitle.contains(q, ignoreCase = true) ||
                    it.folderName.contains(q, ignoreCase = true)
            }
        }
        val continueList = history.filter { it.lastPositionMs > 2_000L }
        val updatedActive = nav.activeVideo?.let { current ->
            all.firstOrNull { it.id == current.id } ?: current
        }

        VitroUiState(
            selectedTab = nav.tab,
            searchQuery = nav.query,
            allVideos = filtered,
            continueWatching = continueList,
            localVideos = filtered.filter { it.sourceType == VideoSourceType.LOCAL },
            streamVideos = filtered.filter { it.sourceType == VideoSourceType.STREAM },
            curatedVideos = filtered.filter { it.sourceType == VideoSourceType.CURATED },
            historyVideos = history,
            activePlaybackVideo = updatedActive,
            activePlaylist = nav.playlist.ifEmpty { all },
            settings = settings,
            statusBanner = nav.banner
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000L),
        initialValue = VitroUiState()
    )

    init {
        viewModelScope.launch {
            mediaRepository.seedCuratedOpenStreamsIfEmpty()
        }
    }

    fun selectTab(tab: MainNavTab) {
        selectedTab.value = tab
    }

    fun updateSearchQuery(query: String) {
        searchQuery.value = query
    }

    fun dismissBanner() {
        statusBanner.value = null
    }

    fun playVideo(video: VideoItemEntity, queue: List<VideoItemEntity> = emptyList()) {
        activePlaylist.value = queue.ifEmpty { uiState.value.allVideos }
        activePlaybackVideo.value = video
        viewModelScope.launch {
            mediaRepository.recordPlayStart(video.id)
        }
    }

    fun closePlayer() {
        activePlaybackVideo.value = null
    }

    fun importLocalVideo(uri: Uri, autoPlay: Boolean = true) {
        viewModelScope.launch {
            val item = mediaRepository.importLocalVideoUri(uri)
            statusBanner.value = "Loaded \"${item.title}\""
            if (autoPlay) {
                playVideo(item)
            }
        }
    }

    fun importFolder(treeUri: Uri) {
        viewModelScope.launch {
            val count = mediaRepository.importFolderTree(treeUri)
            statusBanner.value = if (count > 0) {
                "Imported $count video${if (count == 1) "" else "s"} from folder"
            } else {
                "No new video files found in selected folder"
            }
        }
    }

    fun addAndPlayStream(url: String, title: String?) {
        viewModelScope.launch {
            val item = mediaRepository.addNetworkStream(url, title)
            statusBanner.value = "Streaming \"${item.title}\""
            playVideo(item)
        }
    }

    fun handleExternalIntentUri(uri: Uri) {
        val scheme = uri.scheme.orEmpty().lowercase()
        if (scheme == "http" || scheme == "https" || scheme == "rtsp") {
            addAndPlayStream(uri.toString(), null)
        } else {
            importLocalVideo(uri, autoPlay = true)
        }
    }

    fun savePlaybackProgress(
        id: Long,
        positionMs: Long,
        durationMs: Long,
        resolutionLabel: String,
        codecLabel: String
    ) {
        viewModelScope.launch {
            mediaRepository.saveProgress(id, positionMs, durationMs, resolutionLabel, codecLabel)
        }
    }

    fun attachExternalSubtitle(videoId: Long, subtitleUri: Uri) {
        viewModelScope.launch {
            mediaRepository.attachSubtitle(videoId, subtitleUri)
            statusBanner.value = "External subtitle attached"
        }
    }

    fun toggleFavorite(video: VideoItemEntity) {
        viewModelScope.launch {
            mediaRepository.toggleFavorite(video.id, !video.isFavorite)
        }
    }

    fun deleteVideo(video: VideoItemEntity) {
        viewModelScope.launch {
            mediaRepository.deleteVideo(video.id)
            statusBanner.value = "Removed \"${video.title}\""
        }
    }

    fun clearHistory() {
        viewModelScope.launch {
            mediaRepository.clearHistory()
            statusBanner.value = "Watch history cleared"
        }
    }

    // Settings mutators
    fun setGlassFrost(level: GlassFrostLevel) = viewModelScope.launch {
        prefsRepository.setGlassFrost(level)
    }

    fun setAuroraTheme(preset: AuroraThemePreset) = viewModelScope.launch {
        prefsRepository.setAuroraTheme(preset)
    }

    fun setSeekStepSeconds(seconds: Int) = viewModelScope.launch {
        prefsRepository.setSeekStepSeconds(seconds)
    }

    fun setDefaultAspectMode(mode: VideoAspectMode) = viewModelScope.launch {
        prefsRepository.setDefaultAspectMode(mode)
    }

    fun setAutoResume(enabled: Boolean) = viewModelScope.launch {
        prefsRepository.setAutoResume(enabled)
    }

    fun setGesturesEnabled(enabled: Boolean) = viewModelScope.launch {
        prefsRepository.setGesturesEnabled(enabled)
    }

    fun setLongPressBoost(enabled: Boolean) = viewModelScope.launch {
        prefsRepository.setLongPressBoost(enabled)
    }

    fun setDoubleTapSeek(enabled: Boolean) = viewModelScope.launch {
        prefsRepository.setDoubleTapSeek(enabled)
    }

    fun setForceTvMode(enabled: Boolean) = viewModelScope.launch {
        prefsRepository.setForceTvMode(enabled)
    }
}
