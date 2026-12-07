# HOMIGO CARE — Firebase Deployment & Verification Guide

> **Status:** `READY_FOR_PROVISIONING`

---

## 1. Local Rules Unit Testing Workflow
Before deploying any Firestore rule changes to Firebase Enterprise:
1. Ensure `@firebase/rules-unit-testing` is installed locally (never commit `node_modules/`).
2. Configure single named database emulator binding in `/firebase.json` targeting port `8085` (only the database matching `R.string.firestore_database_id`).
3. Start the emulator detached:
   ```bash
   firebase emulators:start --only firestore --project homigo-care-rules-test > firestore-emulator.log 2>&1 &
   ```
4. Poll port `127.0.0.1:8085` until active, then run:
   ```bash
   FIRESTORE_EMULATOR_HOST="127.0.0.1:8085" node --test firestore.test.js
   ```
5. Stop the emulator PID cleanly after tests pass.

---

## 2. Deploying Security Rules in AI Studio
- Run the RPC deployment action (`DeployRules`) rather than raw Firebase CLI remote deploys requiring browser login.
- Verify deployment output succeeds with zero syntax or rule compilation errors.
- Always commit/keep `/firebase/firestore.rules` and `/firestore.rules` synchronized.

---

## 3. Android Config & SHA-1 Verification Checklist
After `ProvisionFirebase` completes:
1. Verify `app/google-services.json` exists and matches `package_name = "com.aistudio.homigocare.kmpqzv"`.
2. Confirm `oauth_client` entries include Android client with `certificate_hash = "4c55a2db15956489f7fb04d67e2ce27227809488"` (SHA-1 of `debug.keystore`).
3. Confirm `app/src/main/res/values/firebase_applet_config.xml` defines `firestore_database_id` and `default_web_client_id`.
4. Confirm `google-services.json`, `firebase_applet_config.xml`, and `firebase-applet-config.json` are excluded by `/.gitignore`.
