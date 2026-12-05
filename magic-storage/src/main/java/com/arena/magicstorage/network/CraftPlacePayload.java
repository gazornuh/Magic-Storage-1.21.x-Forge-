package com.arena.magicstorage.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Puts the stack the player carries into one of the terminal's own slot areas (crafting grid,
 * smelter, fuel). The mod sends this itself instead of a vanilla container click, because other
 * mods (recipe viewers with a global mouse hook) can inject their own clicks into the same square -
 * then two items land where one was asked for.
 */
public record CraftPlacePayload(int containerId, int slotIndex, boolean single) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<CraftPlacePayload> TYPE = new CustomPacketPayload.Type<>(
      ResourceLocation.fromNamespaceAndPath("magicstorage", "craft_place")
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, CraftPlacePayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, CraftPlacePayload::containerId,
      ByteBufCodecs.VAR_INT, CraftPlacePayload::slotIndex,
      ByteBufCodecs.BOOL, CraftPlacePayload::single,
      CraftPlacePayload::new
   );

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
