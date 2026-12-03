# Xent

A simple native Android app that paces your money.

1. Enter the money you have now.
2. Choose how many days it must last.
3. Xent gives you a daily amount to spend.
4. Record each expense; Xent checks it against today's limit and warns you at 80% and 100%.

Unspent money rolls forward and overspending lowers later days, so the daily amount is always fair.
Xent is **not** a bank app. It only records what you type in, stores everything on the device, and needs no account.

## Tech
Kotlin, Jetpack Compose (Material 3), Room, DataStore. Min SDK 26. Teal theme with automatic light/dark mode.

## Build
- Open the folder in Android Studio (Koala or newer) and run, or
- `gradle assembleDebug` (Gradle 8.9, JDK 17). The APK is in `app/build/outputs/apk/debug/`.
- Pushing to `main` also builds the APK in GitHub Actions (see `.github/workflows/build.yml`).

## Ideas for later
Categories, a home-screen widget, CSV export, reminders to log spending.
