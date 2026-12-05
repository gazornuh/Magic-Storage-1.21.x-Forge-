package com.arena.magicstorage.network;

import com.arena.magicstorage.menu.AbstractStorageMenu;
import net.minecraft.server.level.ServerPlayer;
import net.neoforged.neoforge.network.handling.IPayloadContext;

public final class ServerPayloadHandler {
   private ServerPayloadHandler() {
   }

   public static void handle(StorageActionPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var2 && var2.containerMenu instanceof AbstractStorageMenu var3 && var3.containerId == var0.containerId()) {
            var3.handleClientAction(var0);
         }
      });
   }

   public static void handleFill(CraftFillPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var2 && var2.containerMenu instanceof AbstractStorageMenu var3 && var3.containerId == var0.containerId()) {
            var3.fillCraftGridFromNetwork(var0.recipeId(), var0.result(), var2);
         }
      });
   }

   public static void handlePlace(CraftPlacePayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var2 && var2.containerMenu instanceof AbstractStorageMenu var3 && var3.containerId == var0.containerId()) {
            var3.placeInto(var0.slotIndex(), var0.single(), var2);
         }
      });
   }

   public static void handleSplit(CraftSplitPayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var2 && var2.containerMenu instanceof AbstractStorageMenu var3 && var3.containerId == var0.containerId()) {
            var3.splitInto(var0.slots(), var2);
         }
      });
   }

   public static void handleRecipe(CraftRecipePayload var0, IPayloadContext var1) {
      var1.enqueueWork(() -> {
         if (var1.player() instanceof ServerPlayer var2 && var2.containerMenu instanceof AbstractStorageMenu var3 && var3.containerId == var0.containerId()) {
            var3.fillCraftGridForItem(var0.target(), var0.offset(), var2);
         }
      });
   }
}
