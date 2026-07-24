package com.example.data

import android.content.Context
import com.example.downloader.DownloadManagerService
import kotlinx.coroutines.flow.Flow

class DownloadRepository(
    private val downloadDao: DownloadDao,
    val downloadManagerService: DownloadManagerService
) {
    val allDownloads: Flow<List<DownloadItem>> = downloadDao.getAllDownloads()

    fun getDownloadsByStatus(status: String): Flow<List<DownloadItem>> {
        return downloadDao.getDownloadsByStatus(status)
    }

    suspend fun startDownload(
        url: String,
        title: String,
        platform: String,
        author: String,
        resolution: String,
        isNoWatermark: Boolean,
        isAudioOnly: Boolean,
        fileSizeFormatted: String,
        fileSizeBytes: Long,
        thumbnailUrl: String,
        duration: String
    ): Long {
        return downloadManagerService.startDownload(
            url = url,
            title = title,
            platform = platform,
            author = author,
            resolution = resolution,
            isNoWatermark = isNoWatermark,
            isAudioOnly = isAudioOnly,
            fileSizeFormatted = fileSizeFormatted,
            fileSizeBytes = fileSizeBytes,
            thumbnailUrl = thumbnailUrl,
            duration = duration
        )
    }

    fun pauseDownload(id: Long) {
        downloadManagerService.pauseDownload(id)
    }

    fun resumeDownload(item: DownloadItem) {
        downloadManagerService.resumeDownload(item)
    }

    fun deleteDownload(id: Long, deleteFile: Boolean = true) {
        downloadManagerService.deleteDownload(id, deleteFile)
    }

    fun shareFile(context: Context, item: DownloadItem) {
        downloadManagerService.shareFile(context, item)
    }

    suspend fun clearCompleted() {
        downloadDao.clearCompletedDownloads()
    }

    suspend fun clearAll() {
        downloadDao.clearAllDownloads()
    }
}
