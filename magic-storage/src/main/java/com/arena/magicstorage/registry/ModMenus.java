package com.arena.magicstorage.registry;

import com.arena.magicstorage.menu.CraftingAccessMenu;
import com.arena.magicstorage.menu.SmeltingAccessMenu;
import com.arena.magicstorage.menu.StorageAccessMenu;
import net.minecraft.core.registries.Registries;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.neoforge.common.extensions.IMenuTypeExtension;
import net.neoforged.neoforge.registries.DeferredHolder;
import net.neoforged.neoforge.registries.DeferredRegister;

public final class ModMenus {
   public static final DeferredRegister<MenuType<?>> MENUS = DeferredRegister.create(Registries.MENU, "magicstorage");
   public static final DeferredHolder<MenuType<?>, MenuType<StorageAccessMenu>> STORAGE_ACCESS = MENUS.register(
      "storage_access", () -> IMenuTypeExtension.create((var0, var1, var2) -> StorageAccessMenu.createClient(var0, var1))
   );
   public static final DeferredHolder<MenuType<?>, MenuType<CraftingAccessMenu>> CRAFTING_ACCESS = MENUS.register(
      "crafting_access", () -> IMenuTypeExtension.create((var0, var1, var2) -> CraftingAccessMenu.createClient(var0, var1))
   );
   public static final DeferredHolder<MenuType<?>, MenuType<SmeltingAccessMenu>> SMELTING_ACCESS = MENUS.register(
      "smelting_access", () -> IMenuTypeExtension.create((var0, var1, var2) -> SmeltingAccessMenu.createClient(var0, var1))
   );

   private ModMenus() {
   }
}
