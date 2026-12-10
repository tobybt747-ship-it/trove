# Changelog

## 1.1.1 — 10 December 2026

- Catalogue sync now uses the GitHub Contents API, with raw.githubusercontent as a
  fallback, so a freshly pushed catalogue is picked up without waiting on a CDN cache.
- Sync failures are logged for easier diagnosis; the last successful sync time and entry
  count are shown in About.

## 1.1.0 — 10 December 2026

- Real site icons on every card, detail hero and related strip, with a tinted initial as
  fallback.
- Live status dots: green up, amber unsure, red down, checked quietly in the background.
- Ads chip on every card: green = no ads, amber = light ads, red = ad-heavy, built from
  FMHY grading plus per-site checks.
- Catalogue sync: entries update from GitHub every 12 hours; versioned JSON stops an
  older list from overwriting a newer one. Manual “Sync now” and status toggle in About.
- Added W2W (w2w.lol) to the index section.
- New entries get their icon fetched lazily and cached on-device.

## 1.0.0 — 10 December 2026

First release.

- Bundled catalogue of 218 streaming sites and apps across movies & TV, anime, Asian
  drama, live TV & sport, downloads, apps and free & legal.
- Material You dynamic colour with a custom indigo fallback; light, dark and system modes.
- Per-section accent colours derived from the active wallpaper palette.
- Dense clickable cards with real site icons, tags, editor's-pick marks and long-press
  actions (save, copy, share, open).
- Search across names, domains, tags and notes; section and platform filters.
- Collections: 4K picks, popup-free, anime DDL, live sports, Android apps, free & legal.
- Detail sheet with hero gradient, notes, related entries and one-tap Custom Tab opening.
- Local favourites and no network permission.
- “Surprise me” random pick.
