package com.shatteredpixel.shatteredpixeldungeon.effects;

import com.badlogic.gdx.graphics.Pixmap;
import com.shatteredpixel.shatteredpixeldungeon.Assets;
import com.shatteredpixel.shatteredpixeldungeon.tiles.DungeonTilemap;
import com.watabou.gltextures.SmartTexture;
import com.watabou.gltextures.TextureCache;
import com.watabou.glwrap.Blending;
import com.watabou.glwrap.Quad;
import com.watabou.glwrap.Texture;
import com.watabou.noosa.Game;
import com.watabou.noosa.Group;
import com.watabou.noosa.Image;
import com.watabou.noosa.NoosaScript;
import com.watabou.noosa.Visual;
import com.watabou.noosa.particles.PixelParticle;
import com.watabou.utils.Callback;
import com.watabou.utils.PointF;
import com.watabou.utils.Random;

import java.nio.Buffer;
import java.nio.FloatBuffer;

/*
	Eight judgement cuts spread evenly around a point. They fade in over FADE_IN,
	then all spin the same way at the same speed for SPIN_TIME, after which
	they are erased. At 90 deg/s a one second spin is exactly two slots,
	so the set of rays ends up where it started.
 */
public class JudgementRays extends Group {

    public static final int COUNT = 8;
    public static final float FADE_IN = 0.7f;
    public static final float SPIN_TIME = 1f;
    public static final float SPIN_SPEED = 90f;

    // 替换成手绘贴图时，把此处设为贴图资源路径（如 Assets.Effects.XXX），宽高建议为 2 的幂（如 128x32 或 64x32）且左右无缝
    public static Object CURTAIN_TEXTURE = Assets.Effects.JUDGEMENT_CURTAIN;
    public static int CURTAIN_COLOR = 0xD8EEFF;
    public static float CURTAIN_ALPHA = 0.34f;
    public static float CURTAIN_HEIGHT_MAIN = 72;
    public static float CURTAIN_HEIGHT_SUB = 64;

    // 实例级光幕高度（默认继承上面的静态值，可在创建 JudgementRays 后直接修改或调用 setCurtainHeight）
    public float curtainHeightMain = CURTAIN_HEIGHT_MAIN;
    public float curtainHeightSub = CURTAIN_HEIGHT_SUB;

    private static final String NOISE_TEXTURE_KEY = "judgement_curtain_noise";

    private final Image[] rays = new Image[COUNT];
    private final JudgementCurtain curtains;
    private final float baseAngle;
    private final float spinSpeed;
    private float time = 0f;

    //called on the frame the spin ends, before the rays are erased
    public Callback onFinish;

    public JudgementRays(PointF center, float length, float baseAngle) {
        this(center, length, baseAngle, SPIN_SPEED);
    }

    public JudgementRays(PointF center, float length, float baseAngle, float spinSpeed) {
        super();

        this.baseAngle = baseAngle;
        this.spinSpeed = spinSpeed;

        for (int i = 0; i < COUNT; i++) {
            Image ray = Effects.get(Effects.Type.JUDGEMENT_CUT);

            //pivot on the left edge, so each ray sweeps around the centre
            ray.origin.set(0, ray.height / 2f);
            ray.scale.x = length / ray.width;

            ray.x = center.x;
            ray.y = center.y - ray.height / 2f;
            ray.alpha(0f);

            add(ray);
            rays[i] = ray;
        }

        curtains = new JudgementCurtain(center, length);
        add(curtains);

        updateAngles(0f, 0f);
    }

    @Override
    public void update() {
        super.update();

        time += Game.elapsed;

        float alpha = Math.min(1f, time / FADE_IN);
        for (Image ray : rays) {
            ray.alpha(alpha);
        }

        updateAngles(time, alpha);

        if (time >= SPIN_TIME) {
            killAndErase();

            //clear first, so a slow frame cannot report this twice
            Callback callback = onFinish;
            onFinish = null;
            if (callback != null) {
                callback.call();
            }
        }
    }

    public JudgementRays setCurtainHeight(float mainHeight) {
        return setCurtainHeight(mainHeight, mainHeight * 0.72f);
    }

    public JudgementRays setCurtainHeight(float mainHeight, float subHeight) {
        this.curtainHeightMain = mainHeight;
        this.curtainHeightSub = subHeight;
        return this;
    }

    private void updateAngles(float elapsed, float alpha) {
        for (int i = 0; i < COUNT; i++) {
            rays[i].angle = baseAngle + i * 360f / COUNT + spinSpeed * elapsed;
        }
        curtains.updateMesh(baseAngle, spinSpeed, elapsed, alpha, curtainHeightMain, curtainHeightSub);
    }

