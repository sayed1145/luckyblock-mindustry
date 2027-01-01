<div align="center">

<img src="docs/images/banner.png" alt="Lucky Block for Mindustry" width="100%" />

# Lucky Block · 幸运方块

**Smash the block. Bet your factory's fate.**

An unofficial Mindustry port of the Minecraft mod **Lucky Block** (original © Alex Socha).
**8 lucky blocks**, a **Lucky Machine**, and **Lucky Sword / Bow / Potion** turrets — **107 random
outcomes** in total. One universal JAR for **desktop and Android**.

[![Release](https://img.shields.io/badge/release-v1.0.0-2ea44f)](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0)
[![Game](https://img.shields.io/badge/Mindustry-v160.5-4a7dff)](https://github.com/Anuken/Mindustry/releases)
[![Platform](https://img.shields.io/badge/Desktop%20%2B%20Android-ff9f1a)](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0)
[![Docs](https://img.shields.io/badge/docs-EN%20%7C%20%E7%AE%80%E4%B8%AD-blue)](README.zh-CN.md)

**English** | [简体中文](README.zh-CN.md)

> **Download:** the installable JAR lives in **[Releases](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0)** —
> this repository contains source code, docs, screenshots and the demo video only.

</div>

---

## 🎬 Demo

▶️ **[Watch the demo video (1:35)](docs/LuckyBlock-demo.mp4)** — recorded on the v160.5 desktop client.

---

## ✨ Features

- **8 lucky blocks** — classic, ore, war, power, weather, factory, chaos and Erekir.
- **107 random outcomes** — resources, ore veins, unit reinforcements, turrets, power surges, weather, terrain changes, enemy bosses, nuclear fireworks and more.
- **Luck system** — feed items into a block with a conveyor belt to shift its luck value from **-100 to +100**; rarity weights follow the original's exponential curve.
- **Lucky Machine** — automated opening: consumes power, copper, lead and silicon, then rolls a result every **20 seconds**.
- **3 lucky turrets** — piercing blade, triple arrow and potion lobber, each able to trigger random effects on hit.
- **Wave airdrops** — a wild lucky block drops near your core every 5 waves (configurable / disableable).
- **Multiplayer-ready** — rolls are resolved host/server-side and synced to clients.
- **Desktop + Android** — one JAR ships both `.class` bytecode and `classes.dex`.
- **Original art & music** — all sprites are redrawn and the soundtrack is a new 8-bit composition; no Minecraft assets are used.

---

## 🧱 The 8 Lucky Blocks

![Lucky blocks showcase](docs/images/blocks-showcase.png)

| Block | Size | Cost | Can give | Can bite back |
| --- | --- | --- | --- | --- |
| Lucky Block 幸运方块 | 1×1 | copper 40, lead 25 | resources, units, traps, wishing well, skyfall | nothing… or a crawler surprise |
| Ore Lucky Block 矿脉幸运方块 | 1×1 | copper 60, graphite 30 | ore veins, drills, core resupply | thief, sandification |
| War Lucky Block 军火幸运方块 | 2×2 | copper 100, graphite 60, silicon 40 | allied mechs, armed turret rings, overdrive | enemy raid, boss · 灾星 |
| Power Lucky Block 电力幸运方块 | 1×1 | lead 60, silicon 30 | full charge, power suite, batteries | blackout, thunderstorm |
| Weather Lucky Block 天象幸运方块 | 1×1 | lead 40, reinforced glass 20 | rain, healing light, freezing enemies | magma fissure, wildfire |
| Factory Lucky Block 工厂幸运方块 | 2×2 | copper 80, lead 60, titanium 30 | production lines, repair mechs | boiler explosion, robot revolt |
| Chaos Lucky Block 混沌幸运方块 | 3×3 | titanium 200, silicon 200, thorium 120 | mythic fleet, map-wide punishment | nuclear fireworks, meteor rain |
| Erekir Lucky Block 埃里克尔幸运方块 | 2×2 | beryllium 60, graphite 40 | beryllium/tungsten, Erekir units | arachnid raid, crust quake |

## ⚙️ Extras

![Extras showcase](docs/images/extras-showcase.png)

- **Lucky Machine 幸运抽奖机** — automated opening on a 20 s cycle; the result appears above the machine.
- **Lucky Sword 幸运剑塔** — piercing blades; hits may explode, zap, freeze, drop loot or crit.
- **Lucky Bow 幸运弓塔** — ranged triple shot, every arrow can trigger a random effect.
- **Lucky Potion 幸运药水塔** — lobs flasks that douse enemies in random negative statuses.

---

## 📸 In-game

| | |
| :---: | :---: |
| ![In-game footage](docs/images/gameplay-1.jpg) | ![In-game footage](docs/images/gameplay-2.jpg) |

| | |
| :---: | :---: |
| ![In-game footage](docs/images/gameplay-3.jpg) | ![In-game footage](docs/images/gameplay-4.jpg) |

---

## ⬇️ Download & Install

1. Grab **`LuckyBlock-1.0.0-v160.5.jar`** from [Releases](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0).
2. In-game: **Mods → Import Mod → Import File** → pick the JAR → restart.
   *(Or drop the JAR into the `mods/` folder of your data directory.)*
3. Place a lucky block from the **Effect** build category.
4. Same steps on **Android**. iOS does not support Java mods and cannot run it.

- Built and tested on Mindustry **v160.5** (the mod declares `minGameVersion: 160`).
- Content mod — it adds blocks, so **every client and the server** need it installed.

## 🎮 How to Play

1. **Smash it** — click (desktop) or tap (mobile) the block, then confirm **砸开！**. Having it destroyed by enemies triggers it too. *Deconstructing it with the deconstruct tool only refunds materials and does not trigger a drop.*
2. **Feed its luck** — belt items into the block to change its luck value.
3. **Wait for airdrops** — a wild block lands near your core every 5 waves.

### Luck values per item

| Item | Δ | Item | Δ |
| --- | --- | --- | --- |
| 巨浪合金 Surge alloy | **+20** | 爆炸混合物 Blast compound | **-15** |
| 相织布 Phase fabric | +15 | 孢子荚 Spore pod | -10 |
| 碳化物 Carbide | +15 | 硫化物 Sulfide | -8 |
| 塑钢 Plastanium | +10 | 废料 Scrap | -4 |
| 氧化物 Oxide | +10 | 钛 Titanium | +3 |
| 钍 Thorium | +5 | 硅 Silicon | +2 |
| 钨 Tungsten | +4 | | |

---

## 🛠️ Build From Source

**The mod** — requires **JDK 17+**, Python 3 + Pillow, `Mindustry.jar` (v160.5), `r8.jar` and any `android.jar`:

```bash
MINDUSTRY_JAR=/path/Mindustry.jar R8_JAR=/path/r8.jar ANDROID_JAR=/path/android.jar ./build.sh
# -> build/LuckyBlock-1.0.0-v160.5.jar
```

`build.sh` regenerates the sprites with `tools/gen.py`, compiles Java 8 bytecode, converts it to
`classes.dex` with D8, then merges both plus assets, `mod.hjson` and `icon.png` into one JAR.
`tools/music.py` synthesises the 8-bit soundtrack; `tools/test/` holds the demo recorder and a
headless self-test.

**The web page + drop simulator** (`web/`, Vite + React + Tailwind):

```bash
cd web && npm install && npm run build     # -> dist/  (single-file page via vite-plugin-singlefile)
```

`web/src/Simulator.tsx` runs the same drop pools (`web/src/drops.json`) in the browser, so you can
try your luck without launching the game. `web/src/payload.ts` is a placeholder — the release
script injects the embedded JAR/MP4/ZIP when packaging.

## 📁 Project Layout

```
src/luckyblock/    Java sources (entry, lucky block, drops, content, machine, sync)
assets/sprites/    original block sprites
assets/bundles/    in-game text (Chinese, default + zh-CN + zh_TW)
tools/             sprite/music generators, packager, demo recorder & headless test
web/               Vite + React source of the intro page and the drop simulator
docs/              demo video + README images
build.sh           desktop + Android universal JAR build
```

> The compiled JAR is **never** committed to this repository — it is published as a binary asset on
> [Releases](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0) only.

## 🆚 Notes & Adaptations

- The original changes luck through a crafting table; here you belt materials straight into the block.
- Instead of natural world generation, wild blocks arrive as **wave airdrops** near the core.
- Drops are reworked around Mindustry's industry: ore veins, core stock, power grid, overdrive, weather, turret ammo and unit caps all participate.
- **Not publicly redistributed upstream**: this is a fan port, and the original Lucky Block reserves all rights — ask the author before publishing.

## 🧪 Testing Scope

- Loaded and verified on the official v160.5 **headless server** and desktop client.
- The JAR ships `classes.dex`, but has **not been tested on a physical Android device**.
- **Multiplayer has not been play-tested** — rolls are designed to be resolved host-side and synced, but that path is unverified.

## 📜 Copyright & License

⚠️ **No license file ships with this project.** The original **Lucky Block** © Alex Socha,
**all rights reserved**. This is an **unofficial fan port**: all code, sprites and music are rewritten
and redrawn, and no original Minecraft assets are included. **Ask the original author for permission
before any public redistribution.** Mindustry © Anuken.

---

<div align="center">

Made with ❤️ for the Mindustry community · [简体中文说明](README.zh-CN.md)

</div>
