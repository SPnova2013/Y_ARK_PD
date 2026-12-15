package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public class GuerrillaSiegebreaker extends AirborneSoldier{
    @Override
    public int attackProc(Char enemy, int damage) {
        if (Dungeon.level.heraldAlive) {
            damage = Math.round(damage*1.3f);
        }
        return super.attackProc(enemy, damage);
    }
}
