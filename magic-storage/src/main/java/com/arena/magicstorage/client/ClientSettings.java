package com.arena.magicstorage.client;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonObject;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import net.neoforged.fml.loading.FMLPaths;

public final class ClientSettings {
   private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
   private static final ClientSettings INSTANCE = new ClientSettings();
   private static final float[] SCALE_FACTORS = new float[]{0.5F, 0.67F, 0.75F, 0.85F, 1.0F, 1.15F, 1.3F, 1.5F, 1.75F, 2.0F};
   /** Steps used before 1.4.0, only needed to migrate an index stored by an older config. */
   private static final float[] LEGACY_SCALE_FACTORS = new float[]{0.75F, 0.85F, 1.0F, 1.15F, 1.3F, 1.5F};
   private static final int DEFAULT_SCALE = 4;
   private boolean loaded;
   private int theme;
   private int textStyle;
   private int uiScale = DEFAULT_SCALE;
   private boolean merge;
   private int tab;
   private int sort;
   /** Storage tab: last chosen item category (see ItemCategory). */
   private int category;
   /** Crafting tab: take ingredients from the network (true) or only from the player inventory. */
   private boolean craftFromNetwork = true;
   private long favorites;

   private ClientSettings() {
   }

   public static ClientSettings get() {
      INSTANCE.load();
      return INSTANCE;
   }

   public int theme() {
      this.load();
      return this.theme;
   }

   public void setTheme(int var1) {
      this.theme = Math.floorMod(var1, TerminalTheme.count());
      this.save();
   }

   public boolean craftFromNetwork() {
      this.load();
      return this.craftFromNetwork;
   }

   public void setCraftFromNetwork(boolean var1) {
      this.craftFromNetwork = var1;
      this.save();
   }

   public long favorites() {
      this.load();
      return this.favorites;
   }

   public boolean isFavorite(int var1) {
      return var1 >= 0 && var1 < 36 && (this.favorites() & 1L << var1) != 0L;
   }

   public long toggleFavorite(int var1) {
      if (var1 >= 0 && var1 < 36) {
         this.favorites ^= 1L << var1;
         this.save();
      }

      return this.favorites;
   }

   public int textStyle() {
      this.load();
      return this.textStyle;
   }

   public void setTextStyle(int var1) {
      this.textStyle = Math.floorMod(var1, 3);
      this.save();
   }

   public int uiScaleIndex() {
      this.load();
      return this.uiScale;
   }

   private static int nearestScaleIndex(float var0) {
      int var1 = 0;
      float var2 = Float.MAX_VALUE;

      for (int var3 = 0; var3 < SCALE_FACTORS.length; var3++) {
         float var4 = Math.abs(SCALE_FACTORS[var3] - var0);
         if (var4 < var2) {
            var2 = var4;
            var1 = var3;
         }
      }

      return var1;
   }

   public void setUiScaleIndex(int var1) {
      this.uiScale = Math.floorMod(var1, SCALE_FACTORS.length);
      this.save();
   }

   public float uiScaleFactor() {
      this.load();
      return SCALE_FACTORS[Math.floorMod(this.uiScale, SCALE_FACTORS.length)];
   }

   public static int uiScaleSteps() {
      return SCALE_FACTORS.length;
   }

   public boolean merge() {
      this.load();
      return this.merge;
   }

   public void setMerge(boolean var1) {
      this.merge = var1;
      this.save();
   }

   public int tab() {
      this.load();
      return this.tab;
   }

   public void setTab(int var1) {
      int var2 = Math.max(0, Math.min(2, var1));
      if (var2 != this.tab) {
         this.tab = var2;
         this.save();
      }
   }

   public int category() {
      this.load();
      return this.category;
   }

   public void setCategory(int var1) {
      this.category = Math.max(0, var1);
      this.save();
   }

   public int sort() {
      this.load();
      return this.sort;
   }

   public void setSort(int var1) {
      this.sort = var1;
      this.save();
   }

   private static Path file() {
      return FMLPaths.CONFIGDIR.get().resolve("magicstorage-client.json");
   }

   private void load() {
      if (!this.loaded) {
         this.loaded = true;
         Path var1 = file();
         if (Files.exists(var1)) {
            try {
               JsonObject var2 = (JsonObject)GSON.fromJson(Files.readString(var1, StandardCharsets.UTF_8), JsonObject.class);
               if (var2 == null) {
                  return;
               }

               if (var2.has("theme")) {
                  this.theme = Math.floorMod(var2.get("theme").getAsInt(), TerminalTheme.count());
               }

               if (var2.has("textStyle")) {
                  this.textStyle = Math.floorMod(var2.get("textStyle").getAsInt(), 3);
               }

               if (var2.has("uiScale")) {
                  int var5 = var2.get("uiScale").getAsInt();
                  boolean var6 = var2.has("uiScaleV2") && var2.get("uiScaleV2").getAsBoolean();
                  if (var6) {
                     this.uiScale = Math.floorMod(var5, SCALE_FACTORS.length);
                  } else if (var5 >= 0 && var5 < LEGACY_SCALE_FACTORS.length) {
                     this.uiScale = nearestScaleIndex(LEGACY_SCALE_FACTORS[var5]);
                  } else {
                     this.uiScale = DEFAULT_SCALE;
                  }
               }

               if (var2.has("merge")) {
                  this.merge = var2.get("merge").getAsBoolean();
               }

               if (var2.has("tab")) {
                  this.tab = var2.get("tab").getAsInt();
               }

               if (var2.has("favorites")) {
                  this.favorites = var2.get("favorites").getAsLong();
               }

               if (var2.has("sort")) {
                  this.sort = var2.get("sort").getAsInt();
               }

               if (var2.has("category")) {
                  this.category = Math.max(0, var2.get("category").getAsInt());
               }

               if (var2.has("craftFromNetwork")) {
                  this.craftFromNetwork = var2.get("craftFromNetwork").getAsBoolean();
               }
            } catch (Exception var3) {
            }
         }
      }
   }

   private void save() {
      JsonObject var1 = new JsonObject();
      var1.addProperty("theme", this.theme);
      var1.addProperty("textStyle", this.textStyle);
      var1.addProperty("uiScale", this.uiScale);
      var1.addProperty("uiScaleV2", true);
      var1.addProperty("merge", this.merge);
      var1.addProperty("tab", this.tab);
      var1.addProperty("sort", this.sort);
      var1.addProperty("category", this.category);
      var1.addProperty("craftFromNetwork", this.craftFromNetwork);
      var1.addProperty("favorites", this.favorites);

      try {
         Files.createDirectories(file().getParent());
         Files.writeString(file(), GSON.toJson(var1), StandardCharsets.UTF_8);
      } catch (IOException var3) {
      }
   }
}
