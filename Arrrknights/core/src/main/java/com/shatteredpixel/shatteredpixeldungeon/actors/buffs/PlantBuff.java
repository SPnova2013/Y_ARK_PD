package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

public abstract class PlantBuff extends Buff {
    @Override
    public boolean act() {
        spend(TICK);
        return true;
    }
}