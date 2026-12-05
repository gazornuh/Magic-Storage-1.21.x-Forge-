package com.arena.magicstorage.client;

import com.arena.magicstorage.menu.AbstractStorageMenu;
import com.arena.magicstorage.network.CraftFillPayload;
import com.arena.magicstorage.network.CraftPlacePayload;
import com.arena.magicstorage.network.CraftSplitPayload;
import com.arena.magicstorage.network.CraftRecipePayload;
import com.arena.magicstorage.network.StorageActionPayload;
import com.arena.magicstorage.storage.ItemCategory;
import com.arena.magicstorage.storage.SortMode;
import com.arena.magicstorage.storage.StorageViewContainer;
import com.mojang.blaze3d.vertex.PoseStack;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.client.gui.components.EditBox;
import net.minecraft.client.gui.components.Renderable;
import net.minecraft.client.gui.components.events.GuiEventListener;
import net.minecraft.client.gui.narration.NarratableEntry;
import net.minecraft.client.gui.components.Tooltip;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.network.protocol.common.custom.CustomPacketPayload;
import net.minecraft.world.entity.player.Inventory;
import net.minecraft.world.inventory.ClickType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

public abstract class AbstractStorageScreen<T extends AbstractStorageMenu> extends AbstractContainerScreen<T> {
   protected final ClientSettings settings = ClientSettings.get();
   protected EditBox searchBox;
   protected ThemedButton sortButton;
   protected ThemedButton prevButton;
   protected ThemedButton nextButton;
   protected ThemedButton depositButton;
   protected ThemedButton mergeButton;
   protected ThemedButton settingsButton;
   private String craftCycleItem = "";
   private int craftCycle = 0;
   protected final List<ThemedButton> tabButtons = new ArrayList<>();
   protected final List<ThemedButton> categoryButtons = new ArrayList<>();
   protected String lastQuery = "";
   protected int sortIndex;
   protected int requestedPage;
   protected static final int CRAFT_SOURCE_X = AbstractStorageMenu.CRAFT_ARROW_X;
   protected static final int CRAFT_SOURCE_Y = AbstractStorageMenu.CRAFT_TOP + 40;
   protected static final int CRAFT_SOURCE_SIZE = 8;
   private static final int TAB_STEP = 55;
   private static final int TAB_WIDTH = 50;
   private static final int ACCENT = -2074806;
   protected float uiScale = 1.0F;
   private int builtFeatures = -1;
   // widgets are drawn by us inside the scaled pass, so they must not be in the vanilla
   // renderables list (Screen.render would draw them unscaled as well)
   private final List<Renderable> windowWidgets = new ArrayList<>();
   private boolean suppressContent;
   private boolean renderPass;
   /** last few click events, drawn on screen so a bug report shows exactly what the mod did */
   private final java.util.ArrayDeque<String> traceLog = new java.util.ArrayDeque<>();

   /** every click the mod sends goes through here: one trace line per packet */
   private void clickSlot(Slot var1, int var2, ClickType var3) {
      if (var1 == null) {
         return;
      }

      this.trace("C" + var2 + ">" + var1.index);
      if (this.dragButton >= 0) {
         this.gestureClicks++;
      }

      this.slotClicked(var1, var1.index, var2, var3);
   }

   /** True for slots that belong to the player's own inventory (vanilla clicking is fine there). */
   private boolean isVanillaSlot(Slot var1) {
      AbstractStorageMenu var2 = (AbstractStorageMenu)this.menu;
      return var1.index >= var2.getPlayerSlotStart() || var1.index < var2.getCraftStart() || var1.index == var2.getResultIndex();
   }

   /**
    * Places one item ({@code var2}) or the whole stack into a slot. Slots of the terminal are filled
    * by our own packet, so a second click from another mod cannot add anything to the same square.
    */
   private void placeInto(Slot var1, boolean var2) {
      if (var1 == null) {
         return;
      }

      if (this.isVanillaSlot(var1)) {
         this.clickSlot(var1, var2 ? 1 : 0, ClickType.PICKUP);
         return;
      }

      this.trace("G" + (var2 ? 1 : 0) + ">" + var1.index);
      if (this.dragButton >= 0) {
         this.gestureClicks++;
      }

      PacketDistributor.sendToServer(
         new CraftPlacePayload(((AbstractStorageMenu)this.menu).containerId, var1.index, var2)
      );
   }

   private void trace(String var1) {
      this.traceLog.addLast(var1);

      while (this.traceLog.size() > 6) {
         this.traceLog.removeFirst();
      }
   }

   /** stack size on the cursor when the current gesture started, used to prove how much it placed */
   private int gestureCarried;
   /** how many clicks this gesture actually sent, square by square */
   private int gestureClicks;
   /** server counters as they were when the gesture started, so the report shows this gesture only */
   private int gestureReceivedBefore;
   private int gestureDuplicatesBefore;

   /** which mouse button is currently painting items across slots (-1 = none) */
   private int dragButton = -1;
   private final java.util.LinkedHashSet<Slot> dragSlots = new java.util.LinkedHashSet<>();
   protected int scaleOffsetX;
   protected int scaleOffsetY;
   protected float scaleCenterX;
   protected float scaleCenterY;

   protected AbstractStorageScreen(T var1, Inventory var2, Component var3) {
      super(var1, var2, var3);
      this.imageWidth = 176;
      this.imageHeight = var1.getImageHeight();
      this.titleLabelY = 6;
      this.inventoryLabelY = var1.getPlayerTop() - 14;
      this.sortIndex = this.settings.sort();
      this.requestedPage = var1.getPage();
   }

   protected TerminalTheme theme() {
      return TerminalTheme.byIndex(this.settings.theme());
   }

   private float computeUiScale() {
      float var1 = this.settings.uiScaleFactor();
      float var2 = (float)this.width / (float)(this.imageWidth + 12);
      float var3 = (float)this.height / (float)(this.imageHeight + 12);
      float var4 = Math.max(0.5F, Math.min(var2, var3));
      return Math.max(0.5F, Math.min(var1, var4));
   }

   private double toDesignX(double var1) {
      return (var1 - (double)this.scaleOffsetX) / (double)this.uiScale;
   }

   private double toDesignY(double var1) {
      return (var1 - (double)this.scaleOffsetY) / (double)this.uiScale;
   }

