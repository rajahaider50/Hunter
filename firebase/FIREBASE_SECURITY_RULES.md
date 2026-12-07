# HOMIGO CARE — Firestore Security Rules Specification

> **Rule Model:** Zero-Trust Default Deny (`allow read, write: if false;` catch-all)  
> **Verification Target:** Single named database on local emulator (`127.0.0.1:8085`) tested via `@firebase/rules-unit-testing` + `node --test firestore.test.js`, then deployed via `DeployRules` RPC.

---

## 1. Non-Negotiable Rules Invariants

1. **Default Deny:** Unmatched paths are always denied (`match /{document=**} { allow read, write: if false; }`).
2. **Auth Required:** Every user-owned document requires `request.auth != null` and strict ownership (`request.auth.uid == uid` or `resource.data.ownerAccountUid == request.auth.uid`).
3. **Immutable Fields Protected:** Ownership keys (`uid`, `ownerAccountUid`, `actorUid`) and creation timestamps (`createdAt`) cannot be reassigned or backdated on `update`.
4. **Append-Only Governance Collections:**
   - `audit_events/{eventId}`: `allow create` (strictly attributed `actorUid == request.auth.uid`, valid schema & `createdAt <= request.time`), `allow get` only by creator, `allow list, update, delete: if false`.
   - `accounts/{uid}/consents/{consentId}`: `allow read, create` by owner `uid`; `allow update, delete: if false` (consent history is immutable — new consent states append new records).
5. **Private Professional & Identity Data Isolation:**
   - `professionals/{proId}` contains `privateAddressConfidential`, contact info, and onboarding draft fields; readable/writable ONLY by `request.auth.uid == proId`.
   - Patients and unauthenticated users never read `professionals/{proId}` directly; Phase 5+ public discovery reads only sanitized `public_provider_cards/{proId}`.
6. **Timestamp & Payload Discipline:**
   - Check `createdAt is timestamp && createdAt <= request.time` instead of brittle `== request.time`.
   - Never enforce required `"id"` key inside document payloads (Document IDs are path segments, not duplicated map keys).
   - Never use `request.resource.data.get(...)` inside simple baseline rules in ways that create unintended nulls; prefer clean helper functions (`isOwner(uid)`, `hasOnlyAllowedFields(...)`).

---

## 2. Planned Baseline Rules Summary (`firestore.rules`)
- `/app_config/bootstrap`: Authenticated read; idempotent `create` once when document does not exist (`!exists(...)`), immutable update/delete from client.
- `/service_zones/{zoneId}`: Authenticated read; read-only for clients (seeded via bootstrap/admin).
- `/accounts/{uid}`: Owner `read`, `create`, `update` (uid immutable); `delete: if false` (deletion goes through `AccountClosureRequest` governed retention workflow).
- `/accounts/{uid}/consents/{consentId}`: Owner `read`, `create`; `update, delete: if false`.
- `/patients/{patientId}`: Owner `read`, `create`, `update` (`ownerAccountUid == request.auth.uid`); `delete: if false`.
- `/professionals/{proId}`: Owner (`proId == request.auth.uid`) `read`, `create`, `update`; `delete: if false`.
- `/audit_events/{eventId}`: Authenticated `create` with `actorUid == request.auth.uid` and `is timestamp && <= request.time`; owner `get`; `list, update, delete: if false`.

Reference copy maintained at `/firebase/firestore.rules` and active copy at `/firestore.rules` upon Phase 2 provisioning.
