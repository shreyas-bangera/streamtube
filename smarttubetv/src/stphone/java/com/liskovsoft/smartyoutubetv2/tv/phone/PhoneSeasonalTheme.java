package com.liskovsoft.smartyoutubetv2.tv.phone;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;
import android.view.View;
import android.widget.FrameLayout;
import android.widget.ImageView;

import com.bumptech.glide.Glide;
import com.bumptech.glide.load.engine.DiskCacheStrategy;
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
    private PhoneSeasonalDecor mDecor;
    private PhoneSeasonalDecor.Config mDecorConfig;

    PhoneSeasonalTheme(PhoneBrowseActivity activity) {
        mActivity = activity;
        mPrefs = activity.getSharedPreferences("phone_seasonal_theme", 0);
        mHeader = activity.findViewById(R.id.phone_seasonal_header);
        mHat = activity.findViewById(R.id.phone_seasonal_hat);
        mFooter = activity.findViewById(R.id.phone_seasonal_footer);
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

    void setDecor(PhoneSeasonalDecor decor) {
        mDecor = decor;
        mDecorConfig = null;
        apply();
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
        for (String url : new String[] {theme.hat, theme.header, theme.headerNight, theme.headerLight, theme.footer}) {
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
        PhoneSeasonalDecor.Config decor = visible ? theme.decor : null;
        if (mDecor != null && (!Objects.equals(mDecorConfig, decor) || (decor == null) != (mDecor.getVisibility() != View.VISIBLE))) {
            mDecorConfig = decor;
            mDecor.setConfig(decor);
            loadSleigh(decor != null ? decor.sleighUrl : null);
        }
        // A picture for each appearance when the theme has them (a night sky would be a dark band in the light one)
        boolean night = PhoneTheme.isNight(mActivity);
        String header = !visible ? null : night && theme.headerNight != null ? theme.headerNight
                : !night && theme.headerLight != null ? theme.headerLight : theme.header;
        if (!Objects.equals(mHeaderArtwork, header)) {
            mHeaderArtwork = header;
            setArtwork(mHeader, header);
        }
    }

    private com.bumptech.glide.request.target.CustomTarget<android.graphics.Bitmap> mSleighTarget;

    /** Santa's sleigh picture for the decorations: downloaded (and kept) like the other artwork */
    private void loadSleigh(String url) {
        if (mSleighTarget != null) {
            Glide.with(mActivity).clear(mSleighTarget);
            mSleighTarget = null;
        }
        if (url == null || mDecor == null) {
            return;
        }
        PhoneSeasonalDecor decor = mDecor;
        mSleighTarget = new com.bumptech.glide.request.target.CustomTarget<android.graphics.Bitmap>() {
            @Override
            public void onResourceReady(android.graphics.Bitmap bitmap,
                    com.bumptech.glide.request.transition.Transition<? super android.graphics.Bitmap> transition) {
                if (!mDestroyed) {
                    decor.setSleigh(bitmap);
                }
            }

            @Override
            public void onLoadCleared(android.graphics.drawable.Drawable placeholder) {
                decor.setSleigh(null);
            }
        };
        Glide.with(mActivity).asBitmap().load(url).diskCacheStrategy(DiskCacheStrategy.DATA).into(mSleighTarget);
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
        final long startsAt;
        final long endsAt;
        final String hat;
        final String header;
        final String headerNight; // for the dark appearance (decor.headerNight, newer builds); null: header
        final String headerLight; // for the light appearance (decor.headerLight, newer builds); null: header
        final String footer;
        /** Lights and snow drawn by the app (builds that know "decor"); null: none */
        final PhoneSeasonalDecor.Config decor;

        Theme(JSONObject json) throws JSONException {
            if (json.getInt("version") != 1) {
                throw new JSONException("Unsupported seasonal theme format");
            }
            enabled = json.getBoolean("enabled");
            startsAt = date(json, "startsAt", 0);
            endsAt = date(json, "endsAt", Long.MAX_VALUE);
            if (endsAt <= startsAt) {
                throw new JSONException("Invalid seasonal theme schedule");
            }
            hat = artwork(json, "logo");
            PhoneSeasonalDecor.Config decor = null;
            String header = artwork(json, "header");
            String headerNight = null;
            String headerLight = null;
            JSONObject decorJson = json.optJSONObject("decor");
            if (decorJson != null) {
                try {
                    decor = decor(decorJson);
                    if (decorJson.has("header")) {
                        header = artwork(decorJson, "header"); // "" hides the header picture behind the lights
                    }
                    headerNight = artwork(decorJson, "headerNight");
                    headerLight = artwork(decorJson, "headerLight");
                } catch (JSONException | IllegalArgumentException e) {
                    decor = null; // a broken decor block leaves the rest of the theme working
                }
            }
            this.decor = decor;
            this.header = header;
            this.headerNight = headerNight;
            this.headerLight = headerLight;
            footer = artwork(json, "footer");
        }

        private static PhoneSeasonalDecor.Config decor(JSONObject json) throws JSONException {
            PhoneSeasonalDecor.Config config = new PhoneSeasonalDecor.Config();
            JSONObject lights = json.optJSONObject("lights");
            if (lights != null && lights.optBoolean("enabled", true)) {
                org.json.JSONArray colors = lights.optJSONArray("colors");
                int count = colors != null ? Math.min(colors.length(), 12) : 0;
                if (count > 0) {
                    config.lightColors = new int[count];
                    for (int i = 0; i < count; i++) {
                        config.lightColors[i] = color(colors.getString(i));
                    }
                } else {
                    config.lightColors = new int[] {0xFFFF4D4D, 0xFFFFD54F, 0xFF66BB6A, 0xFF42A5F5, 0xFFFF8A65};
                }
                config.lightSpacingDp = clamp(lights.optDouble("spacing", 30), 18, 80);
                config.twinkle = lights.optBoolean("twinkle", true);
            }
            JSONObject snow = json.optJSONObject("snow");
            if (snow != null && snow.optBoolean("enabled", true)) {
                config.snowAmount = Math.round(clamp(snow.optDouble("amount", 24), 0, 80));
                config.snowSpeed = clamp(snow.optDouble("speed", 1), 0.2, 3);
                config.snowSize = clamp(snow.optDouble("size", 1), 0.5, 2.5);
                config.snowColor = color(snow.optString("color", "#FFFFFF"));
            }
            JSONObject ornaments = json.optJSONObject("ornaments");
            if (ornaments != null && ornaments.optBoolean("enabled", true) && config.lightColors != null) {
                org.json.JSONArray colors = ornaments.optJSONArray("colors");
                int count = colors != null ? Math.min(colors.length(), 12) : 0;
                config.ornamentColors = new int[count > 0 ? count : 4];
                for (int i = 0; i < count; i++) {
                    config.ornamentColors[i] = color(colors.getString(i));
                }
                if (count == 0) {
                    config.ornamentColors = new int[] {0xFFC62828, 0xFFE0B13A, 0xFF1E6FD9, 0xFF2E7D32};
                }
            }
            config.holly = json.optBoolean("holly", false) && config.lightColors != null;
            JSONObject stars = json.optJSONObject("stars");
            if (stars != null && stars.optBoolean("enabled", true)) {
                config.starAmount = Math.round(clamp(stars.optDouble("amount", 10), 0, 40));
                config.starColor = color(stars.optString("color", "#FFE9A8"));
            }
            JSONObject sleigh = json.optJSONObject("sleigh");
            if (sleigh != null && sleigh.optBoolean("enabled", true)) {
                config.sleighUrl = artwork(sleigh, "image");
                config.sleighEverySec = clamp(sleigh.optDouble("every", 40), 8, 900);
                config.sleighHeightDp = clamp(sleigh.optDouble("size", 38), 20, 72);
                config.sleighSpeed = clamp(sleigh.optDouble("speed", 1), 0.4, 2.5);
            }
            if (config.lightColors == null && config.snowAmount == 0 && config.sleighUrl == null && config.starAmount == 0) {
                return null;
            }
            return config;
        }

        private static int color(String value) throws JSONException {
            if (value == null || !value.matches("#[0-9a-fA-F]{6}")) {
                throw new JSONException("Invalid seasonal theme colour");
            }
            return 0xFF000000 | Integer.parseInt(value.substring(1), 16);
        }

        private static float clamp(double value, double min, double max) {
            return (float) Math.max(min, Math.min(max, Double.isNaN(value) ? min : value));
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
