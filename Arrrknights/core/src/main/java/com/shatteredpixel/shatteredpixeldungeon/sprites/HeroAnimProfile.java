package com.shatteredpixel.shatteredpixeldungeon.sprites;

import com.shatteredpixel.shatteredpixeldungeon.Dungeon;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.Hero;
import com.shatteredpixel.shatteredpixeldungeon.actors.hero.HeroClass;
import com.shatteredpixel.shatteredpixeldungeon.items.armor.PlateArmor;
import com.watabou.noosa.MovieClip;
import com.watabou.noosa.TextureFilm;

import java.util.HashMap;
import java.util.Map;

/**
 * 统一管理主角、换装皮肤以及镜像/虹卫分身的动画帧配置。
 * 新增非典型皮肤或角色专属动作时，只需在此类登记，无需重复修改多个 Sprite 类。
 */
public class HeroAnimProfile {

	public static final String EXTRA_BOD = "bod";
	public static final String EXTRA_GAWAIN = "gawain";
	public static final String EXTRA_HAND_CANNON = "hand_cannon";
	public static final String EXTRA_IRENE_JUDGEMENT = "irene_judgement";

	public static class AnimSpec {
		public final int fps;
		public final boolean looped;
		public final int[] frames;

		public AnimSpec(int fps, boolean looped, int... frames) {
			this.fps = fps;
			this.looped = looped;
			this.frames = frames;
		}

		public MovieClip.Animation build(TextureFilm film) {
			MovieClip.Animation anim = new MovieClip.Animation(fps, looped);
			Object[] boxed = new Object[frames.length];
			for (int i = 0; i < frames.length; i++) {
				boxed[i] = frames[i];
			}
			anim.frames(film, boxed);
			return anim;
		}
	}

	public int frameW;
	public int frameH;
	public int avatarW;
	public int avatarH;
	public boolean useTiers;

	public AnimSpec idle;
	public AnimSpec cloneIdle;
	public AnimSpec specialIdle;
	public AnimSpec run;
	public AnimSpec die;
	public AnimSpec attack;
	public AnimSpec sAttack;
	public AnimSpec zap;
	public AnimSpec operate;
	public AnimSpec eat;
	public AnimSpec fly;
	public AnimSpec read;
	public AnimSpec specialAfterAttack;
	public final HashMap<String, AnimSpec> extras = new HashMap<>();

	public HeroAnimProfile(int frameW, int frameH, boolean useTiers) {
		this.frameW = frameW;
		this.frameH = frameH;
		this.avatarW = frameW;
		this.avatarH = frameH;
		this.useTiers = useTiers;
	}

	private HeroAnimProfile copy() {
		HeroAnimProfile p = new HeroAnimProfile(frameW, frameH, useTiers);
		p.avatarW = avatarW;
		p.avatarH = avatarH;
		p.idle = idle;
		p.cloneIdle = cloneIdle;
		p.specialIdle = specialIdle;
		p.run = run;
		p.die = die;
		p.attack = attack;
		p.sAttack = sAttack;
		p.zap = zap;
		p.operate = operate;
		p.eat = eat;
		p.fly = fly;
		p.read = read;
		p.specialAfterAttack = specialAfterAttack;
		p.extras.putAll(extras);
		return p;
	}

	private HeroAnimProfile avatarSize(int w, int h) {
		this.avatarW = w;
		this.avatarH = h;
		return this;
	}

	private HeroAnimProfile extra(String key, int fps, boolean looped, int... frames) {
		extras.put(key, new AnimSpec(fps, looped, frames));
		return this;
	}

	private static AnimSpec spec(int fps, boolean looped, int... frames) {
		return new AnimSpec(fps, looped, frames);
	}

	// ==================== 预定义配置表 ====================

	private static final HeroAnimProfile DEFAULT = buildDefault();
	private static final HeroAnimProfile IRENE_DEFAULT = DEFAULT.copy()
			.extra(EXTRA_HAND_CANNON, 25, false, 50, 51, 52, 53, 54, 55)
			.extra(EXTRA_IRENE_JUDGEMENT, 42, false, 56, 57, 58, 59, 60, 61);

