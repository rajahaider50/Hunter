package com.example.ui.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountCircle
import androidx.compose.material.icons.rounded.AddAPhoto
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.PhoneAndroid
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilterChip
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
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BilingualText
import com.example.core.state.ActiveScreenContext
import com.example.core.state.HomigoUiState
import com.example.core.state.PortalMode
import com.example.domain.model.ProfessionalRole
import com.example.navigation.PortalSessionIsolationGuard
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
 * PR-01 Professional Splash & Login
 * Strictly separated from Patient login; blocks Patient-only sessions from silent clinical workspace entry.
 */
@Composable
fun ProSplashLoginScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    currentUser: FirebaseUser?,
    registeredPortals: List<String>,
    draft: Phase2AuthDraftState,
    viewModel: Phase2AuthViewModel,
    onBack: () -> Unit,
    onStartProRegistration: () -> Unit,
    onEnterExistingProProfile: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalHomigoColors.current
    var showSupportDialog by remember { mutableStateOf(false) }

    val hasProAccess = currentUser != null &&
        PortalSessionIsolationGuard.canEnterPortal(registeredPortals, PortalMode.PROFESSIONAL)
    val isPatientOnlySession = currentUser != null && registeredPortals.isNotEmpty() && !hasProAccess

    if (showSupportDialog) {
        AlertDialog(
            onDismissRequest = { showSupportDialog = false },
            icon = { Icon(Icons.Rounded.Security, contentDescription = null, tint = colors.primaryTeal) },
            title = { Text(BilingualText("Professional Access Help", "پروفیشنل رسائی مدد").resolve(language)) },
            text = {
                Text(
                    BilingualText(
                        "Patient accounts cannot silently open the Professional Workspace. Sign in with an authorized Google Workspace/Personal account and complete PR-02 Professional Registration.",
                        "مریض اکاؤنٹ سے براہ راست پروفیشنل پورٹل نہیں کھلتا۔ علیحدہ گوگل سائن ان اور رجسٹریشن مکمل کریں۔",
                    ).resolve(language),
                )
            },
            confirmButton = {
                TextButton(onClick = { showSupportDialog = false }) {
                    Text(BilingualText("Close", "بند کریں").resolve(language))
                }
            },
        )
    }

    HomigoScreenScaffold(
        title = BilingualText("Professional Portal (PR-01)", "پروفیشنل پورٹل (PR-01)").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = HomigoUiState.Success(draft),
        onNavigateBack = onBack,
        bottomAction = {
            if (hasProAccess) {
                HomigoPrimaryButton(
                    text = BilingualText("Continue Professional Setup", "پروفیشنل سیٹ اپ جاری رکھیں").resolve(language),
                    onClick = onEnterExistingProProfile,
                    testTag = "pr01_continue_btn",
                )
            } else {
                HomigoPrimaryButton(
                    text = BilingualText("Register as Professional / Partner", "بطور ماہر / پارٹنر رجسٹر کریں").resolve(language),
                    onClick = onStartProRegistration,
                    testTag = "pr01_register_btn",
                )
            }
        },
    ) { state, _, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space16),
        ) {
            Spacer(modifier = Modifier.height(Dimens.Space8))
            HomigoCard {
                Column(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalAlignment = Alignment.CenterHorizontally,
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.homigo_logo_icon),
                        contentDescription = BilingualText("Homigo Care emblem", "ہومیگو کیئر نشان").resolve(language),
                        modifier = Modifier.size(72.dp),
                        contentScale = ContentScale.Fit,
                    )
                    HomigoWordmarkHeader(showTagline = true)
                    HomigoStatusBadge(
                        label = BilingualText("ISOLATED CLINICAL & PARTNER WORKSPACE", "الگ کلینیکل و پارٹنر پورٹل").resolve(language),
                        tone = StatusTone.INFO,
                    )
                }
            }

            if (isPatientOnlySession || state.portalIsolationBlockedMessage != null) {
                HomigoCard(containerColor = colors.criticalBg, borderColor = colors.criticalRed) {
                    Row(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                        Icon(Icons.Rounded.WarningAmber, contentDescription = null, tint = colors.criticalRed)
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = BilingualText("Portal Isolation Enforced", "پورٹل علیحدگی نافذ").resolve(language),
                                style = MaterialTheme.typography.titleSmall,
                                color = colors.criticalRed,
                            )
                            Text(
                                text = (state.portalIsolationBlockedMessage ?: BilingualText(
                                    "Your current account is Patient-only. Explicit separate Professional registration and credential approval are required before accessing provider tools.",
                                    "آپ کا موجودہ اکاؤنٹ صرف مریض کے لیے ہے۔ پروفیشنل رسائی کے لیے الگ رجسٹریشن درکار ہے۔",
                                )).resolve(language),
                                style = MaterialTheme.typography.bodySmall,
                            )
                        }
                    }
                }
            }

            if (state.authBannerMessage != null) {
                HomigoCard(containerColor = colors.criticalBg) {
                    Text(state.authBannerMessage.resolve(language), style = MaterialTheme.typography.bodySmall, color = colors.criticalRed)
                }
            }

            HomigoCard {
                Text(
                    text = BilingualText("Strong Authentication (Google Sign-In)", "محفوظ تصدیق (گوگل سائن ان)").resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                if (currentUser == null) {
                    HomigoPrimaryButton(
                        text = BilingualText("Professional Google Sign-In", "پروفیشنل گوگل سائن ان").resolve(language),
                        loading = state.isSigningIn,
                        onClick = {
                            viewModel.signInWithGoogleForPortal(
                                activityContext = context,
                                targetPortal = PortalMode.PROFESSIONAL,
                                language = language,
                                allowCrossPortalRegistration = false,
                            )
                        },
                        testTag = "pr01_google_signin_btn",
                    )
                } else {
                    Text(
                        text = "Authenticated: ${currentUser.email ?: currentUser.uid.take(10)}",
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.deepTeal,
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.Space8))
                TextButton(
                    onClick = { showSupportDialog = true },
                    modifier = Modifier.testTag("pr01_support_btn"),
                ) {
                    Text(BilingualText("Forgot Access / Support & Step-Up Rules", "رسائی مدد اور اصول").resolve(language))
                }
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

/**
 * PR-02 Professional Registration
 * Explains data purpose, manual credential checks, and retention before upload;
 * clearly warns that account creation != permission to practice.
 */
@Composable
fun ProRegistrationScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    currentUser: FirebaseUser?,
    draft: Phase2AuthDraftState,
    viewModel: Phase2AuthViewModel,
    onBack: () -> Unit,
    onProceedToRoles: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalHomigoColors.current
    val uiState = if (draft.fieldErrors.isNotEmpty()) {
        HomigoUiState.ValidationError(
            draftData = draft,
            fieldErrors = draft.fieldErrors,
            bannerMessage = BilingualText(
                "Please complete all required professional registration fields.",
                "براہ کرم پروفیشنل رجسٹریشن کی تمام لازمی معلومات مکمل کریں۔",
            ),
        )
    } else {
        HomigoUiState.Success(draft)
    }

    HomigoScreenScaffold(
        title = BilingualText("Professional Registration (PR-02)", "پروفیشنل رجسٹریشن (PR-02)").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        bottomAction = {
            HomigoPrimaryButton(
                text = BilingualText("Select Professional Role(s)", "پروفیشنل کردار منتخب کریں").resolve(language),
                loading = draft.isSubmitting,
                onClick = { viewModel.submitProRegistration(language, onProceedToRoles) },
                testTag = "pr02_continue_btn",
            )
        },
    ) { state, fieldErrors, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            Spacer(modifier = Modifier.height(Dimens.Space8))

            HomigoCard(containerColor = colors.warningBg) {
                Text(
                    text = BilingualText(
                        "Governance Boundary: Creating an account does NOT grant permission to practise or accept clinical bookings. Approval requires verified PNMC/PM&DC/HCE credentials in Phase 5.",
                        "اہم اصول: اکاؤنٹ بنانا علاج یا بکنگ کی اجازت نہیں دیتا۔ کلینیکل اجازت اسناد کی تصدیق کے بعد ملے گی۔",
                    ).resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    fontWeight = FontWeight.SemiBold,
                )
            }

            if (currentUser == null) {
                HomigoCard {
                    HomigoPrimaryButton(
                        text = BilingualText("Sign In with Google First", "پہلے گوگل سائن ان کریں").resolve(language),
                        loading = state.isSigningIn,
                        onClick = {
                            viewModel.signInWithGoogleForPortal(
                                activityContext = context,
                                targetPortal = PortalMode.PROFESSIONAL,
                                language = language,
                                allowCrossPortalRegistration = true,
                            )
                        },
                        testTag = "pr02_google_signin_btn",
                    )
                    fieldErrors["proGoogleAuth"]?.let { err ->
                        Spacer(modifier = Modifier.height(Dimens.Space4))
                        Text(err.resolve(language), style = MaterialTheme.typography.bodySmall, color = colors.criticalRed)
                    }
                }
            }

            HomigoCard {
                HomigoTextField(
                    value = state.proLegalName,
                    onValueChange = { viewModel.updateProFields(legalName = it) },
                    label = BilingualText("Full Legal Name (Matches Council/CNIC)", "مکمل قانونی نام").resolve(language),
                    placeholder = "Sana Tariq",
                    errorMessage = fieldErrors["proLegalName"]?.resolve(language),
                    leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                    testTag = "pr02_legal_name_input",
                )
                Spacer(modifier = Modifier.height(Dimens.Space12))
                HomigoTextField(
                    value = state.proPhone,
                    onValueChange = { viewModel.updateProFields(phone = it) },
                    label = BilingualText("Pakistani Mobile Number (+92 3XX)", "پاکستانی موبائل نمبر").resolve(language),
                    placeholder = "+92 321 9876543",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    errorMessage = fieldErrors["proPhone"]?.resolve(language),
                    leadingIcon = { Icon(Icons.Rounded.PhoneAndroid, contentDescription = null) },
                    testTag = "pr02_phone_input",
                )
                Spacer(modifier = Modifier.height(Dimens.Space12))
                HomigoTextField(
                    value = state.proEmail,
                    onValueChange = { viewModel.updateProFields(email = it) },
                    label = BilingualText("Professional Email", "پروفیشنل ای میل").resolve(language),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email),
                    leadingIcon = { Icon(Icons.Rounded.AccountCircle, contentDescription = null) },
                    testTag = "pr02_email_input",
                )
            }

            HomigoConsentCheckbox(
                checked = state.proConsentTerms,
                onCheckedChange = { viewModel.updateProFields(consentTerms = it) },
                title = BilingualText("Credential Verification & Governance Terms", "اسناد کی تصدیق اور گورننس شرائط").resolve(language),
                description = BilingualText(
                    "I understand Homigo verifies identity and council licences manually in prototype and keeps audit logs subject to healthcare retention rules.",
                    "میں سمجھتا ہوں کہ اسناد کا جائزہ دستی طور پر لیا جائے گا اور آڈٹ لاگز محفوظ رہیں گے۔",
                ).resolve(language),
                isRequired = true,
                testTag = "pr02_consent_checkbox",
            )
            fieldErrors["proConsent"]?.let { err ->
                Text(err.resolve(language), style = MaterialTheme.typography.bodySmall, color = colors.criticalRed)
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

/**
 * PR-03 Role Selection
 * Displays all 18 Blueprint roles with scope/supervision labels. Role selection never auto-grants clinical tasks.
 */
@Composable
fun ProRoleSelectionScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    draft: Phase2AuthDraftState,
    viewModel: Phase2AuthViewModel,
    onBack: () -> Unit,
    onContinueToIdentity: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    val uiState = if (draft.fieldErrors.containsKey("proRoles")) {
        HomigoUiState.ValidationError(
            draftData = draft,
            fieldErrors = draft.fieldErrors,
            bannerMessage = BilingualText("Select at least one role to continue.", "آگے بڑھنے کے لیے کم از کم ایک کردار منتخب کریں۔"),
        )
    } else {
        HomigoUiState.Success(draft)
    }

    HomigoScreenScaffold(
        title = BilingualText("Select Role(s) (PR-03)", "کردار منتخب کریں (PR-03)").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        bottomAction = {
            HomigoPrimaryButton(
                text = BilingualText("Continue to Identity Profile", "پروفائل اور شناخت کی طرف بڑھیں").resolve(language),
                onClick = { viewModel.validateProRolesAndProceed(onContinueToIdentity) },
                testTag = "pr03_continue_btn",
            )
        },
    ) { state, _, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
        ) {
            Spacer(modifier = Modifier.height(Dimens.Space8))
            HomigoCard(containerColor = colors.infoBg) {
                Text(
                    text = BilingualText(
                        "Role labels do not authorise clinical tasks. Multiple roles require separate credentials and task-level competency review.",
                        "کردار منتخب کرنے سے کلینیکل کام کی اجازت نہیں ملتی؛ ہر کردار کے لیے الگ اسناد درکار ہیں۔",
                    ).resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                )
            }

            ProfessionalRole.entries.forEach { role ->
                val selected = state.proSelectedRoles.contains(role)
                HomigoCard(
                    onClick = { viewModel.toggleProRole(role) },
                    containerColor = if (selected) colors.softAquaTint.copy(alpha = 0.6f) else MaterialTheme.colorScheme.surface,
                    borderColor = if (selected) colors.primaryTeal else colors.borderAquaGray,
                    testTag = "pr03_role_${role.name.lowercase()}",
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(role.displayName, style = MaterialTheme.typography.titleSmall, fontWeight = FontWeight.Bold)
                            val scopeNote = when {
                                role.requiresSupervision -> BilingualText(
                                    "Requires direct clinical supervision & institutional endorsement",
                                    "براہ راست نگرانی اور تعلیمی ادارے کی توثیق درکار",
                                )
                                role.isClinical -> BilingualText(
                                    "Clinical scope requires verified PNMC/PM&DC licence & task matrix",
                                    "کلینیکل کام کے لیے لائسنس اور قابلیت کی تصدیق لازمی",
                                )
                                else -> BilingualText(
                                    "Non-clinical / partner operations only; HCE/DRAP/lab licence checked where required",
                                    "غیر کلینیکل / پارٹنر سروس؛ متعلقہ لائسنس درکار",
                                )
                            }
                            Text(scopeNote.resolve(language), style = MaterialTheme.typography.bodySmall, color = colors.mutedSlateTeal)
                        }
                        if (selected) {
                            Icon(Icons.Rounded.CheckCircle, contentDescription = null, tint = colors.primaryTeal)
                        }
                    }
                }
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

/**
 * PR-04 Professional Identity & Profile
 * Mandatory real-face photo upload (NO avatar allowed), private residential address strictly hidden from patients,
 * service zones, spoken languages, experience, bio, and Public vs. Private preview card.
 */
@OptIn(ExperimentalLayoutApi::class)
@Composable
fun ProIdentityProfileScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    draft: Phase2AuthDraftState,
    viewModel: Phase2AuthViewModel,
    onBack: () -> Unit,
    onSaved: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    val facePhotoPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.updateProFields(facePhotoUriHint = uri.lastPathSegment ?: "picker_face_photo")
        }
    }

    val uiState = if (draft.fieldErrors.isNotEmpty()) {
        HomigoUiState.ValidationError(
            draftData = draft,
            fieldErrors = draft.fieldErrors,
            bannerMessage = BilingualText(
                "Complete mandatory real face photo and private profile fields.",
                "لازمی چہرے کی تصویر اور ذاتی پروفائل معلومات مکمل کریں۔",
            ),
        )
    } else {
        HomigoUiState.Success(draft)
    }

    HomigoScreenScaffold(
        title = BilingualText("Professional Identity (PR-04)", "پروفیشنل شناخت (PR-04)").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        bottomAction = {
            HomigoPrimaryButton(
                text = BilingualText("Save Identity & Continue", "شناخت محفوظ کریں").resolve(language),
                loading = draft.isSubmitting,
                onClick = { viewModel.submitProIdentityProfile(onSaved) },
                testTag = "pr04_save_btn",
            )
        },
    ) { state, fieldErrors, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            Spacer(modifier = Modifier.height(Dimens.Space8))

            // Mandatory Real Face Photo (No Avatar Rule)
            HomigoCard {
                Text(
                    text = BilingualText("Real Face Photo (Mandatory — No Avatars)", "حقیقی چہرے کی تصویر (اوتار منع ہے)").resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                HomigoSecondaryButton(
                    text = if (state.proFacePhotoUriHint != null) {
                        BilingualText("Real Face Photo Attached", "حقیقی تصویر منسلک ہو گئی").resolve(language)
                    } else {
                        BilingualText("Select Real Face Photo (Photo Picker)", "حقیقی تصویر منتخب کریں").resolve(language)
                    },
                    icon = if (state.proFacePhotoUriHint != null) Icons.Rounded.CheckCircle else Icons.Rounded.AddAPhoto,
                    onClick = {
                        facePhotoPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                    },
                    testTag = "pr04_face_photo_btn",
                )
                fieldErrors["proFacePhoto"]?.let { err ->
                    Spacer(modifier = Modifier.height(Dimens.Space4))
                    Text(err.resolve(language), style = MaterialTheme.typography.bodySmall, color = colors.criticalRed)
                }
            }

            // Private Residential Address + Service Zones + Profile Summary
            HomigoCard {
                HomigoTextField(
                    value = state.proPrivateAddress,
                    onValueChange = { viewModel.updateProFields(privateAddress = it) },
                    label = BilingualText("Private Residential Address (Never Public)", "ذاتی رہائشی پتہ (مکمل خفیہ)").resolve(language),
                    placeholder = "Sector F-8/3, Islamabad",
                    errorMessage = fieldErrors["proAddress"]?.resolve(language),
                    helperText = BilingualText(
                        "Stored only in professionals/{uid}. Never exposed to patients or public listings.",
                        "صرف آپ کے نجی ریکارڈ میں محفوظ؛ مریضوں کو کبھی نہیں دکھایا جاتا۔",
                    ).resolve(language),
                    leadingIcon = { Icon(Icons.Rounded.Home, contentDescription = null) },
                    testTag = "pr04_address_input",
                )
                Spacer(modifier = Modifier.height(Dimens.Space12))
                Text(
                    text = BilingualText("Operating Service Zones", "سروس زونز").resolve(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedSlateTeal,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    listOf("ICT-ISB" to "Islamabad (IHRA)", "LHR-PB" to "Lahore (PHC)").forEach { (code, label) ->
                        FilterChip(
                            selected = state.proServiceZones.contains(code),
                            onClick = { viewModel.toggleProZone(code) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("pr04_zone_${code.lowercase()}"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.Space8))
                Text(
                    text = BilingualText("Spoken Languages", "زبانیں").resolve(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.mutedSlateTeal,
                )
                FlowRow(horizontalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                    listOf("en" to "English", "ur" to "Urdu").forEach { (code, label) ->
                        FilterChip(
                            selected = state.proSpokenLanguages.contains(code),
                            onClick = { viewModel.toggleProLanguage(code) },
                            label = { Text(label) },
                            modifier = Modifier.testTag("pr04_lang_$code"),
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.Space12))
                HomigoTextField(
                    value = state.proYearsExperience,
                    onValueChange = { viewModel.updateProFields(yearsExperience = it) },
                    label = BilingualText("Years of Experience", "تجربہ (سال)").resolve(language),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    testTag = "pr04_experience_input",
                )
                Spacer(modifier = Modifier.height(Dimens.Space12))
                HomigoTextField(
                    value = state.proBioSummary,
                    onValueChange = { viewModel.updateProFields(bioSummary = it) },
                    label = BilingualText("Profile Summary", "پیشہ ورانہ تعارف").resolve(language),
                    placeholder = "Registered nurse supporting post-operative home care within approved scope.",
                    singleLine = false,
                    errorMessage = fieldErrors["proBio"]?.resolve(language),
                    testTag = "pr04_bio_input",
                )
            }

            // Transparency Card: Public vs Private Split
            HomigoCard(containerColor = colors.softAquaTint.copy(alpha = 0.5f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    Icon(Icons.Rounded.VisibilityOff, contentDescription = null, tint = colors.deepTeal)
                    Text(
                        text = BilingualText("Privacy Split Preview", "رازداری کا خلاصہ").resolve(language),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
                Spacer(modifier = Modifier.height(Dimens.Space4))
                Text(
                    text = BilingualText(
                        "Visible Later (Only after credential review): Name, verified face photo, approved service zones, languages.\nAlways Hidden: Private address, personal phone, CNIC, raw documents.",
                        "تصدیق کے بعد ظاہر: نام، حقیقی تصویر، سروس زون، زبانیں۔\nہمیشہ خفیہ: گھر کا پتہ، ذاتی فون، شناختی کارڈ اور دستاویزات۔",
                    ).resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.deepTeal,
                )
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}
