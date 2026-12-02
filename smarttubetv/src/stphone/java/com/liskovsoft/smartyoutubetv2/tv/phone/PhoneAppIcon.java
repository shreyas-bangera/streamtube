package com.liskovsoft.smartyoutubetv2.tv.phone;

import android.content.ComponentName;
import android.content.Context;
import android.content.pm.PackageManager;

import com.liskovsoft.smartyoutubetv2.tv.R;

/**
 * Settings › App icon: the home screen icon is StreamTube's (the default) or the YouTube logo. Each is a launcher
 * alias of the start screen (see the phone manifest): one is on, the other off. The status bar icon follows. The
 * app's name stays StreamTube either way.
 */
final class PhoneAppIcon {
    static final int STREAMTUBE = 0;
    static final int YOUTUBE = 1;

    private static final String STREAMTUBE_ALIAS = "com.liskovsoft.smartyoutubetv2.tv.phone.LauncherStreamTube";
    private static final String YOUTUBE_ALIAS = "com.liskovsoft.smartyoutubetv2.tv.phone.LauncherYouTube";

    private PhoneAppIcon() {
    }

    static int get(Context context) {
        try {
            int state = context.getPackageManager().getComponentEnabledSetting(new ComponentName(context, YOUTUBE_ALIAS));
            return state == PackageManager.COMPONENT_ENABLED_STATE_ENABLED ? YOUTUBE : STREAMTUBE;
        } catch (Exception e) {
            return STREAMTUBE;
        }
    }

    static void set(Context context, int icon) {
        if (icon == get(context)) {
            return;
        }
        PackageManager pm = context.getPackageManager();
        // The new one on first, then the old one off: never a moment with no icon at all
        pm.setComponentEnabledSetting(new ComponentName(context, icon == YOUTUBE ? YOUTUBE_ALIAS : STREAMTUBE_ALIAS),
                PackageManager.COMPONENT_ENABLED_STATE_ENABLED, PackageManager.DONT_KILL_APP);
        pm.setComponentEnabledSetting(new ComponentName(context, icon == YOUTUBE ? STREAMTUBE_ALIAS : YOUTUBE_ALIAS),
                PackageManager.COMPONENT_ENABLED_STATE_DISABLED, PackageManager.DONT_KILL_APP);
    }

    static int nameRes(int icon) {
        return icon == YOUTUBE ? R.string.phone_app_icon_youtube : R.string.phone_app_icon_streamtube;
    }

    /** The small icon of the app's notifications (status bar), matching the home screen icon */
    static int notificationIcon(Context context) {
        return get(context) == YOUTUBE ? R.drawable.ic_phone_notify_yt : R.drawable.ic_phone_play;
    }
}
