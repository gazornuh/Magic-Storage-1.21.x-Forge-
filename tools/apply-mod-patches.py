#!/usr/bin/env python3
"""Re-applies every source change of the 1.10.x line to the reverted tree.

The workspace snapshot keeps restoring src/ to an older revision, so this script is the single
source of truth for what the mod contains. Run it from /home/user/magic-storage.
"""
import json
import os
import re
import sys

BASE = 'src/main/java/com/arena/magicstorage/'
VERSION = '1.10.2'


def patch(path, pairs):
    with open(path, encoding='utf-8') as fh:
        text = fh.read()
    for old, new in pairs:
        if old not in text:
            if new in text:
                continue
            sys.exit('MISSING in %s: %r' % (path, old[:90]))
        text = text.replace(old, new, 1)
    with open(path, 'w', encoding='utf-8') as fh:
        fh.write(text)


def cut(path, start, end, new=''):
    with open(path, encoding='utf-8') as fh:
        text = fh.read()
    i = text.index(start)
    j = text.index(end, i)
    text = text[:i] + new + text[j:]
    with open(path, 'w', encoding='utf-8') as fh:
        fh.write(text)


# ---------------------------------------------------------------- networking
open(BASE + 'network/CraftMovePayload.java', 'w', encoding='utf-8').write('''package com.arena.magicstorage.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Shift click on one of the terminal's own squares (crafting grid, smelter, fuel, result). The
 * square number travels explicitly instead of being resolved by a vanilla container click, because
 * a container click is answered by the game's own hit test, and that one knows nothing about the
 * mod window scale - it can name a neighbouring square and empty the wrong cell.
 */
public record CraftMovePayload(int containerId, int slotIndex) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<CraftMovePayload> TYPE = new CustomPacketPayload.Type<>(
      ResourceLocation.fromNamespaceAndPath("magicstorage", "craft_move")
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, CraftMovePayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, CraftMovePayload::containerId,
      ByteBufCodecs.VAR_INT, CraftMovePayload::slotIndex,
      CraftMovePayload::new
   );

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
''')

patch(BASE + 'network/ServerPayloadHandler.java', [(
'''   public static void handleRecipe(''',
'''   public static void handleMove(CraftMovePayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var2 && var2.containerMenu instanceof AbstractStorageMenu var3 && var3.containerId == var0.containerId()) {
            var3.quickMoveFrom(var0.slotIndex(), var2);
         }
      });
   }

   public static void handleRecipe(''')])

patch(BASE + 'MagicStorage.java', [
('import com.arena.magicstorage.network.CraftPlacePayload;',
 'import com.arena.magicstorage.network.CraftMovePayload;\nimport com.arena.magicstorage.network.CraftPlacePayload;'),
('      var1.playToServer(CraftSplitPayload.TYPE, CraftSplitPayload.STREAM_CODEC, ServerPayloadHandler::handleSplit);',
 '      var1.playToServer(CraftSplitPayload.TYPE, CraftSplitPayload.STREAM_CODEC, ServerPayloadHandler::handleSplit);\n'
 '      var1.playToServer(CraftMovePayload.TYPE, CraftMovePayload.STREAM_CODEC, ServerPayloadHandler::handleMove);'),
])

