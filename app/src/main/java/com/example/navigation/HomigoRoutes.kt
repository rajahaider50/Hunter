package com.example.navigation

import com.example.core.state.PortalMode
import kotlinx.serialization.Serializable

/**
 * Type-safe Navigation Compose route keys.
 * Strictly separates PatientGraph and ProfessionalGraph portals.
 */
@Serializable
data object PortalGatewayRoute

@Serializable
data object PatientFoundationRoute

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
        sessionPortal: PortalMode,
        targetPortal: PortalMode,
    ): Boolean {
        if (sessionPortal == PortalMode.UNSELECTED) return true
        return sessionPortal == targetPortal
    }
}
