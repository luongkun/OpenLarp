package com.larpclient;

import com.larpclient.module.Category;
import java.util.HashMap;
import java.util.Map;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;

public final class GuiIcons {
   public static final Identifier IDENTIFIER = loadIcon("toggle-left");
   public static final Identifier IDENTIFIER2 = loadIcon("toggle-right");
   public static final Identifier IDENTIFIER3 = loadIcon("chevron-down");
   public static final Identifier IDENTIFIER4 = loadIcon("chevron-up");
   private static final Map<String, Identifier> IDENTIFIER_BY_STRING = new HashMap<>();

   public static Identifier icon(String text) {
      return IDENTIFIER_BY_STRING.computeIfAbsent(text, GuiIcons::loadIcon);
   }

   public static String iconFor(Category category) {
      return switch (category) {
         case COMBAT -> "swords";
         case MOVEMENT -> "footprints";
         case RENDER -> "eye";
         case VISUALS -> "sparkles";
         case PLAYER -> "user";
      };
   }

   public static String hudIcon(String text2) {
      return switch (text2) {
         case "watermark" -> "gauge";
         case "info" -> "map-pin";
         case "speed", "cooldowns" -> "gauge";
         case "staffs" -> "user";
         case "inventory" -> "panels-top-left";
         case "radar" -> "crosshair";
         case "music", "island" -> "bell";
         case "modules" -> "list";
         case "target", "crosshair" -> "crosshair";
         case "keybinds", "keystrokes" -> "keyboard";
         case "effects" -> "flask-conical";
         case "armor" -> "shield";
         default -> "bell";
      };
   }

   private GuiIcons() {
   }

   public static Identifier loadIcon(String text3) {
      return Identifier.of("larp-client", "textures/gui/icons/" + text3 + ".png");
   }

   public static void drawIcon(DrawContext context, Identifier id, int i, int i2, int i3, int i4) {
      context.drawTexture(RenderPipelines.GUI_TEXTURED, id, i, i2, 0.0F, 0.0F, i3, i3, 96, 96, 96, 96, GuiScaleScope.apply(i4));
   }
}
