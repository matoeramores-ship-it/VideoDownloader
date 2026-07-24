package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Download
import androidx.compose.material.icons.filled.Folder
import androidx.compose.material.icons.filled.Settings
import androidx.compose.material.icons.outlined.Download
import androidx.compose.material.icons.outlined.Folder
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.data.AppDatabase
import com.example.data.DownloadRepository
import com.example.downloader.DownloadManagerService
import com.example.ui.MainViewModel
import com.example.ui.MainViewModelFactory
import com.example.ui.components.DownloaderScreen
import com.example.ui.components.HistoryScreen
import com.example.ui.components.SettingsScreen
import com.example.ui.components.VideoPlayerDialog
import com.example.ui.theme.MyApplicationTheme

class MainActivity : ComponentActivity() {
  override fun onCreate(savedInstanceState: Bundle?) {
    super.onCreate(savedInstanceState)
    enableEdgeToEdge()

    val database = AppDatabase.getDatabase(applicationContext)
    val downloadService = DownloadManagerService(applicationContext, database.downloadDao())
    val repository = DownloadRepository(database.downloadDao(), downloadService)
    val factory = MainViewModelFactory(repository)

    setContent {
      MainAppWrapper(viewModelFactory = factory)
    }
  }
}

@Composable
fun MainAppWrapper(viewModelFactory: MainViewModelFactory) {
  val viewModel: MainViewModel = viewModel(factory = viewModelFactory)
  val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
  val useDynamicColors by viewModel.useDynamicColors.collectAsStateWithLifecycle()

  MyApplicationTheme(
      themeMode = themeMode,
      useDynamicColor = useDynamicColors
  ) {
    MainApp(viewModel = viewModel)
  }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MainApp(viewModel: MainViewModel) {
  val context = LocalContext.current

  val activeTab by viewModel.activeTab.collectAsStateWithLifecycle()
  val urlInput by viewModel.urlInput.collectAsStateWithLifecycle()
  val isAnalyzing by viewModel.isAnalyzing.collectAsStateWithLifecycle()
  val analyzedVideo by viewModel.analyzedVideo.collectAsStateWithLifecycle()
  val selectedOption by viewModel.selectedOption.collectAsStateWithLifecycle()
  val noWatermarkEnabled by viewModel.noWatermarkEnabled.collectAsStateWithLifecycle()
  val errorMessage by viewModel.errorMessage.collectAsStateWithLifecycle()

  val downloads by viewModel.downloads.collectAsStateWithLifecycle()
  val searchQuery by viewModel.searchQuery.collectAsStateWithLifecycle()
  val historyFilter by viewModel.historyFilter.collectAsStateWithLifecycle()
  val previewVideoItem by viewModel.previewVideoItem.collectAsStateWithLifecycle()

  val themeMode by viewModel.themeMode.collectAsStateWithLifecycle()
  val useDynamicColors by viewModel.useDynamicColors.collectAsStateWithLifecycle()
  val defaultQuality by viewModel.defaultQuality.collectAsStateWithLifecycle()
  val autoPaste by viewModel.autoPaste.collectAsStateWithLifecycle()

  Scaffold(
      modifier = Modifier.fillMaxSize(),
      topBar = {
        CenterAlignedTopAppBar(
            title = {
              Text(
                  text = when (activeTab) {
                    0 -> "SwiftDown"
                    1 -> "Mis Descargas"
                    else -> "Configuración Pixel"
                  },
                  fontWeight = FontWeight.Bold
              )
            },
            colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                containerColor = MaterialTheme.colorScheme.surfaceContainer
            )
        )
      },
      bottomBar = {
        NavigationBar(
            containerColor = MaterialTheme.colorScheme.surfaceContainer
        ) {
          NavigationBarItem(
              selected = activeTab == 0,
              onClick = { viewModel.setTab(0) },
              modifier = Modifier.testTag("nav_tab_downloader"),
              icon = {
                Icon(
                    imageVector = if (activeTab == 0) Icons.Filled.Download else Icons.Outlined.Download,
                    contentDescription = "Descargar"
                )
              },
              label = { Text("Descargar") }
          )
          NavigationBarItem(
              selected = activeTab == 1,
              onClick = { viewModel.setTab(1) },
              modifier = Modifier.testTag("nav_tab_history"),
              icon = {
                Icon(
                    imageVector = if (activeTab == 1) Icons.Filled.Folder else Icons.Outlined.Folder,
                    contentDescription = "Historial"
                )
              },
              label = { Text("Historial (${downloads.size})") }
          )
          NavigationBarItem(
              selected = activeTab == 2,
              onClick = { viewModel.setTab(2) },
              modifier = Modifier.testTag("nav_tab_settings"),
              icon = {
                Icon(
                    imageVector = if (activeTab == 2) Icons.Filled.Settings else Icons.Outlined.Settings,
                    contentDescription = "Configuración"
                )
              },
              label = { Text("Ajustes") }
          )
        }
      }
  ) { innerPadding ->
    when (activeTab) {
      0 -> DownloaderScreen(
          urlInput = urlInput,
          onUrlChange = viewModel::onUrlInputChanged,
          isAnalyzing = isAnalyzing,
          analyzedVideo = analyzedVideo,
          selectedOption = selectedOption,
          noWatermarkEnabled = noWatermarkEnabled,
          errorMessage = errorMessage,
          onPasteClick = { viewModel.pasteFromClipboard(context) },
          onAnalyzeClick = viewModel::analyzeUrl,
          onSelectOption = viewModel::selectOption,
          onToggleNoWatermark = viewModel::toggleNoWatermark,
          onStartDownload = viewModel::startDownload,
          modifier = Modifier.padding(innerPadding)
      )
      1 -> HistoryScreen(
          downloads = downloads,
          searchQuery = searchQuery,
          historyFilter = historyFilter,
          onSearchQueryChange = viewModel::setSearchQuery,
          onHistoryFilterChange = viewModel::setHistoryFilter,
          onPauseDownload = viewModel::pauseDownload,
          onResumeDownload = viewModel::resumeDownload,
          onDeleteDownload = viewModel::deleteDownload,
          onShareFile = { viewModel.shareFile(context, it) },
          onClearHistory = viewModel::clearHistory,
          onOpenPreview = viewModel::openVideoPreview,
          modifier = Modifier.padding(innerPadding)
      )
      else -> SettingsScreen(
          themeMode = themeMode,
          useDynamicColors = useDynamicColors,
          defaultQuality = defaultQuality,
          autoPaste = autoPaste,
          noWatermarkDefault = noWatermarkEnabled,
          onThemeModeChange = viewModel::setThemeMode,
          onDynamicColorsChange = viewModel::setUseDynamicColors,
          onDefaultQualityChange = viewModel::setDefaultQuality,
          onAutoPasteChange = viewModel::setAutoPaste,
          onNoWatermarkDefaultChange = viewModel::toggleNoWatermark,
          onClearHistory = viewModel::clearHistory,
          modifier = Modifier.padding(innerPadding)
      )
    }

    // Video Player Preview Dialog
    previewVideoItem?.let { item ->
      VideoPlayerDialog(
          item = item,
          onDismiss = viewModel::closeVideoPreview,
          onShare = { viewModel.shareFile(context, item) }
      )
    }
  }
}
