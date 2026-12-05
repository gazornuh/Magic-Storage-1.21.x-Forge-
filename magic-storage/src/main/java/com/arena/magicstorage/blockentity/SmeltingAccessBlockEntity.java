package com.arena.magicstorage.blockentity;

import com.arena.magicstorage.Config;
import com.arena.magicstorage.registry.ModBlockEntities;
import com.arena.magicstorage.storage.NetworkHelper;
import com.arena.magicstorage.storage.NetworkStorage;
import java.util.ArrayList;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Container;
import net.minecraft.world.ContainerHelper;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.item.crafting.SmeltingRecipe;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import org.jetbrains.annotations.Nullable;

public class SmeltingAccessBlockEntity extends BlockEntity implements Container {
   /** Input slots, one per simultaneously smelted item type (Multi Smelting upgrade). */
   public static final int INPUT_TYPES = 4;
   public static final int SLOT_INPUT = 0;
   public static final int SLOT_FUEL = 4;
   public static final int SLOT_RESULT = 5;
   public static final int SLOT_COUNT = 6;
   private final NonNullList<ItemStack> items = NonNullList.withSize(SLOT_COUNT, ItemStack.EMPTY);
   private int burnTime;
   private int burnDuration = 1;
   /** One progress counter per input type; each of them advances {@link #lanes} items per tick. */
   private final int[] cookTimes = new int[INPUT_TYPES];
   private int cookTimeTotal = 1;
   private int lanes = 1;
   private int types = 1;
   private int speedLevel;
   private int networkCacheTicker;
   @Nullable
   private NetworkStorage cachedStorage;

   public SmeltingAccessBlockEntity(BlockPos var1, BlockState var2) {
      super((BlockEntityType)ModBlockEntities.SMELTING_ACCESS.get(), var1, var2);
   }

   public static void serverTick(Level var0, BlockPos var1, BlockState var2, SmeltingAccessBlockEntity var3) {
      boolean var4 = false;
      // keeps the cached storage *and* the upgrade levels of the heart fresh
      var3.storage(var0);
      int var5 = var3.activeTypes();
      int var6 = var3.activeLanes();
      var3.cookTimeTotal = var3.computeCookTimeTotal();
      if (var3.burnTime > 0) {
         var3.burnTime--;
         var4 = true;
      }

      boolean var7 = false;

      for (int var8 = 0; var8 < var5; var8++) {
         var7 |= var3.canSmelt(var0, var8);
      }

      if (var3.burnTime <= 0 && var7) {
         int var14 = var3.consumeFuel(var0);
         if (var14 > 0) {
            var3.burnTime = var14;
            var3.burnDuration = var14;
            var4 = true;
         }
      }

      for (int var15 = 0; var15 < var5; var15++) {
         if (var3.burnTime <= 0 || !var3.canSmelt(var0, var15)) {
            if (var3.cookTimes[var15] > 0 && var3.burnTime <= 0) {
               var3.cookTimes[var15] = Math.max(0, var3.cookTimes[var15] - 2);
               var4 = true;
            }
            continue;
         }

         // every type has its own counter, and the Multi Furnace upgrade lets one counter melt
         // several items of the same kind at the same time
         var3.cookTimes[var15] = Math.min(var3.cookTimeTotal, var3.cookTimes[var15] + var6);
         if (var3.cookTimes[var15] >= var3.cookTimeTotal) {
            var3.smelt(var0, var15, var6);
            var3.cookTimes[var15] = 0;
         }

         var4 = true;
      }

      if (var3.pushOutput(var0)) {
         var4 = true;
      }

      if (var4 && var0.getGameTime() % 20L == 0L) {
         var3.setChanged();
      }
   }

   /** Reads the upgrade levels from the heart of the network (cached together with the storage). */
   private void readUpgrades(NetworkHelper.Network var1) {
      StorageHeartBlockEntity var2 = var1 == null ? null : var1.heart();
      this.lanes = lanesFor(var2 == null ? 0 : var2.getMultiSmeltLevel(), Config.maxSmeltLanes());
      this.types = typesFor(var2 == null ? 0 : var2.getMultiCookLevel(), Config.maxSmeltTypes());
      this.speedLevel = var2 == null ? 0 : Math.min(Config.maxSmeltSpeedLevels(), var2.getSmeltSpeedLevel());
   }

   private int activeLanes() {
      return Math.max(1, Math.min(Config.maxSmeltLanes(), this.lanes));
   }

   private int activeTypes() {
      return Math.max(1, Math.min(Config.maxSmeltTypes(), this.types));
   }

   public int getTypes() {
      return this.activeTypes();
   }

