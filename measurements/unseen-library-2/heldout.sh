#!/bin/sh
# heldout.sh CLASSES OUTDIR [CASES per seed]: the held-out check on a version, four seeds at once
J=$(cd "$(dirname "$0")" && pwd); mkdir -p "$2"
for s in 1 2 3 4; do java -Xmx1g -XX:-OmitStackTraceInFastThrow -cp "$J/o:$1" HeldOut $s ${3:-100000} "$2/$s" & done; wait
