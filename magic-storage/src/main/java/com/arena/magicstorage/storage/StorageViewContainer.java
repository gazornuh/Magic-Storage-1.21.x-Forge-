package com.arena.magicstorage.storage;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import java.util.Locale;
import javax.annotation.Nullable;
import net.minecraft.core.NonNullList;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.Container;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;

public class StorageViewContainer implements Container {
   private final int columns;
   private final int rows;
   private final int size;
   private final boolean clientSide;
   private final NonNullList<ItemStack> display;
   @Nullable
   private final NetworkStorage storage;
   @Nullable
   private final Player player;
   private String query = "";
   private SortMode sort = SortMode.NAME;
   private ItemCategory category = ItemCategory.ALL;
   private boolean merged;
   private int page;
   private int totalPages = 1;
   private int matchedStacks;
   private int capacity;

   public StorageViewContainer(int var1, @Nullable NetworkStorage var2, @Nullable Player var3) {
      this.columns = 9;
      this.rows = var1;
      this.size = var1 * this.columns;
      this.display = NonNullList.withSize(this.size, ItemStack.EMPTY);
      this.storage = var2;
      this.player = var3;
      this.clientSide = var2 == null;
      this.capacity = var2 == null ? 0 : var2.getCapacity();
   }

   public String getQuery() {
      return this.query;
   }

   public SortMode getSort() {
      return this.sort;
   }

   public ItemCategory getCategory() {
      return this.category;
   }

   public void setCategory(ItemCategory var1) {
      this.category = var1 == null ? ItemCategory.ALL : var1;
   }

   public int getPage() {
      return this.page;
   }

   public int getTotalPages() {
      return this.totalPages;
   }

   public int getMatchedStacks() {
      return this.matchedStacks;
   }

   public int getCapacity() {
      return this.capacity;
   }

   public int getRows() {
      return this.rows;
   }

   public int getUsedSlots() {
      return this.storage == null ? 0 : this.storage.getUsedSlots();
   }

   public int getTotalItems() {
      return this.storage == null ? 0 : this.storage.getTotalItemCount();
   }

   public void setQuery(String var1) {
      this.query = var1 == null ? "" : var1;
   }

   public void setSort(SortMode var1) {
      this.sort = var1 == null ? SortMode.NAME : var1;
   }

   public boolean isMerged() {
      return this.merged;
   }

   public void setMerged(boolean var1) {
      this.merged = var1;
   }

   public void setPage(int var1) {
      this.page = var1;
   }

   public void refresh() {
      if (this.storage != null) {
         List<ItemStack> var1 = new ArrayList<>();
         String var2 = this.query.trim().toLowerCase(Locale.ROOT);

         for (ItemStack var4 : this.storage.getStacks()) {
            if (!var4.isEmpty() && this.category.test(var4) && matches(var4, var2)) {
               var1.add(var4);
            }
         }

         if (this.merged) {
            var1 = mergeByType(var1);
         }

         var1.sort(this.comparator());
         this.matchedStacks = var1.size();
         this.capacity = this.storage.getCapacity();
         this.totalPages = Math.max(1, (var1.size() + this.size - 1) / this.size);
         if (this.page >= this.totalPages) {
            this.page = this.totalPages - 1;
         }

         if (this.page < 0) {
            this.page = 0;
         }

         int var6 = this.page * this.size;

         for (int var7 = 0; var7 < this.size; var7++) {
            int var5 = var6 + var7;
            this.display.set(var7, var5 < var1.size() ? var1.get(var5).copy() : ItemStack.EMPTY);
         }
      }
   }

   private static List<ItemStack> mergeByType(List<ItemStack> var0) {
      List<ItemStack> var1 = new ArrayList<>(var0);
      var1.sort(Comparator.comparing(s -> BuiltInRegistries.ITEM.getKey(s.getItem()).toString()));
      List<ItemStack> var2 = new ArrayList<>();

      for (ItemStack var4 : var1) {
         if (!var2.isEmpty()) {
            int var5 = var2.size() - 1;
            ItemStack var6 = var2.get(var5);
            if (ItemStack.isSameItemSameComponents(var6, var4)) {
               var2.set(var5, var6.copyWithCount(var6.getCount() + var4.getCount()));
               continue;
            }
         }

         var2.add(var4.copy());
      }

      return var2;
   }

