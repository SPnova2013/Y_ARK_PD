package com.shatteredpixel.shatteredpixeldungeon.items.weapon.enchantments;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Hunger;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.Weapon;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;

public class Overeating extends Weapon.Enchantment {

    private static ItemSprite.Glowing BLACK = new ItemSprite.Glowing( 0x00000F );

    @Override
    public int proc(Weapon weapon, Char attacker, Char defender, int damage ) {

        if (attacker instanceof Hero) {

                Hunger hunger = Buff.affect(attacker, Hunger.class);

                if (!hunger.isStarving()) {
                    hunger.affectHunger(  -4 );
                }
                else {
                    Dungeon.hero.damage(Math.max(1,(int)(20*Dungeon.hero.HT/1000f)),this);
                }
            damage *= 1.25f;
        }

        return damage;
    }

    @Override
    public ItemSprite.Glowing glowing() {
        return BLACK;
    }

}
