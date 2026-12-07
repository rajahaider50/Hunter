package com.example.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.interaction.collectIsPressedAsState
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Error
import androidx.compose.material.icons.rounded.Info
import androidx.compose.material.icons.rounded.PhoneInTalk
import androidx.compose.material.icons.rounded.VerifiedUser
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.semantics.contentDescription
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.core.i18n.AppLanguage
import com.example.core.i18n.BilingualText
import com.example.ui.theme.Dimens
import com.example.ui.theme.LocalHomigoColors
import com.example.ui.theme.PureWhite

enum class StatusTone {
    VERIFIED,
    WARNING,
    CRITICAL,
    INFO,
}

@Composable
fun HomigoWordmarkHeader(
    modifier: Modifier = Modifier,
    showTagline: Boolean = false,
) {
    Column(
        modifier = modifier,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        Image(
            painter = painterResource(id = R.drawable.logo_homigo_wordmark),
            contentDescription = stringResource(R.string.cd_homigo_logo),
            modifier = Modifier
                .height(Dimens.HeroLogoHeight)
                .fillMaxWidth(0.7f),
            contentScale = ContentScale.Fit,
        )
        if (showTagline) {
            Spacer(modifier = Modifier.height(Dimens.Space4))
            Image(
                painter = painterResource(id = R.drawable.logo_homigo_tagline),
                contentDescription = stringResource(R.string.brand_tagline),
                modifier = Modifier
                    .height(22.dp)
                    .fillMaxWidth(0.65f),
                contentScale = ContentScale.Fit,
            )
        }
    }
}

@Composable
fun HomigoDemoBanner(
    language: AppLanguage,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHomigoColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("demo_environment_banner"),
        shape = RoundedCornerShape(Dimens.ChipCornerRadius),
        color = colors.infoBg,
        border = BorderStroke(Dimens.HairlineStroke, colors.infoBlue.copy(alpha = 0.28f)),
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Dimens.Space12, vertical = Dimens.Space8),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
        ) {
            Icon(
                imageVector = Icons.Rounded.Info,
                contentDescription = null,
                tint = colors.infoBlue,
                modifier = Modifier.size(Dimens.IconSmall),
            )
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = BilingualText("DEMO / FICTIONAL DATA", "ڈیمو / فرضی ڈیٹا").resolve(language),
                    style = MaterialTheme.typography.labelMedium,
                    color = colors.infoBlue,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = BilingualText(
                        "Simulated environment. Cannot trigger real clinical dispatch, prescriptions, or payments.",
                        "یہ صرف آزمائشی ماحول ہے۔ اس سے حقیقی طبی سروس، نسخہ یا ادائیگی فعال نہیں ہوتی۔",
                    ).resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
fun HomigoCard(
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    containerColor: Color = MaterialTheme.colorScheme.surface,
    borderColor: Color = LocalHomigoColors.current.borderAquaGray,
    testTag: String? = null,
    content: @Composable ColumnScope.() -> Unit,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (onClick != null && isPressed) 0.985f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMediumLow),
        label = "card_press_scale",
    )

    val cardModifier = modifier
        .fillMaxWidth()
        .scale(scale)
        .let { if (testTag != null) it.testTag(testTag) else it }

    Surface(
        modifier = cardModifier
            .clip(RoundedCornerShape(Dimens.CardCornerRadius))
            .let {
                if (onClick != null) {
                    it.clickable(
                        interactionSource = interactionSource,
                        indication = null,
                        role = Role.Button,
                        onClick = onClick,
                    )
                } else {
                    it
                }
            },
        shape = RoundedCornerShape(Dimens.CardCornerRadius),
        color = containerColor,
        border = BorderStroke(Dimens.HairlineStroke, borderColor),
        tonalElevation = 0.dp,
        shadowElevation = 0.dp,
    ) {
        Column(
            modifier = Modifier.padding(Dimens.Space16),
            content = content,
        )
    }
}

