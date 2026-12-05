package com.language.finebulary.util

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Query
import com.language.finebulary.data.model.GlobalCourseInfo
import com.language.finebulary.data.model.LeaderboardEntry
import com.language.finebulary.data.model.StarterWord
import com.language.finebulary.data.model.Word

object FirestoreManager {
    private const val TAG = "FirestoreManager"
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    fun fetchGlobalCourses(onResult: (List<GlobalCourseInfo>) -> Unit) {
        try {
            db.collection("global_courses")
                .get()
                .addOnSuccessListener { snapshot ->
                    val courses = mutableListOf<GlobalCourseInfo>()
                    for (doc in snapshot.documents) {
                        try {
                            val globalId = doc.id
                            val name = doc.getString("name") ?: ""
                            val description = doc.getString("description") ?: ""
                            val iconEmoji = doc.getString("iconEmoji") ?: "📚"
                            val isOfficial = doc.getBoolean("isOfficial") ?: false
                            val isApproved = doc.getBoolean("isApproved") ?: false
                            val creatorName = doc.getString("creatorName") ?: "Topluluk"
                            val nativeLang = doc.getString("nativeLang") ?: "tr"
                            val targetLang = doc.getString("targetLang") ?: "en"

                            @Suppress("UNCHECKED_CAST")
                            val rawWords = doc.get("words") as? List<Map<String, Any>> ?: emptyList()
                            val words = rawWords.map { map ->
                                StarterWord(
                                    front = map["front"] as? String ?: "",
                                    back = map["back"] as? String ?: "",
                                    definition = map["definition"] as? String ?: "",
                                    example = map["example"] as? String ?: ""
                                )
                            }

                            // Only display official courses or admin-approved community courses
                            if ((isOfficial || isApproved) && name.isNotBlank() && words.isNotEmpty()) {
                                courses.add(
                                    GlobalCourseInfo(
                                        globalId = globalId,
                                        name = name,
                                        description = description,
                                        iconEmoji = iconEmoji,
                                        isOfficial = isOfficial,
                                        creatorName = creatorName,
                                        nativeLang = nativeLang,
                                        targetLang = targetLang,
                                        words = words
                                    )
                                )
                            }
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing course doc: ${doc.id}", e)
                        }
                    }
                    onResult(courses)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to fetch global courses", e)
                    onResult(emptyList())
                }
        } catch (e: Exception) {
            Log.e(TAG, "Firestore error", e)
            onResult(emptyList())
        }
    }

    fun publishCourseToFirestore(
        courseName: String,
        description: String,
        iconEmoji: String,
        creatorName: String,
        words: List<Word>,
        onResult: (Boolean) -> Unit
    ) {
        try {
            val snapshots = words.map { word ->
                mapOf(
                    "front" to word.front,
                    "back" to word.backsPacked,
                    "definition" to (word.definition ?: ""),
                    "example" to (word.example ?: "")
                )
            }
            val courseData = hashMapOf(
                "name" to courseName,
                "description" to if (description.isBlank()) "Topluluk klasörü" else description,
                "iconEmoji" to if (iconEmoji.isBlank()) "👥" else iconEmoji,
                "isOfficial" to false,
                "isApproved" to false, // Pending admin approval in Firebase Console
                "creatorName" to if (creatorName.isBlank()) "Öğrenci" else creatorName,
                "nativeLang" to "tr",
                "targetLang" to "en",
                "words" to snapshots,
                "createdAt" to System.currentTimeMillis()
            )

            db.collection("global_courses")
                .add(courseData)
                .addOnSuccessListener { docRef ->
                    Log.d(TAG, "Submitted community course for approval with ID: ${docRef.id}")
                    onResult(true)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to submit course for approval", e)
                    onResult(false)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Publish firestore error", e)
            onResult(false)
        }
    }

    fun syncUserXpToFirestore(
        globalId: String,
        userUid: String,
        nickname: String,
        avatar: String,
        xp: Int,
        onResult: ((Boolean) -> Unit)? = null
    ) {
        if (globalId.isBlank() || userUid.isBlank()) {
            onResult?.invoke(false)
            return
        }
        try {
            val entryData = hashMapOf(
                "userUid" to userUid,
                "displayName" to if (nickname.isBlank()) "Kullanıcı" else nickname,
                "avatar" to if (avatar.isBlank()) "🦁" else avatar,
                "pointsXP" to xp,
                "updatedAt" to System.currentTimeMillis()
            )

            db.collection("global_courses")
                .document(globalId)
                .collection("leaderboard")
                .document(userUid)
                .set(entryData)
                .addOnSuccessListener {
                    Log.d(TAG, "Synced XP ($xp) for user $userUid to $globalId")
                    onResult?.invoke(true)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to sync XP", e)
                    onResult?.invoke(false)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Sync XP error", e)
            onResult?.invoke(false)
        }
    }

    fun fetchLiveLeaderboard(
        globalId: String,
        onResult: (List<LeaderboardEntry>) -> Unit
    ) {
        if (globalId.isBlank()) {
            onResult(emptyList())
            return
        }
        try {
            db.collection("global_courses")
                .document(globalId)
                .collection("leaderboard")
                .orderBy("pointsXP", Query.Direction.DESCENDING)
                .limit(50)
                .get()
                .addOnSuccessListener { snapshot ->
                    val entries = mutableListOf<LeaderboardEntry>()
                    snapshot.documents.forEachIndexed { index, doc ->
                        try {
                            val uid = doc.getString("userUid") ?: doc.id
                            val displayName = doc.getString("displayName") ?: "Kullanıcı"
                            val avatar = doc.getString("avatar") ?: "🦁"
                            val xp = doc.getLong("pointsXP")?.toInt() ?: 0
                            val updatedAt = doc.getLong("updatedAt") ?: System.currentTimeMillis()

                            entries.add(
                                LeaderboardEntry(
                                    userUid = uid,
                                    displayName = displayName,
                                    avatar = avatar,
                                    pointsXP = xp,
                                    rank = index + 1,
                                    updatedAtEpochMs = updatedAt
                                )
                            )
                        } catch (e: Exception) {
                            Log.e(TAG, "Error parsing leaderboard entry", e)
                        }
                    }
                    onResult(entries)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to fetch live leaderboard", e)
                    onResult(emptyList())
                }
        } catch (e: Exception) {
            Log.e(TAG, "Fetch leaderboard error", e)
            onResult(emptyList())
        }
    }
}