   protected void init() {
      super.init();
      this.uiScale = this.computeUiScale();
      this.scaleOffsetX = Math.round(((float)this.leftPos + (float)this.imageWidth / 2.0F) * (1.0F - this.uiScale));
      this.scaleOffsetY = Math.round(((float)this.topPos + (float)this.imageHeight / 2.0F) * (1.0F - this.uiScale));
      this.scaleCenterX = (float)this.leftPos + (float)this.imageWidth / 2.0F;
      this.scaleCenterY = (float)this.topPos + (float)this.imageHeight / 2.0F;
      int var1 = this.leftPos;
      int var2 = this.topPos;
      int var3 = var2 + AbstractStorageMenu.SEARCH_Y;
      int var4 = var2 + ((AbstractStorageMenu)this.menu).getDepositRowY();
      this.searchBox = new EditBox(
         this.font, var1 + AbstractStorageMenu.SEARCH_X, var3, AbstractStorageMenu.SEARCH_WIDTH, AbstractStorageMenu.SEARCH_HEIGHT,
         Component.translatable("gui.magicstorage.search")
      );
      this.searchBox.setMaxLength(48);
      this.searchBox.setValue(this.lastQuery);
      this.searchBox.setHint(Component.translatable("gui.magicstorage.search"));
      this.searchBox.setResponder(var1x -> {
         if (!var1x.equals(this.lastQuery)) {
            this.lastQuery = var1x;
            this.requestedPage = 0;
            this.sendState();
         }
      });
      this.addRenderableWidget(this.searchBox);
      this.sortButton = (ThemedButton)this.addRenderableWidget(
         new ThemedButton(var1 + AbstractStorageMenu.SORT_X, var3, AbstractStorageMenu.SORT_WIDTH, 12, this.sortLabel(), var1x -> {
            this.sortIndex = (this.sortIndex + 1) % SortMode.values().length;
            this.settings.setSort(this.sortIndex);
            this.requestedPage = 0;
            var1x.setMessage(this.sortLabel());
            this.sendState();
         }, this::theme)
      );
      this.sortButton.setTooltip(Tooltip.create(Component.translatable("gui.magicstorage.sort.tooltip")));
      this.prevButton = (ThemedButton)this.addRenderableWidget(
         new ThemedButton(var1 + AbstractStorageMenu.PAGE_PREV_X, var3, AbstractStorageMenu.NAV_WIDTH, 12, Component.literal("<"), var1x -> {
            if (this.requestedPage > 0) {
               this.requestedPage--;
               this.sendState();
            }
         }, this::theme)
      );
      this.nextButton = (ThemedButton)this.addRenderableWidget(
         new ThemedButton(var1 + AbstractStorageMenu.PAGE_NEXT_X, var3, AbstractStorageMenu.NAV_WIDTH, 12, Component.literal(">"), var1x -> {
            if (this.requestedPage + 1 < ((AbstractStorageMenu)this.menu).getTotalPages()) {
               this.requestedPage++;
               this.sendState();
            }
         }, this::theme)
      );
      this.depositButton = (ThemedButton)this.addRenderableWidget(
         new ThemedButton(
            var1 + AbstractStorageMenu.DEPOSIT_X,
            var4,
            AbstractStorageMenu.DEPOSIT_WIDTH,
            12,
            Component.translatable("gui.magicstorage.deposit"),
            var1x -> PacketDistributor.sendToServer(
                  StorageActionPayload.deposit(
                     ((AbstractStorageMenu)this.menu).containerId,
                     this.lastQuery,
                     this.sortIndex,
                     this.requestedPage,
                     ((AbstractStorageMenu)this.menu).getMode(),
                     this.settings.merge(),
                     this.settings.favorites(),
                     this.settings.craftFromNetwork(),
                     this.settings.category()
                  ),
                  new CustomPacketPayload[0]
               ),
            this::theme
         )
      );
      this.depositButton.setTooltip(Tooltip.create(Component.translatable("gui.magicstorage.deposit.tooltip")));
      this.mergeButton = (ThemedButton)this.addRenderableWidget(
         new ThemedButton(
            var1 + AbstractStorageMenu.MERGE_X, var4, AbstractStorageMenu.MERGE_WIDTH, 12, this.mergeLabel(), var1x -> {
               this.settings.setMerge(!((AbstractStorageMenu)this.menu).isMerged());
               this.requestedPage = 0;
               this.sendState();
            }, this::theme
         )
      );
      this.mergeButton.setTooltip(Tooltip.create(Component.translatable("gui.magicstorage.merge.tooltip")));
      this.settingsButton = (ThemedButton)this.addRenderableWidget(
         new ThemedButton(
            var1 + 112,
            var2 + AbstractStorageMenu.SETTINGS_Y,
            56,
            12,
            Component.translatable("gui.magicstorage.settings"),
            var1x -> this.minecraft.setScreen(new TerminalSettingsScreen(this)),
            this::theme
         )
      );
      this.buildTabs();
      this.buildCategories();
      this.sendState();
   }

   /** Category chips under the search row; they wrap by real font width, so any language fits. */
   private void buildCategories() {
      for (ThemedButton var2 : this.categoryButtons) {
         this.removeWidget(var2);
      }

      this.categoryButtons.clear();
      int var1 = this.leftPos + AbstractStorageMenu.CATEGORY_INSET;
      int var3 = this.leftPos + this.imageWidth - AbstractStorageMenu.CATEGORY_INSET;
      int var4 = this.topPos + AbstractStorageMenu.CATEGORY_TOP;
      int var5 = var1;

      for (ItemCategory var6 : ItemCategory.values()) {
         Component var7 = this.styled(Component.translatable(var6.translationKey()));
         int var8 = this.font.width(var7) + 6;
         if (var5 + var8 > var3 && var5 > var1) {
            var5 = var1;
            var4 += AbstractStorageMenu.CATEGORY_ROW_STEP;
         }

         ThemedButton var9 = new ThemedButton(var5, var4, var8, AbstractStorageMenu.CATEGORY_HEIGHT, var7, var2x -> this.selectCategory(var6), this::theme);
         var9.setSelected(var6.ordinal() == this.settings.category());
         this.categoryButtons.add((ThemedButton)this.addRenderableWidget(var9));
         var5 += var8 + AbstractStorageMenu.CATEGORY_GAP;
      }
   }

   private void selectCategory(ItemCategory var1) {
      if (this.settings.category() != var1.ordinal()) {
         this.settings.setCategory(var1.ordinal());
         this.requestedPage = 0;
         this.syncCategories();
         this.sendState();
      }
   }

   private void syncCategories() {
      for (int var1 = 0; var1 < this.categoryButtons.size(); var1++) {
         this.categoryButtons.get(var1).setSelected(var1 == this.settings.category());
      }
   }

   private void buildTabs() {
      for (ThemedButton var2 : this.tabButtons) {
         this.removeWidget(var2);
      }

      this.tabButtons.clear();
      List var6 = this.availableModes();
      int var7 = this.topPos + AbstractStorageMenu.TAB_ROW_Y;

      for (int var3 = 0; var3 < var6.size(); var3++) {
         int var4 = (Integer)var6.get(var3);
         ThemedButton var5 = new ThemedButton(
            this.leftPos + 8 + var3 * TAB_STEP, var7, TAB_WIDTH, 12, this.tabLabel(var4), var2x -> this.selectTab(var4), this::theme
         );
         this.tabButtons.add((ThemedButton)this.addRenderableWidget(var5));
      }

      this.builtFeatures = ((AbstractStorageMenu)this.menu).getFeatures();
      this.syncTabs();
   }

   protected List<Integer> availableModes() {
      ArrayList var1 = new ArrayList();
      var1.add(0);
      if (((AbstractStorageMenu)this.menu).has(1)) {
         var1.add(1);
      }

      if (((AbstractStorageMenu)this.menu).has(2)) {
         var1.add(2);
      }

      return var1;
   }

   private static String tabKey(int var0) {
      return switch (var0) {
         case 1 -> "gui.magicstorage.tab.craft";
         case 2 -> "gui.magicstorage.tab.smelt";
         default -> "gui.magicstorage.tab.storage";
      };
   }

