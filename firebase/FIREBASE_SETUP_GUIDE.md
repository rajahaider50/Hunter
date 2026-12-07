# HOMIGO CARE — Firebase Setup Guide

> **Provisioning Status:** `PENDING_USER_CONSENT` (Awaiting user approval in AI Studio Firebase Setup UI before `ProvisionFirebase` RPC execution).  
> **App Package / Application ID:** `com.aistudio.homigocare.kmpqzv` (Android namespace: `com.example`)  
> **Target Environment:** Firebase Firestore Enterprise Edition + Firebase Authentication (Google Sign-In via Jetpack Credential Manager)

---

## 1. Architecture & Provisioning Model

HOMIGO CARE runs inside the AI Studio Android build environment using the official `ProvisionFirebase` RPC pipeline rather than manual `google-services.json` uploads or hardcoded keys.

### Provisioned Automatically by AI Studio (`ProvisionFirebase`)
1. **Firebase Project & Android App Registration** for `com.aistudio.homigocare.kmpqzv` with exact `debug.keystore` SHA-1 and SHA-256 fingerprints.
2. **Firestore Enterprise Edition Database** using a named database ID written into `app/src/main/res/values/firebase_applet_config.xml` (`R.string.firestore_database_id`) and `/firebase-applet-config.json`.
   - **Critical Rule:** Never call parameterless `FirebaseFirestore.getInstance()` or `Firebase.firestore`. Always bind the named database via `FirebaseFirestore.getInstance(context.getString(R.string.firestore_database_id))`.
3. **Firebase Authentication (Google Sign-In Only)** paired with Jetpack `CredentialManager` (`GetSignInWithGoogleOption` / `GetGoogleIdOption`) using `R.string.default_web_client_id`.
4. **Generated Local Config Files (Git-ignored):**
   - `app/google-services.json`
   - `app/src/main/res/values/firebase_applet_config.xml`

### NOT Auto-Provisioned (Manual Setup Required for Future Production Launches)
| Capability | Status | Alternative / Manual Path |
| :--- | :--- | :--- |
| **Phone / SMS / WhatsApp OTP Auth** | Not provisioned (`BUG-001`) | Configure Pakistani SMS/WhatsApp BSP (e.g., Twilio/Jazz/Ufone gateway) + Firebase Phone Auth in Firebase Console for production. Prototype marks OTP flow as `DEMO`. |
| **Firebase Cloud Storage** | Not provisioned | Enable in Firebase Console (`asia-south1` / compliant region) + attach Storage security rules & malware scanning Cloud Function before uploading live patient/CNIC files. |
| **Firebase Cloud Functions** | Not provisioned | Requires Blaze plan + `firebase deploy --only functions` for server-side CNIC encryption, malware scanning, credential expiry sweeps, and maker-checker admin triggers. |
| **Firebase Cloud Messaging (FCM)** | Not provisioned | Configure FCM server keys & notification channels without leaking patient diagnosis on lock screens (`PA-33` / `PR-25`). |
| **Anonymous / Email-Password Auth** | Disabled / Prohibited | Unprovisioned by backend; use Google Sign-In (`CredentialManager`) exclusively for live Firebase Auth sessions. |

---

## 2. Step-by-Step Provisioning Sequence (Phase 2)

1. **User Consent:** Approve the Firebase Terms prompt presented in the AI Studio UI (`requested_products = ["firestore"]`).
2. **Keystore SHA Binding:** Verify `debug.keystore` fingerprints match:
   - SHA-1: `4C:55:A2:DB:15:95:64:89:F7:FB:04:D6:7E:2C:E2:72:27:80:94:88`
   - SHA-256: `A9:39:EF:09:D9:67:6A:06:0F:BE:91:24:12:D5:CC:C5:E9:76:CD:4E:88:A6:D6:37:99:6E:88:FD:C7:00:90:38`
3. **Backend Provisioning:** Agent executes `ProvisionFirebase` and verifies `certificate_hash` in `app/google-services.json`.
4. **Schema, Rules & Emulator Verification:**
   - Author `/firebase-blueprint.json`, `/firestore.rules`, `/firebase.json`, and `/firestore.test.js` (single named database on emulator port `8085`).
   - Execute `FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js` and assert 100% pass across positive and negative access-control cases.
5. **Deploy Security Rules:** Execute `DeployRules` RPC so Firestore Enterprise enforces zero-trust rules server-side.
6. **Android Integration:** Enable Firebase BoM, Firestore, Firebase Auth, and Jetpack Credential Manager dependencies in `app/build.gradle.kts`, implement `IdempotentBootstrapRepository` + Phase 2 auth screens (`PA-01..PA-05`, `PR-01..PR-04`), compile, test, and build the verified APK.

---

## 3. Environment Separation & Security Guardrails
- **Demo vs Production:** Prototype accounts and sample records always carry `environmentMode = "DEMO"` (`isDemo = true`).
- **Zero Secrets in Git:** `app/google-services.json`, `firebase_applet_config.xml`, `firebase-applet-config.json`, `.env`, `debug.keystore`, and `*.apk` remain listed in `/.gitignore`.
- **Single Source of Truth:** After provisioning, `FIREBASE_PROJECT_CONFIGURATION.md` and `FIREBASE_AGENT_HANDOVER.md` are updated with the actual provisioned Project ID and Database ID (still excluded from Git secrets if sensitive).
