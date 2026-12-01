# NeoDBLite

<p align="center">
  <img src="icon/icon.svg" width="128" alt="NeoDB Lite icon">
</p>

<p align="center">
  <strong>NeoDB Lite</strong><br>
  面向 NeoDB 與相容實例的非官方 Android 標記客戶端
</p>

<p align="center">
  <a href="https://github.com/KrelinnBios/NeoDBLite/releases"><img src="https://img.shields.io/github/v/release/KrelinnBios/NeoDBLite?style=flat-square&label=%E4%B8%8B%E8%BC%89&color=2f6f73" alt="最新版本"></a>
  <img src="https://img.shields.io/badge/平台-Android%207.0%2B-247344?style=flat-square" alt="Android 7.0+">
  <img src="https://img.shields.io/badge/授權-MIT-1f5f9c?style=flat-square" alt="MIT License">
</p>

<p align="center">
  <a href="README.md">简体中文</a> ·
  <a href="README.zh-Hant.md">繁體中文</a> ·
  <a href="README.en.md">English</a>
</p>

## 專案簡介

NeoDB Lite 是面向 [NeoDB](https://neodb.social) 及相容實例的非官方 Android 客戶端，用於在手機上瀏覽、搜尋和標記書影音遊等條目。

## 功能概覽

- 實例登入：填寫 NeoDB 實例域名，透過瀏覽器完成授權登入。
- 發現瀏覽：瀏覽當前熱門、為你推薦、分類趨勢、收藏單與原創播客，長按條目可快速標記。
- 條目搜尋：支援跨類目或限定類目搜尋，並保留最近搜尋紀錄；結果行同步顯示我的標記與評分。
- 條目詳情：查看封面、簡介、標籤、外部連結、評分與社群內容。
- 條目標記：管理收藏狀態、評分、短評、標籤、可見性和標記日期，支援標籤建議與日期檢查；標籤以空格分隔。
- 我的書架：按狀態、類目、標籤或關鍵字篩選，支援修改、刪除和日曆檢視。
- 我的主頁：查看個人資料、書架統計、當前目標進度、最近完成條目，以及自己建立和收藏的收藏單。
- 個性設定：切換主題和介面語言，檢查更新或登出。

## 介面預覽

<p align="center">
  <img src="screenshots/Screenshot_2026-06-30-18-12-40-43_8d633091d37a6aa.jpg" width="19%" alt="發現頁">
  <img src="screenshots/Screenshot_2026-06-30-18-12-53-95_8d633091d37a6aa.jpg" width="19%" alt="書架">
  <img src="screenshots/Screenshot_2026-06-30-18-13-36-45_8d633091d37a6aa.jpg" width="19%" alt="我的主頁">
  <img src="screenshots/Screenshot_2026-06-30-18-14-24-14_8d633091d37a6aa.jpg" width="19%" alt="條目詳情">
  <img src="screenshots/Screenshot_2026-06-30-18-17-47-14_8d633091d37a6aa.jpg" width="19%" alt="設定">
</p>

## 使用方式

### 安裝使用

從 [Releases](https://github.com/KrelinnBios/NeoDBLite/releases) 下載 `NeoDB-Lite.apk` 後安裝。

### 系統需求

Android 7.0（API 24）及以上。

目前 APK 僅提供 `arm64-v8a` 和 `armeabi-v7a` 架構版本。

### 更新方式

應用可在啟動時或設定頁檢查新版本。偵測到更新後，可以在應用內下載並安裝，也可以前往 Releases 頁面手動下載。

若無法覆蓋安裝，請先確認 APK 來源及簽章；解除安裝舊版可能清除本機資料。

## 隱私與資料

- 登入授權只用於存取所選擇的 NeoDB 或相容實例，登入狀態保存在裝置本機。
- 條目資料、封面、評分和評論來自所登入實例及其關聯來源。
- 請只從本倉庫 Releases 或可信來源安裝 APK，避免使用來源不明的改包版本。

## 內容邊界

- 本專案為非官方客戶端，與 NeoDB 專案及各實例營運方無隸屬關係。
- 請遵守所登入實例的服務規則、內容規範和所在地法律法規。
- 平台內容分別適用相應實例、內容提供者與權利人的條款、隱私政策及權利聲明。

## 授權條款

本專案依據 [MIT License](./LICENSE) 發布，允許使用、修改、散布及商業使用，但須保留授權條款與著作權聲明。

第三方軟體、內容與外部服務不會僅因本專案引用、存取、編譯或展示而自動納入 MIT 授權；實例回傳的資料和帳戶內容也不屬於本專案自身程式碼，詳見 [THIRD-PARTY-NOTICES.md](./THIRD-PARTY-NOTICES.md)。

## 回饋與貢獻

問題與建議請提交至 [Issues](https://github.com/KrelinnBios/NeoDBLite/issues)。
