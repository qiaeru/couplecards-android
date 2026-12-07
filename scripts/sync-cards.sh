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

for locale in fr en de it es; do
  url="https://raw.githubusercontent.com/qiaeru/couplecards/${TAG}/data/cards.${locale}.json"
  tmp="$(mktemp)"
  trap 'rm -f "$tmp"' EXIT
  # Download to a temp file and validate before moving, so a failed or
  # malformed download never leaves a broken file in the repo.
  curl -fsSL "$url" -o "$tmp"
  python3 - "$tmp" <<'EOF'
import json
import sys

with open(sys.argv[1], encoding="utf-8") as f:
    data = json.load(f)
if not isinstance(data.get("cards"), list):
    raise SystemExit("invalid deck file: missing cards array")
EOF
  mv "$tmp" "$OUT_DIR/cards.${locale}.json"
  echo "Synced cards.${locale}.json from tag ${TAG}"
done
