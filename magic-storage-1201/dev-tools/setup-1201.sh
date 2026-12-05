#!/bin/sh
# Prepares a compile sandbox for Minecraft 1.20.1 / Forge 47.4.13 (named classes + forge api).
set -e
ROOT=$(cd "$(dirname "$0")/.." && pwd)
DEPS=${DEPS:-/tmp/deps1201}
mkdir -p "$DEPS/libs" "$DEPS/mc"
cd "$DEPS"

if [ ! -f mc-named-1201.jar ]; then
  curl -sS https://piston-meta.mojang.com/mc/game/version_manifest_v2.json -o vm.json
  python3 - <<'PY'
import json
d = json.load(open('vm.json'))
url = [v['url'] for v in d['versions'] if v['id'] == '1.20.1'][0]
import urllib.request
urllib.request.urlretrieve(url, '1201.json')
PY
  python3 - <<'PY' > urls.txt
import json
d = json.load(open('1201.json'))['downloads']
print(d['client']['url'])
print(d['client_mappings']['url'])
PY
  CLIENT=$(sed -n 1p urls.txt); MAPPINGS=$(sed -n 2p urls.txt)
  curl -sSL "$CLIENT" -o client-obf.jar
  curl -sSL "$MAPPINGS" -o client_mappings.txt
  cp /home/user/tools/conv3.py .
  python3 conv3.py
  /tmp/deps/jdk-21.0.13+9/bin/java -jar /home/user/tools/tiny-remapper.jar \
      client-obf.jar mc-named-1201.jar mappings.tiny official named
fi

if [ ! -f forge-universal.jar ]; then
  curl -sSL -o forge-universal.jar \
    https://maven.minecraftforge.net/net/minecraftforge/forge/1.20.1-47.4.13/forge-1.20.1-47.4.13-universal.jar
  curl -sSL -o mcp_config.zip \
    https://maven.minecraftforge.net/de/oceanlabs/mcp/mcp_config/1.20.1/mcp_config-1.20.1.zip
  unzip -o -q mcp_config.zip -d mcp_config || true
  for a in eventbus/6.0.5/eventbus-6.0.5.jar \
           fmlcore/1.20.1-47.4.13/fmlcore-1.20.1-47.4.13.jar \
           fmlloader/1.20.1-47.4.13/fmlloader-1.20.1-47.4.13.jar \
           javafmllanguage/1.20.1-47.4.13/javafmllanguage-1.20.1-47.4.13.jar \
           lowcodelanguage/1.20.1-47.4.13/lowcodelanguage-1.20.1-47.4.13.jar \
           mclanguage/1.20.1-47.4.13/mclanguage-1.20.1-47.4.13.jar ; do
    curl -sSL -o "libs/$(basename $a)" "https://maven.minecraftforge.net/net/minecraftforge/$a" || true
  done
fi

# every library the game needs (brigadier, datafixerupper, netty, guava ...)
python3 - <<'PY' > libs.txt
import json
for lib in json.load(open('1201.json'))['libraries']:
    art = lib.get('downloads', {}).get('artifact')
    if art:
        print(art['path'] + '\t' + art['url'])
PY
mkdir -p libs/mc
while IFS="$(printf '\t')" read -r path url; do
  f="libs/mc/$(basename "$path")"
  [ -f "$f" ] || curl -sSL -o "$f" "$url"
done < libs.txt
# compile-time extras: JEI 15.x (1.20.1), annotations, the config library ForgeConfigSpec
# references, ASM (used by dev-tools/forge-access.sh) and the tiny-remapper input mappings
for a in jsr305-3.0.2.jar annotations-24.1.0.jar asm-9.6.jar asm-tree-9.6.jar asm-commons-9.6.jar \
         night-config-core-3.6.4.jar night-config-toml-3.6.4.jar \
         jei-1.20.1-common-api-15.20.0.106.jar jei-1.20.1-forge-api-15.20.0.106.jar ; do
  [ -f "libs/$a" ] && continue
  case "$a" in
    jsr305*)        url="https://repo1.maven.org/maven2/com/google/code/findbugs/jsr305/3.0.2/jsr305-3.0.2.jar" ;;
    annotations*)   url="https://repo1.maven.org/maven2/org/jetbrains/annotations/24.1.0/annotations-24.1.0.jar" ;;
    asm-9.6.jar)      url="https://repo1.maven.org/maven2/org/ow2/asm/asm/9.6/asm-9.6.jar" ;;
    asm-tree*)        url="https://repo1.maven.org/maven2/org/ow2/asm/asm-tree/9.6/asm-tree-9.6.jar" ;;
    asm-commons*)     url="https://repo1.maven.org/maven2/org/ow2/asm/asm-commons/9.6/asm-commons-9.6.jar" ;;
    night-config-core*) url="https://repo1.maven.org/maven2/com/electronwill/night-config/core/3.6.4/core-3.6.4.jar" ;;
    night-config-toml*) url="https://repo1.maven.org/maven2/com/electronwill/night-config/toml/3.6.4/toml-3.6.4.jar" ;;
    jei-1.20.1-common-api*) url="https://maven.blamejared.com/mezz/jei/jei-1.20.1-common-api/15.20.0.106/$a" ;;
    jei-1.20.1-forge-api*)  url="https://maven.blamejared.com/mezz/jei/jei-1.20.1-forge-api/15.20.0.106/$a" ;;
  esac
  curl -sSL -o "libs/$a" "$url" || echo "could not fetch $a"
done

# widen the vanilla classes Forge makes public and rename the SRG-named bridge methods,
# then build the compile-only stubs (Dist/OnlyIn live in the patched client jar)
cd "$ROOT"
sh dev-tools/build-stubs.sh
sh dev-tools/forge-access.sh
echo "1.20.1 sandbox ready in $DEPS"
