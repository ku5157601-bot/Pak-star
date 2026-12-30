package com.example

import com.example.model.VideoCategory
import com.example.viewmodel.VideoFeedViewModel
import org.junit.Assert.*
import org.junit.Test

class ExampleUnitTest {
  @Test
  fun testCategorySelection() {
    val viewModel = VideoFeedViewModel()
    assertEquals(VideoCategory.ALL, viewModel.uiState.value.selectedCategory)

    viewModel.selectCategory(VideoCategory.PASHTO)
    assertEquals(VideoCategory.PASHTO, viewModel.uiState.value.selectedCategory)
    assertTrue(viewModel.uiState.value.onlyPashtoQuickToggle)

    viewModel.selectCategory(VideoCategory.TALENT_STAR)
    assertEquals(VideoCategory.TALENT_STAR, viewModel.uiState.value.selectedCategory)
    assertFalse(viewModel.uiState.value.onlyPashtoQuickToggle)

    viewModel.selectCategory(VideoCategory.VILLAGE_LIFE)
    assertEquals(VideoCategory.VILLAGE_LIFE, viewModel.uiState.value.selectedCategory)

    viewModel.selectCategory(VideoCategory.LEARN_60)
    assertEquals(VideoCategory.LEARN_60, viewModel.uiState.value.selectedCategory)
  }

  @Test
  fun testToggleOnlyPashto() {
    val viewModel = VideoFeedViewModel()
    viewModel.toggleOnlyPashto(true)
    assertEquals(VideoCategory.PASHTO, viewModel.uiState.value.selectedCategory)
    assertTrue(viewModel.uiState.value.onlyPashtoQuickToggle)

    viewModel.toggleOnlyPashto(false)
    assertEquals(VideoCategory.ALL, viewModel.uiState.value.selectedCategory)
    assertFalse(viewModel.uiState.value.onlyPashtoQuickToggle)
  }

  @Test
  fun testLikeVideo() {
    val viewModel = VideoFeedViewModel()
    val video = viewModel.uiState.value.allVideos.first()
    val initialLiked = video.isLiked
    val initialLikes = video.likesCount

    viewModel.toggleLike(video.id)
    val updated = viewModel.uiState.value.allVideos.first { it.id == video.id }
    assertEquals(!initialLiked, updated.isLiked)
    assertEquals(if (!initialLiked) initialLikes + 1 else initialLikes - 1, updated.likesCount)

    viewModel.toggleLike(video.id)
    val reverted = viewModel.uiState.value.allVideos.first { it.id == video.id }
    assertEquals(initialLiked, reverted.isLiked)
    assertEquals(initialLikes, reverted.likesCount)
  }

  @Test
  fun testAddComment() {
    val viewModel = VideoFeedViewModel()
    val video = viewModel.uiState.value.allVideos.first()
    val initialComments = video.commentsCount

    viewModel.addComment(video.id, "ډېر زبردست ویډیو ده وروره!")
    val updated = viewModel.uiState.value.allVideos.first { it.id == video.id }
    assertEquals(initialComments + 1, updated.commentsCount)
    assertEquals("ډېر زبردست ویډیو ده وروره!", updated.comments.first().text)
  }

  @Test
  fun testUploadVideo() {
    val viewModel = VideoFeedViewModel()
    val initialCount = viewModel.uiState.value.allVideos.size

    viewModel.uploadVideo(
      title = "New Swat Valley Rubab Clip",
      description = "Classic Pashto melody from Kalam",
      category = VideoCategory.PASHTO,
      language = "Pashto",
      soundTitle = "Rabab Live",
      isTalentContest = false,
      tags = listOf("#PashtoShorts", "#Swat")
    )

    assertEquals(initialCount + 1, viewModel.uiState.value.allVideos.size)
    val firstVideo = viewModel.uiState.value.allVideos.first()
    assertEquals("New Swat Valley Rubab Clip", firstVideo.title)
    assertEquals(VideoCategory.PASHTO, firstVideo.category)
  }

