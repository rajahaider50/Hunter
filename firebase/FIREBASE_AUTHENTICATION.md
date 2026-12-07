# HOMIGO CARE — Firebase Authentication Architecture

> **Status:** `DESIGNED / AWAITING_PROVISIONING`  
> **Covers Screens:** `PA-01`..`PA-05`, `PR-01`..`PR-04`, `PA-36`, `PR-32`

---

## 1. Authentication Methods & Honest Boundaries

| Auth Mechanism | Backend Support | Role in Phase 2 |
| :--- | :--- | :--- |
| **Google Sign-In via Jetpack `CredentialManager`** | Provisioned (`GetSignInWithGoogleOption` + `GetGoogleIdOption`) | **Primary live identity provider** establishing Firebase Auth `uid`, email, and verified session token for Firestore security rules. |
| **Pakistani Mobile / WhatsApp OTP (`+92 3XX-XXXXXXX`)** | Not yet provisioned (`BUG-001`, no live PK SMS/WhatsApp BSP) | Implemented with full Pakistani E.164 normalization, 6-digit OTP UI, resend throttling, attempt limits, SMS fallback notice, and explicit **`DEMO / SIMULATED`** badge in prototype mode. Never claims live telecom delivery. |
| **Anonymous Auth (`signInAnonymously`)** | **PROHIBITED** | Explicitly disabled on this backend; never used anywhere in `app/src/main/`. |
| **Email/Password Auth** | **NOT PROHIBITED IN PRINCIPLE, UNPROVISIONED HERE** | Not provisioned by AI Studio; replaced by Google Sign-In + step-up confirmation for sensitive actions. |

---

## 2. Strict Portal Separation (Patient vs. Professional)

Per Blueprint v5.0 (`PR-01` / `PA-03`), **Patient** and **Professional** workspaces must never silently cross-authenticate or escalate privileges:

1. **Account Document (`accounts/{uid}`):**
   - Stores `portalMode` (`"PATIENT"`, `"PROFESSIONAL"`, or `"DUAL_EXPLICIT_SEPARATED"`), `activePortal`, `registeredPortals`, `languageCode` (`"en"`/`"ur"`), `environmentMode` (`"DEMO"`), and `createdAtUtc`.
   - Separate role-locked profile documents:
     - Patient profile & verification: `patients/{uid}` (or family sub-profiles under `patients/{uid}/members/{memberId}`).
     - Professional onboarding & identity: `professionals/{uid}` (and credentials under `professionals/{uid}/credentials/{credId}`).
2. **Cross-Portal Guard:**
   - Attempting to open the **Professional Workspace** with an account registered strictly in the **Patient Portal** triggers an explicit portal-gate block explaining why a separate Professional onboarding & credential review workflow is required (`PR-01` / `PR-02`).
   - Switching portals clears scoped UI state (`key(uid)`) and audits the portal gate transition in `audit_events`.
3. **Unauthenticated Browse Demo (`PA-02`):**
   - Patients can tap **Browse Demo** on `PA-02` to inspect read-only fictional sample catalogues/screens marked `DEMO` without writing to Firestore or impersonating any account.

---

## 3. Credential Manager Flow (Google Sign-In)
1. Use `CredentialManager.create(context)` with `GetGoogleIdOption.Builder().setServerClientId(webClientId)` (falling back to `GetSignInWithGoogleOption.Builder(webClientId)` when no saved credential is available).
2. Exchange the resulting `GoogleIdTokenCredential.idToken` via `GoogleAuthProvider.getCredential(idToken, null)` and `firebaseAuth.signInWithCredential(credential)`.
3. Handle `GetCredentialCancellationException` cleanly (return user to idle state with zero crash) and surface actionable error banners for Play Services or SHA-1 mismatch issues (`DEVELOPER_ERROR`).
4. **Sign Out Cleanup (`NonCancellable`):** Execute `firebaseAuth.signOut()`, `CredentialManager.clearCredentialState(...)`, detach all active Firestore snapshot listeners, and clear non-persistent UI state inside `withContext(NonCancellable)`.

---

## 4. Identity Verification & Privacy Controls (`PA-05`, `PR-04`)
- **Zero Unnecessary CNIC Collection:** Explain identity purpose, retention policy, reviewer limits, and verification status (`MANUAL_PENDING_REVIEW` / `DEMO_VERIFIED`) **before** enabling Photo Picker (`PickVisualMedia`) selection.
- **UI Masking:** Render CNIC strictly masked via `PiiMasker.maskCnic(...)` (e.g., `*****-*******-7`); store masked display value + encrypted/hashed reference metadata (`cnicMasked`, `cnicHash`, `verificationSource = "MANUAL_DEMO"`), never plaintext raw CNIC across public or listing collections.
- **Professional Photo & Address Lock (`PR-04`):** Mandatory real-face photo flag (`hasRealFacePhoto = true`, no avatar allowed for public professional listing) and strict separation keeping private residential address (`privateResidentialAddress`) out of any public provider card (`PR-08`).
