<div align="center">

[EN](docs/CONTRIBUTING.en.md) | **繁中**

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="assets/logo/mistinn-wordmark-light.png">
  <img src="assets/logo/mistinn-wordmark.png" alt="霧宿：追放（NeoForge）" width="220">
</picture>

</div>

# 貢獻指南

這個倉庫是 [霧宿：追放](https://github.com/keeiv/mistinn-exile) 的 NeoForge 版本。模組本身的程式、劇情與素材都在 Fabric 倉庫；這裡只放讓它跑在 NeoForge 上的那一層。

世界觀、內容強度、美術規範、AI 工具的標註方式、提交與 PR 的規則，都照 [Fabric 倉庫的貢獻指南](https://github.com/keeiv/mistinn-exile/blob/main/CONTRIBUTING.md)。程式碼風格照 [Mistinn Code Style](CODE_STYLE.md)。下面只寫這個倉庫自己的部分。

## 改哪裡

| 想改的東西 | 改在哪裡 |
| --- | --- |
| 玩法、劇情、文字、素材、mixin | **Fabric 倉庫**。這裡的 `src/main` 由同步產生，手改的東西下次同步就會被蓋掉，CI 也會擋下 |
| NeoForge 上的事件、註冊、網路、渲染如何接上 | `src/main/java/life/shizune/mistinn/platform`、`client/platform`、`neoforge` |
| NeoForge 修改過遊戲本體，模組某一行必須不同 | 同步腳本的 `PATCHES`，寫明原因 |
| 建置、執行、CI | `build.gradle`、`build.ps1`、`.github/workflows` |

同步產生的檔案列在 `.synced`；不在清單裡、也不在上表三個套件裡的檔案，是這個倉庫自己的（例如 `META-INF/neoforge.mods.toml`、`mistinn.neoforge.mixins.json`、`data/neoforge` 與 `data/mistinn/neoforge` 底下的資料）。

## 同步

```
python scripts/sync_from_fabric.py [Fabric 倉庫的路徑]
```

預設讀取旁邊的 `../MistinnExile`。它會做這幾件事：

1. 把 Fabric 版 `src/main` 與 `src/client` 的原始碼與資源複製到這裡的 `src/main`。
2. 把每個 `net.fabricmc...` 的引用改成 platform 層同名的類別；Fabric API 用存取擴大開放的少數原版方法（目前是 `MenuScreens.register`），改成 platform 層的替代品。
3. 套用 `PATCHES`。某一條要改的原文在 Fabric 版已經不存在時，同步會停下來並說明是哪一條。
4. 列出「載入時就會註冊東西」的類別（`mistinn-neoforge/preload.json`）。NeoForge 只在註冊事件期間開放寫入登錄表，這些類別會在那時先載入。
5. 版本號跟著 Fabric 版的 `gradle.properties`。

`LICENSE`、`NOTICE`、`CREDITS.md` 也由同步原樣複製，素材的來源紀錄永遠和 Fabric 版一致，不要在這裡手改。

同步也會在 `fabric.ref` 記下這次用的是 Fabric 版的哪一個提交。CI 每次都拉那一個提交重跑同步，結果和倉庫裡的內容不同就失敗，所以同一份程式永遠得到同一個答案。另外有一個每天跑的檢查（`fabric-moved.yml`），Fabric 版的 `main` 往前走了就會變紅，提醒這裡開一個 PR 跑同步並提交。

## platform 層

platform 層的類別名稱與用法都對齊 Fabric API，讓同步過來的程式碼一個字都不用改。新增一個 Fabric API 的用法時：

1. 在 `platform`（兩邊都用得到的）或 `client/platform`（只在客戶端）加上同名、同形狀的類別。
2. 只「記下」註冊的東西，等 NeoForge 的對應事件來時再交出去（見 `CommonBridge`、`ClientBridge`）。
3. 需要掛在遊戲類別上的介面（例如附加資料的 `getAttached`），在 `interfaces.json` 做介面注入，並在 `neoforge.mixin` 用 mixin 讓它在執行時成立。

幾件與 Fabric 不同、已經處理好的事：

- **初始化的時機**：模組在 NeoForge 最後一個登錄表的註冊事件裡整個初始化。這時所有登錄表都還開著，NeoForge 自己的項目（例如生物都有的游泳速度屬性）也都已經在了。
- **死後保留但不存檔的附加資料**：NeoForge 只會搬能存檔的資料，其餘的由橋接層在玩家複製身體時手動搬過去，規則和 Fabric 一樣。
- **戰利品與生態域**：分別由 `DropsModifier`（全域戰利品修改器）和 `FeaturesModifier`（生態域修改器）接上，資料檔在 `data/neoforge` 與 `data/mistinn/neoforge`。

## 檢查 mixin

NeoForge 會修改遊戲本體，Fabric 版的 mixin 偶爾會因此對不上。升級 Minecraft 或 NeoForge 時先跑：

```
python scripts/check_mixin_targets.py <原版 JAR> <NeoForge 修補後的 JAR>
```

它會列出每個 mixin 指名的方法與 `@Shadow` 欄位，在兩邊不一樣的地方。列出來的不一定會壞（多一個多載通常無害），沒列出來的也可能壞（方法內容變了，`@At` 找的東西就跟著變），但這是第一個該看的地方。

## 開發環境

需要 Java 25 與 Python 3。在 Windows 上用 `build.ps1` 執行 Gradle：資料夾在 OneDrive 的中文路徑下時，它會先把資料夾對應成磁碟機代號，並把建置輸出與遊戲的執行資料夾放到 OneDrive 之外：有設定環境變數 `MISTINN_NEOFORGE_BUILD` 時放在那裡（例如空間較大的磁碟），否則放在 `~/.gradle/mistinn-neoforge`。

```
.\build.ps1 build
.\build.ps1 runServer
.\build.ps1 runClient -Psmoke
```

`runClient` 的開關：

- `-PquickPlay=<世界>`：直接進入一個已經存在的世界。
- `-Psmoke`：在標題畫面自己建一個新的自由探索世界，進去之後依序檢查：platform 層暫存的東西（按鍵、HUD、渲染器、模型、色調、選單畫面、訊息、生物屬性）都已交給 NeoForge，而且是在模組初始化之後；海灘有模組的地物；受傷時四肢扣血；死亡留下殘香、死後保留的資料跟到新身體；存檔離開再打開同一個世界，資料還在、也不會問要不要備份。全部通過記下 `smoke: ok` 並關閉遊戲，否則記下 `smoke: FAILED` 與每一項沒過的原因。新安裝的遊戲第一次會問無障礙設定，內容警告也要點一下才會過：請先在執行資料夾的 `options.txt` 寫上 `onboardAccessibility:false`，並在 `config/mistinn-client.properties` 寫上 `warned_version=<版本>`。
- `-PtraceScreens`：把每一個打開的畫面寫進記錄，適合沒有人看著的執行。
- `-PcrossServer=host:port`：跨載入器連線。客戶端隱藏視窗、關掉聲音，從標題畫面連到另一個建置已經開著的伺服器（例如鎏金的專用伺服器），依序檢查：模組的資料有送到、送出的標記伺服器會廣播回來、死亡重生和走進地獄之後資料都重新送到。全部通過記下 `cross: ok` 並關閉遊戲，否則記下 `cross: FAILED` 與原因（被拒絕時是伺服器給的原因）。測試帳號要是那台伺服器的管理員（`ops.json`）。反方向在鎏金那邊用 `runClientGameTest -PonlyTest=MistinnCrossLoaderTest -PcrossServer=host:port`。
- `-Psodium`：讓 Sodium 0.9.3 一起載入，看模組在 Sodium 底下畫出來的樣子。可以和 `-Psmoke` 一起用。
- `-Piris=<版本>`：再加上 Iris（Modrinth 上的版本號，例如 `1.11.7+26.3-neoforge`），並把光影包放進執行資料夾的 `shaderpacks`、在 `config/iris.properties` 選好。這時 `-Psmoke` 會多檢查 Iris 是否把模組的方塊對應到原版方塊。目前 26.3 的 Iris 1.11.7 只接受 Sodium 0.9.2，而 Sodium 0.9.2 在 NeoForge 26.3.0.118 上無法啟動，所以要等 Iris 出了新版才能用。

## 測試

完整的遊戲測試在 Fabric 倉庫執行。模組的行為兩邊相同，所以這裡只驗證 NeoForge 這一層有沒有接好：

- **建置**：同步結果與 Fabric 版一致、程式碼風格、編譯。
- **啟動**：專用伺服器帶著模組開起來；客戶端在沒有螢幕的機器上跑上面的 `-Psmoke`，記下 `smoke: ok`。客戶端的 mixin 大多要進了世界才會套用，所以一定要進世界。旁邊另一個工作再用 `-Psodium` 跑同一段（「Client boot with Sodium」），Sodium 或 NeoForge 出了新版、跟模組對不上時會在這裡變紅；它不是合併的必要條件。

修改 platform 層或橋接層之後，在本機至少跑一次伺服器與客戶端的啟動。

## 發布

推送 `vX.Y.Z` 標籤會建置並發布 `mistinn-neoforge-X.Y.Z.jar`。標籤要和 `gradle.properties` 的版本相同（也就是 Fabric 版的版本），建置與啟動都通過才會發布。發布前請確認已經同步到 Fabric 版的同一個版本。

## 授權

貢獻的程式碼以 [AGPL-3.0-only](LICENSE) 授權，與 Fabric 版相同。
