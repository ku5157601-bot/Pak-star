package com.example.ui.components

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.gestures.detectTapGestures
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.input.pointer.pointerInput
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.DownloadStatus
import com.example.model.VideoCategory
import com.example.model.VideoItem
import com.example.ui.theme.*
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch
import kotlin.math.sin

@Composable
fun VideoPlayerCard(
    video: VideoItem,
    isPlaying: Boolean,
    isMuted: Boolean,
    downloadStatus: DownloadStatus = DownloadStatus.NOT_DOWNLOADED,
    downloadProgress: Float = 0f,
    onTogglePlayPause: () -> Unit,
    onToggleMute: () -> Unit,
    onLikeClick: () -> Unit,
    onCommentsClick: () -> Unit,
    onShareClick: () -> Unit,
    onBookmarkClick: () -> Unit,
    onDownloadClick: () -> Unit = {},
    onFollowClick: () -> Unit,
    onCreatorClick: () -> Unit,
    onTalentVoteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showHeartBurst by remember { mutableStateOf(false) }
    var heartPosition by remember { mutableStateOf(Offset.Zero) }
    val coroutineScope = rememberCoroutineScope()

    // Simulated video playback progress
    var progress by remember { mutableFloatStateOf(0.15f) }

    LaunchedEffect(isPlaying) {
        if (isPlaying) {
            while (true) {
                delay(100)
                progress = (progress + 0.005f).let { if (it > 1f) 0f else it }
            }
        }
    }

    // Dynamic wave animation for simulated live video backdrop
    val infiniteTransition = rememberInfiniteTransition(label = "video_canvas")
    val waveOffset by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 6.28f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 3500, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "wave_anim"
    )

    Box(
        modifier = modifier
            .fillMaxSize()
            .background(Color.Black)
            .pointerInput(video.id) {
                detectTapGestures(
                    onDoubleTap = { offset ->
                        heartPosition = offset
                        showHeartBurst = true
                        onLikeClick()
                        coroutineScope.launch {
                            delay(800)
                            showHeartBurst = false
                        }
                    },
                    onTap = {
                        onTogglePlayPause()
                    }
                )
            }
            .testTag("video_player_card_${video.id}")
    ) {
        // Video Canvas Simulation: Rich cinematic ambient gradient with animated harmonic waveforms
        Canvas(modifier = Modifier.fillMaxSize()) {
            val startColor = Color(video.gradientStartHex)
            val endColor = Color(video.gradientEndHex)

            // Background vertical gradient
            drawRect(
                brush = Brush.verticalGradient(
                    colors = listOf(
                        startColor.copy(alpha = 0.85f),
                        endColor,
                        Color(0xFF03070A)
                    )
                )
            )

            // Animated light orbs & soundwaves in background
            val centerY = size.height * 0.45f
            val amplitude = size.height * 0.04f
            val points = 20
            val step = size.width / points

            for (i in 0 until points) {
                val x = i * step
                val y1 = centerY + sin(waveOffset + i * 0.4f) * amplitude
                val y2 = centerY + sin(waveOffset + i * 0.4f + 1.5f) * (amplitude * 0.6f)

                drawCircle(
                    color = Color.White.copy(alpha = 0.035f),
                    radius = 50f + sin(waveOffset + i) * 15f,
                    center = Offset(x, y1)
                )

                drawLine(
                    color = Color(video.gradientStartHex).copy(alpha = 0.15f),
                    start = Offset(x, y1 - 40f),
                    end = Offset(x, y2 + 60f),
                    strokeWidth = 3f
                )
            }
        }

        // Center Pause Indicator (when paused)
        AnimatedVisibility(
            visible = !isPlaying,
            enter = fadeIn() + scaleIn(initialScale = 0.8f),
            exit = fadeOut() + scaleOut(targetScale = 0.8f),
            modifier = Modifier.align(Alignment.Center)
        ) {
            Surface(
                shape = CircleShape,
                color = Color.Black.copy(alpha = 0.6f),
                modifier = Modifier.size(76.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = Icons.Default.PlayArrow,
                        contentDescription = "Paused",
                        tint = Color.White,
                        modifier = Modifier.size(48.dp)
                    )
                }
            }
        }

        // Double-tap Bursting Heart Animation
        if (showHeartBurst) {
            val scale by animateFloatAsState(
                targetValue = if (showHeartBurst) 1.4f else 0.5f,
                animationSpec = spring(dampingRatio = Spring.DampingRatioMediumBouncy),
                label = "heart_burst"
            )
            Icon(
                imageVector = Icons.Default.Favorite,
                contentDescription = "Liked",
                tint = PashtoCrimson,
                modifier = Modifier
                    .align(Alignment.Center)
                    .scale(scale)
                    .size(90.dp)
            )
        }

        // Top Gradient shadow for category bar readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(140.dp)
                .align(Alignment.TopCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Black.copy(alpha = 0.7f), Color.Transparent)
                    )
                )
        )

        // Bottom Gradient shadow for info text readability
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(260.dp)
                .align(Alignment.BottomCenter)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.88f), Color.Black)
                    )
                )
        )

        // Right Action Buttons Column
        ActionButtonsColumn(
            video = video,
            isPlaying = isPlaying,
            downloadStatus = downloadStatus,
            downloadProgress = downloadProgress,
            onLikeClick = onLikeClick,
            onCommentsClick = onCommentsClick,
            onShareClick = onShareClick,
            onBookmarkClick = onBookmarkClick,
            onDownloadClick = onDownloadClick,
            onFollowClick = onFollowClick,
            onCreatorClick = onCreatorClick,
            onTalentVoteClick = onTalentVoteClick,
            modifier = Modifier
                .align(Alignment.BottomEnd)
                .padding(bottom = 30.dp)
        )

        // Bottom-Left Video Info & Metadata
        Column(
            modifier = Modifier
                .align(Alignment.BottomStart)
                .fillMaxWidth(0.80f)
                .padding(start = 14.dp, bottom = 26.dp, end = 8.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            // Category & Contest Badge
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                if (video.badgeLabel != null) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = when (video.category) {
                            VideoCategory.PASHTO -> PashtoCrimson.copy(alpha = 0.85f)
                            VideoCategory.TALENT_STAR -> TalentGoldDark
                            VideoCategory.VILLAGE_LIFE -> VillageAmber.copy(alpha = 0.85f)
                            VideoCategory.LEARN_60 -> LearnBlue.copy(alpha = 0.85f)
                            else -> PakEmerald
                        }
                    ) {
                        Text(
                            text = video.badgeLabel,
                            color = if (video.category == VideoCategory.TALENT_STAR) Color.Black else Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = Color.White.copy(alpha = 0.18f)
                ) {
                    Text(
                        text = video.language,
                        color = TextPrimary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                    )
                }
            }

            // Creator Row
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                modifier = Modifier.clickable { onCreatorClick() }
            ) {
                Text(
                    text = video.creator.displayName,
                    color = Color.White,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )

                if (video.creator.isVerified) {
                    Icon(
                        imageVector = Icons.Default.CheckCircle,
                        contentDescription = "Verified",
                        tint = PakEmeraldLight,
                        modifier = Modifier.size(15.dp)
                    )
                }

                Text(
                    text = video.creator.username,
                    color = Color.White.copy(alpha = 0.7f),
                    fontSize = 13.sp
                )
            }

            // Video Title & Caption
            Text(
                text = video.title,
                color = Color.White,
                fontSize = 14.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Video Description with Urdu / Pashto text
            Text(
                text = video.description,
                color = Color.White.copy(alpha = 0.9f),
                fontSize = 12.sp,
                lineHeight = 16.sp,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            // Audio Track Pill & Sound Toggle
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.5f),
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, Color.White.copy(alpha = 0.2f)),
                    modifier = Modifier.weight(1f, fill = false)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = "Music",
                            tint = Color.White,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "${video.soundTitle} • ${video.soundArtist}",
                            color = Color.White,
                            fontSize = 11.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                // Quick Share Overlay Chip
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.Black.copy(alpha = 0.6f),
                    border = androidx.compose.foundation.BorderStroke(0.8.dp, PakEmerald.copy(alpha = 0.8f)),
                    modifier = Modifier
                        .clickable { onShareClick() }
                        .testTag("overlay_share_chip")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Share,
                            contentDescription = "Share",
                            tint = PakEmeraldLight,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Share",
                            color = Color.White,
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }

                // Mute/Unmute icon button
                IconButton(
                    onClick = onToggleMute,
                    modifier = Modifier
                        .size(28.dp)
                        .background(Color.Black.copy(alpha = 0.5f), CircleShape)
                        .testTag("mute_unmute_button")
                ) {
                    Icon(
                        imageVector = if (isMuted) Icons.Default.VolumeOff else Icons.Default.VolumeUp,
                        contentDescription = if (isMuted) "Unmute" else "Mute",
                        tint = Color.White,
                        modifier = Modifier.size(15.dp)
                    )
                }
            }

            // Comment & Text Feedback Section directly below video player
            Surface(
                shape = RoundedCornerShape(18.dp),
                color = Color.Black.copy(alpha = 0.55f),
                border = androidx.compose.foundation.BorderStroke(0.8.dp, Color.White.copy(alpha = 0.25f)),
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onCommentsClick() }
                    .testTag("player_comment_section_bar")
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.ChatBubbleOutline,
                        contentDescription = "Leave text feedback",
                        tint = PakEmeraldLight,
                        modifier = Modifier.size(15.dp)
                    )
                    Text(
                        text = if (video.comments.isNotEmpty()) {
                            val topComment = video.comments.first()
                            "${topComment.authorName}: \"${topComment.text.take(28)}...\""
                        } else {
                            "Leave text feedback for @${video.creator.username}..."
                        },
                        color = Color.White.copy(alpha = 0.85f),
                        fontSize = 11.sp,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = PakEmerald.copy(alpha = 0.25f)
                    ) {
                        Text(
                            text = "${video.commentsCount} comments",
                            color = PakEmeraldLight,
                            fontSize = 10.sp,
                            fontWeight = FontWeight.Bold,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
            }
        }

        // Playback Scrub Progress Bar at the very bottom
        LinearProgressIndicator(
            progress = { progress },
            modifier = Modifier
                .fillMaxWidth()
                .height(3.dp)
                .align(Alignment.BottomCenter),
            color = PakEmerald,
            trackColor = Color.White.copy(alpha = 0.2f),
        )
    }
}
