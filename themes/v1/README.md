# StreamTube seasonal themes


> **Live now (New Year 2027, `newyear-2027`):** 2027 in balloons over the city skyline, the pink 7 dancing in a party hat, fireworks and confetti across the header; a party hat on the logo. Ends by itself at `endsAt`, 8 January 2027 00:00 UTC. To change it: `python3 show.py 84 svg` (it uses `peek.py`), `node render_many.js svg png 1440 224`, scale to 960x149, `python3 enc.py DIR show.webp 105 40 45`; the last two scripts are in `christmas-train-2026`.
>
> **New Year teaser (ended 1 January, `newyear-2027-teaser`):** golden balloons spell 2026 over a city skyline across the header; the 6 floats off, a pink 7 peeks up from behind the rooftops and ducks down again, and a firework goes up. A party hat on the logo. Ends by itself at `endsAt`, 1 January 2027 00:00 UTC, so "2026" never shows in the new year. Animated WebP on a clear background, no app update needed. To change it: `python3 peek.py 84 svg`, `node render_many.js svg png 1440 224`, scale to 1080x168, `python3 enc.py DIR peek.webp 105 38 45` (the hat the same way with `party-hat.py 24`, 256x202 scaled to 128x101); the two scripts are in `christmas-train-2026`.
>
> **Christmas 2026 (kept to reuse, `christmas-train-2026`):** a Christmas toy train crosses the header: Santa drives a steam engine pulling presents, a lit tree, a waving snowman and Rudolph, out of one snowy mountain tunnel and into another, between the logo and the search icon. Reindeer antlers with flicking ears and gold bells on the logo. Animated WebP on a clear background (light and dark), no app update needed. No lights, no snow, no footer. To change it: `python3 train.py 92 svg`, `node render_many.js svg png 1440 224`, scale to 1080x168, `python3 enc.py DIR train.webp 95 40 60` (the antlers the same way with `antlers.py 24`, 256x202 scaled to 128x101; the app hides the top fifth of the logo slot, keep rows 0-42 of 202 empty).
>
> The header picture is laid out 64dp tall but shown in the 44dp logo row: keep everything in its top 69% (rows 0–154 of 1440×224).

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

## Santa's sleigh (`decor.sleigh`)

Builds from the next beta on also fly Santa's sleigh and reindeer across the top of Home now and then, with a trail of golden sparkles. The first flight comes a moment after Home opens. The picture comes from this site, so it can be swapped without an app update. Older builds ignore it.

```json
"sleigh": { "enabled": true, "image": "christmas-2026-v6/santa-sleigh.webp", "every": 40, "size": 44, "speed": 1.0 }
```

| Field | Meaning | Allowed |
| --- | --- | --- |
| `sleigh.enabled` | Sleigh on or off | `true` / `false` |
| `sleigh.image` | The picture that flies, facing right, on a transparent background | A path like `logo` / `header` (`.webp` or `.png`) |
| `sleigh.every` | About how many seconds between flights (each time a little sooner or later) | 8–900 (default 40) |
| `sleigh.size` | Height of the picture, in dp | 20–72 (default 38) |
| `sleigh.speed` | How fast it flies | 0.4–2.5 (default 1) |

`christmas-2026-v6/santa-sleigh.svg` is the source of the picture (v5 is the simpler first version). Phones with "Remove animations" on don't show the sleigh.

## Baubles, holly and stars

Builds from the next beta on can also hang glass baubles from the light string (one at the bottom of each loop, gently swaying), put holly sprigs at both ends of the string, and twinkle small stars in the header. Baubles and holly need the lights on.

```json
"ornaments": { "enabled": true, "colors": ["#C62828", "#E0B13A", "#1E6FD9", "#2E7D32", "#8E3FC0"] },
"holly": true,
"stars": { "enabled": true, "amount": 10, "color": "#FFE9A8" }
```

| Field | Meaning | Allowed |
| --- | --- | --- |
| `ornaments.enabled` | Baubles on or off | `true` / `false` |
| `ornaments.colors` | Bauble colours, repeated along the string | Up to 12, `#RRGGBB`. Empty: red, gold, blue, green |
| `holly` | Holly at both ends of the string | `true` / `false` (default `false`) |
| `stars.enabled` | Twinkling stars on or off | `true` / `false` |
| `stars.amount` | Stars per 400dp of screen width | 0–40 (default 10) |
| `stars.color` | Star colour | `#RRGGBB` (default `#FFE9A8`) |

## Header pictures for light and dark (`decor.headerNight`, `decor.headerLight`)

Builds from the next beta on show a header picture that suits the phone's appearance: `headerNight` in dark mode, `headerLight` in light mode. Builds before that use `decor.header` instead (`""` there: no picture), so a dark night sky never shows as a dark band in light mode on them.

```json
"headerNight": "christmas-2026-v8/glow-night.webp",
"headerLight": "christmas-2026-v8/glow-day.webp"
```

Christmas 2026 (v8): `decor.header` is `glow-any.webp`, the same lights on a clear background, so builds without `headerNight`/`headerLight` (StreamTube 129 and earlier betas) show it in both appearances. A warm Christmas glow of soft gold, red and green lights with gold sparkles, on deep burgundy at night and on warm cream by day. The `.svg` files next to them are the sources. Header pictures are 1440×224 and fade out at the bottom.

## Christmas 2026 (v9): works on the installed app, no new build

`logo` is a new Santa hat and `header` / `decor.header` is the warm Christmas glow with Santa's sleigh, reindeer and a sparkle trail drawn into the picture (`christmas-2026-v9`). Every build shows them, together with the lights and snow. `headerNight`, `headerLight` and `sleigh` are left out on purpose: newer builds would otherwise show a different header, or a second Santa flying.

## Christmas 2026 (v10): header made for the part the app shows

The header picture is laid out 64dp tall but shown in the 44dp logo row, so only its top 69% (rows 0–154 of 224) is visible. v10 keeps everything in that part: Santa's sleigh and reindeer in front of a glowing golden moon, a sparkle trail, gold sparkles and three hanging baubles, placed right of the logo and left of the search icon, on a clear background for light and dark mode.
