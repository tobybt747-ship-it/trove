#!/usr/bin/env python3
"""Fetch a square site icon for every catalogue entry.

Icons are bundled in app/src/main/assets/icons/<id>.png, so the app itself
never needs the network. For each domain we try, in order:

  1. Google's favicon service at 128 px.
  2. Icons declared in the site's HTML (<link rel="apple-touch-icon"> etc.).
  3. The usual /apple-touch-icon.png and /favicon.ico paths.
  4. DuckDuckGo's icon proxy.
  5. Google's icon for the parent domain (for subdomains without their own).

A larger source always wins, so sites that only expose a 16 px favicon to
Google still get their 180 px apple-touch-icon when one exists. Images are
trimmed, scaled into a 128 px transparent canvas and written as PNG.

Entries that yield only the generic placeholder, or nothing at all, are
skipped: the UI falls back to its colour-tinted initial.

Re-run with --force to refresh icons that already exist.
"""

from __future__ import annotations

import argparse
import hashlib
import io
import json
import re
import sys
import urllib.parse
import urllib.request
from concurrent.futures import ThreadPoolExecutor, as_completed
from pathlib import Path

from PIL import Image, ImageStat

ROOT = Path(__file__).resolve().parent.parent
CATALOG = ROOT / "app" / "src" / "main" / "assets" / "catalog.json"
OUT_DIR = ROOT / "app" / "src" / "main" / "assets" / "icons"
SIZE = 128
CONTENT = 112
UA = (
    "Mozilla/5.0 (X11; Linux x86_64) AppleWebKit/537.36 "
    "(KHTML, like Gecko) Chrome/126.0 Safari/537.36"
)
BAD_DOMAIN = "trove-placeholder-9f3a2b.invalid"
LINK_RE = re.compile(r"<link\b[^>]*>", re.IGNORECASE)
HREF_RE = re.compile(r"""href\s*=\s*["']([^"']+)["']""", re.IGNORECASE)
REL_RE = re.compile(r"""rel\s*=\s*["']?([^"'>]+)""", re.IGNORECASE)
SIZES_RE = re.compile(r"""sizes\s*=\s*["']([^"']+)["']""", re.IGNORECASE)


def get(url: str, timeout: float = 15, limit: int = 600_000) -> bytes:
    request = urllib.request.Request(
        url,
        headers={"User-Agent": UA, "Accept": "image/*,text/html;q=0.8,*/*;q=0.5"},
    )
    with urllib.request.urlopen(request, timeout=timeout) as response:
        return response.read(limit)


def to_image(data: bytes) -> Image.Image | None:
    try:
        image = Image.open(io.BytesIO(data))
        image.load()
    except Exception:  # noqa: BLE001 - not an image, or an unsupported one
        return None
    if image.width < 8 or image.height < 8:
        return None
    return image.convert("RGBA")


def trim(image: Image.Image) -> Image.Image:
    """Drop transparent padding so the glyph fills the tile."""
    box = image.getchannel("A").getbbox()
    return image.crop(box) if box else image


def usable(image: Image.Image) -> bool:
    if image.getchannel("A").getbbox() is None:
        return False
    colours = image.convert("RGB")
    return max(ImageStat.Stat(colours).stddev) > 4


