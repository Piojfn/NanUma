# Changelog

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
