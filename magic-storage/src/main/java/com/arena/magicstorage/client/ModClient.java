package com.arena.magicstorage.client;

import com.arena.magicstorage.registry.ModMenus;
import net.minecraft.world.inventory.MenuType;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.fml.common.EventBusSubscriber;
import net.neoforged.fml.common.EventBusSubscriber.Bus;
import net.neoforged.neoforge.client.event.RegisterMenuScreensEvent;

@EventBusSubscriber(
   modid = "magicstorage",
   bus = Bus.MOD,
   value = {Dist.CLIENT}
)
public final class ModClient {
   private ModClient() {
   }

   @SubscribeEvent
   public static void registerScreens(RegisterMenuScreensEvent var0) {
      var0.register((MenuType)ModMenus.STORAGE_ACCESS.get(), StorageAccessScreen::new);
      var0.register((MenuType)ModMenus.CRAFTING_ACCESS.get(), CraftingAccessScreen::new);
      var0.register((MenuType)ModMenus.SMELTING_ACCESS.get(), SmeltingAccessScreen::new);
   }
}
