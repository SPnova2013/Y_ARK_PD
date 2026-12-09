package com.shatteredpixel.shatteredpixeldungeon.effects.coversprite;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

public class HandCannonBlast extends CoverSprite {
    public HandCannonBlast() {
        super();

        texture(Assets.Sprites.HAND_CANNON_BLAST);

        TextureFilm frames = new TextureFilm(texture, 36, 36);

        defaultAnim = new Animation(24, false);
        defaultAnim.frames(frames, 0, 1, 2, 3, 4, 5);

        origin.set(36 / 2f, 36 / 2f);

        play(defaultAnim);
    }
}
