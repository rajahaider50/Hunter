package com.example.ui.auth

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Login
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MedicalInformation
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Policy
import androidx.compose.material.icons.rounded.PrivacyTip
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BilingualText
import com.example.core.state.ActiveScreenContext
import com.example.core.state.HomigoUiState
import com.example.core.state.PortalMode
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoConsentCheckbox
import com.example.ui.components.HomigoPrimaryButton
import com.example.ui.components.HomigoScreenScaffold
import com.example.ui.components.HomigoSecondaryButton
import com.example.ui.components.HomigoStatusBadge
import com.example.ui.components.HomigoTextField
import com.example.ui.components.HomigoWordmarkHeader
import com.example.ui.components.StatusTone
import com.example.ui.theme.Dimens
import com.example.ui.theme.LocalHomigoColors
import com.google.firebase.auth.FirebaseUser

/**
 * PA-01 Splash & Language
 * Centered logo + "Because Care Begins at Home" + English/Urdu selector + DEMO badge + fixed Continue.
 */
@Composable
fun PatientSplashScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    onSelectLanguage: (AppLanguage) -> Unit,
    onBack: () -> Unit,
    onContinue: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    HomigoScreenScaffold(
        title = BilingualText("Patient Welcome (PA-01)", "مریض خوش آمدید (PA-01)").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = HomigoUiState.Success(Unit),
        onNavigateBack = onBack,
        bottomAction = {
            HomigoPrimaryButton(
                text = BilingualText("Continue", "جاری رکھیں").resolve(language),
                onClick = onContinue,
                testTag = "pa01_continue_button",
            )
        },
    ) { _, _, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(Dimens.Space16),
        ) {
            Spacer(modifier = Modifier.height(Dimens.Space16))
            HomigoCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_homigo_emblem),
                        contentDescription = BilingualText("Homigo Care emblem", "ہومیگو کیئر نشان").resolve(language),
                        modifier = Modifier.size(92.dp),
                        contentScale = ContentScale.Fit,
                    )
                    HomigoWordmarkHeader(showTagline = true)
                    HomigoStatusBadge(
                        label = BilingualText("PROTOTYPE • DEMO ENVIRONMENT", "پروٹوٹائپ • ڈیمو ماحول").resolve(language),
                        tone = StatusTone.INFO,
                    )
                    Text(
                        text = BilingualText(
                            "Selecting your language updates all labels, dates (PKT), number formats, and consent disclosures immediately.",
                            "زبان منتخب کرنے سے تمام لیبل، تاریخ (پاکستانی وقت) اور رضامندی کے اصول فوری تبدیل ہو جاتے ہیں۔",
                        ).resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedSlateTeal,
                        textAlign = TextAlign.Center,
                    )
                }
            }

            HomigoCard {
                Text(
                    text = BilingualText("Select App Language / زبان منتخب کریں", "ایپ کی زبان منتخب کریں").resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(Dimens.Space12))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
                ) {
                    FilterChip(
                        selected = language == AppLanguage.ENGLISH,
                        onClick = { onSelectLanguage(AppLanguage.ENGLISH) },
                        label = { Text("English") },
                        leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = null) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.softAquaTint,
                            selectedLabelColor = colors.deepTeal,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pa01_lang_en"),
                    )
                    FilterChip(
                        selected = language == AppLanguage.URDU,
                        onClick = { onSelectLanguage(AppLanguage.URDU) },
                        label = { Text("اردو (Urdu)") },
                        leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = null) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = colors.softAquaTint,
                            selectedLabelColor = colors.deepTeal,
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("pa01_lang_ur"),
                    )
                }
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

/**
 * PA-02 Welcome / Onboarding
 * Value proposition cards with verified custom illustrations, Patient Rights/Privacy/Limitations links,
 * and Create Account / Log In / Browse Demo (fictional data only).
 */
