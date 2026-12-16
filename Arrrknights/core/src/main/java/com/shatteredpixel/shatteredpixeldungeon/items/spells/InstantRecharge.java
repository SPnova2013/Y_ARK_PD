package com.shatteredpixel.shatteredpixeldungeon.items.spells;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.Wand;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

import java.util.ArrayList;

public class InstantRecharge extends Spell {
    private static ItemSprite.Glowing COL = new ItemSprite.Glowing( 0x0FF0FF );
    {
        image = ItemSpriteSheet.MAGIC_ARMOR;
    }

    @Override
    public ItemSprite.Glowing glowing() {
        return COL;
    }

    @Override
    protected void onCast(Hero hero) {
        Sample.INSTANCE.play(Assets.Sounds.READ, 1.33f, 1.65f);
        for (Wand.Charger c : hero.buffs(Wand.Charger.class)){
                c.gainCharge(99f);
        }
        hero.sprite.operate(hero.pos);
        hero.spendAndNext(1f);

        this.detach(hero.belongings.backpack);
    }



    @Override
    public int value() {
        //prices of ingredients, divided by output quantity
        return Math.round(quantity * ((5 + 40) / 8f));
    }

    public static class Recipe extends com.shatteredpixel.shatteredpixeldungeon.items.Recipe {

        @Override
        public boolean testIngredients(ArrayList<Item> ingredients) {
            if (ingredients.size() != 1) return false;
            Item item = ingredients.get(0);
            return item instanceof Wand;
        }

        @Override
        public int cost(ArrayList<Item> ingredients) {
            return 5 + CATALYST_ENERGY;
        }

        @Override
        public Item brew(ArrayList<Item> ingredients) {
            if (!testIngredients(ingredients)) return null;

            for (Item i : ingredients){
                i.quantity(i.quantity()-1);
            }

            return sampleOutput(null);
        }

        @Override
        public Item sampleOutput(ArrayList<Item> ingredients) {
            return new InstantRecharge().quantity(2);
        }
    }
}
