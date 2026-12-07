package com.example.ui.auth

import android.net.Uri
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Badge
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.LocalHospital
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.PhotoLibrary
import androidx.compose.material.icons.rounded.Sms
import androidx.compose.material3.AlertDialog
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BilingualText
import com.example.core.security.PiiMasker
import com.example.core.state.ActiveScreenContext
import com.example.core.state.HomigoUiState
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoPrimaryButton
import com.example.ui.components.HomigoScreenScaffold
import com.example.ui.components.HomigoSecondaryButton
import com.example.ui.components.HomigoStatusBadge
import com.example.ui.components.HomigoTextField
import com.example.ui.components.StatusTone
import com.example.ui.theme.Dimens
import com.example.ui.theme.LocalHomigoColors

/**
 * PA-04 OTP Verification (DEMO / SIMULATED per BUG-001)
 * 6-digit OTP field, resend cooldown timer, SMS default / WhatsApp alternative + fallback,
 * change-number action, and explicit prototype disclaimer.
 */
@Composable
fun PatientOtpScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    draft: Phase2AuthDraftState,
    viewModel: Phase2AuthViewModel,
    onBack: () -> Unit,
    onChangeNumber: () -> Unit,
    onVerified: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    val maskedTarget = PiiMasker.maskPhone(
        PiiMasker.normalizePakistaniMobileE164(draft.patientPhone) ?: draft.patientPhone,
    )
    val uiState = if (draft.fieldErrors.isNotEmpty()) {
        HomigoUiState.ValidationError(
            draftData = draft,
            fieldErrors = draft.fieldErrors,
            bannerMessage = BilingualText(
                "Please check the 6-digit code and try again.",
                "براہ کرم 6 ہندسوں کا کوڈ چیک کریں۔",
            ),
        )
    } else {
        HomigoUiState.Success(draft)
    }

    HomigoScreenScaffold(
        title = BilingualText("Verify Mobile Number (PA-04)", "موبائل نمبر کی تصدیق (PA-04)").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        bottomAction = {
            HomigoPrimaryButton(
                text = BilingualText("Verify Code (Demo)", "کوڈ کی تصدیق کریں (ڈیمو)").resolve(language),
                loading = draft.isSubmitting,
                onClick = { viewModel.verifyOtpDemo(onVerified) },
                testTag = "pa04_verify_btn",
            )
        },
    ) { state, fieldErrors, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space16),
        ) {
            Spacer(modifier = Modifier.height(Dimens.Space8))

            HomigoCard(containerColor = colors.warningBg, borderColor = colors.warningAmber.copy(alpha = 0.4f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    Icon(Icons.Rounded.Info, contentDescription = null, tint = colors.warningAmber)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BilingualText("DEMO / SIMULATED OTP MODE", "ڈیمو / فرضی او ٹی پی موڈ").resolve(language),
                            style = MaterialTheme.typography.titleSmall,
                            color = colors.warningAmber,
                            fontWeight = FontWeight.Bold,
                        )
                        Text(
                            text = BilingualText(
                                "Live Pakistani SMS/WhatsApp BSP is not connected yet (BUG-001). Use demo code ${state.otpDemoExpectedCode} to test verification.",
                                "لائیو پاکستانی ایس ایم ایس گیٹ وے منسلک نہیں ہے۔ آزمائش کے لیے ڈیمو کوڈ ${state.otpDemoExpectedCode} درج کریں۔",
                            ).resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                        )
                    }
                }
            }

            if (state.authBannerMessage != null || state.authSuccessMessage != null) {
                HomigoCard(
                    containerColor = if (state.authBannerMessage != null) colors.criticalBg else colors.verifiedBg,
                ) {
                    Text(
                        text = (state.authBannerMessage ?: state.authSuccessMessage)?.resolve(language).orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                    )
                }
            }

            HomigoCard {
                Text(
                    text = BilingualText(
                        "Code requested via ${state.patientPhoneChannel.name} for $maskedTarget",
                        "${state.patientPhoneChannel.label.resolve(language)} کے ذریعے $maskedTarget پر کوڈ",
                    ).resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(Dimens.Space12))
                HomigoTextField(
                    value = state.otpCodeInput,
                    onValueChange = viewModel::updateOtpInput,
                    label = BilingualText("6-Digit Verification Code", "6 ہندسوں کا تصدیقی کوڈ").resolve(language),
                    placeholder = "482910",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    errorMessage = fieldErrors["otp"]?.resolve(language),
                    helperText = BilingualText(
                        "Attempts used: ${state.otpAttemptsCount}/3",
                        "استعمال شدہ کوششیں: ${state.otpAttemptsCount}/3",
                    ).resolve(language),
                    testTag = "pa04_otp_input",
                )
                Spacer(modifier = Modifier.height(Dimens.Space12))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    HomigoSecondaryButton(
                        text = if (state.otpResendSecondsRemaining > 0) {
                            BilingualText(
                                "Resend (${state.otpResendSecondsRemaining}s)",
                                "دوبارہ بھیجیں (${state.otpResendSecondsRemaining}s)",
                            ).resolve(language)
                        } else {
                            BilingualText("Resend Code", "کوڈ دوبارہ بھیجیں").resolve(language)
                        },
                        enabled = state.otpResendSecondsRemaining == 0,
                        onClick = viewModel::startOtpResendCooldown,
                        modifier = Modifier.weight(1f),
                        testTag = "pa04_resend_btn",
                    )
                    if (state.patientPhoneChannel == PhoneChannelOption.WHATSAPP) {
                        HomigoSecondaryButton(
                            text = BilingualText("Use SMS Fallback", "ایس ایم ایس استعمال کریں").resolve(language),
                            icon = Icons.Rounded.Sms,
                            onClick = viewModel::switchOtpToSmsFallback,
                            modifier = Modifier.weight(1f),
                            testTag = "pa04_sms_fallback_btn",
                        )
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.Space8))
                TextButton(
                    onClick = onChangeNumber,
                    modifier = Modifier.testTag("pa04_change_number_btn"),
                ) {
                    Text(BilingualText("Change Mobile Number", "موبائل نمبر تبدیل کریں").resolve(language))
                }
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

