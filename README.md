# NanUma 2.1.0

台服《賽馬娘》Android 帳號管理工具。

## 功能
- 管理 30 個以上帳號，支援搜尋、收藏、備註，以及新增／編輯／刪除
- AES-256-GCM 加密的本機帳號庫；金鑰存放於 Android Keystore
- 啟動台服《賽馬娘》
- 在目標 App 提供相容欄位時，可作為 Android Autofill 提供者
- 明確的、單次性的無障礙輔助填入，僅限台服遊戲
- 複製密碼備援
- 設定畫面：主題模式（跟隨系統／淺色／深色）、自動填入有效時間、複製密碼後自動清除剪貼簿

## 無障礙輔助填入
1. 開啟 NanUma，到 Android 無障礙設定中啟用「NanUma 登入輔助」。
2. 選擇一個帳號，按「啟動並填入」。
3. NanUma 會讓該帳號在有效時間內待命（預設 2 分鐘，可在設定中改為 1／2／5 分鐘），並啟動遊戲。
4. 服務只回應套件 `com.komoe.kmumamusumegp`，尋找帳號／電子郵件欄位與密碼欄位，並嘗試 `ACTION_SET_TEXT`。
5. 填入成功後會清除這次單次請求。你必須自行檢查欄位內容，並親自按下遊戲的登入按鈕。

服務不會觀察其他 App、不會記錄按鍵、不會上傳資料，也不會送出登入表單。Android／遊戲 UI 的實作仍可能阻擋無障礙文字填入；遇到這種情況，請改用複製密碼備援。

## 建置
- Android Gradle Plugin 8.7.3、Gradle 8.9、JDK 17
- compileSdk 35、minSdk 26
- `gradle --no-daemon assembleDebug`
- APK：`app/build/outputs/apk/debug/app-debug.apk`
