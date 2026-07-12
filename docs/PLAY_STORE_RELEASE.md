# Google Play Store Release Guide — KrishiFarms Mobile

Complete deployment checklist for publishing **KrishiFarms Mobile** (`com.krishifarms.mobile`) to Google Play. Based on repo state as of **2026-07-12** on branch `feature/device-push-notifications`.

---

## Current project snapshot

| Item | Value | Notes |
|------|-------|-------|
| **applicationId** | `com.krishifarms.mobile` | `app/build.gradle.kts` |
| **versionCode** | `1` | Increment for every Play upload |
| **versionName** | `1.0.0` | User-visible version |
| **minSdk** | `26` (Android 8.0) | |
| **targetSdk / compileSdk** | `35` | Android 15 |
| **Release minify** | `true` (R8/ProGuard) | `proguard-rules.pro` present |
| **RBAC strict mode (release)** | `true` | Debug is `false` |
| **API base URL (debug & release)** | `https://krishifarms-backend.vercel.app/api/v1/` | Same URL in both build types today |
| **Firebase project** | `krishifarms-prod` | `app/google-services.json` present |
| **Auth** | Firebase Phone OTP → `POST /auth/firebase-login` → CRM JWT | |
| **Push** | FCM → `POST /devices/push-tokens` | `KrishiFirebaseMessagingService` |
| **Release signing** | **Not configured** | `bundleRelease` succeeds but signs with **debug** keystore |
| **Release keystore in repo** | **None** | `*.jks` / `*.keystore` gitignored |
| **Privacy policy URL** | **Not published** | Required before production |
| **Store listing assets** | **Not in repo** | Screenshots, feature graphic, 512 icon missing |

---

## 1. Prerequisites checklist

Complete these **before** creating the Play Console app entry or uploading an AAB.

### Accounts & billing

- [ ] **Google Play Console** developer account ($25 one-time registration fee)
- [ ] **Google account** with org admin access for KrishiFarms
- [ ] **Firebase Blaze plan** on `krishifarms-prod` if using **production** Firebase Phone Auth SMS (Spark free tier has strict SMS limits; Blaze required for reliable OTP at scale)
- [ ] **Backend production** reachable from Play-distributed builds (verify EC2/Vercel URL, TLS, Firebase service account on server)

### Legal & policy

- [ ] **Privacy policy URL** (public HTTPS) — **mandatory** for apps that collect phone numbers, device identifiers, or push tokens
- [ ] **Terms of use** (recommended for internal/employee apps)
- [ ] **Data processing agreement** if storing farmer PII (Aadhaar scans, bank details) — document internally even if not uploaded to Play

Suggested privacy policy sections to cover:

- Phone number collected for authentication (Firebase Phone Auth)
- App-generated device ID (`X-Device-Id` UUID) for session management and audit
- FCM registration token for operational notifications
- Farmer and operational data entered by authorized staff (not sold to third parties)
- Document photos captured via CameraX
- Data retention and org-admin contact for deletion requests
- Firebase/Google as subprocessors for auth and messaging

Host the policy on a stable URL, e.g. `https://krishifarms.com/privacy` or a Notion/GitHub Pages page.

### Firebase Console

- [ ] Android app `com.krishifarms.mobile` registered under **krishifarms-prod**
- [ ] **Phone** sign-in method enabled (Authentication → Sign-in method)
- [ ] **Cloud Messaging** enabled (no Firestore required)
- [ ] `app/google-services.json` committed (already present — do **not** paste keys into docs or tickets)
- [ ] **Release SHA-1 and SHA-256** added (see §2) — required for Phone Auth and FCM on Play builds
- [ ] Optional: Firebase **App Check** for abuse protection before wide rollout

### Play Console app setup

- [ ] Create app → Android → default language **English (India)**
- [ ] Declare app **free** (internal business tool)
- [ ] Choose distribution: **Internal testing** first, then **Closed testing** (invite-only field staff), then **Production** (or **Managed Google Play** for enterprise-only)
- [ ] **App category:** Business (see §7)
- [ ] Complete **Content rating** questionnaire (IARC)
- [ ] Complete **Data safety** form (see §8)
- [ ] **Target audience:** 18+ recommended (business/workforce app handling financial and identity documents)
- [ ] **News app / COVID / government** declarations: No (unless applicable)
- [ ] **Ads:** No ads in current codebase

### Device & QA

