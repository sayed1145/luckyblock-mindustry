package luckyblock;

import arc.func.*;
import arc.graphics.*;
import arc.math.*;
import arc.math.geom.*;
import arc.struct.*;
import arc.util.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.game.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.storage.CoreBlock;

import static mindustry.Vars.*;

/**
 * 掉落系统。概率算法与原版 Lucky Block 一致：每个掉落带有 -2..+2 的品质，
 * 方块幸运值 (-100..100) 按指数改变权重。
 * 所有动作只在单机/服务器端执行，结果通过网络同步。
 */
public class Drops{
    public static class Ctx{
        public float x, y;
        public Team team;
        public int luck;

        public Ctx(float x, float y, Team team, int luck){
            this.x = x;
            this.y = y;
            this.team = team;
            this.luck = luck;
        }

        public int tx(){ return World(x); }
        public int ty(){ return World(y); }
        public Team enemy(){ return team == state.rules.waveTeam ? state.rules.defaultTeam : state.rules.waveTeam; }
    }

    static int World(float v){ return Math.round(v / tilesize); }

    public static class Drop{
        public final String name;
        public final int luck;
        public final float weight;
        public final Cons<Ctx> action;

        Drop(String name, int luck, float weight, Cons<Ctx> action){
            this.name = name;
            this.luck = luck;
            this.weight = weight;
            this.action = action;
        }
    }

    public static final ObjectMap<String, Seq<Drop>> pools = new ObjectMap<>();

    static void add(String pool, String name, int luck, float weight, Cons<Ctx> action){
        pools.get(pool, Seq::new).add(new Drop(name, luck, weight, action));
    }

    static void add(String pool, String name, int luck, Cons<Ctx> action){
        add(pool, name, luck, 1f, action);
    }

    /** 原版 DropEvaluator.chooseRandomDrop 的等价实现。 */
    public static Drop choose(Seq<Drop> drops, int luck){
        int low = 0, high = 0;
        for(Drop d : drops){
            low = Math.min(low, d.luck);
            high = Math.max(high, d.luck);
        }
        high += -low + 1;
        double inc = 1.0 / (1.0 - Math.abs(Mathf.clamp(luck, -100, 100)) * 0.77 / 100.0);
        double[] acc = new double[drops.size];
        double total = 0;
        for(int i = 0; i < drops.size; i++){
            Drop d = drops.get(i);
            int level = d.luck - low + 1;
            total += d.weight * Math.pow(inc, luck >= 0 ? level : high + 1 - level);
            acc[i] = total;
        }
        double r = Math.random() * total;
        for(int i = 0; i < acc.length; i++){
            if(r < acc[i]) return drops.get(i);
        }
        return drops.peek();
    }

    public static Drop roll(String pool, Ctx c){
        Drop d = choose(pools.get(pool), c.luck);
        run(d, c);
        return d;
    }

    public static void run(Drop d, Ctx c){
        String color = d.luck >= 2 ? "[gold]★★ " : d.luck == 1 ? "[green]★ " : d.luck == 0 ? "[white]" : d.luck == -1 ? "[orange]✖ " : "[scarlet]✖✖ ";
        Sync.label(color + d.name, 3.5f, c.x, c.y + 8f);
        try{
            d.action.get(c);
        }catch(Exception e){
            Log.err("[幸运方块] 掉落执行失败: " + d.name, e);
        }
    }

    // ------------------------------------------------------------------ 工具方法

    static void fx(Effect e, float x, float y, Color color){
        Sync.effect(e, x, y, 0f, color);
    }

    static void give(Ctx c, Item item, int amount){
        Building core = c.team.core();
        if(core != null){
            core.items.add(item, Math.max(0, Math.min(amount, core.getMaximumAccepted(item) - core.items.get(item))));
        }
        for(int i = 0; i < 4; i++){
            Sync.effect(Fx.itemTransfer, c.x + Mathf.range(24f), c.y + Mathf.range(24f), amount, item.color,
                core != null ? new Vec2(core.x, core.y) : new Vec2(c.x, c.y));
        }
    }

