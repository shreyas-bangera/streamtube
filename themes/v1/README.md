# StreamTube seasonal themes

Edit `active.json` on the `gh-pages` branch with a GitHub account that has repository write access.

- Set `enabled` to `true` to show the selected artwork as soon as the config reaches the app.
- Set `enabled` to `false` to turn it off. A phone needs a connection to receive the change.
- Optionally add `startsAt` and `endsAt` with UTC timestamps such as `2026-12-20T00:00:00Z`. Remove the fields for manual activation with no scheduled start or end. The end time is exclusive and applies offline once cached.
- For a new theme, upload the assets to a new versioned subfolder inside this directory. Update `logo`, `header`, and `footer` with relative paths to the PNG or WebP files. Any slot can be omitted. Use a new folder when replacing artwork so phones download the new files.

GitHub Pages needs time to publish edits. Supported app builds check the manifest when opened and about once a minute in the foreground. The app preference is under **Settings → Appearance → Seasonal themes**.

## Individual decorations

The `assets` switches apply on builds that support individual decoration controls. Each can be set to `true` or `false`. The top-level `enabled` switch still controls the whole theme.

| Switch | Controls |
| --- | --- |
| `assets.logoOverlay` | The decoration placed over the app logo, such as the Santa hat |
| `assets.headerBackdrop` | The artwork behind the Home header and category chips |
| `assets.fallingSnow` | The separate snowfall animation |
| `assets.footerArtwork` | An optional image above bottom navigation |

The `logo`, `header`, and `footer` fields select the files. An enabled image slot needs a file path. The optional `beta.header` field selects a different backdrop for beta.

Older builds use the artwork paths and the master switch. To clear an image there, omit its path or set it to an empty string. If beta has a `beta.header` override, clear that path too. Beta 211 reads the snowfall setting from `beta.snowfall`.