  @Test
  fun testShareVideoAndIncrementCount() {
    val viewModel = VideoFeedViewModel()
    val video = viewModel.uiState.value.allVideos.first()
    val initialShares = video.sharesCount

    viewModel.openShareSheet(video)
    assertEquals(video.id, viewModel.uiState.value.activeShareVideo?.id)

    viewModel.incrementShareCount(video.id)
    val updated = viewModel.uiState.value.allVideos.first { it.id == video.id }
    assertEquals(initialShares + 1, updated.sharesCount)

    viewModel.closeShareSheet()
    assertNull(viewModel.uiState.value.activeShareVideo)
  }

  @Test
  fun testHandleDeepLink() {
    val viewModel = VideoFeedViewModel()
    val target = viewModel.uiState.value.allVideos.last()

    viewModel.handleDeepLink(target.id)
    val first = viewModel.uiState.value.allVideos.first()
    assertEquals(target.id, first.id)
    assertNotNull(viewModel.uiState.value.notificationMessage)
  }

  @Test
  fun testDownloadDialogState() {
    val viewModel = VideoFeedViewModel()
    val video = viewModel.uiState.value.allVideos.first()

    viewModel.openDownloadDialog(video)
    assertEquals(video.id, viewModel.uiState.value.activeDownloadDialogVideo?.id)

    viewModel.closeDownloadDialog()
    assertNull(viewModel.uiState.value.activeDownloadDialogVideo)
  }

  @Test
  fun testSearchByKeywordAndCreator() {
    val viewModel = VideoFeedViewModel()
    viewModel.updateSearchQuery("Swat")
    assertEquals("Swat", viewModel.uiState.value.searchQuery)

    // Test creator search
    viewModel.updateSearchQuery("Jawad")
    assertEquals("Jawad", viewModel.uiState.value.searchQuery)
    val matches = viewModel.uiState.value.allVideos.filter {
      it.creator.displayName.contains("Jawad", ignoreCase = true)
    }
    assertTrue(matches.isNotEmpty())
  }

  @Test
  fun testInstallAppDialogState() {
    val viewModel = VideoFeedViewModel()
    assertFalse(viewModel.uiState.value.isInstallAppDialogOpen)

    viewModel.openInstallAppDialog()
    assertTrue(viewModel.uiState.value.isInstallAppDialogOpen)

    viewModel.closeInstallAppDialog()
    assertFalse(viewModel.uiState.value.isInstallAppDialogOpen)
  }

  @Test
  fun testUpdateUserProfile() {
    val viewModel = VideoFeedViewModel()
    val initialProfile = viewModel.uiState.value.userProfile
    assertEquals("my_user_profile", initialProfile.id)
    assertEquals(1420, initialProfile.followersCount)
    assertEquals(54, initialProfile.followingCount)

    // Open edit dialog
    viewModel.openEditProfileDialog()
    assertTrue(viewModel.uiState.value.isEditProfileDialogOpen)

    // Update profile bio and picture
    viewModel.updateUserProfile(
      displayName = "Ahmad Pashto Official",
      username = "@ahmad_kpk",
      bio = "Rubab player from Peshawar & daily KPK vlogger 🎵",
      location = "Swat Valley, KPK",
      avatarUrl = "https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d"
    )

    val updatedProfile = viewModel.uiState.value.userProfile
    assertEquals("Ahmad Pashto Official", updatedProfile.displayName)
    assertEquals("@ahmad_kpk", updatedProfile.username)
    assertEquals("Rubab player from Peshawar & daily KPK vlogger 🎵", updatedProfile.bio)
    assertEquals("Swat Valley, KPK", updatedProfile.location)
    assertEquals("https://images.unsplash.com/photo-1507003211169-0a1dd7228f2d", updatedProfile.avatarUrl)
    assertFalse(viewModel.uiState.value.isEditProfileDialogOpen)
    assertNotNull(viewModel.uiState.value.notificationMessage)

    // Verify creator details on the user's uploaded videos are kept in sync
    val myVideos = viewModel.uiState.value.allVideos.filter { it.creator.id == updatedProfile.id }
    assertTrue(myVideos.isNotEmpty())
    assertEquals("Ahmad Pashto Official", myVideos.first().creator.displayName)
    assertEquals("@ahmad_kpk", myVideos.first().creator.username)
  }

