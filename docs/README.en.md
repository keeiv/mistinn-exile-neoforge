<div align="center">

**EN** | [繁中](../README.md)

<h1>
  <picture>
    <source media="(prefers-color-scheme: dark)" srcset="../assets/logo/mistinn-wordmark-en-light.png">
    <img src="../assets/logo/mistinn-wordmark-en.png" alt="Mistinn: Exile - Frostsilver" width="330">
  </picture>
  <br>
  <sub>Frostsilver · NeoForge</sub>
</h1>

**A hunter sent from Rust Anchor Station enters the forbidden zone at the edge of the world.**

**Mistinn: Exile - Frostsilver**, the other half of a pair with [Mistinn: Exile - Gilded](https://github.com/keeiv/mistinn-exile) (the Fabric build).<br>
The same story and play, and the two connect to each other; a few pieces of gear and the look of the land are Frostsilver's own.

<sub>Content note: the mod deals with body horror, psychological horror, suicide and self-harm, and has a few sudden scares; the main menu's Mistinn Settings choose how much of it is shown (full, normal, light).</sub>

[![CI](https://github.com/keeiv/mistinn-exile-neoforge/actions/workflows/ci.yml/badge.svg)](https://github.com/keeiv/mistinn-exile-neoforge/actions/workflows/ci.yml)
![Minecraft](https://img.shields.io/badge/minecraft-26.3-62B47A)
![NeoForge](https://img.shields.io/badge/neoforge-26.3.0.118-E68A3C)
![Java](https://img.shields.io/badge/java-25-E76F00)
![License](https://img.shields.io/badge/license-AGPL--3.0--only-F99549)

</div>

## What it is

Mistinn: Exile is a souls-like mod for Minecraft Java: salt for money, residue where you fall, rest by the bells, damage taken limb by limb, gear in seven tiers, a grid inventory, and the keepers at the top of the lighthouses.

The full tour of the mod, its pictures and its story are in the [Fabric version's README](https://github.com/keeiv/mistinn-exile/blob/main/docs/README.en.md). This repository holds only what it takes to run the same mod on NeoForge.

## What is different in Frostsilver

As with two versions of one game, both hold the same blocks, items and creatures, and differ only in what can be come by where:

- **Edition gear**: a Frostsilver hunter can forge the Tide-Bell Maul, the Mistwalker Spear, the Salt Fang and the Frost Arrow; the Sunken Bell Greatsword, the Anchor Blade, the Bell Lure and the Shock Arrow only a Gilded hunter can. This follows your own edition; what is made works in anyone's hands, and can be traded with Gilded hunters.
- **The land**: a world made in Frostsilver holds frostsilver bells in place of golden ones, twice the fog-bell stations out at sea, and half the lighthouses.
- **What the mist gives up**: what rises out of the shore's fog follows your own edition. Round a Frostsilver hunter there are more Mist Shades and fewer Lamp Thralls; every kind still comes.
- **Playing together**: Frostsilver joins Gilded worlds and Gilded joins Frostsilver ones, and joining says which edition the world is first. The connection is the mod's own Mistinn Network Protocol; NeoForge only carries the bytes.

## Playing

1. Install [NeoForge](https://neoforged.net/) for Minecraft 26.3 (26.3.0.118 or later).
2. Download `mistinn-neoforge-<version>.jar` from [Releases](https://github.com/keeiv/mistinn-exile-neoforge/releases) into the game folder's `mods`.
3. Start the game. The server and every player need the same version.

The Mistinn launcher installs the Fabric version only; use the launcher you like for this one.

## How it differs from the Fabric version

The mod does not. What the loader changes:

| | Fabric version | NeoForge version |
| --- | --- | --- |
| Loader | Fabric Loader 0.20.1 + Fabric API | NeoForge 26.3.0.118 |
| Mistinn launcher | Supported | Not supported; install it yourself |
| Worlds | — | Not shared between the two: the mod keeps its data differently |
| Playing together | Both ways | Both ways: Frostsilver and Gilded servers and players play together |
| Shaders (Iris, Complementary) | Supported | The compatibility layer is there too; but 26.3's Iris 1.11.7 for NeoForge takes only Sodium 0.9.2, which does not start on NeoForge 26.3.0.118, so it waits for a newer Iris. Sodium 0.9.3 on its own works |
| The full game test suite | Run on the Fabric version | Here: the server boots, and a stretch of play: hurt, death, respawn, saved and opened again (see the contributing guide) |

## How it works

Every line of the mod is written in the Fabric repository and brought over by a sync:

- `scripts/sync_from_fabric.py` copies the Fabric version's sources and resources into `src/main`, pointing each use of Fabric API at the platform layer here.
- The platform layer (`life.shizune.mistinn.platform`, `life.shizune.mistinn.client.platform`) offers on NeoForge the same shapes as Fabric API: events, attachments, networking, renderers, the HUD, keys and the rest.
- `life.shizune.mistinn.neoforge` is the NeoForge entry point and bridge: it has the mod set itself up as it always does while NeoForge's register events run, and hands NeoForge's events on to the platform's listeners.
- The few lines that must differ because NeoForge patches the game are the sync's `PATCHES`, each with its reason; if the Fabric side changes such a line, the sync stops instead of quietly letting the patch lapse.

The details and the rules are in the [contributing guide](CONTRIBUTING.en.md).

## Licence

The code is licensed [AGPL-3.0-only](../LICENSE); the assets' sources and licences are in [CREDITS.md](../CREDITS.md) and [NOTICE](../NOTICE), as in the Fabric version.
