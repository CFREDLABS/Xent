# Note for the AI agent

This zip is a complete native Android project called **Xent** (Kotlin, Jetpack Compose Material 3, Room, DataStore). Min SDK 26.

## What to do
1. Unzip `xent-for-agent.zip` at the repository root so the files land at the root (`settings.gradle.kts`, `app/`, `.github/`, `README.md`, and so on). Do not leave them inside an extra folder.
2. Delete `xent-for-agent.zip` after extracting. Keep this note out of the final repo or move it to `docs/AGENT_NOTE.md`.
3. Verify the build with `gradle assembleDebug` (Gradle 8.9, JDK 17). The workflow `.github/workflows/build.yml` does the same on GitHub Actions and uploads `app-debug.apk`.
4. If there are compile errors, fix them with the smallest possible changes and keep the app\'s behaviour unchanged.
5. Commit to `main` (or open a pull request and tell the owner to merge it), then confirm the "Build APK" workflow run succeeds.

## What the app does (do not change)
- Setup: user enters the money they have, a number of days, and a currency symbol. App shows the daily amount.
- Daily limit = money left at the start of the day / days left including that day. Unspent money rolls forward; overspending lowers later days. All amounts are stored in cents.
- Today tab: ring showing what is left of today\'s limit, balance, days left, tomorrow\'s limit, list of today\'s expenses, a + button to add an expense. Warns at 80% and over 100% of the limit.
- History tab: each day\'s spent vs limit. Plan tab: plan details and "Start a new plan" (clears expenses).
- It is not a bank app. It only records what the user types. Everything is stored on the device.

## Design rules
Simple, teal accent, neutral base, automatic light/dark mode, rounded cards, 3-tab bottom navigation. Keep it simple.

## Nice-to-have next steps (only after the build is green)
Expense categories, home-screen widget, CSV export, daily reminder to log spending.
