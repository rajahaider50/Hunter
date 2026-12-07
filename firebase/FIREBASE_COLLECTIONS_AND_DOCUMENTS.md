# HOMIGO CARE — Firestore Collections & Document Schemas

> **Maps 1:1 with Kotlin Domain Models (`com.example.domain.model.*`) and `/firebase-blueprint.json`**

---

## 1. Phase 2 Core Collections (Implemented & Rules-Tested First)

### `app_config/bootstrap`
| Field | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `schemaVersion` | `int` | Yes | Current Firestore schema version (`1`) |
| `environmentMode` | `string` | Yes | `"DEMO"` (prototype) or `"PRODUCTION"` |
| `initializedByUid` | `string` | Yes | First authorized UID that ran idempotent bootstrap |
| `initializedAt` | `timestamp` | Yes | Server timestamp (`<= request.time`) |
| `supportedLanguages` | `list<string>` | Yes | `["en", "ur"]` |
| `demoBannerNotice` | `string` | Yes | Mandatory prototype disclosure |

### `accounts/{uid}`
| Field | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `uid` | `string` | Yes | Must match `request.auth.uid` |
| `portalMode` | `string` | Yes | `"PATIENT"` \| `"PROFESSIONAL"` |
| `email` | `string` | Optional | Google account email |
| `displayName` | `string` | Yes | Account holder display name (1..120 chars) |
| `phoneE164Masked` | `string` | Optional | Masked PK phone (`+92 3** ***1234`) |
| `phoneChannel` | `string` | Yes | `"SMS"` \| `"WHATSAPP"` \| `"NONE"` |
| `phoneVerificationMode` | `string` | Yes | `"DEMO_SIMULATED"` \| `"UNVERIFIED"` \| `"VERIFIED"` |
| `identityStatus` | `string` | Yes | `"NOT_SUBMITTED"` \| `"MANUAL_REVIEW_PENDING"` \| `"VERIFIED_DEMO"` \| `"REJECTED"` |
| `cnicMasked` | `string` | Optional | Masked CNIC (`*****-*******-7`) — never raw full CNIC in account summary |
| `languageCode` | `string` | Yes | `"en"` \| `"ur"` |
| `environmentMode` | `string` | Yes | `"DEMO"` |
| `createdAt` | `timestamp` | Yes | Server timestamp |
| `updatedAt` | `timestamp` | Yes | Server timestamp |

### `accounts/{uid}/consents/{consentId}`
| Field | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `accountUid` | `string` | Yes | Owner UID |
| `category` | `string` | Yes | `"TERMS_OF_SERVICE"` \| `"HEALTH_RECORD_PROCESSING"` \| `"CARE_DELIVERY"` \| `"IDENTITY_VERIFICATION"` \| `"LOCATION_BOOKING"` \| `"FAMILY_ACCESS"` \| `"NOTIFICATIONS"` \| `"MARKETING"` |
| `granted` | `boolean` | Yes | Explicit user choice (never pre-ticked) |
| `consentVersion` | `string` | Yes | Version string (e.g., `"v1.0-pk"`) |
| `languageCode` | `string` | Yes | Language viewed when consenting (`"en"` \| `"ur"`) |
| `recordedAt` | `timestamp` | Yes | Server timestamp (immutable record per decision) |

### `patients/{patientId}`
| Field | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `ownerAccountUid` | `string` | Yes | Managing account UID |
| `fullName` | `string` | Yes | Patient full name |
| `relationshipToOwner` | `string` | Yes | `"SELF"` \| `"CHILD"` \| `"PARENT"` \| `"SPOUSE"` \| `"DEPENDENT"` |
| `ageBand` | `string` | Yes | `"PEDIATRIC"` \| `"ADULT"` \| `"ELDERLY"` |
| `preferredLanguage` | `string` | Yes | `"en"` \| `"ur"` |
| `passportReady` | `boolean` | Yes | Separate Health Passport initialized flag |
| `identityStatus` | `string` | Yes | `"NOT_SUBMITTED"` \| `"MANUAL_REVIEW_PENDING"` \| `"VERIFIED_DEMO"` |
| `cnicMasked` | `string` | Optional | Masked CNIC (`*****-*******-7`) |
| `environmentMode` | `string` | Yes | `"DEMO"` |
| `createdAt` | `timestamp` | Yes | Server timestamp |

