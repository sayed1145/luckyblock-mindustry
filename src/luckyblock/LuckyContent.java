package luckyblock;

import arc.graphics.*;
import arc.math.*;
import mindustry.content.*;
import mindustry.entities.*;
import mindustry.entities.bullet.*;
import mindustry.entities.pattern.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.world.*;
import mindustry.world.blocks.defense.turrets.*;
import mindustry.world.draw.*;

import static mindustry.Vars.*;
import static mindustry.type.ItemStack.with;

public class LuckyContent{
    public static LuckyBlock lucky, resource, war, power, weather, factory, chaos, erekir;
    public static Block machine, sword, bow, potion;

    static LuckyBlock block(String name, String pool, int size, String color, ItemStack[] cost){
        return new LuckyBlock(name){{
            this.pool = pool;
            this.size = size;
            this.glow = Color.valueOf(color);
            this.health = 120 * size * size;
            this.buildTime = 60f * size;
            requirements = cost;
        }};
    }

    public static void load(){
        lucky = block("lucky-block", "general", 1, "ffd54a", with(Items.copper, 40, Items.lead, 25));
        resource = block("resource-lucky-block", "resource", 1, "6be675", with(Items.copper, 60, Items.graphite, 30));
        war = block("war-lucky-block", "war", 2, "ff5d5d", with(Items.copper, 100, Items.graphite, 60, Items.silicon, 40));
        power = block("power-lucky-block", "power", 1, "6fe6ff", with(Items.lead, 60, Items.silicon, 30));
        weather = block("weather-lucky-block", "weather", 1, "8fa8ff", with(Items.lead, 40, Items.metaglass, 20));
        factory = block("factory-lucky-block", "factory", 2, "ff9d42", with(Items.copper, 80, Items.lead, 60, Items.titanium, 30));
        chaos = block("chaos-lucky-block", "chaos", 3, "d070ff", with(Items.titanium, 200, Items.silicon, 200, Items.thorium, 120));
        erekir = block("erekir-lucky-block", "erekir", 2, "ff7a8a", with(Items.beryllium, 60, Items.graphite, 40));

        machine = new LuckyMachine("lucky-machine"){{
            requirements = with(Items.copper, 150, Items.lead, 120, Items.graphite, 80, Items.silicon, 100);
            size = 2;
            health = 500;
            consumePower(2f);
            consumeItems(with(Items.copper, 20, Items.lead, 20, Items.silicon, 10));
        }};

        // 原版“幸运剑”的像素工厂版：近程高速飞刃，命中触发随机效果
        sword = new ItemTurret("lucky-sword"){{
            requirements = with(Items.copper, 120, Items.graphite, 60, Items.titanium, 40);
            category = Category.turret;
            size = 2;
            health = 720;
            range = 100f;
            reload = 22f;
            shootSound = Sounds.shootDuo;
            inaccuracy = 2f;
            alwaysUnlocked = true;
            ammo(
                Items.copper, slash(22f, Color.valueOf("ffd54a")),
                Items.graphite, slash(34f, Color.valueOf("cfd6ff")),
                Items.titanium, slash(48f, Color.valueOf("9fc4ff"))
            );
            drawer = new DrawTurret();
            limitRange();
        }};

        // 原版“幸运弓”：三连箭
        bow = new ItemTurret("lucky-bow"){{
            requirements = with(Items.copper, 90, Items.lead, 70, Items.silicon, 35);
            category = Category.turret;
            size = 2;
            health = 600;
            range = 210f;
            reload = 55f;
            shoot = new ShootSpread(3, 8f);
            shootSound = Sounds.shootSalvo;
            alwaysUnlocked = true;
            ammo(
                Items.copper, arrow(18f, Color.valueOf("ffd54a")),
                Items.silicon, arrow(30f, Color.valueOf("6be675")),
                Items.thorium, arrow(52f, Color.valueOf("ff9ad5"))
            );
            drawer = new DrawTurret();
            limitRange();
        }};

        // 原版“幸运药水”：抛射药瓶，泼洒随机状态
        potion = new ItemTurret("lucky-potion"){{
            requirements = with(Items.lead, 100, Items.metaglass, 50, Items.graphite, 50);
            category = Category.turret;
            size = 2;
            health = 560;
            range = 180f;
            reload = 100f;
            shootSound = Sounds.shootArtillery;
            targetAir = false;
            alwaysUnlocked = true;
            ammo(
                Items.metaglass, flask(25f, Color.valueOf("d070ff")),
                Items.sporePod, flask(35f, Color.valueOf("9b6bd9"))
            );
            drawer = new DrawTurret();
            limitRange(0f);
        }};
    }

