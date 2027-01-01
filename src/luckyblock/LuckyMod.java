package luckyblock;

import arc.*;
import arc.math.*;
import mindustry.game.EventType.*;
import mindustry.gen.*;
import mindustry.mod.*;
import mindustry.world.*;

import static mindustry.Vars.*;

public class LuckyMod extends Mod{

    public LuckyMod(){
        Events.on(ClientLoadEvent.class, e ->
            ui.settings.addCategory(Core.bundle.get("luckyblock.settings"), Icon.box, t -> {
                t.checkPref("luckyblock-airdrop", true);
                t.sliderPref("luckyblock-airdrop-every", 5, 1, 20, 1, i -> i + " 波");
            }));

        // 像素工厂版“自然生成”：每隔几波，在核心附近空投一个野生幸运方块
        Events.on(WaveEvent.class, e -> {
            if(net.client() || state.rules.pvp || !Core.settings.getBool("luckyblock-airdrop", true)) return;
            if(state.wave % Math.max(1, Core.settings.getInt("luckyblock-airdrop-every", 5)) != 0) return;
            airdrop();
        });
    }

    public static boolean airdrop(){
        mindustry.game.Team team = state.rules.defaultTeam;
        mindustry.world.blocks.storage.CoreBlock.CoreBuild core = team.core();
        if(core == null) return false;
        LuckyBlock[] pool = {LuckyContent.lucky, LuckyContent.lucky, LuckyContent.lucky, LuckyContent.resource, LuckyContent.weather, LuckyContent.power};
        for(int i = 0; i < 80; i++){
            Tile t = world.tile(core.tile.x + Mathf.range(14), core.tile.y + Mathf.range(14));
            if(!Drops.open(t) || t.floor().isLiquid) continue;
            LuckyBlock block = pool[Mathf.random(pool.length - 1)];
            t.setNet(block, team, 0);
            if(t.build instanceof LuckyBlock.LuckyBuild) ((LuckyBlock.LuckyBuild)t.build).luck = Mathf.range(40);
            Sync.effect(mindustry.content.Fx.spawnShockwave, t.worldx(), t.worldy(), 0f, block.glow);
            Sync.label("[gold]空投幸运方块！", 5f, t.worldx(), t.worldy() + 8f);
            return true;
        }
        return false;
    }

    @Override
    public void loadContent(){
        LuckyContent.load();
    }
}
