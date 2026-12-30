package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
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
import com.example.model.VideoCategory
import com.example.ui.theme.*

@Composable
fun UploadVideoDialog(
    onDismiss: () -> Unit,
    onOpenRecordCamera: () -> Unit = {},
    onUpload: (
        title: String,
        description: String,
        category: VideoCategory,
        language: String,
        soundTitle: String,
        isTalentContest: Boolean,
        tags: List<String>
    ) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var description by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf(VideoCategory.PASHTO) }
    var selectedLanguage by remember { mutableStateOf("Pashto") }
    var selectedSound by remember { mutableStateOf("Pashto Rubab & Folk Melodies") }
    var isTalentContest by remember { mutableStateOf(false) }
    var tagsInput by remember { mutableStateOf("#PashtoShorts #PakTalent") }

    val categories = listOf(
        VideoCategory.PASHTO,
        VideoCategory.TALENT_STAR,
        VideoCategory.VILLAGE_LIFE,
        VideoCategory.LEARN_60,
        VideoCategory.FUNNY_PK
    )

    val languages = listOf("Pashto", "Urdu", "Punjabi", "English")

    val sounds = listOf(
        "Pashto Rubab & Folk Melodies",
        "Original Voice / Live Audio",
        "Swat Dholak & Surnai Beats",
        "Punjab Desi Tubewell Morning",
        "Lo-Fi Study Beat (60s Learn)"
    )

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth(0.92f)
                .fillMaxHeight(0.90f)
                .clip(RoundedCornerShape(20.dp)),
            color = DarkSurfaceElevated
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(18.dp)
                    .verticalScroll(rememberScrollState()),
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
                            modifier = Modifier.size(36.dp)
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = Icons.Default.CloudUpload,
                                    contentDescription = "Upload",
                                    tint = PakEmerald,
                                    modifier = Modifier.size(20.dp)
                                )
                            }
                        }
                        Text(
                            text = "نوی ویډیو پورته کول | Upload Video",
                            fontSize = 16.sp,
                            fontWeight = FontWeight.Bold,
                            color = TextPrimary
                        )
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

                // CameraX Video Recording Trigger Card
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(1.2.dp, PakEmerald),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(110.dp)
                        .clickable { onOpenRecordCamera() }
                        .testTag("upload_open_camerax_card")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(14.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(64.dp)
                                .clip(RoundedCornerShape(8.dp))
                                .background(PakEmeraldDark)
                                .border(1.dp, PakEmerald, RoundedCornerShape(8.dp)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Default.Videocam,
                                contentDescription = "Camera",
                                tint = PakEmeraldLight,
                                modifier = Modifier.size(32.dp)
                            )
                        }

                        Column(
                            modifier = Modifier.weight(1f),
                            verticalArrangement = Arrangement.spacedBy(3.dp)
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = "Record Live with CameraX",
                                    color = TextPrimary,
                                    fontWeight = FontWeight.Bold,
                                    fontSize = 14.sp
                                )
                                Surface(
                                    shape = RoundedCornerShape(4.dp),
                                    color = PakEmerald.copy(alpha = 0.2f)
                                ) {
                                    Text(
                                        text = "LIVE",
                                        color = PakEmeraldLight,
                                        fontSize = 9.sp,
                                        fontWeight = FontWeight.ExtraBold,
                                        modifier = Modifier.padding(horizontal = 4.dp, vertical = 2.dp)
                                    )
                                }
                            }
                            Text(
                                text = "HD Vertical Video with Front/Back Camera",
                                color = PakEmeraldLight,
                                fontSize = 11.sp
                            )
                            Text(
                                text = "Tap here to film short video directly from device 🎥",
                                color = TextMuted,
                                fontSize = 11.sp
                            )
                        }

                        Icon(
                            imageVector = Icons.Default.ArrowForwardIos,
                            contentDescription = "Open camera",
                            tint = PakEmeraldLight,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }

                // Category Selection
                Text(
                    text = "Category (کټګوري وټاکئ):",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categories.forEach { cat ->
                        val isSelected = selectedCategory == cat
                        Surface(
                            shape = RoundedCornerShape(20.dp),
                            color = if (isSelected) PakEmerald else DarkSurface,
                            border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, DarkBorder),
                            modifier = Modifier
                                .clickable {
                                    selectedCategory = cat
                                    if (cat == VideoCategory.TALENT_STAR) {
                                        isTalentContest = true
                                    }
                                }
                                .testTag("upload_cat_${cat.id}")
                        ) {
                            Text(
                                text = "${cat.displayName} (${cat.pashtoName})",
                                color = if (isSelected) Color.Black else TextPrimary,
                                fontSize = 12.sp,
                                fontWeight = FontWeight.SemiBold,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Video Title
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Video Title / عنوان", fontSize = 12.sp) },
                    placeholder = { Text("e.g. Swat Valley Rubab Tapa Session", fontSize = 12.sp) },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PakEmerald,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_title_input")
                )

                // Description
                OutlinedTextField(
                    value = description,
                    onValueChange = { description = it },
                    label = { Text("Caption & Story / تفصیل", fontSize = 12.sp) },
                    placeholder = { Text("Describe your video in Pashto, Urdu, or English...", fontSize = 12.sp) },
                    minLines = 2,
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = PakEmerald,
                        unfocusedBorderColor = DarkBorder,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary
                    ),
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("upload_desc_input")
                )

                // Language Selection
                Text(
                    text = "Language (ژبه):",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    languages.forEach { lang ->
                        val isSelected = selectedLanguage == lang
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) PakEmeraldDark else DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) PakEmerald else DarkBorder
                            ),
                            modifier = Modifier
                                .clickable { selectedLanguage = lang }
                                .weight(1f)
                        ) {
                            Box(
                                contentAlignment = Alignment.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            ) {
                                Text(
                                    text = lang,
                                    fontSize = 12.sp,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isSelected) PakEmeraldLight else TextPrimary
                                )
                            }
                        }
                    }
                }

                // Audio Soundtrack Selector
                Text(
                    text = "Music / Audio Track (آډیو):",
                    color = TextSecondary,
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    sounds.forEach { snd ->
                        val isSelected = selectedSound == snd
                        Surface(
                            shape = RoundedCornerShape(16.dp),
                            color = if (isSelected) TalentGold.copy(alpha = 0.2f) else DarkSurface,
                            border = androidx.compose.foundation.BorderStroke(
                                1.dp,
                                if (isSelected) TalentGold else DarkBorder
                            ),
                            modifier = Modifier.clickable { selectedSound = snd }
                        ) {
                            Text(
                                text = "🎵 $snd",
                                fontSize = 11.sp,
                                color = if (isSelected) TalentGold else TextSecondary,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }

                // Talent Star Contest Entry Checkbox
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isTalentContest) TalentGold.copy(alpha = 0.15f) else DarkSurface,
                    border = androidx.compose.foundation.BorderStroke(
                        1.dp,
                        if (isTalentContest) TalentGold else DarkBorder
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { isTalentContest = !isTalentContest }
                        .testTag("talent_contest_checkbox")
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(12.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Checkbox(
                            checked = isTalentContest,
                            onCheckedChange = { isTalentContest = it },
                            colors = CheckboxDefaults.colors(
                                checkedColor = TalentGold,
                                checkmarkColor = Color.Black
                            )
                        )
                        Column {
                            Text(
                                text = "Submit to Talent Star Week #14 🏆",
                                fontSize = 13.sp,
                                fontWeight = FontWeight.Bold,
                                color = if (isTalentContest) TalentGold else TextPrimary
                            )
                            Text(
                                text = "Compete for Rs. 100,000 cash prize & verified star badge",
                                fontSize = 11.sp,
                                color = TextMuted
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(6.dp))

                // Submit Button
                Button(
                    onClick = {
                        val finalTitle = if (title.isBlank()) "My New Short Video" else title
                        val finalDesc = if (description.isBlank()) "Enjoy this authentic short video!" else description
                        val tags = tagsInput.split(" ").filter { it.startsWith("#") }
                        onUpload(
                            finalTitle,
                            finalDesc,
                            selectedCategory,
                            selectedLanguage,
                            selectedSound,
                            isTalentContest,
                            tags
                        )
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = PakEmerald),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp)
                        .testTag("publish_video_button")
                ) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = "Publish",
                        tint = Color.Black
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = "Publish to PakShorts | نشر کړئ",
                        color = Color.Black,
                        fontSize = 15.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
