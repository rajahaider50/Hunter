package com.example.core.state

import com.example.core.i18n.BilingualText

/**
 * Mandatory 8-State UI Contract required across every Homigo Care screen:
 * 1. Loading
 * 2. Success
 * 3. ValidationError
 * 4. PermissionDenied
 * 5. OfflineRetry
 * 6. Empty
 * 7. ExpiredUnauthorised
 * 8. Accessibility metadata (carried on all states & components)
 */
sealed interface HomigoUiState<out T> {
    data class Loading(
        val message: BilingualText = BilingualText(
            en = "Verifying permissions and fetching records...",
            ur = "اجازتوں اور ریکارڈز کی تصدیق ہو رہی ہے...",
        ),
    ) : HomigoUiState<Nothing>

    data class Success<T>(
        val data: T,
    ) : HomigoUiState<T>

    data class ValidationError<T>(
        val draftData: T,
        val fieldErrors: Map<String, BilingualText>,
        val bannerMessage: BilingualText,
    ) : HomigoUiState<T>

    data class PermissionDenied(
        val permissionName: BilingualText,
        val reason: BilingualText,
        val fallbackLabel: BilingualText? = null,
    ) : HomigoUiState<Nothing>

    data class OfflineRetry<T>(
        val cachedOrDraftData: T? = null,
        val message: BilingualText = BilingualText(
            en = "Connection unavailable. Any safe draft is preserved locally.",
            ur = "انٹرنیٹ دستیاب نہیں۔ آپ کا محفوظ مسودہ مقامی طور پر محفوظ ہے۔",
        ),
    ) : HomigoUiState<T>

    data class Empty(
        val title: BilingualText,
        val description: BilingualText,
        val primaryActionLabel: BilingualText? = null,
    ) : HomigoUiState<Nothing>

    data class ExpiredUnauthorised(
        val reason: BilingualText,
        val safeNextActionLabel: BilingualText,
    ) : HomigoUiState<Nothing>
}

enum class PortalMode {
    UNSELECTED,
    PATIENT,
    PROFESSIONAL,
}

enum class EnvironmentMode(val isDemo: Boolean) {
    DEMO_SANDBOX(isDemo = true),
    PRODUCTION(isDemo = false),
}

data class ActiveScreenContext(
    val portalMode: PortalMode = PortalMode.UNSELECTED,
    val environmentMode: EnvironmentMode = EnvironmentMode.DEMO_SANDBOX,
    val activeProfileName: String = "Guest",
    val activeRoleBadge: String? = null,
    val activeTerritory: String = "Punjab (PHC) / ICT (IHRA)",
)
