#!/bin/sh
# Prepares a compile sandbox for Minecraft 1.20.1 / Forge 47.4.13 (named classes + forge api).
set -e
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
echo "1.20.1 sandbox ready in $DEPS"
