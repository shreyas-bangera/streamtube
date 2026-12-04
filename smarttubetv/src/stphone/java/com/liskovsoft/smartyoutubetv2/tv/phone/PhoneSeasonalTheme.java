package com.liskovsoft.smartyoutubetv2.tv.phone;

import android.content.SharedPreferences;
import android.graphics.drawable.Drawable;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.RelativeLayout;

import androidx.annotation.Nullable;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.DataSource;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
import com.bumptech.glide.load.engine.GlideException;
import com.bumptech.glide.request.RequestListener;
import com.bumptech.glide.request.target.Target;
import com.liskovsoft.smartyoutubetv2.tv.BuildConfig;
import com.liskovsoft.smartyoutubetv2.tv.R;

import org.json.JSONException;
import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.charset.StandardCharsets;
import java.time.Instant;
import java.util.Objects;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/** Displays Home artwork controlled by StreamTube's public seasonal theme manifest. */
final class PhoneSeasonalTheme {
    private static final String BASE = "https://shreyas-bangera.github.io/streamtube/themes/v1/";
    private static final long REFRESH_MS = 60_000;
    private static final int MAX_CONFIG_BYTES = 16_384;
    private static final ExecutorService NETWORK = Executors.newSingleThreadExecutor();

    private final PhoneBrowseActivity mActivity;
    private final SharedPreferences mPrefs;
    private final Handler mHandler = new Handler(Looper.getMainLooper());
    private final ImageView mHeader;
    private final ImageView mHat;
    private final ImageView mFooter;
    private final PhoneSeasonalSnowfall mSnowfall;
    private final Runnable mRefresh = this::refresh;
    private final Runnable mBoundary = this::apply;
    private Theme mTheme;
    private boolean mRunning;
    private boolean mDestroyed;
    private boolean mLoading;
    private boolean mHome;
    private String mHeaderArtwork;
    private String mHatArtwork;
    private String mFooterArtwork;

    PhoneSeasonalTheme(PhoneBrowseActivity activity) {
        mActivity = activity;
        mPrefs = activity.getSharedPreferences("phone_seasonal_theme", 0);
        mHeader = activity.findViewById(R.id.phone_seasonal_header);
        mHat = activity.findViewById(R.id.phone_seasonal_hat);
        mFooter = activity.findViewById(R.id.phone_seasonal_footer);
        mSnowfall = activity.findViewById(R.id.phone_seasonal_snowfall);
        try {
            mTheme = Theme.parse(mPrefs.getString("manifest", ""));
        } catch (JSONException | IllegalArgumentException ignored) {
            // The cached manifest can be absent or come from an incompatible version.
        }
    }

    boolean isAutomatic() {
        return mPrefs.getBoolean("automatic", true);
    }

    void setAutomatic(boolean value) {
        mPrefs.edit().putBoolean("automatic", value).apply();
        refresh();
    }

    void setHome(boolean home) {
        mHome = home;
        apply();
    }

    boolean hasHeaderArtwork() {
        return mHeader.getVisibility() == View.VISIBLE && mHeader.getDrawable() != null;
    }

    void setTopInset(int inset) {
        setArtworkTopMargin(mHeader, -inset);
        setArtworkTopMargin(mSnowfall, -inset);
    }

    private void setArtworkTopMargin(View view, int margin) {
        RelativeLayout.LayoutParams params = (RelativeLayout.LayoutParams) view.getLayoutParams();
        if (params.topMargin != margin) {
            params.topMargin = margin;
            view.setLayoutParams(params);
        }
    }

    void setBottomInset(int inset) {
        FrameLayout.LayoutParams params = (FrameLayout.LayoutParams) mFooter.getLayoutParams();
        if (params.bottomMargin != inset) {
            params.bottomMargin = inset;
            mFooter.setLayoutParams(params);
        }
    }

    void resume() {
        mRunning = true;
        refresh();
    }

    void pause() {
        mRunning = false;
        mSnowfall.setSnowing(false);
        mHandler.removeCallbacks(mRefresh);
        mHandler.removeCallbacks(mBoundary);
    }

    void destroy() {
        pause();
        mDestroyed = true;
    }

    private void refresh() {
        mHandler.removeCallbacks(mRefresh);
        apply();
        if (!mRunning || !isAutomatic()) {
            return;
        }
        mHandler.postDelayed(mRefresh, REFRESH_MS);
        if (mLoading) {
            return;
        }
        mLoading = true;
        NETWORK.execute(() -> {
            try {
                String manifest = downloadManifest();
                Theme theme = Theme.parse(manifest);
                mHandler.post(() -> {
                    if (!mDestroyed) {
                        mPrefs.edit().putString("manifest", manifest).apply();
                        mTheme = theme;
                        apply();
                        preloadUpcomingArtwork(theme);
                    }
                });
            } catch (IOException | JSONException | IllegalArgumentException ignored) {
                // Offline or invalid manifest: the last valid schedule still expires locally.
            } finally {
                mHandler.post(() -> mLoading = false);
            }
        });
    }

    private void preloadUpcomingArtwork(Theme theme) {
        if (!mRunning || !isAutomatic() || !theme.enabled || System.currentTimeMillis() >= theme.startsAt) {
            return;
        }
        for (String url : new String[] {theme.hat, theme.header, theme.footer}) {
            if (url != null) {
                Glide.with(mActivity).downloadOnly().load(url).preload();
            }
        }
    }

