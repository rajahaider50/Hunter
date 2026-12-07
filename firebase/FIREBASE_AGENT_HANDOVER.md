# HOMIGO CARE — Firebase Agent & Developer Handover

> **Last Updated:** 2026-12-07 (Phase 2 Complete)  
> **Current State:** `PHASE_2_COMPLETE_AND_VERIFIED` -> Phase 3 Next

---

## 1. Snapshot Summary
- **Provisioned Firebase Project ID:** `gen-lang-client-0657163609` (Project Number `336292332261`)
- **Provisioned Firestore Database ID:** `ai-studio-android-homigoca-77c1f44a-35ee-4390-9f30-238ba44656d6` (Enterprise Edition)
- **Debug Keystore SHA-1 Verified in `google-services.json`:** `4c55a2db15956489f7fb04d67e2ce27227809488`
- **Firestore Security Rules (`firestore.rules`):** Verified `5/5` emulator unit tests (`FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js`) and deployed via `DeployRules` RPC.
- **Android Remote Layer & Phase 2 UI:** Implemented `FirebaseProvider`, `GoogleCredentialAuthClient` (`CredentialManager`), `FirestoreRemoteModels`, `IdempotentFirestoreInitializer`, `HomigoAuthAndIdentityRepository`, and screens `PA-01..PA-05`, `PR-01..PR-04` (`gradle :app:testDebugUnitTest` + `gradle :app:assembleDebug` passed).
- **Downloadable Root APK:** `/homigo-care-v1.0-phase2-debug.apk` (27M, SHA-256 `e0658767b43942b89af263398e24a4dd97ceb8231bbdf49c59bb75f7d9661edc`).

---

## 2. Exact Next Steps (Phase 3)
1. Implement `PR-05` Credential/Document Centre, `PR-06` Verification Status Timeline & Auto-Suspension, `PR-07` Scope & Competency Matrix UI, and `PR-08` Redacted Public Profile Preview.
2. Extend `firestore.rules` + `firestore.test.js` for `professional_credentials`, `scope_authorisations`, and `service_catalogue` collections before calling `DeployRules`.
3. Add Robolectric/unit tests for credential expiry & role-to-task matrix enforcement, rebuild `/homigo-care-v1.0-phase3-debug.apk`, and keep `/firebase/` + `/MASTER_*.md` synced.
