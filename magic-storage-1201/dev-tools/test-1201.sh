#!/bin/bash
# Runs the 69 logic tests against the ported classes.
set -e
cd "$(dirname "$0")/.."
eval "$(sh tools-cp.sh)"

rm -rf /tmp/ms-test
mkdir -p /tmp/ms-test
"$JAVA/javac" -proc:none -nowarn -d /tmp/ms-test -cp "build/classes:$CP" dev-tools/test/StorageTest.java
"$JAVA/java" -Djava.awt.headless=true -Xmx900m \
   -Dlog4j2.configurationFile="$PWD/dev-tools/test/log4j2-test.xml" \
   -cp "/tmp/ms-test:build/classes:$CP" com.arena.magicstorage.storage.StorageTest
