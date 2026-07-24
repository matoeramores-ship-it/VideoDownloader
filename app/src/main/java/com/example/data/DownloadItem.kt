package com.example.data

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "download_items")
data class DownloadItem(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val url: String,
    val title: String,
    val platform: String, // "YouTube", "TikTok", "Instagram", "Facebook", "Twitter", "Generic"
    val author: String,
    val resolution: String, // e.g. "1080p FHD", "720p HD", "480p SD", "Audio MP3"
    val isNoWatermark: Boolean = false,
    val isAudioOnly: Boolean = false,
    val fileSizeFormatted: String,
    val fileSizeBytes: Long,
    val downloadedBytes: Long = 0,
    val progress: Float = 0f, // 0.0 to 1.0
    val status: String, // "QUEUED", "DOWNLOADING", "PAUSED", "COMPLETED", "FAILED"
    val thumbnailUrl: String,
    val localFilePath: String = "",
    val duration: String = "00:00",
    val downloadSpeedFormatted: String = "0 KB/s",
    val timestamp: Long = System.currentTimeMillis()
)