   private Component tabLabel(int var1) {
      return this.styled(Component.translatable(tabKey(var1)));
   }

   private void selectTab(int var1) {
      this.settings.setTab(var1);
      ((AbstractStorageMenu)this.menu).setMode(var1);
      this.requestedPage = 0;
      this.syncTabs();
      this.sendState();
   }

   protected void syncTabs() {
      int var1 = ((AbstractStorageMenu)this.menu).getMode();
      List var2 = this.availableModes();

      for (int var3 = 0; var3 < this.tabButtons.size(); var3++) {
         this.tabButtons.get(var3).setSelected(var3 < var2.size() && (Integer)var2.get(var3) == var1);
      }
   }

   private Component sortLabel() {
      return this.styled(Component.translatable("gui.magicstorage.sort.short." + SortMode.byIndex(this.sortIndex).getKey()));
   }

   private Component mergeLabel() {
      return this.styled(Component.translatable(((AbstractStorageMenu)this.menu).isMerged() ? "gui.magicstorage.merge.on" : "gui.magicstorage.merge.off"));
   }

   /**
    * Switches the terminal to the crafting tab, so a recipe transferred from JEI lands on a grid
    * the player can actually see.
    */
   public void prepareCraftTab() {
      if (((AbstractStorageMenu)this.menu).getMode() != 1 && ((AbstractStorageMenu)this.menu).has(1)) {
         this.settings.setTab(1);
         ((AbstractStorageMenu)this.menu).setMode(1);
         this.requestedPage = 0;
         this.syncTabs();
         this.sendState();
      }
   }

   private void debugSlot(double var1, double var3, Slot var5) {
      int var6 = this.scaleOffsetX + Math.round(this.uiScale * (float)(this.leftPos + var5.x));
      int var7 = this.scaleOffsetY + Math.round(this.uiScale * (float)(this.topPos + var5.y));
      String var8 = "raw=" + (int)var1 + "," + (int)var3
         + " design=" + (int)this.toDesignX(var1) + "," + (int)this.toDesignY(var3)
         + " scale=" + this.uiScale
         + " off=" + this.scaleOffsetX + "," + this.scaleOffsetY
         + " pos=" + this.leftPos + "," + this.topPos
         + " slot=" + var5.index + " @" + (this.leftPos + var5.x) + "," + (this.topPos + var5.y)
         + " drawn=" + var6 + "," + var7;
      if (this.minecraft != null && this.minecraft.player != null) {
         this.minecraft.player.displayClientMessage(Component.literal("[magicstorage] " + var8), false);
      }
   }

   /** Ctrl + click on a network item: ask for its recipe, repeating the click cycles recipes. */
   public void requestCraftFor(ItemStack var1) {
      String var2 = BuiltInRegistries.ITEM.getKey(var1.getItem()).toString();
      if (var2.equals(this.craftCycleItem)) {
         this.craftCycle++;
      } else {
         this.craftCycleItem = var2;
         this.craftCycle = 0;
      }

      this.prepareCraftTab();
      PacketDistributor.sendToServer(
         new CraftRecipePayload(((AbstractStorageMenu)this.menu).containerId, var1.copyWithCount(1), this.craftCycle)
      );
   }

   /** JEI transfer: ask the server to fill the crafting grid with this recipe, from the network. */
   public void requestCraftFill(ResourceLocation var1) {
      this.requestCraftFill(var1, ItemStack.EMPTY);
   }

   public void requestCraftFill(ResourceLocation var1, ItemStack var2) {
      this.prepareCraftTab();
      PacketDistributor.sendToServer(new CraftFillPayload(((AbstractStorageMenu)this.menu).containerId, var1, var2));
   }

   protected void sendState() {
      PacketDistributor.sendToServer(
         StorageActionPayload.state(
            ((AbstractStorageMenu)this.menu).containerId,
            this.lastQuery,
            this.sortIndex,
            this.requestedPage,
            ((AbstractStorageMenu)this.menu).getMode(),
            this.settings.merge(),
            this.settings.favorites(),
            this.settings.craftFromNetwork(),
            this.settings.category()
         ),
         new CustomPacketPayload[0]
      );
   }

   protected Component styled(Component var1) {
      return (Component)(switch (this.settings.textStyle()) {
         case 1 -> var1.copy().withStyle(ChatFormatting.BOLD);
         case 2 -> var1.copy().withStyle(ChatFormatting.ITALIC);
         default -> var1;
      });
   }

   public void containerTick() {
      super.containerTick();
      boolean var1 = ((AbstractStorageMenu)this.menu).getMode() == 0;
      this.searchBox.setVisible(var1);
      if (!var1) {
         this.searchBox.setFocused(false);
      }

      this.sortButton.visible = var1;
      this.prevButton.visible = var1;
      this.nextButton.visible = var1;
      this.mergeButton.visible = var1;

      for (ThemedButton var3 : this.categoryButtons) {
         var3.visible = var1;
      }

      this.syncCategories();
      this.mergeButton.setMessage(this.mergeLabel());
      if (((AbstractStorageMenu)this.menu).getFeatures() != this.builtFeatures) {
         this.buildTabs();
      }

      int var2 = this.settings.tab();
      if (var2 != ((AbstractStorageMenu)this.menu).getMode() && ((AbstractStorageMenu)this.menu).supportsMode(var2)) {
         ((AbstractStorageMenu)this.menu).setMode(var2);
         this.syncTabs();
         this.sendState();
      }

      if (((AbstractStorageMenu)this.menu).isMerged() != this.settings.merge()) {
         this.sendState();
      }
   }

   protected void renderBg(GuiGraphics var1, float var2, int var3, int var4) {
      TerminalTheme var5 = this.theme();
      int var6 = this.leftPos;
      int var7 = this.topPos;
      var1.fill(var6, var7, var6 + this.imageWidth, var7 + this.imageHeight, var5.panel());
      var1.fill(var6, var7, var6 + this.imageWidth, var7 + 2, var5.panelEdge());
      var1.fill(var6, var7 + this.imageHeight - 1, var6 + this.imageWidth, var7 + this.imageHeight, var5.slotBorder());

      for (Slot var9 : ((AbstractStorageMenu)this.menu).slots) {
         if (var9.isActive()) {
            this.drawSlot(var1, var5, var6 + var9.x - 1, var7 + var9.y - 1);
         }
      }

      var1.fill(var6 + 6, var7 + AbstractStorageMenu.TAB_ROW_Y + 16, var6 + this.imageWidth - 6, var7 + AbstractStorageMenu.TAB_ROW_Y + 17, var5.fieldBorder());
      int var10 = ((AbstractStorageMenu)this.menu).getMode();
      if (var10 == 0) {
         var1.fill(
            var6 + AbstractStorageMenu.SEARCH_X - 1,
            var7 + AbstractStorageMenu.SEARCH_Y - 1,
            var6 + AbstractStorageMenu.SEARCH_X + AbstractStorageMenu.SEARCH_WIDTH + 1,
            var7 + AbstractStorageMenu.SEARCH_Y + AbstractStorageMenu.SEARCH_HEIGHT + 1,
            var5.fieldBorder()
         );
         var1.fill(
            var6 + AbstractStorageMenu.SEARCH_X,
            var7 + AbstractStorageMenu.SEARCH_Y,
            var6 + AbstractStorageMenu.SEARCH_X + AbstractStorageMenu.SEARCH_WIDTH,
            var7 + AbstractStorageMenu.SEARCH_Y + AbstractStorageMenu.SEARCH_HEIGHT,
            var5.fieldFill()
         );
         this.drawCapacityBar(var1, var5);
      } else if (var10 == 1) {
         this.drawCraftArea(var1, var5);
      } else if (var10 == 2) {
         this.drawSmeltArea(var1, var5);
      }
   }

