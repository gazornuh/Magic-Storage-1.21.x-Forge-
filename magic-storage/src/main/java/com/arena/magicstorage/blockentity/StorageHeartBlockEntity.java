package com.arena.magicstorage.blockentity;

import com.arena.magicstorage.registry.ModBlockEntities;
import com.arena.magicstorage.storage.NetworkHelper;
import com.arena.magicstorage.storage.NetworkItemHandler;
import com.arena.magicstorage.storage.NetworkStorage;
import net.minecraft.core.BlockPos;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.level.block.state.BlockState;

public class StorageHeartBlockEntity extends BlockEntity {
   /** Chunks kept loaded around the heart, in chunk radius: the network stays online from afar. */
   public static final int FORCED_CHUNK_RADIUS = 1;
   private final NetworkStorage storage = new NetworkStorage();
   private final NetworkItemHandler itemHandler = new NetworkItemHandler(this.storage);
   private int tickCounter;
   private int bonusSlots;
   private int multiSmeltLevel;
   private int smeltSpeedLevel;
   private int multiCookLevel;

   public StorageHeartBlockEntity(BlockPos var1, BlockState var2) {
      super((BlockEntityType)ModBlockEntities.STORAGE_HEART.get(), var1, var2);
      this.storage.setChangeListener(this::setChanged);
   }

   /** Forced chunks follow the heart: they are taken on load and released when the block is gone. */
   public static void setForced(Level var0, BlockPos var1, boolean var2) {
      if (var0 instanceof ServerLevel var3) {
         int var4 = var1.getX() >> 4;
         int var5 = var1.getZ() >> 4;

         for (int var6 = -FORCED_CHUNK_RADIUS; var6 <= FORCED_CHUNK_RADIUS; var6++) {
            for (int var7 = -FORCED_CHUNK_RADIUS; var7 <= FORCED_CHUNK_RADIUS; var7++) {
               var3.setChunkForced(var4 + var6, var5 + var7, var2);
            }
         }
      }
   }

   public void setLevel(Level var1) {
      super.setLevel(var1);
      setForced(var1, this.worldPosition, true);
   }

   public NetworkStorage getStorage() {
      return this.storage;
   }

   public int getBonusSlots() {
      return this.bonusSlots;
   }

   public int addUpgrade(int var1) {
      this.bonusSlots = this.bonusSlots + Math.max(0, var1);
      this.setChanged();
      return this.bonusSlots;
   }

   public int getMultiSmeltLevel() {
      return this.multiSmeltLevel;
   }

   public int getSmeltSpeedLevel() {
      return this.smeltSpeedLevel;
   }

   public int getMultiCookLevel() {
      return this.multiCookLevel;
   }

   /** Adds one Multi Smelting upgrade (one more item type); -1 when the limit is reached. */
   public int addMultiCookUpgrade(int var1) {
      if (this.multiCookLevel >= Math.max(1, var1)) {
         return -1;
      }

      this.multiCookLevel++;
      this.setChanged();
      return this.multiCookLevel;
   }

   /** Adds one Multi Furnace upgrade; returns the new level or -1 when the limit is reached. */
   public int addMultiSmeltUpgrade(int var1) {
      if (this.multiSmeltLevel >= Math.max(1, var1)) {
         return -1;
      }

      this.multiSmeltLevel++;
      this.setChanged();
      return this.multiSmeltLevel;
   }

   /** Adds one Smelting Speed upgrade; returns the new level or -1 when the limit is reached. */
   public int addSmeltSpeedUpgrade(int var1) {
      if (this.smeltSpeedLevel >= Math.max(1, var1)) {
         return -1;
      }

      this.smeltSpeedLevel++;
      this.setChanged();
      return this.smeltSpeedLevel;
   }

   public NetworkItemHandler getItemHandler() {
      return this.itemHandler;
   }

   public static void serverTick(Level var0, BlockPos var1, BlockState var2, StorageHeartBlockEntity var3) {
      if (++var3.tickCounter >= 40) {
         var3.tickCounter = 0;
         int var4 = var3.storage.getCapacity();
         int var5 = NetworkHelper.refreshCapacity(var3);
         if (var4 != var5) {
            var3.setChanged();
         }
      }
   }

   public void dropContents() {
      if (this.level != null) {
         for (ItemStack var2 : this.storage.getStacks()) {
            Block.popResource(this.level, this.worldPosition, var2.copy());
         }

         this.storage.clear();
      }
   }

   protected void saveAdditional(CompoundTag var1, Provider var2) {
      super.saveAdditional(var1, var2);
      this.storage.save(var2, var1);
      var1.putInt("BonusSlots", this.bonusSlots);
      var1.putInt("MultiSmeltLevel", this.multiSmeltLevel);
      var1.putInt("SmeltSpeedLevel", this.smeltSpeedLevel);
      var1.putInt("MultiCookLevel", this.multiCookLevel);
   }

   protected void loadAdditional(CompoundTag var1, Provider var2) {
      super.loadAdditional(var1, var2);
      // a chunk that comes back from disk (or a world restart) has to re-take its chunks
      if (this.level != null) {
         setForced(this.level, this.worldPosition, true);
      }

      this.storage.load(var2, var1);
      this.bonusSlots = Math.max(0, var1.getInt("BonusSlots"));
      this.multiSmeltLevel = Math.max(0, var1.getInt("MultiSmeltLevel"));
      this.smeltSpeedLevel = Math.max(0, var1.getInt("SmeltSpeedLevel"));
      this.multiCookLevel = Math.max(0, var1.getInt("MultiCookLevel"));
   }
}