	private static final HeroAnimProfile HINA = buildHina();
	private static final HeroAnimProfile NEURO = buildNeuro();
	private static final HeroAnimProfile WISADEL = buildWisadel();
	private static final HeroAnimProfile TENMA = buildTenma();
	private static final HeroAnimProfile ES = buildEs();
	private static final HeroAnimProfile NEURO_V2 = buildNeuroV2();
	private static final HeroAnimProfile NEURO_CAT = buildNeuroCat();

	private static HeroAnimProfile buildDefault() {
		HeroAnimProfile p = new HeroAnimProfile(36, 34, true).avatarSize(36, 36);
		p.idle = spec(7, true,
				41, 42, 43, 44, 45, 46, 41, 42, 43, 44, 45, 46,
				41, 42, 43, 44, 45, 46, 41, 42, 43, 44, 45, 46,
				41, 42, 43, 47, 48, 46);
		p.cloneIdle = spec(1, true, 0, 0, 0);
		p.run = spec(20, true, 1, 2, 3, 4, 5, 6, 7, 8);
		p.die = spec(8, false, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36);
		p.attack = spec(25, false, 9, 10, 11, 12, 13, 14, 15, 16, 17);
		p.sAttack = spec(15, false, 9, 11, 14, 16);
		p.operate = spec(8, false, 37, 38, 37, 38);
		p.fly = spec(1, true, 39, 40);
		p.read = spec(10, false, 18, 19, 20, 21, 22, 23, 24, 25, 25, 25);
		return p;
	}

	private static HeroAnimProfile buildHina() {
		HeroAnimProfile p = new HeroAnimProfile(50, 40, false);
		p.idle = spec(7, true,
				53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53,
				45, 46, 47, 48, 49, 50, 51, 52, 53,
				53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53, 53,
				54, 55, 56, 57, 58, 59, 60,
				53, 53, 53, 53, 53, 53, 53, 61, 62, 63);
		p.run = spec(20, true, 1, 2, 3, 4, 5, 6, 7, 8);
		p.die = spec(8, false, 29, 30, 31, 32, 33, 34, 35, 36, 37, 38, 39);
		p.attack = spec(25, false, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19, 20);
		p.operate = spec(8, false, 40, 41, 40, 41);
		p.fly = spec(8, true, 42, 43, 44);
		p.read = spec(10, false, 21, 22, 23, 24, 25, 26, 27, 28);
		return p;
	}

	private static HeroAnimProfile buildNeuro() {
		HeroAnimProfile p = new HeroAnimProfile(36, 36, false);
		p.idle = spec(7, false,
				41, 41, 41, 41, 41, 41, 41, 41, 41, 41, 41, 41, 41,
				41, 41, 41, 41, 41, 41, 41, 41, 41, 41, 41, 41, 41,
				42, 43, 44, 45, 46, 45, 46, 45, 46, 45, 46, 45, 46, 45, 46);
		p.cloneIdle = spec(7, true, 41);
		p.specialIdle = spec(7, true, 45, 46);
		p.run = spec(20, true, 1, 2, 3, 4, 5, 6, 7, 8);
		p.die = spec(8, false, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36);
		p.attack = spec(25, false, 9, 10, 11, 12, 13, 14, 15, 16, 17, 18, 19);
		p.operate = spec(8, false, 37, 38, 37, 38);
		p.eat = spec(8, false, 47, 48, 49, 50, 51, 52, 53);
		p.fly = spec(1, true, 39, 39, 40, 40);
		p.read = spec(10, false, 20, 21, 22, 23, 24, 25);
		return p;
	}

	private static HeroAnimProfile buildWisadel() {
		HeroAnimProfile p = new HeroAnimProfile(36, 36, true);
		p.idle = spec(7, true, 41, 42, 43, 44, 45, 46, 47, 48);
		p.run = spec(20, true, 1, 2, 3, 4, 5, 6, 7, 8);
		p.die = spec(8, false, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36);
		p.attack = spec(16, false, 9, 10, 11, 12, 13, 14, 15, 16, 17);
		p.operate = spec(8, false, 37, 38, 37, 38);
		p.fly = spec(1, true, 39, 40);
		p.read = spec(10, false, 18, 19, 20, 21, 22, 23, 24, 25);
		return p;
	}

