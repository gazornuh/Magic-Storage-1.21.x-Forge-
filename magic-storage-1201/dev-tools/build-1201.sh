#!/bin/bash
# Build the Forge 1.20.1 jar.
#   1. javac against the 1.20.1 / Forge 47.4.13 classpath
#   2. resources + classes -> build/libs/…-dev.jar (Mojang names, dev only)
#   3. tiny-remapper named -> SRG -> dist/…jar (the jar that goes into mods/)
set -e
cd "$(dirname "$0")/.."
eval "$(sh tools-cp.sh)"

VERSION=$(sed -n 's/^mod_version=//p' gradle.properties)
NAME="magicstorage-${VERSION}-forge-1.20.1"

rm -rf build/classes build/libs dist
mkdir -p build/classes build/libs dist

echo "== compile"
find src/main/java -name '*.java' > /tmp/ms-sources.txt
"$JAVA/javac" --release 17 -proc:none -nowarn -d build/classes -cp "$CP" @/tmp/ms-sources.txt

echo "== resources"
cp -r src/main/resources/. build/classes/

printf 'Manifest-Version: 1.0\nImplementation-Version: %s\nSpecification-Title: Magic Storage\n\n' \
   "${VERSION}" > build/manifest.txt

echo "== jar (development / Mojang names)"
"$JAVA/jar" --create --file "build/libs/${NAME}-dev.jar" --manifest build/manifest.txt -C build/classes .

echo "== reobfuscate named -> SRG"
if [ ! -f /tmp/deps1201/named-to-srg.tiny ]; then
   python3 dev-tools/make-srg-mappings.py \
      /tmp/deps1201/mappings.tiny /tmp/deps1201/mcp_config/config/joined.tsrg /tmp/deps1201/named-to-srg.tiny
fi
"$JAVA/java" -jar /home/user/tools/tiny-remapper.jar \
   "build/libs/${NAME}-dev.jar" "dist/${NAME}.jar" \
   /tmp/deps1201/named-to-srg.tiny named srg \
   /tmp/deps1201/mc-named-1201.jar /tmp/deps1201/forge-universal.jar >/dev/null

echo "built dist/${NAME}.jar ($(stat -c%s "dist/${NAME}.jar") bytes)"
