package com.arena.magicstorage.registry;

import com.arena.magicstorage.item.RemoteAccessItem;
import com.arena.magicstorage.item.UpgradeItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Item.Properties;
import net.neoforged.neoforge.registries.DeferredItem;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Items;

public final class ModItems {
   public static final Items ITEMS = DeferredRegister.createItems("magicstorage");
   public static final DeferredItem<BlockItem> STORAGE_UNIT = ITEMS.registerSimpleBlockItem(ModBlocks.STORAGE_UNIT);
   public static final DeferredItem<BlockItem> STORAGE_HEART = ITEMS.registerSimpleBlockItem(ModBlocks.STORAGE_HEART);
   public static final DeferredItem<BlockItem> STORAGE_ACCESS = ITEMS.registerSimpleBlockItem(ModBlocks.STORAGE_ACCESS);
   public static final DeferredItem<BlockItem> CRAFTING_ACCESS = ITEMS.registerSimpleBlockItem(ModBlocks.CRAFTING_ACCESS);
   public static final DeferredItem<BlockItem> SMELTING_ACCESS = ITEMS.registerSimpleBlockItem(ModBlocks.SMELTING_ACCESS);
   public static final DeferredItem<UpgradeItem> STORAGE_UPGRADE = ITEMS.registerItem(
      "storage_upgrade", var0 -> new UpgradeItem(var0, UpgradeItem.Kind.STORAGE), new Properties().stacksTo(16)
   );
   public static final DeferredItem<UpgradeItem> MULTI_SMELT_UPGRADE = ITEMS.registerItem(
      "multi_smelt_upgrade", var0 -> new UpgradeItem(var0, UpgradeItem.Kind.MULTI_SMELT), new Properties().stacksTo(16)
   );
   public static final DeferredItem<UpgradeItem> MULTI_COOK_UPGRADE = ITEMS.registerItem(
      "multi_cook_upgrade", var0 -> new UpgradeItem(var0, UpgradeItem.Kind.MULTI_COOK), new Properties().stacksTo(16)
   );
   public static final DeferredItem<UpgradeItem> SMELT_SPEED_UPGRADE = ITEMS.registerItem(
      "smelt_speed_upgrade", var0 -> new UpgradeItem(var0, UpgradeItem.Kind.SMELT_SPEED), new Properties().stacksTo(16)
   );
   public static final DeferredItem<RemoteAccessItem> REMOTE_ACCESS = ITEMS.registerItem("remote_access", RemoteAccessItem::new, new Properties().stacksTo(1));

   private ModItems() {
   }
}
