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
import androidx.compose.material.icons.automirrored.rounded.Logout
import androidx.compose.material.icons.rounded.CloudDone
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
import androidx.compose.runtime.key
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
import com.example.data.remote.FirestoreAccountDto
import com.example.data.remote.FirestorePatientProfileDto
import com.example.data.remote.FirestoreProfessionalProfileDto
import com.example.data.remote.FirestoreServiceZoneDto
import com.example.data.remote.RemoteResource
import com.example.navigation.DesignSystemAuditRoute
import com.example.navigation.PatientAccountCreationRoute
import com.example.navigation.PatientFoundationRoute
import com.example.navigation.PatientIdentityVerificationRoute
import com.example.navigation.PatientOtpVerificationRoute
import com.example.navigation.PatientSplashLanguageRoute
import com.example.navigation.PatientWelcomeOnboardingRoute
import com.example.navigation.PortalGatewayRoute
import com.example.navigation.ProIdentityProfileRoute
import com.example.navigation.ProRegistrationRoute
import com.example.navigation.ProRoleSelectionRoute
import com.example.navigation.ProSplashLoginRoute
import com.example.navigation.ProfessionalFoundationRoute
import com.example.ui.auth.PatientAccountCreationScreen
import com.example.ui.auth.PatientIdentityScreen
import com.example.ui.auth.PatientOnboardingScreen
import com.example.ui.auth.PatientOtpScreen
import com.example.ui.auth.PatientSplashScreen
import com.example.ui.auth.Phase2AuthDraftState
import com.example.ui.auth.Phase2AuthViewModel
import com.example.ui.auth.ProIdentityProfileScreen
import com.example.ui.auth.ProRegistrationScreen
import com.example.ui.auth.ProRoleSelectionScreen
import com.example.ui.auth.ProSplashLoginScreen
import com.example.ui.components.HomigoCard
import com.example.ui.components.HomigoEmergencyBanner
import com.example.ui.components.HomigoPrimaryButton
import com.example.ui.components.HomigoScreenScaffold
import com.example.ui.components.HomigoSecondaryButton
import com.example.ui.components.HomigoStatusBadge
import com.example.ui.components.HomigoWordmarkHeader
import com.example.ui.components.StatusTone
import com.example.ui.theme.Dimens
import com.example.ui.theme.LocalHomigoColors
import com.google.firebase.auth.FirebaseUser

