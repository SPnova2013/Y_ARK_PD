package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Generator;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfAbsinthe;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfAngelina;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfBreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfCorrupting;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfGreyy;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfLeaf;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfLena;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfMayer;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfMudrock;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfPodenco;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfPurgatory;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfShining;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfSkyfire;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfSnowsant;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfSussurro;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfSuzuran;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfTime;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfVigna;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SP.StaffOfWeedy;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SSP.StaffOfConcept;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SSP.StaffOfMageHand;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SSP.StaffOfTwinTurbo;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SSP.StaffOfValstrax;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.SSP.StaffOfVision;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NPC_MomoiSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;
import java.util.Arrays;

public class NPC_Momoi extends NPC {

    {
        spriteClass = NPC_MomoiSprite.class;
        properties.add(Char.Property.IMMOVABLE);
        properties.add(Property.NPC);
    }

    private static final Class<?>[] EXTRA_STAFFS = new Class<?>[]{
            // SP
            StaffOfAbsinthe.class,
            StaffOfAngelina.class,
            StaffOfBreeze.class,
            StaffOfCorrupting.class,
            StaffOfGreyy.class,
            StaffOfLeaf.class,
            StaffOfLena.class,
            StaffOfMayer.class,
            StaffOfMudrock.class,
            StaffOfPodenco.class,
            StaffOfPurgatory.class,
            StaffOfShining.class,
            StaffOfSkyfire.class,
            StaffOfSnowsant.class,
            StaffOfSussurro.class,
            StaffOfSuzuran.class,
            StaffOfTime.class,
            StaffOfVigna.class,
            StaffOfWeedy.class,
            // SSP
            StaffOfConcept.class,
            StaffOfMageHand.class,
            StaffOfTwinTurbo.class,
            StaffOfValstrax.class,
            StaffOfVision.class
    };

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

        if (!Statistics.momoiRewarded) {
            sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "say"));
            Statistics.momoiRewarded = true;
            Item gift = createRandomGift();
            gift.identify();
            if (gift != null) {
                if (gift.collect()) {
                    GameScene.pickUp(gift, Dungeon.hero.pos);
                    Sample.INSTANCE.play(Assets.Sounds.ITEM);
                    GLog.i(Messages.get(Hero.class, "you_now_have", gift.name()));
                } else {
                    Dungeon.level.drop(gift, Dungeon.hero.pos).sprite.drop();
                }
            }
        }else{
            sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "say_no"));
        }
        return true;
    }

    private Item createRandomGift() {
        Class<?> chosenClass;
        if (Random.Int(2) == 0) {
            ArrayList<Class<?>> weapons = new ArrayList<>();
            for (Generator.Category tier : Generator.wepTiers) {
                weapons.addAll(Arrays.asList(tier.classes));
            }
            chosenClass = Random.element(weapons);
        } else {
            ArrayList<Class<?>> wands = new ArrayList<>(Arrays.asList(Generator.Category.WAND.classes));
            wands.addAll(Arrays.asList(EXTRA_STAFFS));
            chosenClass = Random.element(wands);
        }

        if (chosenClass == null) {
            return null;
        }
        Item item = (Item) Reflection.newInstance(chosenClass);
        return item != null ? item.random() : null;
    }

    public static void spawn(Level level, int ppos) {
        NPC_Momoi momoi = new NPC_Momoi();
        do {
            momoi.pos = ppos;
        } while (momoi.pos == -1);
        level.mobs.add(momoi);
    }
}
