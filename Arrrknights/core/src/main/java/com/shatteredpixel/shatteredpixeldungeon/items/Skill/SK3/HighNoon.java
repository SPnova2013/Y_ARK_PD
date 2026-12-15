package com.shatteredpixel.shatteredpixeldungeon.items.Skill.SK3;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.ItsHighNoon;
import com.shatteredpixel.shatteredpixeldungeon.items.Skill.Skill;

public class HighNoon extends Skill {
    @Override
    public void doSkill() {
        Buff.affect(Dungeon.hero, ItsHighNoon.class);
    }
}
