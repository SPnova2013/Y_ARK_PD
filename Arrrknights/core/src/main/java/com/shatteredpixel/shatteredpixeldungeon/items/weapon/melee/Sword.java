/*
 * Pixel Dungeon
 * Copyright (C) 2012-2015 Oleg Dolya
 *
 * Shattered Pixel Dungeon
 * Copyright (C) 2014-2021 Evan Debenham
 *
 * This program is free software: you can redistribute it and/or modify
 * it under the terms of the GNU General Public License as published by
 * the Free Software Foundation, either version 3 of the License, or
 * (at your option) any later version.
 *
 * This program is distributed in the hope that it will be useful,
 * but WITHOUT ANY WARRANTY; without even the implied warranty of
 * MERCHANTABILITY or FITNESS FOR A PARTICULAR PURPOSE.  See the
 * GNU General Public License for more details.
 *
 * You should have received a copy of the GNU General Public License
 * along with this program.  If not, see <http://www.gnu.org/licenses/>
 */

package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Paralysis;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Silence;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Weakness;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroAction;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.SandalsOfNature;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.TalismanOfForesight;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTeleportation;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class Sword extends MeleeWeapon {
	
	{
		image = ItemSpriteSheet.SWORD;
		hitSound = Assets.Sounds.HIT_BONK;
		hitSoundPitch = 1f;

		tier = 3;
	}

	//跃浪击: dive in front of the target and strike
	public static final float ABILITY_DAMAGE_MULT = 2f;

	@Override
	public String targetingPrompt() {
		return Messages.get(this, "prompt");
	}

	@Override
	public String abilityInfo() {
		if (levelKnown) {
			return Messages.get(this, "ability_desc",
					Math.round(augment.damageFactor(min()) * ABILITY_DAMAGE_MULT),
					Math.round(augment.damageFactor(max()) * ABILITY_DAMAGE_MULT));
		} else {
			return Messages.get(this, "typical_ability_desc",
					Math.round(min(0) * ABILITY_DAMAGE_MULT),
					Math.round(max(0) * ABILITY_DAMAGE_MULT));
		}
	}

	@Override
	protected void duelistAbility(Hero hero, Integer target) {
		if (target == null) {
			return;
		}

		final Char enemy = Actor.findChar(target);
		if (enemy == null || enemy == hero || !Dungeon.level.heroFOV[target]
				|| hero.isCharmedBy(enemy) || enemy.alignment == Char.Alignment.ALLY) {
			GLog.w(Messages.get(this, "ability_no_target"));
			return;
		}

		//land right in front of it, unless it is already within reach
		final int landing;
		if (Dungeon.level.adjacent(hero.pos, enemy.pos)) {
			landing = -1;
		} else {
			Ballistica path = new Ballistica(hero.pos, enemy.pos, Ballistica.PROJECTILE);
			if (path.collisionPos != enemy.pos) {
				GLog.w(Messages.get(this, "ability_no_target"));
				return;
			}
			landing = path.path.get(path.dist - 1);
			if (!Dungeon.level.passable[landing] || Actor.findChar(landing) != null) {
				GLog.w(Messages.get(this, "ability_no_target"));
				return;
			}
		}

		hero.belongings.abilityWeapon = this;
		beforeAbilityUsed(hero, enemy);

		if (landing >= 0) {
			ScrollOfTeleportation.appear(hero, landing);
			Dungeon.level.occupyCell(hero);
			Dungeon.observe();
			GameScene.updateFog();
			Sample.INSTANCE.play(Assets.Sounds.TELEPORT);
		}

		hero.busy();
		hero.sprite.attack(enemy.pos, new Callback() {
			@Override
			public void call() {
				AttackIndicator.target(enemy);

				if (hero.attack(enemy, ABILITY_DAMAGE_MULT, 0f, Char.INFINITE_ACCURACY)) {
					Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG);
				}
				Invisibility.dispel();

				if (!enemy.isAlive()) {
					MeleeWeapon.onAbilityKill(hero, enemy);
				}
				hero.spendAndNext(hero.attackDelay());
				afterAbilityUsed(hero);
			}
		});
	}

	@Override
	public int proc(Char attacker, Char defender, int damage) {
		if (Dungeon.hero.belongings.getItem(SandalsOfNature.class) != null) {
		if (attacker instanceof Hero && Dungeon.hero.belongings.getItem(SandalsOfNature.class).isEquipped(Dungeon.hero)) {
			if (Random.Int(7) < 3)
				Buff.affect(defender, Weakness.class, 3f);
		}}
		return super.proc(attacker, defender, damage);
	}

	@Override
	public String desc() {
		String info = Messages.get(this, "desc");
		if (Dungeon.hero.belongings.getItem(SandalsOfNature.class) != null) {
		if (Dungeon.hero.belongings.getItem(SandalsOfNature.class).isEquipped(Dungeon.hero))
			info += "\n\n" + Messages.get( Sword.class, "setbouns");}

		return info;
	}

}
