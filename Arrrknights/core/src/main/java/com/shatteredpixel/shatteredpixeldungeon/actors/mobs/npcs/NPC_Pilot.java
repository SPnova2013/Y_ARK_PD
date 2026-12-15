package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NPC_PilotSprite;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndPilot;
import com.watabou.noosa.Game;
import com.watabou.utils.Callback;

public class NPC_Pilot extends NPC {
    {
        spriteClass = NPC_PilotSprite.class;
        properties.add(Char.Property.IMMOVABLE);
        properties.add(Property.NPC);
    }

    @Override
    public int defenseSkill(Char enemy) {
        return INFINITE_EVASION;
    }

    @Override
    public void damage(int dmg, Object src) {
    }

    @Override
    public boolean interact(Char c) {
        sprite.turnTo(pos, c.pos);
        Game.runOnRenderThread(new Callback() {
            @Override
            public void call() {
                GameScene.show( new WndPilot() );
            }
        });
        return true;
    }

    public static void spawn(Level level, int ppos) {
        NPC_Pilot PP = new NPC_Pilot();
        do {
            PP.pos = ppos;
        } while (PP.pos == -1);
        level.mobs.add(PP);
    }
}
