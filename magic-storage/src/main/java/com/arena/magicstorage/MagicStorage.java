package com.arena.magicstorage;

import com.arena.magicstorage.network.CraftFillPayload;
import com.arena.magicstorage.network.CraftPlacePayload;
import com.arena.magicstorage.network.CraftSplitPayload;
import com.arena.magicstorage.network.CraftRecipePayload;
import com.arena.magicstorage.network.ServerPayloadHandler;
import com.arena.magicstorage.network.StorageActionPayload;
import com.arena.magicstorage.registry.ModBlockEntities;
import com.arena.magicstorage.registry.ModBlocks;
import com.arena.magicstorage.registry.ModCreativeTab;
import com.arena.magicstorage.registry.ModDataComponents;
import com.arena.magicstorage.registry.ModItems;
import com.arena.magicstorage.registry.ModMenus;
import com.mojang.logging.LogUtils;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.neoforged.bus.api.IEventBus;
import net.neoforged.fml.ModContainer;
import net.neoforged.fml.common.Mod;
import net.neoforged.fml.config.ModConfig.Type;
import net.neoforged.neoforge.capabilities.RegisterCapabilitiesEvent;
import net.neoforged.neoforge.capabilities.Capabilities.ItemHandler;
import net.neoforged.neoforge.network.event.RegisterPayloadHandlersEvent;
import net.neoforged.neoforge.network.registration.PayloadRegistrar;
import org.slf4j.Logger;

@Mod("magicstorage")
public final class MagicStorage {
   public static final String MODID = "magicstorage";
   public static final Logger LOGGER = LogUtils.getLogger();

   public MagicStorage(IEventBus var1, ModContainer var2) {
      var2.registerConfig(Type.COMMON, Config.SPEC);
      ModBlocks.BLOCKS.register(var1);
      ModItems.ITEMS.register(var1);
      ModBlockEntities.BLOCK_ENTITIES.register(var1);
      ModMenus.MENUS.register(var1);
      ModDataComponents.DATA_COMPONENTS.register(var1);
      ModCreativeTab.TABS.register(var1);
      var1.addListener(MagicStorage::registerPayloads);
      var1.addListener(MagicStorage::registerCapabilities);
   }

   private static void registerPayloads(RegisterPayloadHandlersEvent var0) {
      PayloadRegistrar var1 = var0.registrar("1");
      var1.playToServer(StorageActionPayload.TYPE, StorageActionPayload.STREAM_CODEC, ServerPayloadHandler::handle);
      var1.playToServer(CraftFillPayload.TYPE, CraftFillPayload.STREAM_CODEC, ServerPayloadHandler::handleFill);
      var1.playToServer(CraftPlacePayload.TYPE, CraftPlacePayload.STREAM_CODEC, ServerPayloadHandler::handlePlace);
      var1.playToServer(CraftSplitPayload.TYPE, CraftSplitPayload.STREAM_CODEC, ServerPayloadHandler::handleSplit);
      var1.playToServer(CraftRecipePayload.TYPE, CraftRecipePayload.STREAM_CODEC, ServerPayloadHandler::handleRecipe);
   }

   private static void registerCapabilities(RegisterCapabilitiesEvent var0) {
      var0.registerBlockEntity(ItemHandler.BLOCK, ModBlockEntities.STORAGE_HEART.get(),
            (heart, side) -> heart.getItemHandler());
   }
}
