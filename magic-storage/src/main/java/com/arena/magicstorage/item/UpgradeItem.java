package com.arena.magicstorage.item;

import com.arena.magicstorage.Config;
import java.util.List;
import net.minecraft.ChatFormatting;
import net.minecraft.network.chat.Component;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.Item.TooltipContext;

/** Network upgrade that is applied by right-clicking the Storage Heart. */
public class UpgradeItem extends Item {
   public enum Kind {
      STORAGE("storage_upgrade"),
      MULTI_SMELT("multi_smelt_upgrade"),
      MULTI_COOK("multi_cook_upgrade"),
      SMELT_SPEED("smelt_speed_upgrade");

      private final String key;

      Kind(String var3) {
         this.key = var3;
      }

      public String key() {
         return this.key;
      }
   }

   private final Kind kind;

   public UpgradeItem(Properties var1, Kind var2) {
      super(var1);
      this.kind = var2;
   }

   public Kind kind() {
      return this.kind;
   }

   public void appendHoverText(ItemStack var1, TooltipContext var2, List<Component> var3, TooltipFlag var4) {
      Object[] var5 = switch (this.kind) {
         case STORAGE -> new Object[]{Config.upgradeSlots()};
         case MULTI_SMELT -> new Object[]{Config.maxSmeltLanes()};
         case MULTI_COOK -> new Object[]{Config.maxSmeltTypes()};
         case SMELT_SPEED -> new Object[]{Config.smeltingSpeedPercent()};
      };
      var3.add(Component.translatable("tooltip.magicstorage." + this.kind.key(), var5).withStyle(ChatFormatting.GRAY));
      var3.add(Component.translatable("tooltip.magicstorage.upgrade.hint").withStyle(ChatFormatting.DARK_GRAY));
   }
}
