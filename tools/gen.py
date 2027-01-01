# 生成中文语言包与全部原创像素贴图
import os, math
from PIL import Image, ImageDraw
root = os.path.join(os.path.dirname(__file__), "..", "assets")

blocks = {
 "lucky-block": ("幸运方块", "经典黄色幸运方块。点击后选择“砸开”，或让它被打爆，就会触发一个随机结果。"),
 "resource-lucky-block": ("矿脉幸运方块", "开出矿脉、资源补给、液体地形……也可能遭遇小偷。"),
 "war-lucky-block": ("军火幸运方块", "开出友军、炮阵与超频，也可能招来敌军首领。"),
 "power-lucky-block": ("电力幸运方块", "满电、超频、发电套装，或者停电与雷暴。"),
 "weather-lucky-block": ("天象幸运方块", "呼风唤雨、改变地貌、给单位施加状态。"),
 "factory-lucky-block": ("工厂幸运方块", "白送生产线与工程单位，小心锅炉爆炸。"),
 "chaos-lucky-block": ("混沌幸运方块", "高风险高回报：神话舰队、清屏天罚、核弹烟花。"),
 "erekir-lucky-block": ("埃里克尔幸运方块", "为埃里克尔定制：铍、钨、碳化物与埃里克尔单位。"),
 "lucky-machine": ("幸运抽奖机", "消耗电力与铜、铅、硅，每 20 秒自动抽奖一次，结果出现在机器上方。"),
 "lucky-sword": ("幸运剑塔", "近程穿透飞刃。命中时可能触发爆炸、闪电、冰冻、掉落资源或暴击。"),
 "lucky-bow": ("幸运弓塔", "远程三连箭。每支箭命中时都可能触发随机效果。"),
 "lucky-potion": ("幸运药水塔", "抛射药水瓶，对范围内敌人泼洒随机负面状态。"),
}
lines = ["mod.luckyblock.name = 幸运方块", "mod.luckyblock.description = 将 Lucky Block 的玩法移植到像素工厂。",
 "luckyblock.open = 砸开！", "luckyblock.luck = 幸运值：{0}", "luckyblock.spin = 抽奖进度",
 "luckyblock.feed = 传送带送入材料可改变幸运值：[green]巨浪合金+20、相织布/碳化物+15、塑钢/氧化物+10、钍+5、钨+4、钛+3、硅+2[]；[scarlet]爆炸混合物-15、孢子荚-10、硫化物-8、废料-4[]。",
 "luckyblock.settings = 幸运方块", "setting.luckyblock-airdrop.name = 波次空投野生幸运方块", "setting.luckyblock-airdrop-every.name = 空投间隔"]
for k,(n,d) in blocks.items():
    lines += [f"block.luckyblock-{k}.name = {n}", f"block.luckyblock-{k}.description = {d}"]
for f in ("bundle.properties","bundle_zh_CN.properties","bundle_zh_TW.properties"):
    open(os.path.join(root,"bundles",f),"w",encoding="utf-8").write("\n".join(lines)+"\n")

def hx(s, a=255): return tuple(int(s[i:i+2],16) for i in (0,2,4))+(a,)
def mix(c, t, f): return tuple(int(c[i]*(1-f)+t[i]*f) for i in range(3))+(255,)
OUT = hx("2b2233")

GLYPHS = {
 "?": ["0111110","1100011","1100011","0000110","0001100","0011000","0011000","0000000","0011000","0011000"],
}
def luckycube(size, base, glyph_color="ffffff", deco=None):
    px = size*32
    n = 16 if size==1 else 24 if size==2 else 32
    im = Image.new("RGBA",(n,n),(0,0,0,0)); d = ImageDraw.Draw(im)
    b = hx(base); light = mix(b,(255,255,255),.45); dark = mix(b,(40,10,30),.35)
    d.rectangle([0,0,n-1,n-1],fill=OUT)
    d.rectangle([1,1,n-2,n-2],fill=b)
    d.line([1,1,n-2,1],fill=light); d.line([1,1,1,n-2],fill=light)
    d.line([1,n-2,n-2,n-2],fill=dark); d.line([n-2,1,n-2,n-2],fill=dark)
    for x,y in ((2,2),(n-4,2),(2,n-4),(n-4,n-4)):
        d.rectangle([x,y,x+1,y+1],fill=dark)
    if size>1: d.rectangle([4,4,n-5,n-5],outline=dark)
    g = GLYPHS["?"]; s = 1 if size<3 else 2
    ox = (n-len(g[0])*s)//2; oy=(n-len(g)*s)//2
    for dy,col,ofs in ((1,OUT,1),(0,hx(glyph_color),0)):
        for j,row in enumerate(g):
            for i,ch in enumerate(row):
                if ch=="1": d.rectangle([ox+i*s+ofs,oy+j*s+ofs,ox+i*s+ofs+s-1,oy+j*s+ofs+s-1],fill=col)
    if deco: deco(d,n,light,dark)
    return im.resize((px,px),Image.NEAREST)

