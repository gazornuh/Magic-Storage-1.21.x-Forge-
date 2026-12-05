#!/bin/sh
# Classpath for the 1.20.1 / Forge 47.4.13 port.
#   eval "$(sh tools-cp.sh)"
DEPS=${DEPS:-/tmp/deps1201}
JAVA=${JDK:-/tmp/deps/jdk-21.0.13+9/bin}
STUBS=$(cd "$(dirname "$0")" && pwd)/dev-tools/stubs-classes
CP="$DEPS/mc-named-1201.jar:$DEPS/forge-universal.jar:$STUBS"
for jar in "$DEPS"/libs/*.jar "$DEPS"/libs/mc/*.jar; do CP="$CP:$jar"; done
echo "JAVA=$JAVA"
echo "CP=$CP"
