package com.arena.magicstorage.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;

/**
 * Sent when the player clicks the JEI plus button on a crafting recipe: the server pulls the
 * ingredients of that recipe straight out of the storage network into the 3x3 grid.
 */
public record CraftFillPayload(int containerId, ResourceLocation recipeId, ItemStack result) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<CraftFillPayload> TYPE = new CustomPacketPayload.Type<>(
      ResourceLocation.fromNamespaceAndPath("magicstorage", "craft_fill")
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, CraftFillPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, CraftFillPayload::containerId,
      ResourceLocation.STREAM_CODEC, CraftFillPayload::recipeId,
      ItemStack.OPTIONAL_STREAM_CODEC, CraftFillPayload::result,
      CraftFillPayload::new
   );

   public CraftFillPayload(int var1, ResourceLocation var2) {
      this(var1, var2, ItemStack.EMPTY);
   }

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
