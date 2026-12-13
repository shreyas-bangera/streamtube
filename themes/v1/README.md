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

## Lights and snow (`decor`)

Builds from Beta 221 on draw twinkling Christmas lights along the top of Home and gentle snowfall over the header. They're drawn by the app, so they stay sharp on phones and tablets. Older builds ignore this block. Leave `decor` out (or set both parts off) for no lights and no snow.

```json
"decor": {
  "header": "",
  "lights": { "enabled": true, "colors": ["#FF4D4D", "#FFD54F", "#66BB6A", "#42A5F5", "#FF8A65"], "spacing": 30, "twinkle": true },
  "snow": { "enabled": true, "amount": 24, "speed": 1.0, "size": 1.0, "color": "#FFFFFF" }
}
```

| Field | Meaning | Allowed |
| --- | --- | --- |
| `decor.header` | Header picture for builds with lights and snow. `""` shows no picture, so the lights stand on their own. Leave it out to keep the top-level `header`. | A path like `logo` / `header`, or `""` |
| `lights.enabled` | Lights on or off | `true` / `false` |
| `lights.colors` | Bulb colours, repeated along the string | Up to 12, `#RRGGBB`. Empty: red, gold, green, blue, orange |
| `lights.spacing` | Gap between bulbs, in dp | 18–80 (default 30) |
| `lights.twinkle` | Bulbs gently brighten and dim | `true` / `false` |
| `snow.enabled` | Snow on or off | `true` / `false` |
| `snow.amount` | Flakes per 400dp of screen width (a tablet gets more) | 0–80 (default 24) |
| `snow.speed` | How fast it falls | 0.2–3 (default 1) |
| `snow.size` | Flake size | 0.5–2.5 (default 1) |
| `snow.color` | Flake colour | `#RRGGBB` (default `#FFFFFF`) |

A mistake inside `decor` (a bad colour, say) turns off only the lights and snow; the rest of the theme still shows. The master `enabled` switch, `startsAt` and `endsAt` apply to the lights and snow too. Phones with "Remove animations" on see the lights and snow standing still.
