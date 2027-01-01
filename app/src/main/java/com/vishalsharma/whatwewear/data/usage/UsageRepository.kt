package com.vishalsharma.whatwewear.data.usage

import android.util.Log
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.DocumentReference
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.SetOptions
import com.google.firebase.firestore.Source
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withTimeoutOrNull
import javax.inject.Inject
import javax.inject.Singleton

// What one person has left to use right now
data class UsageView(
    val addsLeftWeek: Int,
    val aiLeftWeek: Int,
    val aiLeftToday: Int,
    val weekResetsAtMs: Long,   // 0 when there is no active week window
    val dayResetsAtMs: Long,    // 0 when there is no active 24-hour window
    val limits: Limits
) {
    // Reads that can still be used now: the smaller of "today" and "this week"
    val aiLeft: Int get() = minOf(aiLeftWeek, aiLeftToday)
}

// Counts how much each person adds and reads. Saved at users/{uid}/meta/usage.
//
// The week starts at the person's first add or read and ends 7 days later.
// The day starts at the first AI read and ends 24 hours later.
// Resets are written with the server clock, and the Firestore rules check it,
// so a person cannot simply set their own counter back to zero.
//
// This is a fair-use limit, not a hard security wall. If the counter cannot be
// written (for example no network), the person is not blocked.
@Singleton
class UsageRepository @Inject constructor(
    private val firestore: FirebaseFirestore,
    private val auth: FirebaseAuth,
    private val limits: UsageLimits
) {
    private data class Raw(
        val weekStart: Long,
        val weekAdds: Int,
        val weekAi: Int,
        val dayStart: Long,
        val dayAi: Int
    )

    private fun doc(): DocumentReference? =
        auth.currentUser?.uid?.let {
            firestore.collection("users").document(it).collection("meta").document("usage")
        }

    private suspend fun read(ref: DocumentReference): Raw? {
        val snap: DocumentSnapshot = try {
            withTimeoutOrNull(READ_WAIT_MS) { ref.get().await() }
                ?: ref.get(Source.CACHE).await()
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Could not read usage: ${e.message}")
            return null
        }
        if (!snap.exists()) return null
        val estimate = DocumentSnapshot.ServerTimestampBehavior.ESTIMATE
        val weekStart = snap.getTimestamp("weekStart", estimate)?.toDate()?.time ?: return null
        val dayStart = snap.getTimestamp("dayStart", estimate)?.toDate()?.time ?: return null
        return Raw(
            weekStart = weekStart,
            weekAdds = snap.getLong("weekAdds")?.toInt() ?: 0,
            weekAi = snap.getLong("weekAi")?.toInt() ?: 0,
            dayStart = dayStart,
            dayAi = snap.getLong("dayAi")?.toInt() ?: 0
        )
    }

    suspend fun view(): UsageView {
        val l = limits.current()
        val raw = doc()?.let { read(it) }
        val now = System.currentTimeMillis()

        val weekActive = raw?.let { now < it.weekStart + WEEK_MS } ?: false
        val dayActive = raw?.let { now < it.dayStart + DAY_MS } ?: false

        val adds = if (weekActive) raw?.weekAdds ?: 0 else 0
        val aiWeek = if (weekActive) raw?.weekAi ?: 0 else 0
        val aiDay = if (dayActive) raw?.dayAi ?: 0 else 0

        return UsageView(
            addsLeftWeek = (l.addPerWeek - adds).coerceAtLeast(0),
            aiLeftWeek = (l.aiPerWeek - aiWeek).coerceAtLeast(0),
            aiLeftToday = (l.aiPerDay - aiDay).coerceAtLeast(0),
            weekResetsAtMs = if (weekActive) (raw?.weekStart ?: 0L) + WEEK_MS else 0L,
            dayResetsAtMs = if (dayActive) (raw?.dayStart ?: 0L) + DAY_MS else 0L,
            limits = l
        )
    }

    // Call after an item was saved
    suspend fun recordAdd() = record(isAi = false)

    // Call after the AI answered (not when it failed)
    suspend fun recordAiRead() = record(isAi = true)

    private suspend fun record(isAi: Boolean) {
        val ref = doc() ?: return
        try {
            val raw = read(ref)
            val now = System.currentTimeMillis()
            val data = HashMap<String, Any>()

            if (raw == null) {
                // First time: create the whole document
                data["weekStart"] = FieldValue.serverTimestamp()
                data["weekAdds"] = if (isAi) 0L else 1L
                data["weekAi"] = if (isAi) 1L else 0L
                data["dayStart"] = FieldValue.serverTimestamp()
                data["dayAi"] = if (isAi) 1L else 0L
                withTimeoutOrNull(WRITE_WAIT_MS) { ref.set(data).await() }
                return
            }

            val weekActive = now < raw.weekStart + WEEK_MS
            val dayActive = now < raw.dayStart + DAY_MS

            if (weekActive) {
                data[if (isAi) "weekAi" else "weekAdds"] = FieldValue.increment(1L)
            } else {
                // A new week begins with this action
                data["weekStart"] = FieldValue.serverTimestamp()
                data["weekAdds"] = if (isAi) 0L else 1L
                data["weekAi"] = if (isAi) 1L else 0L
            }

            if (isAi) {
                if (dayActive) {
                    data["dayAi"] = FieldValue.increment(1L)
                } else {
                    data["dayStart"] = FieldValue.serverTimestamp()
                    data["dayAi"] = 1L
                }
            }

            withTimeoutOrNull(WRITE_WAIT_MS) { ref.set(data, SetOptions.merge()).await() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            // Never block the person because the counter could not be saved
            Log.w(TAG, "Could not record usage: ${e.message}")
        }
    }

    // Used when the account is deleted
    suspend fun deleteUsage() {
        val ref = doc() ?: return
        try {
            withTimeoutOrNull(WRITE_WAIT_MS) { ref.delete().await() }
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Log.w(TAG, "Could not delete usage: ${e.message}")
        }
    }

    private companion object {
        const val TAG = "Usage"
        const val READ_WAIT_MS = 3000L
        const val WRITE_WAIT_MS = 3000L
        const val WEEK_MS = 7L * 24 * 60 * 60 * 1000
        const val DAY_MS = 24L * 60 * 60 * 1000
    }
}