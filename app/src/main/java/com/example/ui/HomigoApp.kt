package com.example.ui

import android.content.Intent
import android.net.Uri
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
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.DesignServices
import androidx.compose.material.icons.rounded.FamilyRestroom
import androidx.compose.material.icons.rounded.Language
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Palette
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Text
import androidx.compose.material3.windowsizeclass.WindowWidthSizeClass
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
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BilingualText
import com.example.core.i18n.ClinicalTermExpander
import com.example.core.i18n.HomigoDateTimeFormatter
import com.example.core.state.ActiveScreenContext
import com.example.core.state.HomigoUiState
import com.example.core.state.PortalMode
import com.example.navigation.DesignSystemAuditRoute
import com.example.navigation.PatientFoundationRoute
import com.example.navigation.PortalGatewayRoute
import com.example.navigation.ProfessionalFoundationRoute
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoConfirmDialog
import com.example.ui.components.HomigoConsentCheckbox
import com.example.ui.components.HomigoEmergencyBanner
import com.example.ui.components.HomigoPrimaryButton
import com.example.ui.components.HomigoScreenScaffold
import com.example.ui.components.HomigoSecondaryButton
import com.example.ui.components.HomigoStatusBadge
import com.example.ui.components.HomigoTextField
import com.example.ui.components.HomigoWordmarkHeader
import com.example.ui.components.StatusTone
import com.example.ui.theme.Dimens
import com.example.ui.theme.LocalHomigoColors

