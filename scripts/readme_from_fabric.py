"""Writes this repository's READMEs (README.md, docs/README.en.md) from the Fabric repository's.

    python scripts/readme_from_fabric.py [path to the Fabric checkout]   (default: ../MistinnExile)

The two editions play the same, so everything a player reads about the mod (its features, its pictures, its story) is
the Gilded README's, kept word for word. What is this edition's own is put in its place: the head (the frostsilver
wordmark, the NeoForge badges), how to install it, the Gilded-and-Frostsilver section told from this side, shaders on
NeoForge, joining friends without the launcher, how it differs from Gilded and how this repository works, building
it, its layout and contributing. Pictures and the design documents stay in the Fabric repository and are linked there.

The sync runs this after copying the code, so the README follows the Fabric one. Each change is made where a given
heading or line is; if the Fabric README no longer has it, this stops and says which, rather than writing a README
that half describes the other edition.
"""

import os
import re
import sys

HERE = os.path.dirname(os.path.dirname(os.path.abspath(__file__)))
FABRIC = os.path.abspath(sys.argv[1] if len(sys.argv) > 1 else os.path.join(HERE, "..", "MistinnExile"))
GILDED = "https://github.com/keeiv/mistinn-exile"
RAW = "https://raw.githubusercontent.com/keeiv/mistinn-exile/main/"
BLOB = GILDED + "/blob/main/"
NEO_CI = "https://github.com/keeiv/mistinn-exile-neoforge/actions/workflows/ci.yml"


class Missing(Exception):
    pass


def need(text, old, what):
    if old not in text:
        raise Missing(f"{what}: the Fabric README no longer has {old[:70]!r}")


def swap(text, old, new, what):
    need(text, old, what)
    return text.replace(old, new, 1)


def split(text):
    """The README as its level-two sections: (heading line or None for what comes first, the lines under it)."""
    parts = re.split(r"(?m)^(?=## )", text)
    out = []
    for part in parts:
        if part.startswith("## "):
            head, _, body = part.partition("\n")
            out.append([head, body])
        else:
            out.append([None, part])
    return out


def join(parts):
    return "".join((head + "\n" if head else "") + body for head, body in parts)


def section(parts, heading):
    for part in parts:
        if part[0] == heading:
            return part
    raise Missing(f"section {heading!r}")


def subsections(body):
    """A section's body as its level-three parts, the same way."""
    pieces = re.split(r"(?m)^(?=### )", body)
    out = []
    for piece in pieces:
        if piece.startswith("### "):
            head, _, rest = piece.partition("\n")
            out.append([head, rest])
        else:
            out.append([None, piece])
    return out


def replace_sub(body, heading, new_body):
    subs = subsections(body)
    for sub in subs:
        if sub[0] == heading:
            sub[1] = new_body
            return join(subs)
    raise Missing(f"subsection {heading!r}")


def insert_before(parts, heading, new_parts):
    for i, part in enumerate(parts):
        if part[0] == heading:
            parts[i:i] = new_parts
            return
    raise Missing(f"section {heading!r}")


