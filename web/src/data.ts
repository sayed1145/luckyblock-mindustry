import lucky from "./assets/sprites/lucky-block.png";
import resource from "./assets/sprites/resource-lucky-block.png";
import war from "./assets/sprites/war-lucky-block.png";
import power from "./assets/sprites/power-lucky-block.png";
import weather from "./assets/sprites/weather-lucky-block.png";
import factory from "./assets/sprites/factory-lucky-block.png";
import chaos from "./assets/sprites/chaos-lucky-block.png";
import erekir from "./assets/sprites/erekir-lucky-block.png";
import machine from "./assets/sprites/lucky-machine.png";
import sword from "./assets/sprites/lucky-sword.png";
import bow from "./assets/sprites/lucky-bow.png";
import potion from "./assets/sprites/lucky-potion.png";

export const BLOCKS = [
  { id: "general", img: lucky, name: "幸运方块", size: "1×1", cost: "铜40 铅25", desc: "经典款。资源、单位、陷阱、许愿井、天降重物，什么都可能。" },
  { id: "resource", img: resource, name: "矿脉幸运方块", size: "1×1", cost: "铜60 石墨30", desc: "原地长出矿脉、白送钻头和补给，也可能遭贼。" },
  { id: "war", img: war, name: "军火幸运方块", size: "2×2", cost: "铜100 石墨60 硅40", desc: "友军机甲、带弹药的炮阵，或敌军突袭。" },
  { id: "power", img: power, name: "电力幸运方块", size: "1×1", cost: "铅60 硅30", desc: "满电、超频、发电套装，或停电与雷暴。" },
  { id: "weather", img: weather, name: "天象幸运方块", size: "1×1", cost: "铅40 钢化玻璃20", desc: "降雨暴雪、地貌改造、冻结敌人、熔岩裂隙。" },
  { id: "factory", img: factory, name: "工厂幸运方块", size: "2×2", cost: "铜80 铅60 钛30", desc: "生产设备与工程单位，小心锅炉爆炸。" },
  { id: "chaos", img: chaos, name: "混沌幸运方块", size: "3×3", cost: "钛200 硅200 钍120", desc: "神话舰队、清屏天罚、陨石雨、核弹烟花。" },
  { id: "erekir", img: erekir, name: "埃里克尔幸运方块", size: "2×2", cost: "铍60 石墨40", desc: "铍、钨、碳化物和埃里克尔单位。" },
];

export const EXTRAS = [
  { img: machine, name: "幸运抽奖机", tag: "自动化开奖", desc: "耗电并消耗铜、铅、硅，每 20 秒自动抽一次。" },
  { img: sword, name: "幸运剑塔", tag: "原版幸运剑", desc: "穿透飞刃，命中可能爆炸、放电、冰冻或暴击。" },
  { img: bow, name: "幸运弓塔", tag: "原版幸运弓", desc: "远程三连箭，每支箭都有机会触发随机效果。" },
  { img: potion, name: "幸运药水塔", tag: "原版幸运药水", desc: "抛射药瓶，给范围内敌人泼随机负面状态。" },
];

export const FEED: [string, number][] = [
  ["巨浪合金", 20], ["相织布", 15], ["碳化物", 15], ["塑钢", 10], ["氧化物", 10], ["钍", 5],
  ["钨", 4], ["钛", 3], ["硅", 2], ["爆炸混合物", -15], ["孢子荚", -10], ["硫化物", -8], ["废料", -4],
];
