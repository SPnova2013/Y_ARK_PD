package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.coversprite.HandCannonBlast;
import com.shatteredpixel.shatteredpixeldungeon.effects.coversprite.HandCannonFlash;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroAnimProfile;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.sprites.MissileSprite;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.SubActionIndicator;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.PathFinder;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

import java.util.ArrayList;

public class HandCannonMark extends FlavourBuff implements ActionIndicator.Action {

    public int object = 0;

    private static final String OBJECT    = "object";

    public static final float DURATION = 4f;

    public void set(int object){
        this.object = object;
        SubActionIndicator.setAction(this);
    }

    @Override
    public boolean attachTo(Char target) {
        SubActionIndicator.setAction(this);
        return super.attachTo(target);
    }

    @Override
    public void fx(boolean on) {
        if (on) {
            SubActionIndicator.setAction(this);
        }
    }

    @Override
    public void detach() {
        super.detach();
        SubActionIndicator.clearAction(this);
    }

    @Override
    public void storeInBundle( Bundle bundle ) {
        super.storeInBundle( bundle );
        bundle.put( OBJECT, object );
    }

    @Override
    public void restoreFromBundle( Bundle bundle ) {
        super.restoreFromBundle( bundle );
        object = bundle.getInt( OBJECT );
    }

    @Override
    public int icon() {
        return BuffIndicator.MARK;
    }

    @Override
    public float iconFadePercent() {
        return Math.max(0, (DURATION - visualcooldown()) / DURATION);
    }

    @Override
    public String toString() {
        return Messages.get(this, "name");
    }

    @Override
    public String desc() {
        return Messages.get(this, "desc");
    }

    @Override
    public int actionIcon() {
        return HeroIcon.SNIPERS_MARK;
    }
    @Override
    public int indicatorColor() {
        return 0x444444;
    }
    @Override
    public String actionName() {
        return Messages.get(this, "action_name_handcannon");
    }

    @Override
    public void doAction() {
        final Hero hero = Dungeon.hero;
        if (hero == null || Dungeon.level == null) return;

        Char ch = null;
        if (object != -1) {
            ch = (Char) Actor.findById(object);
            if (ch == null) return;
        } else {
            float closestDist = Float.MAX_VALUE;
            for (Char c : Actor.chars()) {
                float curDist = Dungeon.level.trueDistance(target.pos, c.pos);
                if (c.invisible > 0) curDist += 1000;
                Ballistica bolt = new Ballistica(target.pos, c.pos, Ballistica.PROJECTILE);
                if (bolt.collisionPos == c.pos && curDist < closestDist && c != target && c.alignment == Char.Alignment.ENEMY) {
                    ch = c;
                    closestDist = curDist;
                }
            }
            if (ch == null) return;
        }

        HandCannonBullet bullet = Reflection.newInstance(HandCannonBullet.class);
        if (bullet == null) return;

        final int cell = QuickSlotButton.autoAim(ch, bullet);
        if (cell == -1) return;

        detach();

        final int pts = hero.pointsInTalent(Talent.SWORD_HANDGONNE);
        final ArrayList<Char> followUps = collectFollowUpTargets(hero, ch, cell, pts);

        if (pts <= 1 || followUps.isEmpty()) {
            bullet.cast(hero, cell);
            if (hero.sprite instanceof HeroSprite) {
                ((HeroSprite) hero.sprite).playExtra(HeroAnimProfile.EXTRA_HAND_CANNON, cell);
            }
        } else if (pts <= 3) {
            hero.busy();
            bullet.castWithCallback(hero, cell, new Callback() {
                @Override
                public void call() {
                    nextNormalFollowUp(hero, followUps, 0);
                }
            });
            if (hero.sprite instanceof HeroSprite) {
                ((HeroSprite) hero.sprite).playExtra(HeroAnimProfile.EXTRA_HAND_CANNON, cell);
            }
        } else {
            hero.busy();
            bullet.castWithCallback(hero, cell, new Callback() {
                @Override
                public void call() {
                    startJudgementBarrage(hero, followUps, cell);
                }
            });
            if (hero.sprite instanceof HeroSprite) {
                ((HeroSprite) hero.sprite).playExtra(HeroAnimProfile.EXTRA_HAND_CANNON, cell);
            }
        }
    }

