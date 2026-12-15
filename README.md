# Notes for Android

An offline-first notebook with search, checklists, labels, pinned notes, archive and Trash. Local notes use Room and do not require an account. The existing application ID and database name/schema are unchanged.

## Firebase backup

Cloud backup is opt-in and manual. Back up this device replaces the single cloud copy for that account; restore adds missing notes and never overwrites local edits. Use the same verified email account on both devices. Backups are not end-to-end encrypted and are limited to 200,000 characters / 800,000 UTF-8 bytes.

1. In the intended Firebase project, register Android app `com.aistudio.keepnotes.mnyw`. Save its client configuration to `app/google-services.json`.
2. Enable Email/Password in Authentication. Create Firestore in production mode.
3. Deploy the included restrictive Firestore rules and indexes: `firebase deploy --project YOUR_PROJECT_ID --only firestore`. The rules allow only the verified owner to read, write or remove their backup; all other paths are denied.
4. Build the APK again with the config. Without it, local notes and update checks still work but cloud backup is unavailable.

Do not put service-account keys, store passwords, or release signing keys in Git. The client JSON can be provided through the build system instead of committing it.

## APKs and updates

Install Android SDK 36.1, Build Tools 36.0.0 and JDK 17, then run `./gradlew :app:testDebugUnitTest :app:assembleDebug`.
For a release, set `KEYSTORE_PATH`, `STORE_PASSWORD`, `KEY_ALIAS` and `KEY_PASSWORD` in your private build environment and run `./gradlew :app:assembleRelease`. Ship **Notes-Android.apk** as the release asset for tags such as `v1.1.0`. The installed version code must match major × 10000 + minor × 100 + patch. Never change the application ID or signer for an in-place update.

The updater checks only this repository’s stable releases. It downloads after your tap, validates the APK against the release and installed package/signer, and opens Android’s install confirmation. It never silently installs updates. Existing v1.0 APKs built with a different certificate cannot be upgraded in place unless the same certificate is used. Do not uninstall an old version before exporting anything you need to keep.
