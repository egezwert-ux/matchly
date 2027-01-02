# Implementation Plan - App Streamlining, Billing Verification & Developer Mode

This plan outlines the steps to streamline the app navigation (removing redundant tabs like Guess/redundant slip clutter), verify Google Play Billing product IDs and configurations, and finalize Developer Mode.

## User Review Required

- **Navigation Streamlining**: We will evaluate whether to remove the redundant `Guess` tab or consolidate slip features to keep the app super clean and focused on AI Predictions, Expert Tipsters, and Saved Analyses.
- **Billing Product IDs**: Verify that Google Play Console product IDs in `BillingManager.kt` match subscription and in-app purchase requirements.

## Open Questions

- Should we keep "Saved Analyses" (formerly Kupon) and remove "Guess" (Tahmin Oyunu), or keep both? (Proposal: Remove redundant `Guess` tab to keep the app 100% focused on professional AI predictions and expert tipsters).

## Proposed Changes

### Navigation & UI Streamlining
#### [MODIFY] [MatchlyApp.kt](file:///C:/FlutterProjects/MatchlyPredictions/android/app/src/main/java/com/matchly/predictions/ui/MatchlyApp.kt)
- Remove the redundant `Guess` tab from bottom navigation and clean up unused screens to avoid UI clutter.

### Billing & Store Configuration
#### [MODIFY] [BillingManager.kt](file:///C:/FlutterProjects/MatchlyPredictions/android/app/src/main/java/com/matchly/predictions/data/BillingManager.kt)
- Verify and finalize Google Play Billing product IDs (`matchly_weekly_vip`, `matchly_monthly_vip`, `matchlyearly`, etc.) and ensure robust error handling.

## Verification Plan

### Automated Tests
- Run Gradle build (`gradle_build("app:assembleDebug")`) to verify zero compilation errors.

### Manual Verification
- Review navigation items in bottom bar and test Settings Developer Mode with password `18246343EGE4532`.
