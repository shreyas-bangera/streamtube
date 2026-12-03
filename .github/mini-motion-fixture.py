from pathlib import Path

activity = next(Path('smarttubetv/src/stphone').rglob('PhonePlaybackActivity.java'))
source = activity.read_text()
anchor = 'protected void onResume() {\n        super.onResume();'
assert source.count(anchor) == 1
source = source.replace(anchor, anchor + """
        mHandler.postDelayed(() -> {
            com.google.android.exoplayer2.SimpleExoPlayer exo = exoPlayer();
            if (exo == null || !mResumed) return;
            exo.prepare(new com.google.android.exoplayer2.source.ProgressiveMediaSource.Factory(
                new com.google.android.exoplayer2.upstream.DefaultDataSourceFactory(this, "motion-test"))
                .createMediaSource(android.net.Uri.parse("asset:///motion.mp4")));
            exo.setRepeatMode(com.google.android.exoplayer2.Player.REPEAT_MODE_ALL);
            exo.setPlayWhenReady(true);
        }, 8000);
""")

anchor = '        mAmbient.setActive(want);'
assert source.count(anchor) == 1
activity.write_text(source.replace(anchor, anchor + '''
        if (want != was) {
            android.util.Log.d("MotionCheck", "ambient " + want);
        }
'''))
