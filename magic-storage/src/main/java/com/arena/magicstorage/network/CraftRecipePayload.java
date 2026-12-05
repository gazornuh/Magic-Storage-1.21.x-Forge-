package com.arena.magicstorage.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * JEI independent shortcut: ctrl + click an item of the network and the server puts the first
 * crafting recipe for it that the network can pay for into the 3x3 grid. Repeating the click
 * cycles through the other recipes.
 */
public record CraftRecipePayload(int containerId, ItemStack target, int offset) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<CraftRecipePayload> TYPE = new CustomPacketPayload.Type<>(
      ResourceLocation.fromNamespaceAndPath("magicstorage", "craft_recipe")
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, CraftRecipePayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, CraftRecipePayload::containerId,
      ItemStack.STREAM_CODEC, CraftRecipePayload::target,
      ByteBufCodecs.VAR_INT, CraftRecipePayload::offset,
      CraftRecipePayload::new
   );

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
