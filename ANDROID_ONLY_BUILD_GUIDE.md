# NanUma：只有 Android 手機時的雲端編譯方式

## 需要
- Android 手機及網路
- GitHub 帳號
- Termux（建議從 F-Droid 或 Termux 官方 GitHub 安裝）

## 1. 在 GitHub 建立私人倉庫
1. 用瀏覽器開啟 https://github.com/new
2. Repository name 輸入 `NanUma`
3. 選擇 **Private**
4. 不要勾選新增 README、.gitignore 或 License
5. 建立倉庫

## 2. 用 Termux 上傳專案
先將 `NanUma-Android-CloudBuild.zip` 下載到手機的 Download 資料夾，再於 Termux 執行：

```bash
termux-setup-storage
pkg update -y
pkg install git unzip -y
cd ~/storage/downloads
unzip NanUma-Android-CloudBuild.zip
cd NanUma
git init
git branch -M main
git add .
git commit -m "Initial NanUma Android project"
git remote add origin https://github.com/YOUR_GITHUB_USERNAME/NanUma.git
git push -u origin main
```

將 `YOUR_GITHUB_USERNAME` 換成自己的 GitHub 使用者名稱。Git 要求密碼時，GitHub 不接受帳號密碼，請輸入 GitHub Personal Access Token（PAT）作為密碼。不要把 Token 傳給任何人，也不要貼到聊天中。建議建立只對 NanUma 私人倉庫有效、具 Contents: Read and write 權限的 fine-grained token。完成上傳後可撤銷 Token。

## 3. 等待 GitHub 編譯
1. 開啟自己的 `https://github.com/YOUR_GITHUB_USERNAME/NanUma`
2. 點選 **Actions**
3. 開啟 `Build NanUma APK`
4. 等待工作流程顯示綠色勾勾。第一次建置可能需要數分鐘。
5. 打開成功的執行紀錄，滑到 **Artifacts**。
6. 下載 `NanUma-debug-apk`，解壓縮後取得 `app-debug.apk`。

## 4. 安裝
1. 點擊 `app-debug.apk`。
2. Android 若提示禁止安裝，依提示允許瀏覽器或檔案管理員「安裝未知應用程式」。
3. 返回 APK 安裝畫面並安裝。
4. 開啟 NanUma。

## 注意
- GitHub 倉庫建議保持 Private，因為專案是個人用途。
- 此流程不會把遊戲帳密上傳到 GitHub；帳密是在安裝 App 後才輸入，儲存在手機本機加密保險庫。
- GitHub Actions 只會編譯原始碼，不會替你登入或操作賽馬娘。
- 目前專案尚未經實際雲端建置驗證。若編譯失敗，請開啟 Actions 的失敗紀錄，複製錯誤訊息來協助修正。
- Android Autofill 是否能在賽馬娘台服登入畫面運作，仍需在實機測試；不保證遊戲自訂輸入欄位支援。
