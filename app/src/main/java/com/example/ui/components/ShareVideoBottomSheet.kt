package com.example.ui.components

import android.content.ClipData
import android.content.ClipboardManager
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.widget.Toast
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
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
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VideoItem
import com.example.ui.theme.*

data class SocialSharePlatform(
    val id: String,
    val name: String,
    val packageName: String?,
    val icon: ImageVector,
    val backgroundColor: Color,
    val isSystemShare: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareVideoBottomSheet(
    video: VideoItem,
    onDismiss: () -> Unit,
    onDownloadClick: () -> Unit = {},
    onShareCompleted: (videoId: String) -> Unit
) {
    val context = LocalContext.current
    var isLinkCopied by remember { mutableStateOf(false) }

    val deepLinkUrl = "https://pakshorts.app/v/${video.id}"
    val shareCaption = "🎬 Watch '${video.title}' by ${video.creator.displayName} on PakShorts!\n🔗 $deepLinkUrl\n#PakShorts #${video.category.name} #PashtoVideos"

    val platforms = listOf(
        SocialSharePlatform(
            id = "whatsapp",
            name = "WhatsApp",
            packageName = "com.whatsapp",
            icon = Icons.Default.Chat,
            backgroundColor = Color(0xFF25D366)
        ),
        SocialSharePlatform(
            id = "facebook",
            name = "Facebook",
            packageName = "com.facebook.katana",
            icon = Icons.Default.Share,
            backgroundColor = Color(0xFF1877F2)
        ),
        SocialSharePlatform(
            id = "instagram",
            name = "Instagram",
            packageName = "com.instagram.android",
            icon = Icons.Default.CameraAlt,
            backgroundColor = Color(0xFFE4405F)
        ),
        SocialSharePlatform(
            id = "twitter",
            name = "X / Twitter",
            packageName = "com.twitter.android",
            icon = Icons.Default.Send,
            backgroundColor = Color(0xFF1DA1F2)
        ),
        SocialSharePlatform(
            id = "sms",
            name = "SMS",
            packageName = null,
            icon = Icons.Default.Message,
            backgroundColor = Color(0xFFFF9800)
        ),
        SocialSharePlatform(
            id = "more",
            name = "More Apps",
            packageName = null,
            icon = Icons.Default.MoreHoriz,
            backgroundColor = Color(0xFF455A64),
            isSystemShare = true
        )
    )

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        containerColor = DarkSurfaceElevated,
        dragHandle = { BottomSheetDefaults.DragHandle() }
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp, vertical = 6.dp),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            // Header
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Share,
                        contentDescription = "Share video",
                        tint = PakEmerald,
                        modifier = Modifier.size(22.dp)
                    )
                    Text(
                        text = "Share Short Video | ویډیو شریکه کړئ",
                        fontSize = 17.sp,
                        fontWeight = FontWeight.Bold,
                        color = TextPrimary
                    )
                }

                IconButton(
                    onClick = onDismiss,
                    modifier = Modifier.testTag("close_share_sheet_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Close,
                        contentDescription = "Close share",
                        tint = TextSecondary
                    )
                }
            }

            // Video Summary Mini-Card
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(0.8.dp, DarkBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(12.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Box(
                        modifier = Modifier
                            .size(52.dp)
                            .clip(RoundedCornerShape(8.dp))
                            .background(Color(video.gradientStartHex)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Default.PlayArrow,
                            contentDescription = "Play",
                            tint = Color.White,
                            modifier = Modifier.size(24.dp)
                        )
                    }

                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = video.title,
                            fontSize = 13.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${video.creator.displayName} • ${video.category.displayName}",
                            fontSize = 11.sp,
                            color = TextSecondary
                        )
                        Text(
                            text = "${video.sharesCount} shares so far",
                            fontSize = 10.sp,
                            color = PakEmeraldLight
                        )
                    }
                }
            }

            // Deep Link Generation & Copy Box
            Text(
                text = "Generated Deep Link:",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = DarkSurface,
                border = androidx.compose.foundation.BorderStroke(1.dp, if (isLinkCopied) PakEmerald else DarkBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("deep_link_copy_card")
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        modifier = Modifier.weight(1f),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Link,
                            contentDescription = "Deep link",
                            tint = PakEmerald,
                            modifier = Modifier.size(18.dp)
                        )
                        Column {
                            Text(
                                text = deepLinkUrl,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = "Deep link / App URL for instant playback",
                                fontSize = 10.sp,
                                color = TextMuted
                            )
                        }
                    }

                    Button(
                        onClick = {
                            val clipboard = context.getSystemService(Context.CLIPBOARD_SERVICE) as ClipboardManager
                            val clip = ClipData.newPlainText("PakShorts Video URL", deepLinkUrl)
                            clipboard.setPrimaryClip(clip)
                            isLinkCopied = true
                            Toast.makeText(context, "Deep link copied to clipboard!", Toast.LENGTH_SHORT).show()
                            onShareCompleted(video.id)
                        },
                        colors = ButtonDefaults.buttonColors(
                            containerColor = if (isLinkCopied) PakEmeraldDark else PakEmerald
                        ),
                        shape = RoundedCornerShape(16.dp),
                        contentPadding = PaddingValues(horizontal = 12.dp, vertical = 4.dp),
                        modifier = Modifier.testTag("copy_deep_link_btn")
                    ) {
                        Icon(
                            imageVector = if (isLinkCopied) Icons.Default.Check else Icons.Default.ContentCopy,
                            contentDescription = "Copy Link",
                            tint = if (isLinkCopied) PakEmeraldLight else Color.Black,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isLinkCopied) "Copied!" else "Copy",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (isLinkCopied) PakEmeraldLight else Color.Black
                        )
                    }
                }
            }

            // Quick Social Share Platforms
            Text(
                text = "Share to Social Media (سوشل میډیا ته ولېږئ):",
                fontSize = 12.sp,
                fontWeight = FontWeight.Bold,
                color = TextSecondary
            )

            LazyRow(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 4.dp),
                horizontalArrangement = Arrangement.spacedBy(16.dp)
            ) {
                items(platforms) { platform ->
                    SocialPlatformItem(
                        platform = platform,
                        onClick = {
                            onShareCompleted(video.id)
                            onDismiss()

                            if (platform.isSystemShare || platform.packageName == null) {
                                // Default system chooser
                                val shareIntent = Intent(Intent.ACTION_SEND).apply {
                                    type = "text/plain"
                                    putExtra(Intent.EXTRA_SUBJECT, video.title)
                                    putExtra(Intent.EXTRA_TEXT, shareCaption)
                                }
                                context.startActivity(Intent.createChooser(shareIntent, "Share Video Via"))
                            } else {
                                // Targeted app sharing with fallback
                                try {
                                    val targetedIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        `package` = platform.packageName
                                        putExtra(Intent.EXTRA_TEXT, shareCaption)
                                    }
                                    context.startActivity(targetedIntent)
                                } catch (e: Exception) {
                                    // Fallback to system share chooser if app not installed
                                    val fallbackIntent = Intent(Intent.ACTION_SEND).apply {
                                        type = "text/plain"
                                        putExtra(Intent.EXTRA_TEXT, shareCaption)
                                    }
                                    context.startActivity(Intent.createChooser(fallbackIntent, "Share with ${platform.name}"))
                                }
                            }
                        }
                    )
                }
            }

            // Quick Download Button
            OutlinedButton(
                onClick = {
                    onDismiss()
                    onDownloadClick()
                },
                shape = RoundedCornerShape(14.dp),
                border = androidx.compose.foundation.BorderStroke(1.dp, PakEmerald),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(46.dp)
                    .testTag("share_sheet_download_btn")
            ) {
                Icon(
                    imageVector = Icons.Default.Download,
                    contentDescription = "Download Video",
                    tint = PakEmerald,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Download Video to Device Storage (Offline)",
                    color = PakEmeraldLight,
                    fontSize = 13.sp,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(10.dp))
        }
    }
}

@Composable
private fun SocialPlatformItem(
    platform: SocialSharePlatform,
    onClick: () -> Unit
) {
    Column(
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.spacedBy(6.dp),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("share_platform_${platform.id}")
    ) {
        Surface(
            shape = CircleShape,
            color = platform.backgroundColor,
            modifier = Modifier.size(48.dp)
        ) {
            Box(contentAlignment = Alignment.Center) {
                Icon(
                    imageVector = platform.icon,
                    contentDescription = platform.name,
                    tint = Color.White,
                    modifier = Modifier.size(22.dp)
                )
            }
        }

        Text(
            text = platform.name,
            fontSize = 11.sp,
            fontWeight = FontWeight.SemiBold,
            color = TextPrimary
        )
    }
}
