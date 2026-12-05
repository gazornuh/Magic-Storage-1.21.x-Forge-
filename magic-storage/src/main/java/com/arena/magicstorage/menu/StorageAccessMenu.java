package com.arena.magicstorage.menu;

import com.arena.magicstorage.blockentity.SmeltingAccessBlockEntity;
import com.arena.magicstorage.blockentity.StorageHeartBlockEntity;
import com.arena.magicstorage.registry.ModBlocks;
import com.arena.magicstorage.registry.ModMenus;
import com.arena.magicstorage.storage.NetworkHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.SimpleMenuProvider;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.level.block.Block;
import org.jetbrains.annotations.Nullable;

public class StorageAccessMenu extends AbstractStorageMenu {
   public static final int ROWS = 5;

   public StorageAccessMenu(
      int var1, Inventory var2, @Nullable BlockPos var3, @Nullable StorageHeartBlockEntity var4, int var5, @Nullable SmeltingAccessBlockEntity var6
   ) {
      super((MenuType<?>)ModMenus.STORAGE_ACCESS.get(), var1, var2, var3, var4, 5, var5, var6);
   }

   public static StorageAccessMenu createClient(int var0, Inventory var1) {
      return new StorageAccessMenu(var0, var1, null, null, 0, null);
   }

   public static void open(Player var0, @Nullable BlockPos var1, NetworkHelper.Network var2) {
      var0.openMenu(
         new SimpleMenuProvider(
            (var2x, var3, var4) -> new StorageAccessMenu(var2x, var3, var1, var2.heart(), var2.features(), var2.smelter()),
            Component.translatable("gui.magicstorage.storage_access")
         )
      );
   }

   @Override
   protected Block getAccessBlock() {
      return (Block)ModBlocks.STORAGE_ACCESS.get();
   }
}