    // 8 道射线 × 2 层竖直光幕，合批为 1 次 OpenGL drawQuadSet 绘制
    private static class JudgementCurtain extends Visual {

        private static final int LAYERS = 2;
        private static final int TOTAL_QUADS = COUNT * LAYERS;

        private final float length;
        private final SmartTexture texture;
        private final FloatBuffer vertices;
        private final float[] quad = new float[16];

        public JudgementCurtain(PointF center, float length) {
            super(center.x, center.y, 0, 0);
            this.length = length;
            this.texture = getCurtainTexture();
            this.vertices = Quad.createSet(TOTAL_QUADS);

            hardlight(CURTAIN_COLOR);
            alpha(0f);
        }

        public void updateMesh(float baseAngle, float spinSpeed, float elapsed, float fadeAlpha, float mainHeight, float subHeight) {
            alpha(CURTAIN_ALPHA * fadeAlpha);

            ((Buffer) vertices).position(0);

            for (int layer = 0; layer < LAYERS; layer++) {
                float baseH = (layer == 0) ? mainHeight : subHeight;
                // 两层使用不成整数倍的平铺宽度与反向滚动速度，叠加出不重复的流动光幕感
                float tileW = (layer == 0) ? 64f : 89f;
                float scrollSpeed = (layer == 0) ? 24f : -17f;

                for (int i = 0; i < COUNT; i++) {
                    double rad = Math.toRadians(baseAngle + i * 360f / COUNT + spinSpeed * elapsed);
                    float dx = (float) Math.cos(rad) * length;
                    float dy = (float) Math.sin(rad) * length;

                    float h = baseH * (0.9f + 0.1f * (float) Math.sin(elapsed * 6.5f + i * 1.4f + layer * 2.3f));

                    float u0 = (elapsed * scrollSpeed) / tileW + i * 0.23f + layer * 0.41f;
                    float u1 = u0 + length / tileW;

                    // 平行四边形 4 顶点（对应 Quad.VALUES = {0, 1, 2, 0, 2, 3}）：
                    // 顶边统一沿屏幕 -Y 抬起 h，底边紧贴地面射线
                    quad[0] = 0f;
                    quad[1] = -h;
                    quad[2] = u0;
                    quad[3] = 0f;

                    quad[4] = dx;
                    quad[5] = dy - h;
                    quad[6] = u1;
                    quad[7] = 0f;

                    quad[8] = dx;
                    quad[9] = dy;
                    quad[10] = u1;
                    quad[11] = 1f;

                    quad[12] = 0f;
                    quad[13] = 0f;
                    quad[14] = u0;
                    quad[15] = 1f;

                    vertices.put(quad);
                }
            }

            ((Buffer) vertices).position(0);
        }

        @Override
        public void draw() {
            super.draw();

            Blending.setLightMode();

            NoosaScript script = NoosaScript.get();
            texture.bind();

            script.camera(camera());
            script.uModel.valueM4(matrix);
            script.lighting(rm, gm, bm, am, ra, ga, ba, aa);
            script.drawQuadSet(vertices, TOTAL_QUADS);

            Blending.setNormalMode();
        }
    }

    private static SmartTexture getCurtainTexture() {
        if (CURTAIN_TEXTURE != null) {
            SmartTexture custom = TextureCache.get(CURTAIN_TEXTURE);
            custom.wrap(Texture.REPEAT, Texture.CLAMP);
            return custom;
        }
        if (TextureCache.contains(NOISE_TEXTURE_KEY)) {
            return TextureCache.get(NOISE_TEXTURE_KEY);
        }
        SmartTexture generated = createNoiseCurtainTexture();
        TextureCache.add(NOISE_TEXTURE_KEY, generated);
        return generated;
    }

