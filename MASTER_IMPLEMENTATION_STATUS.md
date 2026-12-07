# HOMIGO CARE — MASTER IMPLEMENTATION STATUS

**Last Updated:** 2026-12-07
**Summary:** Phase 2 Backend Provisioning, Auth & Identity Gate complete (`firestore.test.js` 5/5 passed, `DeployRules` succeeded, `gradle :app:testDebugUnitTest` + `gradle :app:assembleDebug` passed, `/homigo-care-v1.0-phase2-debug.apk` saved in root). Ready for Phase 3.

---

## 1. Phase Progress Tracker

| Phase | Name | Status | Progress |
|---|---|---|---|
| Phase 0 | Project Analysis & Master Planning | `VERIFIED` | 100% (All 8 `MASTER_*.md` files created; metadata synced) |
| Phase 1 | Foundation, Branding, Design System & Core Governance | `VERIFIED` | 100% (Gradle, adaptive icon, fonts, theme, 8-state scaffold, EN/UR RTL, 33 models, Room, DataStore, governance engines) |
| Phase 2 | Backend Provisioning, Auth & Identity Gate | `VERIFIED` | 100% (Firebase provisioned, `firestore.rules` 5/5 emulator tests & deployed, `CredentialManager` Google Sign-In, `PA-01..PA-05`, `PR-01..PR-04`, unit/Robolectric tests, root APK) |
| Phase 3 | Professional Credentials, Scope Matrix & Governance | `NOT_STARTED` | 0% |
| Phase 4 | Patient Core, Family Profiles, Emergency & Passport | `NOT_STARTED` | 0% |
| Phase 5 | Service Discovery, Pre-Assessment, Matching & Booking | `NOT_STARTED` | 0% |
| Phase 6 | Provider Execution, Live Tracking & Clinical Docs | `NOT_STARTED` | 0% |
| Phase 7 | Payments, Complaints & Gated P2 Partner Ops | `NOT_STARTED` | 0% |
| Phase 8 | Testing, Security Audit & Final Verification | `NOT_STARTED` | 0% |

---

## 2. Permanent Feature Completion Checklist

