from pathlib import Path

root = Path("smarttubetv/src/stphone")
manifest = root / "AndroidManifest.xml"
s = manifest.read_text()
anchor = 'android:name="com.liskovsoft.smartyoutubetv2.tv.phone.PhoneSearchActivity"'
assert s.count(anchor) == 1
manifest.write_text(s.replace(anchor, anchor + '\n            android:exported="true"'))

activity = next(root.rglob("PhoneSearchActivity.java"))
s = activity.read_text()
anchor = '        super.onCreate(savedInstanceState);'
assert s.count(anchor) == 1
s = s.replace(anchor, anchor + '''
        String fixture = getIntent().getStringExtra("shortsSearchFixture");
        if (fixture != null) {
            com.liskovsoft.youtubeapi.service.internal.MediaServiceData data =
                    com.liskovsoft.youtubeapi.service.internal.MediaServiceData.instance();
            data.setContentHidden(data.CONTENT_SHORTS_ALL, false);
            if ("all".equals(fixture)) {
                data.setContentHidden(data.CONTENT_SHORTS_ALL, true);
            } else if ("search".equals(fixture)) {
                data.setContentHidden(data.CONTENT_SHORTS_SEARCH, true);
            }
        }
''')
anchor = '        mPresenter.onViewInitialized();'
assert s.count(anchor) == 1
s = s.replace(anchor, anchor + '''
        if (fixture != null) {
            mList.post(() -> {
                clearSearch();
                mQuery.clearFocus();
                showSuggestions(false);
                Video known = new Video();
                known.title = "Fixture known Short";
                known.videoId = "fixtureKnown";
                known.isShorts = true;
                Video late = new Video();
                late.title = "Fixture discovered Short";
                late.videoId = "fixtureLate";
                Video regular = new Video();
                regular.title = "Fixture regular video";
                regular.videoId = "fixtureLong";
                updateSearch(VideoGroup.from(java.util.Arrays.asList(known, late, regular)));
                mList.postDelayed(() -> {
                    String titles = mAdapter.videosFrom(0, 20).stream().map(Video::getTitle)
                            .collect(java.util.stream.Collectors.joining(","));
                    android.util.Log.i("ShortsSearchCheck", fixture + ": " + titles);
                }, 2500);
            });
        }
''')
activity.write_text(s)

detect = next(root.rglob("PhoneShortsDetect.java"))
s = detect.read_text()
anchor = 'private static boolean isPortrait(Context app, String videoId) {'
assert s.count(anchor) == 1
detect.write_text(s.replace(anchor, anchor + '''
        if (videoId.startsWith("fixture")) {
            return "fixtureLate".equals(videoId);
        }
'''))
