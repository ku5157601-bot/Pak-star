package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.tween
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.model.VideoCategory
import com.example.ui.theme.*

@Composable
fun CategoryFilterBar(
    selectedCategory: VideoCategory,
    onCategorySelected: (VideoCategory) -> Unit,
    onlyPashtoEnabled: Boolean,
    onToggleOnlyPashto: (Boolean) -> Unit,
    searchQuery: String = "",
    onSearchQueryChange: (String) -> Unit = {},
    onOpenInstallApp: () -> Unit = {},
    onOpenTalentContest: () -> Unit = {},
    modifier: Modifier = Modifier
) {
    val scrollState = rememberScrollState()
    val searchKeywordPills = listOf("Karan Khan", "Rubab", "Swat Attan", "Talent Star", "Village Life", "Freelancing", "Comedy")

    Column(
        modifier = modifier
            .fillMaxWidth()
            .background(
                Brush.verticalGradient(
                    colors = listOf(
                        Color.Black.copy(alpha = 0.90f),
                        Color.Black.copy(alpha = 0.70f),
                        Color.Transparent
                    )
                )
            )
            .padding(top = 10.dp, bottom = 6.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Top Header Row with App Branding, Pashto switch, and Install App button
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            // App Title & Pashto Quick Switch
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Text(
                    text = "PakShorts",
                    fontSize = 20.sp,
                    fontWeight = FontWeight.ExtraBold,
                    color = TextPrimary,
                    modifier = Modifier.testTag("app_title")
                )

                // Quick "Sirf Pashto" pill switch
                Surface(
                    shape = RoundedCornerShape(20.dp),
                    color = if (onlyPashtoEnabled) PashtoCrimson else Color(0xFF1E2830).copy(alpha = 0.9f),
                    modifier = Modifier
                        .clickable { onToggleOnlyPashto(!onlyPashtoEnabled) }
                        .testTag("sirf_pashto_toggle")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.MusicNote,
                            contentDescription = "Sirf Pashto",
                            tint = if (onlyPashtoEnabled) Color.White else PakEmeraldLight,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = if (onlyPashtoEnabled) "صرف پښتو ✓" else "صرف پښتو",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (onlyPashtoEnabled) Color.White else TextPrimary
                        )
                    }
                }
            }

            // Right Actions: INSTALL APP SYSTEM button + Talent Star Week button
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                // INSTALL APP SYSTEM BUTTON
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = PakEmerald,
                    modifier = Modifier
                        .clickable { onOpenInstallApp() }
                        .testTag("header_install_app_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Download,
                            contentDescription = "Install App",
                            tint = Color.Black,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "Install App",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.ExtraBold,
                            color = Color.Black
                        )
                    }
                }

                // Talent Star Week Badge Button
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = TalentGold.copy(alpha = 0.2f),
                    border = androidx.compose.foundation.BorderStroke(1.dp, TalentGold.copy(alpha = 0.6f)),
                    modifier = Modifier
                        .clickable { onOpenTalentContest() }
                        .testTag("talent_star_badge_btn")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 7.dp, vertical = 5.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(3.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Star,
                            contentDescription = "Talent Star Weekly",
                            tint = TalentGold,
                            modifier = Modifier.size(13.dp)
                        )
                        Text(
                            text = "W#14",
                            fontSize = 11.sp,
                            fontWeight = FontWeight.Bold,
                            color = TalentGold
                        )
                    }
                }
            }
        }

        // Dedicated Search Bar at the Top of the Feed
        Surface(
            shape = RoundedCornerShape(18.dp),
            color = Color(0xFF161E26).copy(alpha = 0.90f),
            border = androidx.compose.foundation.BorderStroke(1.dp, if (searchQuery.isNotEmpty()) PakEmerald else DarkBorder),
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp)
                .height(44.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(horizontal = 10.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(
                    imageVector = Icons.Default.Search,
                    contentDescription = "Search videos and creators",
                    tint = if (searchQuery.isNotEmpty()) PakEmerald else TextSecondary,
                    modifier = Modifier.size(18.dp)
                )

                OutlinedTextField(
                    value = searchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = {
                        Text(
                            text = "Search videos or creators by keywords...",
                            fontSize = 12.sp,
                            color = TextMuted,
                            maxLines = 1
                        )
                    },
                    colors = OutlinedTextFieldDefaults.colors(
                        focusedBorderColor = Color.Transparent,
                        unfocusedBorderColor = Color.Transparent,
                        focusedTextColor = TextPrimary,
                        unfocusedTextColor = TextPrimary,
                        cursorColor = PakEmerald
                    ),
                    singleLine = true,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("feed_search_input")
                )

                if (searchQuery.isNotEmpty()) {
                    IconButton(
                        onClick = { onSearchQueryChange("") },
                        modifier = Modifier.size(24.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Default.Close,
                            contentDescription = "Clear search",
                            tint = TextSecondary,
                            modifier = Modifier.size(16.dp)
                        )
                    }
                }
            }
        }

        // Fast Keyword Search Pills
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState())
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            searchKeywordPills.forEach { keyword ->
                val isSelected = searchQuery.equals(keyword, ignoreCase = true)
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSelected) PakEmeraldDark else Color(0xFF141920).copy(alpha = 0.8f),
                    border = androidx.compose.foundation.BorderStroke(0.6.dp, if (isSelected) PakEmerald else DarkBorder),
                    modifier = Modifier
                        .clickable {
                            if (isSelected) onSearchQueryChange("") else onSearchQueryChange(keyword)
                        }
                        .testTag("keyword_pill_${keyword.replace(" ", "_")}")
                ) {
                    Text(
                        text = "#$keyword",
                        color = if (isSelected) PakEmeraldLight else TextSecondary,
                        fontSize = 10.sp,
                        fontWeight = FontWeight.SemiBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }
        }

        // Horizontal Category Filter System
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(scrollState)
                .padding(horizontal = 12.dp, vertical = 4.dp),
            horizontalArrangement = Arrangement.spacedBy(8.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            val categories = listOf(
                VideoCategory.ALL,
                VideoCategory.PASHTO,
                VideoCategory.TALENT_STAR,
                VideoCategory.VILLAGE_LIFE,
                VideoCategory.LEARN_60,
                VideoCategory.FUNNY_PK
            )

            categories.forEach { category ->
                val isSelected = selectedCategory == category
                val icon = when (category) {
                    VideoCategory.ALL -> Icons.Default.LocalFireDepartment
                    VideoCategory.PASHTO -> Icons.Default.MusicNote
                    VideoCategory.TALENT_STAR -> Icons.Default.EmojiEvents
                    VideoCategory.VILLAGE_LIFE -> Icons.Default.NaturePeople
                    VideoCategory.LEARN_60 -> Icons.Default.School
                    VideoCategory.FUNNY_PK -> Icons.Default.SentimentVerySatisfied
                }

                CategoryChip(
                    category = category,
                    icon = icon,
                    isSelected = isSelected,
                    onClick = { onCategorySelected(category) }
                )
            }
        }
    }
}