# ---------------------------------------------------------------------- menu
menu = BASE + 'menu/AbstractStorageMenu.java'
patch(menu, [
# safeInsert shrinks the stack it is handed
('''         ItemStack var8 = var5.copyWithCount(Math.min(var7, var5.getCount()));
         ItemStack var9 = var4.safeInsert(var8);
         int var10 = var8.getCount() - var9.getCount();''',
 '''         ItemStack var8 = var5.copyWithCount(Math.min(var7, var5.getCount()));
         // Slot.safeInsert shrinks the very stack it is handed, so the moved amount is measured
         // around the call: reading the stack afterwards always returned zero, which left the item
         // in the player's hand and looked like a dupe
         int var9 = var8.getCount();
         var4.safeInsert(var8);
         int var10 = var9 - var8.getCount();'''),
# same trap in the left button split
('''         ItemStack var14 = var11.copyWithCount(Math.min(var12, var11.getCount()));
         ItemStack var15 = var13.safeInsert(var14);
         int var16 = var14.getCount() - var15.getCount();''',
 '''         ItemStack var14 = var11.copyWithCount(Math.min(var12, var11.getCount()));
         int var15 = var14.getCount();
         var13.safeInsert(var14);
         int var16 = var15 - var14.getCount();'''),
# a recipe transfer while the player holds a stack is a stray request
('''   public void fillCraftGridFromNetwork(ResourceLocation var1, ItemStack var2, Player var3) {
      if (this.clientSide || this.craftContainer == null || this.heart == null) {
         return;
      }''',
 '''   public void fillCraftGridFromNetwork(ResourceLocation var1, ItemStack var2, Player var3) {
      if (this.clientSide || this.craftContainer == null || this.heart == null) {
         return;
      }

      if (!this.getCarried().isEmpty()) {
         return;
      }'''),
# shift click, asked for by index
('''   public void slotsChanged(Container var1) {''',
 '''   /**
    * Shift click on a square of the terminal, asked for by index through our own packet. The square
    * is emptied completely: what fits goes to the player, the rest goes back into the network, so a
    * shift drag across the grid always clears every square it touches.
    */
   public void quickMoveFrom(int var1, Player var2) {
      if (this.clientSide || var1 < 0 || var1 >= this.slots.size() || !this.isSlotActive(var1)) {
         return;
      }

      if (!this.isOwnSlot(var1) && var1 != this.resultIndex) {
         return;
      }

      Slot var3 = this.slots.get(var1);
      if (var1 == this.resultIndex) {
         this.craftMax();
         this.broadcastChanges();
         return;
      }

      if (!var3.hasItem()) {
         this.broadcastChanges();
         return;
      }

      this.moveItemStackTo(var3.getItem(), this.playerStart, this.slots.size(), true);
      if (var3.hasItem() && this.heart != null) {
         this.depositSlot(var3);
      }

      var3.setChanged();
      this.refillResult();
      this.broadcastChanges();
   }

   public void slotsChanged(Container var1) {'''),
# no debug counters, the duplicate guard itself stays
('''   private final java.util.HashMap<Integer, Long> lastPlaceTick = new java.util.HashMap<>();
   private int receivedPlaces;
   private int duplicatePlaces;

   public int getReceivedPlaces() {
      return this.clientSide ? this.data.get(20) : this.receivedPlaces;
   }

   public int getDuplicatePlaces() {
      return this.clientSide ? this.data.get(21) : this.duplicatePlaces;
   }
''',
 '''   private final java.util.HashMap<Integer, Long> lastPlaceTick = new java.util.HashMap<>();
'''),
('''         Long var7 = this.lastPlaceTick.get(var1);
         this.receivedPlaces++;
         if (var7 != null && var7 == var5) {
            this.duplicatePlaces++;
            MagicStorage.LOGGER.debug("[magicstorage] duplicate place ignored on slot {}", var1);
            return;
         }
''',
 '''         Long var7 = this.lastPlaceTick.get(var1);
         if (var7 != null && var7 == var5) {
            return;
         }
'''),
('''         this.data.set(20, this.receivedPlaces);
         this.data.set(21, this.duplicatePlaces);
''', ''),
# foreign quick moves on the terminal's own squares are ignored
('''      if (var3 == ClickType.PICKUP && var2 == 1) {''',
 '''      if (var3 == ClickType.QUICK_MOVE && (this.isOwnSlot(var1) || var1 == this.resultIndex)) {
         // shift click on the grid, the smelter or the result travels through quickMoveFrom only: a
         // vanilla quick move is answered by the game's own hit test, which knows nothing about the
         // mod window scale and can name a neighbouring square
         return;
      }

      if (var3 == ClickType.PICKUP && var2 == 1) {'''),
('public static final int DATA_COUNT = 22;', 'public static final int DATA_COUNT = 20;'),
('      return var1 >= 0 && var1 < 36 && (this.favorites & 1L << var1) != 0L;',
 '      return var1 >= 0 && var1 < 54 && (this.favorites & 1L << var1) != 0L;'),
])

