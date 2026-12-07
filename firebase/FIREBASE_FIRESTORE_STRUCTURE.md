# HOMIGO CARE — Firestore Database Structure

> **Status:** `BLUEPRINT_DEFINED / AWAITING_PROVISIONING`  
> **Named Database:** Referenced via `R.string.firestore_database_id` (Firestore Enterprise Edition)

---

## 1. Design Principles
1. **Least Privilege & Patient-Led Access:** No unrestricted `patients` or `professionals` directory reads for health records. Family relationships never grant clinical Passport access without an explicit `AccessGrant`.
2. **Idempotent Client Bootstrap:** First authorized sign-in triggers a safe, transaction-guarded idempotent initializer (`set(..., SetOptions.merge())` or existence check) for reference config documents (`app_config/bootstrap`, active `service_zones`, active `consent_versions`)—never wiping or overwriting existing clinical or user records.
3. **Immutable Clinical & Audit Append-Only Logs:** Submitted `clinical_notes`, `administration_records`, `booking_events`, and `audit_events` forbid client `update` and `delete` operations in `firestore.rules`. Corrections append addenda.
4. **Separate Public Safe Views from Sensitive Identity/Clinical Subtrees:** Publicly discoverable professional/catalogue projections never contain CNIC, private phone, private residential address, or raw credential files.

---

## 2. Collection Hierarchy Overview

```text
(named-database: R.string.firestore_database_id)
│
├── app_config/                          # Singleton platform/governance configuration & consent versions
│   ├── bootstrap                        # Idempotent initialization metadata (environmentMode, schemaVersion)
│   └── consent_versions/                # Sub-or top-level consent version registry (v1.0 EN/UR hashes)
│
├── service_zones/                       # Approved territorial coverage matrices (ICT, Lahore/Punjab)
│
├── service_catalogue/                   # Clinical & non-clinical service definitions, exclusions, prerequisites
│
├── accounts/{uid}                       # Root account record (uid, portalMode, activeLanguage, demo flags)
│   ├── consents/{consentId}             # Granular unbundled consent decisions per category & version
│   └── sessions/{sessionId}             # Active device/session metadata for revocation (`PA-36`, `PR-32`)
│
├── patients/{patientId}                 # Distinct patient profiles (owned by accountUid / guardian)
│   ├── health_records/{recordId}        # Separate Health Passport per patient (unverified vs clinician-signed)
│   ├── access_grants/{grantId}          # Time-limited, purpose-scoped, revocable Passport share grants
│   └── access_logs/{logId}              # Immutable append-only Passport access audit entries
│
├── family_relationships/{relId}         # Explicit links + GuardianAuthority records (never default Passport access)
│
├── professionals/{proId}                # Professional onboarding, role memberships, private contact & real-face meta
│   ├── credentials/{credId}             # PNMC/PM&DC/HCE/Student endorsement submissions & review status
│   ├── scope_matrix/{taskId}            # Task-level authorization (allowed / supervised / not_authorized)
│   └── availability/{slotId}            # Weekly hours, blackout dates, service zones & max radius
│
├── public_provider_cards/{proId}        # Sanitized public projection (verified badges & scope ONLY; zero PII/CNIC)
│
├── bookings/{bookingId}                 # Patient care/consultation bookings with state machine & pricing snapshot
│   ├── booking_events/{eventId}         # Immutable state transitions (`requested` -> `completed`/`cancelled`)
│   ├── assessments/{assessmentId}       # Pre-assessment & in-visit clinical assessments
│   ├── task_checklist/{taskId}          # Authorised task execution records
│   └── clinical_notes/{noteId}          # Signed/locked notes + append-only addenda
│
├── incidents/{incidentId}               # Clinical/safety/safeguarding/near-miss reports (append-only after submit)
│
├── complaints/{complaintId}             # Separated service/clinical/billing/privacy/conduct disputes
│
└── audit_events/{eventId}               # System-wide append-only immutable audit trail
```

---

## 3. Data Integrity & Serialization Rules (Kotlin <-> Firestore)
- Store all timestamps as Firestore `Timestamp` (`FieldValue.serverTimestamp()` on creation) paired with ISO-8601 UTC metadata where needed for UI display in `Asia/Karachi` (`PKT, UTC+5`).
- Strip `null` keys before writing maps to Firestore, or explicitly permit `null` in `firestore.rules`.
- Never write `@DocumentId` (`id`) inside a Firestore `Map` payload if rules restrict `keys().hasOnly(...)` and omit `id`.
- Never prefix Kotlin `Boolean` properties with `is` unless annotated with `@get:PropertyName("...") @PropertyName("...")`.
