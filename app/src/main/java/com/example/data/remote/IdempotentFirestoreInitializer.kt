package com.example.data.remote

import android.content.Context
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.tasks.await

data class BootstrapStatus(
    val isInitialized: Boolean,
    val databaseId: String,
    val environmentMode: String,
    val seededZonesCount: Int,
)

/**
 * Automatic, idempotent Firestore initializer.
 * Runs ONLY after an authorized Firebase user signs in.
 * Checks document existence before creation and never overwrites existing records.
 */
class IdempotentFirestoreInitializer(
    private val context: Context,
    private val firestore: FirebaseFirestore = FirebaseProvider.firestore(context),
    private val auth: FirebaseAuth = FirebaseProvider.auth(),
) {
    suspend fun ensureInitialized(): Result<BootstrapStatus> {
        val currentUser = auth.currentUser
            ?: return Result.failure(IllegalStateException("Authenticated Firebase user required before bootstrap."))

        return try {
            val bootstrapRef = firestore.collection("app_config").document("bootstrap")
            val bootstrapSnap = bootstrapRef.get().await()
            if (!bootstrapSnap.exists()) {
                val payload = mapOf(
                    "schemaVersion" to 1,
                    "environmentMode" to "DEMO",
                    "initializedByUid" to currentUser.uid,
                    "initializedAt" to FieldValue.serverTimestamp(),
                    "supportedLanguages" to listOf("en", "ur"),
                    "demoBannerNotice" to "DEMO PROTOTYPE: Fictional data only. Not an emergency dispatch or clinical licence.",
                )
                bootstrapRef.set(payload).await()
            }

            val defaultZones = listOf(
                "ict-islamabad" to mapOf(
                    "code" to "ICT-ISB",
                    "cityName" to "Islamabad",
                    "provinceOrTerritory" to "Islamabad Capital Territory",
                    "regulatorName" to "IHRA",
                    "activeStatus" to "PILOT_DEMO",
                    "environmentMode" to "DEMO",
                    "createdByUid" to currentUser.uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
                "lhr-punjab" to mapOf(
                    "code" to "LHR-PB",
                    "cityName" to "Lahore",
                    "provinceOrTerritory" to "Punjab",
                    "regulatorName" to "PHC",
                    "activeStatus" to "PILOT_DEMO",
                    "environmentMode" to "DEMO",
                    "createdByUid" to currentUser.uid,
                    "createdAt" to FieldValue.serverTimestamp(),
                ),
            )

            var zoneCount = 0
            for ((zoneId, zoneMap) in defaultZones) {
                val zoneRef = firestore.collection("service_zones").document(zoneId)
                val snap = zoneRef.get().await()
                if (!snap.exists()) {
                    zoneRef.set(zoneMap).await()
                }
                zoneCount++
            }

            val dbId = firestore.app.options.projectId.orEmpty()
            Result.success(
                BootstrapStatus(
                    isInitialized = true,
                    databaseId = dbId,
                    environmentMode = "DEMO",
                    seededZonesCount = zoneCount,
                ),
            )
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            FirebaseProvider.handleFirestoreError(e, FirestoreOperationType.BOOTSTRAP, "app_config/bootstrap")
            Result.failure(e)
        }
    }
}
