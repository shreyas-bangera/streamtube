package com.liskovsoft.smartyoutubetv2.tv.phone;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PathMeasure;
import android.graphics.RadialGradient;
import android.graphics.RectF;
import android.graphics.Shader;
import android.util.AttributeSet;
import android.view.View;

import java.util.Random;

/**
 * Seasonal decorations drawn over the Home header: a string of twinkling lights along the top, gently falling snow,
 * and now and then Santa's sleigh with its reindeer flying across, leaving a trail of golden sparkles. Lights, snow
 * and sparkles are drawn in code, so they stay sharp on any screen; the sleigh is a picture from the theme site.
 * Set up from the theme manifest.
 */
public class PhoneSeasonalDecor extends View {
    /** What to draw; null parts are off */
    static final class Config {
        int[] lightColors;     // null: no lights
        float lightSpacingDp = 30;
        boolean twinkle = true;
        int snowAmount;        // flakes per 400dp of width; 0: no snow
        float snowSpeed = 1f;
        float snowSize = 1f;
        int snowColor = Color.WHITE;
        int[] ornamentColors;  // glass baubles hanging from the light string; null: none
        boolean holly;         // holly sprigs at the two ends of the string
        int starAmount;        // twinkling stars in the header, per 400dp of width; 0: none
        int starColor = 0xFFFFE9A8;
        String sleighUrl;      // null: no sleigh
        float sleighEverySec = 40;
        float sleighHeightDp = 38;
        float sleighSpeed = 1f;

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Config)) {
                return false;
            }
            Config c = (Config) o;
            return java.util.Arrays.equals(lightColors, c.lightColors) && lightSpacingDp == c.lightSpacingDp
                    && twinkle == c.twinkle && snowAmount == c.snowAmount && snowSpeed == c.snowSpeed
                    && snowSize == c.snowSize && snowColor == c.snowColor
                    && java.util.Arrays.equals(ornamentColors, c.ornamentColors) && holly == c.holly
                    && starAmount == c.starAmount && starColor == c.starColor
                    && java.util.Objects.equals(sleighUrl, c.sleighUrl) && sleighEverySec == c.sleighEverySec
                    && sleighHeightDp == c.sleighHeightDp && sleighSpeed == c.sleighSpeed;
        }

        @Override
        public int hashCode() {
            return java.util.Arrays.hashCode(lightColors) * 31 + snowAmount;
        }
    }

    private static final int MAX_FLAKES = 160;

    private final float mDensity;
    private final Paint mWire = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mBulb = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mCap = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mGlow = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mFlake = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mWirePath = new Path();
    private final RectF mRect = new RectF();
    private final Random mRandom = new Random(25);

    private Config mConfig;
    private float[] mBulbX = new float[0];
    private float[] mBulbY = new float[0];
    private float[] mBulbAngle = new float[0];
    private float[] mBulbPhase = new float[0];
    private float[] mFlakeX = new float[0];
    private float[] mFlakeY = new float[0];
    private float[] mFlakeR = new float[0];
    private float[] mFlakeSpeed = new float[0];
    private float[] mFlakeSway = new float[0];
    private float[] mFlakePhase = new float[0];
    // Santa's sleigh: flies across now and then (see drawSleigh)
    private static final int MAX_SPARKLES = 90;
    private final Paint mSleighPaint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
    private final Paint mSparkle = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mStar = new Path();
    private android.graphics.Bitmap mSleigh;
    private long mFlightStart = -1;
    private long mNextFlight = -1;
    private float mLastSparkle;
    private final float[] mSparkX = new float[MAX_SPARKLES];
    private final float[] mSparkY = new float[MAX_SPARKLES];
    private final float[] mSparkAge = new float[MAX_SPARKLES];
    private final float[] mSparkSize = new float[MAX_SPARKLES];
    private final float[] mSparkDrift = new float[MAX_SPARKLES];
    private final boolean[] mSparkGold = new boolean[MAX_SPARKLES];
    private int mSparkNext;

    // Baubles hang from the lowest point of each loop of the string; stars twinkle in the header
    private final Paint mOrnament = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Paint mDetail = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final Path mLeaf = new Path();
    private float[] mOrnX = new float[0];
    private float[] mOrnY = new float[0];
    private float[] mOrnPhase = new float[0];
    private Shader[] mOrnShaders = new Shader[0];
    private float[] mStarX = new float[0];
    private float[] mStarY = new float[0];
    private float[] mStarR = new float[0];
    private float[] mStarPhase = new float[0];
    private float mWireTop;

    private float mTopInset;
    private long mLastFrame;
    private boolean mRunning;

    public PhoneSeasonalDecor(Context context) {
        this(context, null);
    }

    public PhoneSeasonalDecor(Context context, AttributeSet attrs) {
        super(context, attrs);
        mDensity = context.getResources().getDisplayMetrics().density;
        mWire.setStyle(Paint.Style.STROKE);
        mWire.setStrokeWidth(1.4f * mDensity);
        mWire.setColor(0xFF5E6B57);
        mCap.setColor(0xFF6B6B5E);
        setWillNotDraw(false);
        setClickable(false);
        setFocusable(false);
        setImportantForAccessibility(IMPORTANT_FOR_ACCESSIBILITY_NO);
    }

    /** The sleigh's picture, once it's downloaded (null: none) */
    void setSleigh(android.graphics.Bitmap sleigh) {
        mSleigh = sleigh;
        mFlightStart = -1;
        mNextFlight = sleigh != null ? android.os.SystemClock.uptimeMillis() + 2500 : -1; // a first flight soon after Home shows
        updateRunning();
        invalidate();
    }

    /** null hides the decorations */
    void setConfig(Config config) {
        if (config == null || mConfig == null || !java.util.Objects.equals(config.sleighUrl, mConfig.sleighUrl)) {
            mSleigh = null; // another picture (or none): the theme hands the new one over when it's loaded
            mFlightStart = -1;
            mNextFlight = -1;
        }
        mConfig = config;
        mGlows = new Shader[0];
        mOrnShaders = new Shader[0];
        setVisibility(config != null ? VISIBLE : GONE);
        layoutDecor();
        updateRunning();
        invalidate();
    }

    /** Lights hang below the status bar */
    void setTopInset(int inset) {
        if (mTopInset != inset) {
            mTopInset = inset;
            layoutDecor();
            invalidate();
        }
    }

    @Override
    protected void onSizeChanged(int w, int h, int oldw, int oldh) {
        super.onSizeChanged(w, h, oldw, oldh);
        layoutDecor();
    }

    @Override
    protected void onAttachedToWindow() {
        super.onAttachedToWindow();
        updateRunning();
    }

    @Override
    protected void onDetachedFromWindow() {
        super.onDetachedFromWindow();
        mRunning = false;
    }

    @Override
    protected void onVisibilityChanged(View changedView, int visibility) {
        super.onVisibilityChanged(changedView, visibility);
        updateRunning();
    }

    private void updateRunning() {
        boolean animate = ValueAnimator.areAnimatorsEnabled(); // "Remove animations" keeps it still
        boolean run = mConfig != null && isAttachedToWindow() && isShown() && animate;
        if (run && !mRunning) {
            mLastFrame = 0;
            postInvalidateOnAnimation();
        }
        mRunning = run;
    }

    private void layoutDecor() {
        int w = getWidth();
        int h = getHeight();
        if (mConfig == null || w == 0 || h == 0) {
            return;
        }

        // Lights: the wire sags between hooks; bulbs hang from it at even steps
        mWirePath.reset();
        if (mConfig.lightColors != null && mConfig.lightColors.length > 0) {
            // Along the bottom edge of the status bar: under the clock, over the logo
            float top = Math.max(1.5f * mDensity, mTopInset - 5 * mDensity);
            float span = Math.max(90 * mDensity, Math.min(150 * mDensity, w / 6f));
            int spans = Math.max(1, Math.round(w / span));
            span = (float) w / spans;
            float sag = 4.5f * mDensity;
            mWireTop = top;
            mWirePath.moveTo(-2 * mDensity, top);
            boolean ornaments = mConfig.ornamentColors != null && mConfig.ornamentColors.length > 0;
            mOrnX = new float[ornaments ? spans : 0];
            mOrnY = new float[ornaments ? spans : 0];
            mOrnPhase = new float[ornaments ? spans : 0];
            for (int i = 0; i < spans; i++) {
                float x0 = i * span;
                mWirePath.quadTo(x0 + span / 2f, top + sag * 2, x0 + span, top);
                if (ornaments) {
                    mOrnX[i] = x0 + span / 2f; // the lowest point of the loop (a quad's middle sits halfway down)
                    mOrnY[i] = top + sag;
                    mOrnPhase[i] = mRandom.nextFloat() * 6.28f;
                }
            }
            PathMeasure measure = new PathMeasure(mWirePath, false);
            float step = Math.max(18, mConfig.lightSpacingDp) * mDensity;
            int count = (int) (measure.getLength() / step);
            mBulbX = new float[count];
            mBulbY = new float[count];
            mBulbAngle = new float[count];
            mBulbPhase = new float[count];
            float[] pos = new float[2];
            float[] tan = new float[2];
            for (int i = 0; i < count; i++) {
                measure.getPosTan(step * (i + 0.5f), pos, tan);
                mBulbX[i] = pos[0];
                mBulbY[i] = pos[1];
                // Bulbs hang down, tilted a little with the wire
                mBulbAngle[i] = (float) Math.toDegrees(Math.atan2(tan[1], tan[0])) * 0.5f;
                mBulbPhase[i] = mRandom.nextFloat() * 6.28f;
            }
        } else {
            mBulbX = new float[0];
            mOrnX = new float[0];
        }

        // Stars: scattered over the header below the status bar, away from the very edges
        int stars = mConfig.starAmount <= 0 ? 0 : Math.min(60, Math.round(mConfig.starAmount * w / (400 * mDensity)));
        mStarX = new float[stars];
        mStarY = new float[stars];
        mStarR = new float[stars];
        mStarPhase = new float[stars];
        for (int i = 0; i < stars; i++) {
            mStarX[i] = (0.03f + 0.94f * mRandom.nextFloat()) * w;
            // In the logo row only, not over the section buttons below it
            mStarY[i] = mTopInset + (0.14f + 0.36f * mRandom.nextFloat()) * Math.max(1, h - mTopInset);
            mStarR[i] = (1.1f + mRandom.nextFloat() * 1.6f) * mDensity;
            mStarPhase[i] = mRandom.nextFloat() * 6.28f;
        }

        // Snow: spread over the whole area to begin with
        int flakes = mConfig.snowAmount <= 0 ? 0 : Math.min(MAX_FLAKES, Math.round(mConfig.snowAmount * w / (400 * mDensity)));
        if (mFlakeX.length != flakes) {
            mFlakeX = new float[flakes];
            mFlakeY = new float[flakes];
            mFlakeR = new float[flakes];
            mFlakeSpeed = new float[flakes];
            mFlakeSway = new float[flakes];
            mFlakePhase = new float[flakes];
            for (int i = 0; i < flakes; i++) {
                newFlake(i, w, h, true);
            }
        }
    }

    private void newFlake(int i, int w, int h, boolean anywhere) {
        float depth = mRandom.nextFloat(); // far flakes are smaller, slower and fainter
        mFlakeR[i] = (0.8f + depth * 1.8f) * mConfig.snowSize * mDensity;
        mFlakeSpeed[i] = (9 + depth * 16) * mConfig.snowSpeed * mDensity; // per second
        mFlakeSway[i] = (2 + mRandom.nextFloat() * 6) * mDensity;
        mFlakePhase[i] = mRandom.nextFloat() * 6.28f;
        mFlakeX[i] = mRandom.nextFloat() * w;
        mFlakeY[i] = anywhere ? mRandom.nextFloat() * h : -mFlakeR[i] * 2 - mRandom.nextFloat() * h * 0.3f;
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        if (mConfig == null) {
            return;
        }
        long now = android.os.SystemClock.uptimeMillis();
        float dt = mLastFrame == 0 ? 0 : Math.min(0.05f, (now - mLastFrame) / 1000f);
        mLastFrame = now;
        float t = now / 1000f;
        int w = getWidth();
        int h = getHeight();

        drawStars(canvas, t);
        drawSnow(canvas, w, h, dt, t);
        drawSleigh(canvas, w, h, now, dt);
        drawOrnaments(canvas, t);
        drawLights(canvas, t);
        drawHolly(canvas, w);

        if (mRunning) {
            postInvalidateOnAnimation();
        }
    }

    private void drawSnow(Canvas canvas, int w, int h, float dt, float t) {
        int base = mConfig.snowColor & 0x00FFFFFF;
        for (int i = 0; i < mFlakeX.length; i++) {
            mFlakeY[i] += mFlakeSpeed[i] * dt;
            if (mFlakeY[i] - mFlakeR[i] > h) {
                newFlake(i, w, h, false);
            }
            float x = mFlakeX[i] + (float) Math.sin(t * 0.9f + mFlakePhase[i]) * mFlakeSway[i];
            float y = mFlakeY[i];
            // Fade out towards the bottom edge, so the snow melts into the feed instead of being cut off
            float fade = Math.max(0f, Math.min(1f, (h - y) / (h * 0.3f)));
            float strength = 0.6f + 0.4f * (mFlakeR[i] / (2.6f * mConfig.snowSize * mDensity));
            int alpha = (int) (255 * Math.min(1f, strength) * fade);
            if (alpha <= 0) {
                continue;
            }
            mFlake.setColor((alpha << 24) | base);
            canvas.drawCircle(x, y, mFlakeR[i], mFlake);
        }
    }

    /**
     * Santa's sleigh crosses the header from left to right in a gentle arc, bobbing a little, every so often (the
     * first time a moment after Home shows). Golden sparkles fall from its runners and fade away.
     */
    private void drawSleigh(Canvas canvas, int w, int h, long now, float dt) {
        android.graphics.Bitmap sleigh = mSleigh;
        if (sleigh != null && mConfig.sleighUrl != null && mFlightStart < 0 && mNextFlight > 0 && now >= mNextFlight) {
            mFlightStart = now;
        }
        boolean flying = sleigh != null && mFlightStart >= 0;
        if (flying) {
            float sh = mConfig.sleighHeightDp * mDensity;
            float sw = sh * sleigh.getWidth() / Math.max(1, sleigh.getHeight());
            float travel = w + sw * 1.2f;
            float speed = 58 * mDensity * mConfig.sleighSpeed * Math.max(1f, w / (500 * mDensity) * 0.6f + 0.4f);
            float p = (now - mFlightStart) / 1000f * speed / travel;
            if (p >= 1f) {
                mFlightStart = -1;
                // The next one in about the set time (a little sooner or later, so it doesn't feel mechanical)
                mNextFlight = now + (long) (mConfig.sleighEverySec * 1000 * (0.8f + 0.4f * mRandom.nextFloat()));
            } else {
                float x = -sw * 1.1f + p * travel;
                float band = Math.max(sh, h - mTopInset);
                float y = mTopInset + band * 0.52f - sh / 2f
                        - (float) Math.sin(Math.PI * p) * band * 0.22f
                        + (float) Math.sin(now / 1000f * 4.2f) * 1.6f * mDensity;
                float angle = (float) (-Math.cos(Math.PI * p) * 5) + (float) Math.sin(now / 1000f * 4.2f + 1) * 1.2f;
                // Sparkles from the runners, at the back of the sleigh
                float t = now / 1000f;
                if (t - mLastSparkle > 0.028f) {
                    mLastSparkle = t;
                    spark(x + sw * 0.06f + mRandom.nextFloat() * sw * 0.12f, y + sh * (0.82f + mRandom.nextFloat() * 0.12f));
                }
                canvas.save();
                canvas.rotate(angle, x + sw / 2f, y + sh / 2f);
                mRect.set(x, y, x + sw, y + sh);
                canvas.drawBitmap(sleigh, null, mRect, mSleighPaint);
                canvas.restore();
            }
        }
        drawSparkles(canvas, dt);
    }

    private void spark(float x, float y) {
        int i = mSparkNext;
        mSparkNext = (mSparkNext + 1) % MAX_SPARKLES;
        mSparkX[i] = x;
        mSparkY[i] = y;
        mSparkAge[i] = 0.001f;
        mSparkSize[i] = (1.2f + mRandom.nextFloat() * 2.4f) * mDensity;
        mSparkDrift[i] = (6 + mRandom.nextFloat() * 14) * mDensity;
        mSparkGold[i] = mRandom.nextFloat() < 0.75f;
    }

    private void drawSparkles(Canvas canvas, float dt) {
        for (int i = 0; i < MAX_SPARKLES; i++) {
            if (mSparkAge[i] <= 0) {
                continue;
            }
            mSparkAge[i] += dt;
            float life = mSparkAge[i] / 1.4f;
            if (life >= 1f) {
                mSparkAge[i] = 0;
                continue;
            }
            mSparkY[i] += mSparkDrift[i] * dt;
            mSparkX[i] -= mSparkDrift[i] * 0.3f * dt;
            float r = mSparkSize[i] * (1f - life * 0.5f);
            int alpha = (int) (255 * (1f - life) * (0.7f + 0.3f * (float) Math.sin(mSparkAge[i] * 18 + i)));
            int color = mSparkGold[i] ? 0xFFFFD86B : 0xFFFFFFFF;
            mSparkle.setColor((Math.max(0, alpha) << 24) | (color & 0x00FFFFFF));
            // A four-pointed star with a soft dot in the middle
            float x = mSparkX[i];
            float y = mSparkY[i];
            mStar.reset();
            mStar.moveTo(x, y - r * 2.2f);
            mStar.quadTo(x, y, x + r * 2.2f, y);
            mStar.quadTo(x, y, x, y + r * 2.2f);
            mStar.quadTo(x, y, x - r * 2.2f, y);
            mStar.quadTo(x, y, x, y - r * 2.2f);
            mStar.close();
            canvas.drawPath(mStar, mSparkle);
            canvas.drawCircle(x, y, r * 0.55f, mSparkle);
        }
    }

    private void drawLights(Canvas canvas, float t) {
        if (mBulbX.length == 0) {
            return;
        }
        canvas.drawPath(mWirePath, mWire);
        int[] colors = mConfig.lightColors;
        float bw = 3.4f * mDensity;
        float bh = 5.6f * mDensity;
        float glowR = 10 * mDensity;
        for (int i = 0; i < mBulbX.length; i++) {
            int color = colors[i % colors.length];
            float level = !mConfig.twinkle ? 1f
                    : 0.55f + 0.45f * (float) (0.5 + 0.5 * Math.sin(t * (1.3 + (i % 3) * 0.35) + mBulbPhase[i]));
            canvas.save();
            canvas.translate(mBulbX[i], mBulbY[i]);
            canvas.rotate(mBulbAngle[i]);

            // Glow
            mGlow.setShader(glow(i % colors.length, color, bh * 0.9f, glowR));
            mGlow.setAlpha((int) (255 * level));
            canvas.drawCircle(0, bh * 0.9f, glowR, mGlow);

            // Cap and bulb
            mRect.set(-bw * 0.42f, 0, bw * 0.42f, 2.2f * mDensity);
            canvas.drawRoundRect(mRect, mDensity, mDensity, mCap);
            mBulb.setColor(mix(color, Color.WHITE, 0.15f * level) & 0x00FFFFFF | ((int) (150 + 105 * level) << 24));
            mRect.set(-bw / 2, 1.6f * mDensity, bw / 2, 1.6f * mDensity + bh);
            canvas.drawOval(mRect, mBulb);
            // Highlight
            mBulb.setColor(Color.argb((int) (140 * level), 255, 255, 255));
            canvas.drawCircle(-bw * 0.15f, 1.6f * mDensity + bh * 0.35f, bw * 0.18f, mBulb);
            canvas.restore();
        }
    }

    private void drawStars(Canvas canvas, float t) {
        int base = mConfig.starColor & 0x00FFFFFF;
        for (int i = 0; i < mStarX.length; i++) {
            float level = (float) (0.5 + 0.5 * Math.sin(t * (0.8 + (i % 4) * 0.3) + mStarPhase[i]));
            float r = mStarR[i] * (0.7f + 0.5f * level);
            mSparkle.setColor(((int) (40 + 170 * level) << 24) | base);
            float x = mStarX[i];
            float y = mStarY[i];
            mStar.reset();
            mStar.moveTo(x, y - r * 2.2f);
            mStar.quadTo(x, y, x + r * 2.2f, y);
            mStar.quadTo(x, y, x, y + r * 2.2f);
            mStar.quadTo(x, y, x - r * 2.2f, y);
            mStar.quadTo(x, y, x, y - r * 2.2f);
            mStar.close();
            canvas.drawPath(mStar, mSparkle);
        }
    }

    /** Glass baubles on short threads, swaying a little: a gold cap, a shine and a soft reflection */
    private void drawOrnaments(Canvas canvas, float t) {
        if (mOrnX.length == 0) {
            return;
        }
        int[] colors = mConfig.ornamentColors;
        if (mOrnShaders.length != colors.length) {
            mOrnShaders = new Shader[colors.length];
        }
        float r = 4.4f * mDensity;
        for (int i = 0; i < mOrnX.length; i++) {
            int ci = i % colors.length;
            int color = colors[ci];
            float thread = (2.5f + (i % 3) * 2.5f) * mDensity; // short: they stay above the logo and the buttons
            float swing = (float) Math.sin(t * 1.1f + mOrnPhase[i]) * 7f;
            canvas.save();
            canvas.translate(mOrnX[i], mOrnY[i]);
            canvas.rotate(swing);
            mDetail.setStyle(Paint.Style.STROKE);
            mDetail.setStrokeWidth(0.9f * mDensity);
            mDetail.setColor(0xCCB8962E);
            canvas.drawLine(0, 0, 0, thread, mDetail);
            mDetail.setStyle(Paint.Style.FILL);
            // cap
            mDetail.setColor(0xFFE2B33E);
            mRect.set(-r * 0.38f, thread, r * 0.38f, thread + r * 0.42f);
            canvas.drawRoundRect(mRect, r * 0.12f, r * 0.12f, mDetail);
            // ball
            float cy = thread + r * 0.3f + r;
            if (mOrnShaders[ci] == null) {
                mOrnShaders[ci] = new RadialGradient(-r * 0.35f, -r * 0.4f, r * 1.5f,
                        new int[] {mix(color, Color.WHITE, 0.55f), color, mix(color, Color.BLACK, 0.45f)},
                        new float[] {0f, 0.45f, 1f}, Shader.TileMode.CLAMP);
            }
            canvas.translate(0, cy);
            mOrnament.setShader(mOrnShaders[ci]);
            canvas.drawCircle(0, 0, r, mOrnament);
            // shine
            mDetail.setColor(0xB3FFFFFF);
            mRect.set(-r * 0.62f, -r * 0.62f, -r * 0.18f, -r * 0.12f);
            canvas.drawOval(mRect, mDetail);
            mDetail.setColor(0x33FFFFFF);
            canvas.drawCircle(r * 0.35f, r * 0.4f, r * 0.22f, mDetail);
            canvas.restore();
        }
    }

    /** Holly at both ends of the string: two leaves and three red berries */
    private void drawHolly(Canvas canvas, int w) {
        if (!mConfig.holly || mBulbX.length == 0) {
            return;
        }
        drawSprig(canvas, 8 * mDensity, mWireTop + 2 * mDensity, false);
        drawSprig(canvas, w - 8 * mDensity, mWireTop + 2 * mDensity, true);
    }

    private void drawSprig(Canvas canvas, float x, float y, boolean mirror) {
        float d = mDensity;
        canvas.save();
        canvas.translate(x, y);
        if (mirror) {
            canvas.scale(-1, 1);
        }
        leaf(canvas, 0, 0, 14 * d, 25, 0xFF1F7A3A);
        leaf(canvas, 0, 0, 12 * d, 95, 0xFF2A8F47);
        leaf(canvas, 0, 0, 10 * d, -30, 0xFF237F40);
        int[] berries = {0xFFD21F2B, 0xFFE2333E, 0xFFC0141F};
        float[][] at = {{-1.5f, 2.5f}, {3f, 3.5f}, {0.8f, -1f}};
        for (int i = 0; i < 3; i++) {
            mDetail.setStyle(Paint.Style.FILL);
            mDetail.setColor(berries[i]);
            canvas.drawCircle(at[i][0] * d, at[i][1] * d, 2.6f * d, mDetail);
            mDetail.setColor(0xAAFFC2C6);
            canvas.drawCircle((at[i][0] - 0.7f) * d, (at[i][1] - 0.8f) * d, 0.8f * d, mDetail);
        }
        canvas.restore();
    }

    /** A holly leaf: pointed, with wavy spiky edges and a vein */
    private void leaf(Canvas canvas, float x, float y, float len, float angle, int color) {
        float wdt = len * 0.32f;
        canvas.save();
        canvas.translate(x, y);
        canvas.rotate(angle);
        mLeaf.reset();
        mLeaf.moveTo(0, 0);
        mLeaf.quadTo(len * 0.18f, -wdt * 1.1f, len * 0.33f, -wdt * 0.7f);
        mLeaf.quadTo(len * 0.45f, -wdt * 1.25f, len * 0.62f, -wdt * 0.75f);
        mLeaf.quadTo(len * 0.78f, -wdt * 1.05f, len, 0);
        mLeaf.quadTo(len * 0.78f, wdt * 1.05f, len * 0.62f, wdt * 0.75f);
        mLeaf.quadTo(len * 0.45f, wdt * 1.25f, len * 0.33f, wdt * 0.7f);
        mLeaf.quadTo(len * 0.18f, wdt * 1.1f, 0, 0);
        mLeaf.close();
        mDetail.setStyle(Paint.Style.FILL);
        mDetail.setColor(color);
        canvas.drawPath(mLeaf, mDetail);
        mDetail.setStyle(Paint.Style.STROKE);
        mDetail.setStrokeWidth(0.7f * mDensity);
        mDetail.setColor(0x660A3A18);
        canvas.drawLine(len * 0.08f, 0, len * 0.9f, 0, mDetail);
        mDetail.setStyle(Paint.Style.FILL);
        canvas.restore();
    }

    private Shader[] mGlows = new Shader[0];

    /** One glow per light colour, made once */
    private Shader glow(int index, int color, float cy, float radius) {
        if (mGlows.length != mConfig.lightColors.length) {
            mGlows = new Shader[mConfig.lightColors.length];
        }
        if (mGlows[index] == null) {
            mGlows[index] = new RadialGradient(0, cy, radius, (color & 0x00FFFFFF) | 0x6E000000, color & 0x00FFFFFF,
                    Shader.TileMode.CLAMP);
        }
        return mGlows[index];
    }

    private static int mix(int a, int b, float f) {
        return Color.rgb(
                (int) (Color.red(a) + (Color.red(b) - Color.red(a)) * f),
                (int) (Color.green(a) + (Color.green(b) - Color.green(a)) * f),
                (int) (Color.blue(a) + (Color.blue(b) - Color.blue(a)) * f));
    }
}
