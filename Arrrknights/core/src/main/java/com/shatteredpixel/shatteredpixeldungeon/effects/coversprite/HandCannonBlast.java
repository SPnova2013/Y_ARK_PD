package com.shatteredpixel.shatteredpixeldungeon.effects.coversprite;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.TextureFilm;

public class HandCannonBlast extends CoverSprite {

    // blast_unit 点满（+4）时的缩放倍率，方便随时微调手感
    public static float MAX_BLAST_SCALE = 2.0f;

    public HandCannonBlast() {
        super();

        texture(Assets.Sprites.HAND_CANNON_BLAST);

        TextureFilm frames = new TextureFilm(texture, 36, 36);

        defaultAnim = new Animation(24, false);
        defaultAnim.frames(frames, 0, 1, 2, 3, 4, 5);

        origin.set(36 / 2f, 36 / 2f);

        play(defaultAnim);
    }

    public static void playAt(int cell, float scaleFactor) {
        HandCannonBlast blast = new HandCannonBlast();
        // 先按原始尺寸算出居中坐标，再绕中心 origin 缩放，避免放大后中心偏移
        blast.scale.set(1f);
        blast.centerAndPlay(cell);
        blast.scale.set(scaleFactor);
    }
}
