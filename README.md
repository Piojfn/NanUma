# NanUma Android Account Switcher

台服賽馬娘多帳號管理器 Android 原生專案。最低 Android 8.0 (API 26)。

## 功能
- 無固定帳號數量上限（實際受手機儲存空間限制）
- 新增、編輯、刪除、搜尋、收藏帳號
- AES-256-GCM 加密本機帳號保險庫，金鑰保存在 Android Keystore
- 啟動台服遊戲
- Android AutofillService：若遊戲登入欄位有提供 Android Autofill hints，系統可顯示 NanUma 帳號供選擇

## 建置
1. 安裝 Android Studio（建議最新版）及 Android SDK 35、JDK 17。
2. 用 Android Studio 開啟此資料夾 `NanUma`。
3. 等待 Gradle Sync 完成。
4. 選擇 Build > Build Bundle(s) / APK(s) > Build APK(s)。
5. APK 通常位於 `app/build/outputs/apk/debug/app-debug.apk`。

命令列建置：

```bash
gradle assembleDebug
```

## 使用
1. 安裝並開啟 NanUma。
2. 新增帳號名稱、電子郵件／小萌帳號及密碼。
3. 點選帳號的「選擇」會設定目前選取帳號並嘗試啟動遊戲。
4. 如要使用自動填入，點「啟用自動填入」，在 Android 設定中選擇 NanUma。
5. 在遊戲登入畫面點擊輸入欄位，若系統提供自動填入建議，選擇 NanUma 及對應帳號。

## 重要限制
- NanUma 不會也不能直接替換遊戲私有資料、登入 Token 或伺服器 Session。
- Android Autofill 只有在遊戲登入欄位暴露相容的 Autofill 欄位時才能運作；如果遊戲使用自訂輸入元件而不支援 Autofill，仍需手動輸入。
- 目前「選擇帳號」會啟動遊戲，不會自動登出目前遊戲帳號。請先在遊戲內登出，再使用 Autofill 選擇另一組帳號。
- 請勿將帳密匯出或分享給他人。本版本不提供雲端同步。

## 台服遊戲套件名稱
目前預設 `com.komoe.kmumamusumegp`。若你安裝的台服版本套件名稱不同，請修改 `MainActivity.java` 的 `GAME_PACKAGE` 及 Manifest 的 `<queries>`。

## 安全
帳號資料以 AES-GCM 加密後儲存在 App 私有目錄，金鑰由 Android Keystore 管理。解除安裝 App 或清除 App 資料會使本機保險庫遺失。請先確認你有遊戲官方帳號的復原方式。
# NanUma
