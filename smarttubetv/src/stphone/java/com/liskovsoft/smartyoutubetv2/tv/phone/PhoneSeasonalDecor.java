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
 * Seasonal decorations drawn over the Home header: a string of twinkling lights along the top and gently falling snow.
 * Drawn in code, so they stay sharp on any screen (phones and tablets alike). Set up from the theme manifest.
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

        @Override
        public boolean equals(Object o) {
            if (!(o instanceof Config)) {
                return false;
            }
            Config c = (Config) o;
            return java.util.Arrays.equals(lightColors, c.lightColors) && lightSpacingDp == c.lightSpacingDp
                    && twinkle == c.twinkle && snowAmount == c.snowAmount && snowSpeed == c.snowSpeed
                    && snowSize == c.snowSize && snowColor == c.snowColor;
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

    /** null hides the decorations */
    void setConfig(Config config) {
        mConfig = config;
        mGlows = new Shader[0];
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
            mWirePath.moveTo(-2 * mDensity, top);
            for (int i = 0; i < spans; i++) {
                float x0 = i * span;
                mWirePath.quadTo(x0 + span / 2f, top + sag * 2, x0 + span, top);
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

        drawSnow(canvas, w, h, dt, t);
        drawLights(canvas, t);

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
