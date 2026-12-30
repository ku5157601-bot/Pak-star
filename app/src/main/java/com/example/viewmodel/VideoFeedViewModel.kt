package com.example.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import android.content.Context
import com.example.data.MockDataProvider
import com.example.model.*
import com.example.util.AndroidVideoDownloader
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import java.util.UUID

data class FeedUiState(
    val selectedCategory: VideoCategory = VideoCategory.ALL,
    val searchQuery: String = "",
    val allVideos: List<VideoItem> = MockDataProvider.initialVideos,
    val activeCommentsVideo: VideoItem? = null,
    val activeShareVideo: VideoItem? = null,
    val activeDownloadDialogVideo: VideoItem? = null,
    val activeCreatorProfile: Creator? = null,
    val isUploadDialogOpen: Boolean = false,
    val isCameraRecorderOpen: Boolean = false,
    val isTalentCompetitionDialogOpen: Boolean = false,
    val isInstallAppDialogOpen: Boolean = false,
    val isEditProfileDialogOpen: Boolean = false,
    val userProfile: UserProfile = UserProfile(),
    val activeCompetition: TalentCompetition = MockDataProvider.sampleCompetition,
    val userSavedVideoIds: Set<String> = emptySet(),
    val userFollowedCreatorIds: Set<String> = emptySet(),
    val downloadStatusMap: Map<String, DownloadStatus> = emptyMap(),
    val downloadProgressMap: Map<String, Float> = emptyMap(),
    val downloadedVideosMap: Map<String, DownloadedVideoInfo> = emptyMap(),
    val isSoundMuted: Boolean = false,
    val isPlaying: Boolean = true,
    val onlyPashtoQuickToggle: Boolean = false,
    val notificationMessage: String? = null
)

class VideoFeedViewModel : ViewModel() {

    private val _uiState = MutableStateFlow(FeedUiState())
    val uiState: StateFlow<FeedUiState> = _uiState.asStateFlow()

    fun selectCategory(category: VideoCategory) {
        _uiState.update { current ->
            current.copy(
                selectedCategory = category,
                onlyPashtoQuickToggle = category == VideoCategory.PASHTO
            )
        }
    }

    fun toggleOnlyPashto(enabled: Boolean) {
        _uiState.update { current ->
            current.copy(
                onlyPashtoQuickToggle = enabled,
                selectedCategory = if (enabled) VideoCategory.PASHTO else VideoCategory.ALL
            )
        }
    }

    fun handleDeepLink(videoId: String) {
        _uiState.update { current ->
            val targetVideo = current.allVideos.find { it.id == videoId }
            if (targetVideo != null) {
                val reordered = listOf(targetVideo) + (current.allVideos - targetVideo)
                current.copy(
                    allVideos = reordered,
                    selectedCategory = VideoCategory.ALL,
                    notificationMessage = "Opened shared video: ${targetVideo.title.take(25)}... 🎬"
                )
            } else current
        }
    }

    fun updateSearchQuery(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
    }

    fun togglePlayPause() {
        _uiState.update { it.copy(isPlaying = !it.isPlaying) }
    }

    fun toggleMute() {
        _uiState.update { it.copy(isSoundMuted = !it.isSoundMuted) }
    }

    fun toggleLike(videoId: String) {
        _uiState.update { current ->
            val updatedVideos = current.allVideos.map { video ->
                if (video.id == videoId) {
                    val newIsLiked = !video.isLiked
                    val newCount = if (newIsLiked) video.likesCount + 1 else (video.likesCount - 1).coerceAtLeast(0)
                    video.copy(isLiked = newIsLiked, likesCount = newCount)
                } else video
            }
            current.copy(allVideos = updatedVideos)
        }
    }

    fun toggleBookmark(videoId: String) {
        _uiState.update { current ->
            val isCurrentlyBookmarked = current.userSavedVideoIds.contains(videoId)
            val updatedSaved = if (isCurrentlyBookmarked) {
                current.userSavedVideoIds - videoId
            } else {
                current.userSavedVideoIds + videoId
            }
            val updatedVideos = current.allVideos.map { video ->
                if (video.id == videoId) {
                    video.copy(isBookmarked = !isCurrentlyBookmarked)
                } else video
            }
            current.copy(
                userSavedVideoIds = updatedSaved,
                allVideos = updatedVideos,
                notificationMessage = if (!isCurrentlyBookmarked) "Saved to Bookmarks" else "Removed from Bookmarks"
            )
        }
    }

