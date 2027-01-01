import { useEffect, useMemo, useState } from "react";
import { unzipSync } from "fflate";
import { payload } from "./payload";
import Simulator from "./Simulator";
import icon from "./assets/icon.png";
import { BLOCKS, EXTRAS, FEED } from "./data";

type Files = { video: Uint8Array | null; jar: Uint8Array | null; zip: Uint8Array | null };

function decode(url: string) {
  const bin = atob(url.slice(url.indexOf(",") + 1));
  const out = new Uint8Array(bin.length);
  for (let i = 0; i < bin.length; i++) out[i] = bin.charCodeAt(i);
  return out;
}

function loadFiles(): Files {
  if (!payload.zip) {
    return { zip: null, video: payload.video ? decode(payload.video) : null, jar: payload.jar ? decode(payload.jar) : null };
  }
  const zip = decode(payload.zip);
  const inner = unzipSync(zip, { filter: (f) => f.name.endsWith(".jar") || f.name.endsWith(".mp4") });
  const find = (ext: string) => Object.entries(inner).find(([n]) => n.endsWith(ext))?.[1] ?? null;
  return { zip, video: find(".mp4"), jar: find(".jar") };
}

const JAR_NAME = "LuckyBlock-1.0.0-v160.5.jar";
const ZIP_NAME = "LuckyBlock-Mindustry-v160.5-full.zip";

function save(data: Uint8Array, name: string, type: string) {
  const url = URL.createObjectURL(new Blob([data as Uint8Array<ArrayBuffer>], { type }));
  const a = document.createElement("a");
  a.href = url;
  a.download = name;
  document.body.appendChild(a);
  a.click();
  a.remove();
  setTimeout(() => URL.revokeObjectURL(url), 60_000);
}

const size = (d: Uint8Array | null) => (!d ? "" : d.length > 1e6 ? `${(d.length / 1048576).toFixed(1)} MB` : `${Math.round(d.length / 1024)} KB`);

function Title({ tag, children }: { tag: string; children: string }) {
  return (
    <div className="mb-8">
      <div className="text-xs font-bold tracking-[0.3em] text-amber-400">{tag}</div>
      <h2 className="mt-2 text-2xl font-black text-white sm:text-3xl">{children}</h2>
    </div>
  );
}