    static void take(Ctx c, float fraction){
        Building core = c.team.core();
        if(core == null) return;
        for(Item item : content.items()){
            int n = (int)(core.items.get(item) * fraction);
            if(n > 0) core.items.remove(item, n);
        }
    }

    static boolean open(Tile t){
        return t != null && t.block() == Blocks.air && !t.floor().isDeep();
    }

    static void place(int x, int y, Block block, Team team){
        Tile t = world.tile(x, y);
        if(t == null) return;
        int off = -(block.size - 1) / 2;
        for(int dx = 0; dx < block.size; dx++){
            for(int dy = 0; dy < block.size; dy++){
                if(!open(world.tile(x + dx + off, y + dy + off))) return;
            }
        }
        t.setNet(block, team, 0);
        fx(Fx.placeBlock, t.worldx() + block.offset, t.worldy() + block.offset, Color.white);
    }

    static void ring(Ctx c, int radius, Block block, Team team){
        for(int dx = -radius; dx <= radius; dx++){
            for(int dy = -radius; dy <= radius; dy++){
                if(Math.max(Math.abs(dx), Math.abs(dy)) == radius) place(c.tx() + dx, c.ty() + dy, block, team);
            }
        }
    }

    static void floor(Ctx c, int radius, Block floor){
        for(int dx = -radius; dx <= radius; dx++){
            for(int dy = -radius; dy <= radius; dy++){
                Tile t = world.tile(c.tx() + dx, c.ty() + dy);
                if(t == null || dx * dx + dy * dy > radius * radius) continue;
                if(t.block() != Blocks.air || t.floor() == Blocks.empty) continue;
                t.setFloorNet(floor, Blocks.air);
            }
        }
    }

    static void ore(Ctx c, int radius, Block ore){
        for(int dx = -radius; dx <= radius; dx++){
            for(int dy = -radius; dy <= radius; dy++){
                Tile t = world.tile(c.tx() + dx, c.ty() + dy);
                if(t == null || dx * dx + dy * dy > radius * radius || !open(t) || t.floor().isLiquid) continue;
                t.setOverlayNet(ore);
                fx(Fx.mineBig, t.worldx(), t.worldy(), ore.mapColor);
            }
        }
    }

    static void spawn(Ctx c, UnitType type, Team team, int count){
        for(int i = 0; i < count; i++){
            if(team == c.team && type.useUnitCap && team.data().countType(type) >= Units.getCap(team)){
                give(c, Items.silicon, 40);
                continue;
            }
            Unit u = type.create(team);
            u.set(c.x + Mathf.range(20f), c.y + Mathf.range(20f));
            u.rotation = Mathf.random(360f);
            u.add();
            fx(Fx.unitSpawn, u.x, u.y, team.color);
            fx(Fx.spawnShockwave, u.x, u.y, team.color);
        }
    }

    static void later(float ticks, Runnable r){
        Time.run(ticks, () -> {
            if(state.isGame()) r.run();
        });
    }

    static void boom(float x, float y, float radius, float damage){
        Damage.damage(x, y, radius, damage);
        fx(Fx.massiveExplosion, x, y, Color.orange);
        fx(Fx.dynamicExplosion, x, y, Color.orange);
        Call.soundAt(Sounds.explosion, x, y, 1f, 1f);
        Effect.shake(6f, 20f, x, y);
    }

    static void bullets(Ctx c, mindustry.entities.bullet.BulletType type, Team team, int count, float velocity){
        for(int i = 0; i < count; i++){
            Sync.bullet(type, team, c.x, c.y, i * 360f / count + Mathf.range(8f), velocity * Mathf.random(0.6f, 1f));
        }
    }

    static void status(Ctx c, StatusEffect effect, float seconds, boolean allies){
        Groups.unit.each(u -> {
            if((u.team == c.team) == allies){
                u.apply(effect, seconds * 60f);
                fx(Fx.healBlockFull, u.x, u.y, effect.color);
            }
        });
    }