    private ArrayList<Char> collectFollowUpTargets(Hero hero, Char primary, int cell, int pts) {
        ArrayList<Char> targets = new ArrayList<>();
        if (pts <= 0 || Dungeon.level == null) {
            return targets;
        }

        if (primary != null && primary.isAlive() && primary.alignment == Char.Alignment.ENEMY) {
            Buff.prolong(primary, DebuffLevitate.class, DebuffLevitate.DURATION);
            if (pts >= 2) {
                targets.add(primary);
            }
        }

        if (pts == 3) {
            Ballistica bolt = new Ballistica(hero.pos, cell, Ballistica.STOP_SOLID);
            int scarCount = Math.min(3, bolt.dist);
            for (int i = 1; i <= scarCount; i++) {
                int c = bolt.path.get(i);
                if (!Dungeon.level.heroFOV[c] || Dungeon.level.solid[c]) {
                    continue;
                }
                Char enemy = Actor.findChar(c);
                if (enemy != null && enemy != hero && enemy.alignment == Char.Alignment.ENEMY && enemy.isAlive()) {
                    Buff.prolong(enemy, DebuffLevitate.class, DebuffLevitate.DURATION);
                    if (!targets.contains(enemy)) {
                        targets.add(enemy);
                    }
                }
            }
        } else if (pts >= 4) {
            int w = Dungeon.level.width();
            int len = Dungeon.level.length();
            int hx = hero.pos % w;
            int hy = hero.pos / w;

            for (int offset : PathFinder.DIAMOND5x5) {
                int c = hero.pos + offset;
                if (c < 0 || c >= len) {
                    continue;
                }
                int cx = c % w;
                int cy = c / w;
                // 防止在地图左右边缘因一维偏移产生跨行回绕
                if (Math.abs(cx - hx) + Math.abs(cy - hy) > 2) {
                    continue;
                }
                if (!Dungeon.level.heroFOV[c] || Dungeon.level.solid[c]) {
                    continue;
                }
                if (new Ballistica(hero.pos, c, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos != c) {
                    continue;
                }
                Char enemy = Actor.findChar(c);
                if (enemy != null && enemy != hero && enemy.alignment == Char.Alignment.ENEMY && enemy.isAlive()) {
                    Buff.prolong(enemy, DebuffLevitate.class, DebuffLevitate.DURATION);
                    if (!targets.contains(enemy)) {
                        targets.add(enemy);
                    }
                }
            }
        }

        return targets;
    }

    private void nextNormalFollowUp(final Hero hero, final ArrayList<Char> targets, int idx) {
        if (!hero.isAlive() || Dungeon.level == null) {
            return;
        }
        while (idx < targets.size() && !targets.get(idx).isAlive()) {
            idx++;
        }
        if (idx >= targets.size()) {
            hero.spendAndNext(0f);
            return;
        }

        final Char enemy = targets.get(idx);
        final int nextIdx = idx + 1;
        HandCannonBullet followUp = Reflection.newInstance(HandCannonBullet.class);
        if (followUp == null) {
            hero.spendAndNext(0f);
            return;
        }

        followUp.castWithCallback(hero, enemy.pos, new Callback() {
            @Override
            public void call() {
                nextNormalFollowUp(hero, targets, nextIdx);
            }
        });
        if (hero.sprite instanceof HeroSprite) {
            ((HeroSprite) hero.sprite).playExtra(HeroAnimProfile.EXTRA_HAND_CANNON, enemy.pos);
        }
    }

    private void startJudgementBarrage(final Hero hero, final ArrayList<Char> targets, final int primaryCell) {
        if (!hero.isAlive() || Dungeon.level == null) {
            return;
        }

        boolean hasAlive = false;
        for (Char c : targets) {
            if (c.isAlive()) {
                hasAlive = true;
                break;
            }
        }
        if (!hasAlive) {
            hero.spendAndNext(0f);
            return;
        }

        if (hero.sprite != null) {
            hero.sprite.setSkillHovering(true);
        }
        nextJudgementHit(hero, targets, 0, primaryCell);
    }

    private void nextJudgementHit(final Hero hero, final ArrayList<Char> targets, int idx, final int primaryCell) {
        if (!hero.isAlive() || Dungeon.level == null) {
            if (hero.sprite != null) {
                hero.sprite.setSkillHovering(false);
            }
            return;
        }

        while (idx < targets.size() && !targets.get(idx).isAlive()) {
            idx++;
        }
        if (idx >= targets.size()) {
            finishJudgement(hero, primaryCell);
            return;
        }

        final Char enemy = targets.get(idx);
        final int nextIdx = idx + 1;

        if (hero.sprite != null && hero.sprite.visible) {
            HandCannonFlash flash = new HandCannonFlash();
            flash.angle = Random.Float(360f);
            flash.centerAndPlay(hero.pos);
            flash.y -= DungeonTilemap.SIZE * 0.25f;
        }

        Sample.INSTANCE.play(Assets.Sounds.ATK_SPIRITBOW, 1, Random.Float(0.87f, 1.15f));

        HandCannonBullet shot = Reflection.newInstance(HandCannonBullet.class);
        if (shot != null) {
            shot.fireHit(hero, enemy.pos);
        }

        if (hero.sprite instanceof HeroSprite) {
            ((HeroSprite) hero.sprite).playExtra(HeroAnimProfile.EXTRA_IRENE_JUDGEMENT, enemy.pos, new Callback() {
                @Override
                public void call() {
                    nextJudgementHit(hero, targets, nextIdx, primaryCell);
                }
            });
        } else {
            nextJudgementHit(hero, targets, nextIdx, primaryCell);
        }
    }

    private void finishJudgement(final Hero hero, int primaryCell) {
        if (hero.sprite != null) {
            hero.sprite.setSkillHovering(false);
        }
        if (hero.sprite instanceof HeroSprite && hero.isAlive()) {
            ((HeroSprite) hero.sprite).playExtra(HeroAnimProfile.EXTRA_HAND_CANNON, primaryCell, new Callback() {
                @Override
                public void call() {
                    hero.spendAndNext(0f);
                }
            });
        } else if (hero.isAlive()) {
            hero.spendAndNext(0f);
        }
    }

    public static class HandCannonBullet extends MissileWeapon {
        {
            image = ItemSpriteSheet.HAND_CANNON_BULLET;

            hitSound = Assets.Sounds.HIT_ARROW;

            tier = 1;
            projecting = true;
        }

        private boolean isSplashHit = false;

        protected int baseDamageRoll(Char owner) {
            return Random.NormalIntRange(1, Dungeon.hero.lvl);
        }

        @Override
        public int damageRoll(Char owner) {
            int dmg = baseDamageRoll(owner);
            if (!isSplashHit && owner instanceof Hero && ((Hero) owner).hasTalent(Talent.BLAST_UNIT)) {
                dmg = Math.round(dmg * (1f + 0.1f * ((Hero) owner).pointsInTalent(Talent.BLAST_UNIT)));
            }
            return dmg;
        }

        private static int[] blastOffsets(int pts) {
            switch (pts) {
                case 1:
                    return PathFinder.DIAMOND3x3;
                case 2:
                    return PathFinder.NEIGHBOURS8;
                case 3:
                    return PathFinder.DIAMOND5x5;
                case 4:
                    return PathFinder.CIRCLE5x5;
                default:
                    return null;
            }
        }

        @Override
        public int proc(Char attacker, Char defender, int damage) {
            return super.proc(attacker, defender, damage);
        }

        @Override
        public float speedFactor(Char user) {
            return 0f;
        }

        @Override
        public float accuracyFactor(Char owner) {
            return Float.POSITIVE_INFINITY;
        }

        public void castWithCallback(final Hero user, final int dst, final Callback onFinish) {
            final int cell = throwPos(user, dst);
            user.sprite.zap(cell);
            user.busy();

            throwSound();

            Char enemy = Actor.findChar(cell);
            QuickSlotButton.target(enemy);

            Callback onArrive = new Callback() {
                @Override
                public void call() {
                    curUser = user;
                    fireHit(user, cell);
                    if (onFinish != null) {
                        onFinish.call();
                    }
                }
            };

            if (enemy != null) {
                ((MissileSprite) user.sprite.parent.recycle(MissileSprite.class))
                        .reset(user.sprite, enemy.sprite, this, onArrive);
            } else {
                ((MissileSprite) user.sprite.parent.recycle(MissileSprite.class))
                        .reset(user.sprite, cell, this, onArrive);
            }
        }

        public void fireHit(Hero hero, int cell) {
            curUser = hero;
            Char enemy = Actor.findChar(cell);

            //sword_handgonne makes the follow-up shot count as a special duelist ability:
            //it joins the ability talent bookkeeping, but spends no weapon charge and does not refresh the mark.
            boolean asAbility = hero != null && hero.hasTalent(Talent.SWORD_HANDGONNE);
            KindOfWeapon previousAbilityWeapon = hero != null ? hero.belongings.abilityWeapon : null;
            if (asAbility) {
                hero.belongings.abilityWeapon = this;
                MeleeWeapon.beforeSpecialAbilityUsed(hero, enemy);
            }
            int blastPts = hero != null ? hero.pointsInTalent(Talent.BLAST_UNIT) : 0;
            float blastScale = 1f + (HandCannonBlast.MAX_BLAST_SCALE - 1f) * (blastPts / 4f);

            boolean hit = false;
            if (enemy == null || enemy == curUser) {
                parent = null;
                Splash.at(cell, 0xCC99FFFF, 1);
            } else {
                hit = curUser.shoot(enemy, this);
                if (hit) {
                    HandCannonBlast.playAt(cell, blastScale);
                } else {
                    Splash.at(cell, 0xCC99FFFF, 1);
                }
            }

            Char killedEnemy = (hit && enemy != null && !enemy.isAlive()) ? enemy : null;

            int[] offsets = blastOffsets(blastPts);
            if (offsets != null && curUser != null && Dungeon.level != null) {
                int w = Dungeon.level.width();
                int len = Dungeon.level.length();
                int tx = cell % w;
                int ty = cell / w;

                isSplashHit = true;
                try {
                    for (int offset : offsets) {
                        int c = cell + offset;
                        if (c < 0 || c >= len) {
                            continue;
                        }
                        int dx = Math.abs((c % w) - tx);
                        int dy = Math.abs((c / w) - ty);
                        if (dx > 2 || dy > 2 || Dungeon.level.solid[c]) {
                            continue;
                        }
                        if (dx + dy > 1 && new Ballistica(cell, c, Ballistica.STOP_TARGET | Ballistica.STOP_SOLID).collisionPos != c) {
                            continue;
                        }
                        Char splashed = Actor.findChar(c);
                        if (splashed == null
                                || splashed == hero
                                || splashed == enemy
                                || splashed.alignment != Char.Alignment.ENEMY
                                || !splashed.isAlive()) {
                            continue;
                        }
                        if (curUser.shoot(splashed, this)) {
                            if (!splashed.isAlive() && killedEnemy == null) {
                                killedEnemy = splashed;
                            }
                        }
                    }
                } finally {
                    isSplashHit = false;
                }
            }

            if (asAbility) {
                hero.belongings.abilityWeapon = previousAbilityWeapon;
                if (killedEnemy != null) {
                    MeleeWeapon.onAbilityKill(hero, killedEnemy);
                }
                MeleeWeapon.afterSpecialAbilityUsed(hero, HandCannonBullet.class);
            }
        }

        @Override
        protected void onThrow(int cell) {
            fireHit(curUser instanceof Hero ? (Hero) curUser : null, cell);
        }

        @Override
        public void throwSound() {
            Sample.INSTANCE.play(Assets.Sounds.ATK_SPIRITBOW, 1, Random.Float(0.87f, 1.15f));
        }

        @Override
        public void cast(final Hero user, final int dst) {
            super.cast(user, dst);
        }
    }
}
