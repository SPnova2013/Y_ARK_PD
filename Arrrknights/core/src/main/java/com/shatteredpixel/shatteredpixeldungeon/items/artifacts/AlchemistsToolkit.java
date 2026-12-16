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

package com.shatteredpixel.shatteredpixeldungeon.items.artifacts;

import static com.shatteredpixel.shatteredpixeldungeon.items.ror2items.LightFluxPauldron.LFPChargeMultiplier;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.shatteredpixel.shatteredpixeldungeon.items.rings.RingOfEnergy;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Game;
import com.watabou.utils.Bundle;

import java.util.ArrayList;

public class AlchemistsToolkit extends Artifact {

	{
		image = ItemSpriteSheet.ARTIFACT_TOOLKIT;
		defaultAction = AC_BREW;

		levelCap = 10;
		
		charge = 0;
		partialCharge = 0;
		chargeCap = 100;
	}

	public static final String AC_ENERGIZE = "ENERGIZE";
	public static final String AC_BREW = "BREW";
	
	
	private boolean alchemyReady = false;

	@Override
	public ArrayList<String> actions( Hero hero ) {
		ArrayList<String> actions = super.actions( hero );
		if (isEquipped( hero ) && !cursed)
			actions.add(AC_BREW);
		if (isEquipped(hero) && !cursed && level() < levelCap) actions.add(AC_ENERGIZE);
		return actions;
	}

	@Override
	public void execute(Hero hero, String action ) {

		super.execute(hero, action);

		if (action.equals(AC_ENERGIZE) && isEquipped(hero) && !cursed && level() < levelCap) {
			if (Dungeon.energy < 6) {
				GLog.w(Messages.get(this, "need_energy"));
				return;
			}
			GameScene.show(new WndOptions(name(), Messages.get(this, "upgrade_hint"),
					Messages.get(this, "ac_energize"), Messages.get(this, "cancel")) {
				@Override
				protected void onSelect(int index) {
					if (index == 0 && Dungeon.energy >= 6 && level() < levelCap) {
						Dungeon.energy -= 6;
						upgrade();
						updateQuickslot();
					}
				}
			});
		} else if (action.equals(AC_BREW)){
			if (!isEquipped(hero))                                          GLog.i( Messages.get(this, "need_to_equip") );
			else if (cursed)                                                GLog.w( Messages.get(this, "cursed") );
			else if (!alchemyReady)                                         GLog.i( Messages.get(this, "not_ready") );
			else if (hero.visibleEnemies() > hero.mindVisionEnemies.size()) GLog.i( Messages.get(this, "enemy_near") );
			else {
				
				AlchemyScene.setToolkit(this);
				Game.switchScene(AlchemyScene.class);
			}
			
		}
	}

	@Override
	protected ArtifactBuff passiveBuff() {
		return new kitEnergy();
	}
	
	@Override
	public void charge(Hero target, float amount) {
		if (charge < chargeCap){
			partialCharge += 0.5f*amount;
			if (partialCharge >= 1){
				partialCharge--;
				charge++;
				updateQuickslot();
			}
		}
	}
	
	public int availableEnergy() {
		return charge;
	}

	public int consumeEnergy(int amount) {
		int used = Math.min(amount, charge);
		charge -= used;
		updateQuickslot();
		return amount - used;
	}

	@Override
	public String desc() {
		String result = Messages.get(this, "desc");

		if (isEquipped(Dungeon.hero)) {
			if (cursed)             result += "\n\n" + Messages.get(this, "desc_cursed");
			else if (!alchemyReady) result += "\n\n" + Messages.get(this, "desc_warming");
			else                    result += "\n\n" + Messages.get(this, "desc_hint");
		}
		
		return result;
	}
	
	@Override
	public boolean doEquip(Hero hero) {
		if (super.doEquip(hero)){
			alchemyReady = false;
			return true;
		} else {
			return false;
		}
	}
	
	private static final String READY = "ready";
	
	@Override
	public void storeInBundle(Bundle bundle) {
		super.storeInBundle(bundle);
		bundle.put(READY, alchemyReady);
	}
	
	@Override
	public void restoreFromBundle(Bundle bundle) {
		super.restoreFromBundle(bundle);
		alchemyReady = bundle.getBoolean(READY);
	}
	
	public class kitEnergy extends ArtifactBuff {
		
		public void gainCharge(float levelPortion) {
			alchemyReady = true;
			
			if (cursed) return;
			
			if (charge < chargeCap) {
				
				float chargeGain = (2 + level()) * levelPortion;
				chargeGain *= RingOfEnergy.artifactChargeMultiplier(target)*LFPChargeMultiplier();
				partialCharge += chargeGain;
				
				// Keep fractional energy for the next experience gain.
				while (partialCharge >= 1) {
					charge++;
					partialCharge -= 1;
					
					if (charge == chargeCap){
						GLog.p( Messages.get(AlchemistsToolkit.class, "full") );
						partialCharge = 0;
					}
					
					updateQuickslot();
				}
			} else
				partialCharge = 0;
		}
		
	}
}
