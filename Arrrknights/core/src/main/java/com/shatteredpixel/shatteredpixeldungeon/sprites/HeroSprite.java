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

package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.weapon.melee.SakuraSword;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.noosa.Camera;
import com.watabou.noosa.Image;
import com.watabou.noosa.TextureFilm;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.RectF;

import java.util.HashMap;

public class HeroSprite extends CharSprite {
	private static final int FRAME_WIDTH	= 36;
	private static final int FRAME_HEIGHT	= 36;

	private static final int RUN_FRAMERATE	= 20;

	private static TextureFilm tiers;

	protected Animation fly;
	protected Animation read;
	private final HashMap<String, Animation> extraAnims = new HashMap<>();

	public HeroSprite() {
		super();

		texture(Dungeon.hero.heroClass.spritesheet());
		updateArmor();

		link( Dungeon.hero );

		if (ch.isAlive())
			idle();
		else
			die();
	}

	public void updateArmor() {
		texture(Dungeon.hero.heroClass.spritesheet());
		HeroAnimProfile.forHero(Dungeon.hero).applyToHero(this, Dungeon.hero, extraAnims);

		if (Dungeon.hero.isAlive())
			idle();
		else
			die();
	}

	/**
	 * 播放按名称注册的角色/皮肤专属动画；若当前配置未定义该动作，则自动回退到 attack。
	 */
	public void playExtra(String key) {
		playExtra(key, -1, null);
	}

	public void playExtra(String key, int targetCell) {
		playExtra(key, targetCell, null);
	}

	public void playExtra(String key, int targetCell, final Callback onComplete) {
		if (targetCell >= 0 && ch != null) {
			turnTo(ch.pos, targetCell);
		}
		animCallback = new Callback() {
			@Override
			public void call() {
				if (onComplete != null) {
					onComplete.call();
				}
				if (finished) {
					idle();
				}
			}
		};
		Animation anim = extraAnims.get(key);
		play(anim != null ? anim : attack, true);
	}

	@Override
	public void place( int p ) {
		super.place( p );
		Camera.main.panTo(center(), 5f);
	}

	@Override
	public void move( int from, int to ) {
		super.move( from, to );
		if (ch != null && ch.flying) {
			play( fly );
		}
		Camera.main.panFollow(this, 20f);
	}

	@Override
	public void idle() {
		super.idle();
		if (ch != null && ch.flying) {
			play( fly );
		}
	}

	@Override
	public void jump( int from, int to, Callback callback ) {
		super.jump( from, to, callback );
		Animation gawain = extraAnims.get(HeroAnimProfile.EXTRA_GAWAIN);
		play(gawain != null ? gawain : fly);
	}

	@Override
	public void jump( int from, int to, float height, float duration , Callback callback) {
		super.jump(from, to, height, duration, callback);
		Animation gawain = extraAnims.get(HeroAnimProfile.EXTRA_GAWAIN);
		play(gawain != null ? gawain : fly);
	}

	public void BoD() {
		Animation bod = extraAnims.get(HeroAnimProfile.EXTRA_BOD);
		play(bod != null ? bod : specialAfterAttack);
	}

	public void read() {
		animCallback = new Callback() {
			@Override
			public void call() {
				idle();
				ch.onOperateComplete();
			}
		};
		play( read );
	}

	@Override
	public void bloodBurstA(PointF from, int damage) {
		//Does nothing.
	}

	@Override
	public void update() {
		sleeping = ch.isAlive() && ((Hero)ch).resting;

		super.update();
	}

	public void sprint( float speed ) {
		run.delay = 1f / speed / RUN_FRAMERATE;
	}

	public static TextureFilm tiers() {
		if (tiers == null) {
			SmartTexture texture = TextureCache.get( Assets.Sprites.AMIYA );
			tiers = new TextureFilm( texture, texture.width, FRAME_HEIGHT );
		}

		return tiers;
	}

	public static PointF getAvatarFrameSize(HeroClass cl, int skinId) {
		HeroAnimProfile profile = HeroAnimProfile.forSkin(cl, skinId);
		return new PointF(profile.avatarW, profile.avatarH);
	}

	public static Image avatar(HeroClass cl, int armorTier) {
		return avatar(cl, armorTier, 0);
	}

	public static Image avatar(HeroClass cl, int armorTier, int skinId) {
		PointF frameSize = getAvatarFrameSize(cl, skinId);
		int frameWidth = (int)frameSize.x;
		int frameHeight = (int)frameSize.y;

		RectF patch = tiers().get(armorTier);
		Image avatar = new Image(cl.spritesheet());

		RectF frame = avatar.texture.uvRect(1, 0, frameWidth, frameHeight);
		frame.shift(patch.left, patch.top);
		avatar.frame(frame);

		return avatar;
	}

	public static Image avatar_de( HeroClass cl, int armorTier ) {

		RectF patch = tiers().get( armorTier );
		Image avatar = new Image( cl.spritesheet_de() );
		RectF frame = avatar.texture.uvRect( 1, 0, FRAME_WIDTH, FRAME_HEIGHT );
		frame.shift( patch.left, patch.top );
		avatar.frame( frame );

		return avatar;
	}

	@Override
	public void onComplete(Animation anim) {
		if (anim == attack &&
				Dungeon.hero.CharSkin != 0 &&
				Dungeon.hero.CharSkinClass.isAllowSpecialAfterAttack()) {

			super.onComplete(anim);
			playSpecialAfterAttack();

		} else {
			super.onComplete(anim);
		}
	}

	private void playSpecialAfterAttack() {
		final Callback originalCallback = animCallback;
		super.isMoving = true;
		animCallback = new Callback() {
			@Override
			public void call() {
				animCallback = originalCallback;
				synchronized (HeroSprite.this) {
					isMoving = false;
					HeroSprite.this.notify();
				}
				idle();
			}
		};
		if (Dungeon.hero.getEnemy() != null
				&& !Dungeon.hero.getEnemy().isAlive()
				&& Dungeon.hero.CharSkin == Hero.TENMA
				&& Dungeon.hero.belongings.weapon instanceof SakuraSword
				&& (((SakuraSword)Dungeon.hero.belongings.weapon).isExMode()
						|| ((SakuraSword)Dungeon.hero.belongings.weapon).charge == 0)) {
			BoD();
		} else {
			play(specialAfterAttack);
		}
	}
}