@Composable
fun HomigoPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    loading: Boolean = false,
    icon: ImageVector? = null,
    testTag: String,
) {
    val interactionSource = remember { MutableInteractionSource() }
    val isPressed by interactionSource.collectIsPressedAsState()
    val scale by animateFloatAsState(
        targetValue = if (enabled && isPressed) 0.98f else 1f,
        animationSpec = spring(stiffness = Spring.StiffnessMedium),
        label = "primary_btn_scale",
    )

    Button(
        onClick = onClick,
        enabled = enabled && !loading,
        interactionSource = interactionSource,
        shape = RoundedCornerShape(Dimens.ButtonCornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = MaterialTheme.colorScheme.primary,
            contentColor = MaterialTheme.colorScheme.onPrimary,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.ButtonHeight)
            .scale(scale)
            .testTag(testTag),
    ) {
        if (loading) {
            CircularProgressIndicator(
                modifier = Modifier.size(Dimens.IconMedium),
                strokeWidth = 2.dp,
                color = MaterialTheme.colorScheme.onPrimary,
            )
            Spacer(modifier = Modifier.width(Dimens.Space8))
        } else if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimens.IconSmall),
            )
            Spacer(modifier = Modifier.width(Dimens.Space8))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun HomigoSecondaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    icon: ImageVector? = null,
    testTag: String,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        shape = RoundedCornerShape(Dimens.ButtonCornerRadius),
        border = BorderStroke(Dimens.HairlineStroke, LocalHomigoColors.current.primaryTeal),
        colors = ButtonDefaults.outlinedButtonColors(
            contentColor = LocalHomigoColors.current.deepTeal,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.ButtonHeight)
            .testTag(testTag),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimens.IconSmall),
            )
            Spacer(modifier = Modifier.width(Dimens.Space8))
        }
        Text(
            text = text,
            style = MaterialTheme.typography.labelLarge,
        )
    }
}

@Composable
fun HomigoDangerButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    icon: ImageVector? = null,
    testTag: String,
) {
    val colors = LocalHomigoColors.current
    Button(
        onClick = onClick,
        shape = RoundedCornerShape(Dimens.ButtonCornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = colors.criticalRed,
            contentColor = PureWhite,
        ),
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = Dimens.ButtonHeight)
            .testTag(testTag),
    ) {
        if (icon != null) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                modifier = Modifier.size(Dimens.IconSmall),
            )
            Spacer(modifier = Modifier.width(Dimens.Space8))
        }
        Text(text = text, style = MaterialTheme.typography.labelLarge)
    }
}

@Composable
fun HomigoStatusBadge(
    label: String,
    tone: StatusTone,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHomigoColors.current
    val (bg, fg, icon) = when (tone) {
        StatusTone.VERIFIED -> Triple(colors.verifiedBg, colors.verifiedGreen, Icons.Rounded.CheckCircle)
        StatusTone.WARNING -> Triple(colors.warningBg, colors.warningAmber, Icons.Rounded.WarningAmber)
        StatusTone.CRITICAL -> Triple(colors.criticalBg, colors.criticalRed, Icons.Rounded.Error)
        StatusTone.INFO -> Triple(colors.infoBg, colors.infoBlue, Icons.Rounded.Info)
    }

    Surface(
        modifier = modifier.semantics(mergeDescendants = true) {
            contentDescription = label
        },
        shape = RoundedCornerShape(Dimens.ChipCornerRadius),
        color = bg,
    ) {
        Row(
            modifier = Modifier.padding(horizontal = Dimens.Space8, vertical = Dimens.Space4),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space4),
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = fg,
                modifier = Modifier.size(14.dp),
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                color = fg,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun HomigoTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    placeholder: String? = null,
    errorMessage: String? = null,
    helperText: String? = null,
    singleLine: Boolean = true,
    enabled: Boolean = true,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    leadingIcon: @Composable (() -> Unit)? = null,
    trailingIcon: @Composable (() -> Unit)? = null,
    testTag: String,
) {
    val colors = LocalHomigoColors.current
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            label = { Text(label) },
            placeholder = placeholder?.let { { Text(it) } },
            isError = errorMessage != null,
            singleLine = singleLine,
            enabled = enabled,
            keyboardOptions = keyboardOptions,
            visualTransformation = visualTransformation,
            leadingIcon = leadingIcon,
            trailingIcon = trailingIcon,
            shape = RoundedCornerShape(Dimens.InputCornerRadius),
            colors = OutlinedTextFieldDefaults.colors(
                focusedBorderColor = colors.primaryTeal,
                unfocusedBorderColor = colors.borderAquaGray,
                errorBorderColor = colors.criticalRed,
                focusedContainerColor = MaterialTheme.colorScheme.surface,
                unfocusedContainerColor = MaterialTheme.colorScheme.surface,
            ),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = Dimens.InputHeight)
                .testTag(testTag),
        )
        if (errorMessage != null) {
            Spacer(modifier = Modifier.height(Dimens.Space4))
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(Dimens.Space4),
            ) {
                Icon(
                    imageVector = Icons.Rounded.Error,
                    contentDescription = null,
                    tint = colors.criticalRed,
                    modifier = Modifier.size(14.dp),
                )
                Text(
                    text = errorMessage,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.criticalRed,
                )
            }
        } else if (helperText != null) {
            Spacer(modifier = Modifier.height(Dimens.Space4))
            Text(
                text = helperText,
                style = MaterialTheme.typography.bodySmall,
                color = colors.mutedSlateTeal,
            )
        }
    }
}

