package com.example.domain.model

enum class TaskAuthState {
    ALLOWED,
    SUPERVISED,
    NOT_AUTHORISED,
}

enum class HomigoActivityClass(val code: String, val label: String) {
    MARKETPLACE_REFERRAL("A", "Software marketplace / referral"),
    CARE_COORDINATION("B", "Care coordination"),
    DIRECT_CLINICIAN_PROVISION("C", "Direct provision / employment of clinicians"),
    HEALTHCARE_ESTABLISHMENT("D", "Operation of healthcare establishment / home-health service"),
    TELEMEDICINE("E", "Telemedicine"),
    DIAGNOSTIC_TESTING("F", "Diagnostic collection / testing"),
    PHARMACY_MEDICINE("G", "Pharmacy / medicine sale or delivery"),
    AMBULANCE_TRANSPORT("H", "Ambulance / emergency transport"),
    EQUIPMENT_SUPPLY("I", "Medical equipment rental / supply"),
}

// Core Entity 12: Professional
data class Professional(
    val id: String,
    val accountId: String,
    val legalFullName: String,
    val realFacePhotoUrl: String?,
    val bioSummary: String,
    val languages: List<String>,
    val yearsExperience: Int,
    val privateAddressEncryptedRef: String?,
    val serviceZoneIds: List<String>,
    val overallVerificationStatus: VerificationStatus,
    val isDemo: Boolean = true,
    val createdAtUtc: Long,
)

// Core Entity 13: Credential
data class Credential(
    val id: String,
    val professionalId: String,
    val councilName: String, // e.g., PNMC, PM&DC, HCE, Institution
    val registrationNumberMasked: String,
    val qualificationTitle: String,
    val verificationSource: String, // Must be labeled MANUAL unless verified live API exists
    val verifiedByStaffId: String?,
    val verifiedAtUtc: Long?,
    val expiresAtUtc: Long?,
    val status: VerificationStatus,
    val restrictionsNote: String? = null,
    val isDemo: Boolean = true,
)

// Core Entity 14: Competency
data class Competency(
    val id: String,
    val professionalId: String,
    val clinicalTaskCode: String,
    val observedAssessorId: String?,
    val trainingCompletedAtUtc: Long?,
    val competencyStatus: VerificationStatus,
    val isDemo: Boolean = true,
)

// Core Entity 15: RoleMembership
data class RoleMembership(
    val id: String,
    val professionalId: String,
    val role: ProfessionalRole,
    val approvalStatus: VerificationStatus,
    val supervisorProfessionalId: String? = null,
    val approvedAtUtc: Long? = null,
    val isDemo: Boolean = true,
)

// Core Entity 16: ScopePermission
data class ScopePermission(
    val id: String,
    val professionalId: String,
    val role: ProfessionalRole,
    val taskCode: String,
    val taskDisplayName: String,
    val authState: TaskAuthState,
    val requiresClinicalOrder: Boolean,
    val requiresEquipmentCheck: Boolean,
    val requiresSupervisor: Boolean,
    val allowedTerritoryCodes: Set<String>,
    val isDemo: Boolean = true,
)

// Core Entity 17: PartnerOrganisation
data class PartnerOrganisation(
    val id: String,
    val legalEntityName: String,
    val activityClasses: Set<HomigoActivityClass>,
    val territoryCode: String,
    val pharmacistOnDutyName: String? = null,
    val verificationStatus: VerificationStatus,
    val isDemo: Boolean = true,
)

// Core Entity 18: EstablishmentLicence
data class EstablishmentLicence(
    val id: String,
    val partnerOrganisationId: String,
    val regulatorName: String, // e.g., IHRA, PHC, DRAP
    val licenceNumber: String,
    val activityClass: HomigoActivityClass,
    val territoryCode: String,
    val issuedAtUtc: Long,
    val expiresAtUtc: Long,
    val status: VerificationStatus,
    val verifierStaffId: String?,
    val isDemo: Boolean = true,
)