def save(im, name):
    os.makedirs(os.path.join(root,"sprites","blocks"),exist_ok=True)
    im.save(os.path.join(root,"sprites","blocks",name+".png"))

save(luckycube(1,"f5b82e"), "lucky-block")
save(luckycube(1,"47b35c"), "resource-lucky-block")
save(luckycube(2,"d94b4b"), "war-lucky-block")
save(luckycube(1,"2fb6cf"), "power-lucky-block")
save(luckycube(1,"6478d6"), "weather-lucky-block")
save(luckycube(2,"e07b2e"), "factory-lucky-block")
save(luckycube(3,"8a45c4","ffe67a"), "chaos-lucky-block")
save(luckycube(2,"a8485e","ffd2c2"), "erekir-lucky-block")

# 抽奖机
im = Image.new("RGBA",(32,32),OUT); d=ImageDraw.Draw(im)
d.rectangle([1,1,30,30],fill=hx("6e7080")); d.line([1,1,30,1],fill=hx("a9abbd")); d.line([1,1,1,30],fill=hx("a9abbd"))
d.ellipse([5,5,26,26],fill=OUT); d.ellipse([7,7,24,24],fill=hx("3d3450")); d.ellipse([10,10,21,21],fill=hx("f5b82e"),outline=OUT)
for j,row in enumerate(GLYPHS["?"]):
    for i,ch in enumerate(row):
        if ch=="1": d.point((13+i,11+j),fill=hx("ffffff"))
for x,y in ((3,3),(27,3),(3,27),(27,27)): d.rectangle([x,y,x+1,y+1],fill=hx("f5b82e"))
save(im.resize((64,64),Image.NEAREST),"lucky-machine")

# 炮塔（朝上）
def turret(draw):
    im = Image.new("RGBA",(32,32),(0,0,0,0)); d=ImageDraw.Draw(im); draw(d)
    # 描边
    a = im.split()[3]; out = im.copy()
    for y in range(32):
        for x in range(32):
            if a.getpixel((x,y))==0 and any(0<=x+i<32 and 0<=y+j<32 and a.getpixel((x+i,y+j)) for i,j in ((1,0),(-1,0),(0,1),(0,-1))):
                out.putpixel((x,y),OUT)
    return out.resize((64,64),Image.NEAREST)
def sword(d):
    d.polygon([(15,1),(16,1),(19,5),(19,19),(12,19),(12,5)],fill=hx("bfe6ff")); d.line([15,3,15,18],fill=hx("ffffff"))
    d.rectangle([7,19,24,22],fill=hx("f5b82e")); d.rectangle([11,23,20,28],fill=hx("7a6a8c")); d.rectangle([14,28,17,30],fill=hx("f5b82e"))
def bow(d):
    d.arc([4,6,27,30],180,360,fill=hx("c98a3c"),width=4); d.line([5,18,26,18],fill=hx("eeeeee"))
    d.rectangle([15,4,16,26],fill=hx("dcdce6")); d.polygon([(15,1),(16,1),(20,7),(11,7)],fill=hx("6be675"))
    d.rectangle([10,19,21,27],fill=hx("7a6a8c")); d.rectangle([13,21,18,25],fill=hx("f5b82e"))
def potion(d):
    d.rectangle([12,3,19,6],fill=hx("c98a3c")); d.rectangle([13,7,18,13],fill=hx("d8f4ff"))
    d.ellipse([7,11,24,28],fill=hx("d8f4ff")); d.ellipse([9,15,22,26],fill=hx("c05cf0")); d.rectangle([11,16,13,18],fill=hx("ffffff"))
    d.rectangle([6,25,25,29],fill=hx("7a6a8c"))
save(turret(sword),"lucky-sword"); save(turret(bow),"lucky-bow"); save(turret(potion),"lucky-potion")
luckycube(2,"f5b82e").resize((128,128),Image.NEAREST).save(os.path.join(root,"..","icon.png"))
