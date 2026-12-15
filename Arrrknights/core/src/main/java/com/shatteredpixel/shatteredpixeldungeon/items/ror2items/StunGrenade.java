package com.shatteredpixel.shatteredpixeldungeon.items.ror2items;

import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class StunGrenade extends ROR2item{
    {
        tier = 1;
        image = ItemSpriteSheet.STUN_GRENADE;
    }
    //no effect here, see Char.attack

    @Override
    protected ROR2item.ROR2itemBuff passiveBuff() {
        return new StunGrenadeBuff();
    }

    public class StunGrenadeBuff extends ROR2itemBuff{}
}