    static BulletType slash(float dmg, Color color){
        return new RandomBullet(5f, dmg){{
            width = 14f;
            height = 9f;
            lifetime = 22f;
            pierce = true;
            pierceCap = 3;
            backColor = trailColor = color;
            trailLength = 6;
            trailWidth = 2.2f;
        }};
    }

    static BulletType arrow(float dmg, Color color){
        return new RandomBullet(6f, dmg){{
            width = 6f;
            height = 14f;
            lifetime = 36f;
            backColor = trailColor = color;
            trailLength = 8;
            trailWidth = 1.2f;
        }};
    }

    static BulletType flask(float dmg, Color color){
        return new ArtilleryBulletType(3f, dmg){{
            width = height = 13f;
            lifetime = 60f;
            splashDamage = dmg * 1.5f;
            splashDamageRadius = 28f;
            backColor = trailColor = color;
            collidesAir = false;
            ammoMultiplier = 3f;
        }
            @Override
            public void hit(Bullet b, float x, float y, boolean createFrags){
                super.hit(b, x, y, createFrags);
                StatusEffect[] bad = {StatusEffects.burning, StatusEffects.freezing, StatusEffects.corroded,
                    StatusEffects.tarred, StatusEffects.sapped, StatusEffects.electrified, StatusEffects.unmoving};
                StatusEffect s = bad[Mathf.random(bad.length - 1)];
                Units.nearbyEnemies(b.team, x, y, 32f, u -> u.apply(s, s == StatusEffects.unmoving ? 60f : 240f));
                Fx.dynamicWave.at(x, y, 32f, s.color);
                Fx.explosion.at(x, y);
            }
        };
    }

    /** 命中敌人时按概率触发随机效果（爆炸、闪电、冰冻、资源、暴击……） */
    public static class RandomBullet extends BasicBulletType{
        public RandomBullet(float speed, float damage){
            super(speed, damage);
            ammoMultiplier = 3f;
            frontColor = Color.white;
        }

        @Override
        public void hitEntity(Bullet b, Hitboxc entity, float health){
            super.hitEntity(b, entity, health);
            if(net.client()) return;
            float x = entity.getX(), y = entity.getY();
            float r = Mathf.random();
            if(r < 0.06f){
                Damage.damage(b.team, x, y, 30f, damage * 2f);
                Sync.effect(Fx.massiveExplosion, x, y, 0f, Color.orange);
            }else if(r < 0.12f){
                for(int i = 0; i < 4; i++) Lightning.create(b.team, backColor, damage * 0.5f, x, y, Mathf.random(360f), 8);
            }else if(r < 0.17f){
                if(entity instanceof Unit) ((Unit)entity).apply(StatusEffects.freezing, 180f);
                Sync.effect(Fx.freezing, x, y, 0f, Color.white);
            }else if(r < 0.20f){
                Building core = b.team.core();
                Item item = Mathf.chance(0.5) ? Items.copper : Items.lead;
                if(core != null && core.acceptItem(core, item)) core.items.add(item, 5);
                Sync.effect(Fx.mineBig, x, y, 0f, item.color);
            }else if(r < 0.22f){
                if(entity instanceof Healthc) ((Healthc)entity).damagePierce(damage * 6f);
                Sync.label("[gold]暴击！", 0.8f, x, y);
                Sync.effect(Fx.instHit, x, y, 0f, backColor);
            }
        }
    }
}
