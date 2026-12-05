package com.arena.magicstorage.compat.emi;

import com.arena.magicstorage.MagicStorage;
import com.arena.magicstorage.menu.CraftingAccessMenu;
import com.arena.magicstorage.menu.SmeltingAccessMenu;
import com.arena.magicstorage.menu.StorageAccessMenu;
import com.arena.magicstorage.registry.ModMenus;
import dev.emi.emi.api.EmiEntrypoint;
import dev.emi.emi.api.EmiPlugin;
import dev.emi.emi.api.EmiRegistry;

/**
 * EMI bridge: the plus button of a crafting recipe fills the terminal grid straight from the
 * storage network. Loaded by EMI only, so the mod still starts without EMI installed.
 */
@EmiEntrypoint
public class MagicStorageEmiPlugin implements EmiPlugin {
   public MagicStorageEmiPlugin() {
      MagicStorage.LOGGER.info("[magicstorage] EMI found, storage terminal plugin instantiated");
   }

   @Override
   public void register(EmiRegistry var1) {
      var1.addRecipeHandler(ModMenus.CRAFTING_ACCESS.get(), new TerminalEmiHandler<CraftingAccessMenu>());
      var1.addRecipeHandler(ModMenus.STORAGE_ACCESS.get(), new TerminalEmiHandler<StorageAccessMenu>());
      var1.addRecipeHandler(ModMenus.SMELTING_ACCESS.get(), new TerminalEmiHandler<SmeltingAccessMenu>());
      MagicStorage.LOGGER.info("[magicstorage] registered EMI crafting handlers (plus button fills the grid from the network)");
   }
}
