package com.example.core.audit

import com.example.core.security.PiiMasker
import com.example.domain.model.AccessLog
import com.example.domain.model.AuditEvent
import java.util.UUID

/**
 * Append-only Audit & Access logging contract.
 * Blueprint rule: "No hard deletion of clinical records or audit events through ordinary user interfaces."
 */
interface AuditTrailRecorder {
    suspend fun recordAuditEvent(event: AuditEvent)
    suspend fun recordAccessLog(log: AccessLog)
}

object AuditEventFactory {
    fun createAuditEvent(
        actorAccountId: String,
        targetPatientId: String? = null,
        entityType: String,
        entityId: String,
        action: String,
        purpose: String,
        outcome: String,
        metadata: Map<String, String> = emptyMap(),
        isDemo: Boolean,
        nowUtc: Long = System.currentTimeMillis(),
    ): AuditEvent {
        return AuditEvent(
            id = UUID.randomUUID().toString(),
            actorAccountId = actorAccountId,
            targetPatientId = targetPatientId,
            entityType = entityType,
            entityId = entityId,
            action = action,
            purpose = purpose,
            outcome = outcome,
            metadataRedacted = metadata.mapValues { PiiMasker.redactForLog(it.value) },
            timestampUtc = nowUtc,
            isDemo = isDemo,
        )
    }

    fun createAccessLog(
        actorAccountId: String,
        patientId: String,
        targetRecordId: String?,
        action: String,
        purpose: String,
        accessGrantId: String?,
        deviceSessionId: String,
        outcome: String,
        isDemo: Boolean,
        nowUtc: Long = System.currentTimeMillis(),
    ): AccessLog {
        return AccessLog(
            id = UUID.randomUUID().toString(),
            actorAccountId = actorAccountId,
            patientId = patientId,
            targetRecordId = targetRecordId,
            action = action,
            purpose = purpose,
            accessGrantId = accessGrantId,
            deviceSessionId = deviceSessionId,
            outcome = outcome,
            timestampUtc = nowUtc,
            isDemo = isDemo,
        )
    }
}