    static void weather(Weather w, float seconds){
        Call.createWeather(w, 1f, seconds * 60f, Mathf.range(1f), Mathf.range(1f));
    }

    static void puddles(Ctx c, int radius, Liquid liquid, int count){
        for(int i = 0; i < count; i++){
            Tile t = world.tile(c.tx() + Mathf.range(radius), c.ty() + Mathf.range(radius));
            if(t != null) Puddles.deposit(t, liquid, 70f);
        }
    }

    static void fires(Ctx c, int radius, int count){
        for(int i = 0; i < count; i++){
            Tile t = world.tile(c.tx() + Mathf.range(radius), c.ty() + Mathf.range(radius));
            if(t != null) Fires.create(t);
        }
    }

    static void eachBuild(Team team, Cons<Building> cons){
        Groups.build.each(b -> {
            if(b.team == team) cons.get(b);
        });
    }

    static void turretWithAmmo(Ctx c, int dx, int dy, Block turret, Item ammo){
        place(c.tx() + dx, c.ty() + dy, turret, c.team);
        Building b = world.build(c.tx() + dx, c.ty() + dy);
        if(b != null && b.block == turret){
            for(int i = 0; i < 30; i++){
                if(b.acceptItem(b, ammo)) b.handleItem(b, ammo);
            }
        }
    }

    // ------------------------------------------------------------------ 掉落表

    static{
        general();
        resource();
        war();
        power();
        weatherPool();
        factory();
        chaos();
        erekir();
    }

    static void general(){
        String p = "general";
        add(p, "铜铅大礼包", 0, 1.5f, c -> { give(c, Items.copper, 300); give(c, Items.lead, 200); });
        add(p, "石墨与硅", 1, c -> { give(c, Items.graphite, 150); give(c, Items.silicon, 150); });
        add(p, "钛钍宝藏", 2, c -> { give(c, Items.titanium, 250); give(c, Items.thorium, 150); });
        add(p, "巨浪合金！", 2, 0.6f, c -> { give(c, Items.surgeAlloy, 100); give(c, Items.phaseFabric, 100); });
        add(p, "一把沙子", -1, c -> give(c, Items.sand, 20));
        add(p, "忠诚小伙伴", 1, c -> spawn(c, UnitTypes.poly, c.team, 2));
        add(p, "爬爬惊喜", -2, c -> spawn(c, UnitTypes.crawler, c.enemy(), 8));
        add(p, "尖刀小队突袭", -1, c -> spawn(c, UnitTypes.dagger, c.enemy(), 4));
        add(p, "双管炮台（含弹药）", 1, c -> { turretWithAmmo(c, -2, 0, Blocks.duo, Items.graphite); turretWithAmmo(c, 2, 0, Blocks.duo, Items.graphite); });
        add(p, "许愿井", 2, c -> {
            floor(c, 1, Blocks.water);
            ring(c, 2, Blocks.titaniumWall, c.team);
            give(c, Items.titanium, 100);
            give(c, Items.metaglass, 100);
        });
        add(p, "牢笼陷阱", -1, c -> {
            Unit u = Units.closest(c.team, c.x, c.y, unit -> !unit.isFlying());
            Ctx at = u == null ? c : new Ctx(u.x, u.y, c.team, c.luck);
            ring(at, 2, Blocks.thoriumWall, c.enemy());
            later(60f, () -> boom(at.x, at.y, 32f, 60f));
        });
        add(p, "天降重物", -2, c -> {
            fx(Fx.spawn, c.x, c.y, Color.scarlet);
            later(80f, () -> boom(c.x, c.y, 48f, 450f));
        });
        add(p, "烟花庆典", 0, c -> {
            for(int i = 0; i < 24; i++){
                later(i * 5f, () -> {
                    float x = c.x + Mathf.range(48f), y = c.y + Mathf.range(48f);
                    Color col = Tmp.c1.set(Color.red).shiftHue(Mathf.random(360f)).cpy();
                    fx(Fx.explosion, x, y, col);
                    fx(Fx.shockwave, x, y, col);
                });
            }
        });
        add(p, "全军治疗", 1, c -> {
            eachBuild(c.team, b -> { if(b.damaged()){ b.heal(b.maxHealth); fx(Fx.healBlockFull, b.x, b.y, Color.green); } });
            Groups.unit.each(u -> { if(u.team == c.team) u.heal(); });
        });
        add(p, "空气……什么都没有", 0, 0.6f, c -> fx(Fx.smokeCloud, c.x, c.y, Color.lightGray));
        add(p, "再来一个！", 1, c -> {
            for(int i = 0; i < 3; i++){
                place(c.tx() + (i - 1) * 2, c.ty() + 2, LuckyContent.lucky, c.team);
            }
        });
    }

