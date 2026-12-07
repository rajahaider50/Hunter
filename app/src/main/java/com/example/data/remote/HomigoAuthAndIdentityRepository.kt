package com.example.data.remote

import android.content.Context
import com.example.core.audit.AuditEventFactory
import com.example.core.i18n.AppLanguage
import com.example.core.security.PiiMasker
import com.example.core.state.PortalMode
import com.example.data.local.RoomAuditTrailRecorder
import com.example.domain.model.ProfessionalRole
import com.example.domain.model.VerificationStatus
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseUser
import com.google.firebase.firestore.DocumentSnapshot
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException
import com.google.firebase.firestore.ListenerRegistration
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.tasks.await
import java.util.UUID

sealed interface RemoteResource<out T> {
    data object Loading : RemoteResource<Nothing>
    data class Data<T>(val value: T) : RemoteResource<T>
    data class Error(val message: com.example.core.i18n.BilingualText, val code: FirebaseFirestoreException.Code? = null) : RemoteResource<Nothing>
}

class HomigoAuthAndIdentityRepository(
    private val context: Context,
    private val roomAuditRecorder: RoomAuditTrailRecorder,
    private val firestore: FirebaseFirestore = FirebaseProvider.firestore(context),
    private val auth: FirebaseAuth = FirebaseProvider.auth(),
) {

    fun observeAuthUser(): Flow<FirebaseUser?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            trySend(firebaseAuth.currentUser)
        }
        auth.addAuthStateListener(listener)
        trySend(auth.currentUser)
        awaitClose { auth.removeAuthStateListener(listener) }
    }

    fun observeAccount(uid: String): Flow<RemoteResource<FirestoreAccountDto?>> = callbackFlow<RemoteResource<FirestoreAccountDto?>> {
        val reg: ListenerRegistration = firestore.collection("accounts")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val dto = snapshot?.takeIf { it.exists() }?.toObject(
                    FirestoreAccountDto::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                trySend(RemoteResource.Data(dto))
            }
        awaitClose { reg.remove() }
    }.catch { error ->
        if (error is CancellationException) throw error
        val msg = FirebaseProvider.handleFirestoreError(error, FirestoreOperationType.READ, "accounts/$uid")
        emit(RemoteResource.Error(msg, FirebaseProvider.unwrapFirestoreException(error)?.code))
    }

    fun observePatientProfiles(uid: String): Flow<RemoteResource<List<FirestorePatientProfileDto>>> = callbackFlow<RemoteResource<List<FirestorePatientProfileDto>>> {
        val reg = firestore.collection("patients")
            .whereEqualTo("ownerAccountUid", uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val list = snapshot?.documents.orEmpty().mapNotNull { doc ->
                    doc.toObject(
                        FirestorePatientProfileDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                trySend(RemoteResource.Data(list))
            }
        awaitClose { reg.remove() }
    }.catch { error ->
        if (error is CancellationException) throw error
        val msg = FirebaseProvider.handleFirestoreError(error, FirestoreOperationType.QUERY, "patients?owner=$uid")
        emit(RemoteResource.Error(msg, FirebaseProvider.unwrapFirestoreException(error)?.code))
    }

    fun observeProfessionalProfile(uid: String): Flow<RemoteResource<FirestoreProfessionalProfileDto?>> = callbackFlow<RemoteResource<FirestoreProfessionalProfileDto?>> {
        val reg = firestore.collection("professionals")
            .document(uid)
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val dto = snapshot?.takeIf { it.exists() }?.toObject(
                    FirestoreProfessionalProfileDto::class.java,
                    DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                )
                trySend(RemoteResource.Data(dto))
            }
        awaitClose { reg.remove() }
    }.catch { error ->
        if (error is CancellationException) throw error
        val msg = FirebaseProvider.handleFirestoreError(error, FirestoreOperationType.READ, "professionals/$uid")
        emit(RemoteResource.Error(msg, FirebaseProvider.unwrapFirestoreException(error)?.code))
    }

    fun observeServiceZones(): Flow<RemoteResource<List<FirestoreServiceZoneDto>>> = callbackFlow<RemoteResource<List<FirestoreServiceZoneDto>>> {
        val reg = firestore.collection("service_zones")
            .whereEqualTo("environmentMode", "DEMO")
            .addSnapshotListener { snapshot, error ->
                if (error != null) {
                    close(error)
                    return@addSnapshotListener
                }
                val zones = snapshot?.documents.orEmpty().mapNotNull {
                    it.toObject(
                        FirestoreServiceZoneDto::class.java,
                        DocumentSnapshot.ServerTimestampBehavior.ESTIMATE,
                    )
                }
                trySend(RemoteResource.Data(zones))
            }
        awaitClose { reg.remove() }
    }.catch { error ->
        if (error is CancellationException) throw error
        val msg = FirebaseProvider.handleFirestoreError(error, FirestoreOperationType.QUERY, "service_zones")
        emit(RemoteResource.Error(msg, FirebaseProvider.unwrapFirestoreException(error)?.code))
    }

    suspend fun upsertAccountForPortal(
        portalMode: PortalMode,
        displayName: String,
        email: String?,
        phoneE164: String?,
        phoneChannel: String,
        ageBand: String?,
        language: AppLanguage,
        allowPortalRegistrationAppend: Boolean = false,
    ): Result<FirestoreAccountDto> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not authenticated with Firebase Auth."))
        val portalStr = if (portalMode == PortalMode.PROFESSIONAL) "PROFESSIONAL" else "PATIENT"

        return try {
            val docRef = firestore.collection("accounts").document(user.uid)
            val snap = docRef.get().await()
            val maskedPhone = phoneE164?.takeIf { it.isNotBlank() }?.let { PiiMasker.maskPhone(it) }
            val safeName = displayName.trim().ifBlank { user.displayName ?: "Homigo User" }.take(120)

            if (!snap.exists()) {
                val dto = FirestoreAccountDto(
                    uid = user.uid,
                    portalMode = portalStr,
                    activePortal = portalStr,
                    registeredPortals = listOf(portalStr),
                    displayName = safeName,
                    email = email?.takeIf { it.isNotBlank() } ?: user.email,
                    phoneE164Masked = maskedPhone,
                    phoneChannel = phoneChannel,
                    phoneVerificationMode = "UNVERIFIED",
                    identityStatus = "NOT_SUBMITTED",
                    selectedAgeBand = ageBand,
                    languageCode = language.code,
                    environmentMode = "DEMO",
                )
                docRef.set(dto.toCreateMap()).await()
                appendAuditEvent(portalMode, "ACCOUNT_CREATED", "PA-03/PR-02", "accounts/${user.uid}", "SUCCESS")
                Result.success(dto)
            } else {
                val existing = snap.toObject(FirestoreAccountDto::class.java) ?: FirestoreAccountDto(uid = user.uid)
                val updatedPortals = if (allowPortalRegistrationAppend) {
                    (existing.registeredPortals + portalStr).distinct().take(2)
                } else {
                    existing.registeredPortals.ifEmpty { listOf(portalStr) }
                }
                val updates = buildMap<String, Any> {
                    put("portalMode", portalStr)
                    put("activePortal", portalStr)
                    put("registeredPortals", updatedPortals)
                    put("displayName", safeName)
                    (email?.takeIf { it.isNotBlank() } ?: user.email)?.let { put("email", it.take(160)) }
                    maskedPhone?.let { put("phoneE164Masked", it) }
                    if (phoneChannel != "NONE") put("phoneChannel", phoneChannel)
                    ageBand?.let { put("selectedAgeBand", it) }
                    put("languageCode", language.code)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                docRef.update(updates).await()
                appendAuditEvent(portalMode, "ACCOUNT_UPDATED", "PA-03/PR-02", "accounts/${user.uid}", "SUCCESS")
                Result.success(
                    existing.copy(
                        portalMode = portalStr,
                        activePortal = portalStr,
                        registeredPortals = updatedPortals,
                        displayName = safeName,
                        phoneE164Masked = maskedPhone ?: existing.phoneE164Masked,
                        phoneChannel = if (phoneChannel != "NONE") phoneChannel else existing.phoneChannel,
                        selectedAgeBand = ageBand ?: existing.selectedAgeBand,
                        languageCode = language.code,
                    ),
                )
            }
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            FirebaseProvider.handleFirestoreError(e, FirestoreOperationType.WRITE, "accounts/${user.uid}")
            Result.failure(e)
        }
    }

    suspend fun recordUnbundledConsents(
        decisions: Map<String, Boolean>,
        language: AppLanguage,
        portalMode: PortalMode,
    ): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not authenticated with Firebase Auth."))

        return try {
            val consentsCol = firestore.collection("accounts")
                .document(user.uid)
                .collection("consents")
            val batch = firestore.batch()
            decisions.forEach { (category, granted) ->
                val docId = "c_${category.lowercase()}_${System.currentTimeMillis()}"
                val dto = FirestoreConsentRecordDto(
                    accountUid = user.uid,
                    category = category,
                    granted = granted,
                    consentVersion = "v1.0-pk",
                    languageCode = language.code,
                )
                batch.set(consentsCol.document(docId), dto.toCreateMap())
            }
            batch.commit().await()
            appendAuditEvent(portalMode, "CONSENT_RECORDED", "PA-03/PR-02", "accounts/${user.uid}/consents", "SUCCESS")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            FirebaseProvider.handleFirestoreError(e, FirestoreOperationType.WRITE, "accounts/${user.uid}/consents")
            Result.failure(e)
        }
    }

    suspend fun markPhoneOtpVerifiedDemo(
        phoneE164: String,
        channel: String,
        portalMode: PortalMode,
    ): Result<Unit> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not authenticated with Firebase Auth."))

        return try {
            val docRef = firestore.collection("accounts").document(user.uid)
            val updates = mapOf(
                "phoneE164Masked" to PiiMasker.maskPhone(phoneE164),
                "phoneChannel" to channel,
                "phoneVerificationMode" to "DEMO_SIMULATED",
                "updatedAt" to FieldValue.serverTimestamp(),
            )
            docRef.update(updates).await()
            appendAuditEvent(portalMode, "OTP_DEMO_VERIFIED", "PA-04", "accounts/${user.uid}", "SUCCESS")
            Result.success(Unit)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            FirebaseProvider.handleFirestoreError(e, FirestoreOperationType.WRITE, "accounts/${user.uid}")
            Result.failure(e)
        }
    }

    suspend fun submitPatientIdentityVerification(
        rawCnic: String,
        frontUriHint: String?,
        backUriHint: String?,
        fullName: String,
        ageBand: String,
        language: AppLanguage,
    ): Result<String> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not authenticated with Firebase Auth."))

        return try {
            val masked = PiiMasker.maskCnic(rawCnic)
            val accountRef = firestore.collection("accounts").document(user.uid)
            accountRef.update(
                mapOf(
                    "cnicMasked" to masked,
                    "identityStatus" to "MANUAL_REVIEW_PENDING",
                    "updatedAt" to FieldValue.serverTimestamp(),
                ),
            ).await()

            val patientDocId = "pat_${user.uid}_self"
            val patientRef = firestore.collection("patients").document(patientDocId)
            val existing = patientRef.get().await()
            val mappedAge = when (ageBand) {
                "MINOR_WITH_GUARDIAN" -> "PEDIATRIC"
                else -> "ADULT"
            }

            if (!existing.exists()) {
                val patientDto = FirestorePatientProfileDto(
                    ownerAccountUid = user.uid,
                    fullName = fullName.trim().ifBlank { user.displayName ?: "Patient Profile" },
                    relationshipToOwner = "SELF",
                    ageBand = mappedAge,
                    preferredLanguage = language.code,
                    passportReady = true,
                    identityStatus = "MANUAL_REVIEW_PENDING",
                    cnicMasked = masked,
                    cnicFrontUriHint = frontUriHint,
                    cnicBackUriHint = backUriHint,
                    environmentMode = "DEMO",
                )
                patientRef.set(patientDto.toCreateMap()).await()
            } else {
                val updates = buildMap<String, Any> {
                    put("fullName", fullName.trim().ifBlank { "Patient Profile" }.take(120))
                    put("ageBand", mappedAge)
                    put("preferredLanguage", language.code)
                    put("identityStatus", "MANUAL_REVIEW_PENDING")
                    put("cnicMasked", masked)
                    frontUriHint?.let { put("cnicFrontUriHint", it.take(200)) }
                    backUriHint?.let { put("cnicBackUriHint", it.take(200)) }
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                patientRef.update(updates).await()
            }

            appendAuditEvent(PortalMode.PATIENT, "CNIC_VERIFICATION_SUBMITTED", "PA-05", "patients/$patientDocId", "SUCCESS")
            Result.success(masked)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            FirebaseProvider.handleFirestoreError(e, FirestoreOperationType.WRITE, "patients")
            Result.failure(e)
        }
    }

    suspend fun saveProfessionalRolesAndIdentity(
        legalName: String,
        selectedRoles: Set<ProfessionalRole>,
        realFacePhotoUriHint: String?,
        phoneE164: String,
        email: String,
        privateAddress: String,
        serviceZones: List<String>,
        languages: List<String>,
        yearsExperience: Int,
        profileSummary: String,
        markSubmittedForReview: Boolean,
    ): Result<VerificationStatus> {
        val user = auth.currentUser
            ?: return Result.failure(IllegalStateException("Not authenticated with Firebase Auth."))

        return try {
            val proRef = firestore.collection("professionals").document(user.uid)
            val snap = proRef.get().await()
            val hasFace = !realFacePhotoUriHint.isNullOrBlank()
            val nextStatus = if (markSubmittedForReview && hasFace && selectedRoles.isNotEmpty()) {
                VerificationStatus.SUBMITTED
            } else {
                VerificationStatus.INCOMPLETE
            }
            val maskedPhone = phoneE164.takeIf { PiiMasker.isValidPakistaniMobile(it) }
                ?.let { PiiMasker.maskPhone(it) }

            if (!snap.exists()) {
                val dto = FirestoreProfessionalProfileDto(
                    ownerAccountUid = user.uid,
                    legalName = legalName.trim().ifBlank { user.displayName ?: "Healthcare Professional" },
                    selectedRoles = selectedRoles.map { it.name },
                    realFacePhotoAttached = hasFace,
                    facePhotoUriHint = realFacePhotoUriHint,
                    serviceZones = serviceZones,
                    languages = languages.ifEmpty { listOf("en") },
                    yearsExperience = yearsExperience,
                    profileSummary = profileSummary.trim(),
                    privateAddressConfidential = privateAddress.trim().takeIf { it.isNotBlank() },
                    phoneMasked = maskedPhone,
                    email = email.trim().takeIf { it.isNotBlank() },
                    verificationStatus = nextStatus.name,
                    environmentMode = "DEMO",
                )
                proRef.set(dto.toCreateMap()).await()
            } else {
                val updates = buildMap<String, Any> {
                    put("legalName", legalName.trim().ifBlank { user.displayName ?: "Healthcare Professional" }.take(120))
                    put("selectedRoles", selectedRoles.map { it.name }.take(16))
                    put("realFacePhotoAttached", hasFace)
                    realFacePhotoUriHint?.takeIf { it.isNotBlank() }?.let { put("facePhotoUriHint", it.take(200)) }
                    put("serviceZones", serviceZones.take(10))
                    put("languages", languages.ifEmpty { listOf("en") }.take(5))
                    put("yearsExperience", yearsExperience.coerceIn(0, 70))
                    put("profileSummary", profileSummary.trim().take(600))
                    privateAddress.trim().takeIf { it.isNotBlank() }?.let { put("privateAddressConfidential", it.take(300)) }
                    maskedPhone?.let { put("phoneMasked", it) }
                    email.trim().takeIf { it.isNotBlank() }?.let { put("email", it.take(160)) }
                    put("verificationStatus", nextStatus.name)
                    put("updatedAt", FieldValue.serverTimestamp())
                }
                proRef.update(updates).await()
            }

            appendAuditEvent(PortalMode.PROFESSIONAL, "PRO_IDENTITY_SAVED", "PR-04", "professionals/${user.uid}", "SUCCESS")
            Result.success(nextStatus)
        } catch (ce: CancellationException) {
            throw ce
        } catch (e: Exception) {
            FirebaseProvider.handleFirestoreError(e, FirestoreOperationType.WRITE, "professionals/${user.uid}")
            Result.failure(e)
        }
    }

    suspend fun appendAuditEvent(
        portalMode: PortalMode,
        action: String,
        screenId: String,
        targetEntity: String,
        outcome: String,
    ) {
        val portalStr = if (portalMode == PortalMode.PROFESSIONAL) "PROFESSIONAL" else "PATIENT"
        val uid = auth.currentUser?.uid
        // Always record in Room local append-only audit log
        runCatching {
            roomAuditRecorder.recordAuditEvent(
                AuditEventFactory.createAuditEvent(
                    actorAccountId = uid ?: "unauthenticated_guest",
                    entityType = portalStr,
                    entityId = targetEntity,
                    action = action,
                    purpose = "Screen $screenId",
                    outcome = outcome,
                    isDemo = true,
                ),
            )
        }
        if (uid == null) return

        // Mirror append-only audit record to Firestore when authenticated
        runCatching {
            val eventId = "evt_${UUID.randomUUID().toString().replace("-", "").take(16)}"
            val dto = FirestoreAuditEventDto(
                actorUid = uid,
                portalMode = portalStr,
                action = action,
                screenId = screenId,
                targetEntity = targetEntity,
                outcome = outcome,
                demoRecord = true,
            )
            firestore.collection("audit_events").document(eventId).set(dto.toCreateMap()).await()
        }.onFailure { err ->
            if (err is CancellationException) throw err
            FirebaseProvider.handleFirestoreError(err, FirestoreOperationType.WRITE, "audit_events")
        }
    }
}
