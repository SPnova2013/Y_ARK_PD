package com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.buffs.Invisibility;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.npcs.KarmicSpire;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.JudgementRays;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.PurpleParticle;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.scenes.CellSelector;
import com.shatteredpixel.shatteredpixeldungeon.scenes.GameScene;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;

import java.util.ArrayList;
import java.util.HashSet;

public class ApocalypseAspirant extends MeleeWeapon {

    public static final String AC_JUDGE = "JUDGE";
    public static final float DAMAGE_MULT = 1f;

    {
        image = ItemSpriteSheet.APOCALYPSE_ASPIRANT;
        hitSound = Assets.Sounds.HIT_STRONG;
        hitSoundPitch = 0.9f;

        tier = 5;

        defaultAction = AC_JUDGE;
    }

    @Override
    public ArrayList<String> actions(Hero hero) {
        ArrayList<String> actions = super.actions(hero);
        actions.add(AC_JUDGE);
        return actions;
    }

    @Override
    public void execute(Hero hero, String action) {
        super.execute(hero, action);

        if (action.equals(AC_JUDGE)) {
            if (!isEquipped(hero)) {
                return;
            }
            if (charge < chargeCap) {
                GLog.w(Messages.get(this, "no_charge"));
                return;
            }

            curUser = hero;
            curItem = this;
            GameScene.selectCell(spireSelector);
        }
    }

    private final CellSelector.Listener spireSelector = new CellSelector.Listener() {
        @Override
        public void onSelect(Integer target) {
            if (target == null) {
                return;
            }

            if (Dungeon.level == null
                    || target < 0
                    || target >= Dungeon.level.length()
                    || !Dungeon.level.heroFOV[target]
                    || !Dungeon.level.passable[target]
                    || Actor.findChar(target) != null) {
                GLog.w(Messages.get(ApocalypseAspirant.class, "invalid_cell"));
                return;
            }

            KarmicSpire spire = new KarmicSpire();
            spire.pos = target;
            GameScene.add(spire);
            Dungeon.level.occupyCell(spire);
            spire.applyAura();
            CellEmitter.center(target).burst(PurpleParticle.BURST, 6);

            judge(curUser);
        }

        @Override
        public String prompt() {
            return Messages.get(ApocalypseAspirant.class, "prompt");
        }
    };

    private void judge(final Hero hero) {
        //charge = 0;
        updateQuickslot();

        final int dmg = Math.round(damageRoll(hero) * DAMAGE_MULT);
        final float length = (float) Math.hypot(Dungeon.level.width(), Dungeon.level.height())
                * DungeonTilemap.SIZE;

        final float heroBaseAngle = Random.Float(360f);

        // 收集当前层内所有存活的业力尖塔（包含刚刚生成的那座）
        final ArrayList<Integer> spireCells = new ArrayList<>();
        final ArrayList<Float> spireAngles = new ArrayList<>();
        for (Mob m : Dungeon.level.mobs) {
            if (m instanceof KarmicSpire && m.isAlive()) {
                spireCells.add(m.pos);
                float angle = Random.Float(360f);
                spireAngles.add(angle);

                // 业力尖塔的次元斩不旋转（spinSpeed = 0f），与雨中冒险2业力8一致
                JudgementRays spireRays = new JudgementRays(
                        DungeonTilemap.tileCenterToWorld(m.pos), length, angle, 0f);
                hero.sprite.parent.add(spireRays);
            }
        }

        // 角色自身释放的次元斩照常旋转
        JudgementRays heroRays = new JudgementRays(
                hero.sprite.center(), length, heroBaseAngle, JudgementRays.SPIN_SPEED);
        heroRays.onFinish = new Callback() {
            @Override
            public void call() {
                verdictAll(hero, heroBaseAngle, spireCells, spireAngles, dmg);
            }
        };
        hero.sprite.parent.add(heroRays);

        Invisibility.dispel();
    }

    private void verdictAll(Hero hero, float heroBaseAngle,
                            ArrayList<Integer> spireCells, ArrayList<Float> spireAngles,
                            int damage) {
        if (hero == null || Dungeon.level == null) {
            return;
        }

        GameScene.flash(0x40FFFFFF);
        Sample.INSTANCE.play(Assets.Sounds.HIT_STRONG, 1f, 0.8f);

        JudgementRays.DustBurst dust = new JudgementRays.DustBurst();

        verdictFrom(hero, hero.pos, heroBaseAngle, damage, dust);
        for (int i = 0; i < spireCells.size(); i++) {
            verdictFrom(hero, spireCells.get(i), spireAngles.get(i), damage, dust);
        }

        if (dust.length > 0 && hero.sprite != null && hero.sprite.parent != null) {
            hero.sprite.parent.add(dust);
        }
    }

    private void verdictFrom(Hero hero, int originCell, float baseAngle, int damage,
                             JudgementRays.DustBurst dust) {
        int w = Dungeon.level.width();
        int h = Dungeon.level.height();
        int sx = originCell % w;
        int sy = originCell / w;
        int maxSteps = w + h;

        HashSet<Char> hitChars = new HashSet<>();
        HashSet<Integer> cells = new HashSet<>();

        for (int i = 0; i < JudgementRays.COUNT; i++) {
            double rad = Math.toRadians(baseAngle + i * 360f / JudgementRays.COUNT);
            float cos = (float) Math.cos(rad);
            float sin = (float) Math.sin(rad);

            cells.clear();

            for (int step = 1; step <= maxSteps; step++) {
                int cx = sx + Math.round(cos * step);
                int cy = sy + Math.round(sin * step);
                if (cx < 0 || cx >= w || cy < 0 || cy >= h) {
                    break;
                }

                int cell = cy * w + cx;
                if (!cells.add(cell)) {
                    continue;
                }
                if (Dungeon.level.solid[cell]) {
                    continue;
                }

                if (Dungeon.level.heroFOV[cell]) {
                    dust.emitCell(cell, cos, sin);
                }

                Char ch = Actor.findChar(cell);
                if (ch == null || ch == hero || !ch.isAlive()) {
                    continue;
                }
                if (ch.alignment != Char.Alignment.ENEMY) {
                    continue;
                }
                if (!hitChars.add(ch)) {
                    continue;
                }

                ch.damage(damage, hero);
                if (Dungeon.level.heroFOV[cell]) {
                    if (ch.sprite != null) {
                        ch.sprite.flash();
                    }
                    CellEmitter.center(cell).burst(PurpleParticle.BURST, 4);
                }
            }
        }
    }

    @Override
    public int proc(Char attacker, Char defender, int damage) {
        SPCharge(4);
        updateQuickslot();
        return super.proc(attacker, defender, damage);
    }

    @Override
    public String status() {
        if (!isIdentified() || cursed) {
            return null;
        }
        if (chargeCap == 100) {
            return Messages.format("%d%%", charge);
        }
        return null;
    }
}
