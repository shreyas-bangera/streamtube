package com.liskovsoft.smartyoutubetv2.tv.phone;

import android.animation.ValueAnimator;
import android.content.Context;
import android.graphics.Canvas;
import android.graphics.Paint;
import android.os.SystemClock;
import android.util.AttributeSet;
import android.view.View;

import java.util.Random;

/** Small decorative snowflakes drawn behind the Home header's controls. */
public class PhoneSeasonalSnowfall extends View {
    private static final int COUNT = 36;
    private static final int FRAME_INTERVAL_MS = 33;
    private final Paint mPaint = new Paint(Paint.ANTI_ALIAS_FLAG);
    private final float[] mLeft = new float[COUNT];
    private final float[] mTop = new float[COUNT];
    private final float[] mSize = new float[COUNT];
    private final float mDensity;
    private long mStartedAt;

    public PhoneSeasonalSnowfall(Context context, AttributeSet attrs) {
        super(context, attrs);
        mDensity = getResources().getDisplayMetrics().density;
        mPaint.setColor(0xFFF4FAFF);
        Random random = new Random(7613);
        for (int i = 0; i < COUNT; i++) {
            mLeft[i] = random.nextFloat();
            mTop[i] = random.nextFloat();
            mSize[i] = 0.45f + random.nextFloat() * 0.9f;
        }
    }

    void setSnowing(boolean snowing) {
        if (snowing == (getVisibility() == VISIBLE)) {
            return;
        }
        mStartedAt = SystemClock.uptimeMillis();
        setVisibility(snowing ? VISIBLE : GONE);
    }

    @Override
    protected void onDraw(Canvas canvas) {
        super.onDraw(canvas);
        boolean animate = ValueAnimator.areAnimatorsEnabled();
        float elapsed = animate ? (SystemClock.uptimeMillis() - mStartedAt) / 1000f : 0f;
        int width = getWidth();
        int height = getHeight();
        for (int i = 0; i < COUNT; i++) {
            float speed = 0.09f + 0.05f * mSize[i];
            float progress = (mTop[i] + elapsed * speed) % 1f;
            float x = width * mLeft[i] + (float) Math.sin(elapsed * 0.65f + i) * 5 * mDensity;
            float edgeFade = Math.min(1f, Math.min(progress, 1f - progress) * 8);
            mPaint.setAlpha(Math.round((64f + 70f * mSize[i]) * edgeFade));
            canvas.drawCircle(x, progress * height, mSize[i] * mDensity, mPaint);
        }
        if (animate && isShown()) {
            postInvalidateDelayed(FRAME_INTERVAL_MS);
        }
    }
}