   private int computeCookTimeTotal() {
      return cookTimeFor(Config.smeltTimeTicks(), this.speedLevel, Config.smeltingSpeedPercent());
   }

   /** Ticks per item for a given speed level; pure math so it can be unit tested. */
   public static int cookTimeFor(int var0, int var1, int var2) {
      int var3 = 100 + Math.max(0, var1) * Math.max(1, var2);
      return Math.max(4, Math.round((float)Math.max(1, var0) * 100.0F / (float)var3));
   }

   /** How many items are smelted at the same time for a given Multi Furnace level. */
   public static int lanesFor(int var0, int var1) {
      return Math.max(1, Math.min(Math.max(1, var1), 1 + Math.max(0, var0)));
   }

   /** How many different item types can be smelted at once for a given Multi Smelting level. */
   public static int typesFor(int var0, int var1) {
      return Math.max(1, Math.min(Math.min(Math.max(1, var1), INPUT_TYPES), 1 + Math.max(0, var0)));
   }

   public int getLanes() {
      return this.activeLanes();
   }

   public int getSpeedPercent() {
      return 100 + this.speedLevel * Config.smeltingSpeedPercent();
   }

   public int getCookTime(int var1) {
      return var1 >= 0 && var1 < this.cookTimes.length ? this.cookTimes[var1] : 0;
   }

   @Nullable
   private NetworkStorage storage(Level var1) {
      if (this.networkCacheTicker-- <= 0 || this.cachedStorage == null) {
         this.networkCacheTicker = 20;
         NetworkHelper.Network var2 = NetworkHelper.find(var1, this.worldPosition).orElse(null);
         if (var2 == null) {
            this.cachedStorage = null;
            this.readUpgrades(null);
            return null;
         }

         this.readUpgrades(var2);
         var2.heart().getStorage().setCapacity(var2.capacity());
         this.cachedStorage = var2.heart().getStorage();
      }

      return this.cachedStorage;
   }