	private static HeroAnimProfile buildTenma() {
		HeroAnimProfile p = new HeroAnimProfile(36, 36, false);
		p.idle = spec(7, true, 41, 42, 43, 44, 45, 46, 47, 48);
		p.run = spec(20, true, 1, 2, 3, 4, 5, 6, 7, 8);
		p.die = spec(8, false, 26, 27, 28, 29, 30, 31, 32, 33, 34, 35, 36);
		p.attack = spec(16, false, 9, 10, 11, 12, 13, 14, 15, 16, 17);
		p.operate = spec(8, false, 37, 38, 37, 38);
		p.fly = spec(1, true, 39, 40);
		p.read = spec(10, false, 18, 19, 20, 21, 22, 23, 24, 25);
		p.specialAfterAttack = spec(16, false, 49, 50, 51, 52, 53);
		p.extra(EXTRA_BOD, 1, false, 54, 55);
		return p;
	}

	private static HeroAnimProfile buildEs() {
		HeroAnimProfile p = new HeroAnimProfile(80, 50, false).avatarSize(80, 60);
		p.idle = spec(5, true,
				61, 62, 63, 64, 61, 62, 63, 64, 61, 62, 63, 64,
				61, 62, 63, 64, 61, 62, 63, 64, 65, 65, 65, 65);
		p.run = spec(20, true, 1, 2, 3, 4, 5, 6, 7, 8, 9, 10);
		p.die = spec(8, false, 50, 51, 52, 53, 54, 55, 56);
		p.attack = spec(18, false, 11, 12, 13, 14, 15, 16, 17, 18);
		p.operate = spec(8, false, 57, 58);
		p.fly = spec(8, true, 59, 60);
		p.read = spec(15, false,
				19, 20, 21, 22, 23, 24, 25, 26, 27, 28, 29, 30, 31, 32, 33, 34,
				35, 36, 37, 38, 39, 40, 41, 42, 43, 44, 45, 46, 47, 48, 49);
		p.extra(EXTRA_GAWAIN, 30, false,
				66, 67, 68, 69, 70, 71, 72, 73, 74, 75, 76, 77, 78, 79, 80);
		return p;
	}

	// NEURO_ANGEL / NEURO_JOKER / NEURO_WITCH 共用的标准模板
	private static HeroAnimProfile buildNeuroV2() {
		HeroAnimProfile p = new HeroAnimProfile(36, 36, false);
		p.idle = spec(7, false, 0);
		p.cloneIdle = spec(7, true, 0);
		p.run = spec(20, true, 25, 26, 27, 28, 29, 30, 31, 32);
		p.die = spec(8, false, 33, 34, 35, 36, 37, 38, 39, 40, 41, 42, 43);
		p.attack = spec(25, false, 44, 45, 46, 47, 48, 49, 50, 51, 52);
		p.operate = spec(8, false, 10, 11, 12, 13, 14, 15, 16, 17);
		p.eat = spec(8, false, 18, 19, 20, 21, 22, 23, 24);
		p.fly = spec(1, true, 8, 9);
		p.read = spec(10, false, 0, 1, 2, 3, 4, 5, 6, 7);
		return p;
	}

	// NEURO_CAT 复用 NEURO_V2，仅覆写待机与读书动画
	private static HeroAnimProfile buildNeuroCat() {
		HeroAnimProfile p = NEURO_V2.copy();
		p.idle = spec(7, false,
				0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
				0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0, 0,
				1, 2, 3, 4, 5, 6, 7, 6, 7, 6, 7, 6, 7);
		p.specialIdle = spec(7, true, 6, 7);
		p.read = p.operate;
		return p;
	}

	// ==================== 解析与应用 ====================

	public static HeroAnimProfile forHero(Hero hero) {
		if (hero == null) return DEFAULT;
		return forSkin(hero.heroClass, hero.CharSkin);
	}

