package com.shatteredpixel.shatteredpixeldungeon.effects.coversprite;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

public class HandCannonFlash extends CoverSprite {
    public HandCannonFlash() {
        super();

        texture(Assets.Sprites.HAND_CANNON_FLASH);

        TextureFilm frames = new TextureFilm(texture, 54, 54);

        defaultAnim = new Animation(24, false);
        defaultAnim.frames(frames, 0, 1, 2, 3);

        origin.set(54 / 2f, 54 / 2f);

        play(defaultAnim);
    }
}
