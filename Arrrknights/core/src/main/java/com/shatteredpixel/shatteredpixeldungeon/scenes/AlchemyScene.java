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

package com.shatteredpixel.shatteredpixeldungeon.scenes;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Badges;
import com.shatteredpixel.shatteredpixeldungeon.Chrome;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.TomorrowRogueNight;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Belongings;
import com.shatteredpixel.shatteredpixeldungeon.effects.Speck;
import com.shatteredpixel.shatteredpixeldungeon.items.EnergyCrystal;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.Recipe;
import com.shatteredpixel.shatteredpixeldungeon.items.artifacts.AlchemistsToolkit;
import com.shatteredpixel.shatteredpixeldungeon.items.quest.CorpseDust;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.darts.Dart;
import com.shatteredpixel.shatteredpixeldungeon.journal.Journal;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ExitButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.IconButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Icons;
import com.shatteredpixel.shatteredpixeldungeon.ui.ItemSlot;
import com.shatteredpixel.shatteredpixeldungeon.ui.RedButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.RenderedTextBlock;
import com.shatteredpixel.shatteredpixeldungeon.ui.StyledButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.Window;
import com.shatteredpixel.shatteredpixeldungeon.windows.IconTitle;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndBag;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndInfoItem;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndJournal;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Game;
import com.watabou.noosa.Image;
import com.watabou.noosa.NinePatch;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.NoosaScriptNoLighting;
import com.watabou.noosa.SkinnedBlock;
import com.watabou.noosa.audio.Sample;
import com.watabou.noosa.particles.Emitter;
import com.watabou.noosa.ui.Component;

import java.io.IOException;
import java.util.ArrayList;

public class AlchemyScene extends PixelScene {
	
	private final ItemButton[] inputs = new ItemButton[3];
	// A scroll can currently yield a runestone, an exotic scroll and a spell.
	private final ResultRow[] rows = new ResultRow[3];
	private IconButton clear, repeat, energyAdd;
	private Image energyIcon;
	private ArrayList<Item> lastIngredients;
	private Recipe lastRecipe;
	
	private Emitter smokeEmitter;
	private Emitter bubbleEmitter;
	
	private Emitter lowerBubbles;
	private SkinnedBlock water;
	
	private RenderedTextBlock energyLeft;
	private static AlchemistsToolkit toolkit;
	private static int centerW;
	
	private static final int BTN_SIZE = 28;
	
