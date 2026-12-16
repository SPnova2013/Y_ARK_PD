package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.watabou.noosa.audio.Sample;

public class EnergyCrystal extends Item {

	{
		image = ItemSpriteSheet.ENERGY_CRYSTAL;
		stackable = true;
	}

	@Override
	public ItemSprite.Glowing glowing() {
		return image == ItemSpriteSheet.SHARD ? new ItemSprite.Glowing(0x44CCFF) : null;
	}

	@Override
	public boolean doPickUp(Hero hero) {
		Dungeon.energy += quantity;
		GameScene.pickUp(this, hero.pos);
		hero.sprite.showStatus(0x44CCFF, "%+d", quantity);
		hero.spendAndNext(TIME_TO_PICK_UP);
		Sample.INSTANCE.play(Assets.Sounds.GOLD);
		return true;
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
