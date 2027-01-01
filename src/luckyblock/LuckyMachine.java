package luckyblock;

import arc.*;
import arc.graphics.*;
import arc.graphics.g2d.*;
import arc.math.*;
import arc.util.io.*;
import mindustry.content.*;
import mindustry.gen.*;
import mindustry.type.*;
import mindustry.graphics.*;
import mindustry.ui.*;
import mindustry.world.*;
import mindustry.world.meta.*;

import static mindustry.Vars.*;

/** 幸运抽奖机：消耗电力与材料，周期性地从掉落表中抽奖，实现“自动化开箱”。 */
public class LuckyMachine extends Block{
    public float spinTime = 60f * 20f;
    public String[] pools = {"general", "resource", "factory"};

    public LuckyMachine(String name){
        super(name);
        update = true;
        solid = true;
        destructible = true;
        hasItems = true;
        hasPower = true;
        itemCapacity = 40;
        buildVisibility = BuildVisibility.shown;
        category = Category.effect;
        alwaysUnlocked = true;
        ambientSound = Sounds.loopMachine;
    }

    @Override
    public void setStats(){
        super.setStats();
        stats.add(Stat.productionTime, spinTime / 60f, StatUnit.seconds);
    }

    @Override
    public void setBars(){
        super.setBars();
        addBar("progress", (MachineBuild b) -> new Bar(
            () -> Core.bundle.get("luckyblock.spin"), () -> Pal.accent, () -> b.progress));
    }

    public class MachineBuild extends Building{
        public float progress, spin;

        @Override
        public void updateTile(){
            if(efficiency > 0){
                progress += edelta() / spinTime;
                spin += edelta() * (2f + progress * 12f);
            }
            if(progress >= 1f){
                progress %= 1f;
                consume();
                if(!net.client()){
                    //出货口在机器上方
                    Drops.roll(pools[Mathf.random(pools.length - 1)],
                        new Drops.Ctx(x, y + (block.size + 3) * tilesize, team, 10));
                    Sync.effect(Fx.shockwave, x, y, 0f, Color.valueOf("ffd54a"));
                }
            }
        }

        @Override
        public void draw(){
            super.draw();
            Draw.z(Layer.blockOver);
            Color[] colors = {Color.valueOf("ff5d5d"), Color.valueOf("ffd54a"), Color.valueOf("6be675"), Color.valueOf("6fb7ff")};
            for(int i = 0; i < 8; i++){
                Draw.color(colors[i % 4]);
                float a = spin + i * 45f;
                Fill.circle(x + Angles.trnsx(a, 6.5f), y + Angles.trnsy(a, 6.5f), 1.3f);
            }
            Draw.reset();
        }

        @Override
        public void write(Writes write){
            super.write(write);
            write.f(progress);
        }

        @Override
        public void read(Reads read, byte revision){
            super.read(read, revision);
            progress = read.f();
        }
    }
}
