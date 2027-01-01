package com.liskovsoft.smartyoutubetv2.tv.phone;

import android.content.Context;
import android.util.Log;

import com.google.android.exoplayer2.C;
import com.google.android.exoplayer2.RendererCapabilities;
import com.google.android.exoplayer2.source.TrackGroup;
import com.google.android.exoplayer2.source.TrackGroupArray;
import com.google.android.exoplayer2.trackselection.DefaultTrackSelector;
import com.google.android.exoplayer2.trackselection.MappingTrackSelector;
import com.liskovsoft.smartyoutubetv2.common.prefs.PlayerData;

import java.util.Locale;

/**
 * Videos often come with dubbed sound tracks in other languages, and a plain player takes any of them. The small players
 * (previews in the feed, the first second of a Short) take the same one as the main player: the language chosen in
 * Settings, otherwise the original (see TrackSelectorManager).
 */
final class PhoneAudioTrack {
    private static final String ORIGINAL = "original";

    private PhoneAudioTrack() {
    }

    /** Call from onTracksChanged: the sound isn't playing yet then */
    static void select(Context context, DefaultTrackSelector selector, String tag) {
        MappingTrackSelector.MappedTrackInfo info = selector != null ? selector.getCurrentMappedTrackInfo() : null;
        if (info == null) {
            return;
        }
        String wanted = PlayerData.instance(context).getAudioLanguage();
        for (int renderer = 0; renderer < info.getRendererCount(); renderer++) {
            if (info.getRendererType(renderer) != C.TRACK_TYPE_AUDIO) {
                continue;
            }
            TrackGroupArray groups = info.getTrackGroups(renderer);
            int[] best = null;
            int bestScore = 0;
            for (int g = 0; g < groups.length; g++) {
                TrackGroup group = groups.get(g);
                for (int t = 0; t < group.length; t++) {
                    int score = score(group.getFormat(t).language, wanted);
                    if (score > bestScore && info.getTrackSupport(renderer, g, t) == RendererCapabilities.FORMAT_HANDLED) {
                        bestScore = score;
                        best = new int[]{g, t};
                    }
                }
            }
            if (best == null) {
                continue; // one sound track, or none that says its language: the player's own choice stays
            }
            DefaultTrackSelector.SelectionOverride current = selector.getParameters().getSelectionOverride(renderer, groups);
            if (current != null && current.groupIndex == best[0] && current.containsTrack(best[1])) {
                continue; // already on it (choosing calls onTracksChanged again)
            }
            Log.d(tag, "sound: " + groups.get(best[0]).getFormat(best[1]).language);
            selector.setParameters(selector.buildUponParameters()
                    .setSelectionOverride(renderer, groups, new DefaultTrackSelector.SelectionOverride(best[0], best[1])));
        }
    }

    /** The chosen language first, then the original, 0: another language (a described sound track: only if it's all there is) */
    static int score(String language, String wanted) {
        if (language == null) {
            return 0;
        }
        String track = language.toLowerCase(Locale.ROOT);
        String want = wanted == null ? "" : "in".equals(wanted) ? "id" : wanted.toLowerCase(Locale.ROOT);
        int score = (!want.isEmpty() && track.startsWith(want) ? 4 : 0) + (track.contains(ORIGINAL) ? 2 : 0);
        return score > 0 && track.contains("descriptive") ? score - 1 : score;
    }
}
