#!/bin/sh
# all six authors, three at a time, in a fixed order
D=$(cd "$(dirname "$0")" && pwd); printf '%s\n' a1 b1 a2 b2 a3 b3 | xargs -P3 -n1 sh "$D/one.sh"
