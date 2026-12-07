package com.example.data.remote

import android.content.Context
import android.util.Log
import com.example.R
import com.example.core.i18n.BilingualText
import com.example.core.security.PiiMasker
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.FirebaseFirestoreException

enum class FirestoreOperationType {
    READ,
    WRITE,
    QUERY,
    BOOTSTRAP,
}

/**
 * Central Firebase accessor for HOMIGO CARE.
 * Strictly connects ONLY to the provisioned Enterprise database ID from R.string.firestore_database_id.
 */
object FirebaseProvider {
    private const val TAG = "HomigoFirebase"

    fun firestore(context: Context): FirebaseFirestore {
        val dbId = context.getString(R.string.firestore_database_id)
        return FirebaseFirestore.getInstance(dbId)
    }

    fun auth(): FirebaseAuth = FirebaseAuth.getInstance()

    fun unwrapFirestoreException(throwable: Throwable): FirebaseFirestoreException? {
        return generateSequence(throwable) { it.cause }
            .filterIsInstance<FirebaseFirestoreException>()
            .firstOrNull()
    }

    fun handleFirestoreError(
        error: Throwable,
        operation: FirestoreOperationType,
        path: String,
    ): BilingualText {
        val firestoreException = unwrapFirestoreException(error)
        val safeMessage = PiiMasker.redactForLog(error.message ?: error.javaClass.simpleName)
        Log.w(TAG, "Firestore $operation failed at [$path]: code=${firestoreException?.code} msg=$safeMessage")

        return when (firestoreException?.code) {
            FirebaseFirestoreException.Code.PERMISSION_DENIED -> BilingualText(
                en = "Access denied by server security policy. Confirm you are signed in to the matching portal.",
                ur = "سیکیورٹی پالیسی کے تحت رسائی مسترد کر دی گئی۔ درست پورٹل میں لاگ ان کی تصدیق کریں۔",
            )
            FirebaseFirestoreException.Code.UNAVAILABLE,
            FirebaseFirestoreException.Code.DEADLINE_EXCEEDED -> BilingualText(
                en = "Cloud service temporarily unreachable. Your draft is saved locally; tap Retry to sync.",
                ur = "کلاؤڈ سروس عارضی طور پر دستیاب نہیں۔ آپ کا مسودہ مقامی طور پر محفوظ ہے۔",
            )
            FirebaseFirestoreException.Code.UNAUTHENTICATED -> BilingualText(
                en = "Your session expired. Please sign in again to continue.",
                ur = "آپ کا سیشن ختم ہو گیا ہے۔ جاری رکھنے کے لیے دوبارہ لاگ ان کریں۔",
            )
            else -> BilingualText(
                en = "Unable to sync cloud records right now. Your input remains preserved.",
                ur = "اس وقت ریکارڈ سنک نہیں ہو سکا۔ آپ کا ڈیٹا محفوظ ہے۔",
            )
        }
    }
}
