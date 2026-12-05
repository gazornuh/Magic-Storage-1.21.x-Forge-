package com.arena.magicstorage.registry;

import com.arena.magicstorage.blockentity.SmeltingAccessBlockEntity;
import com.arena.magicstorage.blockentity.StorageHeartBlockEntity;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.entity.BlockEntityType.Builder;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModBlockEntities {
   public static final DeferredRegister<BlockEntityType<?>> BLOCK_ENTITIES = DeferredRegister.create(Registries.BLOCK_ENTITY_TYPE, "magicstorage");
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<StorageHeartBlockEntity>> STORAGE_HEART = BLOCK_ENTITIES.register(
      "storage_heart", () -> Builder.of(StorageHeartBlockEntity::new, new Block[]{(Block)ModBlocks.STORAGE_HEART.get()}).build(null)
   );
   public static final DeferredHolder<BlockEntityType<?>, BlockEntityType<SmeltingAccessBlockEntity>> SMELTING_ACCESS = BLOCK_ENTITIES.register(
      "smelting_access", () -> Builder.of(SmeltingAccessBlockEntity::new, new Block[]{(Block)ModBlocks.SMELTING_ACCESS.get()}).build(null)
   );

   private ModBlockEntities() {
   }
}
