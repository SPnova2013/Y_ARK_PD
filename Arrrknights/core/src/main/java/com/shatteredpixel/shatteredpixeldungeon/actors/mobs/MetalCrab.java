package com.shatteredpixel.shatteredpixeldungeon.actors.mobs;

import com.shatteredpixel.shatteredpixeldungeon.Challenges;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Bleeding;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Poison;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Roots;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silence;
import com.shatteredpixel.shatteredpixeldungeon.sprites.Metal_CrabSprite;

public class MetalCrab extends Mob{
    {
        spriteClass = Metal_CrabSprite.class;

        HP = HT = 140;
        damageMax = 52;
        damageMin = 40;
        drMax = 32;
        drMin = 0;
        attackSkill = 38;
        defenseSkill = 0;

        maxLvl = 35;
        EXP = 19;
        immunities.add(Silence.class);
        immunities.add(Poison.class);
        immunities.add(Bleeding.class);
        immunities.add(Roots.class);
        properties.add(Property.INFECTED);
    }
    @Override
    public int attackProc(Char enemy, int damage) {
        float bufftime = 1f;
        if (Dungeon.isChallenged(Challenges.TACTICAL_UPGRADE)) bufftime = 3f;
        Buff.affect(enemy, Roots.class, bufftime);
        return super.attackProc(enemy, damage);
    }
}
