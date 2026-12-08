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

package com.shatteredpixel.shatteredpixeldungeon.items;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Buff;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.MagicImmune;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.AttackIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.BArray;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;

abstract public class KindOfWeapon extends EquipableItem {
	
	protected static final float TIME_TO_EQUIP = 1f;

	protected String hitSound = Assets.Sounds.HIT;
	protected float hitSoundPitch = 1f;
	
	@Override
	public boolean isEquipped( Hero hero ) {
		return hero.belongings.weapon == this
				|| hero.belongings.secondWep == this
				|| hero.belongings.stashedWeapon == this;
	}
	
	@Override
	public boolean doEquip( final Hero hero ) {

		if (hero.subClassSet.contains(HeroSubClass.INQUISITOR)
				&& hero.belongings.weapon != null) {

			if (hero.belongings.secondWep == null) {
				// 副手空着时直接装备到副武器槽
				return equipIntoSlot(hero, true);
			}

			// 主副手都已装备时，弹窗选择要替换哪一件
			final KindOfWeapon primary = hero.belongings.weapon;
			final KindOfWeapon secondary = hero.belongings.secondWep;
			GameScene.show(new WndOptions(
					Messages.get(KindOfWeapon.class, "unequip_title"),
					Messages.get(KindOfWeapon.class, "unequip_message"),
					Messages.titleCase(primary.toString()),
					Messages.titleCase(secondary.toString())) {
				@Override
				protected void onSelect(int index) {
					int slot = Dungeon.quickslot.getSlot(KindOfWeapon.this);
					detachAll(hero.belongings.backpack);
					KindOfWeapon toReplace = (index == 0) ? primary : secondary;
					if (toReplace.doUnequip(hero, true, false)) {
						equipIntoSlot(hero, index == 1);
					} else {
						collect(hero.belongings.backpack);
					}
					if (slot != -1) {
						Dungeon.quickslot.setSlot(slot, KindOfWeapon.this);
					}
					updateQuickslot();
				}
			});
			return false;
		}

		detachAll( hero.belongings.backpack );

		//remember what is being taken off before the unequip clears it
		KindOfWeapon previous = hero.belongings.weapon;
		
		if (hero.belongings.weapon == null || hero.belongings.weapon.doUnequip( hero, true )) {
			
			hero.belongings.weapon = this;
			Dungeon.quickslot.followWeapon( previous, this );
			finishEquip( hero );
			return true;
			
		} else {
			
			collect( hero.belongings.backpack );
			return false;
		}
	}

	private boolean equipIntoSlot( Hero hero, boolean secondary ) {
		detachAll( hero.belongings.backpack );
		if (secondary) {
			hero.belongings.secondWep = this;
		} else {
			KindOfWeapon previous = hero.belongings.weapon;
			hero.belongings.weapon = this;
			Dungeon.quickslot.followWeapon( previous, this );
		}
		finishEquip( hero );
		return true;
	}

	private void finishEquip( Hero hero ) {
		activate( hero );
		Talent.onItemEquipped(hero, this);
		updateQuickslot();

		MeleeWeapon.Charger charger = hero.buff(MeleeWeapon.Charger.class);
		if (charger != null && hero.subClassSet.contains(HeroSubClass.INQUISITOR)
				&& (ActionIndicator.action == null || ActionIndicator.action == charger)) {
			ActionIndicator.setAction(charger);
		}
		AttackIndicator.updateState();

		cursedKnown = true;
		if (cursed) {
			equipCursed( hero );
			GLog.n( Messages.get(KindOfWeapon.class, "equip_cursed") );
		}

		if (hero.hasTalent(Talent.SWIFT_EQUIP)){
			Talent.SwiftEquipCooldown cd = hero.buff(Talent.SwiftEquipCooldown.class);
			if (cd == null){
				Talent.SwiftEquipCooldown newCd = Buff.affect(hero, Talent.SwiftEquipCooldown.class, 20f);
				newCd.secondUse = hero.pointsInTalent(Talent.SWIFT_EQUIP) == 2;
			} else if (cd.hasSecondUse()){
				cd.secondUse = false;
			} else {
				hero.spendAndNext( TIME_TO_EQUIP );
			}
		} else {
			hero.spendAndNext( TIME_TO_EQUIP );
		}
	}

	@Override
	public boolean doUnequip( Hero hero, boolean collect, boolean single ) {
		boolean wasSecondary = hero.belongings.secondWep == this;
		if (wasSecondary) {
			if (cursed && hero.buff(MagicImmune.class) == null) {
				GLog.w(Messages.get(EquipableItem.class, "unequip_cursed"));
				return false;
			}
			// 先释放副手槽，还原这 1 格背包容量，确保卸下后能正常放回背包
			hero.belongings.secondWep = null;
		}

		if (super.doUnequip( hero, collect, single )) {
			if (!wasSecondary && hero.belongings.weapon == this) {
				hero.belongings.weapon = null;
			}
			MeleeWeapon.Charger charger = hero.buff(MeleeWeapon.Charger.class);
			if (charger != null && hero.subClassSet.contains(HeroSubClass.INQUISITOR)
					&& (ActionIndicator.action == null || ActionIndicator.action == charger)) {
				ActionIndicator.setAction(charger);
			}
			AttackIndicator.updateState();
			return true;

		} else {
			if (wasSecondary) {
				hero.belongings.secondWep = this;
			}
			return false;

		}
	}

	public int min(){
		return min(buffedLvl());
	}

	public int max(){
		return max(buffedLvl());
	}

	abstract public int min(int lvl);
	abstract public int max(int lvl);

	public int damageRoll( Char owner ) {
		return Random.NormalIntRange( min(), max() );
	}
	
	public float accuracyFactor( Char owner ) {
		return 1f;
	}
	
	public float speedFactor( Char owner ) {
		return 1f;
	}

	public int reachFactor( Char owner ){
		return 1;
	}
	
	public boolean canReach( Char owner, int target){
		if (Dungeon.level.distance( owner.pos, target ) > reachFactor(owner)){
			return false;
		} else {
			boolean[] passable = BArray.not(Dungeon.level.solid, null);
			for (Char ch : Actor.chars()) {
				if (ch != owner) passable[ch.pos] = false;
			}
			
			PathFinder.buildDistanceMap(target, passable, reachFactor(owner));
			
			return PathFinder.distance[owner.pos] <= reachFactor(owner);
		}
	}

	//overridden by weapons whose attacks can count as spell (magic) damage.
	//Char#damageTypeOf uses this to resolve resistances, immunities and the magic damage feedback,
	//so a "damage type becomes spell damage" effect can be reused by any weapon.
	public boolean dealsSpellDamage( Char owner ){
		return false;
	}

	//overridden by weapons whose attacks can count as true damage, i.e. ignoring armor,
	//resistances, immunities and shields. see Char#dealsTrueDamageNow
	public boolean dealsTrueDamage( Char owner, Char target ){
		return false;
	}

	public int defenseFactor( Char owner ) {
		return 0;
	}
	
	//called once for every swing of the equipped weapon, whether it connects or not.
	//weapons that count attacks rather than hits should build their effect here.
	public void onSwing( Char owner, Char enemy ) {
	}

	public int proc( Char attacker, Char defender, int damage ) {
		return damage;
	}

	public void hitSound( float pitch ){
		Sample.INSTANCE.play(hitSound, 1, pitch * hitSoundPitch);
	}
	
}
