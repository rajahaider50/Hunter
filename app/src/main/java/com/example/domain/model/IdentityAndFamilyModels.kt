package com.example.domain.model

import com.example.core.state.PortalMode

enum class VerificationStatus {
    INCOMPLETE,
    SUBMITTED,
    UNDER_REVIEW,
    VERIFIED,
    CONDITIONAL,
    REJECTED,
    EXPIRED,
    SUSPENDED,
}

enum class ProfessionalRole(val displayName: String, val isClinical: Boolean, val requiresSupervision: Boolean = false) {
    STUDENT_NURSE("Student Nurse", isClinical = true, requiresSupervision = true),
    GRADUATE_NURSE("Graduate Nurse", isClinical = true, requiresSupervision = true),
    REGISTERED_NURSE("Registered Nurse (RN)", isClinical = true),
    SPECIALISED_NURSE("Specialised Nurse", isClinical = true),
    SENIOR_NURSE("Senior / Experienced Nurse", isClinical = true),
    CLINICAL_NURSE_SUPERVISOR("Clinical Nurse Supervisor", isClinical = true),
    NURSING_INSTRUCTOR("Nursing Instructor / Educator", isClinical = true),
    HEAD_NURSE_MANAGER("Head Nurse / Nurse Manager", isClinical = true),
    DOCTOR_HO("House Officer (HO)", isClinical = true, requiresSupervision = true),
    DOCTOR_MO("Medical Officer (MO)", isClinical = true),
    DOCTOR_GP("General Practitioner (GP)", isClinical = true),
    DOCTOR_SPECIALIST("Specialist Doctor", isClinical = true),
    SUPPORT_WORKER("Hospital Support Worker / Companion / Navigator", isClinical = false),
    LAB_PARTNER("Diagnostic Lab Partner", isClinical = false),
    PHARMACY_PARTNER("Pharmacy Partner", isClinical = false),
    ALLIED_HEALTH("Allied Health Professional", isClinical = true),
    EQUIPMENT_SUPPLIER("Medical Equipment / Surgical Supplier", isClinical = false),
    INSTITUTION("Healthcare Institution / HCE", isClinical = false),
}

// Core Entity 1: Account
data class Account(
    val id: String,
    val portalMode: PortalMode,
    val phoneE164: String,
    val email: String? = null,
    val mfaEnabled: Boolean = false,
    val isActive: Boolean = true,
    val closureRequestedAtUtc: Long? = null,
    val legalHold: Boolean = false,
    val isDemo: Boolean = true,
    val createdAtUtc: Long,
)

// Core Entity 2: Patient
data class Patient(
    val id: String,
    val managingAccountId: String,
    val fullName: String,
    val dateOfBirthIso: String,
    val clinicalSex: String? = null,
    val preferredLanguageCode: String = "en",
    val accessibilityNeeds: List<String> = emptyList(),
    val maskedCnic: String? = null,
    val cnicVerificationStatus: VerificationStatus = VerificationStatus.INCOMPLETE,
    val emergencyContactName: String? = null,
    val emergencyContactPhone: String? = null,
    val emergencyContactRelationship: String? = null,
    val emergencyContactPermitted: Boolean = false,
    val isAdultSelfManaged: Boolean = true,
    val isDemo: Boolean = true,
    val createdAtUtc: Long,
)

// Core Entity 3: FamilyRelationship (Relationship alone NEVER grants Health Passport access)
data class FamilyRelationship(
    val id: String,
    val accountId: String,
    val patientId: String,
    val relationshipLabel: String,
    val ageBand: String,
    val hasExplicitPassportGrant: Boolean = false,
    val isDemo: Boolean = true,
    val createdAtUtc: Long,
)

// Core Entity 4: GuardianAuthority
data class GuardianAuthority(
    val id: String,
    val patientId: String,
    val representativeAccountId: String,
    val legalBasis: String,
    val evidenceDocumentRef: String? = null,
    val scopeSummary: String,
    val adultPatientOverrideActive: Boolean = false,
    val verificationStatus: VerificationStatus = VerificationStatus.UNDER_REVIEW,
    val revokedAtUtc: Long? = null,
    val isDemo: Boolean = true,
    val createdAtUtc: Long,
)
