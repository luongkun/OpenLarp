package com.larpclient;

import com.larpclient.module.HUD;
import com.larpclient.module.Module;
import com.larpclient.module.ModuleManager;
import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.IdentityHashMap;
import java.util.Iterator;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.registry.Registries;
import net.minecraft.util.Identifier;

public final class HudWidgets {
   public static final int INT_VALUE = 32;
   public static final int INT_VALUE2 = 12;
   public static final int INT_VALUE3 = 13;
   public static final int INT_VALUE4 = -267645934;
   private static final Map<Module, Float> FLOAT_BY_MODULE = new IdentityHashMap<>();
   private static final Map<Identifier, Float> FLOAT_BY_IDENTIFIER = new HashMap<>();
   private static Object lock;
   private static Object lock2;
   private static long longValue;
   private static long longValue2;
   private static final Map<Identifier, HudWidgets.Row> ROW_BY_IDENTIFIER = new HashMap<>();

   private HudWidgets() {
   }

   public static void clearCache() {
      FLOAT_BY_MODULE.clear();
      FLOAT_BY_IDENTIFIER.clear();
      ROW_BY_IDENTIFIER.clear();
      lock2 = null;
      lock = null;
      longValue2 = 0L;
      longValue = 0L;
   }

   private static void tickTime() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (lock != client2.world || lock2 != client2.player) {
         clearCache();
         lock = client2.world;
         lock2 = client2.player;
      }
   }

   public static int textWidth(String text) {
      return textWidthAt(text, 13.0);
   }

   public static int textWidthAt(String text2, double d2) {
      return (int)Math.ceil(HudSdfAtlas.width(text2, d2));
   }

   public static String ellipsize(String text3, double d3, double d4) {
      return HudSdfAtlas.ellipsize(text3, d3, d4);
   }

   public static int rowWidth(int i, int i2) {
      return i + i2 + (int)Math.ceil(54.0);
   }

   public static int panelWidth(int i3, int i4, int i5) {
      return 26 + (int)Math.ceil(16.799999999999997) + i5 + i3 + 48 + i4;
   }

   public static float animate(float f, boolean flag) {
      return animateWith(f, flag, 0.016666666666666666);
   }

   public static float animateWith(float f2, boolean flag2, double d5) {
      double d6 = 1.0 - Math.pow(0.85, Math.clamp(d5, 0.0, 0.25) * 60.0);
      return (float)(f2 + ((flag2 ? 1 : 0) - f2) * d6);
   }

   private static double deltaSeconds(long l, long l2) {
      return l == 0L ? 0.016666666666666666 : Math.max(0L, l2 - l) / 1.0E9;
   }

   public static String formatDuration(int i6, boolean flag3) {
      int i7 = Math.max(0, i6 / 20);
      return flag3 ? "∞" : String.format(Locale.ROOT, "%d:%02d", i7 / 60, i7 % 60);
   }

   private static HudWidgets.Panel buildPanel(String text4, List<HudWidgets.Row> list, boolean flag4) {
      int i8 = Math.max(168, textWidth(text4) + 28 + 24);
      double d7 = 48.0;

      for (HudWidgets.Row row : list) {
         i8 = Math.max(i8, row.width());
         d7 += (flag4 ? 22 : 23) * row.alpha();
      }

      return new HudWidgets.Panel(text4, List.copyOf(list), i8, (int)Math.ceil(d7), flag4);
   }

   public static HudWidgets.Panel keybindsPanel(boolean flag5) {
      tickTime();
      long l3 = System.nanoTime();
      double d8 = deltaSeconds(longValue, l3);
      if (!flag5) {
         longValue = l3;
      }

      ArrayList list2 = new ArrayList();

      for (Module module2 : LarpClient.getInstance().getModuleManager().getModules()) {
         HUD hUD = HUD.getHUD();
         int i9 = module2.getKeyBind() >= 0 && (module2.isEnabled() || hUD != null && hUD.keybindDisplay.is("Always")) ? 1 : 0;
         float f3 = flag5 ? (i9 != 0 ? 1 : 0) : animateWith(FLOAT_BY_MODULE.getOrDefault(module2, 0.0F), i9 != 0, d8);
         if (f3 < 0.05F && i9 == 0) {
            if (!flag5) {
               FLOAT_BY_MODULE.remove(module2);
            }
         } else {
            if (!flag5) {
               FLOAT_BY_MODULE.put(module2, f3);
            }

            if (!(f3 <= 0.05F)) {
               String text5 = module2.getDisplayName();
               String text6 = module2.getKeyBind() < 0 ? "None" : KeybindNames.nameOf(module2.getKeyBind()).toUpperCase(Locale.ROOT);
               list2.add(new HudWidgets.Row(text5, text6, null, rowWidth(textWidth(text5), textWidth(text6)), f3));
            }
         }
      }

      if (flag5 && list2.isEmpty()) {
         list2.add(new HudWidgets.Row("Backtrack", "R", null, rowWidth(textWidth("Backtrack"), textWidth("R")), 1.0F));
         list2.add(new HudWidgets.Row("Speed", "V", null, rowWidth(textWidth("Speed"), textWidth("V")), 1.0F));
      }

      return buildPanel("KeyBinds", list2, true);
   }

   public static HudWidgets.Panel effectsPanel(boolean flag6) {
      tickTime();
      long l4 = System.nanoTime();
      double d9 = deltaSeconds(longValue2, l4);
      if (!flag6) {
         longValue2 = l4;
      }

      MinecraftClient client3 = MinecraftClient.getInstance();
      ArrayList list3 = new ArrayList();
      HashSet set = new HashSet();
      if (client3.player != null) {
         for (StatusEffectInstance statusEffectInstance : client3.player.getStatusEffects()) {
            Identifier id = Registries.STATUS_EFFECT.getId(statusEffectInstance.getEffectType().value());
            set.add(id);
            float f4 = flag6 ? 1.0F : animateWith(FLOAT_BY_IDENTIFIER.getOrDefault(id, 0.0F), true, d9);
            if (!flag6) {
               FLOAT_BY_IDENTIFIER.put(id, f4);
            }

            String text7 = statusEffectInstance.getEffectType().value().getName().getString() + (statusEffectInstance.getAmplifier() > 0 ? " " + (statusEffectInstance.getAmplifier() + 1) : "");
            String text8 = formatDuration(statusEffectInstance.getDuration(), statusEffectInstance.isInfinite());
            Identifier id2 = Identifier.of(id.getNamespace(), "mob_effect/" + id.getPath());
            HudWidgets.Row row2 = new HudWidgets.Row(text7, text8, id2, panelWidth(textWidth(text7), textWidth(text8), textWidth(">")), f4);
            list3.add(row2);
            if (!flag6) {
               ROW_BY_IDENTIFIER.put(id, row2);
            }
         }
      }

      if (!flag6) {
         Iterator it = FLOAT_BY_IDENTIFIER.entrySet().iterator();

         while (it.hasNext()) {
            Entry entry = (Entry)it.next();
            if (!set.contains(entry.getKey())) {
               float f5 = animateWith((Float)entry.getValue(), false, d9);
               if (f5 <= 0.05F) {
                  it.remove();
                  ROW_BY_IDENTIFIER.remove(entry.getKey());
               } else {
                  entry.setValue(f5);
                  HudWidgets.Row row3 = ROW_BY_IDENTIFIER.get(entry.getKey());
                  if (row3 != null) {
                     list3.add(new HudWidgets.Row(row3.label(), row3.value(), row3.icon(), row3.width(), f5));
                  }
               }
            }
         }
      }

      if (flag6 && list3.isEmpty()) {
         for (String[] texts : List.of(new String[]{"Speed 2", "0:45", "speed"}, new String[]{"Strength", "0:30", "strength"})) {
            list3.add(
               new HudWidgets.Row(
                  texts[0],
                  texts[1],
                  Identifier.ofVanilla("mob_effect/" + texts[2]),
                  panelWidth(textWidth(texts[0]), textWidth(texts[1]), textWidth(">")),
                  1.0F
               )
            );
         }
      }

      list3.sort(Comparator.comparingInt(HudWidgets.Row::width).reversed());
      return buildPanel("Potions", list3, false);
   }

   public static void drawText(DrawContext context, String text9, double d10, double d11, int i10) {
      drawTextSized(context, text9, d10, d11, 13.0, i10);
   }

   public static void drawTextSized(DrawContext context2, String text10, double d12, double d13, double d14, int i11) {
      HudSdfAtlas.drawText(context2, text10, d12, d13, d14, i11);
   }

   public static void drawTexture(DrawContext context3, String text11, int i12, int i13, int i14, int i15) {
      Identifier id3 = Identifier.of("larp-client", "textures/gui/larp/" + text11 + ".png");
      context3.drawTexture(RenderPipelines.GUI_TEXTURED, id3, i12, i13, 0.0F, 0.0F, i14, i14, 16, 16, 16, 16, GuiScaleScope.apply(i15));
   }

   public static void drawIcon(DrawContext context4, String text12, int i16, int i17, int i18, int i19) {
      if (!HudSdfAtlas.drawIcon(context4, text12, i16, i17, i18, i19)) {
         GuiIcons.drawIcon(context4, GuiIcons.icon(text12), i16, i17, i18, i19);
      }
   }

   public static List<HudLayoutMath.Rect> rowBounds(HudWidgets.Panel panel, int i20, int i21, boolean flag7) {
      ArrayList list4 = new ArrayList();
      list4.add(new HudLayoutMath.Rect(i20, i21, panel.width(), panel.height()));
      double d15 = i21 + 39;

      for (HudWidgets.Row row4 : panel.rows()) {
         int i22 = panel.keys() ? 22 : 23;
         list4.add(new HudLayoutMath.Rect(i20, (int)Math.floor(d15), panel.width(), (int)Math.ceil(i22 * row4.alpha())));
         d15 += i22 * row4.alpha();
      }

      return list4;
   }

   public static void drawPanel(DrawContext context5, HudWidgets.Panel panel2, int i23, int i24, boolean flag8) {
      StaffDetector.drawPanel(context5, i23, i24, panel2.width(), panel2.height(), panel2.title(), panel2.keys() ? "keyboard" : "flask-conical", true);
      List list5 = rowBounds(panel2, i23, i24, flag8);

      for (int i25 = 0; i25 < panel2.rows().size(); i25++) {
         HudWidgets.Row row5 = panel2.rows().get(i25);
         HudLayoutMath.Rect rect = (HudLayoutMath.Rect)list5.get(i25 + 1);
         int i26 = rect.y();
         int i27 = rect.height();
         double d16 = row5.alpha();
         context5.enableScissor(i23, i26, i23 + panel2.width(), i26 + i27);

         try {
            double d17 = i26 + (i27 - 13) / 2.0;
            int i28 = i23 + 12;
            if (!panel2.keys()) {
               context5.drawGuiTexture(RenderPipelines.GUI_TEXTURED, row5.icon(), i28, i26 + (i27 - 15) / 2, 15, 15, ColorMath.fade(-1, d16));
               i28 += 22;
            }

            int i29 = textWidth(row5.value());
            int i30 = i29 + 12;
            int i31 = i23 + panel2.width() - 12 - i29;
            int i32 = -1250068;
            if (panel2.keys()) {
               ModuleManager moduleManager = LarpClient.getInstance().getModuleManager();
               boolean flag9 = moduleManager.getModules().stream().anyMatch(arg -> arg.isEnabled() && arg.getDisplayName().equals(row5.label()));
               i32 = flag9 ? GuiTheme.intValue : -1494422292;
               GuiTextureDrawing.fillRounded(context5, i31 - 6, i26 + (i27 - 17) / 2, i30, 17.0F, 4.0F, ColorMath.fade(-1275068416, d16));
            }

            String text13 = ellipsize(row5.label(), i31 - i28 - 14, 13.0);
            drawText(context5, text13, i28, d17, ColorMath.fade(i32, d16));
            drawText(context5, row5.value(), i31, d17, ColorMath.fade(-4671294, d16));
         } finally {
            context5.disableScissor();
         }
      }
   }

   public record Panel(String title, List<HudWidgets.Row> rows, int width, int height, boolean keys) {
   }

   public record Row(String label, String value, Identifier icon, int width, float alpha) {
   }
}
