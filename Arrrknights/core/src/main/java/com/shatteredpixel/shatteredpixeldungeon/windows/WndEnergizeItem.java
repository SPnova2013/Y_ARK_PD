package com.shatteredpixel.shatteredpixeldungeon.windows;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.TomorrowRogueNight;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.Shopkeeper;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.spells.Alchemize;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.AlchemyScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;

import java.util.ArrayList;

public class WndEnergizeItem extends WndOptions {

	private enum Action { ENERGY_ONE, ENERGY_ALL, SELL_ONE, SELL_ALL }

	private final Item item;
	private final Alchemize spell;
	private final Runnable onSuccess;
	private final ArrayList<Action> actions;

	public WndEnergizeItem(Item item, Alchemize spell, Runnable onSuccess) {
		this(item, spell, onSuccess, new ArrayList<>());
	}

	private WndEnergizeItem(Item item, Alchemize spell, Runnable onSuccess, ArrayList<Action> actions) {
		super(new ItemSprite(item), item.toString(), Messages.get(WndEnergizeItem.class, "prompt"),
				options(item, spell, actions));
		this.item = item;
		this.spell = spell;
		this.onSuccess = onSuccess;
		this.actions = actions;
	}

	private static String[] options(Item item, Alchemize spell, ArrayList<Action> actions) {
		ArrayList<String> labels = new ArrayList<>();
		int count = item.quantity();
		int energy = item.energyVal();
		if (energy > 0) {
			if (count > 1 && energy >= count) {
				actions.add(Action.ENERGY_ONE);
				labels.add(Messages.get(WndEnergizeItem.class, "one", energy / count));
			}
			actions.add(Action.ENERGY_ALL);
			labels.add(Messages.get(WndEnergizeItem.class, "all", count, energy));
		}
		if (spell != null && Shopkeeper.willBuyItem(item)) {
			if (count > 1) {
				actions.add(Action.SELL_ONE);
				labels.add(Messages.get(WndTradeItem.class, "sell_1", item.value() / count));
			}
			actions.add(Action.SELL_ALL);
			labels.add(Messages.get(WndTradeItem.class, count > 1 ? "sell_all" : "sell", item.value()));
		}
		return labels.toArray(new String[0]);
	}

	@Override
	protected void onSelect(int index) {
		if (index < 0 || index >= actions.size() || !Dungeon.hero.belongings.contains(item)) return;
		if (spell != null && !Dungeon.hero.belongings.backpack.contains(spell)) return;
		Action action = actions.get(index);
		if (action == Action.SELL_ONE || action == Action.SELL_ALL) {
			if (!(action == Action.SELL_ONE ? WndTradeItem.sellOne(item) : WndTradeItem.sell(item))) return;
		} else {
			if (!item.energize(action == Action.ENERGY_ALL)) return;
			if (!item.isIdentified()){
				if (TomorrowRogueNight.scene() instanceof AlchemyScene){
					((AlchemyScene) TomorrowRogueNight.scene()).showIdentify(item);
				}
				else{
					item.identify();
					GLog.h("你鉴定了: " + item.name());
				}
			}
			AlchemyScene.playAlchemyEffect();
		}
		if (spell != null) spell.detach(Dungeon.hero.belongings.backpack);
		Item.updateQuickslot();
		if (onSuccess != null) onSuccess.run();
	}
}
