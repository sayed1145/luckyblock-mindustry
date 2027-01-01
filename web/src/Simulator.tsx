import { useState } from "react";
import drops from "./drops.json";
import { BLOCKS } from "./data";

type Drop = [name: string, luck: number, weight: number];

/** 与模组 Drops.choose 相同的权重算法 */
function choose(list: Drop[], luck: number): Drop {
  const low = Math.min(0, ...list.map((d) => d[1]));
  const high = Math.max(0, ...list.map((d) => d[1])) - low + 1;
  const inc = 1 / (1 - (Math.abs(luck) * 0.77) / 100);
  const weights = list.map((d) => {
    const level = d[1] - low + 1;
    return d[2] * Math.pow(inc, luck >= 0 ? level : high + 1 - level);
  });
  let r = Math.random() * weights.reduce((a, b) => a + b, 0);
  return list.find((_, i) => (r -= weights[i]) < 0) ?? list[list.length - 1];
}

const RANK: Record<string, [string, string]> = {
  "2": ["★★ 大吉", "text-amber-300"],
  "1": ["★ 好运", "text-emerald-400"],
  "0": ["普通", "text-zinc-100"],
  "-1": ["✖ 倒霉", "text-orange-400"],
  "-2": ["✖✖ 大凶", "text-red-400"],
};

export default function Simulator() {
  const [pool, setPool] = useState("general");
  const [luck, setLuck] = useState(0);
  const [result, setResult] = useState<Drop | null>(null);
  const [shaking, setShaking] = useState(false);
  const [history, setHistory] = useState<Drop[]>([]);
  const block = BLOCKS.find((b) => b.id === pool)!;
  const list = (drops as unknown as Record<string, Drop[]>)[pool];

  function open() {
    if (shaking) return;
    setShaking(true);
    setResult(null);
    setTimeout(() => {
      const d = choose(list, luck);
      setResult(d);
      setHistory((h) => [d, ...h].slice(0, 8));
      setShaking(false);
    }, 750);
  }

  return (
    <div className="border border-zinc-800 bg-zinc-900 p-5 sm:p-8">
      <div className="flex flex-wrap gap-2">
        {BLOCKS.map((b) => (
          <button
            key={b.id}
            disabled={shaking}
            onClick={() => { setPool(b.id); setResult(null); }}
            className={`flex items-center gap-2 border px-3 py-2 text-sm ${pool === b.id ? "border-amber-400 bg-amber-400/10 text-white" : "border-zinc-700 text-zinc-400 hover:border-zinc-500"}`}
          >
            <img src={b.img} alt="" className="pixel h-5 w-5" />
            {b.name.replace("幸运方块", "") || "经典"}
          </button>
        ))}
      </div>
      <div className="mt-8 flex flex-col items-center text-center">
        <button onClick={open} aria-label="砸开" className={`transition active:scale-90 ${shaking ? "shake" : "hover:scale-105"}`}>
          <img src={block.img} alt={block.name} className="pixel h-32 w-32" />
        </button>
        <div className="mt-5 min-h-16" aria-live="polite">
          {result ? (
            <div className={RANK[result[1]][1]}>
              <div className="text-xs font-bold">{RANK[result[1]][0]}</div>
              <div className="text-2xl font-black">{result[0]}</div>
            </div>
          ) : (
            <div className="text-zinc-500">{shaking ? "……" : "点击方块砸开"}</div>
          )}
        </div>
        <label className="mt-4 w-full max-w-md text-sm">
          幸运值 <b className={luck > 0 ? "text-emerald-400" : luck < 0 ? "text-red-400" : "text-white"}>{luck > 0 ? "+" : ""}{luck}</b>
          <input type="range" min={-100} max={100} value={luck} onChange={(e) => setLuck(+e.target.value)} className="mt-2 w-full accent-amber-400" />
        </label>
        <p className="mt-2 text-xs text-zinc-500">本池共 {list.length} 种结果，名称与权重直接取自模组源码。</p>
        {history.length > 1 && (
          <div className="mt-4 flex flex-wrap justify-center gap-2 text-xs">
            {history.slice(1).map((h, i) => (
              <span key={i} className={`border border-zinc-800 px-2 py-1 ${RANK[h[1]][1]}`}>{h[0]}</span>
            ))}
          </div>
        )}
      </div>
    </div>
  );
}
