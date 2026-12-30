package com.example.model

data class UserProfile(
    val id: String = "my_user_profile",
    val username: String = "@pak_creator_2026",
    val displayName: String = "Pakistani Creator",
    val avatarUrl: String = "https://images.unsplash.com/photo-1535713875002-d1d0cf377fde?w=150&auto=format&fit=crop&q=80",
    val bio: String = "🇵🇰 Pashto & Urdu Video Creator | Sharing authentic KPK culture, Rubab melodies & village traditions.",
    val location: String = "Peshawar, KPK",
    val followersCount: Int = 1420,
    val followingCount: Int = 54,
    val totalLikesReceived: Int = 42800
)