/**
 * PA-05 Identity Verification
 * CNIC masked input + Android Photo Picker front/back selection (zero broad storage permissions) +
 * Manual review state + approved urgent exception routing note.
 */
@Composable
fun PatientIdentityScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    draft: Phase2AuthDraftState,
    viewModel: Phase2AuthViewModel,
    onBack: () -> Unit,
    onCompleted: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    var showUrgentSopDialog by remember { mutableStateOf(false) }

    val frontPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setCnicPhotoHint(isFront = true, uriHint = uri.lastPathSegment ?: "picker_front_selected")
        }
    }
    val backPicker = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia(),
    ) { uri: Uri? ->
        if (uri != null) {
            viewModel.setCnicPhotoHint(isFront = false, uriHint = uri.lastPathSegment ?: "picker_back_selected")
        }
    }

    if (showUrgentSopDialog) {
        AlertDialog(
            onDismissRequest = { showUrgentSopDialog = false },
            icon = { Icon(Icons.Rounded.LocalHospital, contentDescription = null, tint = colors.criticalRed) },
            title = { Text(BilingualText("Urgent Clinical Exception SOP", "فوری طبی استثنا کا طریقہ").resolve(language)) },
            text = {
                Text(
                    BilingualText(
                        "If urgent medical help is needed before CNIC manual review completes, call Rescue 1122 for emergencies or route to clinician triage. Clinical safeguards are never bypassed.",
                        "اگر دستی شناختی جائزہ مکمل ہونے سے پہلے فوری طبی مدد درکار ہو تو ایمرجنسی میں 1122 پر کال کریں۔ حفاظتی اصول کبھی نظرانداز نہیں ہوتے۔",
                    ).resolve(language),
                )
            },
            confirmButton = {
                TextButton(onClick = { showUrgentSopDialog = false }) {
                    Text(BilingualText("Understood", "سمجھ گیا").resolve(language))
                }
            },
        )
    }

    val uiState = if (draft.fieldErrors.isNotEmpty()) {
        HomigoUiState.ValidationError(
            draftData = draft,
            fieldErrors = draft.fieldErrors,
            bannerMessage = BilingualText(
                "Resolve highlighted identity fields to submit for manual review.",
                "دستی جائزے کے لیے نشاندہی شدہ معلومات مکمل کریں۔",
            ),
        )
    } else {
        HomigoUiState.Success(draft)
    }

    HomigoScreenScaffold(
        title = BilingualText("Identity Verification (PA-05)", "شناختی تصدیق (PA-05)").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        bottomAction = {
            HomigoPrimaryButton(
                text = BilingualText("Submit for Manual Review", "دستی جائزے کے لیے جمع کریں").resolve(language),
                loading = draft.isSubmitting,
                onClick = { viewModel.submitPatientIdentityVerification(language, onCompleted) },
                testTag = "pa05_submit_identity_btn",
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

            HomigoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    Icon(Icons.Rounded.Lock, contentDescription = null, tint = colors.deepTeal)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BilingualText("Review Status: ${if (state.patientIdentitySubmitted) "MANUAL_REVIEW_PENDING (DEMO)" else "NOT_SUBMITTED"}", "اسٹیٹس: جائزے کا منتظر").resolve(language),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = BilingualText(
                                "Masked in UI, strictly encrypted in production, restricted to trained verifiers. No live NADRA API connected in prototype (BUG-002).",
                                "یو آئی میں شناختی کارڈ نمبر مخفی رکھا جاتا ہے۔ پروٹوٹائپ میں نادرا اے پی آئی منسلک نہیں ہے۔",
                            ).resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedSlateTeal,
                        )
                    }
                }
            }

            HomigoCard {
                HomigoTextField(
                    value = state.cnicInput,
                    onValueChange = viewModel::updateCnicInput,
                    label = BilingualText("13-Digit Pakistani CNIC", "13 ہندسوں کا شناختی کارڈ نمبر").resolve(language),
                    placeholder = "61101-1234567-1",
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    errorMessage = fieldErrors["cnic"]?.resolve(language),
                    helperText = if (PiiMasker.isValidCnic(state.cnicInput)) {
                        "UI Masked Preview: ${PiiMasker.maskCnic(state.cnicInput)}"
                    } else {
                        BilingualText("Stored masked in account summary.", "اکاؤنٹ میں مخفی شکل میں محفوظ۔").resolve(language)
                    },
                    leadingIcon = { Icon(Icons.Rounded.Badge, contentDescription = null) },
                    testTag = "pa05_cnic_input",
                )

                Spacer(modifier = Modifier.height(Dimens.Space12))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    HomigoSecondaryButton(
                        text = if (state.cnicFrontUriHint != null) {
                            BilingualText("Front Selected", "سامنے منتخب").resolve(language)
                        } else {
                            BilingualText("Pick CNIC Front", "سامنے کی تصویر").resolve(language)
                        },
                        icon = if (state.cnicFrontUriHint != null) Icons.Rounded.CheckCircle else Icons.Rounded.PhotoLibrary,
                        onClick = {
                            frontPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "pa05_pick_front_btn",
                    )
                    HomigoSecondaryButton(
                        text = if (state.cnicBackUriHint != null) {
                            BilingualText("Back Selected", "پیچھے منتخب").resolve(language)
                        } else {
                            BilingualText("Pick CNIC Back", "پچھلی تصویر").resolve(language)
                        },
                        icon = if (state.cnicBackUriHint != null) Icons.Rounded.CheckCircle else Icons.Rounded.PhotoLibrary,
                        onClick = {
                            backPicker.launch(PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly))
                        },
                        modifier = Modifier.weight(1f),
                        testTag = "pa05_pick_back_btn",
                    )
                }
                fieldErrors["cnicFront"]?.let { err ->
                    Spacer(modifier = Modifier.height(Dimens.Space4))
                    Text(err.resolve(language), style = MaterialTheme.typography.bodySmall, color = colors.criticalRed)
                }
            }

            HomigoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween,
                    modifier = Modifier.fillMaxWidth(),
                ) {
                    HomigoStatusBadge(
                        label = BilingualText("Zero Storage Permission Used", "کوئی اسٹوریج اجازت درکار نہیں").resolve(language),
                        tone = StatusTone.VERIFIED,
                    )
                    TextButton(
                        onClick = { showUrgentSopDialog = true },
                        modifier = Modifier.testTag("pa05_urgent_sop_btn"),
                    ) {
                        Text(BilingualText("Urgent Exception SOP", "فوری استثنا اصول").resolve(language))
                    }
                }
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}
