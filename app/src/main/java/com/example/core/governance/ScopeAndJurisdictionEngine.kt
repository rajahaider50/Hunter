package com.example.core.governance

import com.example.domain.model.Credential
import com.example.domain.model.EstablishmentLicence
import com.example.domain.model.HomigoActivityClass
import com.example.domain.model.MedicationOrder
import com.example.domain.model.ProfessionalRole
import com.example.domain.model.ScopePermission
import com.example.domain.model.TaskAuthState
import com.example.domain.model.VerificationStatus

/**
 * 6-Gate Launch Sign-Off Enforcement (Blueprint Section: Launch gates and sign-off checklist).
 * No service goes live in PRODUCTION unless all 6 gates are signed off.
 */
enum class LaunchGate {
    LEGAL_COUNSEL,
    CLINICAL_GOVERNANCE,
    CREDENTIAL_VERIFICATION,
    SECURITY_LEAD,
    OPERATIONS_READINESS,
    FINANCE_AND_INSURANCE,
}

data class ServiceLaunchGateStatus(
    val activityClass: HomigoActivityClass,
    val territoryCode: String,
    val signedGates: Set<LaunchGate>,
) {
    val isLiveApproved: Boolean
        get() = signedGates.containsAll(LaunchGate.entries)
}

sealed interface AuthorisationDecision {
    data object Authorised : AuthorisationDecision
    data class SupervisedRequired(val supervisorIdRequired: Boolean = true) : AuthorisationDecision
    data class Denied(val reasonCode: String, val explanation: String) : AuthorisationDecision
}

/**
 * Enforces Blueprint rule:
 * "No clinical task based only on a job title. Task permission requires verified credential,
 * competency, scope, order where needed, equipment and emergency readiness."
 */
object ScopeAuthorisationEngine {
    fun evaluateTaskPermission(
        role: ProfessionalRole,
        credentials: List<Credential>,
        scopePermission: ScopePermission?,
        territoryCode: String,
        medicationOrder: MedicationOrder? = null,
        equipmentVerified: Boolean = true,
        supervisorAssignedId: String? = null,
        nowUtc: Long,
    ): AuthorisationDecision {
        val activeVerifiedCredential = credentials.any { cred ->
            cred.status == VerificationStatus.VERIFIED &&
                (cred.expiresAtUtc == null || cred.expiresAtUtc > nowUtc)
        }
        if (!activeVerifiedCredential) {
            return AuthorisationDecision.Denied(
                reasonCode = "CREDENTIAL_UNVERIFIED_OR_EXPIRED",
                explanation = "Active verified credential is required; pending or expired credentials auto-disable tasks.",
            )
        }

        if (scopePermission == null || scopePermission.authState == TaskAuthState.NOT_AUTHORISED) {
            return AuthorisationDecision.Denied(
                reasonCode = "TASK_NOT_AUTHORISED",
                explanation = "Role title (${role.displayName}) alone does not authorise this task.",
            )
        }

        if (!scopePermission.allowedTerritoryCodes.contains(territoryCode)) {
            return AuthorisationDecision.Denied(
                reasonCode = "OUTSIDE_TERRITORY",
                explanation = "Task is not authorised in territory $territoryCode.",
            )
        }

        if (scopePermission.requiresClinicalOrder) {
            val validOrder = medicationOrder != null &&
                medicationOrder.isVerifiedOrder &&
                medicationOrder.validUntilUtc > nowUtc
            if (!validOrder) {
                return AuthorisationDecision.Denied(
                    reasonCode = "MISSING_VALID_ORDER",
                    explanation = "A current, lawful clinical order is mandatory before performing this task.",
                )
            }
        }

        if (scopePermission.requiresEquipmentCheck && !equipmentVerified) {
            return AuthorisationDecision.Denied(
                reasonCode = "EQUIPMENT_NOT_VERIFIED",
                explanation = "Required equipment safety and setup check is incomplete.",
            )
        }

        if (role.requiresSupervision || scopePermission.authState == TaskAuthState.SUPERVISED || scopePermission.requiresSupervisor) {
            if (supervisorAssignedId.isNullOrBlank()) {
                return AuthorisationDecision.Denied(
                    reasonCode = "SUPERVISOR_REQUIRED",
                    explanation = "Supervised role/task requires an assigned active clinical supervisor.",
                )
            }
            return AuthorisationDecision.SupervisedRequired(supervisorIdRequired = true)
        }

        return AuthorisationDecision.Authorised
    }
}

/**
 * Jurisdiction & HCE Licence Engine:
 * Ensures city/province HCE licence (IHRA in ICT, PHC in Punjab, DRAP for pharmacy/devices) is valid.
 */
object JurisdictionMatrix {
    fun isTerritoryActivityLicensed(
        licences: List<EstablishmentLicence>,
        activityClass: HomigoActivityClass,
        territoryCode: String,
        nowUtc: Long,
    ): Boolean {
        return licences.any { licence ->
            licence.activityClass == activityClass &&
                licence.territoryCode == territoryCode &&
                licence.status == VerificationStatus.VERIFIED &&
                licence.expiresAtUtc > nowUtc
        }
    }
}
