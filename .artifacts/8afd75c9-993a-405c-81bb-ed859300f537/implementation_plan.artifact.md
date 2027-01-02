# Implementation Plan - App Streamlining, Billing Verification, Logo Splash & Developer Mode

This plan outlines the steps to streamline the app navigation (removing redundant tabs like Guess/Kupon), verify Google Play Billing product IDs and keys, set the user's provided logo on the Splash Screen, and finalize Developer Mode.

## User Review Required

- **Navigation Streamlining**: Remove the redundant `Guess` (Tahmin Oyunu) tab to keep the app 100% focused on AI Predictions, Expert Tipsters, and Saved Analyses (Kuponum).
- **Billing Product IDs**: Verify that Google Play Console product IDs in `BillingManager.kt` match subscription and in-app purchase requirements.
- **Splash Screen Logo**: Place the user's uploaded logo image as the splash screen graphic.

## Open Questions

- None. The user wants to remove the redundant Guess tab, update Billing keys, set the uploaded logo on Splash, and keep Developer Mode secured with password `18246343EGE4532`.

## Proposed Changes

### Navigation & UI Streamlining
#### [MODIFY] [MatchlyApp.kt](file:///C:/FlutterProjects/MatchlyPredictions/android/app/src/main/java/com/matchly/predictions/ui/MatchlyApp.kt)
- Remove the redundant `Guess` tab from bottom navigation.

### Splash Screen
#### [MODIFY] [SplashScreen.kt](file:///C:/FlutterProjects/MatchlyPredictions/android/app/src/main/java/com/matchly/predictions/ui/SplashScreen.kt)
- Update splash screen graphics to incorporate the user's uploaded logo.

### Billing & Store Configuration
#### [MODIFY] [BillingManager.kt](file:///C:/FlutterProjects/MatchlyPredictions/android/app/src/main/java/com/matchly/predictions/data/BillingManager.kt)
- Verify and finalize Google Play Billing product IDs (`matchly_weekly_vip`, `matchly_monthly_vip`, `matchlyearly`, etc.).

## Verification Plan

### Automated Tests
- Run Gradle build (`gradle_build("app:assembleDebug")`) to verify zero compilation errors.

### Manual Verification
- Review navigation items in bottom bar and test Settings Developer Mode with password `18246343EGE4532`.