@Composable
fun HomigoApp(
    widthSizeClass: WindowWidthSizeClass,
    viewModel: MainViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val language by viewModel.languageFlow.collectAsStateWithLifecycle()
    val screenContext by viewModel.screenContextFlow.collectAsStateWithLifecycle()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: ""

    val useNavigationRail = widthSizeClass != WindowWidthSizeClass.Compact

    val onNavigateDestination: (Any) -> Unit = { route ->
        navController.navigate(route) {
            launchSingleTop = true
        }
    }

    Row(modifier = Modifier.fillMaxSize()) {
        if (useNavigationRail) {
            NavigationRail(
                containerColor = MaterialTheme.colorScheme.surface,
            ) {
                Spacer(modifier = Modifier.height(Dimens.Space16))
                NavigationRailItem(
                    selected = currentRoute.contains("PortalGatewayRoute"),
                    onClick = { onNavigateDestination(PortalGatewayRoute) },
                    icon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null) },
                    label = { Text(BilingualText("Portal", "پورٹل").resolve(language)) },
                    modifier = Modifier.testTag("rail_portal"),
                )
                NavigationRailItem(
                    selected = currentRoute.contains("PatientFoundationRoute"),
                    onClick = {
                        viewModel.selectPortal(PortalMode.PATIENT)
                        onNavigateDestination(PatientFoundationRoute)
                    },
                    icon = { Icon(Icons.Rounded.FamilyRestroom, contentDescription = null) },
                    label = { Text(BilingualText("Patient", "مریض").resolve(language)) },
                    modifier = Modifier.testTag("rail_patient"),
                )
                NavigationRailItem(
                    selected = currentRoute.contains("ProfessionalFoundationRoute"),
                    onClick = {
                        viewModel.selectPortal(PortalMode.PROFESSIONAL)
                        onNavigateDestination(ProfessionalFoundationRoute)
                    },
                    icon = { Icon(Icons.Rounded.MedicalServices, contentDescription = null) },
                    label = { Text(BilingualText("Pro", "ماہر").resolve(language)) },
                    modifier = Modifier.testTag("rail_professional"),
                )
                NavigationRailItem(
                    selected = currentRoute.contains("DesignSystemAuditRoute"),
                    onClick = { onNavigateDestination(DesignSystemAuditRoute) },
                    icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                    label = { Text(BilingualText("System", "سسٹم").resolve(language)) },
                    modifier = Modifier.testTag("rail_design_system"),
                )
            }
        }

        Column(modifier = Modifier.weight(1f)) {
            NavHost(
                navController = navController,
                startDestination = PortalGatewayRoute,
                modifier = Modifier.weight(1f),
            ) {
                composable<PortalGatewayRoute> {
                    PortalGatewayScreen(
                        language = language,
                        screenContext = screenContext,
                        uiState = uiState,
                        onSelectLanguage = viewModel::setLanguage,
                        onEnterPatientPortal = {
                            viewModel.selectPortal(PortalMode.PATIENT)
                            onNavigateDestination(PatientFoundationRoute)
                        },
                        onEnterProfessionalPortal = {
                            viewModel.selectPortal(PortalMode.PROFESSIONAL)
                            onNavigateDestination(ProfessionalFoundationRoute)
                        },
                        onOpenDesignAudit = { onNavigateDestination(DesignSystemAuditRoute) },
                        onResetState = viewModel::resetPreviewState,
                    )
                }

                composable<PatientFoundationRoute> {
                    FoundationWorkspaceScreen(
                        title = BilingualText("Patient Foundation (Phase 1)", "مریض پورٹل فاؤنڈیشن").resolve(language),
                        subtitle = BilingualText(
                            "Phase 1 ready shell for PA-01..PA-36 screens, bilingual expansion, and Rescue 1122 safety.",
                            "فیز 1 مریض سکرینز، دو لسانی سہولت اور ریسکیو 1122 حفاظتی نظام کے لیے تیار۔",
                        ).resolve(language),
                        illustrationResId = R.drawable.illus_consult_home,
                        illustrationDesc = "Patient teleconsultation illustration",
                        isPatientPortal = true,
                        language = language,
                        screenContext = screenContext,
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onUpdatePhone = viewModel::updateSamplePhone,
                        onUpdateConsent = viewModel::updateConsentAccepted,
                        onOpenDesignAudit = { onNavigateDestination(DesignSystemAuditRoute) },
                        onResetState = viewModel::resetPreviewState,
                    )
                }

                composable<ProfessionalFoundationRoute> {
                    FoundationWorkspaceScreen(
                        title = BilingualText("Professional Foundation (Phase 1)", "پروفیشنل پورٹل فاؤنڈیشن").resolve(language),
                        subtitle = BilingualText(
                            "Isolated provider workspace ready for PR-01..PR-32 credentialing, scope matrix, and clinical logs.",
                            "پروفیشنل اسناد، دائرہ کار اور کلینیکل ریکارڈ کے لیے الگ محفوظ پورٹل۔",
                        ).resolve(language),
                        illustrationResId = R.drawable.illus_nurse_care,
                        illustrationDesc = "Professional home nursing care illustration",
                        isPatientPortal = false,
                        language = language,
                        screenContext = screenContext,
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onUpdatePhone = viewModel::updateSamplePhone,
                        onUpdateConsent = viewModel::updateConsentAccepted,
                        onOpenDesignAudit = { onNavigateDestination(DesignSystemAuditRoute) },
                        onResetState = viewModel::resetPreviewState,
                    )
                }

                composable<DesignSystemAuditRoute> {
                    DesignSystemAuditScreen(
                        language = language,
                        screenContext = screenContext,
                        uiState = uiState,
                        onBack = { navController.popBackStack() },
                        onSelectState = viewModel::selectPreviewState,
                        onResetState = viewModel::resetPreviewState,
                    )
                }
            }

            if (!useNavigationRail) {
                NavigationBar(
                    containerColor = MaterialTheme.colorScheme.surface,
                ) {
                    NavigationBarItem(
                        selected = currentRoute.contains("PortalGatewayRoute"),
                        onClick = { onNavigateDestination(PortalGatewayRoute) },
                        icon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null) },
                        label = { Text(BilingualText("Portal", "پورٹل").resolve(language)) },
                        modifier = Modifier.testTag("nav_portal"),
                    )
                    NavigationBarItem(
                        selected = currentRoute.contains("PatientFoundationRoute"),
                        onClick = {
                            viewModel.selectPortal(PortalMode.PATIENT)
                            onNavigateDestination(PatientFoundationRoute)
                        },
                        icon = { Icon(Icons.Rounded.FamilyRestroom, contentDescription = null) },
                        label = { Text(BilingualText("Patient", "مریض").resolve(language)) },
                        modifier = Modifier.testTag("nav_patient"),
                    )
                    NavigationBarItem(
                        selected = currentRoute.contains("ProfessionalFoundationRoute"),
                        onClick = {
                            viewModel.selectPortal(PortalMode.PROFESSIONAL)
                            onNavigateDestination(ProfessionalFoundationRoute)
                        },
                        icon = { Icon(Icons.Rounded.MedicalServices, contentDescription = null) },
                        label = { Text(BilingualText("Pro", "ماہر").resolve(language)) },
                        modifier = Modifier.testTag("nav_professional"),
                    )
                    NavigationBarItem(
                        selected = currentRoute.contains("DesignSystemAuditRoute"),
                        onClick = { onNavigateDestination(DesignSystemAuditRoute) },
                        icon = { Icon(Icons.Rounded.Palette, contentDescription = null) },
                        label = { Text(BilingualText("System", "سسٹم").resolve(language)) },
                        modifier = Modifier.testTag("nav_design_system"),
                    )
                }
            }
        }
    }
}