@Composable
fun PatientOnboardingScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    onBack: () -> Unit,
    onCreateAccount: () -> Unit,
    onLogin: () -> Unit,
    onBrowseDemo: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    var activePolicyDialog by remember { mutableStateOf<String?>(null) }

    if (activePolicyDialog != null) {
        val (title, body) = when (activePolicyDialog) {
            "rights" -> BilingualText("Patient Rights Charter", "مریض کے حقوق") to BilingualText(
                "You have the right to dignity, clear plain-language explanations, free choice and refusal of care, separate unbundled consent, second opinions, and direct complaint escalation.",
                "آپ کو وقار، سادہ زبان میں وضاحت، علاج سے انکار یا انتخاب، الگ رضامندی، دوسری رائے اور شکایت کے اندراج کا پورا حق حاصل ہے۔",
            )
            "privacy" -> BilingualText("Privacy & Consent Disclosure", "رازداری اور رضامندی") to BilingualText(
                "Only minimum required data is collected. Family links never expose your Health Passport without explicit time-limited approval.",
                "صرف ضروری معلومات لی جاتی ہیں۔ خاندانی ربط سے ہیلتھ پاسپورٹ کی اجازت خودکار نہیں ملتی۔",
            )
            else -> BilingualText("Service Limitations", "سروس کی حدود") to BilingualText(
                "Homigo Care is NOT an emergency ambulance dispatch service. For life-threatening emergencies call Rescue 1122 immediately. Prototype bookings and sample prices are fictional.",
                "ہومیگو کیئر ایمبولینس ڈسپیچ سروس نہیں ہے۔ جان لیوا ایمرجنسی میں فوری ریسکیو 1122 پر کال کریں۔",
            )
        }
        AlertDialog(
            onDismissRequest = { activePolicyDialog = null },
            icon = { Icon(Icons.Rounded.Policy, contentDescription = null, tint = colors.primaryTeal) },
            title = { Text(title.resolve(language)) },
            text = { Text(body.resolve(language), style = MaterialTheme.typography.bodyMedium) },
            confirmButton = {
                TextButton(onClick = { activePolicyDialog = null }) {
                    Text(BilingualText("Close", "بند کریں").resolve(language))
                }
            },
        )
    }

    HomigoScreenScaffold(
        title = BilingualText("How Homigo Care Works (PA-02)", "ہومیگو کیئر تعارف (PA-02)").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = HomigoUiState.Success(Unit),
        onNavigateBack = onBack,
        bottomAction = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                HomigoPrimaryButton(
                    text = BilingualText("Create Account", "نیا اکاؤنٹ بنائیں").resolve(language),
                    onClick = onCreateAccount,
                    icon = Icons.Rounded.AccountCircle,
                    testTag = "pa02_create_account_btn",
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    HomigoSecondaryButton(
                        text = BilingualText("Log In", "لاگ ان").resolve(language),
                        onClick = onLogin,
                        icon = Icons.AutoMirrored.Rounded.Login,
                        modifier = Modifier.weight(1f),
                        testTag = "pa02_login_btn",
                    )
                    HomigoSecondaryButton(
                        text = BilingualText("Browse Demo", "ڈیمو دیکھیں").resolve(language),
                        onClick = onBrowseDemo,
                        modifier = Modifier.weight(1f),
                        testTag = "pa02_browse_demo_btn",
                    )
                }
            }
        },
    ) { _, _, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            Spacer(modifier = Modifier.height(Dimens.Space8))

            OnboardingValueCard(
                imageRes = R.drawable.illus_consult_home,
                title = BilingualText("Consult & Coordinate Home Care", "گھر پر مشاورت اور نگہداشت").resolve(language),
                description = BilingualText(
                    "Explore vetted home nursing and doctor consultations where approved coverage and active providers are available.",
                    "تصدیق شدہ گھریلو نرسنگ اور ڈاکٹر سے مشاورت، صرف فعال زونز اور اہل ماہرین کی دستیابی کے مطابق۔",
                ).resolve(language),
            )

            OnboardingValueCard(
                imageRes = R.drawable.illus_nurse_care,
                title = BilingualText("Distinct Family Profiles", "الگ خاندانی پروفائلز").resolve(language),
                description = BilingualText(
                    "Manage children or elderly dependents separately. Family relationships never grant Health Passport access by default.",
                    "بچوں یا بزرگوں کے الگ پروفائلز۔ خاندانی تعلق سے ریکارڈ تک خودکار رسائی نہیں ملتی۔",
                ).resolve(language),
            )

            OnboardingValueCard(
                imageRes = R.drawable.illus_medicines_bag,
                title = BilingualText("Consent-Led Health Passport", "آپ کے اختیار میں ہیلتھ پاسپورٹ").resolve(language),
                description = BilingualText(
                    "Store conditions, allergies, and prescriptions with provenance labels and time-limited sharing grants.",
                    "الرجی، ادویات اور رپورٹس مکمل تصدیقی لیبل اور محدود وقت کی اجازت کے ساتھ محفوظ رکھیں۔",
                ).resolve(language),
            )

            HomigoCard {
                Text(
                    text = BilingualText("Trust & Legal Notices", "اعتماد اور قانونی وضاحت").resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(Dimens.Space4))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space4),
                ) {
                    TextButton(
                        onClick = { activePolicyDialog = "rights" },
                        modifier = Modifier.weight(1f).testTag("pa02_rights_link"),
                    ) {
                        Text(BilingualText("Patient Rights", "مریض کے حقوق").resolve(language), maxLines = 1)
                    }
                    TextButton(
                        onClick = { activePolicyDialog = "privacy" },
                        modifier = Modifier.weight(1f).testTag("pa02_privacy_link"),
                    ) {
                        Text(BilingualText("Privacy", "رازداری").resolve(language), maxLines = 1)
                    }
                    TextButton(
                        onClick = { activePolicyDialog = "limits" },
                        modifier = Modifier.weight(1f).testTag("pa02_limits_link"),
                    ) {
                        Text(BilingualText("Limitations", "حدود").resolve(language), maxLines = 1)
                    }
                }
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

