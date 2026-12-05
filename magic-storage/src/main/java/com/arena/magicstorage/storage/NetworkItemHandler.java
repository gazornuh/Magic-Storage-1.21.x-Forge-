package com.arena.magicstorage.storage;

import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.items.IItemHandler;

public class NetworkItemHandler implements IItemHandler {
   private final NetworkStorage storage;

   public NetworkItemHandler(NetworkStorage var1) {
      this.storage = var1;
   }

   public int getSlots() {
      return Math.max(this.storage.getCapacity(), this.storage.getUsedSlots());
   }

   public ItemStack getStackInSlot(int var1) {
      return this.storage.getStackInSlot(var1);
   }

   public ItemStack insertItem(int var1, ItemStack var2, boolean var3) {
      return this.storage.insert(var2, var3);
   }

   public ItemStack extractItem(int var1, int var2, boolean var3) {
      ItemStack var4 = this.storage.getStackInSlot(var1);
      if (var4.isEmpty() || var2 <= 0) {
         return ItemStack.EMPTY;
      } else {
         return var3 ? var4.copyWithCount(Math.min(var2, var4.getCount())) : this.storage.extractFromSlot(var1, var2);
      }
   }

   public int getSlotLimit(int var1) {
      return 64;
   }

   public boolean isItemValid(int var1, ItemStack var2) {
      return true;
   }
}
