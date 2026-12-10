# Trove

**A pocket shortlist of places to watch.**

Trove is a small, local-only Android app built around a hand-checked catalogue of free
streaming sites and apps — films, TV, anime, Asian drama, live TV and sport. It is the
app version of `FREE-STREAMING-INDEX.md`, with Material You colour, search, filters and
saved entries.

- **219 entries** across 7 sections, each with a one-line note and tags such as `4K`,
  `Dual audio`, `Subs`, `Popup-free`, `Batch DL`, `Sports` or `Index`.
- **Material You** — dynamic colour from your wallpaper on Android 12+, with a calm
  indigo fallback and light/dark/system modes.
- **Colour-coded sections** — every category gets an accent derived from the current
  colour scheme, used on cards, chips and the detail hero.
- **Real site icons** — each entry carries the site's own icon, bundled on-device.
  Entries without a usable icon fall back to a tinted initial.
- **Live status dots** — green, amber or red on every card, from a quiet background
  reachability check. You can turn checks off in About.
- **Ads at a glance** — a green, amber or red chip on every card says whether a site is
  ad-free, lightly ad-supported or ad-heavy.
- **Clickable cards** — tap to open the entry sheet, long-press for save / copy / share.
  “Open site” launches a Custom Tab.
- **Search everything** — names, domains, tags and notes, filtered by section and platform.
- **Collections** — 4K picks, popup-free sites, anime DDL, live sports, Android apps and
  free & legal, one tap away.
- **Stays current** — the catalogue is also published on GitHub and refreshed every
  12 hours, so new or removed entries arrive without reinstalling.
- **Saved** — local favourites, stored in SharedPreferences. No account, no sync.
- **Surprise me** — a random entry from the current filter, for when you cannot decide.
- **No accounts, analytics or ads** — the network is only used for status checks and
  catalogue updates. Links open in your browser.

## Screenshots

| Home | Detail | Saved |
| --- | --- | --- |
| ![Home](docs/home.png) | ![Detail](docs/detail.png) | ![Saved](docs/saved.png) |

| About | Dark |
| --- | --- |
| ![About](docs/about.png) | ![Dark](docs/dark.png) |

## Install

Grab `Trove-1.1.1.apk` from the [latest release](https://github.com/tobybt747-ship-it/trove/releases/latest)
and open it on your phone (Android 8.0 or newer). It is a personal build signed with a
debug key, so you may need to allow installs from your browser or file manager.

## Build

```bash
# JDK 17+ and Android SDK 36
echo "sdk.dir=$HOME/Android/Sdk" > local.properties
./gradlew :app:assembleDebug
# APK: app/build/outputs/apk/debug/app-debug.apk
```

A release build signed with the debug key is produced by `./gradlew :app:assembleRelease`.

## Catalogue

`app/src/main/assets/catalog.json` is generated from the table in
`tools/build_catalog.py`. Edit the table, run `python3 tools/build_catalog.py`, then
rebuild. The file is versioned (`version: 2`) so older copies are never installed over a
newer schema. Site icons live in `app/src/main/assets/icons/` and are refreshed with
`python3 tools/fetch_icons.py` (add `--force` to refetch). Entries are plain links;
Trove hosts no media and proxies nothing.

The same catalogue is published in this repo, so the app can pull entry changes every
12 hours without a new APK. Icons for brand-new entries are fetched lazily and cached on
the device; everything else ships in the APK.

Sources: FMHY, EverythingMoe, Wotaku, The Index, JustIndex, W2W, TV Channel Lists and the
Free-Official-YouTube-Content lists. Scanned 10 December 2026.

## Disclaimer

Trove is a directory. Every destination is a third-party site the user chooses to open.
Nothing is downloaded, rehosted or streamed by the app. Use an ad blocker, avoid real
accounts on unofficial sites, and follow the law where you live.

MIT licensed.