	@Override
	public void create() {
		super.create();
		
		water = new SkinnedBlock(
				Camera.main.width, Camera.main.height,
				Dungeon.level.waterTex() ){
			
			@Override
			protected NoosaScript script() {
				return NoosaScriptNoLighting.get();
			}
			
			@Override
			public void draw() {
				//water has no alpha component, this improves performance
				Blending.disable();
				super.draw();
				Blending.enable();
			}
		};
		water.autoAdjust = true;
		add(water);
		
		Image im = new Image(TextureCache.createGradient(0x66000000, 0x88000000, 0xAA000000, 0xCC000000, 0xFF000000));
		im.angle = 90;
		im.x = Camera.main.width;
		im.scale.x = Camera.main.height/5f;
		im.scale.y = Camera.main.width;
		add(im);
		
		
		RenderedTextBlock title = PixelScene.renderTextBlock( Messages.get(this, "title"), 9 );
		title.hardlight(Window.TITLE_COLOR);
		title.setPos(
				(Camera.main.width - title.width()) / 2f,
				(20 - title.height()) / 2f
		);
		align(title);
		add(title);
		
		int w = Math.min(150, 50 + Camera.main.width / 2);
		int left = (Camera.main.width - w) / 2;
		centerW = left + w/2;
		int pos = (Camera.main.height - 104) / 2;
		RenderedTextBlock desc = PixelScene.renderTextBlock(6);
		desc.maxWidth(w);
		desc.text(Messages.get(AlchemyScene.class, "text"));
		desc.setPos(left + (w - desc.width()) / 2, pos - desc.height() - 7);
		add(desc);

		NinePatch inputBG = Chrome.get(Chrome.Type.TOAST_TR);
		inputBG.x = left + 6;
		inputBG.y = pos - 4;
		inputBG.size(BTN_SIZE + 8, 3 * BTN_SIZE + 12);
		add(inputBG);

		synchronized (inputs) {
			for (int i = 0; i < inputs.length; i++) {
				inputs[i] = new ItemButton() {
					@Override
					protected void onClick() {
						super.onClick();
						if (item != null) {
							if (!item.collect()) {
								Dungeon.level.drop(item, Dungeon.hero.pos);
							}
							item(null);
							updateState();
						}
						AlchemyScene.this.addToFront(WndBag.lastBag( itemSelector, WndBag.Mode.ALCHEMY, Messages.get(AlchemyScene.class, "select")));
					}

					@Override
					protected boolean onLongClick() {
						if (item != null){
							Game.scene().addToFront(new WndInfoItem(item));
							return true;
						}
						return false;
					}
				};
				inputs[i].item(null);
				inputs[i].setRect(left + 10, pos, BTN_SIZE, BTN_SIZE);
				add(inputs[i]);
				pos += BTN_SIZE + 2;
			}
		}
		
		clear = new IconButton(Icons.DISMISS.get()) {
			@Override
			protected void onClick() {
				clearSlots();
				updateState();
			}
		};
		clear.setRect(left + 6, pos + 3, 18, 18);
		add(clear);

		repeat = new IconButton(Icons.REPEAT.get()) {
			@Override
			protected void onClick() {
				ArrayList<Item> found = repeatItems();
				if (found == null) return;
				for (int i = 0; i < found.size(); i++) {
					inputs[i].item(takeIngredient(found.get(i), Dungeon.hero.belongings));
				}
				updateState(lastRecipe);
			}
		};
		repeat.setRect(left + 24, pos + 3, 18, 18);
		add(repeat);

		for (int i = 0; i < rows.length; i++) {
			rows[i] = new ResultRow();
			rows[i].setRect(left, 0, w, BTN_SIZE);
			add(rows[i]);
		}

		bubbleEmitter = new Emitter();
		smokeEmitter = new Emitter();
		bubbleEmitter.pos(0, 0, Camera.main.width, Camera.main.height);
		bubbleEmitter.autoKill = false;
		smokeEmitter.autoKill = false;
		add(bubbleEmitter);
		add(smokeEmitter);
		
		pos += 10;
		
		lowerBubbles = new Emitter();
		lowerBubbles.pos(0, pos, Camera.main.width, Math.max(0, Camera.main.height-pos));
		add(lowerBubbles);
		lowerBubbles.pour(Speck.factory( Speck.BUBBLE ), 0.1f );

		ExitButton btnExit = new ExitButton(){
			@Override
			protected void onClick() {
				Dungeon.quickslot.change=false;
				 Game.switchScene(GameScene.class);
				 Item.updateQuickslot();
			}
		};
		btnExit.setPos( Camera.main.width - btnExit.width(), 0 );
		add( btnExit );
		
		StyledButton btnGuide = new StyledButton(Chrome.Type.TOAST_TR, Messages.get(this, "guide"), 8) {
			@Override
			protected void onClick() {
				super.onClick();
				clearSlots();
				updateState();
				AlchemyScene.this.addToFront(new Window(){
				
					{
						WndJournal.AlchemyTab t = new WndJournal.AlchemyTab();
						int w, h;
						if (landscape()) {
							w = WndJournal.WIDTH_L; h = WndJournal.HEIGHT_L;
						} else {
							w = WndJournal.WIDTH_P; h = WndJournal.HEIGHT_P;
						}
						resize(w, h);
						add(t);
						t.setRect(0, 0, w, h);
					}
				
				});
			}
		};
		ItemSprite page = new ItemSprite(ItemSpriteSheet.ALCH_PAGE);
		page.scale.set(0.5f);
		btnGuide.icon(page);
		btnGuide.setSize(btnGuide.reqWidth() + 4, 18);
		btnGuide.setPos((Camera.main.width - btnGuide.width()) / 2f, Camera.main.height - 40);
		align(btnGuide);
		add(btnGuide);

		energyLeft = PixelScene.renderTextBlock(8);
		energyLeft.hardlight(0x44CCFF);
		add(energyLeft);
		energyIcon = toolkit == null ? new ItemSprite(new EnergyCrystal())
				: new ItemSprite(ItemSpriteSheet.ARTIFACT_TOOLKIT, null);
		energyIcon.scale.set(0.5f);
		add(energyIcon);
		energyAdd = new IconButton(Icons.PLUS.get()) {
			@Override
			protected void onClick() {
				AlchemyScene.this.addToFront(WndBag.lastBag(item -> {
					if (item != null) {
						refreshEnergy();
						updateState();
					}
				}, WndBag.Mode.ENERGIZE, Messages.get(AlchemyScene.class, "energize")));
			}
		};
		add(energyAdd);
		refreshEnergy();
		updateState();

		fadeIn();
		
		try {
			Dungeon.saveAll();
			Badges.saveGlobal();
			Journal.saveGlobal();
		} catch (IOException e) {
			TomorrowRogueNight.reportException(e);
		}
	}
	