  @Test
  fun testMyUploadedVideosInProfile() {
    val viewModel = VideoFeedViewModel()
    val userId = viewModel.uiState.value.userProfile.id
    val initialMyVideos = viewModel.uiState.value.allVideos.filter { it.creator.id == userId }
    assertTrue(initialMyVideos.isNotEmpty())

    // Upload a new video
    viewModel.uploadVideo(
      title = "New Attan Dance with Friends in Bannu",
      description = "Traditional celebratory dance #Attan #KPK",
      category = VideoCategory.PASHTO,
      language = "Pashto",
      soundTitle = "Attan Dhol Beats",
      isTalentContest = true,
      tags = listOf("#Attan", "#Pashto")
    )

    val updatedMyVideos = viewModel.uiState.value.allVideos.filter { it.creator.id == userId }
    assertEquals(initialMyVideos.size + 1, updatedMyVideos.size)
    assertEquals("New Attan Dance with Friends in Bannu", updatedMyVideos.first().title)
  }

  @Test
  fun testCameraRecorderState() {
    val viewModel = VideoFeedViewModel()
    assertFalse(viewModel.uiState.value.isCameraRecorderOpen)

    viewModel.openCameraRecorder()
    assertTrue(viewModel.uiState.value.isCameraRecorderOpen)
    assertFalse(viewModel.uiState.value.isUploadDialogOpen)

    viewModel.closeCameraRecorder()
    assertFalse(viewModel.uiState.value.isCameraRecorderOpen)
  }

  @Test
  fun testUploadCameraRecordedVideo() {
    val viewModel = VideoFeedViewModel()
    val initialCount = viewModel.uiState.value.allVideos.size

    viewModel.openCameraRecorder()
    assertTrue(viewModel.uiState.value.isCameraRecorderOpen)

    // Simulate uploading a video recorded live via CameraX
    viewModel.uploadVideo(
      title = "Peshawar Street Rabab Session Live",
      description = "Recorded live using CameraX API on PakShorts #LiveCamera #Peshawar",
      category = VideoCategory.PASHTO,
      language = "Pashto",
      soundTitle = "Live CameraX Audio",
      isTalentContest = false,
      tags = listOf("#PashtoShorts", "#Live", "#CameraX"),
      durationSeconds = 25,
      isRecordedWithCamera = true
    )

    assertEquals(initialCount + 1, viewModel.uiState.value.allVideos.size)
    assertFalse(viewModel.uiState.value.isCameraRecorderOpen)
    val latestVideo = viewModel.uiState.value.allVideos.first()
    assertEquals("Peshawar Street Rabab Session Live", latestVideo.title)
    assertEquals(25, latestVideo.durationSeconds)
    assertEquals("🎥 CAMERA SHORT", latestVideo.badgeLabel)
    assertEquals("Live CameraX Audio", latestVideo.soundArtist)
    assertTrue(viewModel.uiState.value.notificationMessage?.contains("CameraX") == true)
  }

  @Test
  fun testCommentsSectionFeedbackEngagement() {
    val viewModel = VideoFeedViewModel()
    val video = viewModel.uiState.value.allVideos.first()
    val initialComments = video.commentsCount

    viewModel.openComments(video)
    assertEquals(video.id, viewModel.uiState.value.activeCommentsVideo?.id)

    // User leaves feedback for the creator
    viewModel.addComment(
      videoId = video.id,
      commentText = "Great Rubab playing! Can you play a classic Tapa next?",
      authorName = "Rahim Khan (Viewer)"
    )

    val updatedVideo = viewModel.uiState.value.allVideos.first { it.id == video.id }
    assertEquals(initialComments + 1, updatedVideo.commentsCount)
    assertEquals("Great Rubab playing! Can you play a classic Tapa next?", updatedVideo.comments.first().text)
    assertEquals("Rahim Khan (Viewer)", updatedVideo.comments.first().authorName)

    viewModel.closeComments()
    assertNull(viewModel.uiState.value.activeCommentsVideo)
  }
}
