#!/usr/bin/env sh
set -eu

ROOT=$(cd "$(dirname "$0")" && pwd)
LIB="$ROOT/lib"
OUT="$ROOT/out/classes"

if [ ! -f "$OUT/com/cse/sportsclub/Main.class" ]; then
    printf 'Classes not found, running build.sh first...\n'
    sh "$ROOT/build.sh"
fi

java --module-path "$LIB" \
     --add-modules javafx.controls,javafx.fxml \
     -cp "$OUT" \
     com.cse.sportsclub.Main
