package com.arena.magicstorage.registry;

import java.util.function.Supplier;
import net.minecraft.core.GlobalPos;
import net.minecraft.core.component.DataComponentType;
import net.neoforged.neoforge.registries.DeferredRegister;
import net.neoforged.neoforge.registries.DeferredRegister.DataComponents;

public final class ModDataComponents {
   public static final DataComponents DATA_COMPONENTS = DeferredRegister.createDataComponents("magicstorage");
   public static final Supplier<DataComponentType<GlobalPos>> LINKED_POS = DATA_COMPONENTS.registerComponentType(
      "linked_pos", var0 -> var0.persistent(GlobalPos.CODEC).networkSynchronized(GlobalPos.STREAM_CODEC).cacheEncoding()
   );

   private ModDataComponents() {
   }
}