ZH = {
    "file": "README.md",
    "out": "README.md",
    "logo": "assets/logo/",
    "alt": 'alt="霧宿：追放"',
    "alt_new": 'alt="霧宿：追放-霜銀"',
    "sub": "  <sub>霜銀 · NeoForge</sub>\n",
    "bells": ("在金鐘旁歇息", "在鐘旁歇息"),
    "lede_after": "以及守在燈塔頂的燈守。\n",
    "lede": "\n這裡是 **霧宿：追放-霜銀**，霧宿在 NeoForge 上的版本，和 Fabric 上的 [霧宿：追放-鎏金]({g}) 成對，兩版可以互相連線。\n",
    "badge": "![Fabric](https://img.shields.io/badge/fabric_loader-0.20.1-DBD0B4)",
    "badge_new": "![NeoForge](https://img.shields.io/badge/neoforge-26.3.0.118-E68A3C)",
    "links": [
        ("](docs/images/", "](" + RAW + "docs/images/"),
        ("](docs/phase", "](" + BLOB + "docs/phase"),
        ("](CONTRIBUTING.md#使用-ai-工具)", "](" + BLOB + "CONTRIBUTING.md#使用-ai-工具)"),
    ],
    "toc_at": "- [從原始碼建置](#從原始碼建置)\n",
    "toc_add": "- [和鎏金的差別](#和鎏金的差別)\n- [它怎麼運作](#它怎麼運作)\n",
    "play": "## 開始遊玩",
    "play_body": """
霧宿啟動器目前只會安裝鎏金，霜銀請用你習慣的啟動器自己安裝：

1. 安裝 Minecraft 26.3 的 [NeoForge](https://neoforged.net/)（26.3.0.118 或更新），需要 Java 25。
2. 從 [Releases](https://github.com/keeiv/mistinn-exile-neoforge/releases) 下載 `mistinn-neoforge-<版本>.jar`，放進遊戲資料夾的 `mods`。
3. 進入生存模式的世界。伺服器與每一位玩家都要裝同一個版本的霧宿（鎏金或霜銀都可以）。

""",
    "editions": "### 鎏金與霜銀",
    "editions_body": """
霧宿分成兩個成對的版本，就像同一款遊戲的兩個版本：這裡的 NeoForge 版是**霧宿：追放-霜銀**，[Fabric 版]({g}) 是**霧宿：追放-鎏金**。兩版裝著同樣的方塊、物品與生物，劇情和玩法都一樣，只在「什麼東西在哪裡拿得到」上有些不同：

- **限定裝備**：霜銀的獵人做得出潮汐、霧與霜的裝備（潮鐘巨鎚、霧行長槍、鹽牙、冰凍箭），鎏金的獵人做得出鐘與錨的裝備（沉鐘大劍、錨刃、響鈴誘餌、電箭）。照的是你自己的版本，不是世界的；做出來的東西誰都能用，所以兩版的獵人可以互相交換對方做不出的裝備。
- **世界的樣子**：世界會記住它是在哪一版建立的，地上蓋起什麼照那一版。在霜銀建立的世界，鐘換成霜銀鐘，海上的霧鐘台多一倍，燈塔少一半。
- **霧裡的東西**：海岸霧中浮起什麼，照的是你自己的版本。霜銀的獵人身邊，霧影比較多、燈奴比較少；三種都遇得到。
- **各自的海岸生物**：霜銀的獵人身邊，土裡埋著背著舊鐘的**霜殼寄居蟹**，走近才鑽出來，正面打會被鐘擋掉大半，鐘聲還會把附近靠耳朵獵食的東西引來，被夾到會變慢、結凍；鎏金的獵人身邊則是被燈火引來的**鎏金燈蛾**，碰到你會讓你沾上金粉、在霧裡發亮，霧中的東西都看得見你。寄居蟹掉**霜鐘殼片**（敲響讓近處的生物減速、結凍），燈蛾掉**金鱗粉**（撒出去讓附近霧裡的生物發光）。兩樣誰都能用，只有對方的版本拿得到，所以可以互相交換；一個人玩的話，錨站的空投補給偶爾也會多塞一份鎏金獵人留下來交換的金鱗粉。兩樣材料各配四支箭，可以做成**霜鐘箭**（落地處會響，24 格內還沒盯上你的東西會往那裡去，拿來引開牠們）和**鎏金箭**（射中的目標在霧中發光三十秒，跟不丟）。
- **一起玩**：兩版可以互相連線，加入另一版的世界時會先說明那是哪一版的世界。連線由模組自己的霧宿網路協定（Mistinn Network Protocol）負責：NeoForge 和 Fabric 只負責傳送資料，誰能進來、狀態怎麼同步都由霧宿決定；兩邊的協定版本、模組版本或內容對不上時，加入畫面會說清楚是哪裡不一樣。
- **存檔**：兩版的存檔還不互通。

""",
    "shaders": "### 光影",
    "shaders_body": """
模組的光影相容層在霜銀也一樣在：裝了 Iris 時，模組的方塊、船與手持光源會對應到光影包裡最接近的原版方塊。不過 26.3 目前的 Iris 1.11.7（NeoForge 版）只接受 Sodium 0.9.2，而 Sodium 0.9.2 在 NeoForge 26.3.0.118 上無法啟動，所以要等 Iris 出了新版才能在霜銀用光影。Sodium 0.9.3 單獨使用沒有問題。

""",
    "friends": [
        ("好友在霧宿啟動器按 **加入好友** 貼上邀請碼，就會直接進到房間；在遊戲裡也可以從 **多人遊戲 → 用邀請碼加入** 貼上。",
         "好友在遊戲裡從 **多人遊戲 → 用邀請碼加入** 貼上邀請碼，就會進到房間。"),
        ("，霧宿啟動器會自動裝好它。", "；在霜銀上要自己把 NeoForge 版的 e4mc 放進 `mods`。"),
    ],
    "build": "## 從原始碼建置",
    "new": [
        ("## 和鎏金的差別", """
玩法沒有差別，差別在版本限定的內容（見[鎏金與霜銀](#鎏金與霜銀)）與載入器帶來的不同：

| 項目 | 鎏金（Fabric） | 霜銀（NeoForge） |
| --- | --- | --- |
| 載入器 | Fabric Loader 0.20.1 + Fabric API | NeoForge 26.3.0.118 |
| 霧宿啟動器 | 支援 | 還不支援，請自行安裝 |
| 存檔 | — | 兩版的存檔不互通，模組的資料存法不同 |
| 連線 | 兩版互通 | 兩版互通：霜銀與鎏金的伺服器、玩家可以一起玩 |
| 光影（Iris、Complementary） | 支援 | 相容層一樣在，但要等 Iris 支援 NeoForge 26.3 的 Sodium（見[光影](#光影)） |
| 完整的遊戲測試 | 在鎏金執行 | 這裡跑伺服器啟動、一段實際遊玩（受傷、死亡、重生、存檔後重開），以及兩個方向的跨載入器連線 |

"""),
        ("## 它怎麼運作", """
模組的每一行程式都寫在鎏金那邊，這裡用同步腳本搬過來：

- `scripts/sync_from_fabric.py` 把鎏金的原始碼與資源複製到 `src/main`，並把每個 Fabric API 的引用改成這裡的 platform 層；這份 README 也由它從鎏金的 README 產生（`scripts/readme_from_fabric.py`）。
- platform 層（`life.shizune.mistinn.platform`、`life.shizune.mistinn.client.platform`）用 NeoForge 實作出和 Fabric API 同樣形狀的類別：事件、附加資料、網路、渲染器、HUD、按鍵等等。
- `life.shizune.mistinn.neoforge` 是 NeoForge 的入口與橋接：宣告這個建置是霜銀，在 NeoForge 的註冊事件期間讓模組照原樣初始化，再把 NeoForge 的事件轉給 platform 層的監聽者。
- 少數因為 NeoForge 修改過遊戲本體而必須不同的地方，寫在同步腳本的 `PATCHES` 裡，每一條都附上原因；鎏金改到那一行時，同步會直接停下來，不會悄悄失效。

詳細的做法與規則寫在 [貢獻指南](CONTRIBUTING.md)。

"""),
    ],
    "build_body": """
需要 JDK 25。模組本身的程式由同步腳本從鎏金那邊搬來，所以通常先同步、再建置：

```powershell
python scripts/sync_from_fabric.py           # 從 ../MistinnExile 同步原始碼、資源與 README
.\\build.ps1 build                            # 產生 mistinn-neoforge-<版本>.jar
.\\build.ps1 runClient -Psmoke                # 冒煙測試：建世界、受傷、死亡、存檔再開
.\\build.ps1 runClient -PcrossServer=host:port # 跨載入器連線：連到鎏金的伺服器
.\\build.ps1 runServer                        # 專用伺服器
```

原始碼放在 OneDrive 或含中文的路徑時，`build.ps1` 會把資料夾對應到磁碟代號；設定環境變數 `MISTINN_NEOFORGE_BUILD` 可以把 Gradle 的快取、輸出與執行資料夾放到別的磁碟。

""",
    "layout": "## 專案結構",
    "layout_body": """
```text
src/main/java/life/shizune/mistinn/
  platform/          Fabric API 在 NeoForge 上的同形實作（這個倉庫自己的）
  client/platform/   用戶端那一半
  neoforge/          NeoForge 的入口、橋接、冒煙與跨載入器測試、mixin
  其餘               從鎏金同步過來的模組本體，各資料夾的用途見鎏金的 README
scripts/
  sync_from_fabric.py     同步原始碼、資源與 README
  readme_from_fabric.py   從鎏金的 README 產生這份
  check_mixin_targets.py  檢查 mixin 的目標在 NeoForge 上都還在
fabric.ref                上次同步的鎏金提交
```

""",
    "contrib": "## 參與貢獻",
    "contrib_body": """
這個倉庫只收 NeoForge 那一層的改動（platform 層、入口與橋接、同步腳本）；模組本身的程式、劇情與素材請到[鎏金的倉庫]({g})。請先讀 [貢獻指南](CONTRIBUTING.md)。

> [!IMPORTANT]
> AI 協助與手寫的貢獻一視同仁。Pull Request 必須通過安全審查，貼圖與模型必須是原創。詳見鎏金貢獻指南的[使用 AI 工具]({b}CONTRIBUTING.md#使用-ai-工具)。

問題回報請到[森之宿茶室官網](https://moriteahouse.shizune.life/account)。

""",
}