    fun toggleFollowCreator(creatorId: String) {
        _uiState.update { current ->
            val isFollowing = current.userFollowedCreatorIds.contains(creatorId)
            val updatedFollowed = if (isFollowing) {
                current.userFollowedCreatorIds - creatorId
            } else {
                current.userFollowedCreatorIds + creatorId
            }
            val updatedVideos = current.allVideos.map { video ->
                if (video.creator.id == creatorId) {
                    val delta = if (isFollowing) -1 else 1
                    val newFollowerCount = (video.creator.followersCount + delta).coerceAtLeast(0)
                    val updatedCreator = video.creator.copy(followersCount = newFollowerCount)
                    video.copy(
                        creator = updatedCreator,
                        isFollowing = !isFollowing
                    )
                } else video
            }
            current.copy(
                userFollowedCreatorIds = updatedFollowed,
                allVideos = updatedVideos,
                notificationMessage = if (!isFollowing) "Following creator!" else "Unfollowed"
            )
        }
    }

    fun openComments(video: VideoItem) {
        _uiState.update { it.copy(activeCommentsVideo = video) }
    }

    fun closeComments() {
        _uiState.update { it.copy(activeCommentsVideo = null) }
    }

    fun openShareSheet(video: VideoItem) {
        _uiState.update { it.copy(activeShareVideo = video) }
    }

    fun closeShareSheet() {
        _uiState.update { it.copy(activeShareVideo = null) }
    }

    fun openDownloadDialog(video: VideoItem) {
        _uiState.update { it.copy(activeDownloadDialogVideo = video) }
    }

    fun closeDownloadDialog() {
        _uiState.update { it.copy(activeDownloadDialogVideo = null) }
    }

    fun startDownload(
        video: VideoItem,
        quality: String = "1080p HD",
        estimatedSize: String = "18.4 MB",
        context: Context
    ) {
        // Enqueue system download
        AndroidVideoDownloader.enqueueDownload(context, video, quality)
        val localPath = AndroidVideoDownloader.saveOfflineMetadata(context, video)

        _uiState.update { current ->
            current.copy(
                downloadStatusMap = current.downloadStatusMap + (video.id to DownloadStatus.DOWNLOADING),
                downloadProgressMap = current.downloadProgressMap + (video.id to 0.20f),
                activeDownloadDialogVideo = null,
                notificationMessage = "Downloading '${video.title.take(20)}...' to Downloads folder 📥"
            )
        }

        // Simulate progression for responsive UI feedback
        viewModelScope.launch {
            delay(400)
            _uiState.update { current ->
                current.copy(downloadProgressMap = current.downloadProgressMap + (video.id to 0.55f))
            }
            delay(500)
            _uiState.update { current ->
                current.copy(downloadProgressMap = current.downloadProgressMap + (video.id to 0.85f))
            }
            delay(400)
            val downloadedInfo = DownloadedVideoInfo(
                videoId = video.id,
                title = video.title,
                categoryName = video.category.displayName,
                creatorName = video.creator.displayName,
                fileSizeFormatted = estimatedSize,
                quality = quality,
                localUri = localPath
            )
            _uiState.update { current ->
                current.copy(
                    downloadStatusMap = current.downloadStatusMap + (video.id to DownloadStatus.DOWNLOADED),
                    downloadProgressMap = current.downloadProgressMap + (video.id to 1.0f),
                    downloadedVideosMap = current.downloadedVideosMap + (video.id to downloadedInfo),
                    notificationMessage = "Downloaded '${video.title.take(22)}...' (${estimatedSize})! Watch offline anytime. ✅"
                )
            }
        }
    }

    fun deleteDownloadedVideo(videoId: String, context: Context) {
        AndroidVideoDownloader.removeOfflineFile(context, videoId)
        _uiState.update { current ->
            current.copy(
                downloadStatusMap = current.downloadStatusMap + (videoId to DownloadStatus.NOT_DOWNLOADED),
                downloadProgressMap = current.downloadProgressMap - videoId,
                downloadedVideosMap = current.downloadedVideosMap - videoId,
                notificationMessage = "Video removed from offline downloads."
            )
        }
    }