   protected void drawCraftArea(GuiGraphics var1, TerminalTheme var2) {
      int var3 = this.leftPos;
      int var4 = this.topPos;
      // the arrow sits exactly in the middle of the 3x3 grid, so the whole row reads as one line
      this.drawArrow(
         var1,
         var2,
         var3 + AbstractStorageMenu.CRAFT_ARROW_X,
         var4 + AbstractStorageMenu.CRAFT_TOP + 23,
         AbstractStorageMenu.CRAFT_ARROW_WIDTH,
         -1.0F
      );
      this.drawCraftSourceBox(var1, var2);
      // free band under the grid: how much of this recipe the network can still pay for
      int var5 = ((AbstractStorageMenu)this.menu).getCraftableCount();
      if (var5 > 0) {
         Component var6 = Component.translatable("gui.magicstorage.craft.available", var5);
         var1.drawString(this.font, this.styled(var6), var3 + AbstractStorageMenu.CRAFT_LEFT, var4 + AbstractStorageMenu.CRAFT_TOP + 62, var2.text(), false);
      }

      // short hints so the two tricks are discoverable without reading the docs
      Component var7 = Component.translatable("gui.magicstorage.craft.hint_max");
      var1.drawString(this.font, this.styled(var7), var3 + AbstractStorageMenu.CRAFT_LEFT, var4 + AbstractStorageMenu.CRAFT_TOP + 74, var2.textDim(), false);
      Component var8 = Component.translatable("gui.magicstorage.craft.hint_recipe");
      var1.drawString(this.font, this.styled(var8), var3 + AbstractStorageMenu.CRAFT_LEFT, var4 + AbstractStorageMenu.CRAFT_TOP + 85, var2.textDim(), false);
   }

   /** Checkbox that switches where crafting ingredients come from: the whole network or the inventory. */
   protected void drawCraftSourceBox(GuiGraphics var1, TerminalTheme var2) {
      int var3 = this.leftPos + CRAFT_SOURCE_X;
      int var4 = this.topPos + CRAFT_SOURCE_Y;
      boolean var5 = this.settings.craftFromNetwork();
      var1.fill(var3 - 1, var4 - 1, var3 + CRAFT_SOURCE_SIZE + 1, var4 + CRAFT_SOURCE_SIZE + 1, var2.fieldBorder());
      var1.fill(var3, var4, var3 + CRAFT_SOURCE_SIZE, var4 + CRAFT_SOURCE_SIZE, var2.fieldFill());
      if (var5) {
         int var6 = var2.text();
         var1.fill(var3 + 1, var4 + 1, var3 + CRAFT_SOURCE_SIZE - 1, var4 + CRAFT_SOURCE_SIZE - 1, var6);
         var1.fill(var3 + 2, var4 + 2, var3 + CRAFT_SOURCE_SIZE - 2, var4 + CRAFT_SOURCE_SIZE - 2, var2.fieldFill());
      }

      Component var7 = Component.translatable(var5 ? "gui.magicstorage.craft.from_network" : "gui.magicstorage.craft.from_grid");
      var1.drawString(this.font, this.styled(var7), var3 + CRAFT_SOURCE_SIZE + 5, var4 + 1, var2.text(), false);
   }

   /** True when the mouse is on the crafting source checkbox (box plus its label). */
   protected boolean isOverCraftSource(double var1, double var3) {
      if (((AbstractStorageMenu)this.menu).getMode() != 1) {
         return false;
      } else {
         Component var5 = Component.translatable(
            this.settings.craftFromNetwork() ? "gui.magicstorage.craft.from_network" : "gui.magicstorage.craft.from_grid"
         );
         double var6 = this.leftPos + CRAFT_SOURCE_X;
         double var8 = this.topPos + CRAFT_SOURCE_Y;
         double var10 = CRAFT_SOURCE_SIZE + 5 + this.font.width(this.styled(var5));
         return var1 >= var6 - 1 && var1 <= var6 + var10 && var3 >= var8 - 1 && var3 <= var8 + CRAFT_SOURCE_SIZE + 1;
      }
   }

   protected void drawSmeltArea(GuiGraphics var1, TerminalTheme var2) {
      int var3 = this.leftPos;
      int var4 = this.topPos;
      AbstractStorageMenu var5 = (AbstractStorageMenu)this.menu;
      int var6 = Math.max(1, Math.min(AbstractStorageMenu.SMELT_TYPES, var5.getSmeltTypes()));

      // one progress bar under every unlocked input slot
      for (int var7 = 0; var7 < var6; var7++) {
         int var8 = var3 + AbstractStorageMenu.SMELT_INPUT_X + AbstractStorageMenu.SMELT_INPUT_STEP * var7 + 1;
         int var9 = var4 + AbstractStorageMenu.SMELT_BAR_Y;
         var1.fill(var8, var9, var8 + 16, var9 + 3, var2.fieldFill());
         int var10 = Math.round(16.0F * var5.getCookProgress(var7));
         if (var10 > 0) {
            var1.fill(var8, var9, var8 + var10, var9 + 3, ACCENT);
         }
      }

      // static arrow towards the result slot: the real progress is shown per input
      this.drawArrow(
         var1,
         var2,
         var3 + AbstractStorageMenu.SMELT_ARROW_X,
         var4 + AbstractStorageMenu.SMELT_ARROW_Y,
         AbstractStorageMenu.SMELT_ARROW_WIDTH,
         -1.0F
      );
      // flame right next to the fuel slot
      int var11 = var3 + AbstractStorageMenu.SMELT_FUEL_X + 22;
      int var12 = var4 + AbstractStorageMenu.SMELT_FUEL_Y + 2;
      int var13 = 10;
      int var14 = 10;
      var1.fill(var11 - 1, var12 - 1, var11 + var13 + 1, var12 + var14 + 1, var2.fieldBorder());
      var1.fill(var11, var12, var11 + var13, var12 + var14, var2.fieldFill());
      float var15 = Math.min(1.0F, (float)var5.getBurnTime() / (float)var5.getBurnDuration());
      int var16 = Math.round((float)var14 * var15);
      if (var16 > 0) {
         var1.fill(var11 + 1, var12 + var14 - var16, var11 + var13 - 1, var12 + var14 - 1, ACCENT);
      }

      Component var17 = this.smeltBadge();
      if (var17 != null) {
         var1.drawString(
            this.font,
            var17,
            var3 + AbstractStorageMenu.SMELT_ARROW_X,
            var4 + AbstractStorageMenu.SMELT_BAR_Y + 6,
            var2.textDim(),
            false
         );
      }
   }

