package com.example.ui.auth

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BilingualText
import com.example.core.security.PiiMasker
import com.example.core.state.ActiveScreenContext
import com.example.core.state.EnvironmentMode
import com.example.core.state.HomigoUiState
import com.example.core.state.PortalMode
import com.example.data.local.HomigoLocalDatabase
import com.example.data.local.HomigoPreferencesStore
import com.example.data.local.RoomAuditTrailRecorder
import com.example.data.remote.BootstrapStatus
import com.example.data.remote.FirestoreAccountDto
import com.example.data.remote.FirestorePatientProfileDto
import com.example.data.remote.FirestoreProfessionalProfileDto
import com.example.data.remote.FirestoreServiceZoneDto
import com.example.data.remote.GoogleCredentialAuthClient
import com.example.data.remote.GoogleSignInOutcome
import com.example.data.remote.HomigoAuthAndIdentityRepository
import com.example.data.remote.IdempotentFirestoreInitializer
import com.example.data.remote.RemoteResource
import com.example.domain.model.ConsentPurpose
import com.example.domain.model.ProfessionalRole
import com.example.navigation.PortalSessionIsolationGuard
import com.google.firebase.auth.FirebaseUser
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.delay
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

enum class PhoneChannelOption(val apiValue: String, val label: BilingualText) {
    SMS("SMS", BilingualText("SMS", "ایس ایم ایس")),
    WHATSAPP("WHATSAPP", BilingualText("WhatsApp", "واٹس ایپ")),
}

enum class AgeBandOption(val apiValue: String, val label: BilingualText) {
    ADULT("ADULT", BilingualText("Adult (18+ Self-Managed)", "بالغ (18+ خود مختار)")),
    MINOR_WITH_GUARDIAN("MINOR_WITH_GUARDIAN", BilingualText("Under 18 (Legal Guardian Required)", "کم عمر (قانونی سرپرست درکار)")),
}

data class Phase2AuthDraftState(
    val isSigningIn: Boolean = false,
    val isSubmitting: Boolean = false,
    val browseDemoMode: Boolean = false,
    val portalIsolationBlockedMessage: BilingualText? = null,
    val authBannerMessage: BilingualText? = null,
    val authSuccessMessage: BilingualText? = null,
    val bootstrapStatus: BootstrapStatus? = null,
    // Patient account creation (PA-03)
    val patientFullName: String = "",
    val patientPhone: String = "",
    val patientPhoneChannel: PhoneChannelOption = PhoneChannelOption.SMS,
    val patientOptionalEmail: String = "",
    val patientAgeBand: AgeBandOption = AgeBandOption.ADULT,
    // Granular unbundled consents (NONE pre-ticked per Blueprint Section 4)
    val consentTerms: Boolean = false,
    val consentHealthRecords: Boolean = false,
    val consentCareDelivery: Boolean = false,
    val consentEssentialNotifications: Boolean = false,
    val consentMarketingOptional: Boolean = false,
    // OTP step (PA-04) - explicitly DEMO_SIMULATED
    val otpCodeInput: String = "",
    val otpDemoExpectedCode: String = "482910",
    val otpResendSecondsRemaining: Int = 0,
    val otpAttemptsCount: Int = 0,
    val otpVerifiedDemo: Boolean = false,
    // Identity step (PA-05)
    val cnicInput: String = "",
    val cnicFrontUriHint: String? = null,
    val cnicBackUriHint: String? = null,
    val patientIdentitySubmitted: Boolean = false,
    // Professional registration & identity (PR-01..PR-04)
    val proLegalName: String = "",
    val proPhone: String = "",
    val proEmail: String = "",
    val proConsentTerms: Boolean = false,
    val proSelectedRoles: Set<ProfessionalRole> = emptySet(),
    val proFacePhotoUriHint: String? = null,
    val proPrivateAddress: String = "",
    val proServiceZones: Set<String> = setOf("ICT-ISB"),
    val proSpokenLanguages: Set<String> = setOf("en", "ur"),
    val proYearsExperience: String = "3",
    val proBioSummary: String = "",
    val proOnboardingSaved: Boolean = false,
    val fieldErrors: Map<String, BilingualText> = emptyMap(),
)

