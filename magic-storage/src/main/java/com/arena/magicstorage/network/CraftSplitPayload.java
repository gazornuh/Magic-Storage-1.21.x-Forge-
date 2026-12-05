package com.arena.magicstorage.network;

import java.util.List;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.resources.ResourceLocation;

/**
 * Left button drag released: the server shares the stack on the cursor between the given slots.
 * Doing the split in one packet keeps it exact - repeated "place one" clicks would be spread over
 * several ticks and can be swallowed by the duplicate guard.
 */
public record CraftSplitPayload(int containerId, List<Integer> slots) implements CustomPacketPayload {
   public static final CustomPacketPayload.Type<CraftSplitPayload> TYPE = new CustomPacketPayload.Type<>(
      ResourceLocation.fromNamespaceAndPath("magicstorage", "craft_split")
   );
   public static final StreamCodec<RegistryFriendlyByteBuf, CraftSplitPayload> STREAM_CODEC = StreamCodec.composite(
      ByteBufCodecs.VAR_INT, CraftSplitPayload::containerId,
      ByteBufCodecs.VAR_INT.apply(ByteBufCodecs.<io.netty.buffer.ByteBuf, Integer>list()),
      CraftSplitPayload::slots,
      CraftSplitPayload::new
   );

   public CustomPacketPayload.Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
