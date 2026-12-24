package com.liskovsoft.smartyoutubetv2.tv.phone;

import java.util.ArrayList;
import java.util.List;

/**
 * A download that isn't finished: waiting its turn, downloading, being joined, or failed. You > Downloads shows these
 * above the saved files. Written by the download thread, read by the screen; they live as long as the app's process, as
 * the downloads themselves do.
 */
final class PhoneDownloadTask {
    enum State { WAITING, RUNNING, JOINING, FAILED }

    private static final List<PhoneDownloadTask> TASKS = new ArrayList<>();
    /** The speed is measured over the last seconds: steady, yet it follows a connection that gets faster or slower */
    private static final long WINDOW_MS = 8_000;
    private static final long MIN_MEASURE_MS = 1_500;

    final int id;
    final String title;
    private State mState = State.WAITING;
    private long mDone;
    private long mTotal = -1;
    private volatile boolean mCancelled;
    /** {time, bytes} pairs, oldest first */
    private final ArrayList<long[]> mSamples = new ArrayList<>();

    PhoneDownloadTask(int id, String title) {
        this.id = id;
        this.title = title;
    }

    // region List

    static void add(PhoneDownloadTask task) {
        synchronized (TASKS) {
            TASKS.add(task);
        }
    }

    static void remove(PhoneDownloadTask task) {
        synchronized (TASKS) {
            TASKS.remove(task);
        }
    }

    /** Oldest first: the order they are downloaded in */
    static List<PhoneDownloadTask> all() {
        synchronized (TASKS) {
            return new ArrayList<>(TASKS);
        }
    }

    // endregion

    synchronized State state() {
        return mState;
    }

    synchronized void setState(State state) {
        mState = state;
    }

    /** Bytes so far, and in all (-1: YouTube didn't say) */
    synchronized void progress(long nowMs, long done, long total) {
        mDone = done;
        mTotal = total;
        mSamples.add(new long[] {nowMs, done});
        while (mSamples.size() > 2 && nowMs - mSamples.get(1)[0] >= WINDOW_MS) {
            mSamples.remove(0);
        }
    }

    synchronized long done() {
        return mDone;
    }

    synchronized long total() {
        return mTotal;
    }

    /** 0 to 100; -1 when the size isn't known */
    synchronized int percent() {
        return mTotal > 0 ? (int) Math.max(0, Math.min(100, mDone * 100 / mTotal)) : -1;
    }

    /** Bytes a second lately; 0 when it can't be told yet, or nothing arrived for a while */
    synchronized long speed(long nowMs) {
        if (mSamples.size() < 2) {
            return 0;
        }
        long[] first = mSamples.get(0);
        long[] last = mSamples.get(mSamples.size() - 1);
        long elapsed = nowMs - first[0]; // up to now, not up to the last piece: a stalled download slows down
        if (elapsed < MIN_MEASURE_MS || nowMs - last[0] > WINDOW_MS) {
            return 0;
        }
        return Math.max(0, (last[1] - first[1]) * 1000 / elapsed);
    }

    /** Seconds to go at the current speed; -1 when it can't be told */
    synchronized long secondsLeft(long nowMs) {
        long speed = speed(nowMs);
        if (mTotal <= 0 || speed <= 0) {
            return -1;
        }
        return (Math.max(0, mTotal - mDone) + speed - 1) / speed;
    }

    void cancel() {
        mCancelled = true;
    }

    boolean isCancelled() {
        return mCancelled;
    }
}
