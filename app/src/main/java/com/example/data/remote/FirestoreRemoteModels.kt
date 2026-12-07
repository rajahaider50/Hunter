package com.example.data.remote

import androidx.annotation.Keep
import com.google.firebase.Timestamp
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.IgnoreExtraProperties

/**
 * Firestore DTOs strictly aligned 1:1 with /firebase-blueprint.json and /firestore.rules.
 * Rules followed:
 * - No `@DocumentId` `"id"` field stored inside written payload maps.
 * - No `is`-prefixed Boolean property names (avoids CustomClassMapper mismatch).
 * - Optional null values filtered out via `.filterValues { it != null }`.
 * - Write timestamps use FieldValue.serverTimestamp().
 */

@Keep
@IgnoreExtraProperties
data class FirestoreBootstrapDto(
    val schemaVersion: Int = 1,
    val environmentMode: String = "DEMO",
    val initializedByUid: String = "",
    val initializedAt: Timestamp? = null,
    val supportedLanguages: List<String> = listOf("en", "ur"),
    val demoBannerNotice: String = "",
)

@Keep
@IgnoreExtraProperties
data class FirestoreServiceZoneDto(
    val code: String = "",
    val cityName: String = "",
    val provinceOrTerritory: String = "",
    val regulatorName: String = "",
    val activeStatus: String = "PILOT_DEMO",
    val environmentMode: String = "DEMO",
    val createdByUid: String = "",
    val createdAt: Timestamp? = null,
)

@Keep
@IgnoreExtraProperties
data class FirestoreAccountDto(
    val uid: String = "",
    val portalMode: String = "PATIENT",
    val activePortal: String = "PATIENT",
    val registeredPortals: List<String> = listOf("PATIENT"),
    val displayName: String = "",
    val email: String? = null,
    val phoneE164Masked: String? = null,
    val phoneChannel: String = "NONE",
    val phoneVerificationMode: String = "UNVERIFIED",
    val identityStatus: String = "NOT_SUBMITTED",
    val cnicMasked: String? = null,
    val selectedAgeBand: String? = null,
    val languageCode: String = "en",
    val environmentMode: String = "DEMO",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("uid", uid)
        put("portalMode", portalMode)
        put("activePortal", activePortal)
        put("registeredPortals", registeredPortals)
        put("displayName", displayName)
        email?.takeIf { it.isNotBlank() }?.let { put("email", it.take(160)) }
        phoneE164Masked?.takeIf { it.isNotBlank() }?.let { put("phoneE164Masked", it.take(32)) }
        put("phoneChannel", phoneChannel)
        put("phoneVerificationMode", phoneVerificationMode)
        put("identityStatus", identityStatus)
        cnicMasked?.takeIf { it.isNotBlank() }?.let { put("cnicMasked", it.take(32)) }
        selectedAgeBand?.takeIf { it.isNotBlank() }?.let { put("selectedAgeBand", it) }
        put("languageCode", languageCode)
        put("environmentMode", environmentMode)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreConsentRecordDto(
    val accountUid: String = "",
    val category: String = "",
    val granted: Boolean = false,
    val consentVersion: String = "v1.0-pk",
    val languageCode: String = "en",
    val recordedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "accountUid" to accountUid,
        "category" to category,
        "granted" to granted,
        "consentVersion" to consentVersion,
        "languageCode" to languageCode,
        "recordedAt" to FieldValue.serverTimestamp(),
    )
}

@Keep
@IgnoreExtraProperties
data class FirestorePatientProfileDto(
    val ownerAccountUid: String = "",
    val fullName: String = "",
    val relationshipToOwner: String = "SELF",
    val ageBand: String = "ADULT",
    val preferredLanguage: String = "en",
    val passportReady: Boolean = true,
    val identityStatus: String = "NOT_SUBMITTED",
    val cnicMasked: String? = null,
    val cnicFrontUriHint: String? = null,
    val cnicBackUriHint: String? = null,
    val environmentMode: String = "DEMO",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("ownerAccountUid", ownerAccountUid)
        put("fullName", fullName.take(120))
        put("relationshipToOwner", relationshipToOwner)
        put("ageBand", ageBand)
        put("preferredLanguage", preferredLanguage)
        put("passportReady", passportReady)
        put("identityStatus", identityStatus)
        cnicMasked?.takeIf { it.isNotBlank() }?.let { put("cnicMasked", it.take(32)) }
        cnicFrontUriHint?.takeIf { it.isNotBlank() }?.let { put("cnicFrontUriHint", it.take(200)) }
        cnicBackUriHint?.takeIf { it.isNotBlank() }?.let { put("cnicBackUriHint", it.take(200)) }
        put("environmentMode", environmentMode)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreProfessionalProfileDto(
    val ownerAccountUid: String = "",
    val legalName: String = "",
    val selectedRoles: List<String> = emptyList(),
    val registrationScopeNote: String = "Account registration does not grant clinical practice or bookings without verified credentials.",
    val realFacePhotoAttached: Boolean = false,
    val facePhotoUriHint: String? = null,
    val serviceZones: List<String> = emptyList(),
    val languages: List<String> = listOf("en"),
    val yearsExperience: Int = 0,
    val profileSummary: String = "",
    val privateAddressConfidential: String? = null,
    val phoneMasked: String? = null,
    val email: String? = null,
    val verificationStatus: String = "INCOMPLETE",
    val environmentMode: String = "DEMO",
    val createdAt: Timestamp? = null,
    val updatedAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = buildMap {
        put("ownerAccountUid", ownerAccountUid)
        put("legalName", legalName.take(120))
        put("selectedRoles", selectedRoles.take(16))
        put("registrationScopeNote", registrationScopeNote.take(250))
        put("realFacePhotoAttached", realFacePhotoAttached)
        facePhotoUriHint?.takeIf { it.isNotBlank() }?.let { put("facePhotoUriHint", it.take(200)) }
        put("serviceZones", serviceZones.take(10))
        put("languages", languages.ifEmpty { listOf("en") }.take(5))
        put("yearsExperience", yearsExperience.coerceIn(0, 70))
        put("profileSummary", profileSummary.take(600))
        privateAddressConfidential?.takeIf { it.isNotBlank() }?.let { put("privateAddressConfidential", it.take(300)) }
        phoneMasked?.takeIf { it.isNotBlank() }?.let { put("phoneMasked", it.take(32)) }
        email?.takeIf { it.isNotBlank() }?.let { put("email", it.take(160)) }
        put("verificationStatus", verificationStatus)
        put("environmentMode", environmentMode)
        put("createdAt", FieldValue.serverTimestamp())
        put("updatedAt", FieldValue.serverTimestamp())
    }
}

@Keep
@IgnoreExtraProperties
data class FirestoreAuditEventDto(
    val actorUid: String = "",
    val portalMode: String = "PATIENT",
    val action: String = "",
    val screenId: String = "",
    val targetEntity: String = "",
    val outcome: String = "SUCCESS",
    val demoRecord: Boolean = true,
    val createdAt: Timestamp? = null,
) {
    fun toCreateMap(): Map<String, Any> = mapOf(
        "actorUid" to actorUid,
        "portalMode" to portalMode,
        "action" to action.take(80),
        "screenId" to screenId.take(24),
        "targetEntity" to targetEntity.take(120),
        "outcome" to outcome,
        "demoRecord" to demoRecord,
        "createdAt" to FieldValue.serverTimestamp(),
    )
}