   /** "x3 +50%" badge above the smelting progress, null when the network has no smelting upgrades. */
   @Nullable
   private Component smeltBadge() {
      AbstractStorageMenu var1 = (AbstractStorageMenu)this.menu;
      int var2 = var1.getLanes();
      int var3 = var1.getSpeedPercent() - 100;
      if (var2 <= 1 && var3 <= 0) {
         return null;
      } else {
         StringBuilder var4 = new StringBuilder();
         if (var2 > 1) {
            var4.append('x').append(var2);
         }

         if (var3 > 0) {
            if (var4.length() > 0) {
               var4.append("  ");
            }

            var4.append('+').append(var3).append('%');
         }

         return Component.literal(var4.toString());
      }
   }

   /** True when the mouse is over the smelting arrow / upgrade badge. */
   private boolean isOverSmeltInfo(double var1, double var3) {
      if (((AbstractStorageMenu)this.menu).getMode() != 2) {
         return false;
      } else {
         double var5 = this.leftPos + AbstractStorageMenu.SMELT_ARROW_X;
         double var7 = this.topPos + AbstractStorageMenu.SMELT_ARROW_Y - 2;
         return var1 >= var5
            && var1 <= var5 + AbstractStorageMenu.SMELT_ARROW_WIDTH
            && var3 >= var7
            && var3 <= var7 + AbstractStorageMenu.SMELT_ARROW_HEIGHT + 26;
      }
   }

   protected void drawArrow(GuiGraphics var1, TerminalTheme var2, int var3, int var4, int var5, float var6) {
      var1.fill(var3, var4, var3 + var5, var4 + 8, var2.fieldFill());
      if (!(var6 < 0.0F)) {
         int var7 = Math.round((float)var5 * Math.max(0.0F, Math.min(1.0F, var6)));
         if (var7 > 0) {
            var1.fill(var3, var4 + 1, var3 + var7, var4 + 7, var2.panelEdge());
         }
      }
   }

   protected void drawSlot(GuiGraphics var1, TerminalTheme var2, int var3, int var4) {
      var1.fill(var3, var4, var3 + 18, var4 + 18, var2.slotBorder());
      var1.fill(var3 + 1, var4 + 1, var3 + 17, var4 + 17, var2.slotFill());
   }

   protected void drawCapacityBar(GuiGraphics var1, TerminalTheme var2) {
      int var3 = this.leftPos + 8;
      int var4 = this.topPos + AbstractStorageMenu.BAR_Y;
      int var5 = this.imageWidth - 16;
      var1.fill(var3, var4, var3 + var5, var4 + 2, -14412234);
      float var6 = ((AbstractStorageMenu)this.menu).getFillRatio();
      int var7 = Math.round((float)var5 * var6);
      if (var7 > 0) {
         int var8 = var6 > 0.9F ? -2074806 : (var6 > 0.7F ? -2050998 : -11549791);
         var1.fill(var3, var4, var3 + var7, var4 + 2, var8);
      }
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
      if (!this.suppressContent) {
         // the full screen dim is drawn unscaled by render(…); here only the window itself is
         // painted, and it is painted inside the scaled pass
         this.renderBg(var1, var4, var2, var3);
      }
   }

   protected <W extends GuiEventListener & Renderable & NarratableEntry> W addRenderableWidget(W var1) {
      this.addWidget(var1);
      this.windowWidgets.add(var1);
      return var1;
   }

   protected void removeWidget(GuiEventListener var1) {
      super.removeWidget(var1);
      if (var1 instanceof Renderable var2) {
         this.windowWidgets.remove(var2);
      }
   }

   protected void clearWidgets() {
      super.clearWidgets();
      this.windowWidgets.clear();
   }

   protected boolean isHovering(int var1, int var2, int var3, int var4, double var5, double var7) {
      // vanilla hands the real cursor to this during its render pass; our own clicks arrive
      // already converted, so only convert here
      if (this.renderPass) {
         var5 = this.toDesignX(var5);
         var7 = this.toDesignY(var7);
      }

      return super.isHovering(var1, var2, var3, var4, var5, var7);
   }

   /**
    * Slot under a real cursor position. Hover, tooltip and clicks all use this one mapping, so the
    * item always lands in the square the cursor points at, whatever the mod scale is.
    */
   /**
    * Screen rectangles of the slots, taken from the very matrix that drew them. Hit testing then
    * cannot drift away from the picture: whatever the window scale, the pose or another mod does
    * to the matrix, the square the player sees is the square this returns.
    */
   private final java.util.LinkedHashMap<Slot, int[]> slotRects = new java.util.LinkedHashMap<>();

   private void captureSlotRects(PoseStack var1) {
      this.slotRects.clear();
      org.joml.Matrix4f var2 = var1.last().pose();
      float var3 = (float)Math.sqrt((double)(var2.m00() * var2.m00() + var2.m01() * var2.m01()));
      int var4 = Math.max(2, Math.round(18.0F * var3));

      for (Slot var5 : ((AbstractStorageMenu)this.menu).slots) {
         if (var5.isActive()) {
            org.joml.Vector4f var6 = new org.joml.Vector4f((float)var5.x, (float)var5.y, 0.0F, 1.0F);
            var2.transform(var6);
            this.slotRects.put(var5, new int[]{(int)Math.round((double)var6.x), (int)Math.round((double)var6.y), var4});
         }
      }
   }

