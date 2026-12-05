#!/bin/sh
# Compile classpath for the Magic Storage mod (Minecraft 1.21.1 / NeoForge 21.1.265).
#
# Heavy dependencies are NOT stored in the workspace (a full JDK inside /home/user
# overflowed the workspace snapshot once and files were lost). tools/restore-deps.sh
# re-downloads them; this script only assembles the classpath.
#
#   DEPS=/tmp/deps            # JDK 21, maven jars, patched MC classes
#   mcclasses/                # MC classes whose access flags were opened by the NeoForge ATs
#                             # (MenuScreens$ScreenConstructor, BlockEntityType$BlockEntitySupplier)
set -e
DEPS=${DEPS:-/tmp/deps}
JAVA=$DEPS/jdk-21.0.13+9/bin
HERE=$(cd "$(dirname "$0")" && pwd)
CP="$HERE/mcclasses:$HERE/mc-named.jar"
for jar in "$DEPS"/libs/*.jar; do CP="$CP:$jar"; done
echo "JAVA=$JAVA"
echo "CP=$CP"
