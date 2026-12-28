#!/bin/sh
# one author to the end, then its version is frozen
x=$1; T=$(cd "$(dirname "$0")/.." && pwd); W=$(dirname "$T")/ws2; mkdir -p "$T/final"
python3 "$T/run/author.py" "$W/$x" "$T/log/$x" 60 >> "$T/log/$x.out" 2>&1
if grep -q '"end"' "$T/log/$x/state.json" && [ ! -e "$T/final/$x" ]; then
  mkdir "$T/final/$x" && cp -R "$W/$x/src/main/java/." "$T/final/$x/" && chmod -R a-w "$T/final/$x"; fi
echo "$x $(tail -1 "$T/log/$x.out")"