    static void resource(){
        String p = "resource";
        add(p, "铜矿脉涌现", 0, c -> ore(c, 3, Blocks.oreCopper));
        add(p, "铅矿脉涌现", 0, c -> ore(c, 3, Blocks.oreLead));
        add(p, "煤矿脉涌现", 0, c -> ore(c, 3, Blocks.oreCoal));
        add(p, "钛矿脉！", 1, c -> ore(c, 3, Blocks.oreTitanium));
        add(p, "钍矿脉！！", 2, c -> ore(c, 3, Blocks.oreThorium));
        add(p, "废料山", -1, c -> { ore(c, 3, Blocks.oreScrap); give(c, Items.scrap, 100); });
        add(p, "核心满载补给", 2, 0.7f, c -> {
            for(Item i : new Item[]{Items.copper, Items.lead, Items.graphite, Items.silicon, Items.titanium, Items.metaglass}) give(c, i, 250);
        });
        add(p, "塑钢与相织布", 2, c -> { give(c, Items.plastanium, 150); give(c, Items.phaseFabric, 80); });
        add(p, "玻璃工坊存货", 1, c -> { give(c, Items.metaglass, 200); give(c, Items.sand, 200); });
        add(p, "水源祝福", 1, c -> floor(c, 3, Blocks.water));
        add(p, "石油喷泉", 0, c -> { floor(c, 2, Blocks.tar); puddles(c, 4, Liquids.oil, 20); });
        add(p, "地面沙化", -1, c -> floor(c, 4, Blocks.sand));
        add(p, "核心遭小偷", -2, c -> { take(c, 0.15f); fx(Fx.smokeCloud, c.x, c.y, Color.gray); });
        add(p, "库存缩水", -1, c -> take(c, 0.05f));
        add(p, "钻头大礼包", 1, c -> {
            place(c.tx() - 2, c.ty(), Blocks.pneumaticDrill, c.team);
            place(c.tx() + 2, c.ty(), Blocks.pneumaticDrill, c.team);
            ore(c, 3, Blocks.oreCopper);
        });
    }

