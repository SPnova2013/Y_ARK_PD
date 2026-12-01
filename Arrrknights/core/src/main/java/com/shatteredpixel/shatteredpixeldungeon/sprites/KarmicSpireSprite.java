package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.effects.MagicMissile;
import com.watabou.noosa.TextureFilm;
import com.watabou.noosa.tweeners.AlphaTweener;

public class KarmicSpireSprite extends MobSprite {

    public KarmicSpireSprite() {
        super();

        texture(Assets.Sprites.KARMIC_SPIRE);

        TextureFilm frames = new TextureFilm(texture, 36, 36);

        idle = new Animation(1, true);
        idle.frames(frames, 0);

        run = idle.clone();
        attack = idle.clone();
        die = idle.clone();

        shadowWidth = 1.0f;
        shadowHeight = 0.25f;

        play(idle);
    }

    @Override
    public void turnTo(int from, int to) {
        // 尖塔不转向
    }

    @Override
    public void die() {
        super.die();
        play(idle, true);
        emitter().burst(MagicMissile.WardParticle.UP, 8);
        if (parent != null) {
            parent.add(new AlphaTweener(this, 0, 0.8f) {
                @Override
                protected void onComplete() {
                    KarmicSpireSprite.this.killAndErase();
                    parent.erase(this);
                }
            });
        } else {
            killAndErase();
        }
    }
}
