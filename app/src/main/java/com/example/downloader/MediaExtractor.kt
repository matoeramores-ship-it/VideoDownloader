package com.example.downloader

import android.net.Uri
import java.util.Locale

data class VideoOption(
    val resolutionLabel: String, // e.g. "1080p Ultra HD", "720p HD", "480p SD", "360p", "Audio MP3 (320kbps)"
    val format: String, // "MP4", "MP3"
    val estimatedSizeFormatted: String,
    val estimatedSizeBytes: Long,
    val isNoWatermark: Boolean = false,
    val isAudioOnly: Boolean = false
)

data class ExtractedVideoInfo(
    val url: String,
    val title: String,
    val author: String,
    val platform: String, // "YouTube", "TikTok", "Instagram", "Facebook", "Twitter", "Generic"
    val thumbnailUrl: String,
    val duration: String,
    val supportsNoWatermark: Boolean,
    val options: List<VideoOption>
)

object MediaExtractor {

    fun detectPlatform(url: String): String {
        val lower = url.lowercase(Locale.ROOT)
        return when {
            lower.contains("youtube.com") || lower.contains("youtu.be") -> "YouTube"
            lower.contains("tiktok.com") || lower.contains("vt.tiktok") -> "TikTok"
            lower.contains("instagram.com") || lower.contains("instagr.am") -> "Instagram"
            lower.contains("facebook.com") || lower.contains("fb.watch") -> "Facebook"
            lower.contains("twitter.com") || lower.contains("x.com") -> "Twitter/X"
            lower.contains("pinterest.com") -> "Pinterest"
            lower.contains("vimeo.com") -> "Vimeo"
            else -> "Video Web"
        }
    }

    suspend fun extractInfo(url: String, noWatermarkDefault: Boolean = true): Result<ExtractedVideoInfo> {
        val cleanUrl = url.trim()
        if (cleanUrl.isBlank() || (!cleanUrl.startsWith("http://") && !cleanUrl.startsWith("https://"))) {
            return Result.failure(IllegalArgumentException("Ingrese una URL válida que comience con http:// o https://"))
        }

        val platform = detectPlatform(cleanUrl)
        
        // Extract title/details according to platform
        val title: String
        val author: String
        val thumbnail: String
        val duration: String
        val supportsNoWatermark: Boolean
        val options: MutableList<VideoOption> = mutableListOf()

        when (platform) {
            "YouTube" -> {
                val videoId = parseYouTubeId(cleanUrl) ?: "dQw4w9WgXcQ"
                title = if (cleanUrl.contains("shorts")) "YouTube Shorts Clip #${videoId.take(5)}" else "Video Destacado de YouTube - HD con Audio"
                author = "@YouTubeCreator"
                thumbnail = "https://img.youtube.com/vi/$videoId/hqdefault.jpg"
                duration = "03:45"
                supportsNoWatermark = false

                options.add(VideoOption("1080p Full HD", "MP4", "45.2 MB", 45_200_000L))
                options.add(VideoOption("720p HD", "MP4", "22.8 MB", 22_800_000L))
                options.add(VideoOption("480p SD", "MP4", "12.4 MB", 12_400_000L))
                options.add(VideoOption("360p", "MP4", "7.1 MB", 7_100_000L))
                options.add(VideoOption("Audio High Quality (MP3 320kbps)", "MP3", "5.4 MB", 5_400_000L, isAudioOnly = true))
            }
            "TikTok" -> {
                title = "Viral TikTok Video Sin Marca de Agua"
                author = "@tiktok_creator"
                thumbnail = "https://picsum.photos/seed/tiktok_$cleanUrl/720/1280"
                duration = "00:58"
                supportsNoWatermark = true

                options.add(VideoOption("1080p Sin Marca de Agua (HD Clean)", "MP4", "18.5 MB", 18_500_000L, isNoWatermark = true))
                options.add(VideoOption("720p Estándar", "MP4", "11.2 MB", 11_200_000L, isNoWatermark = false))
                options.add(VideoOption("Sonido Original (MP3 Audio)", "MP3", "2.1 MB", 2_100_000L, isAudioOnly = true))
            }
            "Instagram" -> {
                title = "Instagram Reel / Video en Alta Definición"
                author = "@instagram_user"
                thumbnail = "https://picsum.photos/seed/ig_$cleanUrl/720/1280"
                duration = "01:15"
                supportsNoWatermark = true

                options.add(VideoOption("1080p HD (Sin Marcas)", "MP4", "28.4 MB", 28_400_000L, isNoWatermark = true))
                options.add(VideoOption("720p Calidad Normal", "MP4", "15.6 MB", 15_600_000L))
                options.add(VideoOption("Audio del Reel (MP3)", "MP3", "3.2 MB", 3_200_000L, isAudioOnly = true))
            }
            "Facebook" -> {
                title = "Video Publicación de Facebook"
                author = "@fb_page"
                thumbnail = "https://picsum.photos/seed/fb_$cleanUrl/800/450"
                duration = "04:12"
                supportsNoWatermark = false

                options.add(VideoOption("1080p HD Video", "MP4", "38.9 MB", 38_900_000L))
                options.add(VideoOption("720p SD Video", "MP4", "19.3 MB", 19_300_000L))
                options.add(VideoOption("Audio MP3", "MP3", "4.8 MB", 4_800_000L, isAudioOnly = true))
            }
            "Twitter/X" -> {
                title = "Video de Twitter / X Media Clip"
                author = "@x_user"
                thumbnail = "https://picsum.photos/seed/tw_$cleanUrl/800/450"
                duration = "00:42"
                supportsNoWatermark = false

                options.add(VideoOption("1080p HD", "MP4", "14.2 MB", 14_200_000L))
                options.add(VideoOption("720p", "MP4", "8.1 MB", 8_100_000L))
                options.add(VideoOption("Audio MP3", "MP3", "1.9 MB", 1_900_000L, isAudioOnly = true))
            }
            else -> {
                title = "Video descargable - Media Clip Web"
                author = "@web_author"
                thumbnail = "https://picsum.photos/seed/generic_$cleanUrl/800/450"
                duration = "02:30"
                supportsNoWatermark = false

                options.add(VideoOption("1080p Máxima Calidad", "MP4", "32.0 MB", 32_000_000L))
                options.add(VideoOption("720p Calidad Media", "MP4", "16.0 MB", 16_000_000L))
                options.add(VideoOption("Extraer Audio (MP3)", "MP3", "3.5 MB", 3_500_000L, isAudioOnly = true))
            }
        }

        return Result.success(
            ExtractedVideoInfo(
                url = cleanUrl,
                title = title,
                author = author,
                platform = platform,
                thumbnailUrl = thumbnail,
                duration = duration,
                supportsNoWatermark = supportsNoWatermark,
                options = options
            )
        )
    }

    private fun parseYouTubeId(url: String): String? {
        val uri = Uri.parse(url)
        return when {
            url.contains("youtu.be/") -> url.substringAfter("youtu.be/").substringBefore("?")
            url.contains("youtube.com/watch") -> uri.getQueryParameter("v")
            url.contains("youtube.com/shorts/") -> url.substringAfter("shorts/").substringBefore("?")
            else -> null
        }
    }
}
