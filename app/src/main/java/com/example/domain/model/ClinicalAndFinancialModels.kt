package com.example.domain.model

enum class IncidentCategory {
    CLINICAL_DETERIORATION,
    MEDICATION_ERROR,
    FALL_OR_INJURY,
    INFECTION_OR_SHARPS_EXPOSURE,
    SAFEGUARDING,
    HARASSMENT,
    PRIVACY_OR_SECURITY_BREACH,
    EQUIPMENT_FAILURE,
    MISSING_PROFESSIONAL,
    LATE_OR_NO_SHOW,
    PAYMENT_FRAUD,
    TRANSPORT_SAFETY,
    NEAR_MISS,
}

enum class PaymentStatus {
    AUTHORISED,
    CAPTURED,
    SETTLED,
    REFUND_PENDING,
    REFUNDED,
    REVERSED,
    FAILED,
    DISPUTED_ON_HOLD,
    URGENT_PAYMENT_EXCEPTION,
}

// Core Entity 25: TaskChecklist
data class TaskChecklist(
    val id: String,
    val bookingId: String,
    val taskCode: String,
    val taskTitle: String,
    val completed: Boolean,
    val notDoneReason: String? = null,
    val suppliesUsed: String? = null,
    val completedAtUtc: Long? = null,
    val patientAcknowledged: Boolean = false,
    val isDemo: Boolean = true,
)

// Core Entity 26: ClinicalNote (Signed & immutable; post-sign edits via addendum only)
data class ClinicalNote(
    val id: String,
    val bookingId: String,
    val patientId: String,
    val authorProfessionalId: String,
    val observations: String,
    val interventions: String,
    val patientResponse: String,
    val adviceAndReferral: String?,
    val isSignedLocked: Boolean,
    val signedAtUtc: Long?,
    val addendumToNoteId: String? = null,
    val legalHold: Boolean = false,
    val isDemo: Boolean = true,
)

// Core Entity 27: MedicationOrder
data class MedicationOrder(
    val id: String,
    val patientId: String,
    val prescriberName: String,
    val prescriberRegNumber: String,
    val medicationName: String,
    val doseAndRoute: String,
    val scheduleText: String,
    val validUntilUtc: Long,
    val isVerifiedOrder: Boolean,
    val isControlledMedicine: Boolean = false,
    val isDemo: Boolean = true,
)

// Core Entity 28: AdministrationRecord (MAR)
data class AdministrationRecord(
    val id: String,
    val bookingId: String,
    val medicationOrderId: String,
    val patientId: String,
    val administeringProfessionalId: String,
    val allergyCheckPassed: Boolean,
    val outcome: String, // ADMINISTERED, REFUSED, OMITTED, DELAYED, ADVERSE_REACTION
    val escalationTriggered: Boolean = false,
    val administeredAtUtc: Long,
    val isDemo: Boolean = true,
)

// Core Entity 29: Payment
data class Payment(
    val id: String,
    val bookingId: String,
    val idempotencyKey: String,
    val professionalFeePkr: Double,
    val platformFeePkr: Double,
    val travelFeePkr: Double,
    val consumablesFeePkr: Double,
    val partnerChargePkr: Double,
    val taxPkr: Double,
    val totalPayablePkr: Double,
    val status: PaymentStatus,
    val paymentReference: String,
    val isDemo: Boolean = true,
    val createdAtUtc: Long,
)

// Core Entity 30: Refund
data class Refund(
    val id: String,
    val paymentId: String,
    val bookingId: String,
    val amountPkr: Double,
    val reasonCategory: String,
    val requiresHumanReview: Boolean,
    val reviewerStaffId: String?,
    val status: String,
    val createdAtUtc: Long,
    val isDemo: Boolean = true,
)

// Core Entity 31: Complaint
data class Complaint(
    val id: String,
    val referenceNumber: String,
    val complainantAccountId: String,
    val subjectAccountId: String?,
    val bookingId: String?,
    val category: String, // CONDUCT, CLINICAL, BILLING, PRIVACY, SAFETY, PRODUCT
    val narrative: String,
    val bypassesStarQueue: Boolean,
    val status: String,
    val investigatorId: String?,
    val createdAtUtc: Long,
    val isDemo: Boolean = true,
)

// Core Entity 32: Incident
data class Incident(
    val id: String,
    val bookingId: String?,
    val reporterAccountId: String,
    val category: IncidentCategory,
    val severity: RiskSeverity,
    val immediateSafetyActionTaken: String,
    val emergencyEscalationTriggered: Boolean,
    val narrative: String,
    val capaStatus: String,
    val reportedAtUtc: Long,
    val isDemo: Boolean = true,
)

// Core Entity 33: AuditEvent (Immutable append-only platform audit)
data class AuditEvent(
    val id: String,
    val actorAccountId: String,
    val targetPatientId: String?,
    val entityType: String,
    val entityId: String,
    val action: String,
    val purpose: String,
    val outcome: String,
    val metadataRedacted: Map<String, String> = emptyMap(),
    val timestampUtc: Long,
    val isDemo: Boolean = true,
)
