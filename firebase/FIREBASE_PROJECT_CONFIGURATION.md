# HOMIGO CARE — Firebase Project Configuration

> **Status:** `PROVISIONED & RULES DEPLOYED` — Populated from provisioned Firebase project (`gen-lang-client-0657163609`), `app/google-services.json`, and `app/src/main/res/values/firebase_applet_config.xml` (both gitignored).

---

## 1. Android Application Identity
| Property | Value | Source |
| :--- | :--- | :--- |
| **Application ID** | `com.aistudio.homigocare.kmpqzv` | `app/build.gradle.kts` |
| **Kotlin Namespace** | `com.example` | `app/build.gradle.kts` |
| **Min SDK / Target SDK** | `26` / `35` (Compile SDK `36`) | `app/build.gradle.kts` |
| **Debug Keystore SHA-1** | `4C:55:A2:DB:15:95:64:89:F7:FB:04:D6:7E:2C:E2:72:27:80:94:88` | `keytool -list -v -keystore debug.keystore` |
| **Debug Keystore SHA-1 (Hex)** | `4c55a2db15956489f7fb04d67e2ce27227809488` | Verified in `app/google-services.json` (`oauth_client`) |
| **Debug Keystore SHA-256** | `A9:39:EF:09:D9:67:6A:06:0F:BE:91:24:12:D5:CC:C5:E9:76:CD:4E:88:A6:D6:37:99:6E:88:FD:C7:00:90:38` | `keytool -list -v -keystore debug.keystore` |

---

## 2. Firebase Project & Named Database (Provisioned)
| Field | Value | Resource Key |
| :--- | :--- | :--- |
| **Firebase Project ID** | `gen-lang-client-0657163609` | `R.string.project_id` |
| **Firebase Project Number** | `336292332261` | `app/google-services.json` (`project_info`) |
| **Firestore Database ID** | `ai-studio-android-homigoca-77c1f44a-35ee-4390-9f30-238ba44656d6` | `R.string.firestore_database_id` |
| **Firestore Edition** | Enterprise Edition | Provisioned via AI Studio `fax` RPC |
| **OAuth Web Client ID** | Generated in gitignored `firebase_applet_config.xml` | `R.string.default_web_client_id` |
| **Google App ID** | Generated in gitignored `google-services.json` | `R.string.google_app_id` |

---

## 3. Gradle & SDK Dependency Matrix (Enabled in `app/build.gradle.kts`)
- `com.google.gms.google-services` Gradle plugin (`com.google.gms:google-services`)
- `com.google.firebase:firebase-bom` (`libs.firebase.bom`)
- `com.google.firebase:firebase-firestore` (`libs.firebase.firestore`)
- `com.google.firebase:firebase-auth` (`libs.firebase.auth`)
- `androidx.credentials:credentials` (`libs.androidx.credentials`)
- `androidx.credentials:credentials-play-services-auth` (`libs.androidx.credentials.play.services`)
- `com.google.android.libraries.identity.googleid:googleid` (`libs.googleid`)

---

## 4. Database Instantiation Rule (Mandatory)
All Firestore repositories **must** obtain their instance from a centralized provider that binds the exact named database:

```kotlin
val databaseId = context.getString(R.string.firestore_database_id)
val firestore = FirebaseFirestore.getInstance(databaseId)
```

Using `FirebaseFirestore.getInstance()` without `databaseId` connects to `(default)` and **will fail** against Firestore Enterprise Edition.
