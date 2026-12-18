package com.liskovsoft.smartyoutubetv2.common.prefs;

import android.content.Context;
import android.content.SharedPreferences;

import java.util.ArrayList;
import java.util.List;
import java.util.regex.Pattern;

/**
 * Words and phrases the user doesn't want to see: a video whose title (or channel name) has one of them is hidden
 * everywhere, like a blocked channel. Whole words only ("ai" doesn't hide "rain"), any letter case.
 */
public final class BlockedWordsData {
    private static final String PREFS = "blocked_words";
    private static final String KEY = "words";
    private static volatile List<String> sWords;
    private static volatile Pattern sPattern;

    private BlockedWordsData() {
    }

    /** The words, in the order they were typed */
    public static List<String> getWords(Context context) {
        load(context);
        return new ArrayList<>(sWords);
    }

    /** Replaces the list: words and phrases separated by commas or new lines */
    public static void setWords(Context context, String text) {
        List<String> words = new ArrayList<>();
        if (text != null) {
            for (String part : text.split("[,\\n]")) {
                String word = part.trim().replaceAll("\\s+", " ");
                if (!word.isEmpty() && !containsIgnoreCase(words, word)) {
                    words.add(word);
                }
            }
        }
        prefs(context).edit().putString(KEY, android.text.TextUtils.join("\n", words)).apply();
        apply(words);
    }

    public static boolean isEmpty(Context context) {
        load(context);
        return sWords.isEmpty();
    }

    /** True if the title or the channel name has one of the words */
    public static boolean matches(Context context, String title, String author) {
        if (context == null) {
            return false;
        }
        load(context);
        Pattern pattern = sPattern;
        if (pattern == null) {
            return false;
        }
        return (title != null && pattern.matcher(title).find()) || (author != null && pattern.matcher(author).find());
    }

    private static void load(Context context) {
        if (sWords != null) {
            return;
        }
        List<String> words = new ArrayList<>();
        String saved = prefs(context).getString(KEY, "");
        for (String word : saved.split("\n")) {
            if (!word.trim().isEmpty()) {
                words.add(word.trim());
            }
        }
        apply(words);
    }

    private static void apply(List<String> words) {
        Pattern pattern = null;
        if (!words.isEmpty()) {
            StringBuilder any = new StringBuilder();
            for (String word : words) {
                if (any.length() > 0) {
                    any.append('|');
                }
                any.append(Pattern.quote(word));
            }
            pattern = Pattern.compile("(?<![\\p{L}\\p{M}\\p{N}])(?:" + any + ")(?![\\p{L}\\p{M}\\p{N}])",
                    Pattern.CASE_INSENSITIVE | Pattern.UNICODE_CASE);
        }
        sPattern = pattern;
        sWords = words;
    }

    private static boolean containsIgnoreCase(List<String> words, String word) {
        for (String w : words) {
            if (w.equalsIgnoreCase(word)) {
                return true;
            }
        }
        return false;
    }

    private static SharedPreferences prefs(Context context) {
        return context.getApplicationContext().getSharedPreferences(PREFS, Context.MODE_PRIVATE);
    }
}
