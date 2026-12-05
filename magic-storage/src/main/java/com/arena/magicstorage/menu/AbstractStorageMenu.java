package com.arena.magicstorage.menu;

import com.arena.magicstorage.Config;
import com.arena.magicstorage.MagicStorage;
import com.arena.magicstorage.blockentity.SmeltingAccessBlockEntity;
import com.arena.magicstorage.blockentity.StorageHeartBlockEntity;
import com.arena.magicstorage.network.StorageActionPayload;
import com.arena.magicstorage.storage.ItemCategory;
import com.arena.magicstorage.storage.SortMode;
import com.arena.magicstorage.storage.StorageViewContainer;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import net.minecraft.core.BlockPos;
import net.minecraft.core.NonNullList;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.world.Container;
import net.minecraft.world.SimpleContainer;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.AbstractContainerMenu;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.ResultContainer;
import net.minecraft.world.inventory.SimpleContainerData;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.inventory.TransientCraftingContainer;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.CraftingInput;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.item.crafting.ShapedRecipe;
import net.minecraft.world.item.crafting.SingleRecipeInput;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.AbstractFurnaceBlockEntity;
import net.minecraft.world.phys.Vec3;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractStorageMenu extends AbstractContainerMenu {
   public static final int COLUMNS = 9;
   public static final int MODE_STORAGE = 0;
   public static final int MODE_CRAFT = 1;
   public static final int MODE_SMELT = 2;
   public static final int FEATURE_CRAFTING = 1;
   public static final int FEATURE_SMELTING = 2;
   public static final int DATA_COUNT = 22;
   public static final int D_PAGE = 0;
   public static final int D_PAGES = 1;
   public static final int D_MATCHED = 2;
   public static final int D_CAPACITY = 3;
   public static final int D_USED = 4;
   public static final int D_ITEMS = 5;
   public static final int D_BURN = 6;
   public static final int D_BURN_MAX = 7;
   public static final int D_COOK = 8;
   public static final int D_COOK_MAX = 9;
   public static final int D_MODE = 10;
   public static final int D_MERGED = 11;
   public static final int D_FEATURES = 12;
   public static final int D_LANE_1 = 13;
   public static final int D_LANE_2 = 14;
   public static final int D_LANE_3 = 15;
   public static final int D_LANES = 16;
   public static final int D_SPEED = 17;
   public static final int D_TYPES = 18;
   public static final int MAX_LANES = 4;
   public static final int MAX_TYPES = 4;
   // A roomier vertical rhythm: every row gets its own breathing space instead of the tight
   // 12/16 px stack the first versions used.
   public static final int WIDTH = 176;
   public static final int TITLE_Y = 7;
   public static final int SETTINGS_Y = 5;
   public static final int TAB_ROW_Y = 21;
   public static final int SEARCH_Y = 39;
   public static final int SEARCH_X = 8;
   public static final int SEARCH_WIDTH = 94;
   public static final int SEARCH_HEIGHT = 12;
   public static final int SORT_X = 108;
   public static final int SORT_WIDTH = 32;
   public static final int PAGE_PREV_X = 146;
   public static final int PAGE_NEXT_X = 160;
   public static final int NAV_WIDTH = 12;
   public static final int CATEGORY_TOP = 55;
   public static final int CATEGORY_ROW_STEP = 14;
   public static final int CATEGORY_ROWS = 3;
   public static final int CATEGORY_HEIGHT = 12;
   public static final int CATEGORY_GAP = 3;
   public static final int CATEGORY_INSET = 8;
   public static final int BAR_Y = 98;
   public static final int VIEW_TOP = 102;
   public static final int DEPOSIT_X = 8;
   public static final int DEPOSIT_WIDTH = 56;
   public static final int MERGE_X = 68;
   public static final int MERGE_WIDTH = 26;
   public static final int CRAFT_LEFT = 8;
   public static final int CRAFT_TOP = 60;
   public static final int CRAFT_ARROW_X = 84;
   public static final int CRAFT_ARROW_WIDTH = 44;
   public static final int CRAFT_RESULT_X = 150;
   public static final int CRAFT_RESULT_Y = 78;
   public static final int SMELT_TYPES = 4;
   public static final int SMELT_INPUT_X = 8;
   public static final int SMELT_INPUT_Y = 62;
   public static final int SMELT_INPUT_STEP = 18;
   public static final int SMELT_BAR_Y = 82;
   public static final int SMELT_FUEL_X = 8;
   public static final int SMELT_FUEL_Y = 90;
   public static final int SMELT_RESULT_X = 150;
   public static final int SMELT_RESULT_Y = 64;
   public static final int SMELT_ARROW_X = 86;
   public static final int SMELT_ARROW_Y = 69;
   public static final int SMELT_ARROW_WIDTH = 56;
   public static final int SMELT_ARROW_HEIGHT = 8;
   public static final int BUTTON_HEIGHT = 12;
   protected final Inventory inventory;
   protected final int rows;
   protected final int serverFeatures;
   protected final StorageViewContainer view;
   protected final SimpleContainerData data = new SimpleContainerData(DATA_COUNT);
   protected final boolean clientSide;
   @Nullable
   protected final BlockPos accessPos;
   @Nullable
   protected final StorageHeartBlockEntity heart;
   protected final int viewSlots;
   protected final int craftStart;
   protected final int resultIndex;
   protected final int smeltStart;
   protected final int playerStart;
   private long favorites;
   /** Crafting ingredients come from the whole network unless the player switched to inventory only. */
   private boolean craftFromNetwork = true;
   @Nullable
   protected final TransientCraftingContainer craftContainer;
   @Nullable
   protected final ResultContainer resultContainer;
   @Nullable
   protected final Container smeltContainer;
   @Nullable
   protected final SmeltingAccessBlockEntity smelter;
   private int mode = 0;
   private int lastSyncedMode = -1;
   private int craftableTimer = 0;

   protected AbstractStorageMenu(
      MenuType<?> var1,
      int var2,
      Inventory var3,
      @Nullable BlockPos var4,
      @Nullable StorageHeartBlockEntity var5,
      int var6,
      int var7,
      @Nullable SmeltingAccessBlockEntity var8
   ) {
      super(var1, var2);
      this.inventory = var3;
      this.rows = var6;
      this.serverFeatures = var7;
      this.clientSide = var3.player.level().isClientSide();
      this.accessPos = var4;
      this.heart = var5;
      this.view = new StorageViewContainer(var6, var5 == null ? null : var5.getStorage(), var3.player);
      int var9 = 0;

      for (int var10 = 0; var10 < var6; var10++) {
         for (int var11 = 0; var11 < 9; var11++) {
            this.addSlot(new AbstractStorageMenu.ModeSlot(this, 0, this.view, var9++, 8 + 18 * var11, VIEW_TOP + 18 * var10));
         }
      }

      this.viewSlots = this.slots.size();
      this.craftStart = this.slots.size();
      this.craftContainer = new TransientCraftingContainer(this, 3, 3);
      this.resultContainer = new ResultContainer();

      for (int var12 = 0; var12 < 3; var12++) {
         for (int var13 = 0; var13 < 3; var13++) {
            this.addSlot(new AbstractStorageMenu.ModeSlot(this, 1, this.craftContainer, var13 + var12 * 3, CRAFT_LEFT + 18 * var13, CRAFT_TOP + 18 * var12));
         }
      }

      this.resultIndex = this.slots.size();
      this.addSlot(new AbstractStorageMenu.CraftingResultSlot(this, this.resultContainer, 0, CRAFT_RESULT_X, CRAFT_RESULT_Y));
      this.smeltStart = this.slots.size();
      this.smelter = var8;
      this.smeltContainer = (Container)(var8 != null ? var8 : new SimpleContainer(6));

      for (int var20 = 0; var20 < SMELT_TYPES; var20++) {
         this.addSlot(
            new AbstractStorageMenu.SmeltInputSlot(
               this, this.smeltContainer, var20, SMELT_INPUT_X + SMELT_INPUT_STEP * var20, SMELT_INPUT_Y, var20
            )
         );
      }

      this.addSlot(new AbstractStorageMenu.FuelSlot(this, this.smeltContainer, SmeltingAccessBlockEntity.SLOT_FUEL, SMELT_FUEL_X, SMELT_FUEL_Y));
      this.addSlot(
         new AbstractStorageMenu.OutputSlot(this, this.smeltContainer, SmeltingAccessBlockEntity.SLOT_RESULT, SMELT_RESULT_X, SMELT_RESULT_Y)
      );
      this.playerStart = this.slots.size();
      this.addPlayerSlots(this.getPlayerTop());
      this.data.set(1, 1);
      this.data.set(10, 0);
      this.addDataSlots(this.data);
   }

   public int getFeatures() {
      return this.clientSide ? this.data.get(12) : this.serverFeatures;
   }

   public final boolean has(int var1) {
      return (this.getFeatures() & var1) != 0;
   }

   public boolean supportsMode(int var1) {
      return switch (var1) {
         case 1 -> this.has(1);
         case 2 -> this.has(2);
         default -> true;
      };
   }

   public int getRows() {
      return this.rows;
   }

   public StorageViewContainer getView() {
      return this.view;
   }

   public int getPlayerSlotStart() {
      return this.playerStart;
   }

   public boolean isCraftFromNetwork() {
      return this.craftFromNetwork;
   }

   public void setCraftFromNetwork(boolean var1) {
      this.craftFromNetwork = var1;
   }

   public void setFavorites(long var1) {
      this.favorites = var1;
   }

   public long getFavorites() {
      return this.favorites;
   }

   public ItemCategory getCategory() {
      return this.view.getCategory();
   }

   public boolean isFavoriteSlot(int var1) {
      return var1 >= 0 && var1 < 36 && (this.favorites & 1L << var1) != 0L;
   }

   public int getDepositRowY() {
      return VIEW_TOP + 18 * this.rows + 6;
   }

   public int getPlayerTop() {
      return this.getDepositRowY() + 28;
   }

   public int getImageHeight() {
      return this.getPlayerTop() + 82;
   }

   protected abstract Block getAccessBlock();

   public int getMode() {
      if (this.clientSide) {
         int var1 = this.data.get(10);
         if (var1 != this.lastSyncedMode) {
            this.lastSyncedMode = var1;
            this.mode = var1;
         }
      }

      return this.mode;
   }

   public void setMode(int var1) {
      int var2 = Math.max(0, Math.min(2, var1));
      if (!this.supportsMode(var2)) {
         var2 = 0;
      }

      this.mode = var2;
      if (!this.clientSide) {
         this.data.set(10, var2);
      } else {
         this.lastSyncedMode = this.data.get(10);
      }
   }

   public boolean isGroupActive(int var1) {
      return var1 < 0 || var1 == this.mode;
   }

   public boolean isSlotActive(int var1) {
      return var1 >= 0 && var1 < this.slots.size() ? ((Slot)this.slots.get(var1)).isActive() : false;
   }

   public int getPage() {
      return this.data.get(0);
   }

   public int getTotalPages() {
      return Math.max(1, this.data.get(1));
   }

   public int getMatchedStacks() {
      return this.data.get(2);
   }

   public int getCapacity() {
      return this.data.get(3);
   }

   public int getUsedSlots() {
      return this.data.get(4);
   }

   public int getTotalItems() {
      return this.data.get(5);
   }

   public int getBurnTime() {
      return this.data.get(6);
   }

   public int getBurnDuration() {
      return Math.max(1, this.data.get(7));
   }

   public int getCookTime() {
      return this.data.get(8);
   }

   public int getCookTimeTotal() {
      return Math.max(1, this.data.get(9));
   }

   public boolean isMerged() {
      return this.data.get(11) != 0;
   }

   /** How many items the smelting access melts at the same time (Multi Furnace upgrade). */
   public int getLanes() {
      return Math.max(1, Math.min(MAX_LANES, this.data.get(16)));
   }

   /** 100 = vanilla speed, 150 = half again as fast (Smelting Speed upgrade). */
   public int getSpeedPercent() {
      int var1 = this.data.get(17);
      return var1 <= 0 ? 100 : var1;
   }

   /** How many different item types the smelting access can melt at the same time. */
   public int getSmeltTypes() {
      if (this.smelter != null) {
         return this.smelter.getTypes();
      } else {
         return this.clientSide ? Math.max(1, Math.min(MAX_TYPES, this.data.get(18))) : 1;
      }
   }

   /** Progress of a single smelting input, 0..1. */
   public float getCookProgress(int var1) {
      int var2 = this.getCookTimeTotal();
      int var3 = this.data.get(cookSlot(var1));
      return var2 <= 0 ? 0.0F : Math.min(1.0F, (float)var3 / (float)var2);
   }

   private static int cookSlot(int var0) {
      return switch (Math.max(0, Math.min(3, var0))) {
         case 1 -> D_LANE_1;
         case 2 -> D_LANE_2;
         case 3 -> D_LANE_3;
         default -> D_COOK;
      };
   }

   public float getFillRatio() {
      int var1 = this.getCapacity();
      return var1 <= 0 ? 0.0F : Math.min(1.0F, (float)this.getUsedSlots() / (float)var1);
   }

   protected void addPlayerSlots(int var1) {
      for (int var2 = 0; var2 < 3; var2++) {
         for (int var3 = 0; var3 < 9; var3++) {
            this.addSlot(new AbstractStorageMenu.ModeSlot(this, -1, this.inventory, var3 + var2 * 9 + 9, 8 + 18 * var3, var1 + 18 * var2));
         }
      }

      for (int var4 = 0; var4 < 9; var4++) {
         this.addSlot(new AbstractStorageMenu.ModeSlot(this, -1, this.inventory, var4, 8 + 18 * var4, var1 + 58));
      }
   }

   public void handleClientAction(StorageActionPayload var1) {
      if (!this.clientSide) {
         String var2 = var1.query() == null ? "" : var1.query();
         if (var2.length() > 64) {
            var2 = var2.substring(0, 64);
         }

         if (!var2.equals(this.view.getQuery())) {
            this.view.setQuery(var2);
            this.view.setPage(0);
         }

         this.view.setSort(SortMode.byIndex(var1.sort()));
         if (this.view.getCategory().ordinal() != var1.category()) {
            this.view.setCategory(ItemCategory.byIndex(var1.category()));
            this.view.setPage(0);
         }
         if (this.view.isMerged() != var1.merged()) {
            this.view.setMerged(var1.merged());
            this.view.setPage(0);
         }

         this.view.setPage(Math.max(0, var1.page()));
         this.setMode(var1.mode());
         this.setFavorites(var1.favorites());
         this.setCraftFromNetwork(var1.craftFromNetwork());
         if (var1.action() == 1 && this.depositInventory() > 0) {
            Player var3 = this.inventory.player;
            var3.level().playSound(null, var3.blockPosition(), SoundEvents.ITEM_PICKUP, SoundSource.PLAYERS, 0.4F, 1.4F);
         }

         this.view.refresh();
      }
   }

   public int depositInventory() {
      int var1 = 0;

      for (int var2 = this.playerStart; var2 < this.slots.size(); var2++) {
         Slot var3 = (Slot)this.slots.get(var2);
         if (var3.hasItem() && var3.mayPickup(this.inventory.player) && !this.isFavoriteSlot(var3.getContainerSlot())) {
            ItemStack var4 = var3.getItem();
            ItemStack var5 = this.view.insertIntoNetwork(var4.copy());
            int var6 = var4.getCount() - var5.getCount();
            if (var6 > 0) {
               var1 += var6;
               var3.set(var5.isEmpty() ? ItemStack.EMPTY : var5);
               var3.setChanged();
            }
         }
      }

      return var1;
   }

   protected ItemStack withdraw(int var1, Slot var2) {
      ItemStack var3 = var2.getItem();
      if (var3.isEmpty()) {
         return ItemStack.EMPTY;
      } else {
         ItemStack var4 = this.view.extractStack(var1, var3.getCount());
         if (var4.isEmpty()) {
            return ItemStack.EMPTY;
         } else {
            ItemStack var5 = var4.copy();
            if (!this.moveItemStackTo(var5, this.playerStart, this.slots.size(), true)) {
               this.view.insertIntoNetwork(var4);
               return ItemStack.EMPTY;
            } else {
               if (!var5.isEmpty()) {
                  ItemStack var6 = this.view.insertIntoNetwork(var5);
                  if (!var6.isEmpty()) {
                     this.inventory.player.drop(var6, false);
                  }
               }

               return var4;
            }
         }
      }
   }

   protected ItemStack depositSlot(Slot var1) {
      ItemStack var2 = var1.getItem();
      if (var2.isEmpty()) {
         return ItemStack.EMPTY;
      } else {
         ItemStack var3 = var2.copy();
         ItemStack var4 = this.view.insertIntoNetwork(var2.copy());
         if (var4.getCount() == var2.getCount()) {
            return ItemStack.EMPTY;
         } else {
            var1.set(var4.isEmpty() ? ItemStack.EMPTY : var4);
            var1.setChanged();
            return var3;
         }
      }
   }

   protected ItemStack moveToPlayer(Slot var1) {
      if (!var1.hasItem()) {
         return ItemStack.EMPTY;
      } else {
         ItemStack var2 = var1.getItem().copy();
         if (this.moveItemStackTo(var1.getItem(), this.playerStart, this.slots.size(), true)) {
            var1.setChanged();
            return var2;
         } else {
            return ItemStack.EMPTY;
         }
      }
   }

   /** tick of the last "place one" click per slot, used to drop duplicated clicks */
   private final java.util.HashMap<Integer, Long> lastPlaceTick = new java.util.HashMap<>();
   private int receivedPlaces;
   private int duplicatePlaces;

   public int getReceivedPlaces() {
      return this.clientSide ? this.data.get(20) : this.receivedPlaces;
   }

   public int getDuplicatePlaces() {
      return this.clientSide ? this.data.get(21) : this.duplicatePlaces;
   }

   /** Slots whose content the terminal fills itself (grid, smelter, fuel), not the player pocket. */
   public boolean isOwnSlot(int var1) {
      return var1 >= this.craftStart && var1 < this.playerStart && var1 != this.resultIndex;
   }

   /**
    * Puts the carried stack into one of the terminal's own slots. Everything here is done on the
    * server from a single packet: no vanilla click is involved, so no other mod can add a second
    * item to the same square.
    */
   public void placeInto(int var1, boolean var2, Player var3) {
      if (this.clientSide || var1 < 0 || var1 >= this.slots.size() || !this.isSlotActive(var1)) {
         return;
      }

      Slot var4 = this.slots.get(var1);
      ItemStack var5 = this.getCarried();
      if (var5.isEmpty() || !var4.mayPlace(var5)) {
         return;
      }

      ItemStack var6 = var4.getItem();
      int var7 = var2 ? 1 : var5.getCount();
      if (var6.isEmpty()) {
         ItemStack var8 = var5.copyWithCount(Math.min(var7, var5.getCount()));
         ItemStack var9 = var4.safeInsert(var8);
         int var10 = var8.getCount() - var9.getCount();
         if (var10 > 0) {
            var5.shrink(var10);
            this.setCarried(var5);
            this.broadcastChanges();
         }
      } else if (ItemStack.isSameItemSameComponents(var6, var5)) {
         int var11 = Math.min(var7, Math.max(0, var4.getMaxStackSize(var6) - var6.getCount()));
         if (var11 > 0) {
            var6.grow(var11);
            var5.shrink(var11);
            var4.setChanged();
            this.setCarried(var5);
            this.broadcastChanges();
         }
      } else if (!var2) {
         // whole stack on an occupied square: plain swap, like a vanilla left click
         ItemStack var12 = var5.copy();
         var4.set(var12);
         var4.setChanged();
         this.setCarried(var6);
         this.broadcastChanges();
      }
   }

   public void clicked(int var1, int var2, ClickType var3, Player var4) {
      if (var3 == ClickType.PICKUP && !this.getCarried().isEmpty() && this.isOwnSlot(var1)) {
         // the terminal fills its own slots through placeInto, external clicks are not welcome here
         return;
      }

      if (var3 == ClickType.PICKUP && var2 == 1) {
         // One right click may only add a single item to a slot once per tick. Two of them for the
         // same slot in the same tick are physically impossible for a player, so the second one is
         // a duplicate from another mouse handler - dropping it keeps "one item per square" true.
         long var5 = var4.level().getGameTime();
         Long var7 = this.lastPlaceTick.get(var1);
         this.receivedPlaces++;
         if (var7 != null && var7 == var5) {
            this.duplicatePlaces++;
            MagicStorage.LOGGER.debug("[magicstorage] duplicate place ignored on slot {}", var1);
            return;
         }

         this.lastPlaceTick.put(var1, var5);
         if (this.lastPlaceTick.size() > 128) {
            this.lastPlaceTick.clear();
            this.lastPlaceTick.put(var1, var5);
         }
      }

      if (var1 < 0 || this.isSlotActive(var1)) {
         super.clicked(var1, var2, var3, var4);
      }
   }

   /** Left button drag: share the stack on the cursor between the given slots, exactly once each. */
   public void splitInto(List<Integer> var1, Player var2) {
      if (this.clientSide || var1 == null || var1.isEmpty()) {
         return;
      }

      int var3 = var1.size();
      int var4 = 0;

      for (int var6 : var1) {
         if (var6 >= 0 && var6 < this.slots.size() && this.isSlotActive(var6)) {
            var4++;
         }
      }

      if (var4 == 0) {
         return;
      }

      int var7 = this.getCarried().getCount() / var4;
      int var8 = this.getCarried().getCount() % var4;
      int var9 = 0;

      for (int var10 : var1) {
         if (var10 < 0 || var10 >= this.slots.size() || !this.isSlotActive(var10)) {
            continue;
         }

         ItemStack var11 = this.getCarried();
         if (var11.isEmpty()) {
            return;
         }

         int var12 = var7 + (var9 < var8 ? 1 : 0);
         var9++;
         if (var12 <= 0) {
            continue;
         }

         Slot var13 = this.slots.get(var10);
         ItemStack var14 = var11.copyWithCount(Math.min(var12, var11.getCount()));
         ItemStack var15 = var13.safeInsert(var14);
         int var16 = var14.getCount() - var15.getCount();
         if (var16 > 0) {
            var11.shrink(var16);
            this.setCarried(var11);
            this.lastPlaceTick.put(var10, var2.level().getGameTime());
         }
      }
   }

   public ItemStack quickMoveStack(Player var1, int var2) {
      if (var2 >= 0 && var2 < this.slots.size() && this.isSlotActive(var2)) {
         Slot var3 = (Slot)this.slots.get(var2);
         if (var2 < this.viewSlots) {
            return this.withdraw(var2, var3);
         } else if (var2 == this.resultIndex) {
            return this.craftMax();
         } else if (var2 >= this.craftStart && var2 < this.resultIndex) {
            this.refillResult();
            return this.moveToPlayer(var3);
         } else if (var2 >= this.smeltStart && var2 < this.smeltStart + SmeltingAccessBlockEntity.SLOT_COUNT) {
            return this.moveToPlayer(var3);
         } else if (var2 >= this.playerStart) {
            if (this.mode == 2) {
               ItemStack var4 = var3.getItem().copy();
               if (this.trySmeltInsert(var1, var3)) {
                  return var4;
               }
            }

            return this.depositSlot(var3);
         } else {
            return ItemStack.EMPTY;
         }
      } else {
         return ItemStack.EMPTY;
      }
   }

   private boolean trySmeltInsert(Player var1, Slot var2) {
      ItemStack var3 = var2.getItem();
      if (var3.isEmpty()) {
         return false;
      } else {
         if (this.isSmeltable(var1, var3)) {
            for (int var6 = 0; var6 < this.getSmeltTypes(); var6++) {
               Slot var7 = (Slot)this.slots.get(this.smeltStart + var6);
               if (var7.isActive() && insertInto(var7, var3)) {
                  var2.setChanged();
                  return true;
               }
            }
         }

         {
            Slot var5 = (Slot)this.slots.get(this.smeltStart + SmeltingAccessBlockEntity.SLOT_FUEL);
            if (AbstractFurnaceBlockEntity.isFuel(var3) && !var5.hasItem()) {
               var5.set(var3.copyWithCount(1));
               var3.shrink(1);
               var2.set(var3.isEmpty() ? ItemStack.EMPTY : var3);
               var2.setChanged();
               return true;
            } else {
               return false;
            }
         }
      }
   }

   private static boolean insertInto(Slot var0, ItemStack var1) {
      if (!var0.mayPlace(var1)) {
         return false;
      } else {
         ItemStack var2 = var0.getItem();
         int var3 = var2.isEmpty() ? Math.min(var1.getMaxStackSize(), var0.getMaxStackSize()) : Math.min(var2.getMaxStackSize(), var0.getMaxStackSize());
         int var4 = var3 - var2.getCount();
         if (var4 > 0 && (var2.isEmpty() || ItemStack.isSameItemSameComponents(var2, var1))) {
            int var5 = Math.min(var4, var1.getCount());
            if (var2.isEmpty()) {
               var0.set(var1.copyWithCount(var5));
            } else {
               var2.grow(var5);
               var0.setChanged();
            }

            var1.shrink(var5);
            return true;
         } else {
            return false;
         }
      }
   }

   private boolean isSmeltable(Player var1, ItemStack var2) {
      return var2.isEmpty() ? false : var1.level().getRecipeManager().getRecipeFor(RecipeType.SMELTING, new SingleRecipeInput(var2), var1.level()).isPresent();
   }

   public void slotsChanged(Container var1) {
      super.slotsChanged(var1);
      if (this.craftContainer != null && var1 == this.craftContainer) {
         this.refillResult();
      }
   }

   public void refillResult() {
      if (!this.clientSide && this.craftContainer != null && this.resultContainer != null) {
         Level var1 = this.inventory.player.level();
         CraftingInput var2 = this.craftContainer.asCraftInput();
         ItemStack var3 = ItemStack.EMPTY;
         Optional var4 = var1.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, var2, var1);
         if (var4.isPresent() && !((CraftingRecipe)((RecipeHolder)var4.get()).value()).isSpecial()) {
            ItemStack var5 = ((CraftingRecipe)((RecipeHolder)var4.get()).value()).assemble(var2, var1.registryAccess());
            if (!var5.isEmpty()) {
               var3 = var5.copy();
            }
         }

         this.resultContainer.setItem(0, var3);
      }
   }

   public void handleCraftTaken() {
      if (!this.clientSide && this.craftContainer != null) {
         ItemStack[] var1 = new ItemStack[9];

         for (int var2 = 0; var2 < 9; var2++) {
            var1[var2] = this.craftContainer.getItem(var2).copy();
         }

         for (int var7 = 0; var7 < 9; var7++) {
            ItemStack var3 = this.craftContainer.getItem(var7);
            if (!var3.isEmpty()) {
               var3.shrink(1);
               this.craftContainer.setItem(var7, var3.isEmpty() ? ItemStack.EMPTY : var3);
            }
         }

         for (int var8 = 0; this.craftFromNetwork && var8 < 9; var8++) {
            ItemStack var9 = var1[var8];
            if (!var9.isEmpty()) {
               int var4 = var9.getCount() - this.craftContainer.getItem(var8).getCount();
               if (var4 > 0) {
                  ItemStack var5 = this.view.extractFromStorage(var9, var4);
                  if (!var5.isEmpty()) {
                     ItemStack var6 = this.craftContainer.getItem(var8);
                     this.craftContainer.setItem(var8, var6.isEmpty() ? var5 : var6.copyWithCount(var6.getCount() + var5.getCount()));
                  }
               }
            }
         }

         this.refillResult();
      }
   }

   private ItemStack craftOnce() {
      if (this.resultContainer == null) {
         return ItemStack.EMPTY;
      } else {
         ItemStack var1 = this.resultContainer.getItem(0);
         if (var1.isEmpty()) {
            return ItemStack.EMPTY;
         } else {
            ItemStack var2 = var1.copy();
            this.resultContainer.setItem(0, ItemStack.EMPTY);
            this.handleCraftTaken();
            ItemStack var3 = var2.copy();
            this.moveItemStackTo(var3, this.playerStart, this.slots.size(), true);
            if (!var3.isEmpty()) {
               ItemStack var4 = this.view.insertIntoNetwork(var3);
               if (!var4.isEmpty()) {
                  this.inventory.player.drop(var4, false);
               }
            }

            return var2;
         }
      }
   }

   /**
    * Shift click on the result slot: keep crafting while the recipe still fits in the grid and
    * the produced stack stays the same.
    */
   public ItemStack craftMax() {
      ItemStack var1 = ItemStack.EMPTY;

      for (int var2 = 0; var2 < 64; var2++) {
         ItemStack var3 = this.resultContainer == null ? ItemStack.EMPTY : this.resultContainer.getItem(0);
         if (var3.isEmpty()) {
            break;
         }

         if (!var1.isEmpty() && !ItemStack.isSameItemSameComponents(var1, var3)) {
            break;
         }

         ItemStack var4 = this.craftOnce();
         if (var4.isEmpty()) {
            break;
         }

         if (var1.isEmpty()) {
            var1 = var4;
         }
      }

      return var1;
   }

   /** Slots of the 3x3 crafting grid, in recipe index order (used by the JEI transfer overlay). */
   public List<Slot> getCraftGridSlots() {
      return this.resultIndex > this.craftStart ? this.slots.subList(this.craftStart, this.resultIndex) : List.of();
   }

   public int getViewSlotCount() {
      return this.viewSlots;
   }

   public int getCraftStart() {
      return this.craftStart;
   }

   public int getResultIndex() {
      return this.resultIndex;
   }

   /**
    * Pulls one of every ingredient of the given recipe straight out of the network into the 3x3
    * grid. Whatever was already placed is returned to the network first.
    */
   public void fillCraftGridFromNetwork(ResourceLocation var1, ItemStack var2, Player var3) {
      if (this.clientSide || this.craftContainer == null || this.heart == null) {
         return;
      }

      // the recipe id usually resolves, but recipe viewers can hand out synthetic ids, so the
      // result of the recipe is sent along as a second way to find it
      CraftingRecipe var4 = null;
      RecipeHolder var5 = var3.level().getRecipeManager().byKey(var1).orElse(null);
      if (var5 != null && var5.value() instanceof CraftingRecipe var6) {
         var4 = var6;
      }

      if (var4 == null && !var2.isEmpty()) {
         var4 = this.findRecipeForResult(var2, var3);
      }

      if (var4 == null) {
         MagicStorage.LOGGER.warn("[magicstorage] recipe not found: {} (result {})", var1, var2);
         var3.displayClientMessage(Component.translatable("message.magicstorage.craft_recipe_unknown", var1.toString()), true);
         return;
      }

      this.fillCraftGridWith(var4, var3);
   }

   /** Fallback lookup for recipe viewers that do not use vanilla recipe ids. */
   private CraftingRecipe findRecipeForResult(ItemStack var1, Player var2) {
      CraftingRecipe var3 = null;

      for (RecipeHolder var5 : var2.level().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
         if (var5.value() instanceof CraftingRecipe var6 && !var6.isSpecial()) {
            ItemStack var7 = var6.getResultItem(var2.level().registryAccess());
            if (!var7.isEmpty() && ItemStack.isSameItemSameComponents(var7, var1)) {
               // prefer a recipe the network can actually pay for
               if (this.hasIngredients(var6)) {
                  return var6;
               }

               if (var3 == null) {
                  var3 = var6;
               }
            }
         }
      }

      return var3;
   }

   /**
    * Ctrl + click on a network item: fills the grid with the first recipe for it that the network
    * can pay for, cycling through the alternatives on every new click.
    */
   public void fillCraftGridForItem(ItemStack var1, int var2, Player var3) {
      if (this.clientSide || this.craftContainer == null || this.heart == null || var1.isEmpty()) {
         return;
      }

      List var4 = new ArrayList();
      List var5 = new ArrayList();

      for (RecipeHolder var7 : var3.level().getRecipeManager().getAllRecipesFor(RecipeType.CRAFTING)) {
         if (var7.value() instanceof CraftingRecipe var8 && !var8.isSpecial()) {
            ItemStack var9 = var8.getResultItem(var3.level().registryAccess());
            if (!var9.isEmpty() && ItemStack.isSameItemSameComponents(var9, var1)) {
               if (this.hasIngredients(var8)) {
                  var4.add(var8);
               } else {
                  var5.add(var8);
               }
            }
         }
      }

      int var10 = var4.size() + var5.size();
      if (var10 == 0) {
         var3.displayClientMessage(Component.translatable("message.magicstorage.craft_no_recipe"), true);
         return;
      }

      int var11 = Math.floorMod(var2, var10);
      CraftingRecipe var12 = (CraftingRecipe)(var11 < var4.size() ? var4.get(var11) : var5.get(var11 - var4.size()));
      this.fillCraftGridWith(var12, var3);
      Component var13 = var12.getResultItem(var3.level().registryAccess()).getHoverName();
      var3.displayClientMessage(Component.translatable("message.magicstorage.craft_recipe", var13, var11 + 1, var10), true);
   }

   private boolean hasIngredients(CraftingRecipe var1) {
      NonNullList var2 = var1.getIngredients();

      for (int var3 = 0; var3 < var2.size(); var3++) {
         Ingredient var4 = (Ingredient)var2.get(var3);
         if (!var4.isEmpty() && countInNetwork(var4) <= 0) {
            return false;
         }
      }

      return true;
   }

   private void fillCraftGridWith(CraftingRecipe var1, Player var2) {
      for (int var3 = 0; var3 < 9; var3++) {
         ItemStack var4 = this.craftContainer.getItem(var3);
         if (!var4.isEmpty()) {
            ItemStack var5 = this.view.insertIntoNetwork(var4);
            this.craftContainer.setItem(var3, var5);
         }
      }

      NonNullList var6 = var1.getIngredients();
      // ingredients are stored row major with the *recipe's* width, which is often smaller than
      // the 3x3 grid: a two wide pattern must keep its own columns instead of being squeezed into
      // a three wide one, otherwise the shape lands shifted
      int var7 = var1 instanceof ShapedRecipe var30 ? var30.getWidth() : 3;
      if (var7 <= 0 || var7 > 3) {
         var7 = 3;
      }

      int var8 = 0;

      for (int var9 = 0; var9 < var6.size(); var9++) {
         Ingredient var10 = (Ingredient)var6.get(var9);
         int var11 = var9 % var7;
         int var12 = var9 / var7;
         if (var11 >= 3 || var12 >= 3) {
            break;
         }

         int var13 = var11 + var12 * 3;
         if (!var10.isEmpty()) {
            ItemStack var14 = this.takeIngredientFromNetwork(var10);
            if (!var14.isEmpty()) {
               this.craftContainer.setItem(var13, var14);
               var8++;
            }
         }
      }

      this.refillResult();
      if (var8 == 0) {
         var2.displayClientMessage(Component.translatable("message.magicstorage.craft_fill_failed"), true);
      }
   }

   private ItemStack takeIngredientFromNetwork(Ingredient var1) {
      ItemStack var2 = matchInNetwork(var1, this.heart == null ? List.of() : this.heart.getStorage().getStacks());
      return var2.isEmpty() ? ItemStack.EMPTY : this.view.extractFromStorage(var2.copyWithCount(1), 1);
   }

   /** First network stack that satisfies the ingredient; used when a recipe is pulled in from JEI. */
   public static ItemStack matchInNetwork(Ingredient var0, List<ItemStack> var1) {
      if (var0.isEmpty()) {
         return ItemStack.EMPTY;
      }

      for (ItemStack var3 : List.copyOf(var1)) {
         if (!var3.isEmpty() && var0.test(var3)) {
            return var3;
         }
      }

      return ItemStack.EMPTY;
   }

   /** How many times the current grid recipe can still be crafted with what the terminal can reach. */
   public int getCraftableCount() {
      return this.data.get(19);
   }

   private int computeCraftableCount() {
      if (this.craftContainer == null || this.heart == null) {
         return 0;
      }

      Level var1 = this.inventory.player.level();
      CraftingInput var2 = this.craftContainer.asCraftInput();
      Optional var3 = var1.getRecipeManager().getRecipeFor(RecipeType.CRAFTING, var2, var1);
      if (var3.isEmpty()) {
         return 0;
      }

      CraftingRecipe var4 = (CraftingRecipe)((RecipeHolder)var3.get()).value();
      if (var4.isSpecial()) {
         return 0;
      }

      NonNullList var5 = var4.getIngredients();
      int var6 = 999;

      for (int var7 = 0; var7 < 9; var7++) {
         ItemStack var8 = this.craftContainer.getItem(var7);
         if (!var8.isEmpty()) {
            int var9 = 0;
            Ingredient var10 = null;

            for (int var11 = 0; var11 < var5.size(); var11++) {
               Ingredient var12 = (Ingredient)var5.get(var11);
               if (!var12.isEmpty() && var12.test(var8)) {
                  var9++;
                  if (var10 == null) {
                     var10 = var12;
                  }
               }
            }

            if (var9 > 0 && var10 != null) {
               int var13 = var8.getCount() + (this.craftFromNetwork ? this.countInNetwork(var10) : 0);
               var6 = Math.min(var6, var13 / var9);
            }
         }
      }

      return var6 == 999 ? 0 : Math.min(var6, 999);
   }

   private int countInNetwork(Ingredient var1) {
      if (this.heart == null) {
         return 0;
      }

      int var2 = 0;

      for (ItemStack var4 : this.heart.getStorage().getStacks()) {
         if (!var4.isEmpty() && var1.test(var4)) {
            var2 += var4.getCount();
         }
      }

      return var2;
   }

   public void broadcastChanges() {
      if (!this.clientSide) {
         this.view.refresh();
         this.data.set(0, this.view.getPage());
         this.data.set(1, this.view.getTotalPages());
         this.data.set(2, this.view.getMatchedStacks());
         this.data.set(3, this.view.getCapacity());
         this.data.set(4, this.view.getUsedSlots());
         this.data.set(5, this.view.getTotalItems());
         this.data.set(11, this.view.isMerged() ? 1 : 0);
         if (this.mode == 1 && --this.craftableTimer <= 0) {
            this.craftableTimer = 10;
            this.data.set(19, this.computeCraftableCount());
         }
         this.data.set(12, this.serverFeatures);
         this.data.set(20, this.receivedPlaces);
         this.data.set(21, this.duplicatePlaces);
         if (this.smelter != null) {
            this.data.set(6, this.smelter.getBurnTime());
            this.data.set(7, this.smelter.getBurnDuration());
            this.data.set(8, this.smelter.getCookTime(0));
            this.data.set(9, this.smelter.getCookTimeTotal());
            this.data.set(13, this.smelter.getCookTime(1));
            this.data.set(14, this.smelter.getCookTime(2));
            this.data.set(15, this.smelter.getCookTime(3));
            this.data.set(16, this.smelter.getLanes());
            this.data.set(17, this.smelter.getSpeedPercent());
            this.data.set(18, this.smelter.getTypes());
         }
      } else if (this.data.get(10) != this.mode) {
         this.mode = this.data.get(10);
      }

      super.broadcastChanges();
   }

   public void removed(Player var1) {
      super.removed(var1);
      if (this.craftContainer != null) {
         this.clearContainer(var1, this.craftContainer);
      }
   }

   public boolean stillValid(Player var1) {
      if (this.clientSide) {
         return true;
      } else if (this.heart != null && !this.heart.isRemoved()) {
         if (this.heart.getLevel() != var1.level()) {
            return false;
         } else if (this.accessPos == null) {
            BlockPos var5 = this.heart.getBlockPos();
            if (!var1.level().isLoaded(var5)) {
               return false;
            } else if (!Config.remoteAccessAnywhere()) {
               double var3 = Config.accessRange();
               return var1.distanceToSqr(Vec3.atCenterOf(var5)) <= var3 * var3;
            } else {
               return true;
            }
         } else {
            double var2 = Config.accessRange();
            return var1.level().getBlockState(this.accessPos).is(this.getAccessBlock()) && var1.distanceToSqr(Vec3.atCenterOf(this.accessPos)) <= var2 * var2;
         }
      } else {
         return false;
      }
   }

   public static class CraftingResultSlot extends AbstractStorageMenu.ModeSlot {
      private final AbstractStorageMenu menu;

      public CraftingResultSlot(AbstractStorageMenu var1, Container var2, int var3, int var4, int var5) {
         super(var1, 1, var2, var3, var4, var5);
         this.menu = var1;
      }

      @Override
      public boolean mayPlace(ItemStack var1) {
         return false;
      }

      public void onTake(Player var1, ItemStack var2) {
         this.menu.handleCraftTaken();
         super.onTake(var1, var2);
      }
   }

   public static class FuelSlot extends AbstractStorageMenu.ModeSlot {
      public FuelSlot(AbstractStorageMenu var1, Container var2, int var3, int var4, int var5) {
         super(var1, 2, var2, var3, var4, var5);
      }

      @Override
      public boolean mayPlace(ItemStack var1) {
         return this.isActive() && AbstractFurnaceBlockEntity.isFuel(var1);
      }
   }

   public static class ModeSlot extends Slot {
      private final AbstractStorageMenu menu;
      private final int group;

      public ModeSlot(AbstractStorageMenu var1, int var2, Container var3, int var4, int var5, int var6) {
         super(var3, var4, var5, var6);
         this.menu = var1;
         this.group = var2;
      }

      public boolean isActive() {
         return this.menu.isGroupActive(this.group);
      }

      public boolean isHighlightable() {
         // the highlight is painted by the screen inside the scaled pass, otherwise it would
         // stay at the unscaled slot position while the window scales
         return false;
      }

      public boolean mayPlace(ItemStack var1) {
         return this.group != 0 && this.isActive() && super.mayPlace(var1);
      }
   }

   /** Input slot for one item type; hidden until the Multi Smelting upgrade unlocks it. */
   public static class SmeltInputSlot extends AbstractStorageMenu.ModeSlot {
      private final AbstractStorageMenu menu;
      private final int type;

      public SmeltInputSlot(AbstractStorageMenu var1, Container var2, int var3, int var4, int var5, int var6) {
         super(var1, 2, var2, var3, var4, var5);
         this.menu = var1;
         this.type = var6;
      }

      @Override
      public boolean isActive() {
         return super.isActive() && this.type < this.menu.getSmeltTypes();
      }
   }

   public static class OutputSlot extends AbstractStorageMenu.ModeSlot {
      public OutputSlot(AbstractStorageMenu var1, Container var2, int var3, int var4, int var5) {
         super(var1, 2, var2, var3, var4, var5);
      }

      @Override
      public boolean mayPlace(ItemStack var1) {
         return false;
      }
   }
}