	@Override
	public void update() {
		super.update();
		water.offset( 0, -5 * Game.elapsed );
	}
	
	@Override
	protected void onBackPressed() {
		Game.switchScene(GameScene.class);
	}
	
	protected WndBag.Listener itemSelector = new WndBag.Listener() {
		@Override
		public void onSelect( Item item ) {
			synchronized (inputs) {
				if (item != null && inputs[0] != null && !(item instanceof CorpseDust)) {//change from budding
					for (int i = 0; i < inputs.length; i++) {
						if (inputs[i].item == null) {
							inputs[i].item(takeIngredient(item, Dungeon.hero.belongings));
							break;
						}
					}
					updateState();
				}
			}
		}
	};
	
	private Item takeIngredient(Item item, Belongings inventory) {
		return item instanceof Dart ? item.detachAll(inventory.backpack) : item.detach(inventory.backpack);
	}

	private ArrayList<Item> ingredients() {
		ArrayList<Item> items = new ArrayList<>();
		for (ItemButton input : inputs) {
			if (input.item != null) items.add(input.item);
		}
		return items;
	}

	private ArrayList<Item> repeatItems() {
		if (lastRecipe == null || !ingredients().isEmpty()) return null;
		ArrayList<Item> found = Recipe.repeatIngredients(lastIngredients, Dungeon.hero.belongings.backpack);
		return found != null && lastRecipe.testIngredients(found) ? found : null;
	}

	private void updateState() {
		updateState(null);
	}

	private void updateState(Recipe preferred) {
		ArrayList<Item> items = ingredients();
		ArrayList<Recipe> matches = Recipe.findRecipes(items);
		// The guide constructs fresh recipe instances. Put its result first, keeping all alternatives.
		if (preferred != null) {
			for (int i = 0; i < matches.size(); i++) {
				if (matches.get(i).getClass() == preferred.getClass()) {
					matches.add(0, matches.remove(i));
					break;
				}
			}
		}
		int count = Math.max(1, matches.size());
		float spacing = BTN_SIZE + (count == 2 ? 6 : 2);
		float top = inputs[1].top() - (count - 1) * spacing / 2f;
		for (int i = 0; i < rows.length; i++) {
			ResultRow row = rows[i];
			row.active = row.visible = i < count;
			row.recipe = i < matches.size() ? matches.get(i) : null;
			row.result.item(row.recipe == null ? null : row.recipe.sampleOutput(items));
			if (row.visible) {
				row.setCost(row.recipe == null ? 0 : row.recipe.cost(items));
				row.setPos(row.left(), top + i * spacing);
			}
		}
		clear.enable(!items.isEmpty());
		repeat.enable(repeatItems() != null);
	}

	public static void playAlchemyEffect() {
		Sample.INSTANCE.play(Assets.Sounds.PUFF);
		Emitter bubbles;
		if (Game.scene() instanceof AlchemyScene) {
			bubbles = ((AlchemyScene) Game.scene()).bubbleEmitter;
		} else {
			// Alchemize can also convert items while the dungeon camera is scrolled.
			bubbles = GameScene.emitter();
			if (bubbles == null) return;
			Camera camera = Camera.main;
			bubbles.pos(camera.scroll.x, camera.scroll.y, camera.width, camera.height);
		}
		bubbles.start(Speck.factory(Speck.BUBBLE), 0.01f, 100);
	}

