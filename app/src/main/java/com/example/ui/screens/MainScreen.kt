package com.example.ui.screens

import android.content.Intent
import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.pager.VerticalPager
import androidx.compose.foundation.pager.rememberPagerState
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.model.DownloadStatus
import com.example.model.DownloadedVideoInfo
import com.example.model.UserProfile
import com.example.model.VideoCategory
import com.example.model.VideoItem
import coil.compose.AsyncImage
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.VideoFeedViewModel
import kotlinx.coroutines.delay

enum class NavTab {
    FEED, DISCOVER, UPLOAD, COMPETITION, PROFILE
}

@Composable
fun MainScreen(
    viewModel: VideoFeedViewModel,
    modifier: Modifier = Modifier
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    var currentTab by remember { mutableStateOf(NavTab.FEED) }
    var showSearchBar by remember { mutableStateOf(false) }

    // Filter videos based on selected category and search query
    val filteredVideos = remember(uiState.allVideos, uiState.selectedCategory, uiState.searchQuery) {
        uiState.allVideos.filter { video ->
            val matchesCategory = when (uiState.selectedCategory) {
                VideoCategory.ALL -> true
                else -> video.category == uiState.selectedCategory
            }

            val matchesSearch = if (uiState.searchQuery.isBlank()) {
                true
            } else {
                val q = uiState.searchQuery.lowercase()
                video.title.lowercase().contains(q) ||
                        video.description.lowercase().contains(q) ||
                        video.creator.displayName.lowercase().contains(q) ||
                        video.tags.any { it.lowercase().contains(q) }
            }

            matchesCategory && matchesSearch
        }
    }

    // Dismiss notification automatically
    LaunchedEffect(uiState.notificationMessage) {
        if (uiState.notificationMessage != null) {
            delay(2500)
            viewModel.dismissNotification()
        }
    }

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = Color.Black,
        bottomBar = {
            // Material 3 Bottom Navigation Bar with insets padding
            Surface(
                color = DarkSurface.copy(alpha = 0.95f),
                border = androidx.compose.foundation.BorderStroke(0.8.dp, DarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .navigationBarsPadding()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(58.dp)
                        .padding(horizontal = 8.dp),
                    horizontalArrangement = Arrangement.SpaceAround,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    // Feed
                    BottomNavItem(
                        icon = if (currentTab == NavTab.FEED) Icons.Default.PlayCircle else Icons.Outlined.PlayCircleOutline,
                        label = "Shorts",
                        isSelected = currentTab == NavTab.FEED,
                        onClick = { currentTab = NavTab.FEED },
                        testTag = "nav_feed"
                    )

                    // Discover
                    BottomNavItem(
                        icon = if (currentTab == NavTab.DISCOVER) Icons.Default.Explore else Icons.Outlined.Explore,
                        label = "Discover",
                        isSelected = currentTab == NavTab.DISCOVER,
                        onClick = { currentTab = NavTab.DISCOVER },
                        testTag = "nav_discover"
                    )

                    // Upload (Elevated Center Button)
                    Box(
                        modifier = Modifier
                            .size(46.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(PakEmerald)
                            .clickable {
                                viewModel.openUploadDialog()
                            }
                            .testTag("nav_upload_button"),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = "Upload video",
                            tint = Color.Black,
                            modifier = Modifier.size(28.dp)
                        )
                    }

                    // Talent Star Competitions
                    BottomNavItem(
                        icon = if (currentTab == NavTab.COMPETITION) Icons.Default.EmojiEvents else Icons.Outlined.EmojiEvents,
                        label = "Talent Star",
                        isSelected = currentTab == NavTab.COMPETITION,
                        onClick = {
                            currentTab = NavTab.COMPETITION
                            viewModel.openTalentCompetitionDialog()
                        },
                        testTag = "nav_competitions"
                    )

                    // Profile
                    BottomNavItem(
                        icon = if (currentTab == NavTab.PROFILE) Icons.Default.Person else Icons.Outlined.Person,
                        label = "Profile",
                        isSelected = currentTab == NavTab.PROFILE,
                        onClick = { currentTab = NavTab.PROFILE },
                        testTag = "nav_profile"
                    )
                }
            }
        }
    ) { paddingValues ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(bottom = paddingValues.calculateBottomPadding())
        ) {
            when (currentTab) {
                NavTab.FEED -> {
                    if (filteredVideos.isEmpty()) {
                        // Empty State for Category Filter
                        Box(
                            modifier = Modifier
                                .fillMaxSize()
                                .background(DarkBackground)
                                .padding(24.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Column(
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VideoLibrary,
                                    contentDescription = "No videos",
                                    tint = PakEmerald,
                                    modifier = Modifier.size(56.dp)
                                )
                                Text(
                                    text = "No videos found in this filter",
                                    fontSize = 17.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary
                                )
                                Text(
                                    text = "Try switching category or be the first to upload!",
                                    fontSize = 13.sp,
                                    color = TextSecondary
                                )
                                Button(
                                    onClick = { viewModel.selectCategory(VideoCategory.ALL) },
                                    colors = ButtonDefaults.buttonColors(containerColor = PakEmerald),
                                    shape = RoundedCornerShape(12.dp)
                                ) {
                                    Text("Show All Videos", color = Color.Black, fontWeight = FontWeight.Bold)
                                }
                            }
                        }
                    } else {
                        // Vertical Video Feed Pager
                        val pagerState = rememberPagerState(pageCount = { filteredVideos.size })

                        VerticalPager(
                            state = pagerState,
                            modifier = Modifier
                                .fillMaxSize()
                                .testTag("vertical_video_pager")
                        ) { page ->
                            val video = filteredVideos[page]
                            VideoPlayerCard(
                                video = video,
                                isPlaying = uiState.isPlaying,
                                isMuted = uiState.isSoundMuted,
                                downloadStatus = uiState.downloadStatusMap[video.id] ?: DownloadStatus.NOT_DOWNLOADED,
                                downloadProgress = uiState.downloadProgressMap[video.id] ?: 0f,
                                onTogglePlayPause = { viewModel.togglePlayPause() },
                                onToggleMute = { viewModel.toggleMute() },
                                onLikeClick = { viewModel.toggleLike(video.id) },
                                onCommentsClick = { viewModel.openComments(video) },
                                onShareClick = { viewModel.openShareSheet(video) },
                                onBookmarkClick = { viewModel.toggleBookmark(video.id) },
                                onDownloadClick = { viewModel.openDownloadDialog(video) },
                                onFollowClick = { viewModel.toggleFollowCreator(video.creator.id) },
                                onCreatorClick = { viewModel.openCreatorProfile(video.creator) },
                                onTalentVoteClick = { viewModel.voteForTalentEntry(video.id) }
                            )
                        }
                    }

                    // Top Floating Category Filter & Search System
                    CategoryFilterBar(
                        selectedCategory = uiState.selectedCategory,
                        onCategorySelected = { cat -> viewModel.selectCategory(cat) },
                        onlyPashtoEnabled = uiState.onlyPashtoQuickToggle,
                        onToggleOnlyPashto = { enabled -> viewModel.toggleOnlyPashto(enabled) },
                        searchQuery = uiState.searchQuery,
                        onSearchQueryChange = { viewModel.updateSearchQuery(it) },
                        onOpenInstallApp = { viewModel.openInstallAppDialog() },
                        onOpenTalentContest = { viewModel.openTalentCompetitionDialog() },
                        modifier = Modifier
                            .align(Alignment.TopCenter)
                            .statusBarsPadding()
                    )
                }

                NavTab.DISCOVER -> {
                    DiscoverScreenView(
                        allVideos = uiState.allVideos,
                        onSelectCategory = { cat ->
                            viewModel.selectCategory(cat)
                            currentTab = NavTab.FEED
                        },
                        onSelectVideo = { vid ->
                            viewModel.selectCategory(vid.category)
                            currentTab = NavTab.FEED
                        }
                    )
                }

                NavTab.COMPETITION -> {
                    // Open the competition dialog directly and show preview
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(DarkBackground),
                        contentAlignment = Alignment.Center
                    ) {
                        Column(
                            horizontalAlignment = Alignment.CenterHorizontally,
                            verticalArrangement = Arrangement.spacedBy(14.dp),
                            modifier = Modifier.padding(20.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Default.EmojiEvents,
                                contentDescription = "Trophy",
                                tint = TalentGold,
                                modifier = Modifier.size(64.dp)
                            )
                            Text(
                                text = "Talent Star Week #14",
                                fontSize = 20.sp,
                                fontWeight = FontWeight.ExtraBold,
                                color = TalentGold
                            )
                            Text(
                                text = "Grand Prize: Rs. 100,000 + Golden Badge\nVote for your favorite singing, dancing & poetry stars!",
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                color = TextPrimary,
                                fontSize = 13.sp
                            )
                            Button(
                                onClick = { viewModel.openTalentCompetitionDialog() },
                                colors = ButtonDefaults.buttonColors(containerColor = TalentGold),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Text("Open Leaderboard & Auditions", color = Color.Black, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                }

                NavTab.PROFILE -> {
                    val myVideos = uiState.allVideos.filter { it.creator.id == uiState.userProfile.id }
                    ProfileScreenView(
                        userProfile = uiState.userProfile,
                        myUploadedVideos = myVideos,
                        savedVideos = uiState.allVideos.filter { uiState.userSavedVideoIds.contains(it.id) },
                        downloadedVideos = uiState.downloadedVideosMap,
                        onOpenEditProfile = { viewModel.openEditProfileDialog() },
                        onOpenUpload = { viewModel.openUploadDialog() },
                        onOpenRecordCamera = { viewModel.openCameraRecorder() },
                        onOpenInstallApp = { viewModel.openInstallAppDialog() },
                        onSelectVideo = { vid ->
                            viewModel.selectCategory(vid.category)
                            currentTab = NavTab.FEED
                        },
                        onDeleteDownloadedVideo = { videoId ->
                            viewModel.deleteDownloadedVideo(videoId, context)
                        }
                    )
                }

                NavTab.UPLOAD -> {
                    // Fallback if tab pressed
                    LaunchedEffect(Unit) {
                        viewModel.openUploadDialog()
                        currentTab = NavTab.FEED
                    }
                }
            }

            // Floating Toast / Notification Pill
            AnimatedVisibility(
                visible = uiState.notificationMessage != null,
                enter = fadeIn() + slideInVertically(initialOffsetY = { -40 }),
                exit = fadeOut() + slideOutVertically(targetOffsetY = { -40 }),
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 80.dp)
                    .statusBarsPadding()
            ) {
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = DarkSurfaceElevated,
                    border = androidx.compose.foundation.BorderStroke(1.dp, PakEmerald),
                    shadowElevation = 8.dp
                ) {
                    Text(
                        text = uiState.notificationMessage ?: "",
                        color = PakEmeraldLight,
                        fontSize = 13.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 16.dp, vertical = 9.dp)
                    )
                }
            }
        }
    }

    // Modal Bottom Sheet: Comments
    uiState.activeCommentsVideo?.let { activeVid ->
        CommentsBottomSheet(
            video = activeVid,
            onDismiss = { viewModel.closeComments() },
            onAddComment = { text -> viewModel.addComment(activeVid.id, text) }
        )
    }

    // Modal Bottom Sheet: Share & Deep Link Generator
    uiState.activeShareVideo?.let { shareVid ->
        ShareVideoBottomSheet(
            video = shareVid,
            onDismiss = { viewModel.closeShareSheet() },
            onDownloadClick = { viewModel.openDownloadDialog(shareVid) },
            onShareCompleted = { videoId -> viewModel.incrementShareCount(videoId) }
        )
    }

    // Modal Dialog: Download Quality Selection
    uiState.activeDownloadDialogVideo?.let { downloadVid ->
        DownloadQualityDialog(
            video = downloadVid,
            onDismiss = { viewModel.closeDownloadDialog() },
            onStartDownload = { quality, size ->
                viewModel.startDownload(downloadVid, quality, size, context)
            }
        )
    }

    // Modal Dialog: Upload Video
    if (uiState.isUploadDialogOpen) {
        UploadVideoDialog(
            onDismiss = { viewModel.closeUploadDialog() },
            onOpenRecordCamera = { viewModel.openCameraRecorder() },
            onUpload = { title, desc, cat, lang, sound, isContest, tags ->
                viewModel.uploadVideo(title, desc, cat, lang, sound, isContest, tags)
                currentTab = NavTab.FEED
            }
        )
    }

    // Modal Dialog: CameraX Video Recorder
    if (uiState.isCameraRecorderOpen) {
        CameraRecorderDialog(
            onDismiss = { viewModel.closeCameraRecorder() },
            onUploadRecordedVideo = { title, desc, cat, lang, sound, isContest, tags, _, duration ->
                viewModel.uploadVideo(
                    title = title,
                    description = desc,
                    category = cat,
                    language = lang,
                    soundTitle = sound,
                    isTalentContest = isContest,
                    tags = tags,
                    durationSeconds = duration,
                    isRecordedWithCamera = true
                )
                currentTab = NavTab.FEED
            }
        )
    }

    // Modal Dialog: Talent Star Competition
    if (uiState.isTalentCompetitionDialogOpen) {
        TalentStarCompetitionDialog(
            competition = uiState.activeCompetition,
            onDismiss = { viewModel.closeTalentCompetitionDialog() },
            onVoteContestant = { rank -> viewModel.voteForLeaderboardContestant(rank) },
            onEnterCompetition = {
                viewModel.closeTalentCompetitionDialog()
                viewModel.openUploadDialog()
            }
        )
    }

    // Modal Dialog: Creator Profile
    uiState.activeCreatorProfile?.let { creator ->
        val creatorVideos = uiState.allVideos.filter { it.creator.id == creator.id }
        CreatorProfileDialog(
            creator = creator,
            creatorVideos = creatorVideos,
            isFollowing = uiState.userFollowedCreatorIds.contains(creator.id),
            onDismiss = { viewModel.closeCreatorProfile() },
            onToggleFollow = { viewModel.toggleFollowCreator(creator.id) },
            onSelectVideo = { /* Open video */ }
        )
    }

    // Modal Dialog: Install App System
    if (uiState.isInstallAppDialogOpen) {
        InstallAppDialog(
            onDismiss = { viewModel.closeInstallAppDialog() },
            onInstallNow = { ctx -> viewModel.triggerAppInstall(ctx) }
        )
    }

    // Modal Dialog: Edit Profile
    if (uiState.isEditProfileDialogOpen) {
        EditProfileDialog(
            currentProfile = uiState.userProfile,
            onDismiss = { viewModel.closeEditProfileDialog() },
            onSaveProfile = { displayName, username, bio, location, avatarUrl ->
                viewModel.updateUserProfile(displayName, username, bio, location, avatarUrl)
            }
        )
    }
}

