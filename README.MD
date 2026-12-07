# FocusPulse

**FocusPulse** (`com.gloven.focuspulse`) is an offline-first Pomodoro & Deep Work timer built with Kotlin, Jetpack Compose, Material 3, Room, and Jetpack DataStore for Android (`minSdk = 26`, `targetSdk = 36`).

## Features

- **Pomodoro & Deep Work Timer**: Customizable Focus, Short Break, and Long Break intervals with a smooth circular chronometer, cycle tracking, and subtle haptic feedback.
- **Persistent Background Timer Service**: Compliant `specialUse` Foreground Service with accurate lockscreen countdown and **Pause / Resume / Stop** notification actions (`POST_NOTIFICATIONS` runtime rationale on Android 13+).
- **Task & Category Tagging**: Create focus tasks tagged by category (`Coding`, `Study`, `Reading`, `Writing`, `Design`, `General`), link them to timer sessions, and track completed Pomodoros.
- **Local Analytics Dashboard**: 7-day bar chart, today's focus minutes, completed session counts, category breakdown, and daily streak tracking stored strictly on-device.
- **Settings & Appearance**: Configurable durations, sound/vibration/haptics toggles, and System / Light / Dark Material 3 theme support.

## Building & Signed Release AAB

```bash
export KEYSTORE_PATH=/path/to/my-upload-key.jks
export STORE_PASSWORD=your_store_password
export KEY_PASSWORD=your_key_password

gradle :app:bundleRelease
```

The release build enables R8 code shrinking (`isMinifyEnabled = true`) and resource shrinking (`isShrinkResources = true`) with rules configured in `app/proguard-rules.pro`.

---

## Privacy Policy (Google Play Store)

**Effective Date:** December 6, 2026  
**App Name:** FocusPulse  
**Package Name:** `com.gloven.focuspulse`  
**Contact:** maache76@gmail.com  

### 1. Overview
FocusPulse is designed with privacy as a core principle. The application operates **100% offline** and does not require an account, sign-in, or internet connection. We do not collect, transmit, sell, or share any personal or usage data.

### 2. Data Stored Locally on Your Device
All information you create in FocusPulse remains exclusively on your device's internal app storage:
- **Focus Tasks & Categories** (stored locally in an on-device Room SQLite database)
- **Completed Session History, Focus Minutes & Streaks** (stored locally in an on-device Room SQLite database)
- **App Preferences** such as timer durations, sound/vibration toggles, and theme selection (stored locally via Jetpack DataStore)

This data is never uploaded to any external server and is never accessible to the developer or third parties.

### 3. Third-Party Services, Analytics & Ads
- **Zero Analytics or Tracking SDKs:** FocusPulse contains no third-party analytics, crash-reporting trackers, or telemetry libraries.
- **Zero Advertising:** FocusPulse displays no advertisements and contains no ad SDKs.
- **Zero Network Requests:** FocusPulse does not request the `INTERNET` permission and makes no outbound network connections.

### 4. Android Permissions Explained
FocusPulse requests only the minimum permissions strictly required for timer functionality:
- **`FOREGROUND_SERVICE` & `FOREGROUND_SERVICE_SPECIAL_USE`**: Keeps your active Pomodoro or break countdown running accurately in the background while the screen is locked.
- **`POST_NOTIFICATIONS`** *(Android 13+, optional)*: Displays the persistent live countdown notification and alerts you when a focus session or break finishes. The timer continues to function normally even if you decline this permission.
- **`VIBRATE`**: Provides subtle vibration alerts when a session completes (can be disabled anytime in **Settings**).

### 5. Data Retention & Deletion
You have complete control over your local data at all times:
- You can delete individual tasks, clear completed tasks, or reset your entire session history from **Settings → Clear History**.
- Uninstalling FocusPulse permanently removes all locally stored databases and preferences from your device (subject to your device's standard Android backup settings, if enabled by you).

### 6. Children's Privacy
FocusPulse does not collect any personal information from anyone, including children under the age of 13.

### 7. Changes to This Privacy Policy
If this Privacy Policy is updated in a future version of the app, the updated effective date and terms will be published in this document and within the app's **Settings & Privacy** section.

### 8. Contact Us
If you have any questions about this Privacy Policy or FocusPulse, please contact:  
**Email:** maache76@gmail.com

---

## Google Play Data Safety Summary

| Data Safety Question | Declaration |
| :--- | :--- |
| Does your app collect or share any required user data types? | **No** |
| Is all user data encrypted in transit? | **N/A** (no data transmitted off-device) |
| Do you provide a way for users to request data deletion? | **Yes** (users can delete tasks/history directly in-app or by uninstalling) |
