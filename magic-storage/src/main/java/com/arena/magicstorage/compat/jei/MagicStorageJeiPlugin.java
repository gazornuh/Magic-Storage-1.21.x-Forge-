package com.arena.magicstorage.compat.jei;

import com.arena.magicstorage.MagicStorage;
import com.arena.magicstorage.menu.CraftingAccessMenu;
import com.arena.magicstorage.menu.SmeltingAccessMenu;
import com.arena.magicstorage.menu.StorageAccessMenu;
import mezz.jei.api.IModPlugin;
import mezz.jei.api.JeiPlugin;
import mezz.jei.api.constants.RecipeTypes;
import mezz.jei.api.registration.IRecipeTransferRegistration;
import net.minecraft.resources.ResourceLocation;

/**
 * JEI bridge. Loaded by JEI only, so the mod still starts without JEI installed.
 */
@JeiPlugin
public class MagicStorageJeiPlugin implements IModPlugin {
   private static final ResourceLocation UID = ResourceLocation.fromNamespaceAndPath(MagicStorage.MODID, "crafting_transfer");

   public MagicStorageJeiPlugin() {
      MagicStorage.LOGGER.info("[magicstorage] JEI found, storage terminal plugin instantiated");
   }

   @Override
   public ResourceLocation getPluginUid() {
      return UID;
   }

   @Override
   public void registerRecipeTransferHandlers(IRecipeTransferRegistration var1) {
      // JEI looks handlers up by the exact menu class, so every terminal window gets its own
      var1.addRecipeTransferHandler(new CraftingTransferHandler(StorageAccessMenu.class), RecipeTypes.CRAFTING);
      var1.addRecipeTransferHandler(new CraftingTransferHandler(CraftingAccessMenu.class), RecipeTypes.CRAFTING);
      var1.addRecipeTransferHandler(new CraftingTransferHandler(SmeltingAccessMenu.class), RecipeTypes.CRAFTING);
      MagicStorage.LOGGER.info("[magicstorage] registered JEI crafting transfer handlers (plus button fills the grid from the network)");
   }
}
