package com.example.navigation

import com.example.core.state.PortalMode
import kotlinx.serialization.Serializable

/**
 * Type-safe Navigation Compose route keys.
 * Strictly separates Patient and Professional portals.
 */
@Serializable
data object PortalGatewayRoute

// --- Phase 2: Patient Auth & Identity Gate (PA-01..PA-05) ---
@Serializable
data object PatientSplashLanguageRoute // PA-01

@Serializable
data object PatientWelcomeOnboardingRoute // PA-02

@Serializable
data object PatientAccountCreationRoute // PA-03

@Serializable
data object PatientOtpVerificationRoute // PA-04

@Serializable
data object PatientIdentityVerificationRoute // PA-05

@Serializable
data object PatientFoundationRoute

// --- Phase 2: Professional Auth & Identity Gate (PR-01..PR-04) ---
@Serializable
data object ProSplashLoginRoute // PR-01

@Serializable
data object ProRegistrationRoute // PR-02

@Serializable
data object ProRoleSelectionRoute // PR-03

@Serializable
data object ProIdentityProfileRoute // PR-04

@Serializable
data object ProfessionalFoundationRoute

@Serializable
data object DesignSystemAuditRoute

/**
 * Enforces PR-01 safeguard:
 * "Do not allow patient demo credentials to enter professional workspace."
 */
object PortalSessionIsolationGuard {
    fun canEnterPortal(
        registeredPortals: List<String>,
        targetPortal: PortalMode,
    ): Boolean {
        if (registeredPortals.isEmpty()) return true
        val targetName = when (targetPortal) {
            PortalMode.PATIENT -> "PATIENT"
            PortalMode.PROFESSIONAL -> "PROFESSIONAL"
            PortalMode.UNSELECTED -> return true
        }
        return registeredPortals.contains(targetName)
    }

    fun canEnterPortal(
        sessionPortal: PortalMode,
        targetPortal: PortalMode,
    ): Boolean {
        if (sessionPortal == PortalMode.UNSELECTED) return true
        return sessionPortal == targetPortal
    }
}
