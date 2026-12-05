package com.arena.magicstorage.storage;

import net.minecraft.core.component.DataComponents;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.ItemTags;
import net.minecraft.world.item.AnimalArmorItem;
import net.minecraft.world.item.ArmorItem;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.BrushItem;
import net.minecraft.world.item.DiggerItem;
import net.minecraft.world.item.ElytraItem;
import net.minecraft.world.item.ShieldItem;
import net.minecraft.world.item.BowItem;
import net.minecraft.world.item.CrossbowItem;
import net.minecraft.world.item.FishingRodItem;
import net.minecraft.world.item.FlintAndSteelItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.MaceItem;
import net.minecraft.world.item.PotionItem;
import net.minecraft.world.item.ShearsItem;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.TridentItem;
import net.minecraft.tags.TagKey;

/**
 * Filter for the storage tab. Classification is tag and component based, so modded items land
 * in the right bucket without any per-mod code:
 * food uses the food component, armour the equippable component, weapons and tools the vanilla
 * item tags plus the {@code c:tools/*} conventions, materials the {@code c:ingots/gems/...} tags.
 */
public enum ItemCategory {
   ALL("all"),
   WEAPON("weapon"),
   ARMOR("armor"),
   FOOD("food"),
   POTION("potion"),
   TOOL("tool"),
   BLOCK("block"),
   MATERIAL("material"),
   MISC("misc");

   private static final TagKey<Item> C_INGOTS = common("ingots");
   private static final TagKey<Item> C_NUGGETS = common("nuggets");
   private static final TagKey<Item> C_RAW = common("raw_materials");
   private static final TagKey<Item> C_GEMS = common("gems");
   private static final TagKey<Item> C_DUSTS = common("dusts");
   private static final TagKey<Item> C_RODS = common("rods");
   private static final TagKey<Item> C_ORES = common("ores");
   private static final TagKey<Item> C_TOOLS_BOW = common("tools/bow");
   private static final TagKey<Item> C_TOOLS_CROSSBOW = common("tools/crossbow");
   private static final TagKey<Item> C_TOOLS_MACE = common("tools/mace");
   private static final TagKey<Item> C_TOOLS_SPEAR = common("tools/spear");
   private static final TagKey<Item> C_TOOLS_FISHING_ROD = common("tools/fishing_rod");
   private static final TagKey<Item> C_TOOLS_SHEARS = common("tools/shears");
   private static final TagKey<Item> C_TOOLS_IGNITER = common("tools/igniter");
   private static final TagKey<Item> C_TOOLS_WRENCH = common("tools/wrench");
   private static final TagKey<Item> C_TOOLS_BRUSH = common("tools/brush");
   private static final TagKey<Item> C_TOOLS_SHIELD = common("tools/shield");
   private final String key;

   private static TagKey<Item> common(String var0) {
      return TagKey.create(Registries.ITEM, ResourceLocation.fromNamespaceAndPath("c", var0));
   }

   ItemCategory(String var3) {
      this.key = var3;
   }

   public String translationKey() {
      return "gui.magicstorage.category." + this.key;
   }

   public static ItemCategory byIndex(int var0) {
      ItemCategory[] var1 = values();
      return var0 >= 0 && var0 < var1.length ? var1[var0] : ALL;
   }

   public boolean test(ItemStack var1) {
      if (var1.isEmpty()) {
         return false;
      } else if (this == ALL) {
         return true;
      } else {
         Item var2 = var1.getItem();
         return switch (this) {
            case POTION -> var2 instanceof PotionItem || var1.has(DataComponents.POTION_CONTENTS);
            case WEAPON -> var2 instanceof SwordItem
               || var2 instanceof BowItem
               || var2 instanceof CrossbowItem
               || var2 instanceof TridentItem
               || var2 instanceof MaceItem
               || var1.is(ItemTags.SWORDS)
               || var1.is(C_TOOLS_BOW)
               || var1.is(C_TOOLS_CROSSBOW)
               || var1.is(C_TOOLS_MACE)
               || var1.is(C_TOOLS_SPEAR);
            case ARMOR -> isArmor(var1);
            case TOOL -> var2 instanceof DiggerItem
               || var2 instanceof ShearsItem
               || var2 instanceof FishingRodItem
               || var2 instanceof FlintAndSteelItem
               || var2 instanceof BrushItem
               || var1.is(ItemTags.PICKAXES)
               || var1.is(ItemTags.SHOVELS)
               || var1.is(ItemTags.HOES)
               || var1.is(ItemTags.AXES)
               || var1.is(C_TOOLS_FISHING_ROD)
               || var1.is(C_TOOLS_SHEARS)
               || var1.is(C_TOOLS_IGNITER)
               || var1.is(C_TOOLS_WRENCH)
               || var1.is(C_TOOLS_BRUSH);
            case FOOD -> var1.has(DataComponents.FOOD);
            case MATERIAL -> isMaterial(var1);
            case BLOCK -> var2 instanceof BlockItem;
            // "Misc" is whatever no other bucket claims - books, enchanted books, name tags and every
            // modded oddity. It used to always be empty because it answered "false".
            case MISC -> classify(var1) == MISC;
            default -> false;
         };
      }
   }

   private static boolean isArmor(ItemStack var0) {
      Item var1 = var0.getItem();
      if (var1 instanceof ArmorItem || var1 instanceof ElytraItem || var1 instanceof AnimalArmorItem || var1 instanceof ShieldItem) {
         return true;
      } else {
         return var0.is(ItemTags.TRIMMABLE_ARMOR)
            || var0.is(ItemTags.HEAD_ARMOR)
            || var0.is(ItemTags.CHEST_ARMOR)
            || var0.is(ItemTags.LEG_ARMOR)
            || var0.is(ItemTags.FOOT_ARMOR)
            || var0.is(C_TOOLS_SHIELD);
      }
   }

   private static boolean isMaterial(ItemStack var0) {
      return var0.is(C_INGOTS)
         || var0.is(C_NUGGETS)
         || var0.is(C_RAW)
         || var0.is(C_GEMS)
         || var0.is(C_DUSTS)
         || var0.is(C_RODS)
         || var0.is(C_ORES);
   }

   /** True when the stack passes the filter and matches the free text query. */
   public boolean matches(ItemStack var1, String var2) {
      return this.test(var1) && StorageViewContainer.matches(var1, var2);
   }

   /** Items that fit no other bucket, so nothing ever disappears from the category tabs. */
   public static ItemCategory classify(ItemStack var0) {
      for (ItemCategory var4 : values()) {
         if (var4 != ALL && var4 != MISC && var4.test(var0)) {
            return var4;
         }
      }

      return MISC;
   }
}
