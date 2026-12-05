package com.arena.magicstorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.CreativeModeTab.Row;
import net.minecraft.world.level.ItemLike;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModCreativeTab {
   public static final DeferredRegister<CreativeModeTab> TABS = DeferredRegister.create(Registries.CREATIVE_MODE_TAB, "magicstorage");
   public static final DeferredHolder<CreativeModeTab, CreativeModeTab> MAGIC_STORAGE = TABS.register(
      "magic_storage",
      () -> CreativeModeTab.builder(Row.TOP, 0)
            .title(Component.translatable("itemGroup.magicstorage"))
            .icon(() -> ((BlockItem)ModItems.STORAGE_HEART.get()).getDefaultInstance())
            .displayItems((var0, var1) -> {
               var1.accept((ItemLike)ModItems.STORAGE_UNIT.get());
               var1.accept((ItemLike)ModItems.STORAGE_HEART.get());
               var1.accept((ItemLike)ModItems.STORAGE_ACCESS.get());
               var1.accept((ItemLike)ModItems.CRAFTING_ACCESS.get());
               var1.accept((ItemLike)ModItems.SMELTING_ACCESS.get());
               var1.accept((ItemLike)ModItems.STORAGE_UPGRADE.get());
               var1.accept((ItemLike)ModItems.MULTI_SMELT_UPGRADE.get());
               var1.accept((ItemLike)ModItems.MULTI_COOK_UPGRADE.get());
               var1.accept((ItemLike)ModItems.SMELT_SPEED_UPGRADE.get());
               var1.accept((ItemLike)ModItems.REMOTE_ACCESS.get());
            })
            .build()
   );

   private ModCreativeTab() {
   }
}
