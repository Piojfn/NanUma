# Changelog

## 2.1.3
- Moved the fixed debug signing key out of the repository into GitHub Secrets (NANUMA_DEBUG_KEY_PEM / NANUMA_DEBUG_CERT_PEM), with a newly rotated key, so the repository can be made public without exposing the key. The workflow passes the secrets to the build as environment variables and build.gradle rebuilds the signing keystore from them.
- Note: the signing key changed once more, so this version cannot install over 2.1.2 or earlier. Uninstall the old app one last time, then install 2.1.3; all later updates will install over it normally.

## 2.1.2
- Fixed the account-count label ("N 個帳號") in the hero card being clipped at the bottom: the 16dp top margin was applied to that label only, pushing it below the stats row's bounds. The margin now sits on the stats row itself and both labels include font padding, so the count and the "◆ 本機加密保管" label align and render fully.

## 2.1.1
- Fixed the "package conflicts with existing package" install error: every GitHub Actions build previously used a fresh, temporary debug signing key, so new APKs could not install over the previous version. Builds now use a fixed debug signing key stored in the repository (signing/debug-key.pem + signing/debug-cert.pem), so future updates install over the existing app without conflict.
- Note: because the old builds were signed with a one-time key that no longer exists, this version cannot install over 2.1.0 or earlier. Uninstall the old app once, then install 2.1.1; from then on updates will install normally.

## 2.1.0
- Added a Settings screen, opened from the gear button on the home screen.
- Added theme mode: follow system, light, or dark, applied across the whole UI.
- Added autofill validity window options of 1, 2, or 5 minutes (previously fixed at 2 minutes).
- Added optional auto-clear of the clipboard 30 seconds after copying a password (on by default).
- Fixed an accessibility service compile error (the collected node list was declared inside the try block and not visible in finally) that broke the 2.0.0 build.

## 2.0.0
- Added explicit one-shot Accessibility-assisted login field entry, restricted to the Taiwan Uma Musume package.
- Added in-app status and shortcut to Android Accessibility settings.
- Added two-minute pending-account expiry and no-auto-submit behavior.
- Kept Autofill and copy-password fallback.