    private void apply() {
        mHandler.removeCallbacks(mBoundary);
        long now = System.currentTimeMillis();
        Theme theme = isAutomatic() ? mTheme : null;
        if (mRunning && theme != null && theme.enabled) {
            long boundary = now < theme.startsAt ? theme.startsAt : theme.endsAt;
            if (boundary != Long.MAX_VALUE && boundary > now && boundary - now <= REFRESH_MS) {
                mHandler.postDelayed(mBoundary, boundary - now);
            }
        }
        boolean visible = mHome && theme != null && theme.enabled && now >= theme.startsAt && now < theme.endsAt;
        mSnowfall.setSnowing(mRunning && visible && theme.snowfall);
        String hat = visible ? theme.hat : null;
        String footer = visible ? theme.footer : null;
        if (!Objects.equals(mHatArtwork, hat)) {
            mHatArtwork = hat;
            setArtwork(mHat, hat);
        }
        if (!Objects.equals(mFooterArtwork, footer)) {
            mFooterArtwork = footer;
            setArtwork(mFooter, footer);
        }
        String header = visible ? theme.header : null;
        if (!Objects.equals(mHeaderArtwork, header)) {
            mHeaderArtwork = header;
            setHeaderArtwork(header);
        }
    }

    private void setHeaderArtwork(String url) {
        Glide.with(mActivity).clear(mHeader);
        mHeader.setImageDrawable(null);
        mHeader.setVisibility(url != null ? View.VISIBLE : View.GONE);
        mActivity.updateSeasonalStatusBar();
        if (url != null) {
            Glide.with(mActivity).load(url).diskCacheStrategy(DiskCacheStrategy.DATA)
                    .listener(new RequestListener<Drawable>() {
                        @Override
                        public boolean onLoadFailed(@Nullable GlideException error, Object model,
                                                    Target<Drawable> target, boolean first) {
                            return false;
                        }

                        @Override
                        public boolean onResourceReady(Drawable resource, Object model, Target<Drawable> target,
                                                       DataSource dataSource, boolean first) {
                            mHeader.post(mActivity::updateSeasonalStatusBar);
                            return false;
                        }
                    }).into(mHeader);
        }
    }

    private void setArtwork(ImageView view, String url) {
        Glide.with(mActivity).clear(view);
        view.setImageDrawable(null);
        view.setVisibility(url != null ? View.VISIBLE : View.GONE);
        if (url != null) {
            Glide.with(mActivity).load(url).diskCacheStrategy(DiskCacheStrategy.DATA).into(view);
        }
    }

    private static String downloadManifest() throws IOException {
        HttpURLConnection connection = (HttpURLConnection) new URL(BASE + "active.json").openConnection();
        connection.setConnectTimeout(5_000);
        connection.setReadTimeout(5_000);
        connection.setUseCaches(false);
        connection.setInstanceFollowRedirects(false);
        connection.setRequestProperty("Cache-Control", "no-cache");
        try {
            if (connection.getResponseCode() != HttpURLConnection.HTTP_OK) {
                throw new IOException("Seasonal theme manifest unavailable");
            }
            try (InputStream input = connection.getInputStream(); ByteArrayOutputStream output = new ByteArrayOutputStream()) {
                byte[] buffer = new byte[4096];
                int count;
                while ((count = input.read(buffer)) != -1) {
                    if (output.size() + count > MAX_CONFIG_BYTES) {
                        throw new IOException("Seasonal theme manifest too large");
                    }
                    output.write(buffer, 0, count);
                }
                return new String(output.toByteArray(), StandardCharsets.UTF_8);
            }
        } finally {
            connection.disconnect();
        }
    }

    private static final class Theme {
        final boolean enabled;
        final boolean snowfall;
        final long startsAt;
        final long endsAt;
        final String hat;
        final String header;
        final String footer;

        Theme(JSONObject json) throws JSONException {
            if (json.getInt("version") != 1) {
                throw new JSONException("Unsupported seasonal theme format");
            }
            enabled = json.getBoolean("enabled");
            JSONObject beta = BuildConfig.PHONE_BETA ? json.optJSONObject("beta") : null;
            snowfall = beta != null && beta.has("snowfall") ? beta.getBoolean("snowfall") : json.optBoolean("snowfall", false);
            startsAt = date(json, "startsAt", 0);
            endsAt = date(json, "endsAt", Long.MAX_VALUE);
            if (endsAt <= startsAt) {
                throw new JSONException("Invalid seasonal theme schedule");
            }
            hat = artwork(json, "logo");
            header = artwork(beta != null && beta.has("header") ? beta : json, "header");
            footer = artwork(json, "footer");
        }

        static Theme parse(String json) throws JSONException {
            return new Theme(new JSONObject(json));
        }

        private static long date(JSONObject json, String key, long fallback) {
            String date = json.optString(key, "");
            try {
                return date.isEmpty() ? fallback : Instant.parse(date).toEpochMilli();
            } catch (java.time.DateTimeException | ArithmeticException e) {
                throw new IllegalArgumentException("Invalid seasonal theme date", e);
            }
        }

        private static String artwork(JSONObject json, String key) throws JSONException {
            String file = json.optString(key, "");
            if (file.isEmpty()) {
                return null;
            }
            if (!file.matches("[a-z0-9_-]+/[a-z0-9_-]+\\.(png|webp)")) {
                throw new JSONException("Invalid seasonal theme artwork path");
            }
            return BASE + file;
        }
    }
}
