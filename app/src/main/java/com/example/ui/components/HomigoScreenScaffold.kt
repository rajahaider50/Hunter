package com.example.ui.components

import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.CloudOff
import androidx.compose.material.icons.rounded.Inbox
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material3.CenterAlignedTopAppBar
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BilingualText
import com.example.core.state.ActiveScreenContext
import com.example.core.state.HomigoUiState
import com.example.core.state.PortalMode
import com.example.ui.theme.Dimens
import com.example.ui.theme.LocalHomigoColors

/**
 * Standardised screen shell enforcing:
 * - Edge-to-edge WindowInsets.safeDrawing
 * - Clear title + optional back navigation
 * - Visible active account/patient context pill
 * - Persistent DEMO banner when EnvironmentMode.isDemo == true
 * - Adaptive widthIn(max = 600.dp) centering on Medium/Expanded screens
 * - Uniform rendering of all 8 required states
 * - Single reachable fixed bottom action respecting navigationBarsPadding()
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> HomigoScreenScaffold(
    title: String,
    screenContext: ActiveScreenContext,
    language: AppLanguage,
    uiState: HomigoUiState<T>,
    modifier: Modifier = Modifier,
    onNavigateBack: (() -> Unit)? = null,
    onRetry: (() -> Unit)? = null,
    onGrantPermission: (() -> Unit)? = null,
    onReauthenticate: (() -> Unit)? = null,
    topActions: @Composable () -> Unit = {},
    bottomAction: (@Composable () -> Unit)? = null,
    successContent: @Composable ColumnScope.(data: T, fieldErrors: Map<String, BilingualText>, validationBanner: BilingualText?) -> Unit,
) {
    val colors = LocalHomigoColors.current

    Scaffold(
        modifier = modifier.fillMaxSize(),
        containerColor = MaterialTheme.colorScheme.background,
        contentWindowInsets = WindowInsets.safeDrawing,
        topBar = {
            Surface(
                color = MaterialTheme.colorScheme.surface,
                shadowElevation = 0.dp,
            ) {
                Column {
                    CenterAlignedTopAppBar(
                        title = {
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(
                                    text = title,
                                    style = MaterialTheme.typography.titleMedium,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis,
                                )
                                if (screenContext.portalMode != PortalMode.UNSELECTED) {
                                    Text(
                                        text = buildString {
                                            append(screenContext.activeProfileName)
                                            screenContext.activeRoleBadge?.let { append(" • $it") }
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        color = colors.mutedSlateTeal,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis,
                                    )
                                }
                            }
                        },
                        navigationIcon = {
                            if (onNavigateBack != null) {
                                IconButton(
                                    onClick = onNavigateBack,
                                    modifier = Modifier
                                        .size(Dimens.MinTouchTarget)
                                        .testTag("top_bar_back_button"),
                                ) {
                                    Icon(
                                        imageVector = Icons.AutoMirrored.Rounded.ArrowBack,
                                        contentDescription = stringResource(R.string.action_back),
                                    )
                                }
                            }
                        },
                        actions = { topActions() },
                        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
                            containerColor = MaterialTheme.colorScheme.surface,
                            titleContentColor = MaterialTheme.colorScheme.onSurface,
                        ),
                    )
                }
            }
        },
        bottomBar = {
            if (bottomAction != null) {
                Surface(
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 0.dp,
                    border = androidx.compose.foundation.BorderStroke(
                        Dimens.HairlineStroke,
                        colors.borderAquaGray,
                    ),
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .navigationBarsPadding()
                            .padding(horizontal = Dimens.ScreenPaddingHorizontal, vertical = Dimens.Space12),
                        contentAlignment = Alignment.Center,
                    ) {
                        Box(modifier = Modifier.widthIn(max = Dimens.MaxContentWidth)) {
                            bottomAction()
                        }
                    }
                }
            }
        },
    ) { innerPadding ->
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(innerPadding),
            contentAlignment = Alignment.TopCenter,
        ) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .widthIn(max = Dimens.MaxContentWidth)
                    .padding(horizontal = Dimens.ScreenPaddingHorizontal),
            ) {
                if (screenContext.environmentMode.isDemo) {
                    Spacer(modifier = Modifier.height(Dimens.Space8))
                    HomigoDemoBanner(language = language)
                }

                AnimatedContent(
                    targetState = uiState,
                    transitionSpec = { fadeIn() togetherWith fadeOut() },
                    modifier = Modifier.weight(1f),
                    label = "screen_state_transition",
                ) { state ->
                    when (state) {
                        is HomigoUiState.Loading -> {
                            HomigoCenteredStateCard(
                                icon = null,
                                title = stringResource(R.string.state_loading_title),
                                description = state.message.resolve(language),
                                isLoading = true,
                            )
                        }

                        is HomigoUiState.Success -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                successContent(state.data, emptyMap(), null)
                            }
                        }

                        is HomigoUiState.ValidationError -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                successContent(state.draftData, state.fieldErrors, state.bannerMessage)
                            }
                        }

                        is HomigoUiState.Empty -> {
                            HomigoCenteredStateCard(
                                icon = Icons.Rounded.Inbox,
                                title = state.title.resolve(language),
                                description = state.description.resolve(language),
                                actionLabel = state.primaryActionLabel?.resolve(language),
                                onAction = onRetry,
                            )
                        }

                        is HomigoUiState.OfflineRetry -> {
                            Column(modifier = Modifier.fillMaxSize()) {
                                Spacer(modifier = Modifier.height(Dimens.Space12))
                                HomigoStatusBanner(
                                    icon = Icons.Rounded.CloudOff,
                                    title = stringResource(R.string.state_offline_title),
                                    description = state.message.resolve(language),
                                    actionLabel = stringResource(R.string.action_retry),
                                    onAction = onRetry,
                                    tone = StatusTone.WARNING,
                                )
                                state.cachedOrDraftData?.let { draft ->
                                    Spacer(modifier = Modifier.height(Dimens.Space12))
                                    successContent(draft, emptyMap(), null)
                                }
                            }
                        }

                        is HomigoUiState.PermissionDenied -> {
                            HomigoCenteredStateCard(
                                icon = Icons.Rounded.Shield,
                                title = state.permissionName.resolve(language),
                                description = state.reason.resolve(language),
                                actionLabel = state.fallbackLabel?.resolve(language)
                                    ?: BilingualText("Grant Permission", "اجازت دیں").resolve(language),
                                onAction = onGrantPermission,
                            )
                        }

                        is HomigoUiState.ExpiredUnauthorised -> {
                            HomigoCenteredStateCard(
                                icon = Icons.Rounded.Lock,
                                title = stringResource(R.string.state_unauthorised_title),
                                description = state.reason.resolve(language),
                                actionLabel = state.safeNextActionLabel.resolve(language),
                                onAction = onReauthenticate,
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun HomigoCenteredStateCard(
    icon: ImageVector?,
    title: String,
    description: String,
    isLoading: Boolean = false,
    actionLabel: String? = null,
    onAction: (() -> Unit)? = null,
) {
    val colors = LocalHomigoColors.current
    Box(
        modifier = Modifier
            .fillMaxSize()
            .padding(Dimens.Space24),
        contentAlignment = Alignment.Center,
    ) {
        HomigoCard {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(Dimens.Space12),
            ) {
                if (isLoading) {
                    CircularProgressIndicator(color = colors.primaryTeal)
                } else if (icon != null) {
                    Icon(
                        imageVector = icon,
                        contentDescription = null,
                        tint = colors.primaryTeal,
                        modifier = Modifier.size(40.dp),
                    )
                }
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleLarge,
                    textAlign = TextAlign.Center,
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodyMedium,
                    color = colors.mutedSlateTeal,
                    textAlign = TextAlign.Center,
                )
                if (actionLabel != null && onAction != null) {
                    Spacer(modifier = Modifier.height(Dimens.Space4))
                    HomigoPrimaryButton(
                        text = actionLabel,
                        onClick = onAction,
                        testTag = "state_action_button",
                    )
                }
            }
        }
    }
}

@Composable
private fun HomigoStatusBanner(
    icon: ImageVector,
    title: String,
    description: String,
    actionLabel: String?,
    onAction: (() -> Unit)?,
    tone: StatusTone,
) {
    val colors = LocalHomigoColors.current
    val bg = when (tone) {
        StatusTone.WARNING -> colors.warningBg
        StatusTone.CRITICAL -> colors.criticalBg
        StatusTone.VERIFIED -> colors.verifiedBg
        StatusTone.INFO -> colors.infoBg
    }
    val fg = when (tone) {
        StatusTone.WARNING -> colors.warningAmber
        StatusTone.CRITICAL -> colors.criticalRed
        StatusTone.VERIFIED -> colors.verifiedGreen
        StatusTone.INFO -> colors.infoBlue
    }
    Surface(
        shape = MaterialTheme.shapes.large,
        color = bg,
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(Dimens.Space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            Icon(imageVector = icon, contentDescription = null, tint = fg)
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.titleSmall, color = fg)
                Text(description, style = MaterialTheme.typography.bodySmall)
            }
            if (actionLabel != null && onAction != null) {
                androidx.compose.material3.TextButton(
                    onClick = onAction,
                    modifier = Modifier.testTag("offline_retry_button"),
                ) {
                    Text(actionLabel, color = fg)
                }
            }
        }
    }
}
