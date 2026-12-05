package com.arena.magicstorage.compat.emi;

import com.arena.magicstorage.MagicStorage;
import com.arena.magicstorage.client.AbstractStorageScreen;
import com.arena.magicstorage.menu.AbstractStorageMenu;
import com.arena.magicstorage.network.CraftFillPayload;
import dev.emi.emi.api.recipe.EmiRecipe;
import dev.emi.emi.api.recipe.VanillaEmiRecipeCategories;
import dev.emi.emi.api.recipe.handler.EmiCraftContext;
import dev.emi.emi.api.recipe.handler.EmiRecipeHandler;
import dev.emi.emi.api.stack.EmiStack;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.gui.screens.inventory.AbstractContainerScreen;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.neoforged.neoforge.network.PacketDistributor;

/**
 * EMI recipe handler for the storage terminal. EMI keeps its own crafting-station logic, so the
 * terminal simply forwards the recipe id to the server and lets it pull the ingredients out of the
 * network - the player does not need to carry anything in the inventory.
 */
public class TerminalEmiHandler<T extends AbstractStorageMenu> implements EmiRecipeHandler<T> {
   @Override
   public dev.emi.emi.api.recipe.EmiPlayerInventory getInventory(AbstractContainerScreen<T> var1) {
      List<EmiStack> var2 = new ArrayList<>();
      T var3 = var1.getMenu();

      for (int var4 = 0; var4 < var3.getViewSlotCount(); var4++) {
         ItemStack var5 = var3.slots.get(var4).getItem();
         if (!var5.isEmpty()) {
            var2.add(EmiStack.of(var5));
         }
      }

      for (int var6 = var3.getPlayerSlotStart(); var6 < var3.slots.size(); var6++) {
         ItemStack var7 = var3.slots.get(var6).getItem();
         if (!var7.isEmpty()) {
            var2.add(EmiStack.of(var7));
         }
      }

      return new dev.emi.emi.api.recipe.EmiPlayerInventory(var2);
   }

   @Override
   public boolean supportsRecipe(EmiRecipe var1) {
      return var1 != null && var1.getCategory() == VanillaEmiRecipeCategories.CRAFTING && var1.getId() != null;
   }

   /** The ingredient check happens on the server, which is the only side that sees the network. */
   @Override
   public boolean canCraft(EmiRecipe var1, EmiCraftContext<T> var2) {
      return true;
   }

   @Override
   public boolean craft(EmiRecipe var1, EmiCraftContext<T> var2) {
      ResourceLocation var3 = var1.getId();
      if (var3 == null) {
         return false;
      }

      ItemStack var5 = var1.getOutputs().isEmpty() ? ItemStack.EMPTY : var1.getOutputs().get(0).getItemStack();
      MagicStorage.LOGGER.info("[magicstorage] EMI transfer request: recipe={} result={}", var3, var5);
      if (var2.getScreen() instanceof AbstractStorageScreen var4) {
         var4.requestCraftFill(var3, var5);
      } else {
         PacketDistributor.sendToServer(new CraftFillPayload(var2.getScreenHandler().containerId, var3, var5));
      }

      return true;
   }
}
