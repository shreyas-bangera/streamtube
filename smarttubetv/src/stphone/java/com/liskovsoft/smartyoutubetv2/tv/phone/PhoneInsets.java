package com.liskovsoft.smartyoutubetv2.tv.phone;

import android.view.View;

/** Room for Android's navigation bar (its three buttons) under the sheets that come up from the bottom */
final class PhoneInsets {
    private PhoneInsets() {
    }

    /**
     * Keeps the sheet's rows and buttons above the navigation bar; its background goes on behind it. Android 15 and up
     * draw every window behind the bar; where a window still ends above it, the height is 0 and nothing changes.
     */
    @SuppressWarnings("deprecation")
    static void padBottom(View sheet) {
        int base = sheet.getPaddingBottom();
        sheet.setOnApplyWindowInsetsListener((v, insets) -> {
            int bottom = base + insets.getSystemWindowInsetBottom();
            if (v.getPaddingBottom() != bottom) {
                v.setPadding(v.getPaddingLeft(), v.getPaddingTop(), v.getPaddingRight(), bottom);
            }
            return insets;
        });
    }
}