   protected Slot slotAtScreen(double var1, double var3) {
      for (java.util.Map.Entry<Slot, int[]> var5 : this.slotRects.entrySet()) {
         int[] var6 = var5.getValue();
         if (var1 >= (double)(var6[0] - 1) && var1 < (double)(var6[0] + var6[2] + 1)
            && var3 >= (double)(var6[1] - 1) && var3 < (double)(var6[1] + var6[2] + 1)) {
            return var5.getKey();
         }
      }

      // nothing drawn yet (first frame): fall back to the arithmetic mapping
      double var7 = this.toDesignX(var1) - (double)this.leftPos;
      double var9 = this.toDesignY(var3) - (double)this.topPos;

      for (Slot var11 : ((AbstractStorageMenu)this.menu).slots) {
         if (var11.isActive()
            && var7 >= (double)(var11.x - 1) && var7 < (double)(var11.x + 17)
            && var9 >= (double)(var11.y - 1) && var9 < (double)(var11.y + 17)) {
            return var11;
         }
      }

      return null;
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      int var5 = (int)Math.floor(this.toDesignX((double)var2));
      int var6 = (int)Math.floor(this.toDesignY((double)var3));
      // the dim behind the window covers the whole screen and is never scaled
      this.renderTransparentBackground(var1);
      // Vanilla's skeleton and every other mod's screen hook (EMI/JEI panels, their own overlays)
      // run in this pass with an untouched pose. Only the Magic Storage window follows the mod
      // scale, so foreign interfaces keep exactly the size they have at 100%.
      this.suppressContent = true;
      this.renderPass = true;
      // the vanilla pass must see the real cursor position: that is where it paints the stack the
      // player is carrying. Slot hit tests of the click path are handled by us (see mouseClicked).
      super.render(var1, var2, var3, var4);
      this.renderPass = false;
      this.suppressContent = false;
      // vanilla hit tests the slots with its own coordinates; ours are the ones the window is
      // actually drawn with, so hover, tooltips and clicks must come from here
      this.hoveredSlot = this.slotAtScreen((double)var2, (double)var3);
      // the window itself, scaled around its own centre
      PoseStack var7 = var1.pose();
      var7.pushPose();
      if (Math.abs(this.uiScale - 1.0F) > 0.001F) {
         var7.translate((float)this.scaleOffsetX, (float)this.scaleOffsetY, 0.0F);
         var7.scale(this.uiScale, this.uiScale, 1.0F);
      }

      this.renderBg(var1, var4, var5, var6);

      for (Renderable var8 : this.windowWidgets) {
         var8.render(var1, var5, var6, var4);
      }

      Component var9 = null;
      if (((AbstractStorageMenu)this.menu).getMode() == 0) {
         var9 = this.renderStorageInfo(var1, this.theme(), var5, var6);
      }

      var7.pushPose();
      var7.translate((float)this.leftPos, (float)this.topPos, 0.0F);
      this.captureSlotRects(var7);

      for (Slot var10 : ((AbstractStorageMenu)this.menu).slots) {
         if (var10.isActive()) {
            if (var10 == this.hoveredSlot) {
               // a frame, not a white wash: the item underneath stays perfectly readable
               this.renderSlotFrame(var1, var10, this.theme());
            }

            this.renderSlot(var1, var10);
         }
      }

      this.renderLabels(var1, var5, var6);
      var7.popPose();
      var7.popPose();
      if (hasAltDown() && this.hoveredSlot != null) {
         // layout probe: red frame where the window thinks the hovered slot is, green cross where
         // the real cursor is. Both in plain screen coordinates, outside the scaled pose.
         Slot var10 = this.hoveredSlot;
         int var11 = this.scaleOffsetX + Math.round(this.uiScale * (float)(this.leftPos + var10.x));
         int var12 = this.scaleOffsetY + Math.round(this.uiScale * (float)(this.topPos + var10.y));
         int var13 = Math.max(2, Math.round(this.uiScale * 18.0F));
         var1.fill(var11, var12, var11 + var13, var12 + 1, -49088);
         var1.fill(var11, var12 + var13 - 1, var11 + var13, var12 + var13, -49088);
         var1.fill(var11, var12, var11 + 1, var12 + var13, -49088);
         var1.fill(var11 + var13 - 1, var12, var11 + var13, var12 + var13, -49088);
         var1.fill(var2 - 4, var3, var2 + 5, var3 + 1, -16711936);
         var1.fill(var2, var3 - 4, var2 + 1, var3 + 5, -16711936);
      }
      if (hasAltDown()) {
         // plain screen coordinates on purpose: this line is how the scale maths gets verified
         Slot var14 = this.hoveredSlot;
         String var15 = "1.9.5 s=" + String.format(Locale.ROOT, "%.3f", this.uiScale)
            + " off=" + this.scaleOffsetX + "," + this.scaleOffsetY
            + " pos=" + this.leftPos + "," + this.topPos
            + " raw=" + var2 + "," + var3
            + " d=" + (int)this.toDesignX((double)var2) + "," + (int)this.toDesignY((double)var3)
            + " slot=" + (var14 == null ? "-" : var14.index + "@" + (var14.x + this.leftPos) + "," + (var14.y + this.topPos))
            + " cell=" + this.cellDebug(var14);
         var1.drawString(this.font, var15, 4, 4, -57045, true);
         int var16 = 14;

         for (String var17 : this.traceLog) {
            var1.drawString(this.font, var17, 4, var16, -57045, true);
            var16 += 9;
         }
      }

      if (var9 != null) {
         var1.renderTooltip(this.font, var9, var2, var3);
      } else {
         this.renderTooltip(var1, var2, var3);
      }
   }

   private Component renderStorageInfo(GuiGraphics var1, TerminalTheme var2, int var3, int var4) {
      int var5 = this.leftPos;
      int var6 = this.topPos;
      Component var7 = this.styled(
         Component.translatable(
            "gui.magicstorage.usage.short", new Object[]{((AbstractStorageMenu)this.menu).getUsedSlots(), ((AbstractStorageMenu)this.menu).getCapacity()}
         )
      );
      Component var8 = this.styled(
         Component.translatable(
            "gui.magicstorage.page.short", new Object[]{((AbstractStorageMenu)this.menu).getPage() + 1, ((AbstractStorageMenu)this.menu).getTotalPages()}
         )
      );
      int var9 = this.font.width(var7);
      int var10 = var5 + this.imageWidth - 8 - var9;
      int var11 = var5 + 100;
      int var12 = var6 + ((AbstractStorageMenu)this.menu).getDepositRowY() + 2;
      if (var11 + this.font.width(var8) + 6 <= var10) {
         var1.drawString(this.font, var8, var11, var12, var2.textDim(), false);
      }

      var1.drawString(this.font, var7, var10, var12, var2.textDim(), false);
      if (((AbstractStorageMenu)this.menu).getMatchedStacks() == 0) {
         boolean var16 = this.settings.category() != ItemCategory.ALL.ordinal();
         Component var13 = this.styled(
            Component.translatable(
               !this.lastQuery.isEmpty()
                  ? "gui.magicstorage.no_results"
                  : (var16 ? "gui.magicstorage.category.empty" : "gui.magicstorage.empty")
            )
         );
         int var14 = this.font.width(var13);
         var1.drawString(
            this.font, var13, var5 + (this.imageWidth - var14) / 2, var6 + AbstractStorageMenu.VIEW_TOP + ((AbstractStorageMenu)this.menu).getRows() * 18 / 2 - 4, var2.textDim(), false
         );
      }

      return var3 >= var5 + 8 && var3 <= var5 + this.imageWidth - 8 && var4 >= var6 + AbstractStorageMenu.BAR_Y - 2 && var4 <= var6 + AbstractStorageMenu.BAR_Y + 4
         ? this.styled(
            Component.translatable(
               "gui.magicstorage.usage", new Object[]{((AbstractStorageMenu)this.menu).getUsedSlots(), ((AbstractStorageMenu)this.menu).getCapacity()}
            )
         )
         : null;
   }

   protected void renderLabels(GuiGraphics var1, int var2, int var3) {
      if (this.suppressContent) {
         return;
      }

      TerminalTheme var4 = this.theme();
      var1.drawString(this.font, this.styled(this.title), this.titleLabelX, this.titleLabelY, var4.text(), false);
      var1.drawString(this.font, this.styled(this.playerInventoryTitle), this.inventoryLabelX, this.inventoryLabelY, var4.textDim(), false);
   }

   protected void renderSlot(GuiGraphics var1, Slot var2) {
      if (this.suppressContent) {
         return;
      }

      if (var2.isActive()) {
         ItemStack var3 = var2.getItem();
         if (!var3.isEmpty()) {
            var1.renderItem(var3, var2.x, var2.y);
            var1.renderItemDecorations(this.font, var3, var2.x, var2.y, "");
            if (var3.getCount() != 1) {
               this.drawCount(var1, formatCount(var3.getCount()), var2.x, var2.y);
            }
         }

         if (this.isFavorite(var2)) {
            this.drawFavoriteStar(var1, var2.x, var2.y);
         }
      }
   }