@Composable
private fun PortalGatewayScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    uiState: HomigoUiState<FoundationShellData>,
    onSelectLanguage: (AppLanguage) -> Unit,
    onEnterPatientPortal: () -> Unit,
    onEnterProfessionalPortal: () -> Unit,
    onOpenDesignAudit: () -> Unit,
    onResetState: () -> Unit,
) {
    val context = LocalContext.current
    val colors = LocalHomigoColors.current

    HomigoScreenScaffold(
        title = BilingualText("Homigo Care", "ہومیگو کیئر").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onRetry = onResetState,
        onGrantPermission = onResetState,
        onReauthenticate = onResetState,
        topActions = {
            FilterChip(
                selected = language == AppLanguage.URDU,
                onClick = {
                    val next = if (language == AppLanguage.ENGLISH) AppLanguage.URDU else AppLanguage.ENGLISH
                    onSelectLanguage(next)
                },
                label = {
                    Text(if (language == AppLanguage.ENGLISH) "اردو" else "EN")
                },
                leadingIcon = {
                    Icon(
                        imageVector = Icons.Rounded.Language,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp),
                    )
                },
                colors = FilterChipDefaults.filterChipColors(
                    selectedContainerColor = colors.softAquaTint,
                    selectedLabelColor = colors.deepTeal,
                ),
                modifier = Modifier
                    .padding(end = Dimens.Space8)
                    .testTag("language_toggle_chip"),
            )
        },
        bottomAction = {
            HomigoSecondaryButton(
                text = BilingualText("Inspect Design System & 8 States", "ڈیزائن سسٹم اور 8 حالتیں دیکھیں").resolve(language),
                onClick = onOpenDesignAudit,
                icon = Icons.Rounded.DesignServices,
                testTag = "open_design_system_button",
            )
        },
    ) { data, _, _ ->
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
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.logo_homigo_emblem),
                        contentDescription = BilingualText("Homigo Care emblem", "ہومیگو کیئر نشان").resolve(language),
                        modifier = Modifier.size(Dimens.EmblemSize),
                        contentScale = ContentScale.Fit,
                    )
                    HomigoWordmarkHeader(showTagline = true)
                    HomigoStatusBadge(
                        label = BilingualText("Phase 1 Foundation Active", "فیز 1 فاؤنڈیشن فعال").resolve(language),
                        tone = StatusTone.VERIFIED,
                    )
                }
            }

            HomigoEmergencyBanner(
                language = language,
                onCallRescue1122 = {
                    val intent = Intent(Intent.ACTION_DIAL, Uri.parse("tel:1122"))
                    context.startActivity(intent)
                },
            )

            Text(
                text = BilingualText("Choose Your Workspace", "اپنا پورٹل منتخب کریں").resolve(language),
                style = MaterialTheme.typography.titleLarge,
            )

            HomigoCard(
                onClick = onEnterPatientPortal,
                testTag = "portal_patient_card",
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.illus_medicines_bag),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BilingualText("Patient & Family Portal", "مریض اور خاندان پورٹل").resolve(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(Dimens.Space4))
                        Text(
                            text = BilingualText(
                                "36 planned screens: home nursing, consultations, Health Passport & family care.",
                                "36 اسکرینز: گھریلو نرسنگ، ڈاکٹر مشاورت، ہیلتھ پاسپورٹ اور خاندانی نگہداشت۔",
                            ).resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedSlateTeal,
                        )
                    }
                }
            }

            HomigoCard(
                onClick = onEnterProfessionalPortal,
                testTag = "portal_professional_card",
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
                ) {
                    Image(
                        painter = painterResource(id = R.drawable.illus_nurse_care),
                        contentDescription = null,
                        modifier = Modifier.size(64.dp),
                        contentScale = ContentScale.Fit,
                    )
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BilingualText("Professional & Partner Portal", "طبی ماہر اور پارٹنر پورٹل").resolve(language),
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                        )
                        Spacer(modifier = Modifier.height(Dimens.Space4))
                        Text(
                            text = BilingualText(
                                "32 planned screens: isolated sign-in, credentials, scope matrix, MAR & visits.",
                                "32 اسکرینز: الگ لاگ ان، اسناد، دائرہ کار، ادویات کا ریکارڈ اور وزٹس۔",
                            ).resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedSlateTeal,
                        )
                    }
                }
            }

            HomigoCard {
                Text(
                    text = BilingualText("Local Persistence & Audit Status", "مقامی ڈیٹا بیس اور آڈٹ اسٹیٹس").resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(Dimens.Space4))
                Text(
                    text = BilingualText(
                        "Room append-only audit events recorded: ${data.recentAuditCount}",
                        "روم آڈٹ ایونٹس محفوظ: ${data.recentAuditCount}",
                    ).resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedSlateTeal,
                )
            }

            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

