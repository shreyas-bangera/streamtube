package com.liskovsoft.smartyoutubetv2.tv.phone;

import android.content.Context;
import android.content.SharedPreferences;
import android.text.TextUtils;

import com.liskovsoft.smartyoutubetv2.common.app.models.data.Video;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

/**
 * The Shorts watched in StreamTube, newest first: History shows them in its Shorts shelf. The history YouTube gives
 * this app (its TV history) leaves Shorts out, so they're kept here, on the phone. Not while history is paused.
 */
final class PhoneShortsHistory {
    private static final String PREFS = "phone_shorts_history";
    private static final String KEY = "items";
    private static final int MAX = 150;
    private static String sLastId;

    private PhoneShortsHistory() {
    }

    static void add(Context context, Video video) {
        if (video == null || TextUtils.isEmpty(video.videoId) || video.videoId.equals(sLastId)) {
            return;
        }
        try {
            if (com.liskovsoft.smartyoutubetv2.common.prefs.GeneralData.instance(context).getHistoryState()
                    == com.liskovsoft.smartyoutubetv2.common.prefs.GeneralData.HISTORY_DISABLED) {
                return;
            }
        } catch (Throwable ignored) {
            // kept then
        }
        sLastId = video.videoId;
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONArray old = new JSONArray(prefs.getString(KEY, "[]"));
            JSONArray items = new JSONArray();
            items.put(new JSONObject().put("video", video.toString()).put("at", System.currentTimeMillis()));
            for (int i = 0; i < old.length() && items.length() < MAX; i++) {
                JSONObject item = old.optJSONObject(i);
                Video kept = item != null ? Video.fromString(item.optString("video", null)) : null;
                if (kept != null && !video.videoId.equals(kept.videoId)) {
                    items.put(item);
                }
            }
            prefs.edit().putString(KEY, items.toString()).apply();
        } catch (Exception e) {
            android.util.Log.d("PhoneHistory", "shorts history: " + e);
        }
    }

    static List<Video> list(Context context) {
        List<Video> videos = new ArrayList<>();
        SharedPreferences prefs = context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
        try {
            JSONArray items = new JSONArray(prefs.getString(KEY, "[]"));
            for (int i = 0; i < items.length(); i++) {
                JSONObject item = items.optJSONObject(i);
                Video video = item != null ? Video.fromString(item.optString("video", null)) : null;
                if (video != null && video.videoId != null) {
                    video.isShorts = true;
                    videos.add(video);
                }
            }
        } catch (Exception e) {
            android.util.Log.d("PhoneHistory", "shorts history: " + e);
        }
        return videos;
    }
}
