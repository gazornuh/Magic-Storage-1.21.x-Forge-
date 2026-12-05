#!/usr/bin/env python3
"""1.10.4: a genuinely wider layout - more squares, roomier buttons, wider base.

Nothing here touches the player's scale setting: the design grid itself gets wider and taller.
"""
import re
import sys

BASE = 'src/main/java/com/arena/magicstorage/'


def patch(path, pairs):
    with open(path, encoding='utf-8') as fh:
        text = fh.read()
    for old, new in pairs:
        if old not in text:
            if new in text:
                continue
            sys.exit('MISSING in %s: %r' % (path, old[:100]))
        text = text.replace(old, new, 1)
    with open(path, 'w', encoding='utf-8') as fh:
        fh.write(text)


menu = BASE + 'menu/AbstractStorageMenu.java'
patch(menu, [
# --- the design grid: eleven squares per row, twenty pixels apart, wider window
('   public static final int COLUMNS = 9;',
 '   public static final int COLUMNS = 11;\n   /** distance between two squares, in design pixels */\n   public static final int SLOT = 20;'),
('''   public static final int WIDTH = 176;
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
   public static final int BUTTON_HEIGHT = 12;''',
 '''   public static final int WIDTH = 236;
   public static final int TITLE_Y = 8;
   public static final int SETTINGS_Y = 6;
   public static final int TAB_ROW_Y = 22;
   public static final int SEARCH_Y = 42;
   public static final int SEARCH_X = 8;
   public static final int SEARCH_WIDTH = 132;
   public static final int SEARCH_HEIGHT = 14;
   public static final int SORT_X = 148;
   public static final int SORT_WIDTH = 40;
   public static final int PAGE_PREV_X = 196;
   public static final int PAGE_NEXT_X = 214;
   public static final int NAV_WIDTH = 14;
   public static final int CATEGORY_TOP = 64;
   public static final int CATEGORY_ROW_STEP = 20;
   public static final int CATEGORY_ROWS = 3;
   public static final int CATEGORY_HEIGHT = 14;
   public static final int CATEGORY_GAP = 6;
   public static final int CATEGORY_INSET = 8;
   public static final int BAR_Y = 122;
   public static final int VIEW_TOP = 128;
   public static final int DEPOSIT_X = 8;
   public static final int DEPOSIT_WIDTH = 84;
   public static final int MERGE_X = 98;
   public static final int MERGE_WIDTH = 34;
   public static final int CRAFT_LEFT = 8;
   public static final int CRAFT_TOP = VIEW_TOP;
   public static final int CRAFT_ARROW_X = 96;
   public static final int CRAFT_ARROW_WIDTH = 60;
   public static final int CRAFT_RESULT_X = 200;
   public static final int CRAFT_RESULT_Y = VIEW_TOP + 20;
   public static final int SMELT_TYPES = 4;
   public static final int SMELT_INPUT_X = 8;
   public static final int SMELT_INPUT_Y = VIEW_TOP + 8;
   public static final int SMELT_INPUT_STEP = SLOT;
   public static final int SMELT_BAR_Y = VIEW_TOP + 28;
   public static final int SMELT_FUEL_X = 8;
   public static final int SMELT_FUEL_Y = VIEW_TOP + 36;
   public static final int SMELT_RESULT_X = 200;
   public static final int SMELT_RESULT_Y = VIEW_TOP + 10;
   public static final int SMELT_ARROW_X = 100;
   public static final int SMELT_ARROW_Y = VIEW_TOP + 12;
   public static final int SMELT_ARROW_WIDTH = 60;
   public static final int SMELT_ARROW_HEIGHT = 8;
   public static final int BUTTON_HEIGHT = 14;'''),
# --- squares of the storage page
('         for (int var11 = 0; var11 < 9; var11++) {\n'
 '            this.addSlot(new AbstractStorageMenu.ModeSlot(this, 0, this.view, var9++, 8 + 18 * var11, VIEW_TOP + 18 * var10));',
 '         for (int var11 = 0; var11 < COLUMNS; var11++) {\n'
 '            this.addSlot(new AbstractStorageMenu.ModeSlot(this, 0, this.view, var9++, 8 + SLOT * var11, VIEW_TOP + SLOT * var10));'),
# --- crafting grid
('            this.addSlot(new AbstractStorageMenu.ModeSlot(this, 1, this.craftContainer, var13 + var12 * 3, CRAFT_LEFT + 18 * var13, CRAFT_TOP + 18 * var12));',
 '            this.addSlot(new AbstractStorageMenu.ModeSlot(this, 1, this.craftContainer, var13 + var12 * 3, CRAFT_LEFT + SLOT * var13, CRAFT_TOP + SLOT * var12));'),
# --- player inventory, centred in the wider window
('''   protected void addPlayerSlots(int var1) {
      for (int var2 = 0; var2 < 3; var2++) {
         for (int var3 = 0; var3 < 9; var3++) {
            this.addSlot(new AbstractStorageMenu.ModeSlot(this, -1, this.inventory, var3 + var2 * 9 + 9, 8 + 18 * var3, var1 + 18 * var2));
         }
      }

      for (int var4 = 0; var4 < 9; var4++) {
         this.addSlot(new AbstractStorageMenu.ModeSlot(this, -1, this.inventory, var4, 8 + 18 * var4, var1 + 58));
      }
   }''',
 '''   protected void addPlayerSlots(int var1) {
      int var5 = (WIDTH - 9 * SLOT) / 2;

      for (int var2 = 0; var2 < 3; var2++) {
         for (int var3 = 0; var3 < 9; var3++) {
            this.addSlot(new AbstractStorageMenu.ModeSlot(this, -1, this.inventory, var3 + var2 * 9 + 9, var5 + SLOT * var3, var1 + SLOT * var2));
         }
      }

      for (int var4 = 0; var4 < 9; var4++) {
         this.addSlot(new AbstractStorageMenu.ModeSlot(this, -1, this.inventory, var4, var5 + SLOT * var4, var1 + SLOT * 3 + 4));
      }
   }'''),
# --- the space between the page and the pocket
('      return VIEW_TOP + 18 * this.rows + 6;', '      return VIEW_TOP + SLOT * this.rows + 8;'),
('      return this.getDepositRowY() + 28;', '      return this.getDepositRowY() + 32;'),
('      return this.getPlayerTop() + 82;', '      return this.getPlayerTop() + 88;'),
# --- favourites cover a whole page
('      return var1 >= 0 && var1 < 54 && (this.favorites & 1L << var1) != 0L;',
 '      return var1 >= 0 && var1 < 64 && (this.favorites & 1L << var1) != 0L;'),
])

