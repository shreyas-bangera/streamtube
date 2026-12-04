# StreamTube seasonal themes

Edit `active.json` on the `gh-pages` branch with a GitHub account that has repository write access.

- Set `enabled` to `true` to show the selected artwork as soon as the config reaches the app.
- Set `enabled` to `false` to turn it off. A phone needs a connection to receive the change.
- Optionally add `startsAt` and `endsAt` with UTC timestamps such as `2026-12-20T00:00:00Z`. Remove the fields for manual activation with no scheduled start or end. The end time is exclusive and applies offline once cached.
- For a new theme, upload the assets to a new versioned subfolder inside this directory. Update `logo`, `header`, and `footer` with relative paths to the PNG or WebP files. Any slot can be omitted. Use a new folder when replacing artwork so phones download the new files.

GitHub Pages needs time to publish edits. Supported app builds check the manifest when opened and about once a minute in the foreground. The app preference is under **Settings → Appearance → Seasonal themes**.
