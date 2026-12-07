package com.example.data.local

import android.content.Context
import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import com.example.core.audit.AuditTrailRecorder
import com.example.domain.model.AccessLog
import com.example.domain.model.AuditEvent
import kotlinx.coroutines.flow.Flow
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

@Entity(tableName = "offline_drafts")
data class OfflineDraftEntity(
    @PrimaryKey val draftKey: String,
    val portalMode: String,
    val screenCode: String,
    val payloadJson: String,
    val isDemo: Boolean,
    val updatedAtUtc: Long,
)

@Entity(tableName = "queued_audit_events")
data class QueuedAuditEventEntity(
    @PrimaryKey val id: String,
    val eventType: String, // "AUDIT_EVENT" or "ACCESS_LOG"
    val actorAccountId: String,
    val patientId: String?,
    val action: String,
    val purpose: String,
    val outcome: String,
    val payloadJson: String,
    val isDemo: Boolean,
    val syncedToCloud: Boolean,
    val timestampUtc: Long,
)

@Dao
interface OfflineDraftDao {
    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDraft(draft: OfflineDraftEntity)

    @Query("SELECT * FROM offline_drafts WHERE draftKey = :draftKey LIMIT 1")
    suspend fun getDraft(draftKey: String): OfflineDraftEntity?

    @Query("SELECT * FROM offline_drafts ORDER BY updatedAtUtc DESC")
    fun observeAllDrafts(): Flow<List<OfflineDraftEntity>>

    @Query("DELETE FROM offline_drafts WHERE draftKey = :draftKey")
    suspend fun discardSubmittedDraft(draftKey: String)
}

/**
 * Append-only DAO for audit/access events.
 * Intentionally exposes NO delete methods to enforce Blueprint immutability rules.
 */
@Dao
interface QueuedAuditDao {
    @Insert(onConflict = OnConflictStrategy.IGNORE)
    suspend fun appendAudit(entity: QueuedAuditEventEntity)

    @Query("SELECT * FROM queued_audit_events ORDER BY timestampUtc DESC LIMIT 50")
    fun observeRecentAudits(): Flow<List<QueuedAuditEventEntity>>

    @Query("UPDATE queued_audit_events SET syncedToCloud = 1 WHERE id = :id")
    suspend fun markSynced(id: String)
}

@Database(
    entities = [OfflineDraftEntity::class, QueuedAuditEventEntity::class],
    version = 1,
    exportSchema = false,
)
abstract class HomigoLocalDatabase : RoomDatabase() {
    abstract fun offlineDraftDao(): OfflineDraftDao
    abstract fun queuedAuditDao(): QueuedAuditDao

    companion object {
        @Volatile
        private var instance: HomigoLocalDatabase? = null

        fun getInstance(context: Context): HomigoLocalDatabase {
            return instance ?: synchronized(this) {
                instance ?: Room.databaseBuilder(
                    context.applicationContext,
                    HomigoLocalDatabase::class.java,
                    "homigo_care_offline.db",
                ).build().also { instance = it }
            }
        }
    }
}

class RoomAuditTrailRecorder(
    private val auditDao: QueuedAuditDao,
) : AuditTrailRecorder {
    override suspend fun recordAuditEvent(event: AuditEvent) {
        val metadataJson = Json.encodeToString(event.metadataRedacted)
        auditDao.appendAudit(
            QueuedAuditEventEntity(
                id = event.id,
                eventType = "AUDIT_EVENT",
                actorAccountId = event.actorAccountId,
                patientId = event.targetPatientId,
                action = event.action,
                purpose = event.purpose,
                outcome = event.outcome,
                payloadJson = metadataJson,
                isDemo = event.isDemo,
                syncedToCloud = false,
                timestampUtc = event.timestampUtc,
            ),
        )
    }

    override suspend fun recordAccessLog(log: AccessLog) {
        val summaryJson = Json.encodeToString(
            mapOf(
                "recordId" to (log.targetRecordId ?: ""),
                "grantId" to (log.accessGrantId ?: ""),
                "sessionId" to log.deviceSessionId,
            ),
        )
        auditDao.appendAudit(
            QueuedAuditEventEntity(
                id = log.id,
                eventType = "ACCESS_LOG",
                actorAccountId = log.actorAccountId,
                patientId = log.patientId,
                action = log.action,
                purpose = log.purpose,
                outcome = log.outcome,
                payloadJson = summaryJson,
                isDemo = log.isDemo,
                syncedToCloud = false,
                timestampUtc = log.timestampUtc,
            ),
        )
    }
}
