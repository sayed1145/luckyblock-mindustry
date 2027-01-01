package luckyblock;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.scene.ui.layout.*;
import arc.util.*;
import arc.util.io.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.graphics.*;
import mindustry.type.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/** 幸运方块：点击“砸开”，或被打爆时触发随机掉落。传送带送入特定材料可改变幸运值。 */
public class LuckyBlock extends Block{
    public static final float openDelay = 45f;

    public String pool = "general";
    public Color glow = Color.valueOf("ffd54a");

    public LuckyBlock(String name){
        super(name);
        update = true;
        solid = true;
        destructible = true;
        configurable = true;
        saveConfig = false;
        copyConfig = false;
        hasItems = true;
        itemCapacity = 10;
        rebuildable = false;
        buildVisibility = BuildVisibility.shown;
        category = Category.effect;
        alwaysUnlocked = true;
        health = 120;

        config(Integer.class, (LuckyBuild b, Integer action) -> {
            if(action == 0) b.startOpening();
        });
    }

    /** 各材料对幸运值的影响。 */
    public static int luckOf(Item item){
        if(item == Items.surgeAlloy) return 20;
        if(item == Items.phaseFabric) return 15;
        if(item == Items.carbide) return 15;
        if(item == Items.plastanium) return 10;
        if(item == Items.oxide) return 10;
        if(item == Items.thorium) return 5;
        if(item == Items.tungsten) return 4;
        if(item == Items.titanium) return 3;
        if(item == Items.silicon) return 2;
        if(item == Items.sporePod) return -10;
        if(item == Items.blastCompound) return -15;
        if(item == Items.pyratite) return -8;
        if(item == Items.scrap) return -4;
        return 0;
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(Stat.abilities, t -> {
            t.row();
            t.add(Core.bundle.get("luckyblock.feed")).wrap().width(320f).left();
        });
    }

    @Override
    public void setBars(){
        super.setBars();
        removeBar("items");
        addBar("luck", (LuckyBuild b) -> new Bar(
            () -> Core.bundle.format("luckyblock.luck", (b.luck > 0 ? "+" : "") + b.luck),
            () -> b.luck >= 0 ? Pal.accent : Pal.remove,
            () -> (b.luck + 100) / 200f));
    }

    public class LuckyBuild extends Building{
        public int luck;
        public float opening = -1f;
        boolean done;

        public void startOpening(){
            if(opening >= 0f || done) return;
            opening = 0f;
            if(!headless) Sounds.click.at(x, y);
        }

        @Override
        public void updateTile(){
            if(opening < 0f) return;
            opening += delta() <= 0f ? Time.delta : delta();
            if(opening >= openDelay && !net.client() && !done){
                done = true;
                Drops.Ctx ctx = new Drops.Ctx(x, y, team, luck);
                Sync.effect(Fx.blockExplosionSmoke, x, y, 0f, glow);
                Sync.effect(Fx.shockwave, x, y, 0f, glow);
                tile.removeNet();
                Drops.roll(pool, ctx);
            }
        }

        @Override
        public void onDestroyed(){
            super.onDestroyed();
            if(!net.client() && !done){
                done = true;
                Drops.Ctx ctx = new Drops.Ctx(x, y, team, luck);
                //等方块彻底移除后再执行
                Time.run(2f, () -> {
                    if(state.isGame()) Drops.roll(pool, ctx);
                });
            }
        }

        @Override
        public boolean acceptItem(Building source, Item item){
            int d = luckOf(item);
            return opening < 0f && ((d > 0 && luck < 100) || (d < 0 && luck > -100));
        }

        @Override
        public void handleItem(Building source, Item item){
            luck = Mathf.clamp(luck + luckOf(item), -100, 100);
            Fx.healBlockFull.at(x, y, block.size, luckOf(item) > 0 ? Pal.accent : Pal.remove);
        }

        @Override
        public int acceptStack(Item item, int amount, Teamc source){
            int d = luckOf(item);
            if(!acceptItem(this, item)) return 0;
            int need = d > 0 ? (100 - luck + d - 1) / d : (luck + 100 - d - 1) / -d;
            return Math.min(amount, need);
        }

        @Override
        public void handleStack(Item item, int amount, Teamc source){
            luck = Mathf.clamp(luck + luckOf(item) * amount, -100, 100);
            Fx.healBlockFull.at(x, y, block.size, luckOf(item) > 0 ? Pal.accent : Pal.remove);
        }

        @Override
        public void buildConfiguration(Table table){
            table.table(Styles.black6, t -> {
                t.margin(8f);
                t.label(() -> Core.bundle.format("luckyblock.luck", (luck > 0 ? "[green]+" : luck < 0 ? "[scarlet]" : "") + luck)).pad(4f);
                t.row();
                t.button(Core.bundle.get("luckyblock.open"), Icon.hammer, Styles.flatt, () -> {
                    configure(0);
                    deselect();
                }).size(180f, 54f);
            });
        }

        @Override
        public void draw(){
            float t = Time.time + id * 13f;
            float pulse = Mathf.absin(t, 9f, 1f);
            float s = block.size * tilesize;

            Draw.z(Layer.block);
            if(opening >= 0f){
                float p = Mathf.clamp(opening / openDelay);
                float shake = p * 1.8f;
                Draw.scl(1f + p * 0.25f);
                Draw.rect(region, x + Mathf.range(shake), y + Mathf.range(shake), Mathf.range(p * 14f));
                Draw.scl();
                Draw.z(Layer.effect);
                Lines.stroke(2f * p, glow);
                Lines.circle(x, y, s * (1.6f - p));
                Fill.light(x, y, 12, s * p, Tmp.c1.set(Color.white).a(p * 0.7f), Tmp.c2.set(glow).a(0f));
            }else{
                Draw.rect(region, x, y);
                Draw.z(Layer.effect);
                Draw.color(glow);
                for(int i = 0; i < 3; i++){
                    float life = ((t + i * 37f) % 80f) / 80f;
                    float ang = i * 120f + ((int)((t + i * 37f) / 80f)) * 77f;
                    Fill.square(x + Angles.trnsx(ang, s * 0.55f), y + Angles.trnsy(ang, s * 0.4f) + life * 5f,
                        Mathf.sin(life * Mathf.PI) * 1.2f, 45f);
                }
            }
            Draw.reset();
            Drawf.light(x, y, s * 2.5f + pulse * 4f, glow, 0.5f);
        }

        @Override
        public byte version(){ return 1; }

        @Override
        public void write(Writes write){
            super.write(write);
            write.i(luck);
            write.f(opening);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            luck = read.i();
            opening = read.f();
        }
    }
}
