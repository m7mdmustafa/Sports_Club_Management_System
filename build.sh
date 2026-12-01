#!/usr/bin/env sh
# ============================================================
#  Sports Club Management System - build script (Linux / macOS / Git-Bash)
#  Requires: JDK 21 on PATH
# ============================================================
set -eu

ROOT=$(cd "$(dirname "$0")" && pwd)
LIB="$ROOT/lib"
SRC="$ROOT/src/main/java"
RES="$ROOT/src/main/resources"
OUT="$ROOT/out"

mkdir -p "$OUT/classes"

printf '[1/3] Collecting sources...\n'
find "$SRC" -name '*.java' > "$OUT/sources.txt"

printf '[2/3] Compiling with JavaFX module path...\n'
javac --release 21 -encoding UTF-8 \
      --module-path "$LIB" \
      --add-modules javafx.controls,javafx.fxml \
      -d "$OUT/classes" \
      @"$OUT/sources.txt"

printf '[3/3] Copying resources...\n'
if [ -d "$RES" ]; then cp -R "$RES/." "$OUT/classes/"; fi

printf 'BUILD OK -> %s\n' "$OUT/classes"
