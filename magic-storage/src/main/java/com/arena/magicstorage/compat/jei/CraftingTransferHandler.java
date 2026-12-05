package com.arena.magicstorage.compat.jei;

import com.arena.magicstorage.client.AbstractStorageScreen;
import com.arena.magicstorage.menu.AbstractStorageMenu;
import com.arena.magicstorage.network.CraftFillPayload;
import java.util.List;
import java.util.Optional;
import com.arena.magicstorage.MagicStorage;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.gui.ingredient.IRecipeSlotsView;
import mezz.jei.api.recipe.RecipeType;
import mezz.jei.api.recipe.transfer.IRecipeTransferError;
import mezz.jei.api.recipe.transfer.IRecipeTransferHandler;
import net.minecraft.client.Minecraft;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.inventory.MenuType;
import net.minecraft.world.inventory.Slot;
import net.minecraft.world.item.crafting.CraftingRecipe;
import net.minecraft.world.item.crafting.RecipeHolder;
import net.neoforged.neoforge.network.PacketDistributor;
import org.jetbrains.annotations.Nullable;

/**
 * Makes JEI's plus button work for the storage terminal: instead of shuffling items around the
 * player inventory (the terminal keeps everything in the network) the ingredients are requested
 * from the server, which pulls them straight out of storage into the grid.
 */
public class CraftingTransferHandler implements IRecipeTransferHandler<AbstractStorageMenu, RecipeHolder<CraftingRecipe>> {
   private final Class<? extends AbstractStorageMenu> containerClass;

   public CraftingTransferHandler(Class<? extends AbstractStorageMenu> var1) {
      this.containerClass = var1;
   }

   @Override
   public Class<? extends AbstractStorageMenu> getContainerClass() {
      return this.containerClass;
   }

   @Override
   public Optional<MenuType<AbstractStorageMenu>> getMenuType() {
      return Optional.empty();
   }

   @Override
   public RecipeType<RecipeHolder<CraftingRecipe>> getRecipeType() {
      return RecipeTypes.CRAFTING;
   }

   @Override
   public @Nullable IRecipeTransferError transferRecipe(
      AbstractStorageMenu var1,
      RecipeHolder<CraftingRecipe> var2,
      IRecipeSlotsView var3,
      Player var4,
      boolean var5,
      boolean var6
   ) {
      if (!var6) {
         return null;
      }

      ResourceLocation var7 = var2.id();
      ItemStack var9 = var2.value().getResultItem(var4.level().registryAccess());
      MagicStorage.LOGGER.info("[magicstorage] JEI transfer request: recipe={} result={}", var7, var9);
      if (Minecraft.getInstance().screen instanceof AbstractStorageScreen var8) {
         var8.requestCraftFill(var7, var9);
      } else {
         PacketDistributor.sendToServer(new CraftFillPayload(var1.containerId, var7, var9));
      }

      return null;
   }

   /** Recipe slots JEI may highlight while the player hovers the plus button. */
   public static List<Slot> gridSlots(AbstractStorageMenu var0) {
      return var0.getCraftGridSlots();
   }
}
