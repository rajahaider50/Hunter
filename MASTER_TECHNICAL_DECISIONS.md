# HOMIGO CARE — MASTER TECHNICAL DECISIONS & DESIGN SYSTEM

**Version:** 1.1 (FINAL TECHNOLOGY DECISION LOCKED)
**Source Authority:** User Final Technology Decision + Attached Official HOMIGO CARE Logos + Patient/Professional Blueprints v5.0 + Android Environment Constraints

---

## 0. FINAL TECHNOLOGY DECISION (PERMANENTLY LOCKED)

| Layer | Locked Choice | Non-Negotiable Rule |
|---|---|---|
| Programming Language | **Kotlin** | 100% Kotlin; zero Java/Dart/JS |
| Android UI Framework | **Jetpack Compose (Material 3)** | Zero XML layouts; zero WebView/React Native/Flutter |
| Platform | **Native Android** | Edge-to-edge, native spring animations, TalkBack a11y |
| Architecture | **MVVM + `StateFlow`** | Unidirectional Data Flow + `collectAsStateWithLifecycle()` |
| Navigation | **Type-safe Navigation Compose** | `@Serializable` route keys; isolated `PatientGraph` & `ProfessionalGraph` |
| Adaptive UI | **`WindowSizeClass`** | Compact (`NavigationBar`), Medium/Expanded (`NavigationRail` + `widthIn(max = 600.dp)`) |
| Cloud Database | **Firebase Firestore** | Provisioned & wired in Phase 2 (`firebase-firestore`) |
| Offline Database | **Room** | Offline booking/visit drafts, audit queue & non-sensitive cache |
| Preferences | **DataStore (Preferences)** | Language (`en`/`ur`), theme, accessibility & portal mode |
| Visual Aesthetic | **iOS-Inspired Clean Native Android** | Generous whitespace, crisp `1.dp` hairline borders, soft elevated surfaces, smooth native spring motion, locked HOMIGO CARE brand tokens |

---

## 1. Permanent HOMIGO CARE Design System (LOCKED)

All colors, typography, spacing, shapes, and icon tokens MUST be defined centrally under `com.example.ui.theme` (`Color.kt`, `Type.kt`, `Shape.kt`, `Dimens.kt`, `Theme.kt`). Hardcoded hex values or ad-hoc dimensions inside Composables are strictly prohibited.

### 1.1 Approved Brand Color Palette (Extracted from Official Logos)

| Token Name | Hex | Source / Role |
|---|---|---|
| `DeepTeal` | `#0B4F5C` | Wordmark `"HOMIGO"`, tagline `"Because Care Begins at"`, left roofline, primary dark typography, top app bar accents |
| `PrimaryTeal` | `#17858E` | Nurse scrubs, medical bag, primary CTA buttons (`Get Started`), active tabs, selected chips |
| `Turquoise` | `#24B8C4` | Emblem right roofline, caring hands, secondary accents, focus rings, progress indicators |
| `SoftAquaTint` | `#E6F5F6` | Info banners, Passport highlights, subtle container fills, card icon wells |
| `MistSurface` | `#F4F9F9` | Light neutral screen background (derived from brand aqua neutrality) |
| `PureWhite` | `#FFFFFF` | Card surfaces, modal sheets, primary button foreground |
| `WarmOrange` | `#F47A42` | Wordmark `"CARE"`, tagline `"Home"`, emblem heart, patient clothing, primary warm accent, urgent/attention highlight |
| `WarmOrangeSoft` | `#FFF0E8` | Warm highlight container, emergency/attention subtle background |
| `GoldenPulse` | `#F7B733` | Emblem heart pulse ribbon, verified/star highlight accent |
| `InkDarkTeal` | `#0A2E36` | High-contrast body & headline text (WCAG AAA on white) |
| `MutedSlateTeal` | `#4A6B72` | Secondary text, helper labels, metadata |
| `BorderAquaGray` | `#D1E3E5` | Card borders, input outlines, dividers |

#### Approved Semantic Status Colors (Paired with Text + Icon — Never Color-Only)
- `StatusVerifiedGreen` (`#157F5C`) / `StatusVerifiedBg` (`#E6F7F0`) — Verified credentials, active consent, completed checks.
- `StatusWarningAmber` (`#B86B00`) / `StatusWarningBg` (`#FFF5E0`) — Conditional, expiring soon, pending review, offline/stale warning.
- `StatusCriticalRed` (`#C62828`) / `StatusCriticalBg` (`#FDECEC`) — Emergency / Rescue 1122, red-flag clinical alert, suspended/expired/revoked.
- `StatusInfoBlue` (`#1565C0`) / `StatusInfoBg` (`#E8F1FC`) — Informational notices, demo-mode banner.

