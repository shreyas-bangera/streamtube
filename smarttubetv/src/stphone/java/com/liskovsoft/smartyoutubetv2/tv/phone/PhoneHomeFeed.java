package com.liskovsoft.smartyoutubetv2.tv.phone;

import java.util.ArrayList;
import java.util.Collections;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.Set;

/**
 * Home is one list made of the blocks YouTube sends. Which block is asked for more at the end of the list, and where its
 * videos go: the last block first; when it has nothing more (or fails), the ones before it, their new videos at the end
 * of the list, so what's on screen never moves. When no block gives anything, scrolling to the end asks again after a
 * pause (the connection may be back). B: a block, V: a video.
 */
final class PhoneHomeFeed<B, V> {
    /** Tries in a row that brought nothing new to the list before the next block is asked */
    private static final int MAX_DRY = 2;
    static final long RETRY_MS = 15_000;

    private final Map<B, Integer> mDry = new IdentityHashMap<>();
    /** Videos listed at the end instead of in their block, as they came in; null while every video is in its block */
    private List<V> mTail;
    private Set<V> mInTail;
    private B mAsked;
    private int mShownWhenAsked;
    private long mAskedAt;

    /** A new feed */
    void reset() {
        mDry.clear();
        mTail = null;
        mInTail = null;
        mAsked = null;
    }

    /**
     * The block to ask for more now (nothing is loading), null for none. Asking it is what the caller does next: the
     * next call sees whether that brought anything (shown: how many items the list has).
     */
    B next(List<B> blocks, int shown, long nowMs) {
        if (mAsked != null) {
            if (shown > mShownWhenAsked) {
                mDry.remove(mAsked);
            } else {
                mDry.put(mAsked, dry(mAsked) + 1);
            }
            mAsked = null;
        }
        B block = lastWithMore(blocks);
        if (block == null && !blocks.isEmpty() && nowMs - mAskedAt >= RETRY_MS) {
            mDry.clear();
            block = lastWithMore(blocks);
        }
        if (block == null) {
            return null;
        }
        if (block != blocks.get(blocks.size() - 1) && mTail == null) {
            mTail = new ArrayList<>();
            mInTail = Collections.newSetFromMap(new IdentityHashMap<>());
        }
        mAsked = block;
        mShownWhenAsked = shown;
        mAskedAt = nowMs;
        return block;
    }

    private B lastWithMore(List<B> blocks) {
        for (int i = blocks.size() - 1; i >= 0; i--) {
            if (dry(blocks.get(i)) < MAX_DRY) {
                return blocks.get(i);
            }
        }
        return null;
    }

    private int dry(B block) {
        Integer count = mDry.get(block);
        return count != null ? count : 0;
    }

    /** A block's videos changed (before: what it had) */
    void onVideos(List<V> before, List<V> after) {
        if (mTail == null) {
            return;
        }
        Set<V> known = Collections.newSetFromMap(new IdentityHashMap<>());
        known.addAll(before);
        for (V video : after) {
            if (!known.contains(video) && mInTail.add(video)) {
                mTail.add(video);
            }
        }
    }

    /** Listed at the end, not in its block */
    boolean isInTail(V video) {
        return mInTail != null && mInTail.contains(video);
    }

    List<V> tail() {
        return mTail != null ? mTail : Collections.emptyList();
    }
}
