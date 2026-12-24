#!/usr/bin/env bash
# Set up jvm2lean at architect's pin, so architect's jvm2lean gates run on this machine
# (Linux x86_64): the Lean toolchain the checkout names, the JDK its model is of, the checkout
# itself, its converter and harness, and the model's interpreter (jvmrun).
#
#   scripts/setup-jvm2lean.sh [DIR]          (default DIR: ~/.cache/architect-jvm2lean)
#
# Everything goes under DIR; nothing outside it is changed. Downloads come from GitHub
# releases (Maven Central and Lean's own release server are not needed) and are checked
# against the SHA-256 pinned here. It writes DIR/env.sh, which exports:
#   ARCHITECT_JVM2LEAN      the checkout          ARCHITECT_JVM2LEAN_JDK  the JDK the model is of
#   PATH                    with Lean's bin (lake, lean), when Lean was set up
# Building jvmrun takes about 10 minutes the first time (4 cores); later runs reuse it, and
# need no Lean (SETUP_LEAN=1 sets Lean up all the same, for the Lean gates).
set -euo pipefail
ARCH_ROOT="$(cd "$(dirname "$0")/.." && pwd)"
DIR="${1:-$HOME/.cache/architect-jvm2lean}"
mkdir -p "$DIR"; DIR="$(cd "$DIR" && pwd)"

# The commit: architect.lock's pin, or JVM2LEAN_COMMIT (a run that pins its own jvm2lean in
# run.json, DESIGN.md §17.18).
PIN="${JVM2LEAN_COMMIT:-$(python3 -c "import json,sys; print(json.load(open(sys.argv[1]))['jvm2lean']['commit'])" "$ARCH_ROOT/architect.lock")}"
REPO=$(python3 -c "import json,sys; print(json.load(open(sys.argv[1]))['jvm2lean']['repo'])" "$ARCH_ROOT/architect.lock")

# The JDK the model is of: jvm2lean's scripts/subject.lock JDK_VERSION (checked below).
JDK_VERSION=25.0.2
JDK_URL="https://github.com/adoptium/temurin25-binaries/releases/download/jdk-25.0.2%2B10/OpenJDK25U-jdk_x64_linux_hotspot_25.0.2_10.tar.gz"
JDK_SHA256=987387933b64b9833846dee373b640440d3e1fd48a04804ec01a6dbf718e8ab8
# Lean: the toolchain the checkout's lean-toolchain names (checked below).
LEAN_VERSION=4.36.0
LEAN_URL="https://github.com/leanprover/lean4/releases/download/v4.36.0/lean-4.36.0-linux.zip"
LEAN_SHA256=92a996be487b48e1c2f2985be6b150490475c94d02f5a5e26665a9dab780902a

[ "$(uname -s) $(uname -m)" = "Linux x86_64" ] || { echo "setup-jvm2lean: this script sets up Linux x86_64 only" >&2; exit 1; }

fetch() {   # url sha256 dest
  if [ -f "$3" ] && [ "$(sha256sum "$3" | cut -d' ' -f1)" = "$2" ]; then return; fi
  for i in 1 2 3 4 5; do
    if curl -fsSL -o "$3.part" "$1"; then break; fi
    [ "$i" = 5 ] && { echo "setup-jvm2lean: cannot download $1" >&2; exit 1; }
    sleep $((2 ** i))
  done
  [ "$(sha256sum "$3.part" | cut -d' ' -f1)" = "$2" ] || { echo "setup-jvm2lean: $1 does not match its pinned sha256" >&2; exit 1; }
  mv "$3.part" "$3"
}

# ---- the checkout, at the pin
J2L="$DIR/jvm2lean-${PIN:0:12}"
if [ ! -d "$J2L/.git" ] && [ ! -f "$J2L/.git" ]; then
  rm -rf "$J2L.part"
  git init -q "$J2L.part"
  git -C "$J2L.part" fetch -q --depth 1 "$REPO" "$PIN"
  git -C "$J2L.part" checkout -q FETCH_HEAD
  mv "$J2L.part" "$J2L"
