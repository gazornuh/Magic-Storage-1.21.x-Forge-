#!/bin/sh
# Builds dist/magicstorage-<version>-neoforge-1.21.1.jar without Gradle (the sandbox has no RAM for it).
set -e
cd "$(dirname "$0")/.."
eval "$(/home/user/tools/build-env.sh)"
VERSION=$(sed -n 's/^mod_version=//p' gradle.properties)
rm -rf build/manual
mkdir -p build/manual/classes build/manual/resources
$JAVA/javac -proc:none -nowarn -d build/manual/classes -cp "$CP" $(find src/main/java -name '*.java')
cp -r src/main/resources/. build/manual/resources/
# render ${placeholders} from gradle.properties into the staged copy of the mod metadata
python3 - <<'EOF'
import re, os
props = {}
for line in open('gradle.properties'):
    line = line.strip()
    if line and not line.startswith('#') and '=' in line:
        k, v = line.split('=', 1)
        props[k.strip()] = v.strip()
out = 'build/manual/resources/META-INF/neoforge.mods.toml'
text = open(out, encoding='utf-8').read()
open(out, 'w', encoding='utf-8').write(
    re.sub(r'\$\{([a-zA-Z0-9_.]+)\}', lambda m: props.get(m.group(1), m.group(0)), text))
EOF
mkdir -p dist
$JAVA/jar --create --file "dist/magicstorage-$VERSION-neoforge-1.21.1.jar" \
    -C build/manual/classes . -C build/manual/resources .
echo "built dist/magicstorage-$VERSION-neoforge-1.21.1.jar"
