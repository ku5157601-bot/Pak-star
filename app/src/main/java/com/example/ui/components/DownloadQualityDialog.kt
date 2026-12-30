package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.model.VideoItem
import com.example.ui.theme.*

data class DownloadQualityOption(
    val id: String,
    val title: String,
    val description: String,
    val estimatedSize: String,
    val isRecommended: Boolean = false
)

@Composable
fun DownloadQualityDialog(
    video: VideoItem,
    onDismiss: () -> Unit,
    onStartDownload: (quality: String, estimatedSize: String) -> Unit
) {
    val options = listOf(
        DownloadQualityOption(
            id = "1080p",
            title = "1080p Full HD (لوړ کیفیت)",
            description = "Crisp vertical playback with full fidelity",
            estimatedSize = "22.4 MB",
            isRecommended = true
        ),
        DownloadQualityOption(
            id = "720p",
            title = "720p Standard HD (معیاري)",
            description = "Optimized for mobile data savings",
            estimatedSize = "11.8 MB"
        ),
        DownloadQualityOption(
            id = "480p",
            title = "480p Data Saver (چټک ډاونلوډ)",
            description = "Fast download on 3G / slow connections",
            estimatedSize = "5.6 MB"
        ),
        DownloadQualityOption(
            id = "mp3",
            title = "MP3 Audio Only (صرف سندره / غږ)",
            description = "Audio & Rubab folk music track only",
            estimatedSize = "3.2 MB"
        )
    )

    var selectedOption by remember { mutableStateOf(options.first()) }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .clip(RoundedCornerShape(22.dp)),
            color = DarkSurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(14.dp)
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
                        Surface(
                            shape = CircleShape,
                            color = PakEmerald.copy(alpha = 0.2f),
                            modifier = Modifier.size(38.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.Download,
                                    contentDescription = "Download",
                                    tint = PakEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }

                        Column {
                            Text(
                                text = "Download Video | ویډیو ډاونلوډ کړئ",
                                fontSize = 16.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary
                            )
                            Text(
                                text = "Save for offline watching without internet",
                                fontSize = 11.sp,
                                color = TextSecondary
                            )
                        }
                    }

                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Close",
                            tint = TextSecondary
                        )
                    }
                }

                HorizontalDivider(color = DarkBorder, thickness = 0.8.dp)

                // Video Preview Snippet
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = DarkSurface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(10.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(44.dp)
                                .clip(RoundedCornerShape(6.dp))
                                .background(Color(video.gradientStartHex)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.PlayArrow,
                                contentDescription = "Play",
                                tint = Color.White,
                                modifier = Modifier.size(22.dp)
                            )
                        }

                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = video.title,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.Bold,
                                color = TextPrimary,
                                maxLines = 1
                            )
                            Text(
                                text = "${video.creator.displayName} • ${video.category.displayName}",
                                fontSize = 10.sp,
                                color = TextSecondary
                            )
                        }
                    }
                }

                Text(
                    text = "Select Download Quality:",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = TextSecondary
                )

                // Quality Options List
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    options.forEach { option ->
                        val isSelected = selectedOption.id == option.id
                        Surface(
                            shape = RoundedCornerShape(14.dp),
                            color = if (isSelected) PakEmeraldDark.copy(alpha = 0.5f) else DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) PakEmerald else DarkBorder
                            ),
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedOption = option }
                                .testTag("download_option_${option.id}")
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(12.dp),
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                                    modifier = Modifier.weight(1f)
                                ) {
                                    RadioButton(
                                        selected = isSelected,
                                        onClick = { selectedOption = option },
                                        colors = RadioButtonDefaults.colors(selectedColor = PakEmerald)
                                    )

                                    Column {
                                        Row(
                                            verticalAlignment = Alignment.CenterVertically,
                                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                                        ) {
                                            Text(
                                                text = option.title,
                                                fontSize = 13.sp,
                                                fontWeight = FontWeight.Bold,
                                                color = if (isSelected) PakEmeraldLight else TextPrimary
                                            )
                                            if (option.isRecommended) {
                                                Surface(
                                                    shape = RoundedCornerShape(8.dp),
                                                    color = PakEmerald
                                                ) {
                                                    Text(
                                                        text = "BEST",
                                                        fontSize = 9.sp,
                                                        fontWeight = FontWeight.ExtraBold,
                                                        color = Color.Black,
                                                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 2.dp)
                                                    )
                                                }
                                            }
                                        }

                                        Text(
                                            text = option.description,
                                            fontSize = 10.sp,
                                            color = TextMuted
                                        )
                                    }
                                }

                                Text(
                                    text = option.estimatedSize,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PakEmeraldLight else TextSecondary
                                )
                            }
                        }
                    }
                }

                // Storage location badge
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Default.Folder,
                        contentDescription = "Folder",
                        tint = TextMuted,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = "Saved to Android Downloads/PakShorts/",
                        fontSize = 10.sp,
                        color = TextMuted
                    )
                }

                // Download Button
                Button(
                    onClick = {
                        onStartDownload(selectedOption.id, selectedOption.estimatedSize)
                        onDismiss()
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PakEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(48.dp)
                        .testTag("confirm_download_btn")
                ) {
                    Icon(
                        imageVector = Icons.Default.Download,
                        contentDescription = "Download",
                        tint = Color.Black
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Download Now (${selectedOption.estimatedSize})",
                        color = Color.Black,
                        fontSize = 14.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
