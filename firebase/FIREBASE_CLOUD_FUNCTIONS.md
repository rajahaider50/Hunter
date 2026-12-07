# HOMIGO CARE — Firebase Cloud Functions Architecture

> **Status:** `NOT_PROVISIONED / REQUIRES_MANUAL_BLAZE_DEPLOYMENT`  
> **Reason:** AI Studio `ProvisionFirebase` provisions Android client config, Firestore Enterprise, and Google Auth; server-side Node.js/TypeScript Cloud Functions require a Blaze-linked Firebase project and manual `firebase deploy --only functions`.

---

## 1. Why Client-Only Rules Are Not Enough for Full Production Launch
Several Blueprint v5.0 workflows require trusted server execution beyond Firestore security rules:
1. **SMS / WhatsApp OTP Dispatch (`PA-03`, `PA-04`, `BUG-001`):** Cryptographic 6-digit OTP generation, hashed storage, rate throttling, and WhatsApp/SMS BSP webhook delivery.
2. **CNIC / Credential Server-Side Verification & Masking (`PA-05`, `PR-05`):** Encrypting sensitive identity numbers via KMS, masking fields before returning UI state, and recording reviewer provenance.
3. **Credential Expiry & Automatic Suspension Sweep (`PR-06`):** Scheduled daily Cloud Scheduler function suspending affected clinical services automatically when PNMC/PM&DC/HCE licence expiry passes.
4. **Dual-Control Maker-Checker Admin Triggers (`Section 8`):** Requiring two separate privileged admins to approve high-risk actions (suspension lift, refund override, break-glass retrospective audit).
5. **Booking Eligibility & Coverage Lock (`PA-17`, `PA-20`):** Server-side atomic transaction guaranteeing a provider's active credential, service scope, jurisdiction, and schedule haven't changed at confirmation time.
6. **File Malware Scanning & Signed URLs (`PA-26`, `PR-20`):** Scanning uploaded attachments before marking `scanStatus = "CLEAN"`.

---

## 2. Phase 2 Client-Side Guardrails Until Cloud Functions Are Deployed
- Firestore security rules enforce strict ownership, immutable logs, and private PII isolation.
- Local Kotlin `ScopeAndJurisdictionEngine` and `PiiMasker` enforce demo validation, clear `DEMO / SIMULATED` disclosure for PK OTP, and client-side PII masking.
- Audit log creation is enforced as append-only (`allow update, delete: if false`) in Firestore rules and backed up offline by Room `queued_audit_events`.