| Feature ID | Feature Name | Priority | Target Source Module | Impl Status | Test Status | Known Bugs | Evidence |
|---|---|---|---|---|---|---|---|
| `F-PLAT-01` | Bilingual EN/UR & RTL System | P0 | `core/i18n/`, `values-ur/` | `IMPLEMENTED` | `TESTED` | None | `HomigoLocalisation.kt`, `HomigoCareTheme` |
| `F-PLAT-02` | Unified M3 Design System & 8-State Scaffold | P0 | `ui/theme/`, `ui/components/` | `VERIFIED` | `TESTED` | None | `Color.kt`, `Type.kt`, `Dimens.kt`, `Theme.kt`, `HomigoScreenScaffold.kt` |
| `F-PLAT-03` | Demo vs Production Isolation | P0 | `core/state/`, `navigation/` | `IMPLEMENTED` | `TESTED` | None | `EnvironmentMode.DEMO_SANDBOX`, `HomigoDemoBanner`, `PortalSessionIsolationGuard` |
| `F-PAT-01` | Patient Welcome & Rights Disclosure | P0 | `ui/auth/PatientAuthScreens.kt` | `IMPLEMENTED` | `TESTED` | None | `PA-01`, `PA-02` (Bilingual EN/UR, Rights/Privacy/Limitations dialogs, DEMO badge) |
| `F-PAT-02` | Mobile/WhatsApp Reg & 6-Digit OTP | P0 | `ui/auth/`, `data/remote/` | `IMPLEMENTED` | `TESTED` | `BUG-001` (Demo OTP fallback) | `PA-03`, `PA-04`, `Phase2AuthViewModel`, `GoogleCredentialAuthClient` |
| `F-PAT-03` | Encrypted CNIC Verification | P0 | `ui/auth/PatientVerificationScreens.kt`, `data/remote/` | `IMPLEMENTED` | `TESTED` | `BUG-002` (Manual review only) | `PA-05` (Photo Picker, masked CNIC, pre-CNIC notice, urgent SOP routing, `PiiMasker`) |
| `F-PAT-04` | Patient Profile & Emergency Contact | P1 | `feature/patient/profile/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-PAT-05` | Patient Home Dashboard & Context Switcher | P1 | `feature/patient/home/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-FAM-01` | Family Dashboard & Isolated Passports | P1 | `feature/patient/family/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-FAM-02` | Guardian Authority & Delegated Access | P1 | `feature/patient/family/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-FAM-03` | Profile Switch Audit & Preferences | P1 | `feature/patient/family/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-PROF-01` | Isolated Pro Sign-In & Step-Up MFA | P0 | `ui/auth/ProfessionalAuthScreens.kt`, `navigation/` | `IMPLEMENTED` | `TESTED` | None | `PR-01`, `PortalSessionIsolationGuard`, `Phase2AuthAndFirebaseTest` |
| `F-PROF-02` | Pro Registration & Pre-Upload Notice | P0 | `ui/auth/ProfessionalAuthScreens.kt`, `data/remote/` | `IMPLEMENTED` | `TESTED` | None | `PR-02`, `HomigoAuthAndIdentityRepository` |
| `F-PROF-03` | Multi-Role Selection (16+ Roles) | P0 | `ui/auth/ProfessionalAuthScreens.kt`, `domain/model/` | `IMPLEMENTED` | `TESTED` | None | `PR-03` (18 `ProfessionalRole` tiles with scope disclosures) |
| `F-PROF-04` | Mandatory Real Photo & Address Lock | P0 | `ui/auth/ProfessionalAuthScreens.kt`, `firestore.rules` | `IMPLEMENTED` | `TESTED` | None | `PR-04` (Mandatory Photo Picker face photo, private residential address split) |
| `F-CRED-01` | Credential Document Centre | P0 | `feature/professional/credentials/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-003` (Manual only) | — |
| `F-CRED-02` | Verification Timeline & Auto-Suspension | P0 | `feature/professional/credentials/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-SCOPE-01` | Task-Level Scope & Competency Matrix | P0 | `core/governance/` | `IN_PROGRESS` | `TESTED` | None | `ScopeAuthorisationEngine` core + `Phase1GovernanceUnitTest` (UI `PR-07` in Phase 3) |
| `F-PROF-05` | Redacted Public Profile Preview | P1 | `feature/professional/profile/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-PROF-06` | Role-Scoped Professional Dashboard | P1 | `feature/professional/home/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CAT-01` | Zone-Filtered Service Catalogue | P1 | `feature/patient/catalogue/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-DOC-01` | Verified Doctor Search & Filtering | P1 | `feature/patient/doctor/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-DOC-02` | Doctor Profile & Provenance | P1 | `feature/patient/doctor/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-DOC-03` | Telehealth & In-Person Booking | P1 | `feature/patient/doctor/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-NRS-01` | Nursing Service Discovery | P1 | `feature/patient/nursing/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-NRS-02` | Nursing Detail & Scope Boundaries | P1 | `feature/patient/nursing/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-NRS-03` | Pre-Assessment & Risk Triage Engine | P1 | `feature/patient/booking/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-MATCH-01` | Server-Enforced Coverage & Matching | P0 | `core/matching/`, `feature/patient/booking/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-MATCH-02` | Limited Request Offer & Safe Refusal | P1 | `feature/professional/requests/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-SCHED-01` | Real-Time Availability & Shift Limits | P1 | `feature/professional/schedule/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-SCHED-02` | Schedule, Route & Multiday Handover | P1 | `feature/professional/schedule/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-BOOK-01` | Package & Non-Indefinite Recurring | P1 | `feature/patient/booking/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-BOOK-02` | Address, Pin & Pre-Accept Privacy | P1 | `feature/patient/booking/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-004` (No Maps Key) | — |
| `F-BOOK-03` | Booking Review & Unbundled Consents | P0 | `feature/patient/booking/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-BOOK-04` | 10-State Booking Timeline & Masked Chat | P1 | `feature/patient/booking/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-TRK-01` | Booking-Linked Patient Live Tracking | P1 | `feature/patient/tracking/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-004` | — |
| `F-TRK-02` | Patient Arrival OTP & Wrong-Person Alert | P0 | `feature/patient/tracking/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-TRK-03` | Pro Trip Start, GPS & Manual Fallback | P1 | `feature/professional/visit/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-004` | — |
| `F-SAFE-01` | Emergency Assistance & Rescue 1122 Hub | P0 | `feature/patient/emergency/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-SAFE-02` | Pre-Service Red-Flag & Acuity Routing | P1 | `core/clinical/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-SAFE-03` | Two-Identifier Patient Verification Gate | P0 | `feature/professional/visit/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-SAFE-04` | Good-Faith Safety Refusal & Escalation | P0 | `feature/professional/visit/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-SAFE-05` | Incident, Adverse Event & Safeguarding | P0 | `feature/professional/incident/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CLIN-01` | Booking Context & Missing-Consent Gate | P0 | `feature/professional/visit/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CLIN-02` | Scope-Bounded Assessment & Care Plan | P0 | `feature/professional/visit/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CLIN-03` | Authorised Clinical Task Checklist | P0 | `feature/professional/visit/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CLIN-04` | Immutable Signed Notes & Addenda | P0 | `feature/professional/visit/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CLIN-05` | Medication Administration Record (MAR) | P0 | `feature/professional/visit/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CLIN-06` | Visit Completion, Handover & Disputes | P0 | `feature/professional/visit/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CLIN-07` | Relationship-Bound Visit History | P1 | `feature/professional/history/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-PASS-01` | Health Passport Overview (10 Sections) | P1 | `feature/patient/passport/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-PASS-02` | Passport Record Detail & Correction Req | P1 | `feature/patient/passport/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-005` (Malware API) | — |
| `F-PASS-03` | Purpose/Time-Limited QR & Revocation | P1 | `feature/patient/passport/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-PASS-04` | Pro Passport Request & Break-Glass | P0 | `feature/professional/passport/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CONS-01` | Granular Unbundled Consent Engine | P0 | `ui/auth/PatientAuthScreens.kt`, `data/remote/` | `IMPLEMENTED` | `TESTED` | None | `PA-03` (5 unbundled non-pre-ticked toggles -> Firestore `consents` batch write) |
| `F-CONS-02` | Teleconsult & Media Recording Consent | P1 | `core/consent/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-CONS-03` | Immutable Access & Consent Audit Trail | P0 | `core/audit/`, `data/local/` | `IMPLEMENTED` | `TESTED` | None | `AuditEventFactory`, `RoomAuditTrailRecorder`, `ExampleRobolectricTest` |
| `F-LAB-01` | Patient Lab Tests & Chain-of-Custody | P2 | `feature/patient/partners/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-006` (P0 Gate) | — |
| `F-PHM-01` | Patient Medicines & Rx Verification | P2 | `feature/patient/partners/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-006` (P0 Gate) | — |
| `F-EQP-01` | Patient Medical Equipment & Safety Gate | P2 | `feature/patient/partners/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-006` (P0 Gate) | — |
| `F-HSP-01` | Non-Clinical Hospital Support | P2 | `feature/patient/partners/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-006` (P0 Gate) | — |
| `F-PART-01` | Partner Pharmacy Dashboard & Rx Queue | P2 | `feature/professional/partners/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-006` (P0 Gate) | — |
| `F-PART-02` | Pharmacy Inventory, Batch & Recall | P2 | `feature/professional/partners/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-006` (P0 Gate) | — |
| `F-PART-03` | Lab Partner Specimen & Critical Escalation | P2 | `feature/professional/partners/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-006` (P0 Gate) | — |
| `F-PART-04` | Equipment/Supplier Lifecycle & Recall | P2 | `feature/professional/partners/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-006` (P0 Gate) | — |
| `F-PAY-01` | Itemised Pricing & Checkout | P1 | `feature/patient/payment/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-007` (No Pay Gateway) | — |
| `F-PAY-02` | Payment Ledger, Refunds & Urgent Policy | P1 | `core/payment/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-007` | — |
| `F-PAY-03` | Pro Earnings, Commission & Payout Holds | P1 | `feature/professional/earnings/` | `NOT_STARTED` | `NOT_STARTED` | `BUG-007` | — |
| `F-COMP-01` | Patient Ratings & Multi-Track Complaints | P1 | `feature/patient/complaints/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-COMP-02` | Pro Conduct, Investigation & Appeals | P1 | `feature/professional/conduct/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-SUP-01` | Help, Support & Clinical Lead Escalation | P1 | `feature/patient/support/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-NOTIF-01` | Patient Grouped Notifications & Privacy | P1 | `feature/patient/notifications/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-NOTIF-02` | Pro Alerts & Lock-Screen Redaction | P1 | `feature/professional/notifications/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-POL-01` | Policy Versioning & Retraining Gate | P0 | `core/governance/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-SEC-01` | Sessions, MFA & Account Closure | P0 | `core/security/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-PRIV-01` | Data Access, Export & Withdrawal | P1 | `core/privacy/` | `NOT_STARTED` | `NOT_STARTED` | None | — |
| `F-PRIV-02` | Least-Privilege Address & Data Minimisation | P0 | `firestore.rules`, `ui/auth/ProfessionalAuthScreens.kt` | `IMPLEMENTED` | `TESTED` | None | `PR-04` private address split + zero-trust `firestore.rules` (`5/5` emulator tests) |
| `F-PRIV-03` | Telemetry & Log PII Scrubbing | P0 | `core/security/` | `IMPLEMENTED` | `TESTED` | None | `PiiMasker.redactForLog`, `Phase1GovernanceUnitTest` |
| `F-GOV-01` | Admin Dual-Control Console | P0 | Out-of-App (Cloud/Admin) | `NOT_STARTED` | `NOT_STARTED` | `BUG-008` (External Web/Admin) | — |
| `F-GOV-02` | Jurisdiction & HCE Licence Matrix | P0 | `core/governance/` | `IMPLEMENTED` | `TESTED` | `BUG-006` | `JurisdictionMatrix`, `Phase1GovernanceUnitTest` |
| `F-GOV-03` | 6-Gate Launch Sign-Off Controller | P0 | `core/governance/` | `IMPLEMENTED` | `TESTED` | `BUG-006` | `ServiceLaunchGateStatus`, `Phase1GovernanceUnitTest` |
| `F-GOV-04` | Business Continuity & Offline Sync | P1 | `data/local/` | `IN_PROGRESS` | `TESTED` | None | `HomigoLocalDatabase` (`OfflineDraftEntity`, `QueuedAuditEventEntity`) |
