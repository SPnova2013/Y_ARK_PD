package com.shatteredpixel.shatteredpixeldungeon.actors.buffs;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.Actor;
import com.shatteredpixel.shatteredpixeldungeon.actors.Char;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroSubClass;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Talent;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Gloompincer;
import com.shatteredpixel.shatteredpixeldungeon.actors.mobs.Mob;
import com.shatteredpixel.shatteredpixeldungeon.effects.CellEmitter;
import com.shatteredpixel.shatteredpixeldungeon.effects.Splash;
import com.shatteredpixel.shatteredpixeldungeon.effects.particles.BlastParticle;
import com.shatteredpixel.shatteredpixeldungeon.items.KindOfWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.SpiritBow;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.MeleeWeapon;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.missiles.MissileWeapon;
import com.shatteredpixel.shatteredpixeldungeon.mechanics.Ballistica;
import com.shatteredpixel.shatteredpixeldungeon.messages.Messages;
import com.shatteredpixel.shatteredpixeldungeon.plants.Blindweed;
import com.shatteredpixel.shatteredpixeldungeon.plants.Dreamfoil;
import com.shatteredpixel.shatteredpixeldungeon.plants.Sorrowmoss;
import com.shatteredpixel.shatteredpixeldungeon.plants.Starflower;
import com.shatteredpixel.shatteredpixeldungeon.plants.Stormvine;
import com.shatteredpixel.shatteredpixeldungeon.plants.Swiftthistle;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroAnimProfile;
import com.shatteredpixel.shatteredpixeldungeon.sprites.HeroSprite;
import com.shatteredpixel.shatteredpixeldungeon.sprites.ItemSpriteSheet;
import com.shatteredpixel.shatteredpixeldungeon.ui.ActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.BuffIndicator;
import com.shatteredpixel.shatteredpixeldungeon.ui.HeroIcon;
import com.shatteredpixel.shatteredpixeldungeon.ui.QuickSlotButton;
import com.shatteredpixel.shatteredpixeldungeon.ui.SubActionIndicator;
import com.shatteredpixel.shatteredpixeldungeon.utils.GLog;
import com.watabou.noosa.Camera;
import com.watabou.noosa.audio.Sample;
import com.watabou.utils.Bundle;
import com.watabou.utils.Callback;
import com.watabou.utils.Random;
import com.watabou.utils.Reflection;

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
        Hero hero = Dungeon.hero;
        if (hero == null) return;

        Char ch = null;
        if(object != -1){
             ch = (Char) Actor.findById(object);
            if (ch == null) return;
        }else{
            float closestDist = Float.MAX_VALUE;
            for (Char c : Actor.chars()){
                float curDist = Dungeon.level.trueDistance(target.pos, c.pos);
                if (c.invisible > 0) curDist += 1000;
                Ballistica bolt = new Ballistica(target.pos, c.pos, Ballistica.PROJECTILE);
                if (bolt.collisionPos == c.pos && curDist < closestDist && c != target && c.alignment == Char.Alignment.ENEMY){
                    ch = c;
                    closestDist = curDist;
                }
            }
            if (ch == null) return;
        }
        HandCannonBullet bullet = Reflection.newInstance(HandCannonBullet.class);
        if (bullet == null) return;

        int cell = QuickSlotButton.autoAim(ch, bullet);
        if (cell == -1) return;

        if(hero.hasTalent(Talent.SWORD_HANDGONNE))Buff.prolong(ch, DebuffLevitate.class, DebuffLevitate.DURATION);
        bullet.cast(hero, cell);
        if (hero.sprite instanceof HeroSprite) {
            ((HeroSprite) hero.sprite).playExtra(HeroAnimProfile.EXTRA_HAND_CANNON, cell, new Callback(){
                @Override
                public void call() {
                    if(hero.hasTalent(Talent.SWORD_HANDGONNE) && hero.pointsInTalent(Talent.SWORD_HANDGONNE) >= 2){
                        bullet.cast(hero, cell);
                        ((HeroSprite) hero.sprite).playExtra(HeroAnimProfile.EXTRA_HAND_CANNON, cell);
                    }
                }
            });
        }
        detach();
    }

    public static class HandCannonBullet extends MissileWeapon {
        {
            image = ItemSpriteSheet.HAND_CANNON_BULLET;

            hitSound = Assets.Sounds.HIT_ARROW;

            tier = 1;
        }

        @Override
        public int damageRoll(Char owner) {
            return 1;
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
        @Override
        protected void onThrow( int cell ) {
            Char enemy = Actor.findChar( cell );
            Hero hero = curUser instanceof Hero ? (Hero) curUser : null;

            //sword_handgonne makes the follow-up shot count as a special duelist ability:
            //it joins the ability talent bookkeeping, but spends no weapon charge and does not refresh the mark.
            boolean asAbility = hero != null && hero.hasTalent(Talent.SWORD_HANDGONNE);
            KindOfWeapon previousAbilityWeapon = hero != null ? hero.belongings.abilityWeapon : null;
            if (asAbility) {
                hero.belongings.abilityWeapon = this;
                MeleeWeapon.beforeSpecialAbilityUsed(hero, enemy);
            }
            boolean hit = false;
            if (enemy == null || enemy == curUser) {
                parent = null;
                Splash.at( cell, 0xCC99FFFF, 1 );
            } else {
                hit = curUser.shoot( enemy, this );
                if (!hit) {
                    Splash.at(cell, 0xCC99FFFF, 1);
                }
            }

            if (asAbility) {

                hero.belongings.abilityWeapon = previousAbilityWeapon;
                if (hit && enemy != null && !enemy.isAlive()) {
                    MeleeWeapon.onAbilityKill(hero, enemy);
                }
                MeleeWeapon.afterSpecialAbilityUsed(hero, HandCannonBullet.class);
            }
        }

        @Override
        public void throwSound() {
            Sample.INSTANCE.play( Assets.Sounds.ATK_SPIRITBOW, 1, Random.Float(0.87f, 1.15f) );
        }
        @Override
        public void cast(final Hero user, final int dst) {
            super.cast(user, dst);
        }
    }
}
