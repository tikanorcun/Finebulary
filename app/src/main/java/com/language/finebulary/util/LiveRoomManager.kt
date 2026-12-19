package com.language.finebulary.util

import android.util.Log
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.ListenerRegistration
import com.language.finebulary.data.model.LiveDuelRoom
import com.language.finebulary.data.model.Word
import com.language.finebulary.data.model.WordSnapshot

object LiveRoomManager {
    private const val TAG = "LiveRoomManager"
    private val db: FirebaseFirestore by lazy { FirebaseFirestore.getInstance() }

    fun createRoom(
        courseName: String,
        words: List<Word>,
        hostName: String,
        hostAvatar: String,
        hostUid: String,
        onResult: (String?) -> Unit
    ) {
        val roomCode = (1000..9999).random().toString()
        val snapshots = words.map { word ->
            WordSnapshot(
                front = word.front,
                backsPacked = word.backsPacked,
                definition = word.definition,
                example = word.example
            )
        }

        val roomData = hashMapOf(
            "roomCode" to roomCode,
            "courseName" to courseName,
            "hostUid" to hostUid,
            "hostName" to if (hostName.isBlank()) "Host" else hostName,
            "hostAvatar" to if (hostAvatar.isBlank()) "🦁" else hostAvatar,
            "hostScore" to 0,
            "hostReady" to false,
            "guestUid" to null,
            "guestName" to null,
            "guestAvatar" to null,
            "guestScore" to 0,
            "guestReady" to false,
            "status" to "WAITING",
            "abandonedBy" to null,
            "seed" to System.currentTimeMillis() % 1000000L,
            "words" to snapshots.map {
                mapOf(
                    "front" to it.front,
                    "backsPacked" to it.backsPacked,
                    "definition" to (it.definition ?: ""),
                    "example" to (it.example ?: "")
                )
            },
            "createdAtEpochMs" to System.currentTimeMillis()
        )

        try {
            db.collection("live_rooms")
                .document(roomCode)
                .set(roomData)
                .addOnSuccessListener {
                    Log.d(TAG, "Created live room with code: $roomCode")
                    onResult(roomCode)
                }
                .addOnFailureListener { e ->
                    Log.e(TAG, "Failed to create live room", e)
                    onResult(null)
                }
        } catch (e: Exception) {
            Log.e(TAG, "Create room error", e)
            onResult(null)
        }
    }

    fun joinRoom(
        roomCode: String,
        guestName: String,
        guestAvatar: String,
        guestUid: String,
        onResult: (Boolean) -> Unit
    ) {
        val cleanCode = roomCode.trim()
        if (cleanCode.isBlank()) {
            onResult(false)
            return
        }

        try {
            db.collection("live_rooms")
                .document(cleanCode)
                .get()
                .addOnSuccessListener { doc ->
                    if (doc != null && doc.exists()) {
                        val updates = hashMapOf<String, Any?>(
                            "guestUid" to guestUid,
                            "guestName" to if (guestName.isBlank()) "Guest" else guestName,
                            "guestAvatar" to if (guestAvatar.isBlank()) "🦊" else guestAvatar,
                            "status" to "WAITING"
                        )
                        db.collection("live_rooms")
                            .document(cleanCode)
                            .update(updates)
                            .addOnSuccessListener {
                                onResult(true)
                            }
                            .addOnFailureListener {
                                onResult(false)
                            }
                    } else {
                        onResult(false)
                    }
                }
                .addOnFailureListener {
                    onResult(false)
                }
        } catch (e: Exception) {
            onResult(false)
        }
    }

    fun setPlayerReady(roomCode: String, isHost: Boolean, isReady: Boolean) {
        val cleanCode = roomCode.trim()
        if (cleanCode.isBlank()) return

        val field = if (isHost) "hostReady" else "guestReady"
        val docRef = db.collection("live_rooms").document(cleanCode)

        try {
            db.runTransaction { transaction ->
                val snapshot = transaction.get(docRef)
                if (snapshot.exists()) {
                    val currentHostReady = if (isHost) isReady else (snapshot.getBoolean("hostReady") ?: false)
                    val currentGuestReady = if (!isHost) isReady else (snapshot.getBoolean("guestReady") ?: false)

                    transaction.update(docRef, field, isReady)
                    if (currentHostReady && currentGuestReady) {
                        transaction.update(docRef, "status", "COUNTDOWN")
                    }
                }
            }.addOnSuccessListener {
                Log.d(TAG, "Successfully updated ready status for room $cleanCode")
            }.addOnFailureListener { e ->
                Log.e(TAG, "Error setting player ready", e)
            }
        } catch (e: Exception) {
            Log.e(TAG, "Set player ready transaction error", e)
        }
    }

