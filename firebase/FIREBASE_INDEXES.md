# HOMIGO CARE — Firestore Indexes Strategy

> **Status:** `DEFINED / READY_FOR_PROVISIONING`  
> **Config File:** `/firebase/firestore.indexes.json` (mirrored to `/firestore.indexes.json`)

---

## 1. Single-Field vs. Composite Indexes

Phase 2 primary queries (`accounts/{uid}`, `professionals/{uid}`, `app_config/bootstrap`) operate mostly by direct document path lookup (`document(uid)`) and simple single-field equality (`whereEqualTo("ownerAccountUid", uid)`), which are automatically served by Firestore's built-in single-field indexes.

Composite indexes are explicitly declared in `firestore.indexes.json` for upcoming sorted queries (`consents` timeline, `patients` per owner ordered by creation time, `bookings` per patient/provider ordered by scheduled start, and `audit_events` per actor ordered by timestamp).

---

## 2. Planned Composite Indexes

| Collection | Fields & Sort Order | Purpose | Phase |
| :--- | :--- | :--- | :--- |
| `consents` (subcollection) | `category` ASC, `recordedAt` DESC | Latest granular consent status per category (`PA-03`, `PA-36`) | Phase 2 |
| `patients` | `ownerAccountUid` ASC, `createdAt` DESC | Family member & multi-patient profile list (`PA-08`) | Phase 2 / 4 |
| `bookings` | `patientAccountUid` ASC, `status` ASC, `createdAt` DESC | Patient active & past bookings (`PA-07`, `PA-22`) | Phase 3 |
| `bookings` | `assignedProfessionalUid` ASC, `status` ASC, `scheduledStartUtc` ASC | Provider dashboard schedule & conflict checks (`PR-10`, `PR-15`) | Phase 6 |
| `audit_events` | `actorUid` ASC, `createdAt` DESC | Compliance / access log export (`PA-36`, `PR-32`) | Phase 2 / 8 |

> **Note:** On Firestore Enterprise Edition and local emulator runs, queries stay within single-field index limits unless composite indexes are deployed to the Firebase project.
