#!/bin/sh
# Re-creates /tmp/deps (JDK 21 + every jar the compile classpath needs) after a fresh sandbox.
# Nothing here is part of the mod itself; sources live in /home/user/magic-storage.
set -e
DEPS=${DEPS:-/tmp/deps}
mkdir -p "$DEPS/libs"
cd "$DEPS"
[ -d jdk-21.0.13+9 ] || {
  curl -sSLo jdk21.tar.gz "https://api.adoptium.net/v3/binary/latest/21/ga/linux/x64/jdk/hotspot/normal/eclipse"
  tar xzf jdk21.tar.gz
}
grep -v "piston-data" "$OLDPWD/libs.txt" | sed 's#https://#\nhttps://#g' | grep "^https" > urls1.txt || true
cat "$OLDPWD/nf-libs.txt" >> urls1.txt
sort -u urls1.txt | grep "^https" > "$DEPS/allurls.txt"
cd "$DEPS/libs"
cat "$DEPS/allurls.txt" | xargs -P 8 -I{} curl -sSL -O "{}"
curl -sSLO "https://maven.neoforged.net/releases/net/neoforged/neoforge/21.1.265/neoforge-21.1.265-universal.jar"
for j in jline-terminal jline-reader; do curl -sSLO "https://maven.neoforged.net/releases/org/jline/$j/3.20.0/$j-3.20.0.jar"; done
curl -sSLo jei-1.21.1-common-api-19.9.1.125.jar "https://maven.blamejared.com/mezz/jei/jei-1.21.1-common-api/19.9.1.125/jei-1.21.1-common-api-19.9.1.125.jar"
curl -sSLo jei-1.21.1-neoforge-api-19.9.1.125.jar "https://maven.blamejared.com/mezz/jei/jei-1.21.1-neoforge-api/19.9.1.125/jei-1.21.1-neoforge-api-19.9.1.125.jar"
curl -sSLO "https://repo1.maven.org/maven2/org/jetbrains/annotations/24.1.0/annotations-24.1.0.jar"
echo "deps ready in $DEPS"
