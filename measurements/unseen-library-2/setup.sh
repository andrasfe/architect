#!/bin/sh
# six workspaces: a* with architect, b* without
T=$(cd "$(dirname "$0")/.." && pwd); W=$(dirname "$T")/ws2; [ -e "$W" ] && { echo "$W exists"; exit 1; }; mkdir "$W"
for x in a1 a2 a3 b1 b2 b3; do cp -R "$T/kit" "$W/$x"; case $x in
  a*) cat "$T/goal-common.md" > "$W/$x/GOAL.md"; echo >> "$W/$x/GOAL.md"; cat "$T/goal-tool.md" >> "$W/$x/GOAL.md"; cp -R "$T/frozen" "$W/$x/architect"; cp -R "$T/pins" "$W/$x/pins";;
  b*) cat "$T/goal-common.md" > "$W/$x/GOAL.md"; echo >> "$W/$x/GOAL.md"; cat "$T/goal-free.md" >> "$W/$x/GOAL.md";; esac; done