    static void war(){
        String p = "war";
        add(p, "爆破小队增援", 1, c -> spawn(c, UnitTypes.mace, c.team, 3));
        add(p, "堡垒降临！", 2, c -> spawn(c, UnitTypes.fortress, c.team, 2));
        add(p, "天顶舰队", 2, 0.7f, c -> spawn(c, UnitTypes.zenith, c.team, 3));
        add(p, "传说机甲·王座", 2, 0.25f, c -> spawn(c, UnitTypes.reign, c.team, 1));
        add(p, "齐射炮阵", 1, c -> {
            turretWithAmmo(c, -2, -2, Blocks.salvo, Items.thorium);
            turretWithAmmo(c, 3, -2, Blocks.salvo, Items.thorium);
            turretWithAmmo(c, -2, 3, Blocks.salvo, Items.thorium);
            turretWithAmmo(c, 3, 3, Blocks.salvo, Items.thorium);
        });
        add(p, "环形弹幕（对敌）", 1, c -> bullets(c, Bullets.fireball, c.team, 24, 1.4f));
        add(p, "士气高涨：超频", 1, c -> { status(c, StatusEffects.overdrive, 60f, true); status(c, StatusEffects.overclock, 60f, true); });
        add(p, "铜墙铁壁", 0, c -> ring(c, 3, Blocks.copperWall, c.team));
        add(p, "自爆蜘蛛潮", -1, c -> spawn(c, UnitTypes.crawler, c.enemy(), 14));
        add(p, "敌方机甲偷袭", -2, c -> { spawn(c, UnitTypes.fortress, c.enemy(), 2); spawn(c, UnitTypes.mace, c.enemy(), 3); });
        add(p, "敌方空袭", -1, c -> spawn(c, UnitTypes.horizon, c.enemy(), 4));
        add(p, "敌军首领·灾星", -2, 0.35f, c -> {
            spawn(c, UnitTypes.scepter, c.enemy(), 1);
            give(c, Items.thorium, 200);
        });
        add(p, "全军缓速", -1, c -> status(c, StatusEffects.slow, 30f, true));
        add(p, "地雷阵", 0, c -> ring(c, 3, Blocks.shockMine, c.team));
    }

    static void power(){
        String p = "power";
        add(p, "全网满电！", 2, c -> eachBuild(c.team, b -> {
            if(b.power != null && b.block.consPower != null && b.block.consPower.buffered){
                b.power.status = 1f;
                fx(Fx.lancerLaserCharge, b.x, b.y, Color.yellow);
            }
        }));
        add(p, "超频风暴", 1, c -> eachBuild(c.team, b -> {
            if(b.block.canOverdrive){
                b.applyBoost(2f, 60f * 30f);
                fx(Fx.overdriveBlockFull, b.x, b.y, Color.valueOf("feb380"));
            }
        }));
        add(p, "发电套装", 1, c -> {
            place(c.tx(), c.ty(), Blocks.powerNode, c.team);
            for(int i = -2; i <= 2; i += 4){
                place(c.tx() + i, c.ty(), Blocks.largeSolarPanel, c.team);
                place(c.tx(), c.ty() + i, Blocks.battery, c.team);
            }
        });
        add(p, "大型电池组", 1, c -> {
            place(c.tx() - 3, c.ty(), Blocks.batteryLarge, c.team);
            place(c.tx() + 3, c.ty(), Blocks.batteryLarge, c.team);
        });
        add(p, "硅与钍燃料", 2, c -> { give(c, Items.silicon, 300); give(c, Items.thorium, 200); });
        add(p, "一点煤炭", 0, c -> give(c, Items.coal, 150));
        add(p, "静电闪光", 0, c -> {
            for(int i = 0; i < 12; i++) Lightning.create(c.team, Color.valueOf("f3e979"), 12f, c.x, c.y, i * 30f, 10);
        });
        add(p, "雷暴", -1, c -> {
            for(int i = 0; i < 18; i++){
                later(i * 8f, () -> Lightning.create(Team.derelict, Color.valueOf("a9d8ff"), 35f,
                    c.x + Mathf.range(64f), c.y + Mathf.range(64f), Mathf.random(360f), 14));
            }
        });
        add(p, "全网停电！", -2, c -> eachBuild(c.team, b -> {
            if(b.power != null && b.block.consPower != null && b.block.consPower.buffered) b.power.status = 0f;
        }));
        add(p, "线路短路起火", -1, c -> fires(c, 3, 10));
        add(p, "超速投影仪", 2, 0.6f, c -> place(c.tx(), c.ty(), Blocks.overdriveProjector, c.team));
    }

