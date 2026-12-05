package com.arena.magicstorage.storage;

import com.arena.magicstorage.Config;
import com.arena.magicstorage.block.CraftingAccessBlock;
import com.arena.magicstorage.block.SmeltingAccessBlock;
import com.arena.magicstorage.blockentity.SmeltingAccessBlockEntity;
import com.arena.magicstorage.blockentity.StorageHeartBlockEntity;
import com.arena.magicstorage.registry.ModBlocks;
import com.arena.magicstorage.registry.ModTags;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public final class NetworkHelper {
   public static final int FEATURE_CRAFTING = 1;
   public static final int FEATURE_SMELTING = 2;

   private NetworkHelper() {
   }

   public static Optional<NetworkHelper.Network> find(Level var0, BlockPos var1) {
      if (var0 != null && var0.isLoaded(var1)) {
         HashSet var2 = new HashSet();
         ArrayDeque var3 = new ArrayDeque();
         ArrayList var4 = new ArrayList();
         int var5 = 0;
         int var6 = 0;
         byte var7 = 0;
         SmeltingAccessBlockEntity var8 = null;
         int var9 = Integer.MAX_VALUE;
         int var10 = Config.maxNetworkBlocks();
         var3.add(var1);

         while (!var3.isEmpty() && var2.size() < var10) {
            BlockPos var11 = (BlockPos)var3.poll();
            if (var2.add(var11)) {
               BlockState var12 = var0.getBlockState(var11);
               if (var12.is(ModTags.Blocks.NETWORK_PARTS)) {
                  var6++;

                  for (Direction var16 : Direction.values()) {
                     BlockPos var17 = var11.relative(var16);
                     if (!var2.contains(var17) && var0.isLoaded(var17)) {
                        var3.add(var17);
                     }
                  }

                  if (var12.is((Block)ModBlocks.STORAGE_UNIT.get())) {
                     var5++;
                  } else if (var0.getBlockEntity(var11) instanceof StorageHeartBlockEntity var20) {
                     var4.add(var20);
                  }

                  Block var21 = var12.getBlock();
                  if (var21 instanceof CraftingAccessBlock) {
                     var7 |= 1;
                  } else if (var21 instanceof SmeltingAccessBlock) {
                     var7 |= 3;
                     int var23 = var11.distManhattan(var1);
                     if (var23 < var9 && var0.getBlockEntity(var11) instanceof SmeltingAccessBlockEntity var24) {
                        var9 = var23;
                        var8 = var24;
                     }
                  }
               }
            }
         }

         if (var4.size() != 1) {
            return Optional.empty();
         } else {
            StorageHeartBlockEntity var18 = (StorageHeartBlockEntity)var4.get(0);
            int var19 = Config.heartBaseSlots() + var18.getBonusSlots() + var5 * Config.slotsPerUnit();
            return Optional.of(new NetworkHelper.Network(var18, var19, var6, var7, var8));
         }
      } else {
         return Optional.empty();
      }
   }

   public static int refreshCapacity(StorageHeartBlockEntity var0) {
      Level var1 = var0.getLevel();
      return var1 != null && !var1.isClientSide() ? find(var1, var0.getBlockPos()).map(var1x -> {
         var0.getStorage().setCapacity(var1x.capacity());
         return var1x.capacity();
      }).orElse(0) : var0.getStorage().getCapacity();
   }

   public static record Network(StorageHeartBlockEntity heart, int capacity, int parts, int features, @Nullable SmeltingAccessBlockEntity smelter) {
   }
}