   private boolean canSmelt(Level var1, int var2) {
      ItemStack var3 = (ItemStack)this.items.get(var2);
      if (var3.isEmpty()) {
         return false;
      } else {
         Optional var4 = var1.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(var3), var1);
         if (var4.isEmpty()) {
            return false;
         } else {
            ItemStack var5 = ((SmeltingRecipe)((RecipeHolder)var4.get()).value()).getResultItem(var1.registryAccess());
            if (var5.isEmpty()) {
               return false;
            } else {
               this.cookTimeTotal = Math.max(1, this.computeCookTimeTotal());
               ItemStack var6 = (ItemStack)this.items.get(SLOT_RESULT);
               if (var6.isEmpty()) {
                  return true;
               } else if (!ItemStack.isSameItemSameComponents(var6, var5)) {
                  return false;
               } else {
                  int var7 = var6.getCount() + var5.getCount() * this.activeLanes();
                  return var7 <= var6.getMaxStackSize();
               }
            }
         }
      }
   }

   private int consumeFuel(Level var1) {
      ItemStack var2 = (ItemStack)this.items.get(SLOT_FUEL);
      if (!var2.isEmpty() && AbstractFurnaceBlockEntity.isFuel(var2)) {
         int var8 = burnValue(var2);
         ItemStack var9 = ItemStack.EMPTY;
         if (var2.getItem().hasCraftingRemainingItem()) {
            var9 = new ItemStack(var2.getItem().getCraftingRemainingItem());
         }

         var2.shrink(1);
         if (var2.isEmpty()) {
            this.items.set(SLOT_FUEL, var9.isEmpty() ? ItemStack.EMPTY : var9);
         }

         this.setChanged();
         return var8;
      } else {
         NetworkStorage var3 = this.storage(var1);
         if (var3 == null) {
            return 0;
         } else {
            for (ItemStack var5 : new ArrayList<>(var3.getStacks())) {
               if (AbstractFurnaceBlockEntity.isFuel(var5)) {
                  int var6 = burnValue(var5);
                  if (var6 > 0) {
                     ItemStack var7 = var3.extract(var5, 1);
                     if (!var7.isEmpty()) {
                        this.setChanged();
                        return var6;
                     }
                  }
               }
            }

            return 0;
         }
      }
   }

   private static int burnValue(ItemStack var0) {
      Integer var1 = (Integer)AbstractFurnaceBlockEntity.getFuel().get(var0.getItem());
      return var1 == null ? 0 : var1;
   }

   private void smelt(Level var1, int var2, int var3) {
      ItemStack var4 = (ItemStack)this.items.get(var2);
      if (!var4.isEmpty()) {
         Optional var5 = var1.getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(var4), var1);
         if (!var5.isEmpty()) {
            ItemStack var6 = ((SmeltingRecipe)((RecipeHolder)var5.get()).value()).getResultItem(var1.registryAccess()).copy();
            if (!var6.isEmpty()) {
               for (int var7 = 0; var7 < Math.max(1, var3) && !var4.isEmpty(); var7++) {
                  ItemStack var8 = (ItemStack)this.items.get(SLOT_RESULT);
                  if (var8.isEmpty()) {
                     this.items.set(SLOT_RESULT, var6.copy());
                  } else {
                     if (var8.getCount() + var6.getCount() > var8.getMaxStackSize()) {
                        break;
                     }

                     var8.grow(var6.getCount());
                  }

                  var4.shrink(1);
               }

               if (var4.isEmpty()) {
                  this.items.set(var2, ItemStack.EMPTY);
               }

               this.setChanged();
            }
         }
      }
   }

   private boolean pushOutput(Level var1) {
      ItemStack var2 = (ItemStack)this.items.get(SLOT_RESULT);
      if (var2.isEmpty()) {
         return false;
      } else {
         NetworkStorage var3 = this.storage(var1);
         if (var3 == null) {
            return false;
         } else {
            ItemStack var4 = var3.insert(var2, false);
            if (var4.getCount() != var2.getCount()) {
               this.items.set(SLOT_RESULT, var4.isEmpty() ? ItemStack.EMPTY : var4);
               this.setChanged();
               return true;
            } else {
               return false;
            }
         }
      }
   }

   public int getBurnTime() {
      return this.burnTime;
   }

   public int getBurnDuration() {
      return Math.max(1, this.burnDuration);
   }

   public int getCookTimeTotal() {
      return Math.max(1, this.cookTimeTotal);
   }

   public void dropContents() {
      if (this.level != null) {
         for (ItemStack var2 : this.items) {
            if (!var2.isEmpty()) {
               Block.popResource(this.level, this.worldPosition, var2.copy());
            }
         }

         this.items.clear();
      }
   }

   public int getContainerSize() {
      return SLOT_COUNT;
   }

   public boolean isEmpty() {
      for (ItemStack var2 : this.items) {
         if (!var2.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int var1) {
      return var1 >= 0 && var1 < SLOT_COUNT ? (ItemStack)this.items.get(var1) : ItemStack.EMPTY;
   }

   public ItemStack removeItem(int var1, int var2) {
      ItemStack var3 = ContainerHelper.removeItem(this.items, var1, var2);
      if (!var3.isEmpty()) {
         this.setChanged();
      }

      return var3;
   }

   public ItemStack removeItemNoUpdate(int var1) {
      return ContainerHelper.takeItem(this.items, var1);
   }

   public void setItem(int var1, ItemStack var2) {
      if (var1 >= 0 && var1 < SLOT_COUNT) {
         this.items.set(var1, var2);
         this.setChanged();
      }
   }

   public boolean stillValid(Player var1) {
      return Container.stillValidBlockEntity(this, var1);
   }

   public void clearContent() {
      this.items.clear();
   }

   public NonNullList<ItemStack> getItems() {
      return this.items;
   }

   protected void saveAdditional(CompoundTag var1, Provider var2) {
      super.saveAdditional(var1, var2);
      ContainerHelper.saveAllItems(var1, this.items, var2);
      var1.putInt("BurnTime", this.burnTime);
      var1.putInt("BurnDuration", this.burnDuration);
      var1.putIntArray("CookTimes", this.cookTimes);
      var1.putInt("CookTimeTotal", this.cookTimeTotal);
      var1.putBoolean("SmeltLayoutV2", true);
   }

   protected void loadAdditional(CompoundTag var1, Provider var2) {
      super.loadAdditional(var1, var2);
      this.items.clear();
      ContainerHelper.loadAllItems(var1, this.items, var2);
      if (!var1.getBoolean("SmeltLayoutV2")) {
         // 1.5.0 and older stored input/fuel/result in slots 0/1/2
         ItemStack var5 = (ItemStack)this.items.get(1);
         ItemStack var6 = (ItemStack)this.items.get(2);
         this.items.set(1, ItemStack.EMPTY);
         this.items.set(2, ItemStack.EMPTY);
         this.items.set(SLOT_FUEL, var5);
         this.items.set(SLOT_RESULT, var6);
      }

      this.burnTime = var1.getInt("BurnTime");
      this.burnDuration = Math.max(1, var1.getInt("BurnDuration"));
      int[] var3 = var1.getIntArray("CookTimes");

      for (int var4 = 0; var4 < this.cookTimes.length; var4++) {
         this.cookTimes[var4] = var4 < var3.length ? Math.max(0, var3[var4]) : 0;
      }

      this.cookTimeTotal = Math.max(1, var1.getInt("CookTimeTotal"));
   }
}
