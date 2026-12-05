package com.arena.magicstorage.storage;

import net.minecraft.network.chat.Component;

public enum SortMode {
   NAME("name"),
   COUNT("count"),
   MOD("mod");

   private final String key;

   private SortMode(String nullxx) {
      this.key = nullxx;
   }

   public String getKey() {
      return this.key;
   }

   public Component getTooltip() {
      return Component.translatable("gui.magicstorage.sort." + this.key);
   }

   public SortMode next() {
      SortMode[] var1 = values();
      return var1[(this.ordinal() + 1) % var1.length];
   }

   public static SortMode byIndex(int var0) {
      SortMode[] var1 = values();
      return var0 >= 0 && var0 < var1.length ? var1[var0] : NAME;
   }
}
