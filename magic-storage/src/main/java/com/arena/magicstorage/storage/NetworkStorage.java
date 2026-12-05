package com.arena.magicstorage.storage;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Iterator;
import java.util.List;
import net.minecraft.core.HolderLookup.Provider;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.world.item.ItemStack;

public class NetworkStorage {
   private final List<ItemStack> items = new ArrayList<>();
   private int capacity;
   private Runnable changeListener = () -> {
   };

   public void setChangeListener(Runnable var1) {
      this.changeListener = var1 == null ? () -> {
      } : var1;
   }

   public int getCapacity() {
      return this.capacity;
   }

   public void setCapacity(int var1) {
      this.capacity = Math.max(0, var1);
   }

   public List<ItemStack> getStacks() {
      return Collections.unmodifiableList(this.items);
   }

   public boolean isEmpty() {
      return this.items.isEmpty();
   }

   public int getUsedSlots() {
      return this.items.size();
   }

   public int getTotalItemCount() {
      int var1 = 0;

      for (ItemStack var3 : this.items) {
         var1 += var3.getCount();
      }

      return var1;
   }

   public int getFreeSlots() {
      return Math.max(0, this.capacity - this.items.size());
   }

   public int count(ItemStack var1) {
      int var2 = 0;

      for (ItemStack var4 : this.items) {
         if (ItemStack.isSameItemSameComponents(var4, var1)) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   public ItemStack insert(ItemStack var1, boolean var2) {
      if (var1.isEmpty()) {
         return ItemStack.EMPTY;
      } else {
         ItemStack var3 = var1.copy();

         for (ItemStack var5 : this.items) {
            if (var3.isEmpty()) {
               break;
            }

            if (ItemStack.isSameItemSameComponents(var5, var3)) {
               int var6 = Math.min(var5.getMaxStackSize(), var3.getMaxStackSize());
               int var7 = var6 - var5.getCount();
               if (var7 > 0) {
                  int var8 = Math.min(var7, var3.getCount());
                  if (!var2) {
                     var5.grow(var8);
                  }

                  var3.shrink(var8);
               }
            }
         }

         int var9 = this.getFreeSlots();

         for (int var10 = var3.getMaxStackSize(); !var3.isEmpty() && var9 > 0; var9--) {
            int var11 = Math.min(var10, var3.getCount());
            if (!var2) {
               this.items.add(var3.copyWithCount(var11));
            }

            var3.shrink(var11);
         }

         if (!var2) {
            this.changeListener.run();
         }

         return var3;
      }
   }

   public ItemStack extract(ItemStack var1, int var2) {
      if (!var1.isEmpty() && var2 > 0) {
         ItemStack var3 = ItemStack.EMPTY;
         int var4 = var2;
         Iterator var5 = this.items.iterator();

         while (var5.hasNext() && var4 > 0) {
            ItemStack var6 = (ItemStack)var5.next();
            if (ItemStack.isSameItemSameComponents(var6, var1)) {
               int var7 = Math.min(var4, var6.getCount());
               if (var3.isEmpty()) {
                  var3 = var6.copyWithCount(var7);
               } else {
                  var3.grow(var7);
               }

               var6.shrink(var7);
               var4 -= var7;
               if (var6.isEmpty()) {
                  var5.remove();
               }
            }
         }

         if (!var3.isEmpty()) {
            this.changeListener.run();
         }

         return var3;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public ItemStack extractFromSlot(int var1, int var2) {
      if (var1 >= 0 && var1 < this.items.size()) {
         ItemStack var3 = this.items.get(var1);
         int var4 = Math.min(var2, var3.getCount());
         ItemStack var5 = var3.copyWithCount(var4);
         var3.shrink(var4);
         if (var3.isEmpty()) {
            this.items.remove(var1);
         }

         this.changeListener.run();
         return var5;
      } else {
         return ItemStack.EMPTY;
      }
   }

   public ItemStack getStackInSlot(int var1) {
      return var1 >= 0 && var1 < this.items.size() ? this.items.get(var1) : ItemStack.EMPTY;
   }

   public void clear() {
      this.items.clear();
      this.changeListener.run();
   }

   public void save(Provider var1, CompoundTag var2) {
      ListTag var3 = new ListTag();

      for (ItemStack var5 : this.items) {
         if (!var5.isEmpty()) {
            var3.add(var5.save(var1));
         }
      }

      var2.put("Items", var3);
      var2.putInt("Capacity", this.capacity);
   }

   public void load(Provider var1, CompoundTag var2) {
      this.items.clear();
      ListTag var3 = var2.getList("Items", 10);

      for (int var4 = 0; var4 < var3.size(); var4++) {
         ItemStack var5 = ItemStack.parseOptional(var1, var3.getCompound(var4));
         if (!var5.isEmpty()) {
            this.items.add(var5);
         }
      }

      this.capacity = var2.getInt("Capacity");
   }
}
