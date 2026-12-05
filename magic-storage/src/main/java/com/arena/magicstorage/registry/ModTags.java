package com.arena.magicstorage.registry;

import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.world.level.block.Block;

public final class ModTags {
   private ModTags() {
   }

   public static ResourceLocation id(String var0) {
      return ResourceLocation.fromNamespaceAndPath("magicstorage", var0);
   }

   public static final class Blocks {
      public static final TagKey<Block> NETWORK_PARTS = TagKey.create(Registries.BLOCK, ModTags.id("network_parts"));

      private Blocks() {
      }
   }
}
