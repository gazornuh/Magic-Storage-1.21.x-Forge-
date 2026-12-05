package com.arena.magicstorage.client;

import java.util.List;

public record TerminalTheme(
   String key,
   int panel,
   int panelEdge,
   int slotBorder,
   int slotFill,
   int fieldBorder,
   int fieldFill,
   int text,
   int textDim,
   int buttonFill,
   int buttonHover,
   int tabActive
) {
   public static final int BAR_BACKGROUND = -14412234;
   public static final int BAR_LOW = -11549791;
   public static final int BAR_MID = -2050998;
   public static final int BAR_FULL = -2074806;
   private static final List<TerminalTheme> PRESETS = List.of(
      new TerminalTheme("amethyst", -267253218, -7709450, -12899748, -15857640, -11848080, -14412234, -1515275, -6388024, -14017724, -12966048, -11850112),
      new TerminalTheme("emerald", -267772396, -11546486, -14001093, -16246770, -13209525, -15321558, -2034200, -7944026, -14990290, -14196672, -13729712),
      new TerminalTheme("ocean", -267774944, -11556656, -14007204, -16248294, -13213584, -15323073, -2035467, -7949112, -14994364, -14202272, -13737856),
      new TerminalTheme("crimson", -266860016, -2074806, -10737106, -15202296, -9423302, -13232616, -663328, -3635578, -12313826, -10475732, -8375238),
      new TerminalTheme("gold", -266857462, -2050998, -10728918, -15199224, -9412554, -13225962, -659232, -3623802, -12306917, -10465753, -8361934),
      new TerminalTheme("mono", -267382768, -5197648, -12895429, -16119286, -11513776, -14671840, -1184275, -6645094, -14013910, -12566464, -11119018)
   );

   public static List<TerminalTheme> presets() {
      return PRESETS;
   }

   public static int count() {
      return PRESETS.size();
   }

   public static TerminalTheme byIndex(int var0) {
      return PRESETS.get(Math.floorMod(var0, PRESETS.size()));
   }

   public String translationKey() {
      return "gui.magicstorage.theme." + this.key;
   }
}
