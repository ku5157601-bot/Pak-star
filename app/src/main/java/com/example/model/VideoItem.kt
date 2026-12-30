package com.example.model

enum class VideoCategory(val id: String, val displayName: String, val urduName: String, val pashtoName: String, val iconName: String) {
    ALL("all", "All", "تمام", "ټول", "explore"),
    PASHTO("pashto", "Pashto", "پښتو ویڈیوز", "پښتو شارټس", "music_note"),
    TALENT_STAR("talent_star", "Talent Star", "ٹیلنٹ سٹار", "ټیلنټ ستوری", "star"),
    VILLAGE_LIFE("village_life", "Village Life", "دیہاتی زندگی", "کلیوال ژوند", "nature"),
    LEARN_60("learn_60", "Learn 60", "سیکھیں 60 سیکنڈ", "زده کړه ۶۰ ثانیې", "school"),
    FUNNY_PK("funny_pk", "Funny PK", "فنی کلپس", "خندونکی ویډیوګانې", "mood")
}

data class Creator(
    val id: String,
    val username: String,
    val displayName: String,
    val avatarUrl: String,
    val isVerified: Boolean = false,
    val isTalentStarWinner: Boolean = false,
    val location: String = "Pakistan",
    val bio: String = "",
    val followersCount: Int = 12000
)

data class Comment(
    val id: String,
    val authorName: String,
    val authorUsername: String,
    val authorAvatarUrl: String,
    val text: String,
    val timestamp: String,
    val likesCount: Int = 0,
    val isLiked: Boolean = false
)

data class VideoItem(
    val id: String,
    val title: String,
    val description: String,
    val category: VideoCategory,
    val language: String, // "Pashto", "Urdu", "Punjabi", "English"
    val creator: Creator,
    val soundTitle: String,
    val soundArtist: String,
    val likesCount: Int,
    val commentsCount: Int,
    val sharesCount: Int,
    val viewsCount: Int,
    val durationSeconds: Int = 45,
    val tags: List<String> = emptyList(),
    val isLiked: Boolean = false,
    val isBookmarked: Boolean = false,
    val isFollowing: Boolean = false,
    val isTalentCompetitionEntry: Boolean = false,
    val talentCompetitionVotes: Int = 0,
    val comments: List<Comment> = emptyList(),
    // Visual styling palette for simulated cinematic video canvas
    val gradientStartHex: Long = 0xFF0B3B24,
    val gradientEndHex: Long = 0xFF02170D,
    val badgeLabel: String? = null
)

data class TalentCompetition(
    val id: String,
    val weekNumber: Int,
    val title: String,
    val pashtoTitle: String,
    val theme: String,
    val endsIn: String,
    val prizePool: String,
    val totalEntries: Int,
    val topContestants: List<ContestantEntry>
)

data class ContestantEntry(
    val rank: Int,
    val creatorName: String,
    val talentType: String, // "Rubab & Singing", "Urdu Shayari", "Attan Dance", "Comedy Hosting"
    val votesCount: Int,
    val videoTitle: String,
    val avatarUrl: String
)