def normalise(image: Image.Image) -> Image.Image:
    image = trim(image)
    # Opaque icons are usually full-bleed artwork: let them fill the whole tile.
    # Transparent glyphs get a little breathing room around the accent backdrop.
    opaque = image.getchannel("A").getextrema()[0] == 255
    edge = SIZE if opaque else CONTENT
    image.thumbnail((edge, edge), Image.LANCZOS)
    canvas = Image.new("RGBA", (SIZE, SIZE), (0, 0, 0, 0))
    canvas.paste(image, ((SIZE - image.width) // 2, (SIZE - image.height) // 2), image)
    return canvas


def digest(image: Image.Image) -> str:
    return hashlib.sha256(image.tobytes()).hexdigest()


def domain_of(url: str) -> str | None:
    parsed = urllib.parse.urlsplit(url)
    if parsed.scheme not in {"http", "https"} or not parsed.hostname:
        return None
    host = parsed.hostname.lower()
    return host[4:] if host.startswith("www.") else host


def parent_of(domain: str) -> str | None:
    parts = domain.split(".")
    if len(parts) <= 2:
        return None
    return ".".join(parts[-2:])


def google(domain: str) -> Image.Image | None:
    quoted = urllib.parse.quote(domain, safe="")
    for path in (
        f"https://www.google.com/s2/favicons?domain={quoted}&sz={SIZE}",
        f"https://icons.duckduckgo.com/ip3/{quoted}.ico",
    ):
        try:
            image = to_image(get(path))
        except Exception:  # noqa: BLE001 - just try the next source
            continue
        if image and usable(image):
            return image
    return None


def declared_icons(domain: str) -> list[str]:
    """Icon URLs mentioned in the homepage, best first."""
    try:
        html = get(f"https://{domain}/", timeout=10, limit=500_000).decode("utf-8", "ignore")
    except Exception:  # noqa: BLE001 - blocked, offline, or not HTML
        return []

    found: list[tuple[int, str]] = []
    for tag in LINK_RE.findall(html):
        rel = REL_RE.search(tag)
        href = HREF_RE.search(tag)
        if not rel or not href:
            continue
        rel_value = rel.group(1).lower()
        if "icon" not in rel_value:
            continue
        score = 10
        if "apple-touch-icon" in rel_value:
            score = 40
        sizes = SIZES_RE.search(tag)
        if sizes:
            for size in re.findall(r"(\d+)x\d+", sizes.group(1)):
                score = max(score, min(int(size), 512) // 4)
        url = urllib.parse.urljoin(f"https://{domain}/", href.group(1))
        if url not in {u for _, u in found}:
            found.append((score, url))
    found.sort(key=lambda pair: pair[0], reverse=True)
    return [url for _, url in found][:8]


def site_icon(domain: str) -> Image.Image | None:
    candidates = declared_icons(domain)
    candidates += [
        f"https://{domain}/apple-touch-icon.png",
        f"https://{domain}/apple-touch-icon-precomposed.png",
        f"https://{domain}/favicon.ico",
    ]
    best: Image.Image | None = None
    seen: set[str] = set()
    for url in candidates:
        if url in seen:
            continue
        seen.add(url)
        try:
            image = to_image(get(url, timeout=8))
        except Exception:  # noqa: BLE001
            continue
        if not image or not usable(image):
            continue
        if best is None or image.width * image.height > best.width * best.height:
            best = image
        if max(best.size) >= 128:
            break
    return best


def pick(domain: str) -> Image.Image | None:
    candidates: list[Image.Image] = []

    base = google(domain)
    if base:
        candidates.append(base)

    if not base or max(base.size) < 64:
        icon = site_icon(domain)
        if icon:
            candidates.append(icon)

    if not base and not candidates:
        parent = parent_of(domain)
        if parent:
            inherited = google(parent)
            if inherited:
                candidates.append(inherited)

    if not candidates:
        return None
    return max(candidates, key=lambda image: image.width * image.height)


def main() -> int:
    parser = argparse.ArgumentParser()
    parser.add_argument("--force", action="store_true", help="refresh existing icons")
    parser.add_argument("--ids", nargs="*", help="only build these entry ids")
    args = parser.parse_args()

    document = json.loads(CATALOG.read_text(encoding="utf-8"))
    entries = document["entries"] if isinstance(document, dict) else document
    if args.ids:
        wanted = set(args.ids)
        entries = [e for e in entries if e["id"] in wanted]

    OUT_DIR.mkdir(parents=True, exist_ok=True)

    placeholder_image = google(BAD_DOMAIN)
    placeholder = digest(normalise(placeholder_image)) if placeholder_image else None
    if placeholder:
        print("Detected the generic placeholder icon; matching results are skipped.")

    by_domain: dict[str, list[dict]] = {}
    for entry in entries:
        domain = domain_of(entry["url"])
        if domain is None:
            continue
        by_domain.setdefault(domain, []).append(entry)

    targets: dict[str, list[dict]] = {}
    for domain, items in by_domain.items():
        paths = [OUT_DIR / f"{e['id']}.png" for e in items]
        if not args.force and all(p.exists() for p in paths):
            continue
        targets[domain] = items

    written = skipped = failed = 0
    failures: list[str] = []

    with ThreadPoolExecutor(max_workers=8) as pool:
        futures = {pool.submit(pick, domain): domain for domain in targets}
        for future in as_completed(futures):
            domain = futures[future]
            items = targets[domain]
            image = future.result()
            if image is None:
                failed += 1
                failures.append(domain)
                print(f"  o {domain} - no usable icon ({len(items)} entr{'y' if len(items) == 1 else 'ies'})")
                continue
            final = normalise(image)
            if placeholder and digest(final) == placeholder:
                failed += 1
                failures.append(domain)
                print(f"  o {domain} - placeholder only ({len(items)} entr{'y' if len(items) == 1 else 'ies'})")
                continue
            for entry in items:
                final.save(OUT_DIR / f"{entry['id']}.png", "PNG", optimize=True)
                written += 1
            print(f"  + {domain} [{image.width}px] -> {', '.join(e['id'] for e in items)}")

    existing = len(list(OUT_DIR.glob("*.png")))
    print(
        f"\nWrote {written} icon(s); {failed} domain(s) without a usable icon; "
        f"{skipped} already cached; {existing}/{len(entries)} entries covered."
    )
    if failures:
        print("No icon for: " + ", ".join(sorted(failures)))
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
