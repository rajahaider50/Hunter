# HOMIGO CARE — MASTER PROJECT STATE

**Last Updated:** 2026-12-07
**Current Phase:** Phase 1 — Foundation (`COMPLETE / VERIFIED`) — **Paused Before Phase 2** pending Private GitHub Repository setup
**Current Task:** Generated fresh verified Phase 1 APK (`/homigo-care-v1.0-phase1-debug.apk`), hardened `/.gitignore`, and verified agent-side GitHub capability (no CLI/API token in container; manual Private Repo setup required via AI Studio UI / GitHub).
**Implementation Status:** Phase 1 complete (`compile_applet`, `gradle :app:testDebugUnitTest`, and `gradle :app:assembleDebug` passed). Holding Phase 2 start until GitHub private repository is confirmed.

---

## 1. Executive Project Summary

**Product Name:** HOMIGO CARE
**Brand Promise:** *Because Care Begins at Home*
**Platform Target:** Android (Kotlin, Jetpack Compose, Material Design 3)
**Scope:** Dual-experience home healthcare, clinical coordination, diagnostics, pharmacy, medical equipment, and governance platform designed for Pakistan regulatory environments (ICT/IHRA, Punjab/PHC, PNMC, PM&DC, DRAP, PECA, Rescue 1122).

### Source of Truth Artifacts Reviewed
1. `Homigo_Care_Patient_App_Complete_Blueprint_v5_fa542a92.pdf` (14 pages — 36 screens `PA-01`..`PA-36`, 5 end-to-end flows, 33 core entities, 10 governance & regulatory sections, launch gates).
2. `Homigo_Care_Professional_App_Complete_Blueprint_v5_2b1bcf62.pdf` (13 pages — 32 screens `PR-01`..`PR-32`, 5 end-to-end flows, 33 core entities, 10 governance & regulatory sections, launch gates).
3. Official Brand Logo & Visual Assets (6 images):
   - `IMG-20260922-WA0004_9a2830f4.jpg` — Official Wordmark (`HOMIGO` Deep Teal + `CARE` Warm Orange).
   - `IMG-20260922-WA0003_9b676f89.jpg` — Official Emblem Icon (Deep Teal/Turquoise house roof, Turquoise caring hands, Warm Orange heart with Golden-Yellow pulse curve).
   - `IMG-20260922-WA0008_64b0c505.jpg` — Official Tagline Lockup (`Because Care Begins at` Deep Teal + `Home` Warm Orange).
   - `IMG-20261124-WA0021_2__91302c08.jpg` — Onboarding Illustration 1 (Nurse & elderly patient; copy subject to P0 claim compliance check).
   - `IMG-20261124-WA0023_2__1a14e970.jpg` — Onboarding Illustration 2 (Doctor teleconsultation from home).
   - `IMG-20261124-WA0022_2__7126e298.jpg` — Onboarding Illustration 3 (Medicines & lab tests bag at door).

---

## 2. Quantified Scope Baseline

| Metric | Count | Notes |
|---|---|---|
| Patient App Screens | 36 | `PA-01` through `PA-36` |
| Professional App Screens | 32 | `PR-01` through `PR-32` |
| **Total Mobile Screens** | **68** | Every screen requires 8 mandatory UI/error states |
| End-to-End Flows / State Machines | 10 | 5 Patient flows + 5 Professional flows |
| Core Domain Entities | 33 | Shared relational/document schema from Blueprint v5.0 |
| Master Features Catalogued | 94 | Grouped across 11 domains (including out-of-screen platform/governance features) |
| Priority Tiers | P0 / P1 / P2 | P0 = Legal/Safety Blocker; P1 = Core Launch; P2 = Scale/Partner |

---

## 3. Current Workspace Snapshot

- **Android Gradle Plugin:** `9.1.1`, **Kotlin:** `2.4.21`, **Compose BOM:** `2024.09.00`
- **Package / Namespace:** `com.example` (`applicationId` currently `com.example` — scheduled to be updated to unique `com.aistudio.homigocare.<random>` in Phase 1).
- **App Name Sync:** `metadata.json` (`"Homigo Care"`) and `app/src/main/res/values/strings.xml` (`"Homigo Care"`) initialized on Turn 1.
- **Backend / Cloud State:** Firebase dependencies (`firebase-bom`, `firebase-ai`, `firebase-appcheck`) present in `app/build.gradle.kts`; `firebase-firestore`, `firebase-auth`, `androidx.credentials`, `googleid`, `navigation-compose`, `coil-compose`, `datastore-preferences`, `play-services-location`, `accompanist-permissions` are currently commented out in `app/build.gradle.kts`. No `google-services.json` provisioned yet.
- **External Integrations:** None provisioned yet (OTP/WhatsApp gateway, real payment gateway, NADRA/CNIC verification, PNMC/PM&DC lookup, malware scanner, GPS/Maps SDK keys, Urdu font bundle).

---

## 4. Non-Negotiable Safeguards (Blueprint v5.0 Lock)

1. **Zero Fake Safety/Compliance:** Never activate a P0-blocked service. Never imply unverified clinician status, ambulance dispatch without confirmed integration, or unapproved partnerships.
2. **Demo Isolation:** Competition/prototype builds MUST visibly tag simulated identity checks, credentials, GPS, prices, inventory, ratings, and payments as `DEMO / FICTIONAL` and isolate demo data from production. Patient demo credentials must NEVER enter the Professional workspace.
3. **Consent & Least Privilege:** No default family access, no default professional access, no silent sharing, no unrestricted patient directory, no bundled consent checkboxes, no pre-ticked consents.
4. **Immutable Clinical & Audit Records:** No hard deletion of signed clinical notes, medication records, audit logs, or complaints; corrections via append-only addendum only.
5. **Two-Identifier Patient Check & Scope Lock:** Task authorization is never inferred from job title alone; requires verified credential + competency + scope + clinical order + equipment + emergency readiness + territory.
