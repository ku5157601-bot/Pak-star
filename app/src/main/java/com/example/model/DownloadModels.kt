package com.example.model

enum class DownloadStatus {
    NOT_DOWNLOADED,
    DOWNLOADING,
    DOWNLOADED,
    FAILED
}

data class DownloadedVideoInfo(
    val videoId: String,
    val title: String,
    val categoryName: String,
    val creatorName: String,
    val fileSizeFormatted: String = "18.4 MB",
    val quality: String = "1080p HD",
    val localUri: String = "",
    val downloadedAt: Long = System.currentTimeMillis()
)