    fun incrementShareCount(videoId: String) {
        _uiState.update { current ->
            val updatedVideos = current.allVideos.map { video ->
                if (video.id == videoId) {
                    video.copy(sharesCount = video.sharesCount + 1)
                } else video
            }
            current.copy(
                allVideos = updatedVideos,
                notificationMessage = "Video shared! 🔗"
            )
        }
    }

    fun addComment(videoId: String, commentText: String, authorName: String = "You (Pashto Viewer)") {
        if (commentText.isBlank()) return
        val newComment = Comment(
            id = "c_${UUID.randomUUID()}",
            authorName = authorName,
            authorUsername = "@pak_user",
            authorAvatarUrl = "",
            text = commentText.trim(),
            timestamp = "Just now",
            likesCount = 0
        )

        _uiState.update { current ->
            val updatedVideos = current.allVideos.map { video ->
                if (video.id == videoId) {
                    val newComments = listOf(newComment) + video.comments
                    video.copy(
                        comments = newComments,
                        commentsCount = video.commentsCount + 1
                    )
                } else video
            }
            val updatedActive = updatedVideos.find { it.id == videoId }
            current.copy(
                allVideos = updatedVideos,
                activeCommentsVideo = updatedActive
            )
        }
    }

    fun voteForTalentEntry(videoId: String) {
        _uiState.update { current ->
            val updatedVideos = current.allVideos.map { video ->
                if (video.id == videoId) {
                    video.copy(talentCompetitionVotes = video.talentCompetitionVotes + 1)
                } else video
            }
            current.copy(
                allVideos = updatedVideos,
                notificationMessage = "Voted for Talent Star Week #14! 🌟"
            )
        }
    }

    fun voteForLeaderboardContestant(rank: Int) {
        _uiState.update { current ->
            val comp = current.activeCompetition
            val updatedContestants = comp.topContestants.map { contestant ->
                if (contestant.rank == rank) {
                    contestant.copy(votesCount = contestant.votesCount + 1)
                } else contestant
            }
            current.copy(
                activeCompetition = comp.copy(topContestants = updatedContestants),
                notificationMessage = "Talent Star vote registered! ⭐"
            )
        }
    }

    fun openUploadDialog() {
        _uiState.update { it.copy(isUploadDialogOpen = true) }
    }

    fun closeUploadDialog() {
        _uiState.update { it.copy(isUploadDialogOpen = false) }
    }

    fun openCameraRecorder() {
        _uiState.update { it.copy(isCameraRecorderOpen = true, isUploadDialogOpen = false) }
    }

    fun closeCameraRecorder() {
        _uiState.update { it.copy(isCameraRecorderOpen = false) }
    }

    fun openTalentCompetitionDialog() {
        _uiState.update { it.copy(isTalentCompetitionDialogOpen = true) }
    }

    fun closeTalentCompetitionDialog() {
        _uiState.update { it.copy(isTalentCompetitionDialogOpen = false) }
    }

    fun openInstallAppDialog() {
        _uiState.update { it.copy(isInstallAppDialogOpen = true) }
    }

    fun closeInstallAppDialog() {
        _uiState.update { it.copy(isInstallAppDialogOpen = false) }
    }

    fun triggerAppInstall(context: Context) {
        _uiState.update {
            it.copy(
                isInstallAppDialogOpen = false,
                notificationMessage = "Downloading PakShorts v1.0.apk... Tap notification to finish install! 📲"
            )
        }
        try {
            val intent = android.content.Intent(android.content.Intent.ACTION_VIEW).apply {
                setDataAndType(
                    android.net.Uri.parse("https://pakshorts.app/download/PakShorts_v1.0.apk"),
                    "application/vnd.android.package-archive"
                )
                flags = android.content.Intent.FLAG_ACTIVITY_NEW_TASK or android.content.Intent.FLAG_GRANT_READ_URI_PERMISSION
            }
            context.startActivity(intent)
        } catch (e: Exception) {
            // Handled gracefully in UI notification
        }
    }

