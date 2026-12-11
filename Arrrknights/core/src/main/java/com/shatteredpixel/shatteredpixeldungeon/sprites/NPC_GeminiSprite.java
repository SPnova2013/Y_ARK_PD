package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

public class NPC_GeminiSprite extends MobSprite {
    public NPC_GeminiSprite() {
        super();

        texture( Assets.Sprites.NPC_GEMINI );

        TextureFilm frames = new TextureFilm( texture, texture.width, texture.height );

        idle = new MovieClip.Animation( 2, false );
        idle.frames( frames, 0 );
        run = new MovieClip.Animation( 15, true );
        run.frames( frames, 0 );

        attack = new MovieClip.Animation( 15, false );
        attack.frames( frames, 0 );

        zap = attack.clone();

        die = new MovieClip.Animation( 8, false );
        die.frames( frames, 0 );

        play( idle.clone() );
    }

    @Override
    public void idle() {
        isMoving = false;
        super.idle();
    }
}