@Composable
fun HomigoApp(
    widthSizeClass: WindowWidthSizeClass,
    viewModel: MainViewModel = viewModel(),
    authViewModel: Phase2AuthViewModel = viewModel(),
) {
    val navController = rememberNavController()
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val language by viewModel.languageFlow.collectAsStateWithLifecycle()
    val baseContext by viewModel.screenContextFlow.collectAsStateWithLifecycle()

    val currentUser by authViewModel.currentUser.collectAsStateWithLifecycle()
    val authDraft by authViewModel.draft.collectAsStateWithLifecycle()
    val remoteAccountRes by authViewModel.remoteAccount.collectAsStateWithLifecycle()
    val remotePatientsRes by authViewModel.remotePatients.collectAsStateWithLifecycle()
    val remoteProRes by authViewModel.remoteProfessional.collectAsStateWithLifecycle()
    val remoteZonesRes by authViewModel.remoteServiceZones.collectAsStateWithLifecycle()

    val remoteAccount = (remoteAccountRes as? RemoteResource.Data)?.value
    val screenContext = baseContext.copy(
        activeProfileName = currentUser?.displayName?.takeIf { it.isNotBlank() }
            ?: remoteAccount?.displayName
            ?: baseContext.activeProfileName,
    )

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
            NavigationRail(containerColor = MaterialTheme.colorScheme.surface) {
                Spacer(modifier = Modifier.height(Dimens.Space16))
                NavigationRailItem(
                    selected = currentRoute.contains("PortalGatewayRoute"),
                    onClick = { onNavigateDestination(PortalGatewayRoute) },
                    icon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null) },
                    label = { Text(BilingualText("Portal", "پورٹل").resolve(language)) },
                    modifier = Modifier.testTag("rail_portal"),
                )
                NavigationRailItem(
                    selected = currentRoute.contains("Patient"),
                    onClick = {
                        viewModel.selectPortal(PortalMode.PATIENT)
                        onNavigateDestination(PatientSplashLanguageRoute)
                    },
                    icon = { Icon(Icons.Rounded.FamilyRestroom, contentDescription = null) },
                    label = { Text(BilingualText("Patient", "مریض").resolve(language)) },
                    modifier = Modifier.testTag("rail_patient"),
                )
                NavigationRailItem(
                    selected = currentRoute.contains("Pro"),
                    onClick = {
                        viewModel.selectPortal(PortalMode.PROFESSIONAL)
                        onNavigateDestination(ProSplashLoginRoute)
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
                        currentUser = currentUser,
                        draft = authDraft,
                        onSelectLanguage = viewModel::setLanguage,
                        onEnterPatientPortal = {
                            viewModel.selectPortal(PortalMode.PATIENT)
                            onNavigateDestination(PatientSplashLanguageRoute)
                        },
                        onEnterProfessionalPortal = {
                            viewModel.selectPortal(PortalMode.PROFESSIONAL)
                            onNavigateDestination(ProSplashLoginRoute)
                        },
                        onSignOut = {
                            authViewModel.signOutSafely {
                                navController.popBackStack(PortalGatewayRoute, inclusive = false)
                            }
                        },
                        onOpenDesignAudit = { onNavigateDestination(DesignSystemAuditRoute) },
                        onResetState = viewModel::resetPreviewState,
                    )
                }

                // --- Patient Auth & Identity Gate (PA-01..PA-05) ---
                composable<PatientSplashLanguageRoute> {
                    PatientSplashScreen(
                        language = language,
                        screenContext = screenContext.copy(portalMode = PortalMode.PATIENT),
                        onSelectLanguage = viewModel::setLanguage,
                        onBack = { navController.popBackStack() },
                        onContinue = { onNavigateDestination(PatientWelcomeOnboardingRoute) },
                    )
                }

                composable<PatientWelcomeOnboardingRoute> {
                    PatientOnboardingScreen(
                        language = language,
                        screenContext = screenContext.copy(portalMode = PortalMode.PATIENT),
                        onBack = { navController.popBackStack() },
                        onCreateAccount = { onNavigateDestination(PatientAccountCreationRoute) },
                        onLogin = { onNavigateDestination(PatientAccountCreationRoute) },
                        onBrowseDemo = {
                            authViewModel.setBrowseDemoMode(true, PortalMode.PATIENT)
                            onNavigateDestination(PatientFoundationRoute)
                        },
                    )
                }

                composable<PatientAccountCreationRoute> {
                    PatientAccountCreationScreen(
                        language = language,
                        screenContext = screenContext.copy(portalMode = PortalMode.PATIENT),
                        currentUser = currentUser,
                        draft = authDraft,
                        viewModel = authViewModel,
                        onBack = { navController.popBackStack() },
                        onProceedToOtp = { onNavigateDestination(PatientOtpVerificationRoute) },
                    )
                }

                composable<PatientOtpVerificationRoute> {
                    PatientOtpScreen(
                        language = language,
                        screenContext = screenContext.copy(portalMode = PortalMode.PATIENT),
                        draft = authDraft,
                        viewModel = authViewModel,
                        onBack = { navController.popBackStack() },
                        onChangeNumber = { navController.popBackStack() },
                        onVerified = { onNavigateDestination(PatientIdentityVerificationRoute) },
                    )
                }

                composable<PatientIdentityVerificationRoute> {
                    PatientIdentityScreen(
                        language = language,
                        screenContext = screenContext.copy(portalMode = PortalMode.PATIENT),
                        draft = authDraft,
                        viewModel = authViewModel,
                        onBack = { navController.popBackStack() },
                        onCompleted = { onNavigateDestination(PatientFoundationRoute) },
                    )
                }

                composable<PatientFoundationRoute> {
                    key(currentUser?.uid ?: "guest_demo") {
                        PatientPhase2ReadinessScreen(
                            language = language,
                            screenContext = screenContext.copy(portalMode = PortalMode.PATIENT),
                            currentUser = currentUser,
                            draft = authDraft,
                            remoteAccountRes = remoteAccountRes,
                            remotePatientsRes = remotePatientsRes,
                            remoteZonesRes = remoteZonesRes,
                            onBack = { navController.popBackStack() },
                            onGoToAuthGate = { onNavigateDestination(PatientAccountCreationRoute) },
                            onSignOut = {
                                authViewModel.signOutSafely {
                                    navController.popBackStack(PortalGatewayRoute, inclusive = false)
                                }
                            },
                            onRetryBootstrap = authViewModel::runIdempotentBootstrap,
                        )
                    }
                }

                // --- Professional Auth & Identity Gate (PR-01..PR-04) ---
                composable<ProSplashLoginRoute> {
                    ProSplashLoginScreen(
                        language = language,
                        screenContext = screenContext.copy(portalMode = PortalMode.PROFESSIONAL),
                        currentUser = currentUser,
                        registeredPortals = remoteAccount?.registeredPortals.orEmpty(),
                        draft = authDraft,
                        viewModel = authViewModel,
                        onBack = { navController.popBackStack() },
                        onStartProRegistration = { onNavigateDestination(ProRegistrationRoute) },
                        onEnterExistingProProfile = { onNavigateDestination(ProRoleSelectionRoute) },
                    )
                }

                composable<ProRegistrationRoute> {
                    ProRegistrationScreen(
                        language = language,
                        screenContext = screenContext.copy(portalMode = PortalMode.PROFESSIONAL),
                        currentUser = currentUser,
                        draft = authDraft,
                        viewModel = authViewModel,
                        onBack = { navController.popBackStack() },
                        onProceedToRoles = { onNavigateDestination(ProRoleSelectionRoute) },
                    )
                }

                composable<ProRoleSelectionRoute> {
                    ProRoleSelectionScreen(
                        language = language,
                        screenContext = screenContext.copy(portalMode = PortalMode.PROFESSIONAL),
                        draft = authDraft,
                        viewModel = authViewModel,
                        onBack = { navController.popBackStack() },
                        onContinueToIdentity = { onNavigateDestination(ProIdentityProfileRoute) },
                    )
                }

                composable<ProIdentityProfileRoute> {
                    ProIdentityProfileScreen(
                        language = language,
                        screenContext = screenContext.copy(portalMode = PortalMode.PROFESSIONAL),
                        draft = authDraft,
                        viewModel = authViewModel,
                        onBack = { navController.popBackStack() },
                        onSaved = { onNavigateDestination(ProfessionalFoundationRoute) },
                    )
                }

                composable<ProfessionalFoundationRoute> {
                    key(currentUser?.uid ?: "guest_pro") {
                        ProPhase2ReadinessScreen(
                            language = language,
                            screenContext = screenContext.copy(portalMode = PortalMode.PROFESSIONAL),
                            currentUser = currentUser,
                            draft = authDraft,
                            remoteProRes = remoteProRes,
                            onBack = { navController.popBackStack() },
                            onEditProfile = { onNavigateDestination(ProIdentityProfileRoute) },
                            onSignOut = {
                                authViewModel.signOutSafely {
                                    navController.popBackStack(PortalGatewayRoute, inclusive = false)
                                }
                            },
                        )
                    }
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
                NavigationBar(containerColor = MaterialTheme.colorScheme.surface) {
                    NavigationBarItem(
                        selected = currentRoute.contains("PortalGatewayRoute"),
                        onClick = { onNavigateDestination(PortalGatewayRoute) },
                        icon = { Icon(Icons.Rounded.VerifiedUser, contentDescription = null) },
                        label = { Text(BilingualText("Portal", "پورٹل").resolve(language)) },
                        modifier = Modifier.testTag("nav_portal"),
                    )
                    NavigationBarItem(
                        selected = currentRoute.contains("Patient"),
                        onClick = {
                            viewModel.selectPortal(PortalMode.PATIENT)
                            onNavigateDestination(PatientSplashLanguageRoute)
                        },
                        icon = { Icon(Icons.Rounded.FamilyRestroom, contentDescription = null) },
                        label = { Text(BilingualText("Patient", "مریض").resolve(language)) },
                        modifier = Modifier.testTag("nav_patient"),
                    )
                    NavigationBarItem(
                        selected = currentRoute.contains("Pro"),
                        onClick = {
                            viewModel.selectPortal(PortalMode.PROFESSIONAL)
                            onNavigateDestination(ProSplashLoginRoute)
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
    currentUser: FirebaseUser?,
    draft: Phase2AuthDraftState,
    onSelectLanguage: (AppLanguage) -> Unit,
    onEnterPatientPortal: () -> Unit,
    onEnterProfessionalPortal: () -> Unit,
    onSignOut: () -> Unit,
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
                label = { Text(if (language == AppLanguage.ENGLISH) "اردو" else "EN") },
                leadingIcon = { Icon(Icons.Rounded.Language, contentDescription = null, modifier = Modifier.size(16.dp)) },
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
                        label = BilingualText("Phase 2 Auth & Firebase Active", "فیز 2 فائر بیس تصدیق فعال").resolve(language),
                        tone = StatusTone.VERIFIED,
                    )
                }
            }

            HomigoEmergencyBanner(
                language = language,
                onCallRescue1122 = {
                    context.startActivity(Intent(Intent.ACTION_DIAL, Uri.parse("tel:1122")))
                },
            )

            // Firebase Auth & Idempotent Bootstrap Status Card
            HomigoCard {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    Icon(Icons.Rounded.CloudDone, contentDescription = null, tint = colors.primaryTeal)
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = BilingualText("Cloud Identity & Session", "کلاؤڈ شناخت اور سیشن").resolve(language),
                            style = MaterialTheme.typography.titleSmall,
                        )
                        Text(
                            text = if (currentUser != null) {
                                val zones = draft.bootstrapStatus?.seededZonesCount ?: 0
                                BilingualText(
                                    "Authenticated: ${currentUser.email ?: currentUser.uid.take(10)} • Zones seeded: $zones",
                                    "لاگ ان: ${currentUser.email ?: currentUser.uid.take(10)}",
                                ).resolve(language)
                            } else {
                                BilingualText(
                                    "Signed out. Select a portal below to sign in with Google or browse Fictional Demo.",
                                    "لاگ آؤٹ۔ گوگل سائن ان یا ڈیمو دیکھنے کے لیے پورٹل منتخب کریں۔",
                                ).resolve(language)
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedSlateTeal,
                        )
                    }
                }
                if (currentUser != null) {
                    Spacer(modifier = Modifier.height(Dimens.Space8))
                    HomigoSecondaryButton(
                        text = BilingualText("Sign Out Safely", "محفوظ لاگ آؤٹ").resolve(language),
                        icon = Icons.AutoMirrored.Rounded.Logout,
                        onClick = onSignOut,
                        testTag = "gateway_sign_out_btn",
                    )
                }
            }

            Text(
                text = BilingualText("Choose Your Workspace", "اپنا پورٹل منتخب کریں").resolve(language),
                style = MaterialTheme.typography.titleLarge,
            )

            HomigoCard(onClick = onEnterPatientPortal, testTag = "portal_patient_card") {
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
                                "PA-01..PA-05: Bilingual onboarding, Google Sign-In, OTP & CNIC Identity Gate.",
                                "PA-01..PA-05: دو لسانی آغاز، گوگل لاگ ان، او ٹی پی اور شناختی تصدیق۔",
                            ).resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedSlateTeal,
                        )
                    }
                }
            }

            HomigoCard(onClick = onEnterProfessionalPortal, testTag = "portal_professional_card") {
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
                                "PR-01..PR-04: Isolated provider login, 18 roles, mandatory real-face photo & private address lock.",
                                "PR-01..PR-04: الگ لاگ ان، 18 کردار، حقیقی تصویر اور ذاتی پتہ رازداری۔",
                            ).resolve(language),
                            style = MaterialTheme.typography.bodySmall,
                            color = colors.mutedSlateTeal,
                        )
                    }
                }
            }

            HomigoCard {
                Text(
                    text = BilingualText("Room Append-Only Audit Events: ${data.recentAuditCount}", "روم آڈٹ ایونٹس: ${data.recentAuditCount}").resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedSlateTeal,
                )
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

@Composable
private fun PatientPhase2ReadinessScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    currentUser: FirebaseUser?,
    draft: Phase2AuthDraftState,
    remoteAccountRes: RemoteResource<FirestoreAccountDto?>,
    remotePatientsRes: RemoteResource<List<FirestorePatientProfileDto>>,
    remoteZonesRes: RemoteResource<List<FirestoreServiceZoneDto>>,
    onBack: () -> Unit,
    onGoToAuthGate: () -> Unit,
    onSignOut: () -> Unit,
    onRetryBootstrap: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    val uiState: HomigoUiState<Unit> = when {
        currentUser == null && draft.browseDemoMode -> HomigoUiState.Success(Unit)
        currentUser == null -> HomigoUiState.ExpiredUnauthorised(
            reason = BilingualText(
                "Sign in with Google or choose Browse Demo from Onboarding (PA-02) to view patient records.",
                "مریض ریکارڈ دیکھنے کے لیے گوگل سائن ان کریں یا ڈیمو موڈ منتخب کریں۔",
            ),
            safeNextActionLabel = BilingualText("Open Patient Sign-In", "مریض لاگ ان کھولیں"),
        )
        remoteAccountRes is RemoteResource.Error -> HomigoUiState.OfflineRetry(
            cachedOrDraftData = Unit,
            message = remoteAccountRes.message,
        )
        else -> HomigoUiState.Success(Unit)
    }

    val account = (remoteAccountRes as? RemoteResource.Data)?.value
    val patients = (remotePatientsRes as? RemoteResource.Data)?.value.orEmpty()
    val zones = (remoteZonesRes as? RemoteResource.Data)?.value.orEmpty()

    HomigoScreenScaffold(
        title = BilingualText("Patient Identity Summary", "مریض شناخت کا خلاصہ").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        onRetry = onRetryBootstrap,
        onReauthenticate = onGoToAuthGate,
        bottomAction = {
            if (currentUser != null) {
                HomigoSecondaryButton(
                    text = BilingualText("Sign Out Safely", "محفوظ لاگ آؤٹ").resolve(language),
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    onClick = onSignOut,
                    testTag = "patient_summary_signout_btn",
                )
            } else {
                HomigoPrimaryButton(
                    text = BilingualText("Create Real Demo Account (PA-03)", "اکاؤنٹ بنائیں (PA-03)").resolve(language),
                    onClick = onGoToAuthGate,
                    testTag = "patient_summary_create_account_btn",
                )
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
            if (currentUser == null && draft.browseDemoMode) {
                HomigoCard(containerColor = colors.warningBg) {
                    Text(
                        text = BilingualText(
                            "READ-ONLY FICTIONAL DEMO PREVIEW — Zero real personal or Firestore records loaded.",
                            "صرف فرضی ڈیمو پیش نظارہ — کوئی حقیقی یا کلاؤڈ ریکارڈ لوڈ نہیں کیا گیا۔",
                        ).resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        fontWeight = FontWeight.Bold,
                    )
                }
            }

            HomigoCard {
                Text(
                    text = BilingualText("Identity Gate Status", "شناختی تصدیق اسٹیٹس").resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                Text(
                    text = if (currentUser != null) {
                        "Account: ${account?.displayName ?: currentUser.displayName ?: "Authenticated"}\n" +
                            "CNIC: ${account?.cnicMasked ?: "Not Submitted"}\n" +
                            "Review State: ${account?.identityStatus ?: "NOT_SUBMITTED"}\n" +
                            "Phone Mode: ${account?.phoneVerificationMode ?: "UNVERIFIED"}\n" +
                            "Linked Patient Profiles: ${patients.size}"
                    } else {
                        "Demo Patient: Ayesha Khan (FICTIONAL)\nCNIC: *****-****123-7 (DEMO)\nStatus: Fictional Browse Mode"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedSlateTeal,
                )
            }

            HomigoCard {
                Text(
                    text = BilingualText("Service Zones (Firestore Seeded)", "سروس زونز (فائر اسٹور)").resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                )
                Spacer(modifier = Modifier.height(Dimens.Space4))
                if (zones.isEmpty()) {
                    Text(
                        text = BilingualText("Sample zones: Islamabad (IHRA), Lahore (PHC) — Phase 3 activates booking discovery.", "نمونہ زونز: اسلام آباد، لاہور — فیز 3 میں بکنگ فعال ہوگی۔").resolve(language),
                        style = MaterialTheme.typography.bodySmall,
                        color = colors.mutedSlateTeal,
                    )
                } else {
                    zones.forEach { z ->
                        Text("• ${z.cityName} (${z.regulatorName}) • ${z.activeStatus}", style = MaterialTheme.typography.bodySmall)
                    }
                }
            }

            HomigoCard {
                Text(
                    text = "IV -> ${ClinicalTermExpander.expandForPatient("IV", language)}\nBP -> ${ClinicalTermExpander.expandForPatient("BP", language)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedSlateTeal,
                )
            }
            Spacer(modifier = Modifier.height(Dimens.Space16))
        }
    }
}

@Composable
private fun ProPhase2ReadinessScreen(
    language: AppLanguage,
    screenContext: ActiveScreenContext,
    currentUser: FirebaseUser?,
    draft: Phase2AuthDraftState,
    remoteProRes: RemoteResource<FirestoreProfessionalProfileDto?>,
    onBack: () -> Unit,
    onEditProfile: () -> Unit,
    onSignOut: () -> Unit,
) {
    val colors = LocalHomigoColors.current
    val pro = (remoteProRes as? RemoteResource.Data)?.value

    val uiState: HomigoUiState<Unit> = when {
        currentUser == null -> HomigoUiState.ExpiredUnauthorised(
            reason = BilingualText(
                "Professional Workspace requires an authenticated Google session.",
                "پروفیشنل پورٹل کے لیے گوگل سائن ان ضروری ہے۔",
            ),
            safeNextActionLabel = BilingualText("Back to Pro Login", "پروفیشنل لاگ ان پر جائیں"),
        )
        remoteProRes is RemoteResource.Error -> HomigoUiState.OfflineRetry(
            cachedOrDraftData = Unit,
            message = remoteProRes.message,
        )
        else -> HomigoUiState.Success(Unit)
    }

    HomigoScreenScaffold(
        title = BilingualText("Professional Onboarding Summary", "پروفیشنل آن بورڈنگ خلاصہ").resolve(language),
        screenContext = screenContext,
        language = language,
        uiState = uiState,
        onNavigateBack = onBack,
        onReauthenticate = onBack,
        onRetry = onEditProfile,
        bottomAction = {
            Column(verticalArrangement = Arrangement.spacedBy(Dimens.Space8)) {
                HomigoPrimaryButton(
                    text = BilingualText("Edit Professional Identity (PR-04)", "پروفیشنل شناخت میں ترمیم کریں").resolve(language),
                    onClick = onEditProfile,
                    testTag = "pro_summary_edit_btn",
                )
                HomigoSecondaryButton(
                    text = BilingualText("Sign Out Safely", "محفوظ لاگ آؤٹ").resolve(language),
                    icon = Icons.AutoMirrored.Rounded.Logout,
                    onClick = onSignOut,
                    testTag = "pro_summary_signout_btn",
                )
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
            if (draft.authSuccessMessage != null) {
                HomigoCard(containerColor = colors.verifiedBg) {
                    Text(draft.authSuccessMessage.resolve(language), style = MaterialTheme.typography.bodySmall)
                }
            }
            HomigoCard {
                Text(
                    text = BilingualText("Saved Professional Profile (Firestore)", "محفوظ پروفیشنل پروفائل").resolve(language),
                    style = MaterialTheme.typography.titleMedium,
                )
                Spacer(modifier = Modifier.height(Dimens.Space8))
                Text(
                    text = "Legal Name: ${pro?.legalName ?: draft.proLegalName}\n" +
                        "Roles: ${pro?.selectedRoles?.joinToString().orEmpty().ifBlank { draft.proSelectedRoles.joinToString { it.displayName } }}\n" +
                        "Real Face Photo Attached: ${pro?.realFacePhotoAttached ?: (draft.proFacePhotoUriHint != null)}\n" +
                        "Verification Status: ${pro?.verificationStatus ?: "INCOMPLETE"}\n" +
                        "Private Address Lock: Strictly owner-only (never visible to patients)\n" +
                        "Phase 5 Next: Upload PNMC/PM&DC/HCE documents & competency review.",
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedSlateTeal,
                )
            }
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
