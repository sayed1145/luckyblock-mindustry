package luckyblock;

import arc.graphics.Color;
import arc.math.geom.Position;
import mindustry.entities.Effect;
import mindustry.entities.bullet.BulletType;
import mindustry.gen.Call;

import static mindustry.Vars.*;

/**
 * Call.effect / Call.label / Call.createBullet 这类方法只会发送给联机客户端，
 * 不会在本机执行。这里统一做“本机执行 + 同步客户端”，单机与联机都能看到。
 */
public class Sync{
    public static void effect(Effect e, float x, float y, float rotation, Color color){
        if(!headless) e.at(x, y, rotation, color);
        if(net.server()) Call.effect(e, x, y, rotation, color);
    }

    public static void effect(Effect e, float x, float y, float rotation, Color color, Position data){
        if(!headless) e.at(x, y, rotation, color, data);
        if(net.server()) Call.effect(e, x, y, rotation, color, data);
    }

    public static void label(String text, float seconds, float x, float y){
        if(!headless) ui.showLabel(text, -1, seconds, x, y, 1 | 2 | 16);
        if(net.server()) Call.label(text, seconds, x, y);
    }

    public static void bullet(BulletType type, mindustry.game.Team team, float x, float y, float angle, float velocity){
        BulletType.createBullet(type, team, x, y, angle, type.damage, velocity, 1f);
        if(net.server()) Call.createBullet(type, team, x, y, angle, type.damage, velocity, 1f);
    }
}
