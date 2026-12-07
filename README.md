# NanUma 1.1.0

Android account manager for Taiwan-server Uma Musume.

## Features
- Manage 30+ accounts (no fixed account-count limit in the UI)
- Search by nickname, email, or note
- Favorites filter and account notes
- Add, edit, and delete saved accounts
- AES-GCM encrypted local vault; key stored in Android Keystore
- Launch the installed Taiwan-server game package
- Android Autofill provider with additional field-detection heuristics
- Copy-password fallback for login screens that do not expose a compatible password field
- Updated dark-purple / gold trainer-selection interface

## Important limitations
Android Autofill only works when the target game's login screen exposes compatible editable fields to Android's Autofill framework. Some games use custom WebView/native controls that do not expose username/password semantics. NanUma cannot bypass that limitation or read/modify another app's private session. If the game exposes only the email field, the password may still need to be pasted manually using the account card's **複製密碼** action.

Autofill fills fields; it does not press the game's Login button. Review the filled credentials and submit the login inside the game yourself. No Accessibility auto-clicking or session modification is included.

Passwords are encrypted at rest in the app's private storage using AES-256-GCM with a key in Android Keystore. The copy-password fallback places the password on the system clipboard, so paste it promptly and avoid sharing clipboard contents.

## Build
- Android Gradle Plugin 8.7.3
- Gradle 8.9
- JDK 17
- compileSdk 35, minSdk 26

Run `gradle --no-daemon assembleDebug`. APK output: `app/build/outputs/apk/debug/app-debug.apk`.

GitHub Actions workflow: `.github/workflows/android.yml`.
