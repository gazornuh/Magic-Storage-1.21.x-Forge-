package com.arena.magicstorage;

import net.neoforged.neoforge.common.ModConfigSpec;
import net.neoforged.neoforge.common.ModConfigSpec.BooleanValue;
import net.neoforged.neoforge.common.ModConfigSpec.Builder;
import net.neoforged.neoforge.common.ModConfigSpec.ConfigValue;
import net.neoforged.neoforge.common.ModConfigSpec.DoubleValue;
import net.neoforged.neoforge.common.ModConfigSpec.IntValue;

public final class Config {
   public static final ModConfigSpec SPEC;
   public static final IntValue SLOTS_PER_UNIT;
   public static final IntValue HEART_BASE_SLOTS;
   public static final IntValue UPGRADE_SLOTS;
   public static final DoubleValue ACCESS_RANGE;
   public static final IntValue MAX_NETWORK_BLOCKS;
   public static final BooleanValue ALLOW_REMOTE_ANYWHERE;
   public static final IntValue SMELT_TIME_TICKS;
   public static final IntValue MAX_SMELT_LANES;
   public static final IntValue MAX_SMELT_TYPES;
   public static final IntValue SMELTING_SPEED_PERCENT;
   public static final IntValue MAX_SMELT_SPEED_LEVELS;

   private Config() {
   }

   public static int slotsPerUnit() {
      return read(SLOTS_PER_UNIT);
   }

   public static int heartBaseSlots() {
      return read(HEART_BASE_SLOTS);
   }

   public static int upgradeSlots() {
      return read(UPGRADE_SLOTS);
   }

   public static double accessRange() {
      return read(ACCESS_RANGE);
   }

   public static int maxNetworkBlocks() {
      return read(MAX_NETWORK_BLOCKS);
   }

   public static int smeltTimeTicks() {
      return read(SMELT_TIME_TICKS);
   }

   public static int maxSmeltLanes() {
      return read(MAX_SMELT_LANES);
   }

   public static int maxSmeltTypes() {
      return read(MAX_SMELT_TYPES);
   }

   public static int smeltingSpeedPercent() {
      return read(SMELTING_SPEED_PERCENT);
   }

   public static int maxSmeltSpeedLevels() {
      return read(MAX_SMELT_SPEED_LEVELS);
   }

   public static boolean remoteAccessAnywhere() {
      return read(ALLOW_REMOTE_ANYWHERE);
   }

   private static <T> T read(ConfigValue<T> var0) {
      try {
         return (T)var0.get();
      } catch (IllegalStateException var2) {
         return (T)var0.getDefault();
      }
   }

   static {
      Builder var0 = new Builder();
      var0.comment("Storage network settings").push("storage");
      SLOTS_PER_UNIT = var0.comment("How many item slots a single Storage Unit adds to the network.").defineInRange("slots_per_unit", 128, 1, 8192);
      HEART_BASE_SLOTS = var0.comment("Slots provided by the Storage Heart itself (so a lone heart works).").defineInRange("heart_base_slots", 32, 0, 8192);
      UPGRADE_SLOTS = var0.comment("How many slots one Storage Upgrade adds to the heart.").defineInRange("upgrade_slots", 128, 1, 8192);
      ACCESS_RANGE = var0.comment("Maximum distance (in blocks) between a player and an access point.").defineInRange("access_range", 8.0, 3.0, 64.0);
      MAX_NETWORK_BLOCKS = var0.comment("Safety limit for the network scan (blocks visited per lookup).").defineInRange("max_network_blocks", 2048, 64, 16384);
      ALLOW_REMOTE_ANYWHERE = var0.comment(
            new String[]{"Allow the Remote Access terminal to work in the whole dimension.", "Set to false to keep it limited by access_range as well."}
         )
         .define("remote_access_anywhere", true);
      var0.pop();
      var0.comment("Combined crafting station: smelting").push("smelting");
      SMELT_TIME_TICKS = var0.comment("Ticks needed to smelt a single item in the Smelting Access (vanilla furnace: 200).")
         .defineInRange("smelt_time_ticks", 160, 20, 2000);
      MAX_SMELT_LANES = var0.comment("Hard limit for parallel smelting (Multi Furnace upgrades installed in the network).")
         .defineInRange("max_smelt_lanes", 4, 1, 4);
      MAX_SMELT_TYPES = var0.comment("Hard limit for simultaneous item types (Multi Smelting upgrades installed in the network).")
         .defineInRange("max_smelt_types", 4, 1, 4);
      SMELTING_SPEED_PERCENT = var0.comment("Extra smelting speed per Smelting Speed upgrade, in percent.")
         .defineInRange("smelting_speed_percent", 25, 5, 100);
      MAX_SMELT_SPEED_LEVELS = var0.comment("How many Smelting Speed upgrades the heart accepts.")
         .defineInRange("max_smelt_speed_levels", 4, 1, 10);
      var0.pop();
      SPEC = var0.build();
   }
}
