package com.example

import android.content.Context
import androidx.room.Room
import androidx.test.core.app.ApplicationProvider
import com.example.core.audit.AuditEventFactory
import com.example.data.local.HomigoLocalDatabase
import com.example.data.local.RoomAuditTrailRecorder
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.test.runTest
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test
import org.junit.runner.RunWith
import org.robolectric.RobolectricTestRunner
import org.robolectric.annotation.Config

@RunWith(RobolectricTestRunner::class)
@Config(sdk = [35])
class ExampleRobolectricTest {

    @Test
    fun `read Homigo Care app name from context`() {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val appName = context.getString(R.string.app_name)
        assertEquals("Homigo Care", appName)
    }

    @Test
    fun `room audit trail records append-only event`() = runTest {
        val context = ApplicationProvider.getApplicationContext<Context>()
        val db = Room.inMemoryDatabaseBuilder(context, HomigoLocalDatabase::class.java)
            .allowMainThreadQueries()
            .build()
        try {
            val recorder = RoomAuditTrailRecorder(db.queuedAuditDao())
            val event = AuditEventFactory.createAuditEvent(
                actorAccountId = "test_actor",
                entityType = "PortalSession",
                entityId = "PATIENT",
                action = "PORTAL_SELECTED",
                purpose = "Unit test verification",
                outcome = "SUCCESS",
                isDemo = true,
            )
            recorder.recordAuditEvent(event)
            val saved = db.queuedAuditDao().observeRecentAudits().first()
            assertEquals(1, saved.size)
            assertEquals("PORTAL_SELECTED", saved.first().action)
            assertTrue(saved.first().isDemo)
        } finally {
            db.close()
        }
    }
}