- [ ] Physical Android device (API 26+) for OTP + FCM smoke test on **release** build signed with upload key
- [ ] Test accounts provisioned in CRM backend with appropriate roles/permissions
- [ ] Notification permission flow tested on Android 13+ (`POST_NOTIFICATIONS`)

---

## 2. Signing

### Current state

`app/build.gradle.kts` has **no `signingConfigs` block**. Running `./gradlew bundleRelease` produces a signed AAB using the **debug keystore**, which **cannot** be used for Play Store production uploads (except ephemeral internal experiments).

### Step 1 — Create upload keystore (one-time, keep offline backup)

Run locally (adjust alias/path as needed):

```bash
keytool -genkey -v \
  -keystore ~/krishifarms-release.keystore \
  -alias krishifarms-upload \
  -keyalg RSA -keysize 2048 -validity 10000 \
  -storetype PKCS12
```

Store the keystore file and passwords in a **password manager** and secure backup. **Never commit** the keystore or passwords.

### Step 2 — `keystore.properties` (gitignored)

Create `keystore.properties` at project root (add to `.gitignore` if not already covered via `secrets.properties` pattern):

```properties
storeFile=/absolute/path/to/krishifarms-release.keystore
storePassword=YOUR_STORE_PASSWORD
keyAlias=krishifarms-upload
keyPassword=YOUR_KEY_PASSWORD
```

### Step 3 — Wire signing in `app/build.gradle.kts`

Add before `buildTypes`:

```kotlin
val keystorePropertiesFile = rootProject.file("keystore.properties")
val keystoreProperties = java.util.Properties()
if (keystorePropertiesFile.exists()) {
    keystoreProperties.load(keystorePropertiesFile.inputStream())
}

android {
    // ...
    signingConfigs {
        create("release") {
            if (keystorePropertiesFile.exists()) {
                storeFile = file(keystoreProperties["storeFile"] as String)
                storePassword = keystoreProperties["storePassword"] as String
                keyAlias = keystoreProperties["keyAlias"] as String
                keyPassword = keystoreProperties["keyPassword"] as String
            }
        }
    }
    buildTypes {
        release {
            signingConfig = signingConfigs.getByName("release")
            isMinifyEnabled = true
            // ...
        }
    }
}
```

### Step 4 — Play App Signing (recommended)

1. On first AAB upload, enroll in **Google Play App Signing**
2. Google holds the **app signing key**; you retain the **upload key**
3. Download **App signing certificate** SHA-1/SHA-256 from Play Console → Setup → App signing
4. Add **both** upload-key and app-signing-key fingerprints to Firebase (see below)

### Step 5 — SHA-1 / SHA-256 for Firebase

**Upload / local release keystore:**

```bash
keytool -list -v \
  -keystore ~/krishifarms-release.keystore \
  -alias krishifarms-upload
```

**Debug keystore** (dev builds only — already documented in README):

```bash
keytool -list -v \
  -keystore ~/.android/debug.keystore \
  -alias androiddebugkey \
  -storepass android -keypass android
```

