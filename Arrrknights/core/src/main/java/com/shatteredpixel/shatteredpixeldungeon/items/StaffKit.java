package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.ArcaneCatalyst;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MagesStaff;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class StaffKit extends Item {
    private static final String AC_APPLY = "APPLY";
    private static final String AC_RING = "RING";
    private static final float TIME_TO_UPGRADE = 2;

    {
        image = ItemSpriteSheet.KIT;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_APPLY);
        actions.add(AC_RING);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {

        super.execute(hero, action);

        if (action.equals(AC_APPLY)) {
            curUser = hero;
            GameScene.selectItem(itemSelector, WndBag.Mode.WAND, Messages.get(this, "prompt"));
        }
        else  if (action.equals(AC_RING)) {

            curUser = hero;
            if (curUser.belongings.getItem(MagesStaff.class) != null)
            {
                MagesStaff Item = curUser.belongings.getItem(MagesStaff.class);
                StaffKit.this.upgrade_staff(Item);
            }
            else GLog.w( Messages.get(this, "fail_ring") );

        }
    }

    private void upgrade(Wand wand) {

        detach(curUser.belongings.backpack);

        curUser.sprite.centerEmitter().start(Speck.factory(Speck.KIT), 0.05f, 10);
        curUser.spend(TIME_TO_UPGRADE);
        curUser.busy();

        wand.upToStaff(wand.upToStaff());

        curUser.sprite.operate(curUser.pos);
        Sample.INSTANCE.play(Assets.Sounds.EVOKE);
    }

    private void upgrade_staff(MagesStaff Staff) {

        detach(curUser.belongings.backpack);

        curUser.sprite.centerEmitter().start(Speck.factory(Speck.KIT), 0.05f, 10);
        curUser.spend(TIME_TO_UPGRADE);
        curUser.busy();

        Wand wand = Staff.GetWand();
        Staff.upToStaff(wand.upToStaff());

        curUser.sprite.operate(curUser.pos);
        Sample.INSTANCE.play(Assets.Sounds.EVOKE);
    }

    private final WndBag.Listener itemSelector = new WndBag.Listener() {
        @Override
        public void onSelect(Item item) {
            if (item != null) {
                StaffKit.this.upgrade((Wand) item);
            }
        }
    };

    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {

        @Override
        public boolean testIngredients(ArrayList<Item> ingredients) {
            boolean shard = false;
            boolean arcne = false;
            for (Item i : ingredients){
                if (i instanceof MetalShard || i instanceof Wand){
                    shard = true;
                    //if it is a regular or exotic potion
                } else if (i instanceof ArcaneCatalyst) {
                    arcne = true;
                }
            }

            return shard && arcne;
        }

        @Override
        public int cost(ArrayList<Item> ingredients) {
            return 15;
        }

        @Override
        public Item brew(ArrayList<Item> ingredients) {

            for (Item i : ingredients){
                i.quantity(i.quantity()-1);
            }

            return sampleOutput(null);
        }

        @Override
        public Item sampleOutput(ArrayList<Item> ingredients) {
            return new StaffKit();
        }
    }

    @Override
    public boolean isUpgradable() {
        return false;
    }

    @Override
    public boolean isIdentified() {
        return true;
    }
}
