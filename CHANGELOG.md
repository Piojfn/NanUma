# Changelog

## 1.1.0
- Redesigned the account selector with a trainer-themed purple/gold interface.
- Added All/Favorites filters, account notes in search, and a clearer account count.
- Added an explicit select-then-launch confirmation.
- Added a copy-password fallback for games whose password control is not exposed to Android Autofill.
- Improved Autofill field detection using hints, labels, resource IDs, and input types.
- Kept the Android Keystore-backed AES-GCM local vault.
- Clarified that Autofill cannot force-fill custom game widgets or submit the login form.