### 1.2 Dark Mode Policy
- M3 `darkColorScheme` derived strictly from deep teal surfaces (`#071E24`, `#0D2B33`, `#133942`) with `Turquoise` primary and `WarmOrange` tertiary to preserve brand consistency and WCAG contrast.
- **Important:** Do NOT enable Android 12+ `dynamicColor` (`dynamicLightColorScheme`) by default in `Theme.kt`, as dynamic wallpaper theming would override the locked HOMIGO CARE brand identity.

### 1.3 Logo & Asset Protection Rules
- **Wordmark (`logo_homigo_wordmark`)** & **Emblem (`logo_homigo_emblem`)** & **Tagline (`logo_homigo_tagline`)**: Use original aspect ratios (`ContentScale.Fit`), never crop, never recolor, never apply drop shadows/gradients that alter brand geometry.
- **Illustrations (`illus_consult_home`, `illus_nurse_care`, `illus_medicines_bag`)**: Bundle optimized WebP/PNG drawables in `res/drawable/`. Note: On `illus_nurse_care`, display compliant onboarding text in Compose `Text` rather than embedding unapproved "24/7" claims in app copy.
- **Adaptive App Launcher Icon:** Custom adaptive icon built from the HOMIGO CARE Emblem on a `#FFFFFF` or `#E6F5F6` clean background.

### 1.4 Typography & Bilingual Readiness
- **Latin Font:** Clean geometric humanist sans-serif matching the wordmark (`Plus Jakarta Sans` or `Nunito Sans` bundled as local `.ttf` via `font-util` per `android-typography` skill).
- **Urdu / RTL Support:** `android:supportsRtl="true"` enabled; `LocaleManager` / resource qualifiers (`values-ur`) for Urdu strings, dates, digits, and consent copy; `LocalLayoutDirection` aware layouts.
- **Clinical Clarity Rule:** Patient UI must expand all medical abbreviations (e.g., `"Intravenous (IV) Therapy"`, `"Blood Pressure"` instead of `"IV"` or `"BP"` alone).

### 1.5 Spacing, Sizing & Accessibility Tokens (`Dimens.kt`)
- **Base Grid:** `8.dp` grid (`Space4 = 4.dp`, `Space8 = 8.dp`, `Space12 = 12.dp`, `Space16 = 16.dp`, `Space20 = 20.dp`, `Space24 = 24.dp`, `Space32 = 32.dp`).
- **Screen Padding:** `16.dp` horizontal (Compact), centered `widthIn(max = 600.dp)` for Medium/Expanded tablets/foldables.
- **Touch Targets:** Minimum `48.dp` height/width on all buttons, chips, toggles, and list items.
- **Component Heights:** Primary/Secondary Buttons `52.dp`, Text Inputs `56.dp`, Top App Bar `64.dp`, Bottom Navigation `80.dp`.
- **Corner Radii:** Cards `16.dp`, Buttons/Inputs `12.dp`, Chips/Badges `8.dp`, Modals `24.dp`.
- **Mandatory Screen Shell:** Every screen renders within a shared `HomigoScreenScaffold` guaranteeing: clear title, back navigation, visible active patient/professional account context badge, DEMO environment banner (when in demo mode), single primary CTA, and uniform handling of all 8 required states (`Loading`, `Success`, `ValidationError`, `PermissionDenied`, `OfflineRetry`, `Empty`, `ExpiredUnauthorised`, `A11ySemantics`).

---

## 2. Application Architecture Decisions

### TD-01: Dual-Experience Workspace Separation in a Single Android Codebase
- **Context:** Two distinct blueprints exist (Patient App 36 screens + Professional App 32 screens). Android build guidelines prohibit adding Gradle product flavors (`Do NOT add product flavors to the build configuration`).
- **Decision:** Implement a clean multi-package modular architecture inside `:app` with **strictly isolated Navigation Graphs, Session Stores, and Role Gates**:
  - `core/` (design system, i18n, audit logger, security/crypto, state models, demo isolation guard, coverage/authorisation engine)
  - `data/` (Room local cache/offline drafts, Firebase Firestore repositories, remote API contracts, demo fixture repositories strictly tagged `isDemo = true`)
  - `feature/patient/` (`PA-01`..`PA-36` screens & ViewModels)
  - `feature/professional/` (`PR-01`..`PR-32` screens & ViewModels)
  - `feature/shared/` (Emergency 1122 helper, Consent/Audit components, State screens)
- **Role Isolation Rule (`PR-01`):** A dedicated Role Launcher / Portal Selector (`Patient Portal` vs `Professional & Partner Portal`) routes to completely separate login flows (`PA-03/04` vs `PR-01/02`). Patient credentials or demo tokens are rejected by the Professional session guard, and vice versa.