	private void combine(Recipe recipe) {
		ArrayList<Item> items = ingredients();
		if (recipe == null || !Recipe.findRecipes(items).contains(recipe)) return;
		int cost = recipe.cost(items);
		if (cost < 0 || cost > availableEnergy()) return;

		// Keep the actual ingredient types, even for recipes that accept any seed or wand.
		ArrayList<Item> previous = new ArrayList<>(items);
		Item result = recipe.brew(items);
		if (result == null) return;
		Dungeon.energy -= toolkit == null ? cost : toolkit.consumeEnergy(cost);
		lastRecipe = recipe;
		lastIngredients = previous;
		refreshEnergy();

		for (ItemButton input : inputs) {
			if (input.item != null && input.item.quantity() <= 0) input.item(null);
		}
		updateState();
		ItemSlot output = rows[0].result;
		output.item(result);
		smokeEmitter.pos(output.centerX() - 8, output.centerY() - 8, 16, 16);
		playAlchemyEffect();
		smokeEmitter.burst(Speck.factory(Speck.WOOL), 10);
		if (!result.collect()) Dungeon.level.drop(result, Dungeon.hero.pos);

		try {
			Dungeon.saveAll();
		} catch (IOException e) {
			TomorrowRogueNight.reportException(e);
		}
	}

	public void populate(ArrayList<Item> toFind, Belongings inventory, Recipe preferred) {
		clearSlots();
		int slot = 0;
		for (Item finding : toFind) {
			int needed = finding.quantity();
			for (Item found : inventory.getAllSimilar(finding)) {
				if (!Recipe.usableInRecipe(found)) continue;
				while (needed > 0 && slot < inputs.length) {
					Item detached = takeIngredient(found, inventory);
					inputs[slot++].item(detached);
					needed -= detached.quantity();
					if (detached == found) break;
				}
				if (needed <= 0) break;
			}
		}
		updateState(preferred);
	}

	private class ResultRow extends Component {
		private Recipe recipe;
		private RedButton craft;
		private RenderedTextBlock costText;
		private NinePatch background;
		private ItemSlot result;

		@Override
		protected void createChildren() {
			craft = new RedButton("") {
				@Override
				protected void onClick() {
					combine(recipe);
				}
			};
			craft.icon(Icons.ARROW.get());
			add(craft);
			costText = PixelScene.renderTextBlock(6);
			add(costText);
			background = Chrome.get(Chrome.Type.TOAST_TR);
			add(background);
			result = new ItemSlot() {
				@Override
				protected void onClick() {
					if (item != null && item.trueName() != null) {
						AlchemyScene.this.addToFront(new WndInfoItem(item));
					}
				}
			};
			add(result);
		}

		private void setCost(int cost) {
			boolean enabled = recipe != null && cost >= 0 && cost <= availableEnergy();
			craft.enable(enabled);
			craft.icon().resetColor();
			if (enabled) craft.icon().tint(1, 1, 0, 1);
			else craft.icon().color(0, 0, 0);
			craft.alpha(enabled ? 1f : 0.6f);
			costText.visible = cost > 0;
			if (cost > 0) {
				costText.text(Messages.get(AlchemyScene.class, "cost", cost));
				costText.hardlight(enabled ? 0x44CCFF : 0xFF4444);
			}
		}

		@Override
		protected void layout() {
			craft.setRect(centerX() - 15, y + 6, 30, 18);
			costText.setPos(centerX() - costText.width() / 2f, craft.top() - costText.height() - 1);
			background.x = right() - BTN_SIZE - 10;
			background.y = y;
			background.size(BTN_SIZE, BTN_SIZE);
			result.setRect(background.x + 2, y + 2, BTN_SIZE - 4, BTN_SIZE - 4);
		}
	}

	@Override
	public void destroy() {
		synchronized ( inputs ) {
			clearSlots();
			for (int i = 0; i < inputs.length; i++) {
				inputs[i] = null;
			}
		}
		
		try {
			Dungeon.saveAll();
			Badges.saveGlobal();
			Journal.saveGlobal();
		} catch (IOException e) {
			TomorrowRogueNight.reportException(e);
		}
		super.destroy();
	}
	