# six rows of network storage instead of five
patch(BASE + 'menu/StorageAccessMenu.java', [
('public static final int ROWS = 5;', 'public static final int ROWS = 6;'),
('var4, 5, var5, var6);', 'var4, ROWS, var5, var6);'),
])

# ------------------------------------------------------------------- settings
patch(BASE + 'client/ClientSettings.java', [
('private static final int DEFAULT_SCALE = 4;', 'private static final int DEFAULT_SCALE = 6;'),
('      return var1 >= 0 && var1 < 36 && (this.favorites() & 1L << var1) != 0L;',
 '      return var1 >= 0 && var1 < 54 && (this.favorites() & 1L << var1) != 0L;'),
('      if (var1 >= 0 && var1 < 36) {', '      if (var1 >= 0 && var1 < 54) {'),
('''               if (var2.has("uiScale")) {''',
 '''               if (!var2.has("uiScaleV3")) {
                  // the window layout grew in 1.10.0, so an old file starts at the new default
                  this.uiScale = DEFAULT_SCALE;
               } else if (var2.has("uiScale")) {'''),
('      var1.addProperty("uiScaleV2", true);',
 '      var1.addProperty("uiScaleV2", true);\n      var1.addProperty("uiScaleV3", true);'),
])

# --------------------------------------------------------------------- screen
screen = BASE + 'client/AbstractStorageScreen.java'

patch(screen, [
('''   /** last few click events, drawn on screen so a bug report shows exactly what the mod did */
   private final java.util.ArrayDeque<String> traceLog = new java.util.ArrayDeque<>();
''', ''),
('''   private final java.util.LinkedHashSet<Slot> dragSlots = new java.util.LinkedHashSet<>();''',
 '''   private final java.util.LinkedHashSet<Slot> dragSlots = new java.util.LinkedHashSet<>();
   /** how many different squares the cursor entered during this gesture: tells circles apart */
   private int gestureStep;
   /** square -> the gesture step at which it was last served, so a whole circle adds one more */
   private final java.util.HashMap<Slot, Integer> servedStep = new java.util.HashMap<>();
   /** last square the cursor stood on, so one square counts as entered only once per visit */
   private Slot lastHoveredSlot;
   /** shift + left button held: every square the cursor walks over is emptied */
   private boolean shiftDrag;
   private Slot lastShiftSlot;'''),
('''      this.trace("C" + var2 + ">" + var1.index);
      if (this.dragButton >= 0) {
         this.gestureClicks++;
      }

      this.slotClicked(var1, var1.index, var2, var3);
   }''',
 '''      this.slotClicked(var1, var1.index, var2, var3);
   }

   /**
    * Shift click. Squares of the terminal travel through our own packet with an explicit square
    * number, so the square that is moved is the one under the cursor and never a neighbour named by
    * somebody else's hit test.
    */
   private void quickMoveSlot(Slot var1) {
      if (var1 == null) {
         return;
      }

      if (this.isTerminalSlot(var1)) {
         PacketDistributor.sendToServer(
            new com.arena.magicstorage.network.CraftMovePayload(((AbstractStorageMenu)this.menu).containerId, var1.index)
         );
      } else {
         this.clickSlot(var1, 0, ClickType.QUICK_MOVE);
      }
   }'''),
('''      this.trace("G" + (var2 ? 1 : 0) + ">" + var1.index);
      if (this.dragButton >= 0) {
         this.gestureClicks++;
      }

      PacketDistributor.sendToServer(''',
 '''      PacketDistributor.sendToServer('''),
# hit test helpers
('''   protected Slot slotAtScreen(double var1, double var3) {''',
 '''   /** Nearest square when the cursor sits in the few pixels between two of them. */
   private Slot nearestSlot(double var1, double var3, double var5) {
      Slot var7 = null;
      double var8 = Double.MAX_VALUE;

      for (java.util.Map.Entry<Slot, int[]> var11 : this.slotRects.entrySet()) {
         int[] var12 = var11.getValue();
         double var13 = (double)var12[0] + (double)var12[2] / 2.0;
         double var15 = (double)var12[1] + (double)var12[2] / 2.0;
         double var17 = Math.max(0.0, Math.abs(var1 - var13) - (double)var12[2] / 2.0);
         double var19 = Math.max(0.0, Math.abs(var3 - var15) - (double)var12[2] / 2.0);
         double var21 = Math.max(var17, var19);
         if (var21 <= var5 && var21 < var8) {
            var8 = var21;
            var7 = var11.getKey();
         }
      }

      return var7;
   }

   /** Squares of the terminal itself: crafting grid, smelter, fuel, result. */
   private boolean isTerminalSlot(Slot var1) {
      return var1 != null && (!this.isVanillaSlot(var1) || this.isResultSlot(var1));
   }

   /**
    * True when the real cursor is over the terminal's own squares. A click there is always handled
    * by us: vanilla would resolve it with the geometry of an unscaled window and pick a neighbour.
    */
   private boolean isOverSlotArea(double var1, double var3) {
      for (java.util.Map.Entry<Slot, int[]> var6 : this.slotRects.entrySet()) {
         if (this.isTerminalSlot(var6.getKey())) {
            int[] var7 = var6.getValue();
            if (var1 >= (double)(var7[0] - 6) && var1 < (double)(var7[0] + var7[2] + 6)
               && var3 >= (double)(var7[1] - 6) && var3 < (double)(var7[1] + var7[2] + 6)) {
               return true;
            }
         }
      }

      return false;
   }

   protected Slot slotAtScreen(double var1, double var3) {'''),
])

