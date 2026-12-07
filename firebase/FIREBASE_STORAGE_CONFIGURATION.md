# HOMIGO CARE — Firebase Storage Configuration Status

> **Status:** `NOT_PROVISIONED / DEFERRED_UNTIL_CONSOLE_SETUP`  
> **Reason:** AI Studio `ProvisionFirebase` (`requested_products: ["firestore"]`) provisions Firestore Enterprise and Firebase Auth (Google Sign-In) only. Cloud Storage is **not** provisioned by the automated tool.

---

## 1. Governance & Privacy Requirements for Future File Storage

Per Blueprint v5.0 (`PA-05`, `PA-26`, `PR-04`, `PR-05`, `PR-20`):
- **CNIC Front/Back Images (`PA-05`):** Must NEVER be stored in public buckets or long-lived unencrypted URLs. Requires signed time-limited URLs, malware scanning before availability, and minimal retention policy disclosure.
- **Professional Real Face Photo & Credential Scans (`PR-04`, `PR-05`):** Raw CNIC and council certificate scans belong strictly to restricted reviewer buckets; only the approved public face photo (`public_provider_media/`) is surfaceable in `PA-12` / `PR-08`.
- **Android Media Selection (`play-policy`):** Always use zero-permission Android Photo Picker (`ActivityResultContracts.PickVisualMedia`), never `READ_EXTERNAL_STORAGE` or `READ_MEDIA_IMAGES`.

---

## 2. Prototype Handling in Phase 2
- Android Photo Picker (`PickVisualMedia`) allows selecting a real-face photo (`PR-04`) or CNIC demo document (`PA-05`) on-device without requesting broad storage permissions.
- The app records sanitized document submission metadata (`hasRealFacePhoto`, `documentType`, `submissionStatus = "MANUAL_REVIEW_PENDING"`, `environmentMode = "DEMO"`) in Firestore rather than uploading raw sensitive images to an unprovisioned bucket.

---

## 3. Production Storage Activation Checklist (Manual Console Steps)
1. Enable Firebase Storage in Firebase Console (`asia-south1` or legal-counsel-approved region).
2. Deploy strict Storage security rules verifying `request.auth.uid == ownerUid`, content-type allowlists (`image/jpeg`, `image/png`, `application/pdf`), and max file sizes (`<= 5 MB`).
3. Attach malware-scan Cloud Function trigger before promoting uploaded attachments from `quarantine/` to `verified/`.
