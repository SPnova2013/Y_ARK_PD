package com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.Statistics;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.items.Item;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfIdentify;
import com.shatteredpixel.shatteredpixeldungeon.items.scrolls.ScrollOfTransmutation;
import com.shatteredpixel.shatteredpixeldungeon.levels.Level;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.CharSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.NPC_GeminiSprite;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.shatteredpixel.shatteredpixeldungeon.windows.WndOptions;
import com.watabou.noosa.Game;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

public class NPC_Gemini extends NPC {

    {
        spriteClass = NPC_GeminiSprite.class;
        properties.add(Char.Property.IMMOVABLE);
        properties.add(Property.NPC);
    }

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

        if (!Statistics.geminiRewarded) {
            Game.runOnRenderThread(new Callback() {
                @Override
                public void call() {
                    GameScene.show(new WndOptions(
                            Messages.titleCase(NPC_Gemini.this.name()),
                            Messages.get(NPC_Gemini.this, "prompt"),
                            Messages.get(NPC_Gemini.this, "opt_debug"),
                            Messages.get(NPC_Gemini.this, "opt_refactor"),
                            Messages.get(NPC_Gemini.this, "opt_chat")
                    ) {
                        @Override
                        protected void onSelect(int index) {
                            if (index == 0) {
                                giveGift(new ScrollOfIdentify());
                                sprite.showStatus(CharSprite.POSITIVE, Messages.get(NPC_Gemini.this, "reply_debug"));
                            } else if (index == 1) {
                                giveGift(new ScrollOfTransmutation());
                                sprite.showStatus(CharSprite.POSITIVE, Messages.get(NPC_Gemini.this, "reply_refactor"));
                            } else {
                                showRandomChat();
                            }
                        }
                    });
                }
            });
        } else {
            showRandomChat();
        }
        return true;
    }

    private void giveGift(Item gift) {
        Statistics.geminiRewarded = true;
        gift.identify();
        if (gift.collect()) {
            GameScene.pickUp(gift, Dungeon.hero.pos);
            Sample.INSTANCE.play(Assets.Sounds.ITEM);
            GLog.i(Messages.get(Hero.class, "you_now_have", gift.name()));
        } else {
            Dungeon.level.drop(gift, Dungeon.hero.pos).sprite.drop();
        }
    }

    private void showRandomChat() {
        int pick = Random.Int(10) + 1;
        sprite.showStatus(CharSprite.POSITIVE, Messages.get(this, "chat_" + pick));
    }

    public static void spawn(Level level, int ppos) {
        NPC_Gemini gemini = new NPC_Gemini();
        do {
            gemini.pos = ppos;
        } while (gemini.pos == -1);
        level.mobs.add(gemini);
    }
}
