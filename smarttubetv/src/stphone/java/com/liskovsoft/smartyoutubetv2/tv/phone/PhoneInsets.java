package com.liskovsoft.smartyoutubetv2.tv.phone;

import android.app.Activity;
import android.view.View;
import android.view.ViewTreeObserver;

/** Room for Android's navigation bar (its three buttons) under the sheets that come up from the bottom */
final class PhoneInsets {
    private PhoneInsets() {
    }

    /**
     * Keeps a sheet's rows and buttons above the navigation bar; its background goes on behind it (#130). The sheets'
     * windows reach behind the bar without being told its height (they get no insets), so this looks where the sheet
     * ends on the screen: the part of it behind the bar becomes padding, before it's drawn. A sheet that already ends
     * above the bar, or a full screen without one, stays as it is.
     */
    static void padBottom(View sheet, Activity activity) {
        int base = sheet.getPaddingBottom();
        ViewTreeObserver.OnPreDrawListener fit = () -> {
            int padding = base + behindBar(sheet, activity.getWindow().getDecorView());
            if (sheet.getPaddingBottom() == padding) {
                return true;
            }
            sheet.setPadding(sheet.getPaddingLeft(), sheet.getPaddingTop(), sheet.getPaddingRight(), padding);
            return false; // laid out again first
        };
        sheet.addOnAttachStateChangeListener(new View.OnAttachStateChangeListener() {
            @Override
            public void onViewAttachedToWindow(View v) {
                v.getViewTreeObserver().addOnPreDrawListener(fit);
            }

            @Override
            public void onViewDetachedFromWindow(View v) {
                v.getViewTreeObserver().removeOnPreDrawListener(fit);
            }
        });
    }

    /** How much of the sheet is behind the navigation bar of the screen under it */
    private static int behindBar(View sheet, View screen) {
        int bar = PhoneMiniPlayer.navigationInset(screen);
        if (bar <= 0) {
            return 0;
        }
        int[] at = new int[2];
        sheet.getLocationOnScreen(at);
        float sheetEnd = at[1] - sheet.getTranslationY() + sheet.getHeight(); // where it rests, also while it's dragged
        screen.getLocationOnScreen(at);
        int barStart = at[1] + screen.getHeight() - bar;
        return Math.max(0, Math.min(bar, Math.round(sheetEnd - barStart)));
    }
}