@Composable
private fun BottomNavItem(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    label: String,
    isSelected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center,
        modifier = Modifier
            .clickable(onClick = onClick)
            .padding(horizontal = 10.dp, vertical = 4.dp)
            .testTag(testTag)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = label,
            tint = if (isSelected) PakEmerald else TextMuted,
            modifier = Modifier.size(22.dp)
        )
        Text(
            text = label,
            fontSize = 10.sp,
            fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
            color = if (isSelected) PakEmerald else TextMuted
        )
    }
}

@Composable
private fun DiscoverScreenView(
    allVideos: List<VideoItem>,
    onSelectCategory: (VideoCategory) -> Unit,
    onSelectVideo: (VideoItem) -> Unit
) {
    val trendingHashtags = listOf(
        Pair("#PashtoShorts", "3.4M Views"),
        Pair("#TalentStarPK", "1.9M Views"),
        Pair("#SwatAttan", "920K Views"),
        Pair("#DehatiVibes", "840K Views"),
        Pair("#LearnIn60s", "1.2M Views"),
        Pair("#DesiComedy", "2.1M Views")
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(horizontal = 16.dp, vertical = 12.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Text(
                text = "Discover Trending Topics 🇵🇰",
                fontSize = 20.sp,
                fontWeight = FontWeight.ExtraBold,
                color = TextPrimary
            )
            Text(
                text = "Explore the best of Pashto culture, Pakistani talent, and village traditions",
                fontSize = 12.sp,
                color = TextSecondary
            )
        }

        // Hashtag Pills
        item {
            Text(
                text = "Trending Hashtags",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                trendingHashtags.forEach { (tag, views) ->
                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = DarkSurfaceElevated,
                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                        modifier = Modifier.clickable { }
                    ) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(text = tag, color = PakEmeraldLight, fontWeight = FontWeight.Bold, fontSize = 12.sp)
                            Text(text = views, color = TextMuted, fontSize = 10.sp)
                        }
                    }
                }
            }
        }

        // Channels & Categories Spotlight
        item {
            Text(
                text = "Featured Pakistani Channels",
                fontSize = 14.sp,
                fontWeight = FontWeight.Bold,
                color = TextPrimary
            )
            Spacer(modifier = Modifier.height(8.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                FeaturedChannelCard(
                    title = "پښتو ویډیوګانې | Pashto Shorts",
                    description = "Classical Rubab, Attan dance, Rehman Baba Kalam, KPK cultural beauty",
                    color = PashtoCrimson,
                    onClick = { onSelectCategory(VideoCategory.PASHTO) }
                )
                FeaturedChannelCard(
                    title = "Talent Star Competitions",
                    description = "Singing, dancing, Urdu & Pashto poetry, hosting talent hunt with prizes",
                    color = TalentGold,
                    onClick = { onSelectCategory(VideoCategory.TALENT_STAR) }
                )
                FeaturedChannelCard(
                    title = "Village Life Shorts | کلیوال ژوند",
                    description = "Dehati zindagi, farming, animals, fresh dhabas across Pakistan villages",
                    color = VillageAmber,
                    onClick = { onSelectCategory(VideoCategory.VILLAGE_LIFE) }
                )
                FeaturedChannelCard(
                    title = "Learn in 60 Seconds | ۶۰ ثانیې",
                    description = "1-minute spoken English, freelancing, IT tricks, and general knowledge",
                    color = LearnBlue,
                    onClick = { onSelectCategory(VideoCategory.LEARN_60) }
                )
            }
        }
    }
}

