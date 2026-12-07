# HOMIGO CARE — Firebase Backup, Retention & Recovery Plan

> **Governance Alignment:** Blueprint v5.0 Sections 4, 8, 9, 10 (Data Retention, Legal Hold, Business Continuity)

---

## 1. Recovery Objectives & Backup Strategy
- **Clinical & Audit Data Principle:** No hard deletion through ordinary client UI (`firestore.rules` blocks `delete` on `accounts`, `patients`, `professionals`, `audit_events`, and signed clinical notes).
- **Target Production Objectives (To Be Signed Off by Legal & Engineering at Launch Gate):**
  - **RPO (Recovery Point Objective):** `<= 24 hours` via scheduled daily managed Firestore exports (`gcloud firestore export`) to encrypted cloud backup bucket + Point-in-Time Recovery (PITR) enabled in Firebase Console.
  - **RTO (Recovery Time Objective):** `<= 4 hours` for read/write clinical workflow restoration; offline phone/manual reconciliation protocol (`PA-35`, Section 10) covers interim downtime.

---

## 2. Offline Continuity in the Android App
- **Room Database (`HomigoLocalDatabase`):** Buffers `offline_drafts` and append-only `queued_audit_events` locally when network connectivity drops, preserving user input cleanly across recoverable network errors.
- **DataStore Preferences (`HomigoPreferencesStore`):** Stores active language (`en`/`ur`), accessibility flags, and non-sensitive local UI state independently of network latency.

---

## 3. Lawful Retention, Withdrawal & Legal Hold (`PA-36`, `PR-32`)
- **Consent Withdrawal:** Users may revoke optional consents (marketing, notifications, Passport sharing grants) at any time; new immutable `consents` records supersede older ones.
- **Account Closure Request:** Account closure triggers a governed request workflow (`deletionRequestedAt`), retaining statutory medical records, financial/refund ledgers, incident investigations, and `audit_events` per Pakistani healthcare retention mandates and active legal holds.