   private String cellDebug(Slot var1) {
      int[] var2 = var1 == null ? null : this.slotRects.get(var1);
      return var2 == null ? "-" : var2[0] + "," + var2[1] + "x" + var2[2];
   }

   private void renderSlotFrame(GuiGraphics var1, Slot var2, TerminalTheme var3) {
      int var4 = var2.x;
      int var5 = var2.y;
      var1.fill(var4 - 1, var5 - 1, var4 + 17, var5, -14412234);
      var1.fill(var4 - 1, var5 + 16, var4 + 17, var5 + 17, -14412234);
      var1.fill(var4 - 1, var5, var4, var5 + 16, -14412234);
      var1.fill(var4 + 16, var5, var4 + 17, var5 + 16, -14412234);
   }

   private void drawCount(GuiGraphics var1, String var2, int var3, int var4) {
      int var5 = this.font.width(var2);
      // ~2 points smaller than the vanilla stack size, but scaled back up when the whole window is
      // scaled down, so the label keeps a similar apparent size at every mod scale
      float var6 = Math.max(0.75F, Math.min(1.0F, 0.75F / Math.max(0.5F, this.uiScale)));
      var6 = Math.min(var6, 17.0F / (float)Math.max(1, var5));
      float var7 = (float)Math.round((float)(var3 + 17) - (float)var5 * var6);
      float var8 = (float)Math.round((float)(var4 + 17) - 8.0F * var6);
      PoseStack var9 = var1.pose();
      var9.pushPose();
      var9.translate(var7, var8, 200.0F);
      var9.scale(var6, var6, 1.0F);
      var1.drawString(this.font, var2, 0, 0, -1, true);
      var9.popPose();
   }

   private int favoriteIndex(Slot var1) {
      return var1.index >= ((AbstractStorageMenu)this.menu).getPlayerSlotStart() ? var1.getContainerSlot() : -1;
   }

   private boolean isFavorite(Slot var1) {
      int var2 = this.favoriteIndex(var1);
      return var2 >= 0 && this.settings.isFavorite(var2);
   }

   protected void drawFavoriteStar(GuiGraphics var1, int var2, int var3) {
      short var4 = -11702;
      PoseStack var5 = var1.pose();
      var5.pushPose();
      var5.translate(0.0F, 0.0F, 200.0F);
      var1.fill(var2 + 2, var3 + 0, var2 + 3, var3 + 2, var4);
      var1.fill(var2 + 1, var3 + 1, var2 + 4, var3 + 3, var4);
      var1.fill(var2 + 0, var3 + 2, var2 + 5, var3 + 4, var4);
      var1.fill(var2 + 1, var3 + 4, var2 + 4, var3 + 5, var4);
      var1.fill(var2 + 2, var3 + 5, var2 + 3, var3 + 6, var4);
      var5.popPose();
   }

   public static String formatCount(int var0) {
      if (var0 < 1000) {
         return Integer.toString(var0);
      } else if (var0 < 999500) {
         return Math.round((double)var0 / 1000.0) + "k";
      } else {
         return (long)var0 < 999500000L ? Math.round((double)var0 / 1000000.0) + "M" : Math.round((double)var0 / 1.0E9) + "G";
      }
   }

   public boolean keyPressed(int var1, int var2, int var3) {
      if (this.searchBox != null && this.searchBox.isVisible() && this.searchBox.isFocused()) {
         // typing a query: Escape leaves the field, everything else is swallowed so that the
         // inventory key (E) or the drop key (Q) can never close the window mid-word
         if (var1 == 256) {
            this.searchBox.setFocused(false);
            return true;
         }

         if (var1 != 257 && var1 != 335 && var1 != 258) {
            this.searchBox.keyPressed(var1, var2, var3);
         } else {
            this.searchBox.setFocused(false);
            this.sendState();
         }

         return true;
      }

      // the terminal never swaps to the player inventory: E is ignored, Escape closes as usual
      if (this.minecraft != null && this.minecraft.options.keyInventory.matches(var1, var2)) {
         return true;
      }

      return super.keyPressed(var1, var2, var3);
   }

   public boolean mouseClicked(double var1, double var3, int var5) {
      if (var5 == 0 && this.isOverCraftSource(this.toDesignX(var1), this.toDesignY(var3))) {
         this.settings.setCraftFromNetwork(!this.settings.craftFromNetwork());
         this.sendState();
         return true;
      }

      Slot var6 = this.slotAtScreen(var1, var3);
      this.hoveredSlot = var6;
      if (var6 != null && hasAltDown()) {
         // layout probe: alt + click prints what the window thinks about the cursor position
         this.debugSlot(var1, var3, var6);
         return true;
      }

      if (var6 != null && hasShiftDown() && !hasControlDown()) {
         // shift click keeps its vanilla meaning: move the whole stack (out of the grid, into the
         // network, and so on), even when the player is carrying something
         this.clickSlot(var6, var5 == 1 ? 1 : 0, ClickType.QUICK_MOVE);
         this.dragButton = -1;
         this.dragSlots.clear();
         return true;
      }

      // ctrl + click on a network item: put its recipe into the crafting grid (JEI not required)
      if (var6 != null && var5 == 0 && hasControlDown()
         && var6.index < ((AbstractStorageMenu)this.menu).getViewSlotCount() && !var6.getItem().isEmpty()) {
         this.requestCraftFor(var6.getItem());
         return true;
      }

      // A stack on the cursor. Vanilla would switch to its "quick craft" mode and then hit test the
      // slots again on release with its own coordinates, so we do the whole gesture ourselves and
      // never hand the press to vanilla.
      if ((var5 == 0 || var5 == 1) && !this.menu.getCarried().isEmpty()) {
         if (var6 == null) {
            // not on a slot: still let buttons, tabs and the search box work
            return this.overWidget(var1, var3) ? super.mouseClicked(this.toDesignX(var1), this.toDesignY(var3), var5) : true;
         }

         this.trace("P" + var5 + " " + (int)var1 + "," + (int)var3 + ">" + var6.index);
         this.gestureCarried = this.menu.getCarried().getCount();
         this.gestureClicks = 0;
         this.gestureReceivedBefore = ((AbstractStorageMenu)this.menu).getReceivedPlaces();
         this.gestureDuplicatesBefore = ((AbstractStorageMenu)this.menu).getDuplicatePlaces();
         this.dragButton = var5;
         this.dragSlots.clear();
         this.dragSlots.add(var6);
         if (var5 == 1) {
            // right button answers immediately: one item per square, and a square that was already
            // served in this gesture is never served twice
            this.placeInto(var6, true);
         } else if (this.isResultSlot(var6)) {
            this.placeInto(var6, false);
         }

         // left button waits for the release so that dragging can share the stack evenly
         return true;
      }

      if (var6 != null && (var5 == 2 || var5 == 1 && hasControlDown())) {
         int var7 = this.favoriteIndex(var6);
         if (var7 >= 0) {
            this.settings.toggleFavorite(var7);
            this.sendState();
            return true;
         }
      }

      return super.mouseClicked(this.toDesignX(var1), this.toDesignY(var3), var5);
   }