### `professionals/{proId}` (`proId == ownerAccountUid` for onboarding)
| Field | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `ownerAccountUid` | `string` | Yes | Must match `request.auth.uid` |
| `legalName` | `string` | Yes | Verified legal name |
| `selectedRoles` | `list<string>` | Yes | Subset of the 16 approved Blueprint roles (`PR-03`) |
| `registrationScopeNote` | `string` | Yes | Clarifies account creation != permission to practice |
| `hasRealFacePhoto` | `boolean` | Yes | Mandatory real-face photo indicator (`PR-04`) |
| `facePhotoUriHint` | `string` | Optional | Local Photo Picker reference / upload stub metadata |
| `serviceZones` | `list<string>` | Yes | e.g., `["Islamabad-ICT", "Lahore-Punjab"]` |
| `languages` | `list<string>` | Yes | Spoken languages (`["en", "ur"]`) |
| `yearsExperience` | `int` | Yes | Non-negative experience years |
| `profileSummary` | `string` | Yes | Bio without unverified clinical claims |
| `privateAddressConfidential` | `string` | Optional | Private residential address — strictly owner-readable ONLY (`PR-04`) |
| `verificationStatus` | `string` | Yes | `"INCOMPLETE"` \| `"SUBMITTED"` \| `"UNDER_REVIEW"` \| `"VERIFIED"` \| `"SUSPENDED"` |
| `environmentMode` | `string` | Yes | `"DEMO"` |
| `createdAt` | `timestamp` | Yes | Server timestamp |
| `updatedAt` | `timestamp` | Yes | Server timestamp |

### `audit_events/{eventId}` (Append-Only Immutable)
| Field | Type | Required | Description |
| :--- | :--- | :--- | :--- |
| `actorUid` | `string` | Yes | Must equal `request.auth.uid` on create |
| `portalMode` | `string` | Yes | `"PATIENT"` \| `"PROFESSIONAL"` |
| `action` | `string` | Yes | e.g., `"AUTH_GOOGLE_SIGN_IN"`, `"CONSENT_RECORDED"`, `"CNIC_DEMO_SUBMITTED"` |
| `screenId` | `string` | Yes | Blueprint ID (`"PA-03"`, `"PR-02"`, etc.) |
| `targetEntity` | `string` | Yes | Entity type/ID |
| `outcome` | `string` | Yes | `"SUCCESS"` \| `"DENIED"` \| `"VALIDATION_ERROR"` |
| `isDemo` | `boolean` | Yes | Prototype flag |
| `createdAt` | `timestamp` | Yes | Server timestamp (`<= request.time`) |

---

## 2. Phase 3–8 Collections (Reserved & Documented for Upcoming Phases)
- `service_zones/{zoneId}` & `service_catalogue/{itemId}` — Jurisdiction & P0 launch-gate status per city (`Phase 3`)
- `patients/{patientId}/health_records/{recordId}`, `access_grants/{grantId}`, `access_logs/{logId}` — Patient-owned Passport & granular consent (`Phase 4`)
- `professionals/{proId}/credentials/{credId}`, `scope_matrix/{taskId}`, `public_provider_cards/{proId}` — PNMC/PM&DC review & task-level authorization (`Phase 5`)
- `bookings/{bookingId}` (+ `booking_events`, `assessments`, `task_checklist`, `clinical_notes`) — Clinical booking & immutable visit documentation (`Phase 3`, `Phase 6`, `Phase 7`)
- `incidents/{incidentId}` & `complaints/{complaintId}` — Safety reporting, escalation, disputes (`Phase 7`, `Phase 8`)
