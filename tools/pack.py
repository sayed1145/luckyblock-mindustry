#!/usr/bin/env python3
"""打包网站：离线版 HTML -> 完整 zip -> 内嵌 zip 的最终 dist/index.html。

在网站工程根目录运行：  python3 mod/tools/pack.py 演示视频.mp4
"""
import base64, hashlib, io, json, os, re, shutil, subprocess, sys, zipfile

ROOT = os.path.abspath(os.path.join(os.path.dirname(__file__), "..", ".."))
os.chdir(ROOT)
JAR = "mod/build/LuckyBlock-1.0.0-v160.5.jar"
ASSETS = "src/assets"
os.makedirs(ASSETS, exist_ok=True)

# 1. 从 Java 源码提取掉落表，供网页“试手气”模拟器使用
java = open("mod/src/luckyblock/Drops.java", encoding="utf-8").read()
pools, pool = {}, None
for line in java.splitlines():
    m = re.search(r'String p = "(\w+)";', line)
    if m:
        pool = m.group(1)
        pools[pool] = []
    m = re.search(r'add\(p, "(.+?)", (-?\d), (?:([\d.]+)f, )?c ->', line)
    if m:
        pools[pool].append([m.group(1), int(m.group(2)), float(m.group(3) or 1)])
json.dump(pools, open("src/drops.json", "w", encoding="utf-8"), ensure_ascii=False)
print("drops:", sum(map(len, pools.values())))

if len(sys.argv) > 1:
    shutil.copy(sys.argv[1], f"{ASSETS}/demo.mp4")
shutil.copy(JAR, f"{ASSETS}/mod.jar")

def payload(full):
    if full:
        head = 'import zip from "./assets/pack.zip?url&inline";\n'
        body = "{ zip, video: null, jar: null }"
    else:
        head = ('import video from "./assets/demo.mp4?url&inline";\n'
                'import jar from "./assets/mod.jar?url&inline";\n')
        body = "{ zip: null, video, jar }"
    open("src/payload.ts", "w").write(
        "// 本文件由 mod/tools/pack.py 生成\n" + head +
        "export const payload: { zip: string | null; video: string | null; jar: string | null } = " + body + ";\n")

def build():
    subprocess.run(["npm", "run", "build"], check=True, stdout=subprocess.DEVNULL)

# 2. 离线版（内嵌视频与 jar）
payload(False)
build()
offline = open("dist/index.html", "rb").read()

# 3. 组装 zip
README = """幸运方块 Lucky Block · 像素工厂 (Mindustry) v160.5 移植版
==========================================================

【安装】电脑 / 安卓通用，同一个 jar
  游戏主菜单 → 模组 → 导入模组 → 导入文件 → 选择 LuckyBlock-1.0.0-v160.5.jar → 重启游戏
  （也可以直接把 jar 放进游戏数据目录的 mods 文件夹）
  注意：iOS 版像素工厂不支持任何 Java 模组，本模组无法在 iPhone / iPad 上使用。

【玩法】
  1. 建造菜单“效果”分类里放置幸运方块。
  2. 单击（手机轻触）方块 → “砸开！”；方块被打爆也会触发。
     注意：用拆除工具拆掉只返还材料，不触发掉落。
  3. 用传送带送入材料改变幸运值（-100 ~ +100）。
  4. 每 5 波在核心附近空投一个野生幸运方块（设置 → 幸运方块 中可关闭或调整）。

【目录】
  LuckyBlock-1.0.0-v160.5.jar   模组本体
  演示视频.mp4                   游戏内实机录制
  演示页面_离线版.html           自包含网页，双击即可打开
  源代码/模组                    Java 源码、语言包、贴图、生成与构建脚本、测试
  源代码/网站                    React + Vite + Tailwind 网页源码

【从源码构建模组】
  需要 JDK 17、Python3 + Pillow、r8.jar、android.jar、Mindustry v160.5 jar：
  MINDUSTRY_JAR=... R8_JAR=... ANDROID_JAR=... bash build.sh
  网页源码中的 payload.ts 是占位版（不含内嵌文件）。

【版权说明】
  这是非官方爱好者移植。原版 Lucky Block © Alex Socha，保留所有权利。
  本项目的代码、贴图、音乐均为重新编写/绘制，未包含原版任何资源文件。
  如需公开发布，请先征得原作者同意。像素工厂 © Anuken。
"""
top = "幸运方块-Mindustry-v160.5/"
buf = io.BytesIO()
with zipfile.ZipFile(buf, "w") as z:
    def put(name, data, store=False):
        z.writestr(zipfile.ZipInfo(top + name, (2027, 1, 1, 0, 0, 0)), data,
                   compress_type=zipfile.ZIP_STORED if store else zipfile.ZIP_DEFLATED)
    def tree(src, dst, skip=()):
        for d, dirs, files in os.walk(src):
            dirs[:] = sorted(x for x in dirs if x not in ("build", "__pycache__"))
            for f in sorted(files):
                p = os.path.join(d, f)
                rel = os.path.relpath(p, src).replace(os.sep, "/")
                if rel not in skip:
                    put(dst + rel, open(p, "rb").read())
    put("使用说明.txt", "\ufeff" + README)
    put("LuckyBlock-1.0.0-v160.5.jar", open(JAR, "rb").read(), True)
    put("演示视频.mp4", open(f"{ASSETS}/demo.mp4", "rb").read(), True)
    put("演示页面_离线版.html", offline)
    tree("mod", "源代码/模组/")
    # 网站源码（不含生成的大体积二进制）
    tree("src", "源代码/网站/src/", skip=("assets/demo.mp4", "assets/mod.jar", "assets/pack.zip", "payload.ts"))
    for f in ("index.html", "package.json", "package-lock.json", "tsconfig.json", "vite.config.ts"):
        put("源代码/网站/" + f, open(f, "rb").read())
    # 占位 payload：让解压出的网站源码可直接 npm install && npm run build
    put("源代码/网站/src/payload.ts",
        "export const payload: { zip: string | null; video: string | null; jar: string | null } = "
        "{ zip: null, video: null, jar: null };\n")

data = buf.getvalue()
assert zipfile.ZipFile(io.BytesIO(data)).testzip() is None
open(f"{ASSETS}/pack.zip", "wb").write(data)

# 4. 最终页面（内嵌 zip）
payload(True)
build()
final = open("dist/index.html", "rb").read()
assert base64.b64encode(data) in final
print("zip", len(data), "sha256", hashlib.sha256(data).hexdigest())
print("dist/index.html", len(final))
