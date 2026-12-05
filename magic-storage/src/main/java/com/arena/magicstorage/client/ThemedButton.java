package com.arena.magicstorage.client;

import java.util.function.Supplier;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.Font;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.components.Button;
import net.minecraft.client.gui.components.Button.OnPress;
import net.minecraft.network.chat.Component;

public class ThemedButton extends Button {
   private final Supplier<TerminalTheme> theme;
   private boolean selected;

   public ThemedButton(int var1, int var2, int var3, int var4, Component var5, OnPress var6, Supplier<TerminalTheme> var7) {
      super(var1, var2, var3, var4, var5, var6, Button.DEFAULT_NARRATION);
      this.theme = var7;
   }

   public void setSelected(boolean var1) {
      this.selected = var1;
   }

   public boolean isSelected() {
      return this.selected;
   }

   protected void renderWidget(GuiGraphics var1, int var2, int var3, float var4) {
      TerminalTheme var5 = this.theme.get();
      Font var6 = Minecraft.getInstance().font;
      int var7 = this.getX();
      int var8 = this.getY();
      int var9 = var7 + this.getWidth();
      int var10 = var8 + this.getHeight();
      int var11 = this.selected ? var5.tabActive() : (this.isHoveredOrFocused() ? var5.buttonHover() : var5.buttonFill());
      var1.fill(var7, var8, var9, var10, var11);
      int var12 = this.selected ? var5.panelEdge() : var5.slotBorder();
      var1.fill(var7, var8, var9, var8 + 1, var12);
      var1.fill(var7, var10 - 1, var9, var10, var12);
      var1.fill(var7, var8, var7 + 1, var10, var12);
      var1.fill(var9 - 1, var8, var9, var10, var12);
      Component var13 = this.getMessage();
      int var14 = this.isActive() ? var5.text() : var5.textDim();
      int var15 = var7 + (this.getWidth() - var6.width(var13)) / 2;
      int var16 = var8 + (this.getHeight() - 7) / 2 + 1;
      var1.drawString(var6, var13, var15, var16, var14, false);
   }
}
