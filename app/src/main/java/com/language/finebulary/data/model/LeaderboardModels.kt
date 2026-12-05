package com.language.finebulary.data.model

data class UserProfile(
    val userUid: String,
    val nickname: String,
    val avatar: String = "🦁"
)

data class LeaderboardEntry(
    val userUid: String,
    val displayName: String,
    val avatar: String = "🦁",
    val pointsXP: Int,
    val rank: Int = 0,
    val updatedAtEpochMs: Long = System.currentTimeMillis()
)

data class GlobalCourseInfo(
    val globalId: String,
    val name: String,
    val description: String,
    val iconEmoji: String = "📚",
    val isOfficial: Boolean = true,
    val creatorName: String = "Finebulary",
    val nativeLang: String = "tr",
    val targetLang: String = "en",
    val words: List<StarterWord>
)