   public boolean mouseReleased(double var1, double var3, int var5) {
      if (this.dragButton >= 0 && var5 == this.dragButton) {
         int var6 = Math.max(0, this.gestureCarried - this.menu.getCarried().getCount());
         this.trace("R" + var5 + " n=" + this.dragSlots.size() + " clicks=" + this.gestureClicks + " items=" + var6);
         if (this.minecraft != null && this.minecraft.player != null) {
            // plain report of what the gesture did: squares served, packets sent, items taken from
            // the cursor. If the grid ever moves more items than this says, it is not this gesture.
            int var7 = 0;
            AbstractStorageMenu var8 = (AbstractStorageMenu)this.menu;

            for (int var9 = var8.getCraftStart(); var9 < var8.getResultIndex(); var9++) {
               var7 += var8.slots.get(var9).getItem().getCount();
            }

            this.minecraft.player.displayClientMessage(
               Component.translatable(
                  "message.magicstorage.gesture_report",
                  this.dragSlots.size(),
                  this.gestureClicks,
                  var6,
                  var7,
                  var8.getReceivedPlaces() - this.gestureReceivedBefore,
                  var8.getDuplicatePlaces() - this.gestureDuplicatesBefore
               ),
               true
            );
         }
         if (this.dragButton == 0) {
            this.placeSplit();
         }

         this.dragButton = -1;
         this.dragSlots.clear();
         return true;
      }

      if ((var5 == 0 || var5 == 1) && !this.menu.getCarried().isEmpty()) {
         return true;
      }

      return super.mouseReleased(this.toDesignX(var1), this.toDesignY(var3), var5);
   }

   public boolean mouseDragged(double var1, double var3, int var5, double var6, double var8) {
      if (this.dragButton >= 0 && var5 == this.dragButton) {
         Slot var10 = this.slotAtScreen(var1, var3);
         if (var10 != null && this.dragSlots.add(var10)) {
            this.trace("D" + var5 + " " + (int)var1 + "," + (int)var3 + ">" + var10.index);
            if (this.dragButton == 1) {
               // paint as the cursor walks, like the vanilla split, but once per square
               this.placeInto(var10, true);
            }
         }

         return true;
      }

      if ((var5 == 0 || var5 == 1) && !this.menu.getCarried().isEmpty()) {
         return true;
      }

      return super.mouseDragged(this.toDesignX(var1), this.toDesignY(var3), var5, var6 / (double)this.uiScale, var8 / (double)this.uiScale);
   }

   /** Left button released: one square gets the whole stack, several squares share it evenly. */
   private void placeSplit() {
      ArrayList<Slot> var1 = new ArrayList<>(this.dragSlots);
      if (var1.isEmpty()) {
         return;
      }

      if (var1.size() == 1) {
         this.placeInto(var1.get(0), false);
         return;
      }

      ArrayList<Integer> var2 = new ArrayList<>();

      for (Slot var3 : var1) {
         var2.add(var3.index);
      }

      // one packet does the whole share, so the split cannot be spread over several ticks
      this.trace("S n=" + var2.size());
      PacketDistributor.sendToServer(new CraftSplitPayload(((AbstractStorageMenu)this.menu).containerId, var2));
   }

   private boolean isResultSlot(Slot var1) {
      return var1.x == AbstractStorageMenu.CRAFT_RESULT_X && var1.y == AbstractStorageMenu.CRAFT_RESULT_Y
         || var1.x == AbstractStorageMenu.SMELT_RESULT_X && var1.y == AbstractStorageMenu.SMELT_RESULT_Y;
   }

   private boolean overWidget(double var1, double var3) {
      double var5 = this.toDesignX(var1);
      double var7 = this.toDesignY(var3);

      for (GuiEventListener var9 : this.children()) {
         if (var9 instanceof net.minecraft.client.gui.components.AbstractWidget var10 && var10.visible && var10.isMouseOver(var5, var7)) {
            return true;
         }
      }

      for (Renderable var11 : this.windowWidgets) {
         if (var11 instanceof net.minecraft.client.gui.components.AbstractWidget var12 && var12.visible && var12.isMouseOver(var5, var7)) {
            return true;
         }
      }

      return false;
   }

   public void mouseMoved(double var1, double var3) {
      super.mouseMoved(this.toDesignX(var1), this.toDesignY(var3));
   }

   public boolean mouseScrolled(double var1, double var3, double var5, double var7) {
      double var9 = this.toDesignX(var1);
      double var11 = this.toDesignY(var3);
      if (var9 < (double)this.leftPos || var9 > (double)(this.leftPos + this.imageWidth)
         || var11 < (double)this.topPos || var11 > (double)(this.topPos + this.imageHeight)) {
         // outside the terminal the wheel belongs to whoever draws there (JEI / EMI panels)
         return super.mouseScrolled(var9, var11, var5, var7);
      }

      // the wheel turns pages instead of pulling single items out of the slots
      if (var7 > 0.0 && this.requestedPage > 0) {
         this.requestedPage--;
         this.sendState();
      } else if (var7 < 0.0 && this.requestedPage + 1 < ((AbstractStorageMenu)this.menu).getTotalPages()) {
         this.requestedPage++;
         this.sendState();
      }

      return true;
   }

   protected List<Component> getTooltipFromContainerItem(ItemStack var1) {
      List var2 = super.getTooltipFromContainerItem(var1);
      if (this.hoveredSlot == null) {
         return var2;
      } else {
         if (var1.getCount() >= 1000 && this.hoveredSlot.container instanceof StorageViewContainer) {
            var2.add(this.styled(Component.translatable("tooltip.magicstorage.amount", new Object[]{String.format(Locale.ROOT, "%,d", var1.getCount())})));
         }

         if (this.isFavorite(this.hoveredSlot)) {
            var2.add(this.styled(Component.translatable("tooltip.magicstorage.favorite.kept")));
         }

         return var2;
      }
   }

   protected void renderTooltip(GuiGraphics var1, int var2, int var3) {
      if (this.isOverCraftSource(this.toDesignX((double)var2), this.toDesignY((double)var3))) {
         var1.renderTooltip(
            this.font,
            java.util.List.of(
               Component.translatable("gui.magicstorage.craft.source.line1").getVisualOrderText(),
               Component.translatable("gui.magicstorage.craft.source.line2").getVisualOrderText()
            ),
            var2,
            var3
         );
         return;
      }

      if (this.isOverSmeltInfo(this.toDesignX((double)var2), this.toDesignY((double)var3))) {
         var1.renderTooltip(
            this.font,
            java.util.List.of(
               Component.translatable("gui.magicstorage.smelt.info.types", new Object[]{((AbstractStorageMenu)this.menu).getSmeltTypes()})
                  .getVisualOrderText(),
               Component.translatable("gui.magicstorage.smelt.info.lanes", new Object[]{((AbstractStorageMenu)this.menu).getLanes()})
                  .getVisualOrderText(),
               Component.translatable("gui.magicstorage.smelt.info.speed", new Object[]{((AbstractStorageMenu)this.menu).getSpeedPercent()})
                  .getVisualOrderText()
            ),
            var2,
            var3
         );
         return;
      }

      if (this.hoveredSlot != null && !this.hoveredSlot.isActive()) {
         this.hoveredSlot = null;
      }

      super.renderTooltip(var1, var2, var3);
   }
}