   private Comparator<ItemStack> comparator() {
      Comparator<ItemStack> var1 = Comparator.comparing(s -> s.getHoverName().getString().toLowerCase(Locale.ROOT));

      return switch (this.sort) {
         case NAME -> var1;
         case COUNT -> Comparator.comparingInt(ItemStack::getCount).reversed().thenComparing(var1);
         case MOD -> Comparator.<ItemStack, String>comparing(var0 -> BuiltInRegistries.ITEM.getKey(var0.getItem()).getNamespace()).thenComparing(var1);
      };
   }

   public static boolean matches(ItemStack var0, String var1) {
      if (var1.isEmpty()) {
         return true;
      } else {
         ResourceLocation var2 = BuiltInRegistries.ITEM.getKey(var0.getItem());
         String var3 = var0.getHoverName().getString().toLowerCase(Locale.ROOT);
         String var4 = var2.toString().toLowerCase(Locale.ROOT);

         for (String var8 : var1.split("\\s+")) {
            if (!var8.isEmpty()) {
               boolean var9;
               if (var8.startsWith("@")) {
                  var9 = var2.getNamespace().contains(var8.substring(1));
               } else if (var8.startsWith("#")) {
                  String var10 = var8.substring(1);
                  var9 = var0.getTags().anyMatch(var1x -> var1x.location().toString().contains(var10));
               } else {
                  var9 = var3.contains(var8) || var4.contains(var8);
               }

               if (!var9) {
                  return false;
               }
            }
         }

         return true;
      }
   }

   public ItemStack extractStack(int var1, int var2) {
      ItemStack var3 = this.getItem(var1);
      if (var3.isEmpty() || var2 <= 0) {
         return ItemStack.EMPTY;
      } else if (this.storage == null) {
         int var6 = Math.min(var2, var3.getCount());
         ItemStack var7 = var3.copyWithCount(var6);
         var3.shrink(var6);
         if (var3.isEmpty()) {
            this.display.set(var1, ItemStack.EMPTY);
         }

         return var7;
      } else {
         ItemStack var4 = this.storage.extract(var3, var2);
         int var5 = var3.getCount() - var4.getCount();
         this.display.set(var1, var5 > 0 ? var3.copyWithCount(var5) : ItemStack.EMPTY);
         return var4;
      }
   }

   public ItemStack extractFromStorage(ItemStack var1, int var2) {
      return this.storage != null && !var1.isEmpty() && var2 > 0 ? this.storage.extract(var1, var2) : ItemStack.EMPTY;
   }

   public ItemStack insertIntoNetwork(ItemStack var1) {
      return this.storage != null && !var1.isEmpty() ? this.storage.insert(var1, false) : var1;
   }

   public int getContainerSize() {
      return this.size;
   }

   public boolean isEmpty() {
      for (ItemStack var2 : this.display) {
         if (!var2.isEmpty()) {
            return false;
         }
      }

      return true;
   }

   public ItemStack getItem(int var1) {
      return var1 >= 0 && var1 < this.size ? (ItemStack)this.display.get(var1) : ItemStack.EMPTY;
   }

   public ItemStack removeItem(int var1, int var2) {
      if (this.merged) {
         var2 = Math.min(var2, Math.max(1, this.getItem(var1).getMaxStackSize()));
      }

      return this.extractStack(var1, var2);
   }

   public ItemStack removeItemNoUpdate(int var1) {
      ItemStack var2 = this.getItem(var1);
      return var2.isEmpty() ? ItemStack.EMPTY : this.extractStack(var1, var2.getCount());
   }

   public void setItem(int var1, ItemStack var2) {
      if (var1 >= 0 && var1 < this.size) {
         if (this.storage == null) {
            this.display.set(var1, var2.copy());
         } else if (var2.isEmpty()) {
            this.extractStack(var1, this.getItem(var1).getCount());
         } else {
            ItemStack var3 = this.insertIntoNetwork(var2.copy());
            if (!var3.isEmpty() && this.player != null) {
               this.player.drop(var3, false);
            }

            this.refresh();
         }
      }
   }

   public void setChanged() {
   }

   public boolean stillValid(Player var1) {
      return true;
   }

   public void clearContent() {
   }

   public boolean isClientSide() {
      return this.clientSide;
   }
}