    static void weatherPool(){
        String p = "weather";
        add(p, "甘霖降临", 1, c -> { weather(Weathers.rain, 45f); floor(c, 2, Blocks.water); });
        add(p, "暴风雪", -1, c -> { weather(Weathers.snow, 45f); status(c, StatusEffects.freezing, 12f, true); });
        add(p, "沙尘暴", -1, c -> weather(Weathers.sandstorm, 45f));
        add(p, "孢子风暴", -1, c -> weather(Weathers.sporestorm, 45f));
        add(p, "浓雾弥漫", 0, c -> weather(Weathers.fog, 40f));
        add(p, "敌人冻僵了！", 2, c -> { status(c, StatusEffects.freezing, 30f, false); status(c, StatusEffects.wet, 30f, false); });
        add(p, "敌人浑身焦油", 1, c -> status(c, StatusEffects.tarred, 30f, false));
        add(p, "圣光治愈", 2, c -> {
            Groups.unit.each(u -> { if(u.team == c.team) u.heal(); });
            eachBuild(c.team, b -> b.heal(b.maxHealth));
            status(c, StatusEffects.shielded, 40f, true);
        });
        add(p, "冰原地貌", 0, c -> floor(c, 5, Blocks.ice));
        add(p, "苔藓花园", 1, c -> { floor(c, 5, Blocks.moss); ring(c, 4, Blocks.shrubs, Team.derelict); give(c, Items.sporePod, 100); });
        add(p, "熔岩裂隙", -2, c -> { floor(c, 2, Blocks.slag); puddles(c, 4, Liquids.slag, 16); fires(c, 4, 6); });
        add(p, "冷却液喷涌", 1, c -> puddles(c, 5, Liquids.cryofluid, 30));
        add(p, "山火", -2, c -> fires(c, 6, 30));
    }

    static void factory(){
        String p = "factory";
        add(p, "传送带大放送", 0, c -> { for(int i = -3; i <= 3; i++) place(c.tx() + i, c.ty() + 2, Blocks.titaniumConveyor, c.team); });
        add(p, "硅冶炼厂", 1, c -> { place(c.tx(), c.ty(), Blocks.siliconSmelter, c.team); give(c, Items.sand, 200); give(c, Items.coal, 120); });
        add(p, "石墨压缩机组", 1, c -> { place(c.tx() - 2, c.ty(), Blocks.graphitePress, c.team); place(c.tx() + 2, c.ty(), Blocks.graphitePress, c.team); });
        add(p, "窑炉投产", 1, c -> { place(c.tx(), c.ty(), Blocks.kiln, c.team); give(c, Items.lead, 150); give(c, Items.sand, 150); });
        add(p, "修理机甲队", 2, c -> { spawn(c, UnitTypes.mega, c.team, 2); spawn(c, UnitTypes.poly, c.team, 2); });
        add(p, "单星矿工", 1, c -> spawn(c, UnitTypes.mono, c.team, 4));
        add(p, "合金订单完成", 2, c -> { give(c, Items.surgeAlloy, 120); give(c, Items.plastanium, 120); });
        add(p, "储藏仓库", 1, c -> place(c.tx(), c.ty(), Blocks.vault, c.team));
        add(p, "质量检查不合格", -1, c -> take(c, 0.08f));
        add(p, "锅炉爆炸", -2, c -> { boom(c.x, c.y, 40f, 260f); puddles(c, 4, Liquids.slag, 10); });
        add(p, "工厂失火", -1, c -> fires(c, 4, 14));
        add(p, "机器人叛变", -2, c -> spawn(c, UnitTypes.nova, c.enemy(), 4));
        add(p, "员工福利：废料", 0, c -> give(c, Items.scrap, 250));
    }

