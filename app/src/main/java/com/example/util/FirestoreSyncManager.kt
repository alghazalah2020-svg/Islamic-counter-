package com.example.util

import android.content.Context
import android.util.Log
import com.example.data.model.Zikr
import com.example.data.model.ZikrHistory
import com.example.data.repository.IslamicRepository
import com.google.android.gms.tasks.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException

class FirestoreSyncManager(
    private val context: Context,
    private val repository: IslamicRepository
) {
    private var isFirebaseAvailable: Boolean = false
    private var db: FirebaseFirestore? = null
    private var auth: FirebaseAuth? = null

    init {
        try {
            // Attempt to initialize Firebase Firestore and Auth safely
            db = FirebaseFirestore.getInstance()
            auth = FirebaseAuth.getInstance()
            isFirebaseAvailable = true
            Log.d("FirestoreSyncManager", "Firebase SDK services initialized successfully!")
        } catch (e: Exception) {
            isFirebaseAvailable = false
            Log.w("FirestoreSyncManager", "Firebase client configuration unavailable. Offline engine active: ${e.message}")
        }
    }

    fun isCloudAvailable(): Boolean = isFirebaseAvailable

    // Helper to suspend coroutine until Play Services Task finishes
    private suspend fun <T> Task<T>.awaitTask(): T = suspendCancellableCoroutine { continuation ->
        this.addOnCompleteListener { task ->
            if (task.isSuccessful) {
                continuation.resume(task.result)
            } else {
                continuation.resumeWithException(task.exception ?: RuntimeException("Firebase transaction completed with warning"))
            }
        }
    }

    /**
     * Backup all counts, zikr lists, logs and parameters to Firestore.
     */
    suspend fun backupData(
        email: String,
        zikrs: List<Zikr>,
        history: List<ZikrHistory>,
        preferences: Map<String, Any>
    ): Boolean {
        if (!isFirebaseAvailable || db == null) {
            Log.w("FirestoreSyncManager", "Cloud Sync canceled: Firebase client is not available")
            return false
        }
        val safeKey = if (email.isNotEmpty()) email.replace(".", "_") else "anonymous_device"
        
        return try {
            val userRef = db!!.collection("users").document(safeKey)

            val zikrsData = zikrs.map { z ->
                mapOf(
                    "id" to z.id,
                    "arabic" to z.arabic,
                    "urdu" to z.urdu,
                    "english" to z.english,
                    "targetCount" to z.targetCount,
                    "currentCount" to z.currentCount,
                    "category" to z.category,
                    "isCustom" to z.isCustom
                )
            }

            val historyData = history.map { h ->
                mapOf(
                    "id" to h.id,
                    "zikrId" to h.zikrId,
                    "zikrName" to h.zikrName,
                    "countDone" to h.countDone,
                    "timestamp" to h.timestamp
                )
            }

            val payload = hashMapOf(
                "userId" to safeKey,
                "lastSyncTime" to System.currentTimeMillis(),
                "settings" to preferences,
                "zikrs" to zikrsData,
                "history" to historyData
            )

            // Execute real Firestore cloud document insertion
            userRef.set(payload).awaitTask()
            Log.d("FirestoreSyncManager", "Successfully backed up data to Cloud Firestore document path: users/$safeKey")
            true
        } catch (e: Exception) {
            Log.e("FirestoreSyncManager", "Failed to upload parameters to Firestore: ${e.message}")
            false
        }
    }

    /**
     * Fetch document from matching key path and convert back to type-safe Kotlin models.
     */
    suspend fun restoreData(
        email: String
    ): RestoreResult? {
        if (!isFirebaseAvailable || db == null) {
            Log.w("FirestoreSyncManager", "Cloud Restore canceled: Firebase client is not available")
            return null
        }
        val safeKey = if (email.isNotEmpty()) email.replace(".", "_") else "anonymous_device"

        return try {
            val docRef = db!!.collection("users").document(safeKey)
            val snapshot: DocumentSnapshot = docRef.get().awaitTask()
            
            if (!snapshot.exists()) {
                Log.d("FirestoreSyncManager", "No document found in cloud storage matching key: $safeKey")
                return null
            }

            val settingsMap = snapshot.get("settings") as? Map<String, Any> ?: emptyMap()
            
            val zikrsRaw = snapshot.get("zikrs") as? List<Map<String, Any>> ?: emptyList()
            val restoredZikrs = zikrsRaw.map { z ->
                Zikr(
                    id = (z["id"] as? Long)?.toInt() ?: 0,
                    arabic = z["arabic"] as? String ?: "",
                    urdu = z["urdu"] as? String ?: "",
                    english = z["english"] as? String ?: "",
                    targetCount = (z["targetCount"] as? Long)?.toInt() ?: 33,
                    currentCount = (z["currentCount"] as? Long)?.toInt() ?: 0,
                    category = z["category"] as? String ?: "General",
                    isCustom = z["isCustom"] as? Boolean ?: false
                )
            }

            val historyRaw = snapshot.get("history") as? List<Map<String, Any>> ?: emptyList()
            val restoredHistory = historyRaw.map { h ->
                ZikrHistory(
                    id = (h["id"] as? Long)?.toInt() ?: 0,
                    zikrId = (h["zikrId"] as? Long)?.toInt() ?: 0,
                    zikrName = h["zikrName"] as? String ?: "",
                    countDone = (h["countDone"] as? Long)?.toInt() ?: 0,
                    timestamp = h["timestamp"] as? Long ?: System.currentTimeMillis()
                )
            }

            RestoreResult(restoredZikrs, restoredHistory, settingsMap)
        } catch (e: Exception) {
            Log.e("FirestoreSyncManager", "Error downloading dataset from Firestore: ${e.message}")
            null
        }
    }

    data class RestoreResult(
        val zikrs: List<Zikr>,
        val history: List<ZikrHistory>,
        val preferences: Map<String, Any>
    )
}
