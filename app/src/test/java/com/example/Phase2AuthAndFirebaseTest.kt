package com.example

import android.content.Context
import androidx.test.core.app.ApplicationProvider
import com.example.core.security.PiiMasker
import com.example.core.state.PortalMode
import com.example.data.remote.FirestoreAccountDto
import com.example.data.remote.FirestoreAuditEventDto
import com.example.data.remote.FirestoreConsentRecordDto
import com.example.data.remote.FirestorePatientProfileDto
import com.example.data.remote.FirestoreProfessionalProfileDto
import com.example.navigation.PortalSessionIsolationGuard
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class Phase2AuthAndFirebaseTest {

    @Test
    fun namedDatabaseConfigIsPresentAndNotDefault() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val dbId = context.getString(R.string.firestore_database_id)
        assertTrue(dbId.isNotBlank())
        assertFalse(dbId == "(default)")
        assertEquals("ai-studio-android-homigoca-77c1f44a-35ee-4390-9f30-238ba44656d6", dbId)
    }

    @Test
    fun portalIsolationPreventsPatientSessionEnteringProWorkspace() {
        assertTrue(PortalSessionIsolationGuard.canEnterPortal(listOf("PATIENT"), PortalMode.PATIENT))
        assertFalse(PortalSessionIsolationGuard.canEnterPortal(listOf("PATIENT"), PortalMode.PROFESSIONAL))
        assertTrue(PortalSessionIsolationGuard.canEnterPortal(listOf("PATIENT", "PROFESSIONAL"), PortalMode.PROFESSIONAL))
    }

    @Test
    fun firestoreDtoMapsExcludeDocumentIdAndNullsAndAvoidIsPrefix() {
        val accountMap = FirestoreAccountDto(
            uid = "u_123",
            portalMode = "PATIENT",
            activePortal = "PATIENT",
            registeredPortals = listOf("PATIENT"),
            displayName = "Ayesha Khan",
            email = null,
            phoneE164Masked = null,
            phoneChannel = "SMS",
            phoneVerificationMode = "DEMO_SIMULATED",
            identityStatus = "NOT_SUBMITTED",
            languageCode = "en",
            environmentMode = "DEMO",
        ).toCreateMap()
        assertFalse(accountMap.containsKey("id"))
        assertFalse(accountMap.containsKey("email"))
        assertFalse(accountMap.containsKey("phoneE164Masked"))

        val patientMap = FirestorePatientProfileDto(
            ownerAccountUid = "u_123",
            fullName = "Ayesha Khan",
        ).toCreateMap()
        assertFalse(patientMap.containsKey("id"))
        assertTrue(patientMap.containsKey("passportReady"))
        assertFalse(patientMap.containsKey("isPassportReady"))

        val proMap = FirestoreProfessionalProfileDto(
            ownerAccountUid = "pro_1",
            legalName = "Sana Tariq",
            realFacePhotoAttached = true,
        ).toCreateMap()
        assertFalse(proMap.containsKey("id"))
        assertTrue(proMap.containsKey("realFacePhotoAttached"))
        assertFalse(proMap.containsKey("isRealFacePhotoAttached"))

        val consentMap = FirestoreConsentRecordDto(
            accountUid = "u_123",
            category = "TERMS_OF_SERVICE",
            granted = true,
        ).toCreateMap()
        assertFalse(consentMap.containsKey("id"))
        assertEquals(true, consentMap["granted"])

        val auditMap = FirestoreAuditEventDto(
            actorUid = "u_123",
            portalMode = "PATIENT",
            action = "TEST",
            screenId = "PA-03",
            targetEntity = "accounts/u_123",
        ).toCreateMap()
        assertFalse(auditMap.containsKey("id"))
        assertTrue(auditMap.containsKey("demoRecord"))
    }

    @Test
    fun cnicAndPakistaniPhoneValidationAndMaskingWork() {
        assertTrue(PiiMasker.isValidCnic("61101-1234567-1"))
        assertEquals("*****-****567-1", PiiMasker.maskCnic("6110112345671"))
        assertEquals("+923001234567", PiiMasker.normalizePakistaniMobileE164("0300-1234567"))
    }
}
