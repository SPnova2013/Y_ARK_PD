import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.actors.blobs.Alchemy;
import com.shatteredpixel.shatteredpixeldungeon.items.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.*;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.brews.BlizzardBrew;
import com.shatteredpixel.shatteredpixeldungeon.items.potions.exotic.PotionOfSnapFreeze;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.MetalShard;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.*;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.*;
import com.shatteredpixel.shatteredpixeldungeon.items.stones.StoneOfBlink;
import com.shatteredpixel.shatteredpixeldungeon.items.wands.WandOfMagicMissile;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.Dagger;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.NormalMagazine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sungrass;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.watabou.noosa.Image;
import java.util.ArrayList;
import java.util.Arrays;

// Run with :desktop:alchemyChecks. No display or live save is needed.
public class AlchemyChecks {
    private static void check(boolean ok) {
        if (!ok) throw new AssertionError();
    }

    private static void brew(Class<?> type, int cost, int quantity, Item... inputs) {
        ArrayList<Item> items = new ArrayList<>(Arrays.asList(inputs));
        for (Recipe r : Recipe.findRecipes(items)) {
            if (type.isInstance(r.sampleOutput(items))) {
                check(r.cost(items) == cost);
                Item result = r.brew(items);
                check(type.isInstance(result) && result.quantity() == quantity);
                for (Item i : items) check(i.quantity() == 0);
                return;
            }
        }
        throw new AssertionError(type);
    }

    public static void main(String[] args) {
        com.badlogic.gdx.utils.GdxNativesLoader.load();
        com.badlogic.gdx.Gdx.files = new com.badlogic.gdx.backends.lwjgl3.Lwjgl3Files();
        com.watabou.utils.GameSettings.set(new com.badlogic.gdx.backends.lwjgl3.Lwjgl3Preferences(
                com.badlogic.gdx.Gdx.files.local("build/alchemy-checks.xml")));
        Image plus = Icons.PLUS.get();
        Image repeat = Icons.REPEAT.get();
        check(plus.width() == 15 && plus.height() == 15 && repeat.width() == 15 && repeat.height() == 15);
        check(plus.texture == repeat.texture && plus.frame().right <= repeat.frame().left);
        check(new Sungrass.Seed().energyVal() == 2);
        check(new StoneOfBlink().quantity(3).energyVal() == 9);
        check(new ScrollOfUpgrade().energyVal() == 6);
        check(new Dagger().energyVal() == 0);
        check(new PotionOfSnapFreeze().energyVal() == 10);
        check(new ArcaneCatalyst().energyVal() == 8 && new AlchemicalCatalyst().energyVal() == 8);
        brew(ForceCatalyst.class, 9, 1, new Dagger());
        brew(StaffKit.class, 23, 1, new MetalShard());
        brew(StaffKit.class, 23, 1, new WandOfMagicMissile());
        brew(InstantRecharge.class, 13, 2, new WandOfMagicMissile());
        ScrollOfRemoveCurse scroll = new ScrollOfRemoveCurse();
        scroll.anonymize();
        check(Recipe.findRecipes(new ArrayList<>(Arrays.asList(scroll))).size() == 3);
        brew(CurseSolidifying.class, 12, 1, scroll);
        brew(ChaosCatalyst.class, 20, 1, new ForceCatalyst(), new ForceCatalyst());
        brew(AlchemicalCatalyst.class, 1, 1, new PotionOfFrost(), new Sungrass.Seed());
        brew(ArcaneCatalyst.class, 1, 1, new ScrollOfUpgrade(), new StoneOfBlink());
        check(Recipe.findRecipes(new ArrayList<>(Arrays.asList(new MetalShard(), new ArcaneCatalyst()))).isEmpty());
        brew(Alchemize.class, 2, 8, new Sungrass.Seed(), new StoneOfBlink());
        brew(NormalMagazine.class, 2, 1, new StoneOfBlink(), new Sungrass.Seed());
        brew(PotionOfSnapFreeze.class, 4, 1, new PotionOfFrost());
        PotionOfFrost frost = new PotionOfFrost();
        frost.anonymize();
        brew(BlizzardBrew.class, 8, 1, frost);
        Alchemy pot = new Alchemy();
        com.watabou.utils.Bundle legacy = new com.watabou.utils.Bundle();
        legacy.put("length", 3);
        legacy.put("start", 0);
        legacy.put("cur", new int[]{1, 11, 21});
        pot.restoreFromBundle(legacy);
        Dungeon.energy = 2;
        pot.collectLegacyEnergy(1);
        pot.collectLegacyEnergy(1);
        check(Dungeon.energy == 12 && pot.volume == 23);
        pot.collectLegacyEnergy(2);
        check(Dungeon.energy == 32 && pot.volume == 3);
        Dungeon.hero = new Hero();
        Item seeds = new Sungrass.Seed().quantity(3);
        Dungeon.hero.belongings.backpack.items.add(seeds);
        ArrayList<Item> previous = new ArrayList<>(Arrays.asList(
                new Sungrass.Seed().quantity(0), new Sungrass.Seed().quantity(0), new Sungrass.Seed().quantity(0)));
        ArrayList<Item> refill = Recipe.repeatIngredients(previous, Dungeon.hero.belongings.backpack);
        check(refill != null && refill.size() == 3 && new Potion.SeedToPotion().testIngredients(refill));
        check(seeds.quantity() == 3);
        check(seeds.energize(false) && seeds.quantity() == 2 && Dungeon.energy == 34);
        check(Recipe.repeatIngredients(previous, Dungeon.hero.belongings.backpack) == null);
        check(seeds.quantity() == 2);
        check(seeds.energize(true) && Dungeon.energy == 38);
        check(!seeds.energize(true) && Dungeon.energy == 38);
        Item crystals = new Alchemize().quantity(3);
        Dungeon.hero.belongings.backpack.items.add(crystals);
        check(!crystals.energize(false) && crystals.quantity() == 3);
        check(crystals.energize(true) && Dungeon.energy == 39);
        AlchemistsToolkit kit = new AlchemistsToolkit();
        for (int i = 0; i < 6; i++) kit.charge(Dungeon.hero, 1);
        check(kit.availableEnergy() == 3 && kit.consumeEnergy(2) == 0);
        check(kit.consumeEnergy(5) == 4 && kit.availableEnergy() == 0);
        System.out.println("Alchemy checks passed");
    }
}
