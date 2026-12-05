package com.arena.magicstorage.registry;

import com.arena.magicstorage.block.CraftingAccessBlock;
import com.arena.magicstorage.block.SmeltingAccessBlock;
import com.arena.magicstorage.block.StorageAccessBlock;
import com.arena.magicstorage.block.StorageHeartBlock;
import com.arena.magicstorage.block.StorageUnitBlock;
import net.minecraft.world.level.block.SoundType;
import net.minecraft.world.level.block.state.BlockBehaviour.Properties;
import net.minecraft.world.level.material.MapColor;
import net.neoforged.neoforge.registries.DeferredBlock;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.Blocks;

public final class ModBlocks {
   public static final Blocks BLOCKS = DeferredRegister.createBlocks("magicstorage");
   public static final DeferredBlock<StorageUnitBlock> STORAGE_UNIT = BLOCKS.register(
      "storage_unit",
      () -> new StorageUnitBlock(Properties.of().mapColor(MapColor.COLOR_BLUE).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST))
   );
   public static final DeferredBlock<StorageHeartBlock> STORAGE_HEART = BLOCKS.register(
      "storage_heart",
      () -> new StorageHeartBlock(Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(4.0F, 8.0F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST))
   );
   public static final DeferredBlock<StorageAccessBlock> STORAGE_ACCESS = BLOCKS.register(
      "storage_access",
      () -> new StorageAccessBlock(Properties.of().mapColor(MapColor.COLOR_PURPLE).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST))
   );
   public static final DeferredBlock<CraftingAccessBlock> CRAFTING_ACCESS = BLOCKS.register(
      "crafting_access",
      () -> new CraftingAccessBlock(Properties.of().mapColor(MapColor.COLOR_PINK).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST))
   );
   public static final DeferredBlock<SmeltingAccessBlock> SMELTING_ACCESS = BLOCKS.register(
      "smelting_access",
      () -> new SmeltingAccessBlock(
            Properties.of().mapColor(MapColor.COLOR_ORANGE).strength(3.0F, 6.0F).requiresCorrectToolForDrops().sound(SoundType.AMETHYST)
         )
   );

   private ModBlocks() {
   }
}
