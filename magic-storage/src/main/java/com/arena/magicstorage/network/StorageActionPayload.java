package com.arena.magicstorage.network;

import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload.Type;
import net.minecraft.resources.ResourceLocation;

public record StorageActionPayload(
   int containerId, String query, int sort, int page, int mode, boolean merged, long favorites, boolean craftFromNetwork, int category, int action
)
   implements CustomPacketPayload {
   public static final int ACTION_STATE = 0;
   public static final int ACTION_DEPOSIT = 1;
   public static final int ACTION_FAVORITE = 2;
   public static final Type<StorageActionPayload> TYPE = new Type(ResourceLocation.fromNamespaceAndPath("magicstorage", "storage_action"));
   public static final StreamCodec<RegistryFriendlyByteBuf, StorageActionPayload> STREAM_CODEC = StreamCodec.of(
      (var0, var1) -> {
         ByteBufCodecs.VAR_INT.encode(var0, var1.containerId());
         ByteBufCodecs.STRING_UTF8.encode(var0, var1.query());
         ByteBufCodecs.VAR_INT.encode(var0, var1.sort());
         ByteBufCodecs.VAR_INT.encode(var0, var1.page());
         ByteBufCodecs.VAR_INT.encode(var0, var1.mode());
         ByteBufCodecs.BOOL.encode(var0, var1.merged());
         ByteBufCodecs.VAR_LONG.encode(var0, var1.favorites());
         ByteBufCodecs.BOOL.encode(var0, var1.craftFromNetwork());
         ByteBufCodecs.VAR_INT.encode(var0, var1.category());
         ByteBufCodecs.VAR_INT.encode(var0, var1.action());
      },
      var0 -> new StorageActionPayload(
            (Integer)ByteBufCodecs.VAR_INT.decode(var0),
            (String)ByteBufCodecs.STRING_UTF8.decode(var0),
            (Integer)ByteBufCodecs.VAR_INT.decode(var0),
            (Integer)ByteBufCodecs.VAR_INT.decode(var0),
            (Integer)ByteBufCodecs.VAR_INT.decode(var0),
            (Boolean)ByteBufCodecs.BOOL.decode(var0),
            (Long)ByteBufCodecs.VAR_LONG.decode(var0),
            (Boolean)ByteBufCodecs.BOOL.decode(var0),
            (Integer)ByteBufCodecs.VAR_INT.decode(var0),
            (Integer)ByteBufCodecs.VAR_INT.decode(var0)
         )
   );

   public static StorageActionPayload state(int var0, String var1, int var2, int var3, int var4, boolean var5, long var6, boolean var7, int var8) {
      return new StorageActionPayload(var0, var1, var2, var3, var4, var5, var6, var7, var8, 0);
   }

   public static StorageActionPayload deposit(int var0, String var1, int var2, int var3, int var4, boolean var5, long var6, boolean var7, int var8) {
      return new StorageActionPayload(var0, var1, var2, var3, var4, var5, var6, var7, var8, 1);
   }

   public static StorageActionPayload favorite(int var0, String var1, int var2, int var3, int var4, boolean var5, long var6, boolean var7, int var8) {
      return new StorageActionPayload(var0, var1, var2, var3, var4, var5, var6, var7, var8, 2);
   }

   public Type<? extends CustomPacketPayload> type() {
      return TYPE;
   }
}
