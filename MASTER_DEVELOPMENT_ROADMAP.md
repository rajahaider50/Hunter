# HOMIGO CARE — MASTER DEVELOPMENT ROADMAP

**Roadmap Strategy:** Dependency-aware, safety-first incremental delivery. P0 legal/safety blockers and the locked Design System + Core Data/Audit/Consent architecture MUST be built before any clinical booking or partner marketplace flows are activated.
**Locked Technology Stack:** Native Android — Kotlin, Jetpack Compose, MVVM + `StateFlow`, Type-safe Navigation Compose (`@Serializable`), `WindowSizeClass` adaptive UI, Firebase Firestore (Phase 2), Room (offline DB), DataStore (preferences). Zero Flutter/Dart/React Native/WebView.

---

## 1. Dependency-Aware Implementation Phases

### Phase 0: Project Analysis & Master Planning (`COMPLETE`)
- Full audit of Patient v5.0 (36 screens) and Professional v5.0 (32 screens) blueprints + 6 brand assets.
- Establish locked HOMIGO CARE Design System, 33-entity schema, 54-feature matrix, and 8 Master Memory files.
- Initialize `metadata.json` and `strings.xml` app identity.

### Phase 1: Foundation, Branding, Design System & Core Governance Infrastructure (`COMPLETE`)
- **Gradle & Config:** Unique `applicationId` (`com.aistudio.homigocare.kmpqzv`), `rootProject.name = "Homigo Care"`, enabled `navigation-compose`, `material3-window-size`, `kotlinx-serialization-json`, `coil-compose`, `datastore-preferences`, `room`.
- **Brand Assets & Adaptive Icon:** Official HOMIGO CARE emblem adaptive launcher icon (`mipmap-*` + `ic_launcher_foreground`/`background`), wordmark, tagline, cropped onboarding illustrations (`res/drawable/`), and local Google Fonts (`Plus Jakarta Sans`, `Noto Sans Arabic`).
- **Locked Theme & Reusable Components:** `Color.kt`, `Type.kt`, `Dimens.kt`, `Shape.kt`, `Theme.kt`, `HomigoScreenScaffold` (8 mandatory states), `HomigoComponents` (`HomigoPrimaryButton`, `HomigoSecondaryButton`, `HomigoDangerButton`, `HomigoCard`, `HomigoTextField`, `HomigoStatusBadge`, `HomigoConsentCheckbox`, `HomigoEmergencyBanner`, `HomigoConfirmDialog`, `HomigoDemoBanner`).
- **Bilingual (`en`/`ur`) & RTL Infrastructure:** `values/strings.xml`, `values-ur/strings.xml`, `HomigoLocalisation.kt`, `ClinicalTermExpander`, `HomigoDateTimeFormatter`.
- **Core Domain Models & Audit/Demo Guards:** All 33 domain entities (`domain/model/`), `ScopeAuthorisationEngine`, `JurisdictionMatrix`, `LaunchGate`, `PiiMasker`, `AuditEventFactory`, `HomigoPreferencesStore`, `HomigoLocalDatabase`, and Type-safe Navigation Compose + `WindowSizeClass` Phase 1 shell.

### Phase 2: Backend Provisioning, Authentication & Identity Gate (`NEXT — P0`)
- **Firebase Provisioning:** Read `firebase-integration-android-rpc` and `firebase-firestore-android`; provision Firebase Auth, Firestore, App Check, and deploy zero-trust `firestore.rules`.
- **Portal Isolation & Auth (`PA-01`..`PA-05`, `PR-01`..`PR-04`):**
  - Portal entry (`Patient Portal` vs `Professional & Partner Portal`) with strict token/role separation.
  - `PA-01`, `PA-02`: Splash, EN/UR selector, Onboarding (rights/privacy/limitations + Demo Browse).
  - `PA-03`, `PA-04`: PK phone/WhatsApp registration + 6-digit OTP verification UI & Auth flow (Google Sign-In via CredentialManager as platform-supported auth + demo/OTP simulation clearly labeled `DEMO`).
  - `PA-05`: CNIC encrypted/masked verification UI + manual review timeline + urgent exception SOP routing.
  - `PR-01`, `PR-02`, `PR-03`, `PR-04`: Pro login with step-up auth gate, Pro registration, 16-role selection, mandatory real face photo + private residential address lock.