@Composable
private fun FoundationWorkspaceScreen(
    title: String,
    subtitle: String,
    illustrationResId: Int,
    illustrationDesc: String,
    isPatientPortal: Boolean,
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    uiState: HomigoUiState<FoundationShellData>,
    onBack: () -> Unit,
    onUpdatePhone: (String) -> Unit,
    onUpdateConsent: (Boolean) -> Unit,
    onOpenDesignAudit: () -> Unit,
    onResetState: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    var showConfirmDialog by remember { mutableStateOf(false) }

    if (showConfirmDialog) {
        HomigoConfirmDialog(
            title = BilingualText("Confirm Phase 1 Governance Check", "گورننس تصدیق").resolve(language),
            message = BilingualText(
                "Phase 2 (Auth & Credentials) is scheduled next per roadmap. No clinical booking is active yet.",
                "فیز 2 (لاگ ان اور اسناد) روڈ میپ کے مطابق اگلا مرحلہ ہے۔ ابھی کوئی بکنگ فعال نہیں ہے۔",
            ).resolve(language),
            confirmLabel = BilingualText("Understood", "سمجھ گیا").resolve(language),
            cancelLabel = BilingualText("Close", "بند کریں").resolve(language),
            onConfirm = { showConfirmDialog = false },
            onDismiss = { showConfirmDialog = false },
        )
    }

    HomigoScreenScaffold(
        title = title,
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        onRetry = onResetState,
        onGrantPermission = onResetState,
        onReauthenticate = onResetState,
        bottomAction = {
            HomigoPrimaryButton(
                text = BilingualText("Verify Phase 1 Readiness", "فیز 1 کی تیاری چیک کریں").resolve(language),
                onClick = { showConfirmDialog = true },
                testTag = "workspace_verify_button",
            )
        },
    ) { data, fieldErrors, _ ->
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
                        painter = painterResource(id = illustrationResId),
                        contentDescription = illustrationDesc,
                        modifier = Modifier
                            .height(140.dp)
                            .fillMaxWidth(),
                        contentScale = ContentScale.Fit,
                    )
                    Text(
                        text = subtitle,
                        style = MaterialTheme.typography.bodyMedium,
                        color = colors.mutedSlateTeal,
                    )
                }
            }

            HomigoTextField(
                value = data.samplePhoneInput,
                onValueChange = onUpdatePhone,
                label = BilingualText("Pakistani Mobile (+92 3XX)", "پاکستانی موبائل نمبر").resolve(language),
                placeholder = "+92 300 1234567",
                errorMessage = fieldErrors["phone"]?.resolve(language),
                helperText = BilingualText(
                    "Draft-safe input token validated in Phase 2.",
                    "فیز 2 میں تصدیق کے لیے محفوظ ان پٹ فیلڈ۔",
                ).resolve(language),
                testTag = "foundation_phone_input",
            )

            HomigoConsentCheckbox(
                checked = data.consentAccepted,
                onCheckedChange = onUpdateConsent,
                title = BilingualText("Unbundled Care Terms Consent", "علاج کی شرائط کی الگ رضامندی").resolve(language),
                description = BilingualText(
                    "Never pre-ticked. Separate from marketing, location, and family access.",
                    "کبھی پہلے سے منتخب نہیں۔ مارکیٹنگ، لوکیشن اور خاندانی رسائی سے الگ۔",
                ).resolve(language),
                isRequired = true,
                testTag = "foundation_consent_checkbox",
            )

            if (isPatientPortal) {
                HomigoCard {
                    Text(
                        text = BilingualText("Plain-Language Clinical Expansion", "سادہ زبان میں طبی اصطلاحات").resolve(language),
                        style = MaterialTheme.typography.titleSmall,
                    )
                    Spacer(modifier = Modifier.height(Dimens.Space4))
                    Text(
                        text = "IV -> ${ClinicalTermExpander.expandForPatient("IV", language)}\nBP -> ${ClinicalTermExpander.expandForPatient("BP", language)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedSlateTeal,
                    )
                }
            }

            HomigoSecondaryButton(
                text = BilingualText("Open 8-State & Token Harness", "8 حالتوں کا ٹیسٹ دیکھیں").resolve(language),
                onClick = onOpenDesignAudit,
                testTag = "workspace_open_audit",
            )
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun DesignSystemAuditScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    uiState: HomigoUiState<FoundationShellData>,
    onBack: () -> Unit,
    onSelectState: (Phase1PreviewStateOption) -> Unit,
    onResetState: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    val currentOption = (uiState as? HomigoUiState.Success)?.data?.activePreviewState
        ?: (uiState as? HomigoUiState.ValidationError)?.draftData?.activePreviewState
        ?: (uiState as? HomigoUiState.OfflineRetry)?.cachedOrDraftData?.activePreviewState
        ?: Phase1PreviewStateOption.SUCCESS

    HomigoScreenScaffold(
        title = BilingualText("Design System & 8 States", "ڈیزائن سسٹم اور 8 حالتیں").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        onRetry = onResetState,
        onGrantPermission = onResetState,
        onReauthenticate = onResetState,
        bottomAction = {
            HomigoPrimaryButton(
                text = BilingualText("Reset to Success State", "نارمل حالت بحال کریں").resolve(language),
                onClick = onResetState,
                testTag = "reset_state_button",
            )
        },
    ) { data, _, _ ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(Dimens.Space16),
        ) {
            Spacer(modifier = Modifier.height(Dimens.Space8))
            HomigoCard {
                Text(
                    text = BilingualText("8 Mandatory UI States Switcher", "8 لازمی اسکرین حالتیں").resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    Phase1PreviewStateOption.entries.forEach { option ->
                        FilterChip(
                            selected = currentOption == option,
                            onClick = { onSelectState(option) },
                            label = { Text(option.name) },
                            modifier = Modifier.testTag("state_chip_${option.name.lowercase()}"),
                        )
                    }
                }
            }

            HomigoCard {
                Text(
                    text = BilingualText("Semantic Status Tokens (Icon + Text)", "اسٹیٹس بیجز").resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                    verticalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    HomigoStatusBadge("Verified Credential", StatusTone.VERIFIED)
                    HomigoStatusBadge("Pending Review", StatusTone.WARNING)
                    HomigoStatusBadge("Red-Flag Alert", StatusTone.CRITICAL)
                    HomigoStatusBadge("Manual Check", StatusTone.INFO)
                }
            }

            HomigoCard {
                Text(
                    text = BilingualText("Recent Room Audit Events", "حالیہ آڈٹ لاگز").resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                if (data.recentAudits.isEmpty()) {
                    Text(
                        text = BilingualText("Switch language or portal to record append-only audit logs.", "آڈٹ لاگ دیکھنے کے لیے زبان یا پورٹل تبدیل کریں۔").resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedSlateTeal,
                    )
                } else {
                    data.recentAudits.forEach { audit ->
                        Text(
                            text = "${audit.action} • ${HomigoDateTimeFormatter.formatLocalDateTime(audit.timestampUtc, language)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedSlateTeal,
                        )
                    }
                }
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}
