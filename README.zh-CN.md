<div align="center">

<img src="docs/images/banner.png" alt="幸运方块 · 像素工厂移植版" width="100%" />

# 幸运方块 · Lucky Block

**砸开方块，赌一把工厂的命运。**

把 Minecraft 经典模组 **Lucky Block**（原版 © Alex Socha）的玩法移植到
[Mindustry（像素工厂）](https://mindustrygame.github.io/) v160.5：**8 种幸运方块**、**幸运抽奖机**，
以及**幸运剑 / 弓 / 药水**三座炮塔，共 **107 种随机结果**。同一个 JAR 支持**电脑与安卓**。

[![Release](https://img.shields.io/badge/release-v1.0.0-2ea44f)](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0)
[![Game](https://img.shields.io/badge/Mindustry-v160.5-4a7dff)](https://github.com/Anuken/Mindustry/releases)
[![Platform](https://img.shields.io/badge/%E7%94%B5%E8%84%91%20%2B%20%E5%AE%89%E5%8D%93-ff9f1a)](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0)
[![Docs](https://img.shields.io/badge/docs-EN%20%7C%20%E7%AE%80%E4%B8%AD-blue)](README.md)

[English](README.md) | **简体中文**

> **下载：** 可安装的 JAR 只在 **[Releases 发布页](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0)** ——
> 本仓库只包含源代码、文档、截图和演示视频。

</div>

---

## 🎬 演示

▶️ **[观看演示视频（1:35）](docs/LuckyBlock-demo.mp4)** —— v160.5 桌面客户端实机录制。

---

## ✨ 功能

- **8 种幸运方块** —— 经典、矿脉、军火、电力、天象、工厂、混沌、埃里克尔。
- **107 种随机结果** —— 资源、矿脉、单位增援、炮阵、电力激增、天气、地貌改造、敌方首领、核弹烟花……
- **幸运值系统** —— 用传送带把材料送进方块，幸运值在 **-100 ~ +100** 之间变化，稀有度权重沿用原版的指数曲线。
- **幸运抽奖机** —— 自动化开奖：消耗电力、铜、铅、硅，每 **20 秒**抽一次。
- **3 座幸运炮塔** —— 穿透飞刃、三连箭、药水抛射，命中时都可能触发随机效果。
- **波次空投** —— 每 5 波在核心附近空投一个野生幸运方块（可在设置中调整或关闭）。
- **联机支持** —— 抽奖由房主 / 服务器结算并同步给客户端。
- **电脑 + 安卓通用** —— 一个 JAR 同时包含 `.class` 字节码与 `classes.dex`。
- **原创素材** —— 贴图全部重新绘制，配乐为另行合成的 8-bit 原创曲，未使用任何 Minecraft 素材。

---

## 🧱 8 种幸运方块

![幸运方块一览](docs/images/blocks-showcase.png)

| 方块 | 尺寸 | 造价 | 可能开出 | 也可能遭遇 |
| --- | --- | --- | --- | --- |
| 幸运方块 | 1×1 | 铜40 铅25 | 资源、单位、陷阱、许愿井、天降重物 | 什么都没有……或爬爬惊喜 |
| 矿脉幸运方块 | 1×1 | 铜60 石墨30 | 矿脉、钻头、核心补给 | 小偷、地面沙化 |
| 军火幸运方块 | 2×2 | 铜100 石墨60 硅40 | 友军机甲、带弹药炮阵、超频 | 敌军突袭、首领·灾星 |
| 电力幸运方块 | 1×1 | 铅60 硅30 | 满电、发电套装、大型电池 | 全网停电、雷暴 |
| 天象幸运方块 | 1×1 | 铅40 钢化玻璃20 | 甘霖、圣光治愈、冻结敌人 | 熔岩裂隙、山火 |
| 工厂幸运方块 | 2×2 | 铜80 铅60 钛30 | 生产线、修理机甲队 | 锅炉爆炸、机器人叛变 |
| 混沌幸运方块 | 3×3 | 钛200 硅200 钍120 | 神话舰队、清屏天罚 | 核弹烟花、陨石雨 |
| 埃里克尔幸运方块 | 2×2 | 铍60 石墨40 | 铍/钨、埃里克尔单位 | 敌方蛛形突袭、地壳震荡 |

## ⚙️ 自动化与防御

![额外内容一览](docs/images/extras-showcase.png)

- **幸运抽奖机** —— 每 20 秒自动开奖一次，结果出现在机器上方。
- **幸运剑塔** —— 穿透飞刃，命中可能爆炸、放电、冰冻、掉落资源或暴击。
- **幸运弓塔** —— 远程三连箭，每支箭都有机会触发随机效果。
- **幸运药水塔** —— 抛射药水瓶，给范围内敌人泼洒随机负面状态。

---

## 📸 实机画面

| | |
| :---: | :---: |
| ![实机画面](docs/images/gameplay-1.jpg) | ![实机画面](docs/images/gameplay-2.jpg) |

| | |
| :---: | :---: |
| ![实机画面](docs/images/gameplay-3.jpg) | ![实机画面](docs/images/gameplay-4.jpg) |

---

## ⬇️ 下载与安装

1. 从 [Releases 发布页](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0) 下载 **`LuckyBlock-1.0.0-v160.5.jar`**。
2. 游戏内：**模组 → 导入模组 → 导入文件** → 选择 JAR → 重启游戏。
   *（也可把 JAR 放进数据目录的 `mods/` 文件夹。）*
3. 在建造菜单的**「效果」**分类里放置幸运方块。
4. **安卓**步骤相同。iOS 版游戏不支持 Java 模组，无法使用。

- 已在 Mindustry **v160.5** 上构建并实测（模组声明 `minGameVersion: 160`）。
- 内容型模组 —— 会增加建筑，**所有客户端和服务器都需要安装**。

## 🎮 玩法

1. **砸开它** —— 电脑单击 / 手机轻触方块，然后确认**「砸开！」**。被敌人打爆同样触发。
   *注意：用拆除工具拆掉只返还材料，不会触发掉落。*
2. **喂幸运值** —— 用传送带把材料送进方块，改变它的幸运值。
3. **等空投** —— 每 5 波在核心附近空投一个野生幸运方块。

### 每种材料改变的幸运值

| 材料 | 变化 | 材料 | 变化 |
| --- | --- | --- | --- |
| 巨浪合金 | **+20** | 爆炸混合物 | **-15** |
| 相织布 | +15 | 孢子荚 | -10 |
| 碳化物 | +15 | 硫化物 | -8 |
| 塑钢 | +10 | 废料 | -4 |
| 氧化物 | +10 | 钛 | +3 |
| 钍 | +5 | 硅 | +2 |
| 钨 | +4 | | |

---

## 🛠️ 从源码构建

**模组本体** —— 需要 **JDK 17+**、Python 3 + Pillow、`Mindustry.jar`（v160.5）、`r8.jar` 与任一 `android.jar`：

```bash
MINDUSTRY_JAR=/path/Mindustry.jar R8_JAR=/path/r8.jar ANDROID_JAR=/path/android.jar ./build.sh
# -> build/LuckyBlock-1.0.0-v160.5.jar
```

`build.sh` 会先用 `tools/gen.py` 重新生成贴图，编译 Java 8 字节码，用 D8 转成 `classes.dex`，
再把两者与资源、`mod.hjson`、`icon.png` 合并为一个 JAR。`tools/music.py` 负责合成 8-bit 配乐；
`tools/test/` 内有演示录制脚本与无头自检。

**网页与试手气模拟器**（`web/`，Vite + React + Tailwind）：

```bash
cd web && npm install && npm run build     # -> dist/（单文件网页，使用 vite-plugin-singlefile）
```

`web/src/Simulator.tsx` 在浏览器里跑同一套掉落池（`web/src/drops.json`），不启动游戏也能试手气。
`web/src/payload.ts` 是占位版，打包发布时由脚本注入内嵌的 JAR / MP4 / ZIP。

## 📁 项目结构

```
src/luckyblock/    Java 源码（入口、幸运方块、掉落、内容注册、抽奖机、同步）
assets/sprites/    原创方块贴图
assets/bundles/    游戏内文本（中文，默认 + zh_CN + zh_TW）
tools/             贴图/音乐生成器、打包脚本、演示录制与无头自检
web/               介绍网页与试手气模拟器的 Vite + React 源码
docs/              演示视频 + README 配图
build.sh           电脑 + 安卓通用 JAR 构建脚本
```

> 编译好的 JAR **永远不会**提交到本仓库 —— 只作为二进制资产发布在
> [Releases 发布页](https://github.com/sayed1145/luckyblock-mindustry/releases/tag/v1.0.0)。

## 🆚 适配说明

- 原版靠合成台改幸运值，这里直接用传送带把材料送进方块。
- 代替原版的自然生成：野生方块改为**波次空投**，落在核心附近。
- 掉落结果围绕像素工厂的工业体系重做：矿脉、核心库存、电网、超频、天气、炮塔弹药与单位上限都参与随机。
- **未在 upstream 公开发布**：本作是爱好者移植，原版 Lucky Block 保留所有权利，公开发布前请先征得原作者同意。

## 🧪 测试情况

- 已在官方 v160.5 **无头服务器**与桌面客户端加载验证。
- JAR 内含 `classes.dex`，但**尚未在安卓真机上实测**。
- **未做多人实机测试** —— 抽奖设计为由房主侧结算并同步，但该路径尚未验证。

## 📜 版权与许可

⚠️ **本项目未附带任何许可文件。** 原版 **Lucky Block** © Alex Socha，**保留所有权利**。
本作为**非官方爱好者移植**：代码、贴图与音乐均为重新编写 / 绘制，未包含原版任何 Minecraft 素材。
**如需公开发布，请先征得原作者同意。** 像素工厂 © Anuken。

---

<div align="center">

为 Mindustry 社区而作 · [English README](README.md)

</div>