# debug helpers out
cut(screen, '   private void trace(String var1) {', '   /** which mouse button is currently painting items across slots (-1 = none) */')
cut(screen, '   private void debugSlot(double var1, double var3, Slot var5) {', '   /** Ctrl + click on a network item')
cut(screen, '      if (hasAltDown() && this.hoveredSlot != null) {', '      if (var9 != null) {\n         var1.renderTooltip')
cut(screen, '   private String cellDebug(Slot var1) {', '   private void renderSlotFrame(')

# the whole mouse handler, rewritten
new_mouse = open('/home/user/tools/screen-mouse.java.part', encoding='utf-8').read()
cut(screen, '   public boolean mouseClicked(double var1, double var3, int var5) {',
    '   /** Left button released: one square gets the whole stack, several squares share it evenly. */',
    new_mouse)
with open(screen, encoding='utf-8') as fh:
    text = fh.read()
text = text.replace('      this.trace("S n=" + var2.size());\n', '')
with open(screen, 'w', encoding='utf-8') as fh:
    fh.write(text)

# ----------------------------------------------------------------------- lang
for lang in ('ru_ru', 'en_us'):
    path = 'src/main/resources/assets/magicstorage/lang/%s.json' % lang
    with open(path, encoding='utf-8') as fh:
        text = fh.read()
    if 'gesture_report' in text:
        out = '\n'.join(line for line in text.split('\n') if 'gesture_report' not in line)
        out = re.sub(r',\n(\s*\})', r'\n\1', out)
        json.loads(out)
        with open(path, 'w', encoding='utf-8') as fh:
            fh.write(out)

# -------------------------------------------------------------------- version
with open('gradle.properties', encoding='utf-8') as fh:
    props = fh.read()
props = re.sub(r'(?m)^mod_version=.*$', 'mod_version=' + VERSION, props)
with open('gradle.properties', 'w', encoding='utf-8') as fh:
    fh.write(props)
print('patched to', VERSION)
