package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

public class RhodesSword extends MeleeWeapon {
    {
        image = ItemSpriteSheet.YATO;
        hitSound = Assets.Sounds.HIT_SLASH;
        hitSoundPitch = 1.06f;
        tier = 1;

        bones = false;
    }
    @Override
    public float wepCorrect(){
        return 0.55f;
    }
}