# page size follows the number of columns
patch(BASE + 'storage/StorageViewContainer.java', [
('      this.columns = 9;', '      this.columns = 11;'),
])

# five rows of storage in the crafting and smelting terminals instead of three
for name in ('CraftingAccessMenu', 'SmeltingAccessMenu'):
    patch(BASE + 'menu/%s.java' % name, [
    ('var4, 3, var5, var6);', 'var4, 5, var5, var6);'),
    ])

# ------------------------------------------------------------------- the screen
screen = BASE + 'client/AbstractStorageScreen.java'
patch(screen, [
# the layout is no longer scaled up, it is simply bigger
('''   /**
    * The window is drawn larger than its own design grid. This is not a player setting: the
    * setting only multiplies it, so the interface is big out of the box and 100% in the settings
    * still means the roomy layout.
    */
   private static final float LAYOUT_GROWTH = 1.3F;

   private float computeUiScale() {
      float var1 = this.settings.uiScaleFactor() * LAYOUT_GROWTH;''',
 '''   private float computeUiScale() {
      float var1 = this.settings.uiScaleFactor();'''),
# roomier tabs
('   private static final int TAB_STEP = 55;\n   private static final int TAB_WIDTH = 50;',
 '   private static final int TAB_STEP = 72;\n   private static final int TAB_WIDTH = 66;'),
('            this.leftPos + 8 + var3 * TAB_STEP, var7, TAB_WIDTH, 12, this.tabLabel(var4), var2x -> this.selectTab(var4), this::theme',
 '            this.leftPos + 8 + var3 * TAB_STEP, var7, TAB_WIDTH, AbstractStorageMenu.BUTTON_HEIGHT, this.tabLabel(var4), var2x -> this.selectTab(var4), this::theme'),
# the settings button sits in the top right corner of the wider window
('''            var1 + 112,
            var2 + AbstractStorageMenu.SETTINGS_Y,
            56,
            12,''',
 '''            var1 + this.imageWidth - 64,
            var2 + AbstractStorageMenu.SETTINGS_Y,
            56,
            AbstractStorageMenu.BUTTON_HEIGHT,'''),
('new ThemedButton(var1 + AbstractStorageMenu.SORT_X, var3, AbstractStorageMenu.SORT_WIDTH, 12,',
 'new ThemedButton(var1 + AbstractStorageMenu.SORT_X, var3, AbstractStorageMenu.SORT_WIDTH, AbstractStorageMenu.BUTTON_HEIGHT,'),
('new ThemedButton(var1 + AbstractStorageMenu.PAGE_PREV_X, var3, AbstractStorageMenu.NAV_WIDTH, 12,',
 'new ThemedButton(var1 + AbstractStorageMenu.PAGE_PREV_X, var3, AbstractStorageMenu.NAV_WIDTH, AbstractStorageMenu.BUTTON_HEIGHT,'),
('new ThemedButton(var1 + AbstractStorageMenu.PAGE_NEXT_X, var3, AbstractStorageMenu.NAV_WIDTH, 12,',
 'new ThemedButton(var1 + AbstractStorageMenu.PAGE_NEXT_X, var3, AbstractStorageMenu.NAV_WIDTH, AbstractStorageMenu.BUTTON_HEIGHT,'),
('var1 + AbstractStorageMenu.MERGE_X, var4, AbstractStorageMenu.MERGE_WIDTH, 12,',
 'var1 + AbstractStorageMenu.MERGE_X, var4, AbstractStorageMenu.MERGE_WIDTH, AbstractStorageMenu.BUTTON_HEIGHT,'),
# the line under the tabs follows the taller tab row
('var1.fill(var6 + 6, var7 + AbstractStorageMenu.TAB_ROW_Y + 16, var6 + this.imageWidth - 6, var7 + AbstractStorageMenu.TAB_ROW_Y + 17, var5.fieldBorder());',
 'var1.fill(var6 + 6, var7 + AbstractStorageMenu.TAB_ROW_Y + 18, var6 + this.imageWidth - 6, var7 + AbstractStorageMenu.TAB_ROW_Y + 19, var5.fieldBorder());'),
# hints under the crafting grid move with it
('var4 + AbstractStorageMenu.CRAFT_TOP + 62', 'var4 + AbstractStorageMenu.CRAFT_TOP + 68'),
('var4 + AbstractStorageMenu.CRAFT_TOP + 74', 'var4 + AbstractStorageMenu.CRAFT_TOP + 80'),
('var4 + AbstractStorageMenu.CRAFT_TOP + 85', 'var4 + AbstractStorageMenu.CRAFT_TOP + 91'),
('protected static final int CRAFT_SOURCE_Y = AbstractStorageMenu.CRAFT_TOP + 40;',
 'protected static final int CRAFT_SOURCE_Y = AbstractStorageMenu.CRAFT_TOP + 46;'),
# the empty page message stays centred in the taller grid
('var6 + AbstractStorageMenu.VIEW_TOP + ((AbstractStorageMenu)this.menu).getRows() * 18 / 2 - 4',
 'var6 + AbstractStorageMenu.VIEW_TOP + ((AbstractStorageMenu)this.menu).getRows() * AbstractStorageMenu.SLOT / 2 - 4'),
])

# settings: favourites cover a whole page
patch(BASE + 'client/ClientSettings.java', [
('      return var1 >= 0 && var1 < 54 && (this.favorites() & 1L << var1) != 0L;',
 '      return var1 >= 0 && var1 < 64 && (this.favorites() & 1L << var1) != 0L;'),
('      if (var1 >= 0 && var1 < 54) {', '      if (var1 >= 0 && var1 < 64) {'),
])

with open('gradle.properties', encoding='utf-8') as fh:
    props = fh.read()
props = re.sub(r'(?m)^mod_version=.*$', 'mod_version=1.10.4', props)
with open('gradle.properties', 'w', encoding='utf-8') as fh:
    fh.write(props)
print('layout patched to 1.10.4')
