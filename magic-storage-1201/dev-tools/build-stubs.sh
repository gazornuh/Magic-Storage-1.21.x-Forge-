#!/bin/sh
# Compile the compile-only Forge stubs (Dist/OnlyIn) into dev-tools/stubs-classes.
# The real classes ship inside the Forge-patched client jar; for javac against the
# vanilla client we need a stand-in, and it must never end up inside the mod jar.
set -e
cd "$(dirname "$0")/.."
eval "$(sh tools-cp.sh)"
OUT=dev-tools/stubs-classes
rm -rf "$OUT" && mkdir -p "$OUT"
"$JAVA/javac" --release 17 -proc:none -nowarn -d "$OUT" $(find dev-tools/stubs -name '*.java')
echo "stubs built in $OUT"