### TD-02: State Management & Navigation Pattern
- **MVVM + UDF:** Each feature screen binds to a `ViewModel` exposing `StateFlow<UiState<T>>` using `collectAsStateWithLifecycle()`.
- **Sealed UI State Wrapper:** `HomigoUiState<T>` enforces explicit representation of `Loading`, `Success(data)`, `Empty(reason, action)`, `ValidationError(fieldErrors)`, `PermissionDenied(permission, rationale)`, `Offline(cachedData?, retry)`, `ExpiredOrUnauthorised(reason, reauthAction)`.
- **Navigation:** Type-safe **Navigation Compose** (`@Serializable` route keys) with separate nested graphs (`PatientGraph`, `ProfessionalGraph`) and `WindowSizeClass` adaptive switching (`NavigationBar` on Compact vs `NavigationRail` on Medium/Expanded).

### TD-03: Data Persistence & Backend Architecture
- **Cloud Persistence (Firebase Firestore + Auth):** Required for durable user/clinical records, multi-user Patient–Professional–Partner workflows, access grants, and bookings. Google Sign-In via Jetpack `CredentialManager` is mandatory per platform auth guidelines when using Firestore; **note gap:** Blueprint specifies Mobile/WhatsApp OTP + CNIC verification for Pakistan users (see `MASTER_BUG_TRACKER.md` & Missing Requirements for reconciliation).
- **Local Persistence (Room + DataStore):**
  - `DataStore`: User preferences (selected language `en`/`ur`, accessibility reduced-motion, active portal/environment mode).
  - `Room`: Offline-capable booking/visit drafts (`preserve safe draft data after recoverable errors`), local audit queue when offline, and non-sensitive catalogue cache.
- **Server-Side Enforcement Mandate:** Client UI checks are UX-only; Firestore Security Rules / Cloud Functions (or backend API middleware) MUST validate role, booking relationship, active `AccessGrant`, consent version, territory, credential expiry, and task authorisation matrix on every read/write.
- **Environment Isolation:** Explicit `EnvironmentMode` (`DEMO_SANDBOX` vs `PRODUCTION`). Demo records carry `isDemo = true`, display a persistent `DEMO / FICTIONAL DATA` pill, and cannot invoke real payment capture, prescriptions, or emergency dispatch.

### TD-04: Security, Privacy & Clinical Data Protection
- **No Hard Deletes:** Repositories expose `archive`/`revoke`/`appendAddendum` only; `delete` operations on `HealthRecord`, `ClinicalNote`, `AdministrationRecord`, `Incident`, `Complaint`, and `AuditEvent` are disallowed.
- **PII Masking & Field Redaction:** CNIC (`XXXXX-XXXXXXX-X` masked to `*****-****123-4`), residential addresses hidden prior to booking acceptance, private phone numbers masked via relay channel, lock-screen notifications scrubbed of clinical diagnoses.
- **Media & Attachment Safety:** Use zero-permission Android Photo Picker (`PickVisualMedia`) for gallery selection, CameraX for real-time credential/wound capture with explicit separate consent, client-side MIME/size validation, and server-side malware scan flag before marking attachments verified.

---

## 3. Complete Database Entity Architecture (33 Core Entities)

Grouped by bounded context as specified in Section "Backend, data model and permission rules":

1. **Identity & Family (4):** `Account`, `Patient`, `FamilyRelationship`, `GuardianAuthority`
2. **Consent & Privacy Governance (5):** `Consent`, `ConsentVersion`, `AccessGrant`, `AccessLog`, `PolicyAcknowledgement`
3. **Health Passport & Clinical Records (8):** `HealthRecord`, `RecordAttachment`, `Assessment`, `TaskChecklist`, `ClinicalNote`, `MedicationOrder`, `AdministrationRecord`, *(plus Passport addendum/correction sub-records)*
4. **Providers, Partners & Compliance (7):** `Professional`, `Credential`, `Competency`, `RoleMembership`, `ScopePermission`, `PartnerOrganisation`, `EstablishmentLicence`
5. **Catalogue, Coverage & Scheduling (3):** `ServiceCatalogueItem`, `ServiceZone`, `Availability`
6. **Bookings & Live Execution (2):** `Booking`, `BookingEvent`
7. **Financials, Safety & Audit (4):** `Payment`, `Refund`, `Complaint`, `Incident`, `AuditEvent` *(Total = 33 named entities)*

### Mandatory Cross-Cutting Fields on All Critical Entities
- `id: String` (UUID / immutable primary ID)
- `createdAtUtc: Long` (UTC epoch millis; formatted in device/Pakistan local timezone `Asia/Karachi` in UI)
- `createdByAccountId: String`
- `isDemo: Boolean` (strict environment partition)
- `version: Int` (optimistic locking / addendum versioning)
- `legalHold: Boolean` (blocks retention purge where applicable)