/**
 * Unbundled consent checkbox. Blueprint rule: never pre-ticked; always separate per purpose.
 */
@Composable
fun HomigoConsentCheckbox(
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    title: String,
    description: String,
    isRequired: Boolean,
    testTag: String,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHomigoColors.current
    val border by animateColorAsState(
        targetValue = if (checked) colors.primaryTeal else colors.borderAquaGray,
        label = "consent_border",
    )

    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.ButtonCornerRadius))
            .clickable(role = Role.Checkbox) { onCheckedChange(!checked) }
            .testTag(testTag),
        shape = RoundedCornerShape(Dimens.ButtonCornerRadius),
        color = if (checked) colors.softAquaTint.copy(alpha = 0.55f) else MaterialTheme.colorScheme.surface,
        border = BorderStroke(Dimens.HairlineStroke, border),
    ) {
        Row(
            modifier = Modifier.padding(Dimens.Space12),
            verticalAlignment = Alignment.Top,
        ) {
            Checkbox(
                checked = checked,
                onCheckedChange = onCheckedChange,
                colors = CheckboxDefaults.colors(checkedColor = colors.primaryTeal),
                modifier = Modifier.size(Dimens.MinTouchTarget),
            )
            Column(modifier = Modifier.weight(1f).padding(top = Dimens.Space4)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(Dimens.Space8),
                ) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.weight(1f, fill = false),
                    )
                    if (isRequired) {
                        HomigoStatusBadge(label = "Required", tone = StatusTone.INFO)
                    }
                }
                Spacer(modifier = Modifier.height(Dimens.Space4))
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = colors.mutedSlateTeal,
                )
            }
        }
    }
}

@Composable
fun HomigoEmergencyBanner(
    language: AppLanguage,
    onCallRescue1122: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val colors = LocalHomigoColors.current
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(Dimens.CardCornerRadius))
            .clickable(role = Role.Button, onClick = onCallRescue1122)
            .testTag("emergency_rescue_1122_banner"),
        shape = RoundedCornerShape(Dimens.CardCornerRadius),
        color = colors.criticalBg,
        border = BorderStroke(Dimens.HairlineStroke, colors.criticalRed.copy(alpha = 0.35f)),
    ) {
        Row(
            modifier = Modifier.padding(Dimens.Space12),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(Dimens.Space12),
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .background(colors.criticalRed, RoundedCornerShape(Dimens.ButtonCornerRadius)),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.PhoneInTalk,
                    contentDescription = null,
                    tint = PureWhite,
                )
            }
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = BilingualText(
                        "Medical Emergency? Call Rescue 1122",
                        "طبی ایمرجنسی؟ ریسکیو 1122 پر کال کریں",
                    ).resolve(language),
                    style = MaterialTheme.typography.titleSmall,
                    color = colors.criticalRed,
                    fontWeight = FontWeight.Bold,
                )
                Text(
                    text = BilingualText(
                        "Homigo Care is not an ambulance dispatch service. For life-threatening symptoms, call local emergency services immediately.",
                        "ہومیگو کیئر ایمبولینس ڈسپیچ سروس نہیں ہے۔ جان لیوا علامات میں فوراً مقامی ایمرجنسی نمبر پر کال کریں۔",
                    ).resolve(language),
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurface,
                )
            }
        }
    }
}

@Composable
fun HomigoConfirmDialog(
    title: String,
    message: String,
    confirmLabel: String,
    cancelLabel: String,
    onConfirm: () -> Unit,
    onDismiss: () -> Unit,
    isDestructive: Boolean = false,
) {
    val colors = LocalHomigoColors.current
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isDestructive) Icons.Rounded.WarningAmber else Icons.Rounded.VerifiedUser,
                contentDescription = null,
                tint = if (isDestructive) colors.criticalRed else colors.primaryTeal,
            )
        },
        title = { Text(title, style = MaterialTheme.typography.headlineSmall) },
        text = { Text(message, style = MaterialTheme.typography.bodyMedium) },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isDestructive) colors.criticalRed else colors.primaryTeal,
                    contentColor = PureWhite,
                ),
                modifier = Modifier
                    .heightIn(min = Dimens.MinTouchTarget)
                    .testTag("confirm_dialog_accept"),
            ) {
                Text(confirmLabel)
            }
        },
        dismissButton = {
            TextButton(
                onClick = onDismiss,
                modifier = Modifier
                    .heightIn(min = Dimens.MinTouchTarget)
                    .testTag("confirm_dialog_cancel"),
            ) {
                Text(cancelLabel)
            }
        },
        shape = RoundedCornerShape(Dimens.ModalCornerRadius),
    )
}