### Phase 3: Professional Credentials, Scope Matrix & Governance Gate (`P0`)
- **Credential & Scope (`PR-05`..`PR-09`, `PR-25`, `PR-32`):**
  - `PR-05`, `PR-06`: Role-specific document upload (PNMC/PM&DC/HCE/Student supervision) + 8-state verification timeline + expiry auto-disable logic.
  - `PR-07`: Task-level Scope & Competency Matrix (`Allowed` / `Supervised` / `Not Authorised` across IV, injections, catheter, suction, wound, meds, maternal/newborn).
  - `PR-08`: Redacted Public Profile Preview.
  - `PR-09`: Real-time Availability, Service Zones, shift limits & rest periods.
  - `PR-25`: Notifications & Policy Centre (mandatory retraining gate on critical policy updates).
  - `PR-32`: Pro Security, MFA, sessions, bulk export lock & account closure.

### Phase 4: Patient Core, Family Profiles, Emergency Hub & Health Passport (`P0`/`P1`)
- **Patient Profile & Family (`PA-06`..`PA-09`, `PA-28`, `PA-33`, `PA-35`, `PA-36`):**
  - `PA-06`, `PA-07`: Profile setup + Home Dashboard (active patient context switcher, Rescue 1122 tile, 2x2 + 3 service tiles).
  - `PA-08`, `PA-09`: Family Dashboard & Member Profile (separate Passports, `GuardianAuthority`, revocation, switch audit).
  - `PA-28`: Emergency Assistance Hub (direct Rescue 1122 call, coordinates + accuracy, contacts, concise summary QR, no false dispatch).
  - `PA-25`, `PA-26`, `PA-27`: Health Passport Overview (10 sections + provenance labels), Record Detail (attachments, malware badge, correction requests, immutable notes), Sharing & Consent QR (purpose/time-limited, instant revoke, external scan warning).
  - `PA-33`, `PA-35`, `PA-36`: Notification controls (essential alerts locked ON, lock-screen redaction), Help & Support, Privacy/Security/Export/Closure.

### Phase 5: Service Discovery, Pre-Assessment, Matching & Booking (`P1`)
- **Catalogue, Doctor & Nursing (`PA-10`..`PA-22`):**
  - `PA-10`, `PA-11`, `PA-12`, `PA-13`: Zone-filtered Service Catalogue, Doctor Search (PM&DC + provisional badges), Doctor Profile (provenance + report link), Consultation Booking (red-flag triage + telehealth consent).
  - `PA-14`, `PA-15`, `PA-16`: Nursing Discovery (12+ categories, clinical vs support split), Nursing Detail (exact boundaries), Structured Pre-Assessment & Risk Triage Engine.
  - `PA-17`: Server-enforced Provider Matching (or honest unavailability -> waitlist/referral).
  - `PA-18`, `PA-19`, `PA-20`, `PA-21`, `PA-22`: Package/Schedule (non-indefinite recurring), Address/Map (pre-accept address hiding), Booking Review (unbundled consents), Itemised Payment (`DEMO/SIMULATED` clearly labeled), 10-state Booking Timeline.

### Phase 6: Provider Execution, Live Tracking & Clinical Documentation (`P0`/`P1`)
- **Professional Operations (`PR-10`..`PR-24`, `PA-23`, `PA-24`):**
  - `PR-10`, `PR-11`, `PR-14`, `PR-15`: Role-scoped Pro Dashboard, Limited-context Incoming Requests, Accept/Decline (safe refusal), Schedule & Route (multiday handover).
  - `PR-12`, `PR-13`: Booking Detail Context + Health Passport Access Request & Break-Glass review log.
  - `PR-16`, `PA-23`: Foreground-only Trip GPS + Patient Live Tracking (with offline/stale manual fallback).
  - `PR-17`, `PA-24`: Two-Identifier Patient Verification + Arrival OTP + Wrong-Person alert.
  - `PR-18`, `PR-19`, `PR-20`, `PR-21`, `PR-22`, `PR-23`, `PR-24`: Assessment & Care Plan, Authorised Task Checklist, Immutable Signed Clinical Notes + Addenda, Medication Administration Record (MAR), Visit Completion & Handover, Incident & Safety Reporting, Visit History.

### Phase 7: Payments Reconciliation, Complaints & Partner Operations (`P1`/`P2`)
- **Financials & Conduct (`PA-34`, `PR-26`, `PR-31`):**
  - `PA-34`: Patient Ratings & Multi-Track Complaints (safety bypasses star queue).
  - `PR-26`: Professional Earnings, Commission Breakdown & Payout Holds.
  - `PR-31`: Professional Conduct, Fair Investigation & Appeals.