export default function App() {
  const [files, setFiles] = useState<Files | null>(null);
  const [error, setError] = useState("");

  useEffect(() => {
    // 先让页面渲染出来，再解码内嵌数据
    const t = setTimeout(() => {
      try {
        setFiles(loadFiles());
      } catch (e) {
        setError(String(e));
      }
    }, 50);
    return () => clearTimeout(t);
  }, []);

  const videoUrl = useMemo(
    () => (files?.video ? URL.createObjectURL(new Blob([files.video as Uint8Array<ArrayBuffer>], { type: "video/mp4" })) : ""),
    [files],
  );

  const buttons = (
    <div className="flex flex-wrap gap-3">
      {payload.zip && (
        <button
          disabled={!files?.zip}
          onClick={() => save(files!.zip!, ZIP_NAME, "application/zip")}
          className="cut bg-amber-400 px-6 py-3 font-black text-zinc-950 transition hover:bg-amber-300 disabled:opacity-50"
        >
          ⬇ 下载完整压缩包 <span className="text-xs font-semibold">{size(files?.zip ?? null)}</span>
        </button>
      )}
      <button
        disabled={!files?.jar}
        onClick={() => save(files!.jar!, JAR_NAME, "application/java-archive")}
        className="cut border border-amber-400/60 bg-zinc-900 px-6 py-3 font-bold text-amber-300 transition hover:bg-zinc-800 disabled:opacity-50"
      >
        ⬇ 只下载模组 JAR <span className="text-xs font-normal">{size(files?.jar ?? null)}</span>
      </button>
    </div>
  );

  return (
    <div className="min-h-screen bg-zinc-950 text-zinc-300">
      <header className="sticky top-0 z-20 border-b border-zinc-800 bg-zinc-950/90 backdrop-blur">
        <nav className="mx-auto flex max-w-6xl items-center gap-5 px-4 py-3 text-sm">
          <img src={icon} alt="" className="pixel h-8 w-8" />
          <span className="font-black text-white">幸运方块</span>
          <div className="ml-auto flex gap-4 text-zinc-400 sm:gap-6">
            {[["video", "演示"], ["blocks", "方块"], ["try", "试手气"], ["install", "安装"], ["download", "下载"]].map(([id, n]) => (
              <button key={id} onClick={() => document.getElementById(id)?.scrollIntoView({ behavior: "smooth" })} className="hover:text-amber-300">
                {n}
              </button>
            ))}
          </div>
        </nav>
      </header>

      <main className="mx-auto max-w-6xl px-4">
        <section className="grid items-center gap-10 py-14 lg:grid-cols-[1fr_auto]">
          <div>
            <p className="text-sm font-bold text-amber-400">像素工厂 Mindustry v160.5 · Java 模组 · 全中文</p>
            <h1 className="mt-3 text-4xl font-black leading-tight text-white sm:text-6xl">
              砸开方块，
              <br />
              赌一把工厂的命运
            </h1>
            <p className="mt-5 max-w-xl leading-8 text-zinc-400">
              把 Minecraft 经典模组 Lucky Block 的玩法搬进像素工厂：8 种幸运方块、幸运抽奖机、剑 / 弓 / 药水三座炮塔，100 多种随机结果。同一个 JAR 支持电脑端和安卓端。
            </p>
            <div className="mt-8">{buttons}</div>
            {!files && !error && <p className="mt-3 text-sm text-zinc-500">正在解包内嵌文件…</p>}
            {error && <p className="mt-3 text-sm text-red-400">内嵌文件读取失败：{error}</p>}
          </div>
          <img src={icon} alt="幸运方块" className="pixel float mx-auto hidden h-56 w-56 lg:block" />
        </section>

        <section id="video" className="scroll-mt-20 py-10">
          <Title tag="GAMEPLAY">模组介绍视频</Title>
          <div className="aspect-video overflow-hidden border-2 border-zinc-700 bg-black">
            {videoUrl ? (
              <video src={videoUrl} controls playsInline preload="auto" className="h-full w-full" />
            ) : (
              <div className="grid h-full place-items-center text-zinc-500">视频载入中…</div>
            )}
          </div>
          <p className="mt-3 text-sm text-zinc-500">
            95 秒实机画面，由 Mindustry v160.5 桌面客户端加载本模组后逐帧录制。为了演示，掉落结果由录制脚本指定；背景音乐是另行合成的原创 8-bit 曲。
          </p>
        </section>

        <section id="blocks" className="scroll-mt-20 py-10">
          <Title tag="BLOCKS">8 种幸运方块</Title>
          <div className="grid gap-px bg-zinc-800 sm:grid-cols-2 lg:grid-cols-4">
            {BLOCKS.map((b) => (
              <div key={b.id} className="bg-zinc-900 p-5">
                <img src={b.img} alt={b.name} className="pixel h-16 w-16" />
                <h3 className="mt-4 font-bold text-white">{b.name}</h3>
                <p className="mt-1 text-xs text-amber-400">{b.size} · {b.cost}</p>
                <p className="mt-2 text-sm leading-6 text-zinc-400">{b.desc}</p>
              </div>
            ))}
          </div>
          <div className="mt-10 grid gap-6 sm:grid-cols-2 lg:grid-cols-4">
            {EXTRAS.map((b) => (
              <div key={b.name} className="border-l-2 border-amber-400/60 pl-4">
                <img src={b.img} alt={b.name} className="pixel h-14 w-14" />
                <h3 className="mt-3 font-bold text-white">{b.name}</h3>
                <p className="mt-1 text-xs text-amber-400">{b.tag}</p>
                <p className="mt-2 text-sm leading-6 text-zinc-400">{b.desc}</p>
              </div>
            ))}
          </div>
        </section>

        <section id="try" className="scroll-mt-20 py-10">
          <Title tag="SIMULATOR">网页试手气</Title>
          <Simulator />
        </section>

        <section className="py-10">
          <Title tag="FACTORY">专为像素工厂做的适配</Title>
          <div className="grid gap-8 lg:grid-cols-2">
            <ul className="space-y-4 leading-7">
              {[
                ["点击砸开", "电脑单击、手机轻触后按“砸开！”。方块被敌人打爆同样触发。用拆除工具拆掉只返还材料。"],
                ["传送带喂幸运值", "原版靠合成台改幸运值，这里直接用传送带或单位把材料送进方块。"],
                ["波次空投", "代替原版的自然生成：默认每 5 波在核心附近落下一个野生方块，可在设置中关闭。"],
                ["工业化掉落", "矿脉、核心库存、电网、超频、天气、炮塔弹药与单位上限都参与随机结果。"],
                ["联机支持", "掉落由房主 / 服务器结算并同步。联机双方都需安装模组（尚未做过多人实机测试）。"],
              ].map(([t, d]) => (
                <li key={t}>
                  <b className="text-white">{t}</b>
                  <span className="block text-sm text-zinc-400">{d}</span>
                </li>
              ))}
            </ul>
            <div className="bg-zinc-900 p-5">
              <h3 className="font-bold text-white">每个材料改变的幸运值</h3>
              <div className="mt-3 grid grid-cols-2 gap-x-6 text-sm sm:grid-cols-3">
                {FEED.map(([n, v]) => (
                  <div key={n} className="flex justify-between border-b border-zinc-800 py-2">
                    <span>{n}</span>
                    <b className={Number(v) > 0 ? "text-emerald-400" : "text-red-400"}>{Number(v) > 0 ? "+" : ""}{v}</b>
                  </div>
                ))}
              </div>
            </div>
          </div>
        </section>

        <section id="install" className="scroll-mt-20 py-10">
          <Title tag="INSTALL">安装方法</Title>
          <div className="grid gap-6 md:grid-cols-3">
            {[
              ["电脑端", "主菜单 → 模组 → 导入模组 → 导入文件，选择 JAR 后重启游戏。"],
              ["安卓手机", "先把 JAR 下载到手机，再按同样步骤在游戏内导入。无需单独的手机版文件。"],
              ["iPhone / iPad", "无法使用。iOS 版像素工厂不支持任何 Java 模组。"],
            ].map(([t, d]) => (
              <div key={t} className="border border-zinc-800 p-5">
                <h3 className="font-bold text-white">{t}</h3>
                <p className="mt-2 text-sm leading-6 text-zinc-400">{d}</p>
              </div>
            ))}
          </div>
          <p className="mt-4 text-sm text-zinc-500">
            已在官方 v160.5 无头服务器与桌面客户端上加载测试。JAR 内含安卓所需的 classes.dex，但尚未在安卓真机上实测。
          </p>
        </section>

        <section id="download" className="scroll-mt-20 py-10">
          <Title tag="DOWNLOAD">下载</Title>
          {buttons}
          {payload.zip && (
            <pre className="mt-6 overflow-x-auto border border-zinc-800 bg-zinc-900 p-5 text-sm leading-7 text-zinc-400">
{`幸运方块-Mindustry-v160.5/
├─ ${JAR_NAME}      模组本体（电脑 + 安卓）
├─ 演示视频.mp4
├─ 演示页面_离线版.html              自包含网页，双击打开
├─ 使用说明.txt
└─ 源代码/
   ├─ 模组/                          Java、语言包、贴图、构建与测试脚本
   └─ 网站/                          本网页源码`}
            </pre>
          )}
          <p className="mt-3 text-sm text-zinc-500">文件都内嵌在这个网页里，下载不依赖外部服务器。如果点击没反应，请把网页在独立的浏览器标签页中打开后再试。</p>
        </section>
      </main>

      <footer className="border-t border-zinc-800 px-4 py-8 text-center text-xs leading-6 text-zinc-500">
        非官方爱好者移植。原版 Lucky Block © Alex Socha，保留所有权利；Mindustry © Anuken。
        <br />
        本项目代码与贴图为重新制作，未使用原版资源。公开发布前请先征得原作者同意。
      </footer>
    </div>
  );
}
