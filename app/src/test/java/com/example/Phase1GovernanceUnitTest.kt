package com.example

import com.example.core.governance.AuthorisationDecision
import com.example.core.governance.JurisdictionMatrix
import com.example.core.governance.LaunchGate
import com.example.core.governance.ScopeAuthorisationEngine
import com.example.core.governance.ServiceLaunchGateStatus
import com.example.core.security.PiiMasker
import com.example.domain.model.Credential
import com.example.domain.model.EstablishmentLicence
import com.example.domain.model.HomigoActivityClass
import com.example.domain.model.MedicationOrder
import com.example.domain.model.ProfessionalRole
import com.example.domain.model.ScopePermission
import com.example.domain.model.TaskAuthState
import com.example.domain.model.VerificationStatus
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test

class Phase1GovernanceUnitTest {

    @Test
    fun pakistaniPhoneAndCnicMaskingWorkSafely() {
        assertTrue(PiiMasker.isValidPakistaniMobile("03001234567"))
        assertEquals("+923001234567", PiiMasker.normalizePakistaniMobileE164("0300-1234567"))
        assertFalse(PiiMasker.isValidPakistaniMobile("12345"))

        assertTrue(PiiMasker.isValidCnic("35202-1234567-1"))
        assertEquals("*****-****567-1", PiiMasker.maskCnic("35202-1234567-1"))

        val redacted = PiiMasker.redactForLog("Patient 35202-1234567-1 phone +923001234567")
        assertFalse(redacted.contains("35202"))
        assertFalse(redacted.contains("3001234567"))
    }

    @Test
    fun studentNurseCannotPracticeIndependentlyOrWithoutOrder() {
        val now = 1_000_000L
        val validCred = Credential(
            id = "c1",
            professionalId = "p1",
            councilName = "PNMC",
            registrationNumberMasked = "****12",
            qualificationTitle = "BSN Student",
            verificationSource = "MANUAL",
            verifiedByStaffId = "admin1",
            verifiedAtUtc = 500_000L,
            expiresAtUtc = 2_000_000L,
            status = VerificationStatus.VERIFIED,
        )
        val ivScope = ScopePermission(
            id = "s1",
            professionalId = "p1",
            role = ProfessionalRole.STUDENT_NURSE,
            taskCode = "IV_THERAPY",
            taskDisplayName = "IV Therapy",
            authState = TaskAuthState.SUPERVISED,
            requiresClinicalOrder = true,
            requiresEquipmentCheck = true,
            requiresSupervisor = true,
            allowedTerritoryCodes = setOf("PB"),
        )

        val noOrder = ScopeAuthorisationEngine.evaluateTaskPermission(
            role = ProfessionalRole.STUDENT_NURSE,
            credentials = listOf(validCred),
            scopePermission = ivScope,
            territoryCode = "PB",
            medicationOrder = null,
            equipmentVerified = true,
            supervisorAssignedId = "sup1",
            nowUtc = now,
        )
        assertTrue(noOrder is AuthorisationDecision.Denied)

        val validOrder = MedicationOrder(
            id = "m1",
            patientId = "pat1",
            prescriberName = "Dr. Demo",
            prescriberRegNumber = "PMDC-123",
            medicationName = "Normal Saline",
            doseAndRoute = "500ml IV",
            scheduleText = "Once",
            validUntilUtc = 2_000_000L,
            isVerifiedOrder = true,
        )
        val supervisedOk = ScopeAuthorisationEngine.evaluateTaskPermission(
            role = ProfessionalRole.STUDENT_NURSE,
            credentials = listOf(validCred),
            scopePermission = ivScope,
            territoryCode = "PB",
            medicationOrder = validOrder,
            equipmentVerified = true,
            supervisorAssignedId = "sup1",
            nowUtc = now,
        )
        assertTrue(supervisedOk is AuthorisationDecision.SupervisedRequired)
    }

    @Test
    fun launchGateAndJurisdictionLicenceBlockUnapprovedServices() {
        val partialGate = ServiceLaunchGateStatus(
            activityClass = HomigoActivityClass.PHARMACY_MEDICINE,
            territoryCode = "PB",
            signedGates = setOf(LaunchGate.LEGAL_COUNSEL, LaunchGate.CLINICAL_GOVERNANCE),
        )
        assertFalse(partialGate.isLiveApproved)

        val expiredLicence = EstablishmentLicence(
            id = "lic1",
            partnerOrganisationId = "org1",
            regulatorName = "PHC",
            licenceNumber = "PHC-001",
            activityClass = HomigoActivityClass.HEALTHCARE_ESTABLISHMENT,
            territoryCode = "PB",
            issuedAtUtc = 100L,
            expiresAtUtc = 500L,
            status = VerificationStatus.VERIFIED,
            verifierStaffId = "staff1",
        )
        assertFalse(
            JurisdictionMatrix.isTerritoryActivityLicensed(
                licences = listOf(expiredLicence),
                activityClass = HomigoActivityClass.HEALTHCARE_ESTABLISHMENT,
                territoryCode = "PB",
                nowUtc = 1_000L,
            ),
        )
    }
}