	public static HeroAnimProfile forSkin(HeroClass cls, int skinId) {
		switch (skinId) {
			case Hero.HINA:
				return HINA;
			case Hero.NEURO:
				return NEURO;
			case Hero.WISADEL:
				return WISADEL;
			case Hero.TENMA:
				return TENMA;
			case Hero.ES:
				return ES;
			case Hero.NEURO_ANGEL:
			case Hero.NEURO_JOKER:
			case Hero.NEURO_WITCH:
				return NEURO_V2;
			case Hero.NEURO_CAT:
				return NEURO_CAT;
			default:
				if (cls == HeroClass.IRENE) {
					return IRENE_DEFAULT;
				}
				return DEFAULT;
		}
	}

	private TextureFilm createFilm(CharSprite sprite, int tier) {
		if (useTiers) {
			// 按当前贴图自身的实际宽度切分护甲行，避免贴图加宽（如 irene.png 新增帧）后与 amiya.png 宽度不一致导致 UV 偏移滚动
			TextureFilm spriteTiers = new TextureFilm(sprite.texture, sprite.texture.width, 36);
			return new TextureFilm(spriteTiers, tier, frameW, frameH);
		}
		return new TextureFilm(sprite.texture, frameW, frameH);
	}

	public void applyToHero(HeroSprite sprite, Hero hero, Map<String, MovieClip.Animation> extraAnims) {
		TextureFilm film = createFilm(sprite, hero.tier());

		sprite.idle = idle.build(film);
		// 维什戴尔皮肤穿板甲或带三技能时待机不循环
		if (hero.CharSkin == Hero.WISADEL
				&& (hero.belongings.armor instanceof PlateArmor || hero.SK3 != null)) {
			sprite.idle.looped = false;
		}

		sprite.run = run.build(film);
		sprite.die = die.build(film);
		sprite.attack = attack.build(film);
		sprite.Sattack = (sAttack != null) ? sAttack.build(film) : sprite.attack.clone();
		sprite.zap = (zap != null) ? zap.build(film) : sprite.attack.clone();
		sprite.operate = operate.build(film);
		sprite.eat = (eat != null) ? eat.build(film) : sprite.operate.clone();
		sprite.fly = fly.build(film);
		sprite.read = read.build(film);

		sprite.specialIdle = (specialIdle != null) ? specialIdle.build(film) : sprite.idle.clone();
		if (specialAfterAttack != null) {
			sprite.specialAfterAttack = specialAfterAttack.build(film);
		} else {
			sprite.specialAfterAttack = new MovieClip.Animation(1, false);
			sprite.specialAfterAttack.frames(sprite.attack.frames[sprite.attack.frames.length - 1]);
		}

		extraAnims.clear();
		for (Map.Entry<String, AnimSpec> entry : extras.entrySet()) {
			extraAnims.put(entry.getKey(), entry.getValue().build(film));
		}
	}

	public void applyToClone(MobSprite sprite, int tier) {
		Hero hero = Dungeon.hero;
		int resolvedTier = (hero != null && hero.CharSkin == Hero.WISADEL) ? hero.tier() : tier;
		TextureFilm film = createFilm(sprite, resolvedTier);

		AnimSpec chosenIdle = (cloneIdle != null) ? cloneIdle : idle;
		sprite.idle = chosenIdle.build(film);
		if (hero != null && hero.CharSkin == Hero.WISADEL
				&& (hero.belongings.armor instanceof PlateArmor || hero.SK3 != null)) {
			sprite.idle.looped = false;
		}

		sprite.run = run.build(film);
		sprite.die = die.build(film);
		sprite.attack = attack.build(film);
		sprite.Sattack = (sAttack != null) ? sAttack.build(film) : sprite.attack.clone();
		sprite.zap = (zap != null) ? zap.build(film) : sprite.attack.clone();
		sprite.operate = operate.build(film);
		sprite.eat = (eat != null) ? eat.build(film) : sprite.operate.clone();
		if (specialIdle != null) {
			sprite.specialIdle = specialIdle.build(film);
		}
	}
}
