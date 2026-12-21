#!/usr/bin/env bash
# Lädt die Hörproben (MP3, 128 kbit/s) der verwendeten Freesound-Aufnahmen. Alle stehen unter CC0.
# Aufruf: bash scripts/tierlaute/laden.sh <Zielordner>
# Danach: zu-wav.ps1 (Mono, 22050 Hz) und schneiden.js. Die Hörproben selbst kommen nicht ins Repository.
set -euo pipefail
DST="${1:?Zielordner angeben}"
mkdir -p "$DST"
while read -r id url; do
  [ -n "$id" ] || continue
  curl -sfL -o "$DST/$id.mp3" "$url"
  echo "$id.mp3"
done <<'LIST'
149024 https://cdn.freesound.org/previews/149/149024_2581089-hq.mp3
347036 https://cdn.freesound.org/previews/347/347036_1708499-hq.mp3
269571 https://cdn.freesound.org/previews/269/269571_4564240-hq.mp3
437111 https://cdn.freesound.org/previews/437/437111_2524442-hq.mp3
475483 https://cdn.freesound.org/previews/475/475483_7009965-hq.mp3
861234 https://cdn.freesound.org/previews/861/861234_15895934-hq.mp3
110011 https://cdn.freesound.org/previews/110/110011_1537422-hq.mp3
333916 https://cdn.freesound.org/previews/333/333916_4930786-hq.mp3
412017 https://cdn.freesound.org/previews/412/412017_3652520-hq.mp3
196251 https://cdn.freesound.org/previews/196/196251_544580-hq.mp3
260881 https://cdn.freesound.org/previews/260/260881_525245-hq.mp3
412016 https://cdn.freesound.org/previews/412/412016_3652520-hq.mp3
146963 https://cdn.freesound.org/previews/146/146963_2580450-hq.mp3
362283 https://cdn.freesound.org/previews/362/362283_676927-hq.mp3
171149 https://cdn.freesound.org/previews/171/171149_377731-hq.mp3
171151 https://cdn.freesound.org/previews/171/171151_377731-hq.mp3
171152 https://cdn.freesound.org/previews/171/171152_377731-hq.mp3
182509 https://cdn.freesound.org/previews/182/182509_854782-hq.mp3
386007 https://cdn.freesound.org/previews/386/386007_4521595-hq.mp3
205576 https://cdn.freesound.org/previews/205/205576_769765-hq.mp3
380890 https://cdn.freesound.org/previews/380/380890_4298084-hq.mp3
LIST