@Composable
private fun FeaturedChannelCard(
    title: String,
    description: String,
    color: Color,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = DarkSurfaceElevated,
        border = androidx.compose.foundation.BorderStroke(1.dp, color.copy(alpha = 0.4f)),
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
    ) {
        Row(
            modifier = Modifier.padding(14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(10.dp)
                    .clip(CircleShape)
                    .background(color)
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, fontWeight = FontWeight.Bold, fontSize = 14.sp, color = TextPrimary)
                Text(text = description, fontSize = 11.sp, color = TextSecondary)
            }
            Icon(
                imageVector = Icons.Default.ChevronRight,
                contentDescription = "Go",
                tint = TextSecondary,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun ProfileScreenView(
    userProfile: UserProfile,
    myUploadedVideos: List<VideoItem>,
    savedVideos: List<VideoItem>,
    downloadedVideos: Map<String, DownloadedVideoInfo>,
    onOpenEditProfile: () -> Unit,
    onOpenUpload: () -> Unit,
    onOpenRecordCamera: () -> Unit = {},
    onOpenInstallApp: () -> Unit = {},
    onSelectVideo: (VideoItem) -> Unit,
    onDeleteDownloadedVideo: (String) -> Unit
) {
    var selectedProfileTab by remember { mutableIntStateOf(0) } // 0: Uploads, 1: Saved, 2: Downloads

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(DarkBackground)
            .statusBarsPadding()
            .padding(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Profile Header Card
        item {
            Surface(
                shape = RoundedCornerShape(20.dp),
                color = DarkSurfaceElevated,
                border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(16.dp)
                    ) {
                        // Avatar with edit badge
                        Box(
                            modifier = Modifier
                                .size(76.dp)
                                .clip(CircleShape)
                                .background(PakEmeraldDark)
                                .border(2.5.dp, PakEmerald, CircleShape)
                                .clickable { onOpenEditProfile() }
                                .testTag("profile_avatar_image"),
                            contentAlignment = Alignment.Center
                        ) {
                            if (userProfile.avatarUrl.isNotBlank()) {
                                AsyncImage(
                                    model = userProfile.avatarUrl,
                                    contentDescription = "Profile Avatar",
                                    modifier = Modifier.fillMaxSize()
                                )
                            } else {
                                Text(
                                    text = userProfile.displayName.take(2).uppercase(),
                                    color = Color.White,
                                    fontSize = 24.sp,
                                    fontWeight = FontWeight.ExtraBold
                                )
                            }

                            // Edit icon badge
                            Box(
                                modifier = Modifier
                                    .align(Alignment.BottomEnd)
                                    .size(24.dp)
                                    .clip(CircleShape)
                                    .background(PakEmerald)
                                    .border(1.5.dp, DarkSurface, CircleShape),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Default.Edit,
                                    contentDescription = "Edit Profile Picture",
                                    tint = Color.Black,
                                    modifier = Modifier.size(13.dp)
                                )
                            }
                        }

                        // Name, Handle & Location
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = userProfile.displayName,
                                    fontSize = 18.sp,
                                    fontWeight = FontWeight.ExtraBold,
                                    color = TextPrimary
                                )
                                Icon(
                                    imageVector = Icons.Default.CheckCircle,
                                    contentDescription = "Verified",
                                    tint = PakEmerald,
                                    modifier = Modifier.size(16.dp)
                                )
                            }

                            Text(
                                text = userProfile.username,
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Medium,
                                color = TextSecondary
                            )

                            if (userProfile.location.isNotBlank()) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp),
                                    modifier = Modifier.padding(top = 2.dp)
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.LocationOn,
                                        contentDescription = "Location",
                                        tint = PakEmeraldLight,
                                        modifier = Modifier.size(13.dp)
                                    )
                                    Text(
                                        text = userProfile.location,
                                        fontSize = 11.sp,
                                        color = TextMuted
                                    )
                                }
                            }
                        }
                    }

                    // Bio
                    if (userProfile.bio.isNotBlank()) {
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = DarkSurface.copy(alpha = 0.6f),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Text(
                                text = userProfile.bio,
                                fontSize = 12.sp,
                                color = TextPrimary.copy(alpha = 0.9f),
                                lineHeight = 17.sp,
                                modifier = Modifier.padding(10.dp)
                            )
                        }
                    }

                    // Stats: Following, Followers, Total Likes, My Uploads
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceAround
                    ) {
                        ProfileStatItem(
                            count = "${userProfile.followingCount}",
                            label = "Following",
                            color = TextPrimary
                        )
                        ProfileStatItem(
                            count = if (userProfile.followersCount >= 1000) "%.1fk".format(userProfile.followersCount / 1000f) else "${userProfile.followersCount}",
                            label = "Followers",
                            color = TextPrimary
                        )
                        ProfileStatItem(
                            count = if (userProfile.totalLikesReceived >= 1000) "%.1fk".format(userProfile.totalLikesReceived / 1000f) else "${userProfile.totalLikesReceived}",
                            label = "Likes",
                            color = TalentGold
                        )
                        ProfileStatItem(
                            count = "${myUploadedVideos.size}",
                            label = "Uploads",
                            color = PakEmeraldLight
                        )
                    }

                    // Action buttons: Record Camera, Edit Profile, Upload, Install App
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Button(
                            onClick = onOpenRecordCamera,
                            colors = ButtonDefaults.buttonColors(containerColor = PakEmerald),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1.1f)
                                .testTag("profile_record_camera_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Record Camera",
                                tint = Color.Black,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Record", color = Color.Black, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        FilledTonalButton(
                            onClick = onOpenEditProfile,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = DarkSurface,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(0.8.dp, DarkBorder),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_edit_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Edit,
                                contentDescription = "Edit Profile",
                                tint = TextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text("Edit", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        FilledTonalButton(
                            onClick = onOpenUpload,
                            colors = ButtonDefaults.filledTonalButtonColors(
                                containerColor = DarkBorder,
                                contentColor = TextPrimary
                            ),
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("profile_upload_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.CloudUpload,
                                contentDescription = "Upload",
                                tint = TextPrimary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text("Upload", fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }

                        OutlinedButton(
                            onClick = onOpenInstallApp,
                            shape = RoundedCornerShape(12.dp),
                            border = androidx.compose.foundation.BorderStroke(1.dp, PakEmerald),
                            modifier = Modifier
                                .weight(0.9f)
                                .testTag("profile_install_app_btn")
                        ) {
                            Icon(
                                imageVector = Icons.Default.Download,
                                contentDescription = "Install App",
                                tint = PakEmeraldLight,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(2.dp))
                            Text("App", color = PakEmeraldLight, fontWeight = FontWeight.Bold, fontSize = 11.sp)
                        }
                    }
                }
            }
        }

        // 3-way Tab Bar: Uploads, Saved, Offline Downloads
        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .background(DarkSurfaceElevated, RoundedCornerShape(14.dp))
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                // Tab 0: My Uploads
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedProfileTab == 0) PakEmerald else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedProfileTab = 0 }
                        .testTag("tab_my_videos")
                ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Uploads (${myUploadedVideos.size})",
                            color = if (selectedProfileTab == 0) Color.Black else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                // Tab 1: Saved
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedProfileTab == 1) PakEmerald else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedProfileTab = 1 }
                        .testTag("tab_saved_videos")
                ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Saved (${savedVideos.size})",
                            color = if (selectedProfileTab == 1) Color.Black else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }

                // Tab 2: Downloads
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (selectedProfileTab == 2) PakEmerald else Color.Transparent,
                    modifier = Modifier
                        .weight(1f)
                        .clickable { selectedProfileTab = 2 }
                        .testTag("tab_offline_downloads")
                ) {
                    Box(modifier = Modifier.padding(vertical = 8.dp), contentAlignment = Alignment.Center) {
                        Text(
                            text = "Downloads (${downloadedVideos.size})",
                            color = if (selectedProfileTab == 2) Color.Black else TextSecondary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }

        // Tab Contents
        when (selectedProfileTab) {
            0 -> {
                // My Uploaded Videos Tab
                if (myUploadedVideos.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DarkSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.VideoCall,
                                    contentDescription = "No uploaded videos",
                                    tint = PakEmerald,
                                    modifier = Modifier.size(46.dp)
                                )
                                Text(
                                    text = "No Videos Uploaded Yet",
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 15.sp
                                )
                                Text(
                                    text = "Share your Pashto melodies, village life, or talent auditions with millions of viewers across Pakistan!",
                                    color = TextSecondary,
                                    fontSize = 12.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                                Row(
                                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Button(
                                        onClick = onOpenRecordCamera,
                                        colors = ButtonDefaults.buttonColors(containerColor = PakEmerald),
                                        shape = RoundedCornerShape(10.dp),
                                        modifier = Modifier.testTag("empty_state_record_camera_btn")
                                    ) {
                                        Icon(imageVector = Icons.Default.Videocam, contentDescription = null, tint = Color.Black)
                                        Spacer(modifier = Modifier.width(6.dp))
                                        Text("Record Short", color = Color.Black, fontWeight = FontWeight.Bold)
                                    }

                                    OutlinedButton(
                                        onClick = onOpenUpload,
                                        shape = RoundedCornerShape(10.dp),
                                        border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder)
                                    ) {
                                        Text("Upload Video", color = TextPrimary)
                                    }
                                }
                            }
                        }
                    }
                } else {
                    items(myUploadedVideos) { vid ->
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = DarkSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectVideo(vid) }
                                .testTag("my_video_${vid.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(12.dp)
                            ) {
                                // Thumbnail with play badge
                                Box(
                                    modifier = Modifier
                                        .size(60.dp, 76.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(Color(vid.gradientStartHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.PlayArrow,
                                        contentDescription = "Play",
                                        tint = Color.White,
                                        modifier = Modifier.size(28.dp)
                                    )
                                    if (!vid.badgeLabel.isNullOrBlank()) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = Color.Black.copy(alpha = 0.65f),
                                            modifier = Modifier
                                                .align(Alignment.BottomCenter)
                                                .padding(2.dp)
                                        ) {
                                            Text(
                                                text = "${vid.durationSeconds}s",
                                                color = Color.White,
                                                fontSize = 9.sp,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 1.dp)
                                            )
                                        }
                                    }
                                }

                                Column(modifier = Modifier.weight(1f)) {
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(4.dp),
                                            color = PakEmerald.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = vid.category.displayName,
                                                fontSize = 9.sp,
                                                color = PakEmeraldLight,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                                            )
                                        }
                                        if (vid.isTalentCompetitionEntry) {
                                            Surface(
                                                shape = RoundedCornerShape(4.dp),
                                                color = TalentGold.copy(alpha = 0.25f)
                                            ) {
                                                Text(
                                                    text = "⭐ TALENT ENTRY",
                                                    fontSize = 9.sp,
                                                    color = TalentGold,
                                                    fontWeight = FontWeight.Bold,
                                                    modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                                )
                                            }
                                        }
                                    }

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Text(
                                        text = vid.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = TextPrimary,
                                        maxLines = 2
                                    )

                                    Spacer(modifier = Modifier.height(4.dp))

                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                                    ) {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Visibility,
                                                contentDescription = "Views",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "${vid.viewsCount}",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.Favorite,
                                                contentDescription = "Likes",
                                                tint = PashtoCrimson,
                                                modifier = Modifier.size(13.dp)
                                            )
                                            Text(
                                                text = "${vid.likesCount}",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }

                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(3.dp)
                                        ) {
                                            Icon(
                                                imageVector = Icons.Default.ChatBubble,
                                                contentDescription = "Comments",
                                                tint = TextSecondary,
                                                modifier = Modifier.size(12.dp)
                                            )
                                            Text(
                                                text = "${vid.commentsCount}",
                                                fontSize = 11.sp,
                                                color = TextSecondary
                                            )
                                        }
                                    }
                                }

                                Icon(
                                    imageVector = Icons.Default.ChevronRight,
                                    contentDescription = "Open video",
                                    tint = TextSecondary,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                    }
                }
            }

            1 -> {
                // Saved Videos Tab
                if (savedVideos.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Box(modifier = Modifier.padding(24.dp), contentAlignment = Alignment.Center) {
                                Text(
                                    text = "No saved videos yet. Tap the bookmark icon on any video in the feed to save it here!",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(savedVideos) { vid ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurfaceElevated,
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { onSelectVideo(vid) }
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(Color(vid.gradientStartHex)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(imageVector = Icons.Default.PlayArrow, contentDescription = "Play", tint = Color.White)
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(text = vid.title, fontWeight = FontWeight.Bold, fontSize = 13.sp, color = TextPrimary, maxLines = 1)
                                    Text(text = "${vid.creator.displayName} • ${vid.category.displayName}", fontSize = 11.sp, color = TextSecondary)
                                }
                                Icon(imageVector = Icons.Default.ChevronRight, contentDescription = "Open", tint = TextMuted, modifier = Modifier.size(18.dp))
                            }
                        }
                    }
                }
            }

            2 -> {
                // Offline Downloads Tab
                if (downloadedVideos.isEmpty()) {
                    item {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurface,
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(24.dp),
                                horizontalAlignment = Alignment.CenterHorizontally,
                                verticalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Icon(
                                    imageVector = Icons.Default.DownloadForOffline,
                                    contentDescription = "No downloads",
                                    tint = PakEmeraldLight,
                                    modifier = Modifier.size(40.dp)
                                )
                                Text(
                                    text = "No Offline Downloads Yet",
                                    fontWeight = FontWeight.Bold,
                                    color = TextPrimary,
                                    fontSize = 14.sp
                                )
                                Text(
                                    text = "Tap the Download icon on any short to watch without internet connection (Saved in Downloads/PakShorts).",
                                    color = TextMuted,
                                    fontSize = 12.sp,
                                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                                )
                            }
                        }
                    }
                } else {
                    items(downloadedVideos.values.toList()) { info ->
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = DarkSurfaceElevated,
                            border = androidx.compose.foundation.BorderStroke(0.8.dp, DarkBorder),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Row(
                                modifier = Modifier.padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(10.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(44.dp)
                                        .clip(RoundedCornerShape(8.dp))
                                        .background(PakEmeraldDark),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.FileDownloadDone,
                                        contentDescription = "Downloaded",
                                        tint = PakEmeraldLight,
                                        modifier = Modifier.size(24.dp)
                                    )
                                }
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = info.title,
                                        fontWeight = FontWeight.Bold,
                                        fontSize = 13.sp,
                                        color = TextPrimary,
                                        maxLines = 1
                                    )
                                    Text(
                                        text = "${info.creatorName} • ${info.categoryName}",
                                        fontSize = 11.sp,
                                        color = TextSecondary
                                    )
                                    Row(
                                        verticalAlignment = Alignment.CenterVertically,
                                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                                    ) {
                                        Surface(
                                            shape = RoundedCornerShape(6.dp),
                                            color = PakEmerald.copy(alpha = 0.2f)
                                        ) {
                                            Text(
                                                text = info.quality,
                                                fontSize = 9.sp,
                                                color = PakEmeraldLight,
                                                fontWeight = FontWeight.Bold,
                                                modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                            )
                                        }
                                        Text(
                                            text = "${info.fileSizeFormatted} • Offline Ready",
                                            fontSize = 10.sp,
                                            color = TextMuted
                                        )
                                    }
                                }

                                // Delete button
                                IconButton(
                                    onClick = { onDeleteDownloadedVideo(info.videoId) },
                                    modifier = Modifier.testTag("delete_download_${info.videoId}")
                                ) {
                                    Icon(
                                        imageVector = Icons.Default.Delete,
                                        contentDescription = "Delete download",
                                        tint = Color.Red.copy(alpha = 0.7f),
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun ProfileStatItem(
    count: String,
    label: String,
    color: Color
) {
    Column(horizontalAlignment = Alignment.CenterHorizontally) {
        Text(
            text = count,
            fontWeight = FontWeight.ExtraBold,
            fontSize = 16.sp,
            color = color
        )
        Text(
            text = label,
            fontSize = 11.sp,
            color = TextMuted
        )
    }
}
