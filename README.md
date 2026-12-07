# NanUma 2.0.0

Android account manager for Taiwan-server Uma Musume.

## Features
- Manage 30+ accounts, search, favorites, notes, add/edit/delete
- AES-256-GCM encrypted local account vault; key stored in Android Keystore
- Launch Taiwan-server Uma Musume
- Android Autofill provider where the target exposes compatible fields
- Explicit, one-shot Accessibility-assisted field entry for the Taiwan-server game only
- Copy-password fallback

## Accessibility-assisted entry
1. Open NanUma and enable **NanUma 登入輔助** from Android Accessibility settings.
2. Select an account and choose **啟動並填入**.
3. NanUma arms that account for up to two minutes and launches the game.
4. The service only responds to package `com.komoe.kmumamusumegp`, looks for a username/email field plus a password field, and attempts `ACTION_SET_TEXT`.
5. It clears the one-shot request after successful entry. You must review the fields and press the game's Login button yourself.

The service does not observe other apps, capture keystrokes, upload data, or submit the login form. Android/game UI implementations may still block accessibility text entry; in that case use the copy-password fallback.

## Build
- Android Gradle Plugin 8.7.3, Gradle 8.9, JDK 17
- compileSdk 35, minSdk 26
- `gradle --no-daemon assembleDebug`
- APK: `app/build/outputs/apk/debug/app-debug.apk`