- **P2 Partner Workflows (`PA-29`..`PA-32`, `PR-27`..`PR-30`) — Gated Behind Regulatory Sign-Off:**
  - `PA-29` & `PR-29`: Lab Tests & Lab Partner Specimen Chain-of-Custody.
  - `PA-30` & `PR-27`, `PR-28`: Medicines, Partner Pharmacy Rx Queue, Batch/Expiry/Recall/Cold-Chain.
  - `PA-31` & `PR-30`: Medical Equipment & Supplier Maintenance/Setup/Recall.
  - `PA-32`: Non-clinical Hospital Support.

### Phase 8: Verification, Robolectric CUJ Testing & Final Audit
- Robolectric JVM tests for all 10 end-to-end flows, Firestore security rules emulator validation, UI `testTag` assertions, accessibility audit, and final `MASTER_*` project audit.

---

## 2. End-to-End Flows & State Machines (10 Required Flows)

1. **Patient Standard Home-Care Booking:** `PA-07` -> Choose Patient (`PA-08`) -> Select Nursing (`PA-14`) -> Read Inclusions/Exclusions (`PA-15`) -> Pre-Assessment (`PA-16`) -> Risk Review -> Provider/Coverage Match (`PA-17`) -> Package/Time (`PA-18`) -> Address (`PA-19`) -> Itemised Review + Consents (`PA-20`) -> Payment/Urgent Exception (`PA-21`) -> Confirmed (`PA-22`) -> Pro Accepts (`PR-14`) -> Trip Tracking (`PR-16`/`PA-23`) -> Two-ID Check (`PR-17`/`PA-24`) -> Care Consent & Assessment (`PR-18`) -> Tasks/MAR/Notes (`PR-19`..`PR-21`) -> Handover/Completion (`PR-22`) -> Settlement (`PR-26`) -> Rating/Complaint (`PA-34`).
2. **Patient No Suitable Provider:** Search -> Coverage/Credential/Licence Gate Fails -> Block Confirmation -> Honest Unavailability -> Offer Waitlist / Alt Time / Safe Referral / Support -> Log Reason & Notify Operations.
3. **Patient Emergency:** Emergency Tile (`PA-07`) -> `PA-28` -> Display Direct Call Instruction (`Rescue 1122` in Punjab) -> Direct Dial Shortcut -> Location + Summary QR (with consent/lawful basis) -> Homigo Coordination ONLY if staffed -> Incident Log -> NEVER simulate ambulance dispatch.
4. **Patient Passport Sharing:** Select Share (`PA-27`) -> Purpose & Recipient -> Scope & Duration -> Consent/Identity Confirmation -> Grant Token/QR -> Access Logged (`AccessLog`) -> Expiry Reminder -> Revoke/Expire -> Audit History (Break-glass in `PR-13` triggers mandatory reason + review).
5. **Patient Complaint & Dispute:** Submit Category/Evidence (`PA-34`) -> Generate Reference ID -> Severity Triage -> Urgent Safety Escalation -> Investigator Assigned -> Preserve Evidence -> Response -> Appeal -> Outcome & CAPA.
6. **Professional Onboarding:** Create Account (`PR-02`) -> Verify Contact -> Identity -> Select Role (`PR-03`) -> Upload Photo (`PR-04`) & Credentials (`PR-05`) -> Format/Expiry Checks -> Manual/Source Verification (`PR-06`) -> Scope/Competency Review (`PR-07`) -> Partner/Legal Checks -> Policies (`PR-25`) -> Profile Preview (`PR-08`) -> Approval -> Only Approved Services Bookable.
7. **Professional Request Acceptance:** Receive Limited Request (`PR-11`) -> Eligibility Engine Rechecks Credentials/Scope/Zone/Schedule -> Review Task & Prerequisites (`PR-12`/`PR-14`) -> Accept or Decline with Reason -> Notify Patient -> Schedule & Route (`PR-15`).
8. **Professional Visit Delivery:** Start Trip (`PR-16`) -> Visible GPS -> Arrive (`PR-17`) -> Patient Two-ID Check -> Consent & Assessment (`PR-18`) -> Authorised Task Checklist (`PR-19`) -> MAR/Order Check (`PR-21`) -> Signed Notes (`PR-20`) -> Escalation if Red Flags (`PR-23`) -> Handover & Completion (`PR-22`) -> Patient Ack (`PA-24`) -> Locked Signed Record (`PR-24`).
9. **Credential Expiry / Suspension:** Expiry/Revocation Signal or Manual Finding -> Auto-Suspend Affected Service Permissions -> Notify Professional & Operations -> Reverify (`PR-05`/`PR-06`) -> Restore Only After Authorised Review -> Preserve Audit Trail.
10. **Incident Handling:** Immediate Patient Safety Action -> Emergency/Clinical Escalation -> Incident Report (`PR-23`) -> Safety Lead Notification -> Preserve Logs -> Severity Triage -> Investigation/CAPA -> Regulator/Insurer Reporting -> Outcome & Learning.

