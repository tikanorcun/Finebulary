package com.language.finebulary.data.model

data class LiveDuelRoom(
    val roomCode: String = "",
    val courseName: String = "",
    val hostUid: String = "",
    val hostName: String = "",
    val hostAvatar: String = "🦁",
    val hostScore: Int = 0,
    val hostReady: Boolean = false,
    val guestUid: String? = null,
    val guestName: String? = null,
    val guestAvatar: String? = null,
    val guestScore: Int = 0,
    val guestReady: Boolean = false,
    val status: String = "WAITING", // WAITING, COUNTDOWN, IN_GAME, FINISHED, ABANDONED
    val abandonedBy: String? = null,
    val seed: Long = System.currentTimeMillis(),
    val words: List<WordSnapshot> = emptyList(),
    val createdAtEpochMs: Long = System.currentTimeMillis()
)