EN = {
    "file": "docs/README.en.md",
    "out": "docs/README.en.md",
    "logo": "../assets/logo/",
    "alt": 'alt="Mistinn: Exile"',
    "alt_new": 'alt="Mistinn: Exile - Frostsilver"',
    "sub": "  <sub>Frostsilver · NeoForge</sub>\n",
    "bells": ("golden bells to rest at", "bells to rest at"),
    "lede_after": "and a keeper atop a lighthouse.\n",
    "lede": "\nThis is **Mistinn: Exile - Frostsilver**, Mistinn on NeoForge, one of a pair with [Mistinn: Exile - Gilded]({g}) on Fabric; the two connect to each other.\n",
    "badge": "![Fabric](https://img.shields.io/badge/fabric_loader-0.20.1-DBD0B4)",
    "badge_new": "![NeoForge](https://img.shields.io/badge/neoforge-26.3.0.118-E68A3C)",
    "links": [
        ("](images/", "](" + RAW + "docs/images/"),
        ("](phase", "](" + BLOB + "docs/phase"),
        ("](CONTRIBUTING.en.md#", "](" + BLOB + "docs/CONTRIBUTING.en.md#"),
    ],
    "toc_at": "- [Building from source](#building-from-source)\n",
    "toc_add": "- [How it differs from Gilded](#how-it-differs-from-gilded)\n- [How this repository works](#how-this-repository-works)\n",
    "play": "## Playing",
    "play_body": """
The Mistinn Launcher installs Gilded only for now; install Frostsilver with the launcher you like:

1. Install [NeoForge](https://neoforged.net/) for Minecraft 26.3 (26.3.0.118 or newer); it needs Java 25.
2. Download `mistinn-neoforge-<version>.jar` from [Releases](https://github.com/keeiv/mistinn-exile-neoforge/releases) and put it in the game folder's `mods`.
3. Enter a survival world. The server and every player need the same version of Mistinn (Gilded or Frostsilver alike).

""",
    "editions": "### Gilded and Frostsilver",
    "editions_body": """
Mistinn comes as a pair of editions, like two versions of one game: this NeoForge build is **Mistinn: Exile - Frostsilver**, the [Fabric build]({g}) is **Mistinn: Exile - Gilded**. Both hold the same blocks, items and creatures, the same story and play; they differ only in what can be come by where:

- **Edition gear**: a Frostsilver hunter can forge the tide's, the mist's and the frost's gear (the Tide-Bell Maul, the Mistwalker Spear, the Salt Fang, the Frost Arrow), a Gilded hunter the bell's and the anchor's (the Sunken Bell Greatsword, the Anchor Blade, the Bell Lure, the Shock Arrow). This follows your own edition, not the world's; what is made works in anyone's hands, so hunters of the two trade what the other cannot make.
- **The land**: a world remembers the edition it was made in, and what is raised on it follows that edition. A world made in Frostsilver holds frostsilver bells in place of golden ones, twice the fog-bell stations out at sea, and half the lighthouses.
- **What the mist gives up**: what rises out of the shore's fog follows your own edition. Round a Frostsilver hunter there are more Mist Shades and fewer Lamp Thralls; every kind still comes.
- **Each edition's own shore creature**: round a Frostsilver hunter, **Rime Hermits** lie dug in under old frosted bells, come up when you walk close, turn most of a blow from the front on the bell, whose ring brings what hunts by ear nearby, and their grip slows and chills you; round a Gilded hunter, **Gilt Moths** come out of the fog drawn to carried light, and their touch leaves you dusted gold and shining, seen by whatever hunts in the fog. Hermits leave **Rime Bell Shards** (strike one and whatever is close is slowed and starts to freeze); moths leave **Gilt Dust** (scatter it and the fog's creatures near you shine). Anyone can use either, but only the other edition's hunters can get them, so they are worth trading; playing alone, a supply drop from the anchor station now and then holds gilt dust a Gilded hunter left there in trade. Either material with four arrows makes **Chime Arrows** (they ring where they land, and what hunts by ear within 24 blocks and is not yet on you goes there instead: a way to draw things off) or **Gilt Arrows** (what they strike shines through the mist for thirty seconds and cannot be lost).
- **Playing together**: the two connect to each other, and joining a world of the other edition says which it is first. The connection is the mod's own Mistinn Network Protocol: NeoForge and Fabric only carry the bytes, and who may come in and how the state is kept in step is the mod's decision; when the two sides' protocol, mod version or content do not match, the join screen says exactly what differs.
- **Saves**: worlds are not yet shared between the two.

""",
    "shaders": "### Shaders",
    "shaders_body": """
The mod's shader compatibility is here too: with Iris installed, the mod's blocks, boats and handheld lights are matched to the nearest vanilla ones in the shader pack. But 26.3's Iris 1.11.7 for NeoForge takes only Sodium 0.9.2, which does not start on NeoForge 26.3.0.118, so shaders on Frostsilver wait for a newer Iris. Sodium 0.9.3 on its own works.

""",
    "friends": [
        ("Friends paste it into **Join a Friend** in the Mistinn Launcher and go straight into the room, or use **Multiplayer → Join with Invite** in game.",
         "Friends paste it into **Multiplayer → Join with Invite** in game and go into the room."),
        (", which the Mistinn Launcher installs.", "; on Frostsilver, put the NeoForge build of e4mc in `mods` yourself."),
    ],
    "build": "## Building from source",
    "new": [
        ("## How it differs from Gilded", """
The play does not differ; the edition's own things do (see [Gilded and Frostsilver](#gilded-and-frostsilver)), and what the loader changes:

| | Gilded (Fabric) | Frostsilver (NeoForge) |
| --- | --- | --- |
| Loader | Fabric Loader 0.20.1 + Fabric API | NeoForge 26.3.0.118 |
| Mistinn Launcher | Supported | Not yet; install it yourself |
| Worlds | — | Not shared between the two: the mod keeps its data differently |
| Playing together | Both ways | Both ways: Frostsilver and Gilded servers and players play together |
| Shaders (Iris, Complementary) | Supported | The compatibility layer is there, waiting for an Iris that takes NeoForge 26.3's Sodium (see [Shaders](#shaders)) |
| The full game test suite | Run on Gilded | Here: the server boots, a stretch of play (hurt, death, respawn, saved and opened again), and a cross-loader join each way |

"""),
        ("## How this repository works", """
Every line of the mod is written on the Gilded side and brought over by a sync:

- `scripts/sync_from_fabric.py` copies Gilded's sources and resources into `src/main`, pointing each use of Fabric API at the platform layer here; it also writes this README from Gilded's (`scripts/readme_from_fabric.py`).
- The platform layer (`life.shizune.mistinn.platform`, `life.shizune.mistinn.client.platform`) offers on NeoForge the same shapes as Fabric API: events, attachments, networking, renderers, the HUD, keys and the rest.
- `life.shizune.mistinn.neoforge` is the NeoForge entry point and bridge: it declares this build Frostsilver, has the mod set itself up as it always does while NeoForge's register events run, and hands NeoForge's events on to the platform's listeners.
- The few lines that must differ because NeoForge patches the game are the sync's `PATCHES`, each with its reason; if Gilded changes such a line, the sync stops instead of quietly letting the patch lapse.

The details and the rules are in the [contributing guide](CONTRIBUTING.en.md).

"""),
    ],
    "build_body": """
JDK 25 is needed. The mod itself is brought over from Gilded by the sync, so as a rule sync first, then build:

```powershell
python scripts/sync_from_fabric.py           # sources, resources and README from ../MistinnExile
.\\build.ps1 build                            # makes mistinn-neoforge-<version>.jar
.\\build.ps1 runClient -Psmoke                # smoke run: a world made, hurt, death, saved and reopened
.\\build.ps1 runClient -PcrossServer=host:port # cross-loader join: to a Gilded server
.\\build.ps1 runServer                        # dedicated server
```

With the sources under OneDrive or a path with Chinese in it, `build.ps1` maps the folder to a drive letter; the environment variable `MISTINN_NEOFORGE_BUILD` puts Gradle's caches, output and run folders on another drive.

""",
    "layout": "## Project layout",
    "layout_body": """
```text
src/main/java/life/shizune/mistinn/
  platform/          Fabric API's shapes on NeoForge (this repository's own)
  client/platform/   the client's half
  neoforge/          the NeoForge entry point, bridge, smoke and cross-loader runs, mixins
  the rest           the mod itself, synced from Gilded; its folders are described in Gilded's README
scripts/
  sync_from_fabric.py     syncs sources, resources and the README
  readme_from_fabric.py   writes this README from Gilded's
  check_mixin_targets.py  checks every mixin's target is still there on NeoForge
fabric.ref                the Gilded commit last synced from
```

""",
    "contrib": "## Contributing",
    "contrib_body": """
This repository takes changes to the NeoForge layer only (the platform layer, the entry point and bridge, the sync); the mod's own code, story and art go to [the Gilded repository]({g}). Read the [contributing guide](CONTRIBUTING.en.md) first.

> [!IMPORTANT]
> AI-assisted and hand-written contributions are treated alike. Pull requests must pass the security review, and textures and models must be original. See [Using AI tools]({b}docs/CONTRIBUTING.en.md#using-ai-tools) in Gilded's contributing guide.

Report problems on the [MoriTeahouse site](https://moriteahouse.shizune.life/account).

""",
}


