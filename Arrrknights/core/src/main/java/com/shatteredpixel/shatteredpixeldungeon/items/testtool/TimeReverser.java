package com.shatteredpixel.shatteredpixeldungeon.items.testtool;

import static com.shatteredpixel.shatteredpixeldungeon.actors.Actor.TICK;

import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;

import java.util.ArrayList;

public class TimeReverser extends ChallengeItem {
    {
        image = ItemSpriteSheet.ARTIFACT_HOURGLASS;
        defaultAction = AC_REVERSE_TIME;
    }
    private static final String AC_REVERSE_TIME = "reverse_time";

    @Override
    public ArrayList<String> actions(Hero hero ) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_REVERSE_TIME);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action ) {
        super.execute(hero, action);
        if(action.equals(AC_REVERSE_TIME)){
            hero.spend(-10f*TICK);
            GameScene.flash(0x4c006699);
        }
    }
}
