<div align="center">

**EN** | [繁中](../CONTRIBUTING.md)

<picture>
  <source media="(prefers-color-scheme: dark)" srcset="../assets/logo/mistinn-wordmark-en-light.png">
  <img src="../assets/logo/mistinn-wordmark-en.png" alt="Mistinn: Exile (NeoForge)" width="226">
</picture>

</div>

# Contributing

This repository is the NeoForge version of [Mistinn: Exile](https://github.com/keeiv/mistinn-exile). The mod's code, story and art all live in the Fabric repository; this one holds only the layer that runs it on NeoForge.

The world, content levels, art rules, how AI tools are credited, and the rules for commits and pull requests are the [Fabric repository's contributing guide](https://github.com/keeiv/mistinn-exile/blob/main/docs/CONTRIBUTING.en.md). Code follows the [Mistinn Code Style](CODE_STYLE.en.md). What follows is only this repository's own.

## Where a change goes

| To change | Change it in |
| --- | --- |
| Play, story, text, art, mixins | **The Fabric repository.** `src/main` here is made by the sync; a hand edit is overwritten by the next sync, and CI stops it first |
| How events, registration, networking and rendering are wired on NeoForge | `src/main/java/life/shizune/mistinn/platform`, `client/platform`, `neoforge` |
| A line of the mod that must differ because NeoForge patches the game | The sync's `PATCHES`, with the reason |
| Building, running, CI | `build.gradle`, `build.ps1`, `.github/workflows` |

The files the sync makes are listed in `.synced`; a file in neither that list nor the three packages above is this repository's own (such as `META-INF/neoforge.mods.toml`, `mistinn.neoforge.mixins.json`, and the data under `data/neoforge` and `data/mistinn/neoforge`).

## The sync

```
python scripts/sync_from_fabric.py [path to the Fabric checkout]
```

It reads `../MistinnExile` by default, and:

1. Copies the Fabric version's `src/main` and `src/client` sources and resources into `src/main` here.
2. Points each `net.fabricmc...` name at the platform layer's class of the same name, and the few game methods Fabric API opens with access wideners (now `MenuScreens.register`) at the platform's stand-ins.
3. Applies `PATCHES`. If a patch's original line is gone from the Fabric side, the sync stops and names it.
4. Lists the classes that register something as they load (`mistinn-neoforge/preload.json`): NeoForge only lets registries be written during its register events, so these are loaded then.
5. Takes the version from the Fabric side's `gradle.properties`.

`LICENSE`, `NOTICE` and `CREDITS.md` are copied word for word by the sync too, so the record of where every asset came from always matches the Fabric side; do not edit them here.

The sync also records in `fabric.ref` which Fabric commit it came from. CI syncs from that same commit every time and fails if the result differs from what is committed, so the same code always gets the same answer. A daily check (`fabric-moved.yml`) goes red once the Fabric side's `main` has moved past it, as the reminder to open a pull request that syncs and commits.

## The platform layer

The platform layer's classes match Fabric API's names and shapes, so the synced code needs no change at all. To support another use of Fabric API:

1. Add the class of the same name and shape to `platform` (used on both sides) or `client/platform` (client only).
2. Only note what is registered, and hand it over when NeoForge's event for it comes (see `CommonBridge` and `ClientBridge`).
3. An interface the game's classes must carry (such as attachments' `getAttached`) is injected through `interfaces.json` at build time and made true at run time by a mixin in `neoforge.mixin`.

A few things that differ from Fabric and are already handled:

- **When the mod sets itself up**: wholly during NeoForge's register event for its last registry. Every registry is still open then, and NeoForge's own entries (the swim speed attribute every creature has, say) are already there.
- **Data kept over death but not saved**: NeoForge carries over only what it can save; the bridge carries the rest when a player's body is copied, by the same rule as Fabric.
- **Loot and biomes**: wired through `DropsModifier` (a global loot modifier) and `FeaturesModifier` (a biome modifier), with their data under `data/neoforge` and `data/mistinn/neoforge`.

## Checking mixins

NeoForge patches the game, and now and then a mixin of the Fabric version no longer fits. When Minecraft or NeoForge is upgraded, run first:

```
python scripts/check_mixin_targets.py <vanilla jar> <NeoForge patched jar>
```

It lists every method a mixin names and every field it shadows that differ between the two. Not everything listed breaks (an added overload is often harmless), and not everything that breaks is listed (a changed method body moves what an `@At` finds), but it is the first place to look.

## Setting up

Java 25 and Python 3. On Windows, run Gradle through `build.ps1`: when the folder sits under a Chinese OneDrive path it maps the folder to a drive letter, and puts build output and the game's run folders outside it: under the `MISTINN_NEOFORGE_BUILD` environment variable if set (a roomier drive, say), under `~/.gradle/mistinn-neoforge` otherwise.

```
.\build.ps1 build
.\build.ps1 runServer
.\build.ps1 runClient -Psmoke
```

`runClient` takes:

- `-PquickPlay=<world>`: straight into a saved world.
- `-Psmoke`: a new free-roaming world made from the title screen, and in it, in turn: what the platform notes and hands NeoForge late (keys, the screen's pieces, renderers, models, tints, menu screens, messages, creature attributes) was handed over, after the mod set itself up; a beach carries the mod's features; a blow hurts the hunter's limbs; death leaves residue and what death keeps comes back with the hunter; the world saved, left and opened again still holds what was saved, without asking about a backup. All passing, it logs `smoke: ok` and closes the game; otherwise `smoke: FAILED` with every check that failed. A first start asks about accessibility and the content warning waits for a click: write `onboardAccessibility:false` to `options.txt` and `warned_version=<version>` to `config/mistinn-client.properties` in the run folder first.
- `-PtraceScreens`: every screen the game opens is logged, for runs nobody watches.
- `-PcrossServer=host:port`: a cross-loader join. With its window hidden and its sound off, the client goes from the title screen to a server of another build already running there (a Gilded dedicated server, say) and checks in turn: the mod's data came across; a mark it sends comes back from the server; after dying and coming back, and after walking into the Nether, the data comes again. All passing logs `cross: ok` and closes the game; otherwise `cross: FAILED` with the reason (the server's own if it turned the hunter away). The test account must be an operator on that server (`ops.json`). The other way round runs on the Gilded side: `runClientGameTest -PonlyTest=MistinnCrossLoaderTest -PcrossServer=host:port`.
- `-Psodium`: Sodium 0.9.3 joins the run, to see the mod drawn by it. Goes with `-Psmoke`.
- `-Piris=<version>`: Iris as well (its Modrinth version, such as `1.11.7+26.3-neoforge`), with a shader pack in the run folder's `shaderpacks` chosen in `config/iris.properties`; `-Psmoke` then also checks Iris holds the mod's blocks as the vanilla ones they are like. For now 26.3's Iris 1.11.7 takes only Sodium 0.9.2, which does not start on NeoForge 26.3.0.118, so this waits for a newer Iris.

## Testing

The full game test suite runs in the Fabric repository. The mod behaves the same on both, so here only the NeoForge layer is checked:

- **Build**: the sync is in step with the Fabric side, code style, compiling.
- **Boot**: a dedicated server comes up with the mod; the client, on a machine with no screen, runs `-Psmoke` above and logs `smoke: ok`. Most client mixins only apply once in a world, so it has to get there. A job beside it plays the same stretch with `-Psodium` ("Client boot with Sodium"): a Sodium or NeoForge release that no longer fits the mod turns it red; it is not required to merge.

After changing the platform layer or the bridges, boot both the server and the client locally at least once.

## Releasing

Pushing a `vX.Y.Z` tag builds and publishes `mistinn-neoforge-X.Y.Z.jar`. The tag must match the version in `gradle.properties` (the Fabric side's), and only a build that also boots is published. Before tagging, make sure the sync has brought over the same version of the Fabric side.

## Licence

Contributed code is licensed [AGPL-3.0-only](../LICENSE), as in the Fabric version.