    fun abandonRoom(roomCode: String, playerUid: String) {
        val cleanCode = roomCode.trim()
        if (cleanCode.isBlank()) return

        try {
            val updates = hashMapOf<String, Any>(
                "status" to "ABANDONED",
                "abandonedBy" to playerUid
            )
            db.collection("live_rooms").document(cleanCode).update(updates)
        } catch (e: Exception) {
            Log.e(TAG, "Abandon room error", e)
        }
    }

    fun listenToRoom(
        roomCode: String,
        onUpdate: (LiveDuelRoom?) -> Unit
    ): ListenerRegistration? {
        val cleanCode = roomCode.trim()
        if (cleanCode.isBlank()) return null

        return try {
            db.collection("live_rooms")
                .document(cleanCode)
                .addSnapshotListener { snapshot, error ->
                    if (error != null || snapshot == null || !snapshot.exists()) {
                        onUpdate(null)
                        return@addSnapshotListener
                    }

                    try {
                        val roomCodeVal = snapshot.getString("roomCode") ?: cleanCode
                        val courseName = snapshot.getString("courseName") ?: ""
                        val hostUid = snapshot.getString("hostUid") ?: ""
                        val hostName = snapshot.getString("hostName") ?: ""
                        val hostAvatar = snapshot.getString("hostAvatar") ?: "🦁"
                        val hostScore = snapshot.getLong("hostScore")?.toInt() ?: 0
                        val hostReady = snapshot.getBoolean("hostReady") ?: false

                        val guestUid = snapshot.getString("guestUid")
                        val guestName = snapshot.getString("guestName")
                        val guestAvatar = snapshot.getString("guestAvatar")
                        val guestScore = snapshot.getLong("guestScore")?.toInt() ?: 0
                        val guestReady = snapshot.getBoolean("guestReady") ?: false

                        val status = snapshot.getString("status") ?: "WAITING"
                        val abandonedBy = snapshot.getString("abandonedBy")
                        val seed = snapshot.getLong("seed") ?: System.currentTimeMillis()

                        @Suppress("UNCHECKED_CAST")
                        val rawWords = snapshot.get("words") as? List<Map<String, Any>> ?: emptyList()
                        val words = rawWords.map { map ->
                            WordSnapshot(
                                front = map["front"] as? String ?: "",
                                backsPacked = map["backsPacked"] as? String ?: "",
                                definition = map["definition"] as? String ?: "",
                                example = map["example"] as? String ?: ""
                            )
                        }

                        val room = LiveDuelRoom(
                            roomCode = roomCodeVal,
                            courseName = courseName,
                            hostUid = hostUid,
                            hostName = hostName,
                            hostAvatar = hostAvatar,
                            hostScore = hostScore,
                            hostReady = hostReady,
                            guestUid = guestUid,
                            guestName = guestName,
                            guestAvatar = guestAvatar,
                            guestScore = guestScore,
                            guestReady = guestReady,
                            status = status,
                            abandonedBy = abandonedBy,
                            seed = seed,
                            words = words
                        )
                        onUpdate(room)
                    } catch (e: Exception) {
                        Log.e(TAG, "Error parsing live room", e)
                        onUpdate(null)
                    }
                }
        } catch (e: Exception) {
            Log.e(TAG, "Listen to room error", e)
            null
        }
    }

    fun updateScore(roomCode: String, isHost: Boolean, newScore: Int) {
        val field = if (isHost) "hostScore" else "guestScore"
        try {
            db.collection("live_rooms")
                .document(roomCode.trim())
                .update(field, newScore)
        } catch (e: Exception) {
            Log.e(TAG, "Update score error", e)
        }
    }

    fun updateStatus(roomCode: String, newStatus: String) {
        try {
            db.collection("live_rooms")
                .document(roomCode.trim())
                .update("status", newStatus)
        } catch (e: Exception) {
            Log.e(TAG, "Update status error", e)
        }
    }
}
