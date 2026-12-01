#!/usr/bin/env sh
# Console self test. Run build.sh first.
set -eu

ROOT=$(cd "$(dirname "$0")" && pwd)
MAIN="$ROOT/out/classes"
OUT="$ROOT/out/test-classes"

case "$(uname -s)" in
    MINGW*|MSYS*|CYGWIN*|Windows_NT*|Windows*) SEP=';' ;;
    *) SEP=':' ;;
esac

rm -rf "$OUT"
mkdir -p "$OUT"

find "$ROOT/src/test/java" -name '*.java' > "$ROOT/out/test-sources.txt"

javac --release 21 -encoding UTF-8 \
      --module-path "$ROOT/lib" \
      --add-modules javafx.controls,javafx.swing \
      -cp "$MAIN" -d "$OUT" @"$ROOT/out/test-sources.txt"

java -cp "$MAIN$SEP$OUT" com.cse.sportsclub.ClubSelfTest