def fill(text):
    return text.replace("{g}", GILDED).replace("{b}", BLOB)


def write(spec):
    with open(os.path.join(FABRIC, spec["file"]), encoding="utf-8") as read:
        text = read.read().replace("\r\n", "\n")
    what = spec["file"]

    # the head: the frostsilver wordmark (this repository has its own), the NeoForge badges, and which edition this is
    head_end = text.index("\n</div>\n")
    head, rest = text[:head_end], text[head_end:]
    head = swap(head, spec["alt"], spec["alt_new"], what)
    head = swap(head, "  </picture>\n</h1>", "  </picture>\n  <br>\n" + spec["sub"] + "</h1>", what)
    head = swap(head, spec["bells"][0], spec["bells"][1], what)
    head = swap(head, spec["lede_after"], spec["lede_after"] + fill(spec["lede"]), what)
    head = swap(head, "https://github.com/keeiv/mistinn-exile/actions/workflows/ci.yml", NEO_CI, what)
    head = head.replace("https://github.com/keeiv/mistinn-exile/actions/workflows/ci.yml", NEO_CI)
    head = swap(head, spec["badge"], spec["badge_new"], what)
    text = head + rest

    # pictures and design documents live on the Gilded side; a kind of link the README does not use is fine
    for old, new in spec["links"]:
        text = text.replace(old, new)

    text = swap(text, spec["toc_at"], spec["toc_add"] + spec["toc_at"], what)

    parts = split(text)
    play = section(parts, spec["play"])
    subs = subsections(play[1])
    if subs[0][0] is not None:
        raise Missing(f"{what}: the introduction of {spec['play']!r}")
    subs[0][1] = fill(spec["play_body"])
    body = join(subs)
    body = replace_sub(body, spec["editions"], fill(spec["editions_body"]))
    body = replace_sub(body, spec["shaders"], spec["shaders_body"])
    for old, new in spec["friends"]:
        body = swap(body, old, new, what)
    play[1] = body

    section(parts, spec["build"])[1] = spec["build_body"]
    if any(part[0] == spec["layout"] for part in parts):
        section(parts, spec["layout"])[1] = spec["layout_body"]
    else:
        # the English README has no layout section of its own: this repository's goes after building it
        after = next(i for i, part in enumerate(parts) if part[0] == spec["build"]) + 1
        parts[after:after] = [[spec["layout"], spec["layout_body"]]]
    section(parts, spec["contrib"])[1] = fill(spec["contrib_body"])
    insert_before(parts, spec["build"], [[heading, fill(body)] for heading, body in spec["new"]])

    with open(os.path.join(HERE, spec["out"]), "w", encoding="utf-8", newline="\n") as out:
        out.write(join(parts))


def main():
    try:
        for spec in (ZH, EN):
            write(spec)
    except Missing as missing:
        sys.exit(f"readme: {missing}. Change scripts/readme_from_fabric.py to match, then sync again.")
    print("readme: wrote README.md and docs/README.en.md from the Gilded ones")


if __name__ == "__main__":
    main()
