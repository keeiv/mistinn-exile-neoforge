<div align="center">

[EN](docs/README.en.md) | **繁中**

<h1>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="assets/logo/mistinn-wordmark-light.png">
    <img src="assets/logo/mistinn-wordmark.png" alt="霧宿：追放-霜銀" width="320">
  </picture>
  <br>
  <sub>霜銀 · NeoForge</sub>
</h1>

**鏽錨站特派的追獵者，走進世界邊緣的禁區。**

**霧宿：追放-霜銀**，[霧宿：追放-鎏金](https://github.com/keeiv/mistinn-exile)（Fabric 版）成對的另一個版本。<br>
劇情和玩法一樣，兩版可以互相連線；有幾件裝備和世界的樣子只屬於霜銀。

<sub>內容提醒：本模組包含肉體恐怖、心理恐怖、自殺與自殘等沉重題材，以及少量突發性驚嚇演出；可以在主選單的「霧岸設定」選擇內容強度（完整、一般、輕鬆）。</sub>

[![CI](https://github.com/keeiv/mistinn-exile-neoforge/actions/workflows/ci.yml/badge.svg)](https://github.com/keeiv/mistinn-exile-neoforge/actions/workflows/ci.yml)
![Minecraft](https://img.shields.io/badge/minecraft-26.3-62B47A)
![NeoForge](https://img.shields.io/badge/neoforge-26.3.0.118-E68A3C)
![Java](https://img.shields.io/badge/java-25-E76F00)
![License](https://img.shields.io/badge/license-AGPL--3.0--only-F99549)

</div>

## 這是什麼

霧宿：追放是一款魂系的 Minecraft Java 模組：以鹽為貨幣、死亡化為殘香、在鐘旁歇息，四肢分開計算的傷害、七個品級的裝備、格子背包，以及守在燈塔頂的燈守。

完整的功能介紹、畫面與劇情說明都在 [鎏金版的 README](https://github.com/keeiv/mistinn-exile#readme)。這個倉庫只放讓同一個模組跑在 NeoForge 上需要的東西。

## 霜銀有什麼不同

就像同一款遊戲的兩個版本，兩版裝著同樣的方塊、物品與生物，只在「什麼東西在哪裡拿得到」上不同：

- **限定裝備**：霜銀的獵人做得出潮鐘巨鎚、霧行長槍、鹽牙、冰凍箭；沉鐘大劍、錨刃、響鈴誘餌、電箭則只有鎏金的獵人做得出。照的是你自己的版本，做出來的東西誰都能用，可以跟鎏金的獵人交換。
- **世界的樣子**：在霜銀建立的世界，鐘換成霜銀鐘，海上的霧鐘台多一倍，燈塔少一半。
- **霧裡的東西**：海岸霧中浮起什麼，照的是你自己的版本。霜銀的獵人身邊，霧影比較多、燈奴比較少；三種都遇得到。
- **互相連線**：霜銀可以加入鎏金的世界，鎏金也可以加入霜銀的世界，加入時會先說明那是哪一版的世界。連線由模組自己的霧宿網路協定負責，NeoForge 只負責傳送資料。

## 開始遊玩

1. 安裝 Minecraft 26.3 的 [NeoForge](https://neoforged.net/)（26.3.0.118 或更新）。
2. 從 [Releases](https://github.com/keeiv/mistinn-exile-neoforge/releases) 下載 `mistinn-neoforge-<版本>.jar`，放進遊戲資料夾的 `mods`。
3. 啟動遊戲。伺服器與每一位玩家都要裝同一個版本。

霧宿啟動器只支援 Fabric 版；NeoForge 版請用你習慣的啟動器。

## 和 Fabric 版的差別

模組本身沒有差別。下面這些是載入器帶來的不同：

| 項目 | Fabric 版 | NeoForge 版 |
| --- | --- | --- |
| 載入器 | Fabric Loader 0.20.1 + Fabric API | NeoForge 26.3.0.118 |
| 霧宿啟動器 | 支援 | 不支援，請自行安裝 |
| 存檔 | — | 兩個版本的存檔不互通，模組的資料存法不同 |
| 連線 | 兩版互通 | 兩版互通：霜銀與鎏金的伺服器、玩家可以一起玩 |
| 光影（Iris、Complementary） | 支援 | 相容層一樣在；不過 26.3 目前的 Iris 1.11.7（NeoForge 版）只接受 Sodium 0.9.2，而它在 NeoForge 26.3.0.118 上無法啟動，要等 Iris 更新。Sodium 0.9.3 單獨使用沒有問題 |
| 完整的遊戲測試 | 在 Fabric 版執行 | 這裡跑伺服器啟動，以及一段實際遊玩：受傷、死亡、重生、存檔後重開（見貢獻指南） |

## 它怎麼運作

模組的每一行程式都寫在 Fabric 版，這裡用同步腳本搬過來：

- `scripts/sync_from_fabric.py` 把 Fabric 版的原始碼與資源複製到 `src/main`，並把每個 Fabric API 的引用改成這裡的 platform 層。
- platform 層（`life.shizune.mistinn.platform`、`life.shizune.mistinn.client.platform`）用 NeoForge 實作出和 Fabric API 同樣形狀的類別：事件、附加資料、網路、渲染器、HUD、按鍵等等。
- `life.shizune.mistinn.neoforge` 是 NeoForge 的入口與橋接：在 NeoForge 的註冊事件期間讓模組照原樣初始化，再把 NeoForge 的事件轉給 platform 層的監聽者。
- 少數因為 NeoForge 修改過遊戲本體而必須不同的地方，寫在同步腳本的 `PATCHES` 裡，每一條都附上原因；Fabric 版改到那一行時，同步會直接停下來，不會悄悄失效。

詳細的做法與規則寫在 [貢獻指南](CONTRIBUTING.md)。

## 授權

程式碼以 [AGPL-3.0-only](LICENSE) 授權，素材的來源與授權見 [CREDITS.md](CREDITS.md) 與 [NOTICE](NOTICE)，與 Fabric 版相同。
