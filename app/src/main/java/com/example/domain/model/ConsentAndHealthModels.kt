package com.example.domain.model

enum class ConsentPurpose {
    ACCOUNT_TERMS,
    HEALTH_RECORD_PROCESSING,
    CARE_DELIVERY,
    FAMILY_ACCESS,
    EMERGENCY_DISCLOSURE,
    TELECONSULTATION,
    LOCATION_DURING_BOOKING,
    RECORDING_MEDIA,
    NOTIFICATIONS_ESSENTIAL,
    MARKETING,
    RESEARCH,
}

enum class PassportCategory {
    CONDITIONS,
    ALLERGIES,
    MEDICATIONS,
    VACCINATIONS,
    LAB_REPORTS,
    PRESCRIPTIONS,
    CONSULTATIONS,
    PROCEDURES,
    CARE_PLANS,
    EMERGENCY_SUMMARY,
}

enum class RecordProvenance {
    VERIFIED_CLINICIAN,
    VERIFIED_PARTNER_LAB,
    VERIFIED_PHARMACY,
    PATIENT_ENTERED_UNVERIFIED,
}

enum class MalwareScanStatus {
    SCAN_PENDING,
    CLEAN,
    QUARANTINED_BLOCKED,
    DEMO_UNSCANNED,
}

// Core Entity 5: ConsentVersion
data class ConsentVersion(
    val id: String,
    val purpose: ConsentPurpose,
    val versionNumber: String,
    val titleEn: String,
    val titleUr: String,
    val bodyEn: String,
    val bodyUr: String,
    val retentionSummaryEn: String,
    val retentionSummaryUr: String,
    val effectiveFromUtc: Long,
)

// Core Entity 6: Consent (Granular, unbundled, never pre-ticked)
data class Consent(
    val id: String,
    val accountId: String,
    val patientId: String?,
    val purpose: ConsentPurpose,
    val consentVersionId: String,
    val granted: Boolean,
    val decisionMakerName: String,
    val recordedAtUtc: Long,
    val withdrawnAtUtc: Long? = null,
    val isDemo: Boolean = true,
)

// Core Entity 7: HealthRecord (Append-only; signed records cannot be silently overwritten)
data class HealthRecord(
    val id: String,
    val patientId: String,
    val category: PassportCategory,
    val title: String,
    val summary: String,
    val provenance: RecordProvenance,
    val authorAccountId: String,
    val authorDisplayName: String,
    val isSignedImmutable: Boolean,
    val addendumParentRecordId: String? = null,
    val recordedAtUtc: Long,
    val legalHold: Boolean = false,
    val isDemo: Boolean = true,
)

// Core Entity 8: RecordAttachment
data class RecordAttachment(
    val id: String,
    val healthRecordId: String,
    val fileName: String,
    val mimeType: String,
    val sizeBytes: Long,
    val signedUrlExpiresAtUtc: Long?,
    val malwareScanStatus: MalwareScanStatus,
    val uploadedByAccountId: String,
    val uploadedAtUtc: Long,
    val isDemo: Boolean = true,
)

// Core Entity 9: AccessGrant (Purpose-limited, time-limited, category-scoped, revocable)
data class AccessGrant(
    val id: String,
    val patientId: String,
    val granteeAccountId: String,
    val granteeLabel: String,
    val bookingId: String? = null,
    val purpose: String,
    val allowedCategories: Set<PassportCategory>,
    val isEmergencyBreakGlass: Boolean = false,
    val breakGlassReason: String? = null,
    val grantedAtUtc: Long,
    val expiresAtUtc: Long,
    val revokedAtUtc: Long? = null,
    val isDemo: Boolean = true,
) {
    fun isCurrentlyActive(nowUtc: Long): Boolean =
        revokedAtUtc == null && nowUtc in grantedAtUtc..expiresAtUtc
}

// Core Entity 10: AccessLog (Immutable access audit)
data class AccessLog(
    val id: String,
    val actorAccountId: String,
    val patientId: String,
    val targetRecordId: String?,
    val action: String,
    val purpose: String,
    val accessGrantId: String?,
    val deviceSessionId: String,
    val outcome: String,
    val timestampUtc: Long,
    val isDemo: Boolean = true,
)

// Core Entity 11: PolicyAcknowledgement
data class PolicyAcknowledgement(
    val id: String,
    val accountId: String,
    val policyId: String,
    val policyTitle: String,
    val policyVersion: String,
    val requiresRetrainingBeforeBooking: Boolean,
    val acknowledgedAtUtc: Long?,
    val isDemo: Boolean = true,
)
