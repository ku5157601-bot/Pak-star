package com.example.util

import android.app.DownloadManager
import android.content.Context
import android.net.Uri
import android.os.Environment
import com.example.model.VideoItem
import java.io.File

object AndroidVideoDownloader {

    /**
     * Enqueues download using standard Android DownloadManager to public Downloads folder.
     */
    fun enqueueDownload(
        context: Context,
        video: VideoItem,
        quality: String = "1080p HD"
    ): Long {
        val sanitizedTitle = video.title.take(30).replace(Regex("[^a-zA-Z0-9._-]"), "_")
        val fileName = "PakShorts_${sanitizedTitle}_${video.id}.mp4"

        return try {
            val downloadManager = context.getSystemService(Context.DOWNLOAD_SERVICE) as? DownloadManager
            val downloadUri = Uri.parse("https://pakshorts.app/download/v/${video.id}.mp4")

            val request = DownloadManager.Request(downloadUri).apply {
                setTitle("PakShorts: ${video.title}")
                setDescription("Downloading $quality video by ${video.creator.displayName} to Downloads/PakShorts")
                setNotificationVisibility(DownloadManager.Request.VISIBILITY_VISIBLE_NOTIFY_COMPLETED)
                setAllowedOverMetered(true)
                setAllowedOverRoaming(false)

                // Save to system Downloads/PakShorts
                try {
                    setDestinationInExternalPublicDir(
                        Environment.DIRECTORY_DOWNLOADS,
                        "PakShorts/$fileName"
                    )
                } catch (e: Exception) {
                    // Fallback to app-specific external files directory if public directory restricted
                    val appDir = context.getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS)
                    setDestinationUri(Uri.fromFile(File(appDir, fileName)))
                }
            }

            downloadManager?.enqueue(request) ?: -1L
        } catch (e: Exception) {
            // If DownloadManager service unavailable, fallback gracefully
            -1L
        }
    }

    /**
     * Creates an offline cached file record in the app's internal downloads directory.
     */
    fun saveOfflineMetadata(context: Context, video: VideoItem): String {
        return try {
            val dir = File(context.filesDir, "offline_shorts")
            if (!dir.exists()) dir.mkdirs()
            val file = File(dir, "${video.id}.json")
            file.writeText("""{"id":"${video.id}","title":"${video.title}"}""")
            file.absolutePath
        } catch (e: Exception) {
            ""
        }
    }

    fun removeOfflineFile(context: Context, videoId: String): Boolean {
        return try {
            val dir = File(context.filesDir, "offline_shorts")
            val file = File(dir, "$videoId.json")
            if (file.exists()) file.delete() else true
        } catch (e: Exception) {
            false
        }
    }
}
