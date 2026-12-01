package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Amok;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Corruption;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Cripple;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Terror;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Vulnerable;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.sprites.KarmicSpireSprite;

public class KarmicSpire extends Mob {

    public static final int AURA_RANGE = 2;

    {
        spriteClass = KarmicSpireSprite.class;

        alignment = Alignment.ALLY;
        state = PASSIVE;

        properties.add(Property.IMMOVABLE);
        properties.add(Property.INORGANIC);

        EXP = 0;
        lootChance = 0f;

        immunities.add(Corruption.class);
        immunities.add(Amok.class);
        immunities.add(Terror.class);
        immunities.add(Paralysis.class);
    }

    public KarmicSpire() {
        super();
        HT = HP = Math.max(1, Dungeon.depth * 5);
    }

    public void applyAura() {
        if (Dungeon.level == null) {
            return;
        }
        for (Char ch : Actor.chars()) {
            if (ch != null
                    && ch.isAlive()
                    && ch.alignment == Alignment.ENEMY
                    && Dungeon.level.distance(pos, ch.pos) <= AURA_RANGE) {
                Buff.prolong(ch, Cripple.class, 2f);
                Buff.prolong(ch, Vulnerable.class, 2f);
            }
        }
    }

    @Override
    protected boolean act() {
        applyAura();
        spend(TICK);
        return true;
    }

    @Override
    public boolean canInteract(Char c) {
        return false;
    }

    @Override
    protected boolean getCloser(int target) {
        return false;
    }

    @Override
    protected boolean getFurther(int target) {
        return false;
    }

    @Override
    protected boolean canAttack(Char enemy) {
        return false;
    }

    @Override
    public int attackSkill(Char target) {
        return 0;
    }

    @Override
    public int damageRoll() {
        return 0;
    }
}