@Composable
private fun OnboardingValueCard(
    imageRes: Int,
    title: String,
    description: String,
) {
    val colors = LocalHomigoColors.current
    HomigoCard {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            Image(
                painter = painterResource(id = imageRes),
                contentDescription = title,
                modifier = Modifier.size(72.dp),
                contentScale = ContentScale.Fit,
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(text = title, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                Spacer(modifier = Modifier.height(Dimens.Space4))
                Text(text = description, style = MaterialTheme.typography.bodySmall, color = colors.mutedSlateTeal)
            }
        }
    }
}

/**
 * PA-03 Account Creation
 * Google Sign-In via Credential Manager + PK mobile input + SMS/WhatsApp choice + optional email +
 * Age band / guardian notice + unbundled non-pre-ticked consents + pre-CNIC retention disclosure.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun PatientAccountCreationScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    currentUser: FirebaseUser?,
    draft: Phase2AuthDraftState,
    viewModel: Phase2AuthViewModel,
    onBack: () -> Unit,
    onProceedToOtp: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalHomigoColors.current
    val uiState = if (draft.fieldErrors.isNotEmpty()) {
        HomigoUiState.ValidationError(
            draftData = draft,
            fieldErrors = draft.fieldErrors,
            bannerMessage = BilingualText(
                "Please fix highlighted items below. Your draft and selections remain saved.",
                "براہ کرم نیچے نشاندہی شدہ غلطیاں درست کریں۔ آپ کا مسودہ محفوظ ہے۔",
            ),
        )
    } else {
        HomigoUiState.Success(draft)
    }

    HomigoScreenScaffold(
        title = BilingualText("Create Patient Account (PA-03)", "مریض اکاؤنٹ بنائیں (PA-03)").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        bottomAction = {
            HomigoPrimaryButton(
                text = BilingualText("Continue to Verification", "تصدیق کے لیے آگے بڑھیں").resolve(language),
                loading = draft.isSubmitting,
                onClick = { viewModel.submitPatientAccountCreation(language, onProceedToOtp) },
                testTag = "pa03_continue_btn",
            )
        },
    ) { state, fieldErrors, validationBanner ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            Spacer(modifier = Modifier.height(Dimens.Space8))

            if (validationBanner != null || state.authBannerMessage != null) {
                HomigoCard(borderColor = colors.criticalRed, containerColor = colors.criticalBg) {
                    Text(
                        text = (state.authBannerMessage ?: validationBanner)?.resolve(language).orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.criticalRed,
                    )
                }
            }

            // 1. Live Firebase Auth (Google Sign-In via Credential Manager)
            HomigoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    Icon(
                        imageVector = if (currentUser != null) Icons.Rounded.CheckCircle else Icons.Rounded.AccountCircle,
                        contentDescription = null,
                        tint = if (currentUser != null) colors.verifiedGreen else colors.primaryTeal,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BilingualText("Step 1: Authenticate Session", "مرحلہ 1: سیشن تصدیق").resolve(language),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = if (currentUser != null) {
                                BilingualText(
                                    "Signed in via Google: ${currentUser.email ?: currentUser.uid.take(10)}",
                                    "گوگل سے لاگ ان: ${currentUser.email ?: currentUser.uid.take(10)}",
                                ).resolve(language)
                            } else {
                                BilingualText(
                                    "Use Google Sign-In (Credential Manager) to authenticate your secure Firestore session.",
                                    "محفوظ فائر بیس سیشن کے لیے گوگل سائن ان استعمال کریں۔",
                                ).resolve(language)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedSlateTeal,
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.Space8))
                if (currentUser == null) {
                    HomigoPrimaryButton(
                        text = BilingualText("Sign In with Google", "گوگل کے ذریعے سائن ان").resolve(language),
                        loading = state.isSigningIn,
                        onClick = {
                            viewModel.signInWithGoogleForPortal(
                                activityContext = context,
                                targetPortal = PortalMode.PATIENT,
                                language = language,
                            )
                        },
                        testTag = "pa03_google_signin_btn",
                    )
                    fieldErrors["googleAuth"]?.let { err ->
                        Spacer(modifier = Modifier.height(Dimens.Space4))
                        Text(err.resolve(language), style = MaterialTheme.typography.bodySmall, color = colors.criticalRed)
                    }
                } else {
                    HomigoStatusBadge(
                        label = BilingualText("Live Session Active", "لائیو سیشن فعال").resolve(language),
                        tone = StatusTone.VERIFIED,
                    )
                }
            }

            // 2. Contact & Demographics
            HomigoCard {
                Text(
                    text = BilingualText("Step 2: Contact & Age Band", "مرحلہ 2: رابطہ اور عمر").resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(Dimens.Space12))
                HomigoTextField(
                    value = state.patientFullName,
                    onValueChange = { viewModel.updatePatientField(fullName = it) },
                    label = BilingualText("Full Name", "مکمل نام").resolve(language),
                    placeholder = "Ayesha Khan",
                    errorMessage = fieldErrors["fullName"]?.resolve(language),
                    leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                    testTag = "pa03_fullname_input",
                )
                Spacer(modifier = Modifier.height(Dimens.Space12))
                HomigoTextField(
                    value = state.patientPhone,
                    onValueChange = { viewModel.updatePatientField(phone = it) },
                    label = BilingualText("Pakistani Mobile / WhatsApp (+92 3XX)", "پاکستانی موبائل نمبر").resolve(language),
                    placeholder = "+92 300 1234567",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    errorMessage = fieldErrors["phone"]?.resolve(language),
                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null) },
                    testTag = "pa03_phone_input",
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                Text(
                    text = BilingualText("OTP Delivery Channel (Demo Simulated)", "کوڈ بھیجنے کا ذریعہ (ڈیمو)").resolve(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedSlateTeal,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    PhoneChannelOption.entries.forEach { option ->
                        FilterChip(
                            selected = state.patientPhoneChannel == option,
                            onClick = { viewModel.updatePatientField(channel = option) },
                            label = { Text(option.label.resolve(language)) },
                            modifier = Modifier.testTag("pa03_channel_${option.name.lowercase()}"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.Space8))
                HomigoTextField(
                    value = state.patientOptionalEmail,
                    onValueChange = { viewModel.updatePatientField(email = it) },
                    label = BilingualText("Email (Optional)", "ای میل (اختیاری)").resolve(language),
                    placeholder = "ayesha@example.pk",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    testTag = "pa03_email_input",
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                Text(
                    text = BilingualText("Patient Age & Authority", "مریض کی عمر اور اختیار").resolve(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedSlateTeal,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    AgeBandOption.entries.forEach { band ->
                        FilterChip(
                            selected = state.patientAgeBand == band,
                            onClick = { viewModel.updatePatientField(ageBand = band) },
                            label = { Text(band.label.resolve(language)) },
                            modifier = Modifier.testTag("pa03_age_${band.name.lowercase()}"),
                        )
                    }
                }
            }

            // 3. Granular Unbundled Consents (Never Pre-Ticked)
            HomigoCard {
                Text(
                    text = BilingualText("Step 3: Unbundled Consents (Never Pre-Ticked)", "مرحلہ 3: الگ الگ رضامندی").resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                HomigoConsentCheckbox(
                    checked = state.consentTerms,
                    onCheckedChange = { viewModel.updatePatientField(terms = it) },
                    title = BilingualText("Account & Terms of Service", "اکاؤنٹ اور سروس کی شرائط").resolve(language),
                    description = BilingualText(
                        "Separate platform terms and privacy notice acknowledgement.",
                        "پلیٹ فارم کی شرائط اور رازداری کا اقرار۔",
                    ).resolve(language),
                    isRequired = true,
                    testTag = "pa03_consent_terms",
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                HomigoConsentCheckbox(
                    checked = state.consentHealthRecords,
                    onCheckedChange = { viewModel.updatePatientField(healthRecords = it) },
                    title = BilingualText("Health Record Processing", "طبی ریکارڈ کی حفاظت").resolve(language),
                    description = BilingualText(
                        "Store and share Health Passport only via your explicit time-limited grants.",
                        "ہیلتھ پاسپورٹ صرف آپ کی وقت محدود اجازت سے شیئر ہوگا۔",
                    ).resolve(language),
                    isRequired = true,
                    testTag = "pa03_consent_health",
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                HomigoConsentCheckbox(
                    checked = state.consentCareDelivery,
                    onCheckedChange = { viewModel.updatePatientField(careDelivery = it) },
                    title = BilingualText("Home Care Coordination", "گھریلو نگہداشت کا ربط").resolve(language),
                    description = BilingualText(
                        "Allows matching verified providers within your zone during requested care.",
                        "مطلوبہ زون میں تصدیق شدہ ماہرین سے ربط کی اجازت۔",
                    ).resolve(language),
                    isRequired = true,
                    testTag = "pa03_consent_care",
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                HomigoConsentCheckbox(
                    checked = state.consentEssentialNotifications,
                    onCheckedChange = { viewModel.updatePatientField(essentialNotifs = it) },
                    title = BilingualText("Booking & Safety Alerts", "بکنگ اور حفاظتی اطلاعات").resolve(language),
                    description = BilingualText(
                        "No sensitive medical diagnoses shown on lock-screen previews.",
                        "لاک اسکرین پر کوئی حساس طبی تشخیص نہیں دکھائی جائے گی۔",
                    ).resolve(language),
                    isRequired = false,
                    testTag = "pa03_consent_notifs",
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                HomigoConsentCheckbox(
                    checked = state.consentMarketingOptional,
                    onCheckedChange = { viewModel.updatePatientField(marketingOpt = it) },
                    title = BilingualText("Optional Health News & Updates", "اختیاری معلوماتی پیغامات").resolve(language),
                    description = BilingualText(
                        "Completely optional. Healthcare access never depends on marketing consent.",
                        "مکمل طور پر اختیاری۔ سروس کا انحصار اس پر نہیں ہے۔",
                    ).resolve(language),
                    isRequired = false,
                    testTag = "pa03_consent_marketing",
                )

                fieldErrors["consents"]?.let { err ->
                    Spacer(modifier = Modifier.height(Dimens.Space8))
                    Text(err.resolve(language), style = MaterialTheme.typography.bodySmall, color = colors.criticalRed)
                }
            }

            // 4. Mandatory Pre-CNIC Disclosure Notice (PA-03 Rule)
            HomigoCard(containerColor = colors.softAquaTint.copy(alpha = 0.45f)) {
                Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    Icon(Icons.Rounded.PrivacyTip, contentDescription = null, tint = colors.deepTeal)
                    Text(
                        text = BilingualText(
                            "Identity Purpose Disclosure: Before any CNIC collection in Step PA-05, you will see exact retention limits, restricted reviewer rules, and why verification protects patient safety.",
                            "شناخت کی وضاحت: اگلے مرحلے میں شناختی کارڈ جمع کرنے سے قبل ڈیٹا رکھنے کی مدت اور جائزہ لینے والوں کی حدود بیان کی جائیں گی۔",
                        ).resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.deepTeal,
                    )
                }
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}
