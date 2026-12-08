#!/usr/bin/env bash
# Downloads the deck JSON files from the pinned couplecards release tag
# into app/src/main/assets/cards/.
set -euo pipefail

REPO_ROOT="$(cd "$(dirname "${BASH_SOURCE[0]}")/.." && pwd)"
TAG="$(tr -d '[:space:]' < "$REPO_ROOT/scripts/cards-tag")"
OUT_DIR="$REPO_ROOT/app/src/main/assets/cards"
mkdir -p "$OUT_DIR"

if [ -z "$TAG" ]; then
  echo "scripts/cards-tag is empty" >&2
  exit 1
fi

# Every locale is downloaded and validated before any file moves, so a failed
# or malformed download leaves the whole deck as it was, never half updated.
stage="$(mktemp -d)"
trap 'rm -rf "$stage"' EXIT
for locale in fr en de it es; do
  url="https://raw.githubusercontent.com/qiaeru/couplecards/${TAG}/data/cards.${locale}.json"
  tmp="$stage/cards.${locale}.json"
  curl -fsSL "$url" -o "$tmp"
  python3 - "$tmp" <<'EOF'
import json
import sys

with open(sys.argv[1], encoding="utf-8") as f:
    data = json.load(f)
if not isinstance(data.get("cards"), list):
    raise SystemExit("invalid deck file: missing cards array")
EOF
done
for locale in fr en de it es; do
  mv "$stage/cards.${locale}.json" "$OUT_DIR/cards.${locale}.json"
  echo "Synced cards.${locale}.json from tag ${TAG}"
done

# Card art: rasterize the Fluent UI Emoji SVGs the deck uses (plus the pile
# defaults) to WebP, since Android vector drawables cannot render their
# gradients. Needs ImageMagick built with librsvg.
EMOJI_DIR="$REPO_ROOT/app/src/main/assets/emoji"
EMOJI_SIZE=256
mkdir -p "$EMOJI_DIR"
slugs="$(python3 - "$OUT_DIR" <<'PY'
import json
import pathlib
import sys

# The pile crests, plus the floating background of the home screen (the
# SLUGS list of public/js/ui/floating-bg.js).
slugs = {
    "house", "city",
    "red-heart", "growing-heart", "sparkling-heart", "two-hearts", "heart-arrow",
    "heart-ribbon", "kiss-mark", "couple-with-heart", "love-letter",
    "bottle-with-popping-cork", "cocktail-glass", "popcorn", "shortcake", "guitar",
    "musical-notes", "soccer-ball", "hiking-boot", "crystal-ball", "game-die",
}
for path in pathlib.Path(sys.argv[1]).glob("cards.*.json"):
    for card in json.loads(path.read_text(encoding="utf-8"))["cards"]:
        if card.get("emoji"):
            slugs.add(card["emoji"])
print("\n".join(sorted(slugs)))
PY
)"
rm -f "$EMOJI_DIR"/*.webp
for slug in $slugs; do
  svg="$(mktemp --suffix=.svg)"
  trap 'rm -f "$svg"' EXIT
  curl -fsSL "https://raw.githubusercontent.com/qiaeru/couplecards/${TAG}/public/icons/emoji/${slug}.svg" -o "$svg"
  magick -background none -density 1200 "$svg" -resize "${EMOJI_SIZE}x${EMOJI_SIZE}" \
    -define webp:alpha-quality=100 -quality 90 "$EMOJI_DIR/${slug}.webp"
  rm -f "$svg"
done
echo "Rasterized $(echo "$slugs" | wc -l) emoji to ${EMOJI_SIZE} px WebP"
