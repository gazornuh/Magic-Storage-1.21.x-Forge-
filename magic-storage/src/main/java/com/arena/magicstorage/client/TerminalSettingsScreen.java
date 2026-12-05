package com.arena.magicstorage.client;

import net.minecraft.ChatFormatting;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;

public class TerminalSettingsScreen extends Screen {
   private static final int WIDTH = 248;
   private static final int HEIGHT = 132;
   private static final int ROW_HEIGHT = 24;
   private static final int FIRST_ROW_Y = 28;
   private static final int ARROW_LEFT_X = 148;
   private static final int ARROW_RIGHT_X = 216;
   private final Screen parent;
   private final ClientSettings settings = ClientSettings.get();
   private int leftPos;
   private int topPos;

   public TerminalSettingsScreen(Screen var1) {
      super(Component.translatable("gui.magicstorage.settings.title"));
      this.parent = var1;
   }

   private TerminalTheme theme() {
      return TerminalTheme.byIndex(this.settings.theme());
   }

   protected void init() {
      this.leftPos = (this.width - 248) / 2;
      this.topPos = (this.height - HEIGHT) / 2;
      int var1 = this.leftPos;
      int var2 = this.topPos;
      int var3 = var2 + FIRST_ROW_Y;
      this.addRenderableWidget(
         new ThemedButton(
            var1 + ARROW_LEFT_X, var3, 16, 12, Component.literal("<"), var1x -> this.settings.setUiScaleIndex(this.settings.uiScaleIndex() - 1), this::theme
         )
      );
      this.addRenderableWidget(
         new ThemedButton(
            var1 + ARROW_RIGHT_X, var3, 16, 12, Component.literal(">"), var1x -> this.settings.setUiScaleIndex(this.settings.uiScaleIndex() + 1), this::theme
         )
      );
      int var4 = var3 + ROW_HEIGHT;
      this.addRenderableWidget(
         new ThemedButton(var1 + ARROW_LEFT_X, var4, 16, 12, Component.literal("<"), var1x -> this.settings.setTheme(this.settings.theme() - 1), this::theme)
      );
      this.addRenderableWidget(
         new ThemedButton(var1 + ARROW_RIGHT_X, var4, 16, 12, Component.literal(">"), var1x -> this.settings.setTheme(this.settings.theme() + 1), this::theme)
      );
      int var5 = var4 + ROW_HEIGHT;
      this.addRenderableWidget(
         new ThemedButton(
            var1 + ARROW_LEFT_X, var5, 16, 12, Component.literal("<"), var1x -> this.settings.setTextStyle(this.settings.textStyle() - 1), this::theme
         )
      );
      this.addRenderableWidget(
         new ThemedButton(
            var1 + ARROW_RIGHT_X, var5, 16, 12, Component.literal(">"), var1x -> this.settings.setTextStyle(this.settings.textStyle() + 1), this::theme
         )
      );
      this.addRenderableWidget(
         new ThemedButton(
            var1 + (WIDTH - 80) / 2,
            var2 + HEIGHT - 26,
            80,
            14,
            Component.translatable("gui.magicstorage.back"),
            var1x -> this.minecraft.setScreen(this.parent),
            this::theme
         )
      );
   }

   private Component styled(Component var1) {
      return (Component)(switch (this.settings.textStyle()) {
         case 1 -> var1.copy().withStyle(ChatFormatting.BOLD);
         case 2 -> var1.copy().withStyle(ChatFormatting.ITALIC);
         default -> var1;
      });
   }

   public void renderBackground(GuiGraphics var1, int var2, int var3, float var4) {
   }

   public void render(GuiGraphics var1, int var2, int var3, float var4) {
      TerminalTheme var5 = this.theme();
      var1.fill(0, 0, this.width, this.height, -1073741824);
      int var6 = this.leftPos;
      int var7 = this.topPos;
      var1.fill(var6, var7, var6 + WIDTH, var7 + HEIGHT, var5.panel());
      var1.fill(var6, var7, var6 + WIDTH, var7 + 2, var5.panelEdge());
      var1.fill(var6, var7 + HEIGHT - 1, var6 + WIDTH, var7 + HEIGHT, var5.slotBorder());
      var1.drawString(this.font, this.styled(this.title), var6 + 12, var7 + 10, var5.text(), false);
      var1.fill(var6 + 12, var7 + FIRST_ROW_Y - 5, var6 + WIDTH - 12, var7 + FIRST_ROW_Y - 4, var5.fieldBorder());
      int var8 = var7 + FIRST_ROW_Y;
      this.drawRow(
         var1,
         var5,
         var8,
         Component.translatable("gui.magicstorage.settings.scale"),
         Component.literal(Math.round(this.settings.uiScaleFactor() * 100.0F) + "%")
      );
      int var9 = var8 + ROW_HEIGHT;
      this.drawRow(var1, var5, var9, Component.translatable("gui.magicstorage.settings.theme"), Component.translatable(this.theme().translationKey()));
      int var10 = var9 + ROW_HEIGHT;
      this.drawRow(
         var1,
         var5,
         var10,
         Component.translatable("gui.magicstorage.settings.text_style"),
         Component.translatable("gui.magicstorage.text_style." + this.styleKey())
      );
      super.render(var1, var2, var3, var4);
   }

   private void drawRow(GuiGraphics var1, TerminalTheme var2, int var3, Component var4, Component var5) {
      var1.drawString(this.font, this.styled(var4), this.leftPos + 12, var3 + 3, var2.textDim(), false);
      // the value stays centred between the two arrows, however long the label is
      int var6 = this.leftPos + ARROW_LEFT_X + 16 + (ARROW_RIGHT_X - ARROW_LEFT_X - 16 - this.font.width(var5)) / 2;
      var1.drawString(this.font, var5, var6, var3 + 3, var2.text(), false);
   }

   private String styleKey() {
      return switch (this.settings.textStyle()) {
         case 1 -> "bold";
         case 2 -> "italic";
         default -> "normal";
      };
   }

   public void onClose() {
      this.minecraft.setScreen(this.parent);
   }
}