---

## 3. External Dependencies, Missing Requirements & Blockers

### 3.1 Gradle / Android Library Dependencies Needed
*(Currently commented out in `/app/build.gradle.kts` — validate via `dependency-advisor` before uncommenting)*
- `androidx-navigation-compose` (type-safe routing)
- `coil-compose` (optimized image/attachment loading)
- `androidx-datastore-preferences` (language/theme/session prefs)
- `play-services-location` + `accompanist-permissions` (foreground trip GPS & runtime permissions)
- `firebase-firestore` + `firebase-auth` + `androidx-credentials` + `androidx-credentials-play-services` + `googleid` (cloud persistence & Auth)
- `androidx-camera-*` (optional in-app credential/clinical document capture alongside `PickVisualMedia`)
- *Additional check needed:* `kotlinx-serialization-json` (for `@Serializable` Navigation Compose routes) & QR generation/scanning (`zxing` or ML Kit Barcode Scanning).

### 3.2 Missing External Services, Credentials & Legal Approvals (P0 Launch Blockers)
1. **Firebase Project Provisioning:** `google-services.json` is not yet provisioned (`MissingGoogleServicesStrategy.WARN`). Must run `firebase-integration-android-rpc` setup when moving to Phase 2.
2. **SMS / WhatsApp OTP Gateway:** No Twilio/Meta WhatsApp Business API or Pakistan SMS aggregator configured for `PA-03`/`PA-04`/`PR-02`. Prototype must label OTP as `DEMO / SIMULATED` or integrate Firebase Phone/Google Auth.
3. **NADRA / CNIC Verification Vendor & KMS:** No licensed identity verification API or key management service configured (`PA-05`).
4. **Regulator Verification Feeds:** No live API exists for PNMC, PM&DC, IHRA, PHC, or DRAP; verification MUST be modeled and labeled `MANUAL VERIFICATION` in `PR-06`/`PA-12`.
5. **Payment Gateway & Tax/Reconciliation:** No JazzCash, EasyPaisa, or Raast/card processor keys; `PA-21`/`PR-26` must run in explicitly labeled `DEMO / SIMULATED` mode.
6. **Maps / Routing API Key:** Google Maps / Places API key not configured in Secrets panel (`PA-19`, `PA-23`, `PR-15`, `PR-16`).
7. **File Malware Scanner & Signed URL Backend:** Cloud Storage malware scanning pipeline (e.g., Cloud Function + ClamAV) requires backend deployment (`PA-26`, `PR-05`, `PR-20`).
8. **Legal, Clinical & Operational Sign-Offs (6 Launch Gates):** Pakistani healthcare counsel (IHRA/PHC HCE licensing per city, DRAP drug/device mapping, PECA/privacy notices, contracts, insurance policies), Clinical Governance Lead (protocols, red flags, task matrix), Security Lead (threat model, PIA, pentest), Operations Lead (staffing/call-centre), and Finance Lead sign-offs are external to code and must gate production activation.
9. **Admin / Governance Back-Office Web Console:** Dual-control admin console (maker-checker verification, break-glass review, CAPA, refund override) is specified in the backend rules and outside the Android mobile APK scope; requires a companion Admin backend/console or clearly documented governance interface.

---

## 4. Testing & Acceptance Strategy
- **Unit & Business Logic Tests (JUnit + Coroutines Test):** Jurisdiction matrix gating, 16-role scope authorization matrix, pre-assessment red-flag triage, rest/shift overlap validation, itemised fee math, immutable addendum appending.
- **Robolectric CUJ Tests:** End-to-end ViewModel + Room + Navigation tests covering `PA-01`..`PA-36` and `PR-01`..`PR-32` state transitions (`Loading`, `ValidationError`, `OfflineRetry`, `PermissionDenied`, `ExpiredUnauthorised`).
- **Firestore Security Rules Tests:** Verify patient-only Passport access, purpose/time-limited `AccessGrant` checks, denial of patient credentials on professional collections, and append-only clinical note/audit protection.
