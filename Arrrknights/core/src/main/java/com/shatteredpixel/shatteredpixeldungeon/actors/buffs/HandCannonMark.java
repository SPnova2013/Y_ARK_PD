package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.utils.Bundle;
import com.watabou.utils.Reflection;

public class HandCannonMark extends FlavourBuff implements ActionIndicator.Action {

    public int object = 0;

    private static final String OBJECT    = "object";

    public static final float DURATION = 4f;

    public void set(int object){
        this.object = object;
    }

    @Override
    public boolean attachTo(Char target) {
        ActionIndicator.setAction(this);
        return super.attachTo(target);
    }

    @Override
    public void detach() {
        super.detach();
        ActionIndicator.clearAction(this);
    }

    @Override
    public void storeInBundle( Bundle bundle ) {
        super.storeInBundle( bundle );
        bundle.put( OBJECT, object );
    }

    @Override
    public void restoreFromBundle( Bundle bundle ) {
        super.restoreFromBundle( bundle );
        object = bundle.getInt( OBJECT );
    }

    @Override
    public int icon() {
        return BuffIndicator.MARK;
    }

    @Override
    public float iconFadePercent() {
        return Math.max(0, (DURATION - visualcooldown()) / DURATION);
    }

    @Override
    public String toString() {
        return Messages.get(this, "name");
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc");
    }

    @Override
    public int actionIcon() {
        return HeroIcon.SNIPERS_MARK;
    }
    @Override
    public int indicatorColor() {
        return 0x444444;
    }
    @Override
    public String actionName() {
        return Messages.get(this, "action_name_handcannon");
    }

    @Override
    public void doAction() {
        Hero hero = Dungeon.hero;
        if (hero == null) return;

        SpiritBow bow = Reflection.newInstance(SpiritBow.class);
        if(bow == null) return;

        Char ch = null;
        if(object != -1){
             ch = (Char) Actor.findById(object);
            if (ch == null) return;
        }else{
            float closestDist = Float.MAX_VALUE;
            for (Char c : Actor.chars()){
                float curDist = Dungeon.level.trueDistance(target.pos, c.pos);
                if (c.invisible > 0) curDist += 1000;
                Ballistica bolt = new Ballistica(target.pos, c.pos, Ballistica.PROJECTILE);
                if (bolt.collisionPos == c.pos && curDist < closestDist && c != target){
                    ch = c;
                    closestDist = curDist;
                }
            }
            if (ch == null) return;
        }
        SpiritBow.SpiritArrow arrow = bow.knockArrow();
        if (arrow == null) return;

        int cell = QuickSlotButton.autoAim(ch, arrow);
        if (cell == -1) return;

        arrow.cast(hero, cell);
        detach();
    }
}