@OptIn(ExperimentalCoroutinesApi::class)
class Phase2AuthViewModel(application: Application) : AndroidViewModel(application) {
    private val prefsStore = HomigoPreferencesStore(application)
    private val localDb = HomigoLocalDatabase.getInstance(application)
    private val roomAudit = RoomAuditTrailRecorder(localDb.queuedAuditDao())
    private val googleClient = GoogleCredentialAuthClient(application)
    private val repository = HomigoAuthAndIdentityRepository(application, roomAudit)
    private val dbInitializer = IdempotentFirestoreInitializer(application)

    private val _draft = MutableStateFlow(Phase2AuthDraftState())
    val draft: StateFlow<Phase2AuthDraftState> = _draft.asStateFlow()

    val currentUser: StateFlow<FirebaseUser?> = repository.observeAuthUser()
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), null)

    val remoteAccount: StateFlow<RemoteResource<FirestoreAccountDto?>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(RemoteResource.Data(null))
            else repository.observeAccount(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemoteResource.Data(null))

    val remotePatients: StateFlow<RemoteResource<List<FirestorePatientProfileDto>>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(RemoteResource.Data(emptyList()))
            else repository.observePatientProfiles(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemoteResource.Data(emptyList()))

    val remoteProfessional: StateFlow<RemoteResource<FirestoreProfessionalProfileDto?>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(RemoteResource.Data(null))
            else repository.observeProfessionalProfile(user.uid)
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemoteResource.Data(null))

    val remoteServiceZones: StateFlow<RemoteResource<List<FirestoreServiceZoneDto>>> = currentUser
        .flatMapLatest { user ->
            if (user == null) flowOf(RemoteResource.Data(emptyList()))
            else repository.observeServiceZones()
        }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5_000), RemoteResource.Data(emptyList()))

    private var lastInitializedUid: String? = null

    init {
        viewModelScope.launch {
            currentUser.collect { user ->
                if (user != null && user.uid != lastInitializedUid) {
                    lastInitializedUid = user.uid
                    runIdempotentBootstrap()
                    prefillFromFirebaseUser(user)
                } else if (user == null) {
                    lastInitializedUid = null
                }
            }
        }
    }

    private fun prefillFromFirebaseUser(user: FirebaseUser) {
        _draft.update { state ->
            state.copy(
                patientFullName = state.patientFullName.ifBlank { user.displayName.orEmpty() },
                patientOptionalEmail = state.patientOptionalEmail.ifBlank { user.email.orEmpty() },
                proLegalName = state.proLegalName.ifBlank { user.displayName.orEmpty() },
                proEmail = state.proEmail.ifBlank { user.email.orEmpty() },
                browseDemoMode = false,
            )
        }
    }

    fun runIdempotentBootstrap() {
        viewModelScope.launch {
            val result = dbInitializer.ensureInitialized()
            result.onSuccess { status ->
                _draft.update { it.copy(bootstrapStatus = status) }
            }
        }
    }

    fun setBrowseDemoMode(enabled: Boolean, portalMode: PortalMode = PortalMode.PATIENT) {
        viewModelScope.launch {
            prefsStore.setPortalMode(portalMode)
            _draft.update {
                it.copy(
                    browseDemoMode = enabled,
                    authBannerMessage = null,
                    portalIsolationBlockedMessage = null,
                )
            }
            repository.appendAuditEvent(
                portalMode = portalMode,
                action = "DEMO_BROWSE_ENTERED",
                screenId = "PA-02",
                targetEntity = "demo_sandbox",
                outcome = "SUCCESS",
            )
        }
    }

    fun signInWithGoogleForPortal(
        activityContext: Context,
        targetPortal: PortalMode,
        language: AppLanguage,
        allowCrossPortalRegistration: Boolean = false,
        onSuccess: () -> Unit = {},
    ) {
        viewModelScope.launch {
            _draft.update {
                it.copy(
                    isSigningIn = true,
                    authBannerMessage = null,
                    portalIsolationBlockedMessage = null,
                    fieldErrors = emptyMap(),
                )
            }
            when (val outcome = googleClient.signInWithGoogle(activityContext)) {
                is GoogleSignInOutcome.Success -> {
                    prefsStore.setPortalMode(targetPortal)
                    val existingAccount = (remoteAccount.value as? RemoteResource.Data)?.value
                    val canEnter = existingAccount == null ||
                        allowCrossPortalRegistration ||
                        PortalSessionIsolationGuard.canEnterPortal(existingAccount.registeredPortals, targetPortal)

                    if (!canEnter && targetPortal == PortalMode.PROFESSIONAL) {
                        _draft.update {
                            it.copy(
                                isSigningIn = false,
                                portalIsolationBlockedMessage = BilingualText(
                                    en = "This Google account is currently registered strictly in the Patient Portal. Complete separate Professional registration below to keep patient and clinical profiles isolated.",
                                    ur = "یہ گوگل اکاؤنٹ فی الحال صرف مریض پورٹل میں رجسٹرڈ ہے۔ طبی ماہر پورٹل کے لیے نیچے الگ پروفیشنل رجسٹریشن مکمل کریں۔",
                                ),
                            )
                        }
                        repository.appendAuditEvent(
                            portalMode = targetPortal,
                            action = "CROSS_PORTAL_BLOCKED",
                            screenId = "PR-01",
                            targetEntity = "accounts/${outcome.user.uid}",
                            outcome = "DENIED",
                        )
                    } else {
                        runIdempotentBootstrap()
                        repository.upsertAccountForPortal(
                            portalMode = targetPortal,
                            displayName = outcome.user.displayName ?: "Homigo User",
                            email = outcome.user.email,
                            phoneE164 = null,
                            phoneChannel = "NONE",
                            ageBand = null,
                            language = language,
                            allowPortalRegistrationAppend = allowCrossPortalRegistration,
                        )
                        _draft.update {
                            it.copy(
                                isSigningIn = false,
                                browseDemoMode = false,
                                authSuccessMessage = BilingualText(
                                    en = "Signed in securely via Google (${outcome.user.email ?: outcome.user.uid.take(8)}).",
                                    ur = "گوگل اکاؤنٹ کے ذریعے محفوظ لاگ ان مکمل ہو گیا۔",
                                ),
                            )
                        }
                        onSuccess()
                    }
                }
                is GoogleSignInOutcome.Cancelled -> {
                    _draft.update { it.copy(isSigningIn = false) }
                }
                is GoogleSignInOutcome.Failure -> {
                    _draft.update {
                        it.copy(
                            isSigningIn = false,
                            authBannerMessage = outcome.message,
                        )
                    }
                }
            }
        }
    }

    fun signOutSafely(onSignedOut: () -> Unit = {}) {
        viewModelScope.launch {
            googleClient.signOutSafely()
            prefsStore.setPortalMode(PortalMode.UNSELECTED)
            lastInitializedUid = null
            _draft.value = Phase2AuthDraftState()
            onSignedOut()
        }
    }

    // --- PA-03 Patient Account Creation Mutators & Validation ---

    fun updatePatientField(
        fullName: String? = null,
        phone: String? = null,
        channel: PhoneChannelOption? = null,
        email: String? = null,
        ageBand: AgeBandOption? = null,
        terms: Boolean? = null,
        healthRecords: Boolean? = null,
        careDelivery: Boolean? = null,
        essentialNotifs: Boolean? = null,
        marketingOpt: Boolean? = null,
    ) {
        _draft.update { current ->
            current.copy(
                patientFullName = fullName ?: current.patientFullName,
                patientPhone = phone ?: current.patientPhone,
                patientPhoneChannel = channel ?: current.patientPhoneChannel,
                patientOptionalEmail = email ?: current.patientOptionalEmail,
                patientAgeBand = ageBand ?: current.patientAgeBand,
                consentTerms = terms ?: current.consentTerms,
                consentHealthRecords = healthRecords ?: current.consentHealthRecords,
                consentCareDelivery = careDelivery ?: current.consentCareDelivery,
                consentEssentialNotifications = essentialNotifs ?: current.consentEssentialNotifications,
                consentMarketingOptional = marketingOpt ?: current.consentMarketingOptional,
                fieldErrors = emptyMap(),
                authBannerMessage = null,
            )
        }
    }

    fun submitPatientAccountCreation(language: AppLanguage, onProceedToOtp: () -> Unit) {
        val state = _draft.value
        val errors = mutableMapOf<String, BilingualText>()

        if (currentUser.value == null) {
            errors["googleAuth"] = BilingualText(
                en = "Sign in with Google above first to bind a live authenticated Firebase session.",
                ur = "لائیو سیشن کے لیے پہلے اوپر گوگل سائن ان مکمل کریں۔",
            )
        }
        if (state.patientFullName.trim().length < 2) {
            errors["fullName"] = BilingualText(
                en = "Enter patient's legal full name (minimum 2 characters).",
                ur = "مریض کا مکمل قانونی نام درج کریں۔",
            )
        }
        val normalizedPhone = PiiMasker.normalizePakistaniMobileE164(state.patientPhone)
        if (normalizedPhone == null) {
            errors["phone"] = BilingualText(
                en = "Enter a valid Pakistani mobile number (+92 3XX XXXXXXX or 03XX XXXXXXX).",
                ur = "درست پاکستانی موبائل نمبر درج کریں (+92 3XX XXXXXXX)۔",
            )
        }
        if (!state.consentTerms || !state.consentHealthRecords || !state.consentCareDelivery) {
            errors["consents"] = BilingualText(
                en = "Please review and individually accept the 3 required core consents (Marketing remains optional).",
                ur = "براہ کرم 3 لازمی رضامندیاں الگ الگ منتخب کریں (مارکیٹنگ اختیاری ہے)۔",
            )
        }

        if (errors.isNotEmpty()) {
            _draft.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _draft.update { it.copy(isSubmitting = true, authBannerMessage = null) }
            val upsertResult = repository.upsertAccountForPortal(
                portalMode = PortalMode.PATIENT,
                displayName = state.patientFullName.trim(),
                email = state.patientOptionalEmail.trim().takeIf { it.isNotBlank() },
                phoneE164 = normalizedPhone,
                phoneChannel = state.patientPhoneChannel.apiValue,
                ageBand = state.patientAgeBand.apiValue,
                language = language,
            )
            if (upsertResult.isFailure) {
                _draft.update {
                    it.copy(
                        isSubmitting = false,
                        authBannerMessage = BilingualText(
                            en = "Unable to save account details to Firestore. Your draft is preserved.",
                            ur = "اکاؤنٹ کلاؤڈ پر محفوظ نہ ہو سکا۔ آپ کا مسودہ محفوظ ہے۔",
                        ),
                    )
                }
                return@launch
            }

            repository.recordUnbundledConsents(
                decisions = mapOf(
                    "TERMS_OF_SERVICE" to state.consentTerms,
                    "HEALTH_RECORD_PROCESSING" to state.consentHealthRecords,
                    "CARE_DELIVERY" to state.consentCareDelivery,
                    "NOTIFICATIONS" to state.consentEssentialNotifications,
                    "MARKETING" to state.consentMarketingOptional,
                ),
                language = language,
                portalMode = PortalMode.PATIENT,
            )

            _draft.update { it.copy(isSubmitting = false, otpCodeInput = "", otpAttemptsCount = 0) }
            startOtpResendCooldown()
            onProceedToOtp()
        }
    }

    // --- PA-04 OTP Verification (DEMO / SIMULATED per BUG-001) ---

    fun updateOtpInput(code: String) {
        val digitsOnly = code.filter { it.isDigit() }.take(6)
        _draft.update { it.copy(otpCodeInput = digitsOnly, fieldErrors = emptyMap(), authBannerMessage = null) }
    }

    fun switchOtpToSmsFallback() {
        _draft.update {
            it.copy(
                patientPhoneChannel = PhoneChannelOption.SMS,
                authSuccessMessage = BilingualText(
                    en = "Switched OTP delivery channel to SMS fallback (DEMO mode).",
                    ur = "ایس ایم ایس متبادل چینل فعال کر دیا گیا (ڈیمو موڈ)۔",
                ),
            )
        }
        startOtpResendCooldown()
    }

    fun startOtpResendCooldown() {
        if (_draft.value.otpResendSecondsRemaining > 0) return
        viewModelScope.launch {
            for (sec in 30 downTo 0) {
                _draft.update { it.copy(otpResendSecondsRemaining = sec) }
                if (sec > 0) delay(1000L)
            }
        }
    }

    fun verifyOtpDemo(onVerified: () -> Unit) {
        val state = _draft.value
        if (state.otpAttemptsCount >= 3) {
            _draft.update {
                it.copy(
                    authBannerMessage = BilingualText(
                        en = "Too many attempts. Use Resend Code after cooldown or change your mobile number.",
                        ur = "بہت زیادہ غلط کوششیں۔ کوڈ دوبارہ بھیجیں یا نمبر تبدیل کریں۔",
                    ),
                )
            }
            return
        }
        if (state.otpCodeInput.length != 6 || state.otpCodeInput != state.otpDemoExpectedCode) {
            _draft.update {
                it.copy(
                    otpAttemptsCount = state.otpAttemptsCount + 1,
                    fieldErrors = mapOf(
                        "otp" to BilingualText(
                            en = "Enter the 6-digit prototype verification code (${state.otpDemoExpectedCode}).",
                            ur = "6 ہندسوں کا ڈیمو تصدیقی کوڈ درج کریں (${state.otpDemoExpectedCode})۔",
                        ),
                    ),
                )
            }
            return
        }

        viewModelScope.launch {
            _draft.update { it.copy(isSubmitting = true) }
            val normalizedPhone = PiiMasker.normalizePakistaniMobileE164(state.patientPhone) ?: "+923000000000"
            repository.markPhoneOtpVerifiedDemo(
                phoneE164 = normalizedPhone,
                channel = state.patientPhoneChannel.apiValue,
                portalMode = PortalMode.PATIENT,
            )
            _draft.update { it.copy(isSubmitting = false, otpVerifiedDemo = true) }
            onVerified()
        }
    }

    // --- PA-05 Identity Verification ---

    fun updateCnicInput(cnic: String) {
        val cleaned = cnic.filter { it.isDigit() || it == '-' }.take(15)
        _draft.update { it.copy(cnicInput = cleaned, fieldErrors = emptyMap(), authBannerMessage = null) }
    }

    fun setCnicPhotoHint(isFront: Boolean, uriHint: String) {
        _draft.update {
            if (isFront) it.copy(cnicFrontUriHint = uriHint, fieldErrors = emptyMap())
            else it.copy(cnicBackUriHint = uriHint, fieldErrors = emptyMap())
        }
    }

    fun submitPatientIdentityVerification(language: AppLanguage, onSubmitted: () -> Unit) {
        val state = _draft.value
        val errors = mutableMapOf<String, BilingualText>()
        if (!PiiMasker.isValidCnic(state.cnicInput)) {
            errors["cnic"] = BilingualText(
                en = "Enter a valid 13-digit Pakistani CNIC (with or without dashes).",
                ur = "13 ہندسوں کا درست پاکستانی شناختی کارڈ نمبر درج کریں۔",
            )
        }
        if (state.cnicFrontUriHint.isNullOrBlank()) {
            errors["cnicFront"] = BilingualText(
                en = "Select CNIC Front image via Photo Picker (zero storage permissions needed).",
                ur = "فوٹو پکر سے شناختی کارڈ کے سامنے کی تصویر منتخب کریں۔",
            )
        }
        if (errors.isNotEmpty()) {
            _draft.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _draft.update { it.copy(isSubmitting = true, authBannerMessage = null) }
            val result = repository.submitPatientIdentityVerification(
                rawCnic = state.cnicInput,
                frontUriHint = state.cnicFrontUriHint,
                backUriHint = state.cnicBackUriHint,
                fullName = state.patientFullName.ifBlank { currentUser.value?.displayName ?: "Patient User" },
                ageBand = state.patientAgeBand.apiValue,
                language = language,
            )
            if (result.isSuccess) {
                _draft.update {
                    it.copy(
                        isSubmitting = false,
                        patientIdentitySubmitted = true,
                        authSuccessMessage = BilingualText(
                            en = "CNIC ${result.getOrNull()} submitted for Manual Review (DEMO). Emergency triage remains accessible under approved SOP.",
                            ur = "شناختی کارڈ (${result.getOrNull()}) دستی جائزے کے لیے جمع ہو گیا۔",
                        ),
                    )
                }
                onSubmitted()
            } else {
                _draft.update {
                    it.copy(
                        isSubmitting = false,
                        authBannerMessage = BilingualText(
                            en = "Could not submit identity verification. Please verify sign-in and retry.",
                            ur = "شناختی تصدیق جمع نہ ہو سکی۔ براہ کرم دوبارہ کوشش کریں۔",
                        ),
                    )
                }
            }
        }
    }

    // --- PR-01..PR-04 Professional Registration, Roles & Identity ---

    fun updateProFields(
        legalName: String? = null,
        phone: String? = null,
        email: String? = null,
        consentTerms: Boolean? = null,
        facePhotoUriHint: String? = null,
        privateAddress: String? = null,
        yearsExperience: String? = null,
        bioSummary: String? = null,
    ) {
        _draft.update {
            it.copy(
                proLegalName = legalName ?: it.proLegalName,
                proPhone = phone ?: it.proPhone,
                proEmail = email ?: it.proEmail,
                proConsentTerms = consentTerms ?: it.proConsentTerms,
                proFacePhotoUriHint = facePhotoUriHint ?: it.proFacePhotoUriHint,
                proPrivateAddress = privateAddress ?: it.proPrivateAddress,
                proYearsExperience = yearsExperience?.filter { ch -> ch.isDigit() }?.take(2) ?: it.proYearsExperience,
                proBioSummary = bioSummary ?: it.proBioSummary,
                fieldErrors = emptyMap(),
                authBannerMessage = null,
            )
        }
    }

    fun toggleProRole(role: ProfessionalRole) {
        _draft.update { current ->
            val next = if (current.proSelectedRoles.contains(role)) {
                current.proSelectedRoles - role
            } else {
                current.proSelectedRoles + role
            }
            current.copy(proSelectedRoles = next, fieldErrors = emptyMap())
        }
    }

    fun toggleProZone(zoneCode: String) {
        _draft.update { current ->
            val next = if (current.proServiceZones.contains(zoneCode)) {
                if (current.proServiceZones.size > 1) current.proServiceZones - zoneCode else current.proServiceZones
            } else {
                current.proServiceZones + zoneCode
            }
            current.copy(proServiceZones = next)
        }
    }

    fun toggleProLanguage(langCode: String) {
        _draft.update { current ->
            val next = if (current.proSpokenLanguages.contains(langCode)) {
                if (current.proSpokenLanguages.size > 1) current.proSpokenLanguages - langCode else current.proSpokenLanguages
            } else {
                current.proSpokenLanguages + langCode
            }
            current.copy(proSpokenLanguages = next)
        }
    }

    fun submitProRegistration(language: AppLanguage, onProceedToRoles: () -> Unit) {
        val state = _draft.value
        val errors = mutableMapOf<String, BilingualText>()
        if (currentUser.value == null) {
            errors["proGoogleAuth"] = BilingualText(
                en = "Sign in with Google first for strong authentication.",
                ur = "مضبوط تصدیق کے لیے پہلے گوگل سائن ان مکمل کریں۔",
            )
        }
        if (state.proLegalName.trim().length < 2) {
            errors["proLegalName"] = BilingualText(
                en = "Enter your full legal name matching CNIC & council records.",
                ur = "شناختی کارڈ اور کونسل ریکارڈ کے مطابق اپنا مکمل قانونی نام درج کریں۔",
            )
        }
        val normalizedPhone = PiiMasker.normalizePakistaniMobileE164(state.proPhone)
        if (normalizedPhone == null) {
            errors["proPhone"] = BilingualText(
                en = "Enter a valid Pakistani contact number (+92 3XX XXXXXXX).",
                ur = "درست پاکستانی موبائل نمبر درج کریں۔",
            )
        }
        if (!state.proConsentTerms) {
            errors["proConsent"] = BilingualText(
                en = "Accept Professional Data Governance & Credential Verification Terms before continuing.",
                ur = "آگے بڑھنے سے پہلے پروفیشنل ڈیٹا گورننس کی شرائط قبول کریں۔",
            )
        }
        if (errors.isNotEmpty()) {
            _draft.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _draft.update { it.copy(isSubmitting = true) }
            val result = repository.upsertAccountForPortal(
                portalMode = PortalMode.PROFESSIONAL,
                displayName = state.proLegalName.trim(),
                email = state.proEmail.trim().takeIf { it.isNotBlank() },
                phoneE164 = normalizedPhone,
                phoneChannel = "SMS",
                ageBand = "ADULT",
                language = language,
                allowPortalRegistrationAppend = true,
            )
            if (result.isSuccess) {
                repository.recordUnbundledConsents(
                    decisions = mapOf(
                        "TERMS_OF_SERVICE" to state.proConsentTerms,
                        "IDENTITY_VERIFICATION" to state.proConsentTerms,
                    ),
                    language = language,
                    portalMode = PortalMode.PROFESSIONAL,
                )
                _draft.update { it.copy(isSubmitting = false, portalIsolationBlockedMessage = null) }
                onProceedToRoles()
            } else {
                _draft.update {
                    it.copy(
                        isSubmitting = false,
                        authBannerMessage = BilingualText(
                            en = "Unable to save professional registration. Check connection and retry.",
                            ur = "پروفیشنل رجسٹریشن محفوظ نہ ہو سکی۔ دوبارہ کوشش کریں۔",
                        ),
                    )
                }
            }
        }
    }

    fun validateProRolesAndProceed(onProceed: () -> Unit) {
        if (_draft.value.proSelectedRoles.isEmpty()) {
            _draft.update {
                it.copy(
                    fieldErrors = mapOf(
                        "proRoles" to BilingualText(
                            en = "Select at least one professional or partner role before continuing.",
                            ur = "جاری رکھنے سے پہلے کم از کم ایک پروفیشنل کردار منتخب کریں۔",
                        ),
                    ),
                )
            }
            return
        }
        onProceed()
    }

    fun submitProIdentityProfile(onSaved: () -> Unit) {
        val state = _draft.value
        val errors = mutableMapOf<String, BilingualText>()
        if (state.proFacePhotoUriHint.isNullOrBlank()) {
            errors["proFacePhoto"] = BilingualText(
                en = "Real face photo is mandatory for public professional profile completion. Avatars are not permitted.",
                ur = "عوامی پروفائل کے لیے حقیقی چہرے کی تصویر لازمی ہے۔ اوتار کی اجازت نہیں ہے۔",
            )
        }
        if (state.proPrivateAddress.trim().length < 5) {
            errors["proAddress"] = BilingualText(
                en = "Enter private residential address (stored strictly private; never shown to patients).",
                ur = "ذاتی رہائشی پتہ درج کریں (یہ مکمل طور پر خفیہ رہے گا)۔",
            )
        }
        if (state.proBioSummary.trim().length < 10) {
            errors["proBio"] = BilingualText(
                en = "Provide a brief professional summary (at least 10 characters; no unverified specialist claims).",
                ur = "مختصر پیشہ ورانہ تعارف درج کریں (کم از کم 10 حروف)۔",
            )
        }
        if (errors.isNotEmpty()) {
            _draft.update { it.copy(fieldErrors = errors) }
            return
        }

        viewModelScope.launch {
            _draft.update { it.copy(isSubmitting = true) }
            val result = repository.saveProfessionalRolesAndIdentity(
                legalName = state.proLegalName.ifBlank { currentUser.value?.displayName ?: "Clinician" },
                selectedRoles = state.proSelectedRoles,
                realFacePhotoUriHint = state.proFacePhotoUriHint,
                phoneE164 = state.proPhone,
                email = state.proEmail,
                privateAddress = state.proPrivateAddress,
                serviceZones = state.proServiceZones.toList(),
                languages = state.proSpokenLanguages.toList(),
                yearsExperience = state.proYearsExperience.toIntOrNull() ?: 0,
                profileSummary = state.proBioSummary,
                markSubmittedForReview = true,
            )
            if (result.isSuccess) {
                _draft.update {
                    it.copy(
                        isSubmitting = false,
                        proOnboardingSaved = true,
                        authSuccessMessage = BilingualText(
                            en = "Professional identity saved (${result.getOrNull()?.name}). Private residential address remains hidden from patients; Phase 3/5 credential review unlocks bookings.",
                            ur = "پروفیشنل شناخت محفوظ ہو گئی۔ آپ کا رہائشی پتہ مریضوں سے خفیہ رہے گا۔",
                        ),
                    )
                }
                onSaved()
            } else {
                _draft.update {
                    it.copy(
                        isSubmitting = false,
                        authBannerMessage = BilingualText(
                            en = "Failed to save professional identity to Firestore. Draft preserved locally.",
                            ur = "پروفیشنل شناخت محفوظ نہ ہو سکی۔ مسودہ محفوظ ہے۔",
                        ),
                    )
                }
            }
        }
    }

    fun clearBannerMessages() {
        _draft.update { it.copy(authBannerMessage = null, authSuccessMessage = null, portalIsolationBlockedMessage = null) }
    }
}
