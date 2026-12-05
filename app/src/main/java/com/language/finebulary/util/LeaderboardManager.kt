package com.language.finebulary.util

import androidx.compose.runtime.mutableStateListOf
import com.language.finebulary.data.model.GlobalCourseInfo
import com.language.finebulary.data.model.LeaderboardEntry
import com.language.finebulary.data.model.StarterWord
import com.language.finebulary.data.model.Word
import java.util.Random

object LeaderboardManager {

    private val _officialGlobalCourses = mutableStateListOf<GlobalCourseInfo>()
    val officialGlobalCourses: List<GlobalCourseInfo> get() = _officialGlobalCourses

    private val _communityGlobalCourses = mutableStateListOf<GlobalCourseInfo>()
    val communityGlobalCourses: List<GlobalCourseInfo> get() = _communityGlobalCourses

    fun loadCloudCourses() {
        FirestoreManager.fetchGlobalCourses { cloudCourses ->
            _officialGlobalCourses.clear()
            _officialGlobalCourses.addAll(cloudCourses.filter { it.isOfficial })

            _communityGlobalCourses.clear()
            _communityGlobalCourses.addAll(cloudCourses.filter { !it.isOfficial })
        }
    }

    fun publishCourseToCommunity(
        courseName: String,
        description: String,
        iconEmoji: String,
        creatorName: String,
        words: List<Word>,
        onResult: (Boolean) -> Unit
    ): GlobalCourseInfo {
        val snapshots = words.map { word ->
            StarterWord(
                front = word.front,
                back = word.backsPacked,
                definition = word.definition ?: "",
                example = word.example ?: ""
            )
        }
        val globalInfo = GlobalCourseInfo(
            globalId = "community_${System.currentTimeMillis()}",
            name = courseName,
            description = if (description.isBlank()) "Topluluk tarafından oluşturulan harika bir kelime klasörü." else description,
            iconEmoji = if (iconEmoji.isBlank()) "👥" else iconEmoji,
            isOfficial = false,
            creatorName = if (creatorName.isBlank()) "Öğrenci" else creatorName,
            words = snapshots
        )
        _communityGlobalCourses.add(0, globalInfo)

        // Upload to Cloud Firestore
        FirestoreManager.publishCourseToFirestore(
            courseName = courseName,
            description = description,
            iconEmoji = iconEmoji,
            creatorName = creatorName,
            words = words,
            onResult = onResult
        )

        return globalInfo
    }

    fun getCourseLeaderboard(
        globalId: String,
        currentUserUid: String,
        currentUserNickname: String,
        currentUserAvatar: String,
        userXp: Int
    ): List<LeaderboardEntry> {
        // Sync user score to Firestore
        if (currentUserUid.isNotBlank() && userXp > 0) {
            FirestoreManager.syncUserXpToFirestore(
                globalId = globalId,
                userUid = currentUserUid,
                nickname = currentUserNickname,
                avatar = currentUserAvatar,
                xp = userXp
            )
        }

        val seed = globalId.hashCode().toLong()
        val random = Random(seed)

        val defaultNicknames = listOf(
            "DilAvcısı34", "Zeynep_En", "Mehmet_Pro", "EnglishKnight",
            "VocabMaster", "Canan_K", "Kaan_Dev", "LexiconHero", "Selin_IELTS"
        )
        val defaultAvatars = listOf("🦁", "⚡", "🎓", "🚀", "👑", "🔥", "🧠", "🎯")

        val entries = mutableListOf<LeaderboardEntry>()

        for (i in 0 until 8) {
            val name = defaultNicknames[i % defaultNicknames.size]
            val avatar = defaultAvatars[i % defaultAvatars.size]
            val basePoints = 1800 - (i * 180) + random.nextInt(60)
            entries.add(
                LeaderboardEntry(
                    userUid = "peer_$i",
                    displayName = name,
                    avatar = avatar,
                    pointsXP = basePoints
                )
            )
        }

        val displayName = if (currentUserNickname.isBlank()) "Sen" else currentUserNickname
        val userAvatar = if (currentUserAvatar.isBlank()) "🦁" else currentUserAvatar
        val userEntry = LeaderboardEntry(
            userUid = currentUserUid,
            displayName = "$displayName (Sen)",
            avatar = userAvatar,
            pointsXP = userXp
        )

        val allEntries = (entries + userEntry)
            .sortedByDescending { it.pointsXP }
            .mapIndexed { index, entry -> entry.copy(rank = index + 1) }

        return allEntries
    }
}