    static void chaos(){
        String p = "chaos";
        add(p, "神之恩赐：全资源", 2, c -> { for(Item i : content.items()) if(!i.hidden && Items.serpuloItems.contains(i)) give(c, i, 500); });
        add(p, "神话舰队", 2, c -> { spawn(c, UnitTypes.eclipse, c.team, 1); spawn(c, UnitTypes.quad, c.team, 1); });
        add(p, "清屏天罚（对敌）", 2, c -> Groups.unit.each(u -> {
            if(u.team != c.team){
                fx(Fx.massiveExplosion, u.x, u.y, Color.gold);
                u.damagePierce(2000f);
            }
        }));
        add(p, "核弹烟花", -2, c -> {
            fx(Fx.spawn, c.x, c.y, Color.scarlet);
            later(100f, () -> { boom(c.x, c.y, 90f, 900f); fx(Fx.reactorExplosion, c.x, c.y, Color.orange); });
        });
        add(p, "陨石雨", -1, c -> {
            for(int i = 0; i < 14; i++){
                later(i * 12f, () -> {
                    float x = c.x + Mathf.range(90f), y = c.y + Mathf.range(60f);
                    fx(Fx.titanExplosion, x, y, Color.orange);
                    boom(x, y, 40f, 380f);
                });
            }
        });
        add(p, "泰坦降临（敌）", -2, 0.5f, c -> spawn(c, UnitTypes.vela, c.enemy(), 1));
        add(p, "幸运方块大爆发", 1, c -> {
            Block[] all = {LuckyContent.lucky, LuckyContent.resource, LuckyContent.power, LuckyContent.weather};
            for(int i = 0; i < 8; i++){
                place(c.tx() + (int)Math.round(Math.cos(i * Math.PI / 4) * 4), c.ty() + (int)Math.round(Math.sin(i * Math.PI / 4) * 4),
                    all[i % all.length], c.team);
            }
        });
        add(p, "万炮齐发", 1, c -> {
            for(int w = 0; w < 5; w++) later(w * 15f, () -> bullets(c, Bullets.fireball, c.team, 30, 1.7f));
        });
        add(p, "冻结时空", 1, c -> { status(c, StatusEffects.unmoving, 12f, false); weather(Weathers.snow, 12f); });
        add(p, "万物失衡", -1, c -> { take(c, 0.2f); spawn(c, UnitTypes.flare, c.enemy(), 10); });
        add(p, "黄金堡垒", 2, c -> {
            ring(c, 3, Blocks.surgeWall, c.team);
            turretWithAmmo(c, 0, 0, Blocks.cyclone, Items.plastanium);
            give(c, Items.plastanium, 100);
        });
    }

    static void erekir(){
        String p = "erekir";
        add(p, "铍矿礼包", 0, 1.5f, c -> { give(c, Items.beryllium, 300); give(c, Items.graphite, 150); });
        add(p, "钨锭宝库", 1, c -> give(c, Items.tungsten, 250));
        add(p, "氧化物与碳化物", 2, c -> { give(c, Items.oxide, 120); give(c, Items.carbide, 120); });
        add(p, "铍矿脉涌现", 1, c -> ore(c, 3, Blocks.oreBeryllium));
        add(p, "钨矿脉！", 2, c -> ore(c, 3, Blocks.oreTungsten));
        add(p, "强袭机甲支援", 1, c -> spawn(c, UnitTypes.stell, c.team, 3));
        add(p, "悬浮舰队", 2, c -> spawn(c, UnitTypes.elude, c.team, 3));
        add(p, "征服者降临", 2, 0.25f, c -> spawn(c, UnitTypes.conquer, c.team, 1));
        add(p, "敌方蛛形突袭", -1, c -> spawn(c, UnitTypes.merui, c.enemy(), 3));
        add(p, "敌方重型单位", -2, c -> spawn(c, UnitTypes.locus, c.enemy(), 3));
        add(p, "矿渣喷发", -1, c -> { puddles(c, 4, Liquids.slag, 20); fires(c, 3, 5); });
        add(p, "地壳震荡", -2, c -> { for(int i = 0; i < 6; i++) later(i * 15f, () -> boom(c.x + Mathf.range(40f), c.y + Mathf.range(40f), 24f, 150f)); });
        add(p, "硅晶补给", 1, c -> give(c, Items.silicon, 300));
        add(p, "钨墙工事", 0, c -> ring(c, 3, Blocks.tungstenWall, c.team));
    }
}