    fun openCreatorProfile(creator: Creator) {
        _uiState.update { it.copy(activeCreatorProfile = creator) }
    }

    fun openEditProfileDialog() {
        _uiState.update { it.copy(isEditProfileDialogOpen = true) }
    }

    fun closeEditProfileDialog() {
        _uiState.update { it.copy(isEditProfileDialogOpen = false) }
    }

    fun updateUserProfile(
        displayName: String,
        username: String,
        bio: String,
        location: String,
        avatarUrl: String
    ) {
        _uiState.update { current ->
            val updatedProfile = current.userProfile.copy(
                displayName = displayName,
                username = username,
                bio = bio,
                location = location,
                avatarUrl = avatarUrl
            )

            // Also update any uploaded videos by this user
            val updatedVideos = current.allVideos.map { video ->
                if (video.creator.id == updatedProfile.id) {
                    val updatedCreator = video.creator.copy(
                        displayName = displayName,
                        username = username,
                        avatarUrl = avatarUrl,
                        location = location,
                        bio = bio
                    )
                    video.copy(creator = updatedCreator)
                } else video
            }

            current.copy(
                userProfile = updatedProfile,
                allVideos = updatedVideos,
                isEditProfileDialogOpen = false,
                notificationMessage = "Profile updated successfully! ✅"
            )
        }
    }

    fun closeCreatorProfile() {
        _uiState.update { it.copy(activeCreatorProfile = null) }
    }

    fun dismissNotification() {
        _uiState.update { it.copy(notificationMessage = null) }
    }

    fun uploadVideo(
        title: String,
        description: String,
        category: VideoCategory,
        language: String,
        soundTitle: String,
        isTalentContest: Boolean,
        tags: List<String>,
        durationSeconds: Int = 45,
        isRecordedWithCamera: Boolean = false
    ) {
        val userProf = _uiState.value.userProfile
        val newVideo = VideoItem(
            id = "user_vid_${UUID.randomUUID()}",
            title = title,
            description = description,
            category = category,
            language = language,
            creator = Creator(
                id = userProf.id,
                username = userProf.username,
                displayName = userProf.displayName,
                avatarUrl = userProf.avatarUrl,
                isVerified = true,
                location = userProf.location,
                bio = userProf.bio,
                followersCount = userProf.followersCount
            ),
            soundTitle = if (soundTitle.isBlank()) "Original Audio - My Voice" else soundTitle,
            soundArtist = if (isRecordedWithCamera) "Live CameraX Audio" else "Local Sound Studio",
            likesCount = 1,
            commentsCount = 0,
            sharesCount = 0,
            viewsCount = 1,
            durationSeconds = durationSeconds,
            tags = tags,
            isLiked = true,
            isTalentCompetitionEntry = isTalentContest,
            talentCompetitionVotes = if (isTalentContest) 1 else 0,
            gradientStartHex = when {
                isRecordedWithCamera -> 0xFF00796B
                category == VideoCategory.PASHTO -> 0xFF004D40
                category == VideoCategory.TALENT_STAR -> 0xFFE65100
                category == VideoCategory.VILLAGE_LIFE -> 0xFF33691E
                category == VideoCategory.LEARN_60 -> 0xFF0D47A1
                category == VideoCategory.FUNNY_PK -> 0xFF880E4F
                else -> 0xFF1B5E20
            },
            gradientEndHex = 0xFF06140E,
            badgeLabel = if (isTalentContest) "⭐ TALENT ENTRY" else if (isRecordedWithCamera) "🎥 CAMERA SHORT" else when (category) {
                VideoCategory.PASHTO -> "پښتو ویډیو"
                VideoCategory.VILLAGE_LIFE -> "کلیوال ژوند"
                VideoCategory.LEARN_60 -> "سیکھیں 60s"
                VideoCategory.FUNNY_PK -> "فنی کلپ"
                else -> "NEW"
            }
        )

        _uiState.update { current ->
            current.copy(
                allVideos = listOf(newVideo) + current.allVideos,
                selectedCategory = category,
                isUploadDialogOpen = false,
                isCameraRecorderOpen = false,
                notificationMessage = if (isRecordedWithCamera) "Recorded short published successfully via CameraX! 🎥✨" else "Video published successfully! 🎉"
            )
        }
    }
}