	public void clearSlots(){
		synchronized ( inputs ) {
			for (int i = 0; i < inputs.length; i++) {
				if (inputs[i] != null && inputs[i].item != null) {
					if (!inputs[i].item.collect()) {
						Dungeon.level.drop(inputs[i].item, Dungeon.hero.pos);
					}
					inputs[i].item(null);
				}
			}
		}
	}
	public void showIdentify(Item item){
		if (item.isIdentified()) return;

		NinePatch BG = Chrome.get(Chrome.Type.TOAST);

		IconTitle oldName = new IconTitle(item){
			@Override
			public synchronized void update() {
				super.update();
				alpha(this.alpha()-Game.elapsed);
				if (this.alpha() <= 0){
					killAndErase();
				}
			}
		};
		item.identify();
		IconTitle newName = new IconTitle(item){

			boolean fading;

			@Override
			public synchronized void update() {
				super.update();
				if (!fading) {
					alpha(this.alpha() + Game.elapsed);
					if (this.alpha() >= 1) {
						fading = true;
					}
				} else {
					alpha(this.alpha() - Game.elapsed);
					BG.alpha(this.alpha());
					if (this.alpha() <= 0){
						killAndErase();
						BG.killAndErase();
					}
				}
			}
		};
		newName.alpha(-0.5f);

		oldName.setSize(200, oldName.height());
		newName.setSize(200, newName.height());

		int w = (int)Math.ceil(Math.max(oldName.reqWidth(), newName.reqWidth())+5);

		oldName.setSize(w, oldName.height());
		oldName.setPos(
				centerW - oldName.width()/2,
				energyAdd.top()
		);
		align(oldName);

		newName.setSize(w, oldName.height());
		newName.setPos(
				centerW - newName.width()/2,
				energyAdd.top()
		);
		align(newName);

		BG.x = oldName.left()-2;
		BG.y = oldName.top()-2;
		BG.size(oldName.width()+4, oldName.height()+4);

		add(BG);
		add(oldName);
		add(newName);

	}
	public static class ItemButton extends Component {
		
		protected NinePatch bg;
		protected ItemSlot slot;
		
		public Item item = null;
		
		@Override
		protected void createChildren() {
			super.createChildren();
			
			bg = Chrome.get( Chrome.Type.RED_BUTTON);
			add( bg );
			
			slot = new ItemSlot() {
				@Override
				protected void onPointerDown() {
					bg.brightness( 1.2f );
					Sample.INSTANCE.play( Assets.Sounds.CLICK );
				}
				@Override
				protected void onPointerUp() {
					bg.resetColor();
				}
				@Override
				protected void onClick() {
					ItemButton.this.onClick();
				}

				@Override
				protected boolean onLongClick() {
					return ItemButton.this.onLongClick();
				}
			};
			slot.enable(true);
			add( slot );
		}
		
		protected void onClick() {}
		protected boolean onLongClick() {
			return false;
		}
		
		@Override
		protected void layout() {
			super.layout();
			
			bg.x = x;
			bg.y = y;
			bg.size( width, height );
			
			slot.setRect( x + 2, y + 2, width - 4, height - 4 );
		}
		
		public void item( Item item ) {
			this.item = item;
			slot.item(item == null ? new WndBag.Placeholder(ItemSpriteSheet.SOMETHING) : item);
		}
	}
	
	public static void setToolkit(AlchemistsToolkit kit) {
		toolkit = kit;
	}

	private int availableEnergy() {
		return Dungeon.energy + (toolkit == null ? 0 : toolkit.availableEnergy());
	}

	private void refreshEnergy() {
		String text = Messages.get(AlchemyScene.class, "energy", Dungeon.energy);
		if (toolkit != null) text += " + " + toolkit.availableEnergy();
		energyLeft.text(text);
		float centerY = Camera.main.height - 12;
		energyLeft.setPos((Camera.main.width - energyLeft.width()) / 2f,
				centerY - energyLeft.height() / 2f);
		align(energyLeft);
		energyIcon.x = energyLeft.left() - energyIcon.width() - 1;
		energyIcon.y = centerY - energyIcon.height() / 2f;
		align(energyIcon);
		energyAdd.setRect(energyLeft.right() + 1, centerY - 9, 18, 18);
		align(energyAdd);
	}
}
