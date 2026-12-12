# Calendar (Android)

Kotlin · Jetpack Compose (Material 3) · Room · DataStore · AlarmManager · manual DI.
minSdk 26, targetSdk/compileSdk 35.

## Build the APK
**Option A – Android Studio:** open this folder, let Gradle sync, then *Build ▸ Build APK(s)*.
Output: `app/build/outputs/apk/debug/app-debug.apk`.

**Option B – GitHub (no local setup):** push this folder to a GitHub repo. The workflow in
`.github/workflows/build-apk.yml` runs the unit tests and builds the APK. Download it from
*Actions ▸ latest run ▸ Artifacts ▸ calendar-apk*.

**Option C – command line** (JDK 17 + Android SDK 35 + Gradle 8.9):
`gradle :app:testDebugUnitTest :app:assembleDebug`

## Test notifications quickly
1. Install, open the app, go to **Settings ▸ Send a test notification** (allow notifications when asked).
2. Calendar ▸ tap today ▸ **Add note** ▸ turn on **Remind me** ▸ set the time 1–2 minutes ahead ▸ Save.
   Lock the phone; the notification arrives at that minute.
3. Birthdays ▸ **Add birthday** ▸ pick tomorrow's date ▸ enable **1 day before** ▸ Settings ▸ set the
   default reminder time 1–2 minutes ahead. Birthday alarms are recomputed when you change the time.
4. Reboot test: schedule a reminder 5 minutes ahead, reboot the device, and it still fires.