    // 程序化生成 128x32 左右无缝、顶部不规则渐隐的竖向光幕噪点贴图
    private static SmartTexture createNoiseCurtainTexture() {
        final int w = 128;
        final int h = 32;
        Pixmap pixmap = new Pixmap(w, h, Pixmap.Format.RGBA8888);

        java.util.Random rng = new java.util.Random(0x5A17C0DE);
        float[] hOct1 = makeNoiseTable(rng, 8);
        float[] hOct2 = makeNoiseTable(rng, 16);
        float[] hOct3 = makeNoiseTable(rng, 32);
        float[] sOct1 = makeNoiseTable(rng, 24);
        float[] sOct2 = makeNoiseTable(rng, 48);
        float[] wispX = makeNoiseTable(rng, 16);
        float[] wispY = makeNoiseTable(rng, 8);

        float[] colHeight = new float[w];
        float[] colIntensity = new float[w];
        for (int x = 0; x < w; x++) {
            float nh = 0.55f * samplePeriodic1D(hOct1, x, w)
                    + 0.30f * samplePeriodic1D(hOct2, x, w)
                    + 0.15f * samplePeriodic1D(hOct3, x, w);
            colHeight[x] = 0.35f + 0.65f * nh;

            float ns = 0.60f * samplePeriodic1D(sOct1, x, w)
                    + 0.40f * samplePeriodic1D(sOct2, x, w);
            colIntensity[x] = 0.25f + 0.75f * ns * ns;
        }

        for (int y = 0; y < h; y++) {
            // hNorm: 0 在底边（地面射线），1 在顶边（最高处）
            float hNorm = (h - 1 - y) / (float) (h - 1);
            float wy = samplePeriodic1D(wispY, y, h);

            for (int x = 0; x < w; x++) {
                float localH = hNorm / colHeight[x];
                if (localH >= 1f) {
                    pixmap.drawPixel(x, y, 0x00000000);
                    continue;
                }

                // 顶部柔和渐隐，底部轻微收口
                float topFade = (float) Math.pow(1f - localH, 1.7f);
                float bottomFade = (hNorm < 0.08f) ? (0.75f + 0.25f * (hNorm / 0.08f)) : 1f;
                float wisp = 0.78f + 0.22f * samplePeriodic1D(wispX, x + (int) (wy * 12f), w);

                float a = colIntensity[x] * topFade * bottomFade * wisp;
                int alphaByte = Math.max(0, Math.min(255, Math.round(a * 255f)));
                // RGBA8888: 白色 + 计算得到的 alpha，方便通过 hardlight 任意染色
                pixmap.drawPixel(x, y, 0xFFFFFF00 | alphaByte);
            }
        }

        SmartTexture tx = new SmartTexture(pixmap);
        tx.filter(Texture.LINEAR, Texture.LINEAR);
        tx.wrap(Texture.REPEAT, Texture.CLAMP);
        return tx;
    }

    private static float[] makeNoiseTable(java.util.Random rng, int size) {
        float[] table = new float[size];
        for (int i = 0; i < size; i++) {
            table[i] = rng.nextFloat();
        }
        return table;
    }

    private static float samplePeriodic1D(float[] table, int pos, int period) {
        int n = table.length;
        int wrapped = ((pos % period) + period) % period;
        float scaled = wrapped * (float) n / period;
        int i0 = (int) Math.floor(scaled) % n;
        int i1 = (i0 + 1) % n;
        float t = scaled - (float) Math.floor(scaled);
        // 余弦平滑插值
        float smooth = (1f - (float) Math.cos(t * Math.PI)) * 0.5f;
        return table[i0] * (1f - smooth) + table[i1] * smooth;
    }

    // 旋转结束伤害瞬间的路径扬尘容器：8 道射线的可见格共享同一个 Group
    public static class DustBurst extends Group {

        private static final int[] DUST_COLORS = { 0xCFCBC4, 0xB8B4AD, 0xDEDAD2, 0x9E9A93 };

        public void emitCell(int cell, float rayCos, float raySin) {
            PointF center = DungeonTilemap.tileCenterToWorld(cell);
            // 垂直于射线方向，用于让灰尘略微向两侧掀开
            float perpX = -raySin;
            float perpY = rayCos;

            int count = Random.IntRange(1, 2);
            for (int i = 0; i < count; i++) {
                float px = center.x + Random.Float(-6f, 6f);
                float py = center.y + Random.Float(-4f, 5f);
                float side = Random.Float(-18f, 18f);

                DustParticle p = (DustParticle) recycle(DustParticle.class);
                p.resetDust(
                        px,
                        py,
                        perpX * side + Random.Float(-4f, 4f),
                        Random.Float(-38f, -16f) + perpY * side * 0.35f,
                        DUST_COLORS[Random.Int(DUST_COLORS.length)]
                );
            }
        }

        @Override
        public void update() {
            super.update();
            if (countLiving() == 0) {
                killAndErase();
            }
        }
    }

    public static class DustParticle extends PixelParticle {

        private float baseSize;
        private float growSize;

        public void resetDust(float x, float y, float vx, float vy, int color) {
            float life = Random.Float(0.45f, 0.85f);
            baseSize = Random.Float(2.5f, 4.5f);
            growSize = Random.Float(2.5f, 4.5f);

            reset(x, y, color, baseSize, life);
            speed.set(vx, vy);
            // 轻微向下的阻尼加速度：先猛地扬起，再缓慢飘停消散
            acc.set(-vx * 1.4f, 34f);
        }

        @Override
        public void update() {
            super.update();

            float p = left / lifespan; // 1 -> 0
            float progress = 1f - p;
            size(baseSize + growSize * progress);
            // 快速显现后柔和渐隐
            am = (p > 0.85f ? (1f - p) / 0.15f : p) * 0.65f;
        }
    }
}
