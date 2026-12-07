# Android-only build guide

1. Download and extract this project.
2. Push it to your private GitHub repository.
3. GitHub Actions runs `.github/workflows/android.yml`.
4. Download `NanUma-debug-apk` from the successful workflow run's Artifacts.
5. Install `app-debug.apk`.
6. In NanUma, open the Accessibility setup shortcut and enable **NanUma 登入輔助**.
7. Return to NanUma, select an account, and choose **啟動並填入**.

Accessibility permission is optional and must be enabled by the device owner in Android Settings. It is used only for one-shot filling in the Taiwan-server game. It never presses Login.
