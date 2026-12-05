#!/bin/sh
# Widen the handful of vanilla classes that Forge's patches make public.
# Run once after dev-tools/setup-1201.sh produced the compile jar.
set -e
cd "$(dirname "$0")/.."
JAVA_HOME_DIR=${JDK:-/tmp/deps/jdk-21.0.13+9/bin}
JAR=${1:-/tmp/deps1201/mc-named-1201.jar}
ASM=/tmp/deps1201/libs/asm-9.6.jar
OUT=/tmp/accessfix-classes
rm -rf "$OUT" && mkdir -p "$OUT"
"$JAVA_HOME_DIR/javac" -cp "$ASM" -d "$OUT" dev-tools/accessfix/*.java
# BlockEntityType$BlockEntitySupplier: public in Forge, package private in vanilla.
"$JAVA_HOME_DIR/java" -cp "$OUT:$ASM" AccessFix "$JAR" \
   net/minecraft/world/level/block/entity/BlockEntityType \
   'net/minecraft/world/level/block/entity/BlockEntityType$BlockEntitySupplier' \
   BlockEntitySupplier
# IContainerFactory: Forge's bridge kept its SRG name in the remapped jar.
"$JAVA_HOME_DIR/java" -cp "$OUT:$ASM" RenameMethod /tmp/deps1201/forge-universal.jar \
   net/minecraftforge/network/IContainerFactory m_39994_ create
# MenuScreens#register: private in vanilla, public in Forge (mods register their screens here).
"$JAVA_HOME_DIR/java" -cp "$OUT:$ASM" WidenMethod /tmp/deps1201/mc-named-1201.jar \
   net/minecraft/client/gui/screens/MenuScreens register
# MenuScreens#ScreenConstructor: the nested interface mods implement through MenuScreens.register.
"$JAVA_HOME_DIR/java" -cp "$OUT:$ASM" AccessFix /tmp/deps1201/mc-named-1201.jar \
   net/minecraft/client/gui/screens/MenuScreens \
   'net/minecraft/client/gui/screens/MenuScreens$ScreenConstructor' \
   ScreenConstructor
