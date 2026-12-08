package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;

public class DebuffLevitate extends Levitation{

    {
        type = buffType.NEGATIVE;
    }
    public static final float DURATION	= 2f;

    @Override
    public boolean attachTo( Char target ) {
        if(target.flying) return false;
        if (super.attachTo( target )) {
            target.paralysed++;
            return true;
        } else {
            return false;
        }
    }

    @Override
    public void detach() {
        super.detach();
        if (target.paralysed > 0)
            target.paralysed--;
    }

}