fi
[ "$(git -C "$J2L" rev-parse HEAD)" = "$PIN" ] || { echo "setup-jvm2lean: $J2L is not at the pin $PIN" >&2; exit 1; }
grep -q "^JDK_VERSION=$JDK_VERSION\$" "$J2L/scripts/subject.lock" \
  || { echo "setup-jvm2lean: the pinned jvm2lean's model is of another JDK than $JDK_VERSION; update this script" >&2; exit 1; }
grep -q "v$LEAN_VERSION\$" "$J2L/lean-toolchain" \
  || { echo "setup-jvm2lean: the pinned jvm2lean needs another Lean than $LEAN_VERSION; update this script" >&2; exit 1; }

# ---- the JDK
JDK="$DIR/jdk-$JDK_VERSION"
if [ ! -x "$JDK/bin/java" ]; then
  fetch "$JDK_URL" "$JDK_SHA256" "$DIR/jdk-$JDK_VERSION.tar.gz"
  rm -rf "$JDK.part"; mkdir -p "$JDK.part"
  tar xzf "$DIR/jdk-$JDK_VERSION.tar.gz" -C "$JDK.part" --strip-components=1
  rm -f "$DIR/jdk-$JDK_VERSION.tar.gz"
  mv "$JDK.part" "$JDK"
fi

# ---- Lean: to build the model's interpreter (jvmrun is a native program: the model gate
# needs no Lean once it is built), and for the Lean gates (SETUP_LEAN=1 keeps it on PATH)
LEAN="$DIR/lean-$LEAN_VERSION"
JVMRUN="$J2L/.lake/build/bin/jvmrun"
STAMP="$J2L/.architect-built"     # written once both builds below have finished
if [ ! -f "$STAMP" ] || [ -n "${SETUP_LEAN:-}" ]; then
  if [ ! -x "$LEAN/bin/lake" ]; then
    fetch "$LEAN_URL" "$LEAN_SHA256" "$DIR/lean-$LEAN_VERSION.zip"
    rm -rf "$LEAN.part"; mkdir -p "$LEAN.part"
    # (Python's own zipfile: no tool beyond Python; file modes are kept, the top directory dropped)
    python3 -I - "$DIR/lean-$LEAN_VERSION.zip" "$LEAN.part" <<'PY'
import os, sys, zipfile
with zipfile.ZipFile(sys.argv[1]) as z:
    for i in z.infolist():
        name = i.filename.split("/", 1)[1] if "/" in i.filename else ""
        if not name or i.is_dir():
            continue
        dst = os.path.join(sys.argv[2], name)
        os.makedirs(os.path.dirname(dst), exist_ok=True)
        with z.open(i) as src, open(dst, "wb") as out:
            while True:
                b = src.read(1 << 20)
                if not b:
                    break
                out.write(b)
        mode = (i.external_attr >> 16) & 0o777
        if mode:
            os.chmod(dst, mode)
PY
    rm -f "$DIR/lean-$LEAN_VERSION.zip"
    mv "$LEAN.part" "$LEAN"
  fi
fi

# ---- the converter, the harness and the model's interpreter
export PATH="$JDK/bin:$PATH"
unset _JAVA_OPTIONS JDK_JAVA_OPTIONS
if [ ! -f "$STAMP" ]; then
  # (both again after an interrupted setup: a half-built out/tools or .lake is not trusted)
  ( cd "$J2L" && scripts/build_tools.sh )
  ( cd "$J2L" && PATH="$LEAN/bin:$PATH" LEAN_NUM_THREADS="${JVM2LEAN_THREADS:-$(nproc)}" lake build JVM jvmrun )
  [ -x "$JVMRUN" ] && [ -f "$J2L/out/tools/jvm2lean/Main.class" ] || { echo "setup-jvm2lean: the build left no jvmrun or converter" >&2; exit 1; }
  date -u +%FT%TZ > "$STAMP"
fi

ENVF="$DIR/env.sh"
[ -n "${JVM2LEAN_COMMIT:-}" ] && ENVF="$DIR/env-${PIN:0:12}.sh"
{
  echo "export ARCHITECT_JVM2LEAN=$J2L"
  echo "export ARCHITECT_JVM2LEAN_JDK=$JDK"
  if [ -x "$LEAN/bin/lake" ]; then echo "export PATH=$LEAN/bin:\$PATH"; fi
} > "$ENVF"
echo "setup-jvm2lean: ready. To use it:  . $ENVF"
cat "$DIR/env.sh"
