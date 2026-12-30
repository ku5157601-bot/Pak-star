package com.example.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.*
import androidx.compose.animation.scaleIn
import androidx.compose.animation.scaleOut
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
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
import androidx.compose.ui.draw.rotate
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import coil.compose.AsyncImage
import com.example.model.DownloadStatus
import com.example.model.VideoItem
import com.example.ui.theme.*

@Composable
fun ActionButtonsColumn(
    video: VideoItem,
    isPlaying: Boolean,
    downloadStatus: DownloadStatus = DownloadStatus.NOT_DOWNLOADED,
    downloadProgress: Float = 0f,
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
    // Disc rotation animation
    val infiniteTransition = rememberInfiniteTransition(label = "disc_rotation")
    val rotation by infiniteTransition.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 4000, easing = LinearEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "rotation_angle"
    )

    Column(
        modifier = modifier
            .padding(end = 12.dp, bottom = 20.dp)
            .width(58.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        // Creator Avatar with Follow Button
        Box(
            modifier = Modifier.size(54.dp),
            contentAlignment = Alignment.TopCenter
        ) {
            Box(
                modifier = Modifier
                    .size(46.dp)
                    .clip(CircleShape)
                    .border(2.dp, if (video.creator.isTalentStarWinner) TalentGold else PakEmerald, CircleShape)
                    .clickable { onCreatorClick() }
                    .testTag("creator_avatar_btn")
            ) {
                if (video.creator.avatarUrl.isNotEmpty()) {
                    AsyncImage(
                        model = video.creator.avatarUrl,
                        contentDescription = "Creator Avatar",
                        modifier = Modifier.fillMaxSize()
                    )
                } else {
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(PakEmeraldDark),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = video.creator.displayName.take(1),
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            fontSize = 18.sp
                        )
                    }
                }
            }

            // Follow '+' badge
            Box(
                modifier = Modifier
                    .align(Alignment.BottomCenter)
                    .size(20.dp)
                    .clip(CircleShape)
                    .background(if (video.isFollowing) PakEmerald else PashtoCrimson)
                    .clickable { onFollowClick() }
                    .testTag("follow_creator_badge"),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = if (video.isFollowing) Icons.Default.Check else Icons.Default.Add,
                    contentDescription = if (video.isFollowing) "Following" else "Follow",
                    tint = Color.White,
                    modifier = Modifier.size(13.dp)
                )
            }
        }

        // Talent Star Vote Button (If this is a competition entry)
        if (video.isTalentCompetitionEntry) {
            ActionButtonItem(
                icon = Icons.Default.Star,
                label = "${formatCount(video.talentCompetitionVotes)} VOTE",
                tint = TalentGold,
                onClick = onTalentVoteClick,
                testTag = "talent_star_vote_btn",
                isHighlighted = true
            )
        }

        // Like Button
        ActionButtonItem(
            icon = if (video.isLiked) Icons.Default.Favorite else Icons.Filled.FavoriteBorder,
            label = formatCount(video.likesCount),
            tint = if (video.isLiked) PashtoCrimson else Color.White,
            onClick = onLikeClick,
            testTag = "like_video_button"
        )

        // Comments Button
        ActionButtonItem(
            icon = Icons.Filled.ChatBubble,
            label = formatCount(video.commentsCount),
            tint = Color.White,
            onClick = onCommentsClick,
            testTag = "comments_video_button"
        )

        // Bookmark Button
        ActionButtonItem(
            icon = if (video.isBookmarked) Icons.Default.Bookmark else Icons.Filled.BookmarkBorder,
            label = if (video.isBookmarked) "Saved" else "Save",
            tint = if (video.isBookmarked) TalentGold else Color.White,
            onClick = onBookmarkClick,
            testTag = "bookmark_video_button"
        )

        // Download Video Button
        when (downloadStatus) {
            DownloadStatus.DOWNLOADING -> {
                Column(
                    horizontalAlignment = Alignment.CenterHorizontally,
                    modifier = Modifier.testTag("downloading_video_progress")
                ) {
                    Surface(
                        shape = CircleShape,
                        color = PakEmeraldDark.copy(alpha = 0.8f),
                        border = androidx.compose.foundation.BorderStroke(1.5.dp, PakEmerald),
                        modifier = Modifier.size(44.dp)
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            CircularProgressIndicator(
                                progress = { downloadProgress },
                                color = PakEmeraldLight,
                                trackColor = Color.White.copy(alpha = 0.2f),
                                strokeWidth = 2.5.dp,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                    }
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = "${(downloadProgress * 100).toInt()}%",
                        color = PakEmeraldLight,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
            DownloadStatus.DOWNLOADED -> {
                ActionButtonItem(
                    icon = Icons.Default.FileDownloadDone,
                    label = "Offline",
                    tint = PakEmeraldLight,
                    onClick = onDownloadClick,
                    testTag = "downloaded_video_button",
                    isHighlighted = true
                )
            }
            else -> {
                ActionButtonItem(
                    icon = Icons.Default.Download,
                    label = "Save",
                    tint = Color.White,
                    onClick = onDownloadClick,
                    testTag = "download_video_button"
                )
            }
        }

        // Share Button
        ActionButtonItem(
            icon = Icons.Filled.Share,
            label = formatCount(video.sharesCount),
            tint = Color.White,
            onClick = onShareClick,
            testTag = "share_video_button"
        )

        // Rotating Music Vinyl Disc
        Box(
            modifier = Modifier
                .size(46.dp)
                .rotate(if (isPlaying) rotation else 0f)
                .clip(CircleShape)
                .background(Color(0xFF1E2228))
                .border(2.dp, Color.White.copy(alpha = 0.4f), CircleShape),
            contentAlignment = Alignment.Center
        ) {
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(PakEmerald)
            )
        }
    }
}

@Composable
private fun ActionButtonItem(
    icon: ImageVector,
    label: String,
    tint: Color,
    onClick: () -> Unit,
    testTag: String,
    isHighlighted: Boolean = false
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Surface(
            shape = CircleShape,
            color = if (isHighlighted) TalentGold.copy(alpha = 0.25f) else Color.Black.copy(alpha = 0.35f),
            border = if (isHighlighted) androidx.compose.foundation.BorderStroke(1.5.dp, TalentGold) else null,
            modifier = Modifier.size(44.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = icon,
                    contentDescription = label,
                    tint = tint,
                    modifier = Modifier.size(26.dp)
                )
            }
        }
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = label,
            color = if (isHighlighted) TalentGold else TextPrimary,
            fontSize = 11.sp,
            fontWeight = FontWeight.Bold
        )
    }
}

private fun formatCount(count: Int): String {
    return when {
        count >= 1_000_000 -> String.format("%.1fM", count / 1_000_000.0)
        count >= 1_000 -> String.format("%.1fK", count / 1_000.0)
        else -> count.toString()
    }
}
