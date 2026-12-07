package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.audit.AuditEventFactory
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BilingualText
import com.example.core.state.ActiveScreenContext
import com.example.core.state.EnvironmentMode
import com.example.core.state.HomigoUiState
import com.example.core.state.PortalMode
import com.example.data.local.HomigoLocalDatabase
import com.example.data.local.HomigoPreferencesStore
import com.example.data.local.QueuedAuditEventEntity
import com.example.data.local.RoomAuditTrailRecorder
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

enum class Phase1PreviewStateOption {
    SUCCESS,
    LOADING,
    VALIDATION_ERROR,
    PERMISSION_DENIED,
    OFFLINE_RETRY,
    EMPTY,
    EXPIRED_UNAUTHORISED,
}

data class FoundationShellData(
    val selectedLanguage: AppLanguage,
    val activePortal: PortalMode,
    val environmentMode: EnvironmentMode,
    val consentAccepted: Boolean,
    val samplePhoneInput: String,
    val recentAuditCount: Int,
    val recentAudits: List<QueuedAuditEventEntity>,
    val activePreviewState: Phase1PreviewStateOption,
)

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsStore = HomigoPreferencesStore(application)
    private val localDb = HomigoLocalDatabase.getInstance(application)
    private val auditRecorder = RoomAuditTrailRecorder(localDb.queuedAuditDao())

    private val consentAccepted = MutableStateFlow(false) // Blueprint rule: never pre-ticked
    private val samplePhoneInput = MutableStateFlow("")
    private val previewStateOption = MutableStateFlow(Phase1PreviewStateOption.SUCCESS)

    val languageFlow: StateFlow<AppLanguage> = prefsStore.preferencesFlow
        .combine(MutableStateFlow(Unit)) { prefs, _ -> prefs.language }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), AppLanguage.ENGLISH)

    val screenContextFlow: StateFlow<ActiveScreenContext> = prefsStore.preferencesFlow
        .combine(MutableStateFlow(Unit)) { prefs, _ ->
            ActiveScreenContext(
                portalMode = prefs.lastPortalMode,
                environmentMode = EnvironmentMode.DEMO_SANDBOX,
                activeProfileName = when (prefs.lastPortalMode) {
                    PortalMode.PATIENT -> "Demo Patient"
                    PortalMode.PROFESSIONAL -> "Demo Professional"
                    PortalMode.UNSELECTED -> "Guest"
                },
                activeRoleBadge = when (prefs.lastPortalMode) {
                    PortalMode.PATIENT -> "Patient Portal"
                    PortalMode.PROFESSIONAL -> "Pro & Partner Portal"
                    PortalMode.UNSELECTED -> null
                },
            )
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), ActiveScreenContext())

    val uiState: StateFlow<HomigoUiState<FoundationShellData>> = combine(
        prefsStore.preferencesFlow,
        localDb.queuedAuditDao().observeRecentAudits(),
        consentAccepted,
        samplePhoneInput,
        previewStateOption,
    ) { prefs, audits, consent, phone, stateOption ->
        val data = FoundationShellData(
            selectedLanguage = prefs.language,
            activePortal = prefs.lastPortalMode,
            environmentMode = EnvironmentMode.DEMO_SANDBOX,
            consentAccepted = consent,
            samplePhoneInput = phone,
            recentAuditCount = audits.size,
            recentAudits = audits.take(5),
            activePreviewState = stateOption,
        )

        when (stateOption) {
            Phase1PreviewStateOption.SUCCESS -> HomigoUiState.Success(data)
            Phase1PreviewStateOption.LOADING -> HomigoUiState.Loading()
            Phase1PreviewStateOption.VALIDATION_ERROR -> HomigoUiState.ValidationError(
                draftData = data,
                fieldErrors = mapOf(
                    "phone" to BilingualText(
                        "Enter a valid Pakistani mobile number (+92 3XX XXXXXXX).",
                        "درست پاکستانی موبائل نمبر درج کریں (+92 3XX XXXXXXX)۔",
                    ),
                ),
                bannerMessage = BilingualText(
                    "Please resolve highlighted validation errors. Your draft is preserved.",
                    "براہ کرم نشاندہی شدہ غلطیاں درست کریں۔ آپ کا مسودہ محفوظ ہے۔",
                ),
            )
            Phase1PreviewStateOption.PERMISSION_DENIED -> HomigoUiState.PermissionDenied(
                permissionName = BilingualText("Location Permission", "لوکیشن کی اجازت"),
                reason = BilingualText(
                    "Location is only requested during active booking or trip delivery. You can enter your address manually instead.",
                    "لوکیشن صرف فعال بکنگ یا وزٹ کے دوران استعمال ہوتی ہے۔ آپ دستی پتہ بھی درج کر سکتے ہیں۔",
                ),
                fallbackLabel = BilingualText("Use Manual Address", "دستی پتہ استعمال کریں"),
            )
            Phase1PreviewStateOption.OFFLINE_RETRY -> HomigoUiState.OfflineRetry(cachedOrDraftData = data)
            Phase1PreviewStateOption.EMPTY -> HomigoUiState.Empty(
                title = BilingualText("No records in this view yet", "ابھی کوئی ریکارڈ موجود نہیں"),
                description = BilingualText(
                    "Verified bookings, credentials, and Health Passport items will appear here once Phase 2+ flows are active.",
                    "فیز 2 کے بعد تصدیق شدہ بکنگ، اسناد اور ہیلتھ پاسپورٹ ریکارڈ یہاں نظر آئیں گے۔",
                ),
                primaryActionLabel = BilingualText("Return to Live View", "واپس جائیں"),
            )
            Phase1PreviewStateOption.EXPIRED_UNAUTHORISED -> HomigoUiState.ExpiredUnauthorised(
                reason = BilingualText(
                    "Your verification session or access grant has expired. Re-authenticate to protect patient records.",
                    "آپ کا سیشن یا رسائی کی میعاد ختم ہو گئی ہے۔ مریض کے ریکارڈ کی حفاظت کے لیے دوبارہ تصدیق کریں۔",
                ),
                safeNextActionLabel = BilingualText("Reset to Active Session", "سیشن بحال کریں"),
            )
        }
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = HomigoUiState.Loading(),
    )

    fun setLanguage(language: AppLanguage) {
        viewModelScope.launch {
            prefsStore.setLanguage(language)
            auditRecorder.recordAuditEvent(
                AuditEventFactory.createAuditEvent(
                    actorAccountId = "phase1_demo_user",
                    entityType = "AccountPreferences",
                    entityId = "language",
                    action = "LANGUAGE_CHANGED",
                    purpose = "User localisation preference (${language.code})",
                    outcome = "SUCCESS",
                    isDemo = true,
                ),
            )
        }
    }

    fun selectPortal(portalMode: PortalMode) {
        viewModelScope.launch {
            prefsStore.setPortalMode(portalMode)
            auditRecorder.recordAuditEvent(
                AuditEventFactory.createAuditEvent(
                    actorAccountId = "phase1_demo_user",
                    entityType = "PortalSession",
                    entityId = portalMode.name,
                    action = "PORTAL_SELECTED",
                    purpose = "Isolated workspace entry",
                    outcome = "SUCCESS",
                    isDemo = true,
                ),
            )
        }
    }

    fun updateConsentAccepted(accepted: Boolean) {
        consentAccepted.value = accepted
    }

    fun updateSamplePhone(phone: String) {
        samplePhoneInput.value = phone
    }

    fun selectPreviewState(option: Phase1PreviewStateOption) {
        previewStateOption.value = option
    }

    fun resetPreviewState() {
        previewStateOption.value = Phase1PreviewStateOption.SUCCESS
    }
}
