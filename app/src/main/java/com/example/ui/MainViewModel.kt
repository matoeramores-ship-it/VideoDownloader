package com.example.ui

import android.content.ClipboardManager
import android.content.Context
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.DownloadItem
import com.example.data.DownloadRepository
import com.example.downloader.ExtractedVideoInfo
import com.example.downloader.MediaExtractor
import com.example.downloader.VideoOption
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class MainViewModel(
    private val repository: DownloadRepository
) : ViewModel() {

    private val _urlInput = MutableStateFlow("")
    val urlInput: StateFlow<String> = _urlInput.asStateFlow()

    private val _isAnalyzing = MutableStateFlow(false)
    val isAnalyzing: StateFlow<Boolean> = _isAnalyzing.asStateFlow()

    private val _analyzedVideo = MutableStateFlow<ExtractedVideoInfo?>(null)
    val analyzedVideo: StateFlow<ExtractedVideoInfo?> = _analyzedVideo.asStateFlow()

    private val _selectedOption = MutableStateFlow<VideoOption?>(null)
    val selectedOption: StateFlow<VideoOption?> = _selectedOption.asStateFlow()

    private val _noWatermarkEnabled = MutableStateFlow(true)
    val noWatermarkEnabled: StateFlow<Boolean> = _noWatermarkEnabled.asStateFlow()

    private val _errorMessage = MutableStateFlow<String?>(null)
    val errorMessage: StateFlow<String?> = _errorMessage.asStateFlow()

    private val _activeTab = MutableStateFlow(0) // 0 = Downloader, 1 = History, 2 = Settings
    val activeTab: StateFlow<Int> = _activeTab.asStateFlow()

    private val _searchQuery = MutableStateFlow("")
    val searchQuery: StateFlow<String> = _searchQuery.asStateFlow()

    private val _historyFilter = MutableStateFlow("Todas")
    val historyFilter: StateFlow<String> = _historyFilter.asStateFlow()

    private val _previewVideoItem = MutableStateFlow<DownloadItem?>(null)
    val previewVideoItem: StateFlow<DownloadItem?> = _previewVideoItem.asStateFlow()

    // Settings States
    private val _themeMode = MutableStateFlow(1) // 0 = System, 1 = Light Pixel, 2 = Dark Pixel
    val themeMode: StateFlow<Int> = _themeMode.asStateFlow()

    private val _useDynamicColors = MutableStateFlow(true)
    val useDynamicColors: StateFlow<Boolean> = _useDynamicColors.asStateFlow()

    private val _defaultQuality = MutableStateFlow("1080p Ultra HD")
    val defaultQuality: StateFlow<String> = _defaultQuality.asStateFlow()

    private val _autoPaste = MutableStateFlow(true)
    val autoPaste: StateFlow<Boolean> = _autoPaste.asStateFlow()

    // Combined filtered downloads flow optimized for smooth UI rendering
    val downloads: StateFlow<List<DownloadItem>> = combine(
        repository.allDownloads,
        _searchQuery,
        _historyFilter
    ) { list, query, filter ->
        list.filter { item ->
            val matchesQuery = query.isBlank() || 
                item.title.contains(query, ignoreCase = true) || 
                item.platform.contains(query, ignoreCase = true)
            
            val matchesFilter = when (filter) {
                "Completadas" -> item.status == "COMPLETED"
                "En Proceso" -> item.status == "DOWNLOADING" || item.status == "QUEUED"
                "YouTube" -> item.platform == "YouTube"
                "TikTok" -> item.platform == "TikTok"
                "Instagram" -> item.platform == "Instagram"
                else -> true
            }
            matchesQuery && matchesFilter
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = emptyList()
    )

    fun onUrlInputChanged(newUrl: String) {
        _urlInput.value = newUrl
        _errorMessage.value = null
    }

    fun pasteFromClipboard(context: Context) {
        try {
            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
            val clipData = clipboard.primaryClip
            if (clipData != null && clipData.itemCount > 0) {
                val pastedText = clipData.getItemAt(0).text?.toString() ?: ""
                if (pastedText.isNotBlank()) {
                    _urlInput.value = pastedText.trim()
                    analyzeUrl()
                }
            }
        } catch (e: Exception) {
            _errorMessage.value = "No se pudo leer el portapapeles"
        }
    }

    fun setTab(index: Int) {
        _activeTab.value = index
    }

    fun setSearchQuery(query: String) {
        _searchQuery.value = query
    }

    fun setHistoryFilter(filter: String) {
        _historyFilter.value = filter
    }

    fun toggleNoWatermark(enabled: Boolean) {
        _noWatermarkEnabled.value = enabled
    }

    fun selectOption(option: VideoOption) {
        _selectedOption.value = option
    }

    fun setThemeMode(mode: Int) {
        _themeMode.value = mode
    }

    fun setUseDynamicColors(enabled: Boolean) {
        _useDynamicColors.value = enabled
    }

    fun setDefaultQuality(quality: String) {
        _defaultQuality.value = quality
    }

    fun setAutoPaste(enabled: Boolean) {
        _autoPaste.value = enabled
    }

    fun clearError() {
        _errorMessage.value = null
    }

    fun analyzeUrl() {
        val url = _urlInput.value.trim()
        if (url.isBlank()) {
            _errorMessage.value = "Por favor pega o ingresa un enlace de video"
            return
        }

        viewModelScope.launch {
            _isAnalyzing.value = true
            _errorMessage.value = null
            
            val result = MediaExtractor.extractInfo(url, _noWatermarkEnabled.value)
            _isAnalyzing.value = false

            result.fold(
                onSuccess = { info ->
                    _analyzedVideo.value = info
                    // Select option based on default quality setting
                    val matchedOption = info.options.find { it.resolutionLabel.contains(_defaultQuality.value, ignoreCase = true) }
                        ?: info.options.firstOrNull()
                    _selectedOption.value = matchedOption
                },
                onFailure = { error ->
                    _errorMessage.value = error.localizedMessage ?: "No se pudo procesar el enlace"
                }
            )
        }
    }

    fun startDownload() {
        val video = _analyzedVideo.value ?: return
        val option = _selectedOption.value ?: video.options.firstOrNull() ?: return

        viewModelScope.launch {
            repository.startDownload(
                url = video.url,
                title = video.title,
                platform = video.platform,
                author = video.author,
                resolution = option.resolutionLabel,
                isNoWatermark = option.isNoWatermark || _noWatermarkEnabled.value,
                isAudioOnly = option.isAudioOnly,
                fileSizeFormatted = option.estimatedSizeFormatted,
                fileSizeBytes = option.estimatedSizeBytes,
                thumbnailUrl = video.thumbnailUrl,
                duration = video.duration
            )

            _analyzedVideo.value = null
            _urlInput.value = ""
            _activeTab.value = 1 // Switch to History tab
        }
    }

    fun pauseDownload(id: Long) {
        repository.pauseDownload(id)
    }

    fun resumeDownload(item: DownloadItem) {
        repository.resumeDownload(item)
    }

    fun deleteDownload(id: Long, deleteFile: Boolean = true) {
        repository.deleteDownload(id, deleteFile)
    }

    fun shareFile(context: Context, item: DownloadItem) {
        repository.shareFile(context, item)
    }

    fun clearHistory() {
        viewModelScope.launch {
            repository.clearAll()
        }
    }

    fun openVideoPreview(item: DownloadItem) {
        _previewVideoItem.value = item
    }

    fun closeVideoPreview() {
        _previewVideoItem.value = null
    }
}

class MainViewModelFactory(
    private val repository: DownloadRepository
) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MainViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MainViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