@Composable
private fun CategoryChip(
    category: VideoCategory,
    icon: ImageVector,
    isSelected: Boolean,
    onClick: () -> Unit
) {
    val activeColor = when (category) {
        VideoCategory.ALL -> PakEmerald
        VideoCategory.PASHTO -> PashtoCrimson
        VideoCategory.TALENT_STAR -> TalentGold
        VideoCategory.VILLAGE_LIFE -> VillageAmber
        VideoCategory.LEARN_60 -> LearnBlue
        VideoCategory.FUNNY_PK -> Color(0xFFFF4081)
    }

    val backgroundColor by animateColorAsState(
        targetValue = if (isSelected) activeColor else Color(0xFF161C22).copy(alpha = 0.85f),
        animationSpec = tween(durationMillis = 200),
        label = "chip_bg"
    )

    val contentColor by animateColorAsState(
        targetValue = if (isSelected) {
            if (category == VideoCategory.TALENT_STAR) Color.Black else Color.White
        } else TextPrimary,
        animationSpec = tween(durationMillis = 200),
        label = "chip_content"
    )

    Surface(
        shape = RoundedCornerShape(24.dp),
        color = backgroundColor,
        border = if (isSelected) null else androidx.compose.foundation.BorderStroke(1.dp, Color.White.copy(alpha = 0.15f)),
        modifier = Modifier
            .clickable(onClick = onClick)
            .testTag("category_chip_${category.id}")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Icon(
                imageVector = icon,
                contentDescription = category.displayName,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )

            Column(horizontalAlignment = Alignment.Start) {
                Text(
                    text = category.displayName,
                    fontSize = 13.sp,
                    fontWeight = if (isSelected) FontWeight.Bold else FontWeight.SemiBold,
                    color = contentColor
                )
            }

            // Localized secondary subtext
            Text(
                text = "• ${category.pashtoName}",
                fontSize = 10.sp,
                color = contentColor.copy(alpha = 0.8f)
            )
        }
    }
}