In [Firebase Console](https://console.firebase.google.com/) → **krishifarms-prod** → Project settings → Your apps → Android `com.krishifarms.mobile`:

- Add **SHA-1** and **SHA-256** for debug, upload, and (after first upload) Play app signing certificates
- Re-download `google-services.json` only if Firebase prompts; current file is valid for package name

Without release SHA fingerprints, **Phone OTP will fail** on Play-distributed builds.

---

## 3. Icons & store assets

### In-repo launcher icon (what exists)

| Asset | Path | Status |
|-------|------|--------|
| Adaptive icon (API 26+) | `app/src/main/res/mipmap-anydpi-v26/ic_launcher.xml` | ✅ Present |
| Round adaptive icon | `app/src/main/res/mipmap-anydpi-v26/ic_launcher_round.xml` | ✅ Present |
| Foreground layer (108dp vector) | `app/src/main/res/drawable/ic_launcher_foreground.xml` | ⚠️ **Placeholder** (green circle + white star) |
| Background color | `app/src/main/res/values/colors.xml` → `#F1F8E9` | ✅ Present |
| Legacy mipmap PNGs (`mipmap-mdpi` … `mipmap-xxxhdpi`) | — | ❌ **Missing** (acceptable: `minSdk = 26`, adaptive icons only) |

### Play Console listing assets (not in repo — create before submission)

| Asset | Spec | Status |
|-------|------|--------|
| **Hi-res app icon** | **512 × 512** PNG, 32-bit, max 1024 KB | ❌ Create from final brand mark |
| **Feature graphic** | **1024 × 500** PNG or JPEG | ❌ Missing |
| **Phone screenshots** | Min **2**, max **8**; 16:9 or 9:16; short side ≥ 320 px | ❌ Missing |
| **7-inch tablet screenshots** | Optional unless tablet-optimized | ❌ Missing |
| **10-inch tablet screenshots** | Optional unless tablet-optimized | ❌ Missing |
| **Promo video** | YouTube URL, optional | ❌ Missing |

### Recommended files to add to the repo

Store design sources and exported Play assets under `docs/store-assets/` (git-track PNGs/JPEGs only, not PSD/Figma secrets):

```
docs/store-assets/
├── play-icon-512.png              # Play Console hi-res icon
├── feature-graphic-1024x500.png   # Store listing banner
├── screenshots/
│   ├── phone-01-login.png
│   ├── phone-02-dashboard.png
│   ├── phone-03-farmers.png
│   ├── phone-04-procurement.png
│   └── phone-05-settings-te.png   # Telugu locale screenshot
└── adaptive-icon/
    ├── ic_launcher_foreground.xml # Replace placeholder in res/drawable/
    └── ic_launcher_background.xml # Optional vector background layer
```

### Adaptive icon design notes

- **Foreground safe zone:** center 66dp diameter circle within 108×108 dp canvas (avoid text near edges)
- **Background:** solid `#F1F8E9` or branded gradient matching [DESIGN_SYSTEM.md](./DESIGN_SYSTEM.md) primary green `#2E7D32`
- Export **512×512** Play icon from the same artwork as adaptive foreground (with background fill)

---

## 4. Release name suggestion

Use in Play Console **Release notes** title / internal track name:

**`KrishiFarms Field v1.0.0`**

Alternative for first public closed test:

**`KrishiFarms Field — Bhairkhanpally Pilot (v1.0.0)`**

Bump `versionCode` to `2`, `3`, … on every subsequent upload even if `versionName` stays `1.0.x`.

---

## 5. Short description (80 characters max)

### English (78 characters)

```
Offline-first field CRM for farmers, procurement & workforce in Telugu/English.
```

### Telugu (optional, 79 characters)

```
రైతులు, కొనుగోలు, కార్మిక CRM — ఆఫ్‌లైన్‌లో పని చేసే తెలుగు/ఇంగ్లీష్ యాప్.
```

---

## 6. Full description (English, Play Store listing)

Copy into Play Console → Main store listing → Full description (≤ 4000 characters).

```
KrishiFarms Field is the mobile companion for KrishiFarms — an operations CRM built for Indian farm procurement and supply-chain teams. Designed for field agents, supervisors, and office staff working in low-connectivity rural areas such as Bhairkhanpally, Telangana, the app keeps critical work moving whether you are at the mandi, on a village road, or back at the office.

WORK OFFLINE, SYNC WHEN ONLINE
Record farmers, procurements, expenses, workforce attendance, and documents locally on your phone. Changes save instantly to secure on-device storage and sync automatically to the KrishiFarms backend when network returns — so field work never stops for a weak signal.

BUILT FOR FIELD OPERATIONS
• Farmer registry — search, register, and update farmer profiles in the field
• Crop procurement — capture weighment, bags, and procurement workflow steps aligned with your org’s approval process
• Workforce — workers, work orders, and attendance tracking for harvest-season teams
• Expenses — log operational expenses with bill photo attachments
• Documents — CameraX capture for Aadhaar, land records, receipts, and other compliance photos
• Dashboard — today’s summary and quick actions gated by your role
• Comments — threaded notes on farmers and procurements for coordination between field and office

SECURE ACCESS FOR YOUR ORGANIZATION
Sign in with your registered Indian mobile number using one-time password (OTP) verification. Access is controlled by role-based permissions from your KrishiFarms administrator — you only see modules and actions your job requires.

BILINGUAL — ENGLISH & TELUGU
Switch app language in Settings. KrishiFarms Field is built for Telugu-speaking field teams and English-speaking supervisors working together on the same data.

PUSH NOTIFICATIONS
Receive timely alerts for procurement updates, farmer comments, and document status — tap to open the relevant record in the app.

WHO THIS APP IS FOR
KrishiFarms Field is intended for authorized KrishiFarms organization users — procurement agents, field supervisors, accountants, and managers — not for anonymous public signup. Contact your organization administrator for access.

ABOUT KRISHIFARMS
KrishiFarms supports paddy, corn, and multi-crop procurement operations with transparent farmer ledger, fleet, and finance workflows. This app extends the KrishiFarms web CRM to the people who work closest to the farm gate.

Requirements: Android 8.0 or later. Internet required for login, sync, and notifications. Camera optional for document capture.

Support: contact your KrishiFarms organization admin or support channel listed in your deployment agreement.
```

---

## 7. App category & content rating

### Category

| Play Console field | Recommendation |
|--------------------|----------------|
| **App category** | **Business** |
| **Tags** (if offered) | Agriculture, productivity, business |

### Content rating (IARC questionnaire hints)

Answer honestly based on current app behavior:

| Topic | Likely answer | Rationale |
|-------|---------------|-----------|
| Violence, sexual content, gambling, drugs | **No** | Business CRM |
| User-generated content | **Yes / Limited** | Staff comments on farmers/procurements |
| Shares user location | **No** | No GPS permission in manifest |
| Digital purchases | **No** | No IAP |
| Unrestricted internet | **Yes** | API + Firebase |
| Personal information | **Yes** | Phone auth, farmer PII entered by staff |

Expected rating: **Everyone** or **PEGI 3 / US Everyone** with possible **data-collection** disclosures — not a high maturity rating.

### Target audience

Select **18+** or **not designed for children** because the app handles workforce, financial, and identity document data for business users.

---

## 8. Data safety form (Google Play)

Use Play Console → App content → Data safety. Align answers with your published privacy policy.

### Data collected

| Data type | Collected | Shared | Purpose | Required? |
|-----------|-----------|--------|---------|-----------|
| **Phone number** | Yes | With Google (Firebase Auth) | Account authentication | Yes — cannot use app without login |
| **Device or other IDs** | Yes | With Google (FCM) | Session/device management, push delivery, audit headers (`X-Device-Id` UUID) | Yes for notifications; ID used on all API calls |
| **Name / email** | If in user profile | No third-party sale | Account display, RBAC | From org-provisioned account |
| **Photos** | Yes (user-captured) | No third-party sale | Document upload (Aadhaar, land records, receipts) | Optional — camera feature |
| **Financial info** | Operational (expenses, procurement amounts) | No third-party sale | Business operations | Entered by authorized staff |
| **App interactions / crash logs** | Only if you add Firebase Crashlytics later | — | Currently **not implemented** | — |

### Security practices

- Data encrypted **in transit** (HTTPS/TLS to API)
- Tokens stored in **EncryptedSharedPreferences**
- Local DB on device; org-scoped server-side access control
- Users can **log out** and revoke push token; session list in Settings → Active logins

### Important declarations

- **Data is not sold** to third parties
- **Data is not used for advertising** (no ad SDKs in app)
- **Deletion:** users request deletion through org admin / backend process (document SLA in privacy policy)
- **Firebase** processes phone auth and FCM as Google subprocessors

Review annually when adding analytics, Crashlytics, or new permissions.

---

## 9. Build commands

### Prerequisites

```bash
# JDK 17, Android SDK 35
# local.properties with sdk.dir=...
# keystore.properties configured for release signing (§2)
# app/google-services.json present
```

### Debug (development)

```bash
./gradlew assembleDebug
./gradlew installDebug
```

### Release AAB (Play Store upload — preferred)

```bash
./gradlew clean bundleRelease
```

Output: `app/build/outputs/bundle/release/app-release.aab`

### Release APK (side-load / QA only)

```bash
./gradlew assembleRelease
```

Output: `app/build/outputs/apk/release/app-release.apk`

### Verify bundle

```bash
# Optional: inspect signing certificate
jarsigner -verify -verbose -certs app/build/outputs/bundle/release/app-release.aab
```

Upload **`.aab`**, not APK, to Play Console.

---

## 10. Rollout: Internal → Closed → Production

### Phase A — Internal testing (1–100 testers, fast iteration)

1. Play Console → **Testing → Internal testing** → Create release
2. Upload `app-release.aab`
3. Add release name: `KrishiFarms Field v1.0.0`
4. Add release notes (what testers should verify)
5. Save → **Review release** → Start rollout
6. Add testers by email list or Google Group
7. Share opt-in link with core dev + 1 field agent
8. Verify: OTP login, sync, RBAC modules, FCM notification tap → deep link

### Phase B — Closed testing (pilot — Bhairkhanpally field team)

1. **Testing → Closed testing** → Create track (e.g. `pilot-bhairkhanpally`)
2. Upload new AAB if fixes landed; increment `versionCode`
3. Add testers: field agents, supervisors (max 2000 per track on standard accounts)
4. Run 1–2 week pilot: procurement flow, offline sync, Telugu locale, document capture
5. Collect feedback; fix crashes before production

### Phase C — Open testing (optional)

Use only if you want wider beta without full production visibility.

### Phase D — Production

1. **Production → Create new release**
2. Upload signed AAB; complete **store listing**, **content rating**, **data safety**, **privacy policy URL**
3. Start with **staged rollout** (e.g. 10% → 50% → 100%) if distributing beyond a single org
4. For **single-org internal use**, consider **Managed Google Play** (enterprise) instead of public production

### Post-release

- Monitor **Android vitals** (crashes, ANRs)
- Watch Firebase Auth SMS quota and Blaze billing
- Rotate JWT / review active sessions in CRM admin
- Plan `versionCode = 2` for next fix release

---

## 11. Fix before store submission

Priority-ordered blockers and recommendations from code review:

### Blockers

| # | Issue | Action |
|---|-------|--------|
| 1 | **No release signing config** | Implement §2; never upload debug-signed AAB to production |
| 2 | **Release SHA not in Firebase** | Add upload + Play app signing fingerprints |
| 3 | **No privacy policy URL** | Publish policy; link in Play Console |
| 4 | **Placeholder launcher icon** | Replace `ic_launcher_foreground.xml` + create 512×512 Play icon |
| 5 | **No store screenshots / feature graphic** | Capture from release build (EN + TE) |
| 6 | **Firebase SMS billing** | Confirm Blaze plan for production OTP volume |

### Strongly recommended

| # | Issue | Action |
|---|-------|--------|
| 7 | **API URL** | Release and debug both point to `krishifarms-backend.vercel.app` — confirm this is intentional production endpoint or split staging/production in `build.gradle.kts` |
| 8 | **README still says "not Play Store"** | Update after first successful track publish |
| 9 | **OTP test numbers** | No hardcoded OTP bypass found ✅ — keep disabled; use Firebase test phone numbers only in dev |
| 10 | **ProGuard** | Enabled ✅ — run release smoke test on real device after R8 minify |
| 11 | **RBAC strict mode** | Release `RBAC_STRICT_MODE=true` ✅ — verify test users have permissions seeded server-side |
| 12 | **Notification permission** | Test Android 13+ prompt on first login/settings path |
| 13 | **Backup rules** | Review `backup_rules.xml` / `data_extraction_rules.xml` — ensure tokens excluded from cloud backup if policy requires |

### Verified OK (no action required)

- No Firebase `setAutoRetrievedSmsCodeForTesting` or hardcoded OTP in source
- `POST_NOTIFICATIONS`, `INTERNET`, `CAMERA`, `READ_MEDIA_IMAGES` declared appropriately
- FCM service registered; tokens revoked on logout
- Device ID is app-generated UUID (not Android ID) — disclose as device identifier in Data safety
- `google-services.json` tracked at `app/google-services.json` per `.gitignore` rules

---

## Quick reference commands

```bash
# Release bundle for Play
./gradlew bundleRelease

# Release SHA for Firebase (after keystore created)
keytool -list -v -keystore ~/krishifarms-release.keystore -alias krishifarms-upload

# Debug SHA (development OTP)
keytool -list -v -keystore ~/.android/debug.keystore -alias androiddebugkey -storepass android -keypass android
```

---

## Related docs

- [README.md](../README.md) — build setup, Firebase checklist, module status
- [docs/AGENTS.md](./AGENTS.md) — agent onboarding
- [docs/CHANGELOG.md](./CHANGELOG.md) — release history
- [docs/DESIGN_SYSTEM.md](./DESIGN_SYSTEM.md) — brand colors for icon/feature graphic
- Backend CRM: `docs/modules/ANDROID_CRM_PARITY.md` in krishifarms-backend repo

---

*Internal KrishiFarms deployment guide. Update this file when `versionCode`, signing, Firebase project, or store listing assets change.*
