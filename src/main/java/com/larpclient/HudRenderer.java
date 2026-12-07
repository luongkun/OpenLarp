package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.CustomCrosshair;
import com.larpclient.module.HUD;
import com.larpclient.module.IslandLyrics;
import com.larpclient.module.Module;
import com.larpclient.module.ModuleManager;
import com.larpclient.module.Setting;
import com.larpclient.module.StaffList;
import com.larpclient.module.TargetHUD;
import java.time.LocalTime;
import java.time.format.DateTimeFormatter;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collections;
import java.util.HashMap;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Optional;
import java.util.Map.Entry;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Function;
import java.util.function.Predicate;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;
import net.minecraft.util.Identifier;
import org.joml.Quaternionf;
import org.joml.Vector2f;
import org.joml.Vector3f;

public final class HudRenderer {
   public static final String BUILD_WATERMARK = "";
   private static final Map<HudRenderer.Widget, List<HudLayoutMath.Rect>> LIST_BY_WIDGET = new LinkedHashMap<>();
   private static Object lock;
   private static Object z;
   private static int intValue;
   private static int intValue2;
   private static long y;
   private static List<HudRenderer.ElementBounds> elementBoundss = List.of();
   private static long longValue;
   private static boolean flag;
   private static final int INT_VALUE = 224;
   private static final int INT_VALUE2 = 72;
   public static final List<HudRenderer.Widget> WIDGETS = List.of(
      new HudRenderer.Widget("watermark", 170, 22, 0.015, 0.02),
      new HudRenderer.Widget("info", 178, 27, 0.015, 0.85),
      new HudRenderer.Widget("modules", 130, 100, 0.98, 0.06),
      new HudRenderer.Widget("target", 224, 72, 0.55, 0.62),
      new HudRenderer.Widget("effects", 150, 58, 0.015, 0.7),
      new HudRenderer.Widget("keybinds", 120, 58, 0.015, 0.35),
      new HudRenderer.Widget("armor", 84, 22, 0.5, 0.9),
      new HudRenderer.Widget("notifications", 260, 178, 0.98, 0.08),
      new HudRenderer.Widget("crosshair", 84, 84, 0.5, 0.5),
      new HudRenderer.Widget("speed", 172, 72, 0.015, 0.55),
      new HudRenderer.Widget("cooldowns", 168, 48, 0.78, 0.08),
      new HudRenderer.Widget("staffs", 168, 48, 0.35, 0.65),
      new HudRenderer.Widget("inventory", 250, 120, 0.04, 0.48),
      new HudRenderer.Widget("radar", 84, 84, 0.34, 0.45),
      new HudRenderer.Widget("keystrokes", 81, 98, 0.985, 0.93),
      new HudRenderer.Widget("island", 300, 20, 0.5, 0.015)
   );
   private static final AnimatedValue ANIMATED_VALUE = new AnimatedValue(1.0);
   private static final AnimatedValue ANIMATED_VALUE2 = new AnimatedValue(0.0);
   private static final AnimatedValue ANIMATED_VALUE3 = new AnimatedValue(1.0);
   private static double doubleValue = 1.0;
   private static long longValue2;
   private static final Identifier IDENTIFIER = Identifier.ofVanilla("hud/heart/container");
   private static final Identifier IDENTIFIER2 = Identifier.ofVanilla("hud/heart/full");
   private static LivingEntity livingEntity;
   private static final HudParticleField HUD_PARTICLE_FIELD = new HudParticleField();
   private static float floatValue;
   private static long longValue3;
   private static final GuiWorkspace.HudScale HUD_SCALE = new GuiWorkspace.HudScale(1.0, false);
   private static final EquipmentSlot[] EQUIPMENT_SLOTS = new EquipmentSlot[]{
      EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET, EquipmentSlot.MAINHAND, EquipmentSlot.OFFHAND
   };
   private static final FrameTimeGraph FRAME_TIME_GRAPH = new FrameTimeGraph();
   private static final ArrayListLayout ARRAY_LIST_LAYOUT = new ArrayListLayout();
   private static List<ItemStack> itemStacks;

   public static void drawBuildWatermark(DrawContext context) {
      MinecraftClient client = MinecraftClient.getInstance();
      if (client != null && client.textRenderer != null) {
         int textWidth = client.textRenderer.getWidth("");
         int x = Math.max(4, client.getWindow().getScaledWidth() - textWidth - 6);
         int y = Math.max(4, client.getWindow().getScaledHeight() - 9 - 5);
         context.fill(x - 3, y - 2, x + textWidth + 3, y + 9 + 2, -1441787883);
         context.drawTextWithShadow(client.textRenderer, "", x, y, -1);
      }
   }

   public static boolean isChatOpen() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      return client2.player != null
         && client2.world != null
         && client2.isWindowFocused()
         && client2.currentScreen != null
         && client2.currentScreen.getClass() == ChatScreen.class;
   }

   public static void invalidate() {
      elementBoundss = List.of();
      LIST_BY_WIDGET.clear();
      lock = null;
      z = null;
      HudWidgets.clearCache();
   }

   public static void beginFrame(DrawContext context2) {
      if (lock != context2) {
         LIST_BY_WIDGET.clear();
         lock = context2;
         MinecraftClient client3 = MinecraftClient.getInstance();
         z = client3.world;
         intValue = context2.getScaledWindowWidth();
         intValue2 = context2.getScaledWindowHeight();
         y = GuiWorkspace.longValue;
      }
   }

   public static void recordBounds(HudRenderer.Widget widget, HudLayoutMath.Rect rect2) {
      if (rect2.width() > 0 && rect2.height() > 0) {
         LIST_BY_WIDGET.computeIfAbsent(widget, arg -> new ArrayList<>()).add(rect2);
      }
   }

   public static List<HudRenderer.ElementBounds> currentBounds() {
      MinecraftClient client4 = MinecraftClient.getInstance();
      if (z == client4.world
         && y == GuiWorkspace.longValue
         && client4.player != null
         && intValue == client4.getWindow().getScaledWidth()
         && intValue2 == client4.getWindow().getScaledHeight()
         && !client4.options.hudHidden) {
         ArrayList list = new ArrayList();
         LIST_BY_WIDGET.forEach((arg3, arg2) -> {
            if (isAvailable(arg3)) {
               for (HudLayoutMath.Rect rect3 : arg2) {
                  list.add(new HudRenderer.ElementBounds(arg3, rect3));
               }
            }
         });
         return List.copyOf(list);
      } else {
         return List.of();
      }
   }

   public static Optional<HudLayoutMath.Rect> unionBounds(List<HudRenderer.ElementBounds> list2, HudRenderer.Widget widget2) {
      return list2.stream()
         .filter(arg6 -> arg6.element() == widget2)
         .map(HudRenderer.ElementBounds::bounds)
         .reduce(
            (arg4, arg5) -> new HudLayoutMath.Rect(
               Math.min(arg4.x(), arg5.x()),
               Math.min(arg4.y(), arg5.y()),
               Math.max(arg4.x() + arg4.width(), arg5.x() + arg5.width()) - Math.min(arg4.x(), arg5.x()),
               Math.max(arg4.y() + arg4.height(), arg5.y() + arg5.height()) - Math.min(arg4.y(), arg5.y())
            )
         );
   }

   public static List<Setting<?>> settingsFor(HudRenderer.Widget widget3) {
      if (widget3.text.equals("crosshair")) {
         ModuleManager moduleManager2 = LarpClient.getInstance().getModuleManager();
         Module module3 = moduleManager2.getModule("CustomCrosshair");
         return module3 == null ? List.of() : module3.getSettings();
      } else {
         HUD hUD = HUD.getHUD();
         if (widget3.text.equals("island")) {
            IslandLyrics islandLyrics = IslandLyrics.getIslandLyrics();
            return islandLyrics == null ? List.of() : islandLyrics.getSettings();
         } else if (!widget3.text.equals("target") && !widget3.text.equals("staffs")) {
            return hUD == null ? List.of() : hUD.settingsFor(widget3.text);
         } else {
            ModuleManager moduleManager = LarpClient.getInstance().getModuleManager();
            Module module2 = (Module)(widget3.text.equals("target") ? moduleManager.get(TargetHUD.class) : moduleManager.get(StaffList.class));
            ArrayList list3 = new ArrayList();
            if (module2 != null) {
               list3.addAll(module2.getSettings());
            }

            if (hUD != null) {
               list3.addAll(hUD.settingsFor(widget3.text));
            }

            return List.copyOf(list3);
         }
      }
   }

   public static boolean hasItems(List<ItemStack> list4) {
      return list4.stream().anyMatch(arg7 -> !arg7.isEmpty());
   }

   public static String statusOf(HudRenderer.Widget widget4) {
      if (widget4.isChatOpen()) {
         return "Hidden";
      } else if (!isAvailable(widget4)) {
         return "Disabled";
      } else {
         MinecraftClient client5 = MinecraftClient.getInstance();
         if (client5.player == null) {
            return "Waiting for world";
         } else {
            String text2 = widget4.text;

            int i = switch (text2) {
               case "notifications" -> NotificationHud.getInstance().isAnimating() ? 1 : 0;
               case "target" -> SharedRenderEffects.getLivingEntity() != null || livingEntity != null && ANIMATED_VALUE2.current() > 0.01 ? 1 : 0;
               case "effects" -> !client5.player.getStatusEffects().isEmpty() ? 1 : 0;
               case "keybinds" -> 1;
               case "modules" -> LarpClient.getInstance().getModuleManager().getModules().stream().anyMatch(arg8 -> arg8.isOperational()) ? 1 : 0;
               case "armor" -> {
                  HUD hUD2 = HUD.getHUD();
                  yield hUD2 != null
                        && Arrays.stream(EQUIPMENT_SLOTS)
                           .filter(arg9 -> hUD2.armorHeldItems.getValue() || arg9 != EquipmentSlot.MAINHAND && arg9 != EquipmentSlot.OFFHAND)
                           .anyMatch(arg10 -> !client5.player.getEquippedStack(arg10).isEmpty())
                     ? 1
                     : 0;
               }
               case "cooldowns", "staffs" -> StaffDetector.hasRows(widget4.text, StaffDetector.cooldownsPanel(widget4.text, false)) ? 1 : 0;
               case "crosshair" -> client5.options.getPerspective().isFirstPerson() ? 1 : 0;
               case "island" -> IslandLyrics.isVisible() ? 1 : 0;
               default -> 1;
            };
            return i != 0 ? "Visible" : "Waiting for content";
         }
      }
   }

   public static HudRenderer.Widget byId(String text3) {
      return WIDGETS.stream().filter(arg11 -> arg11.text.equals(text3)).findFirst().orElseThrow();
   }

   public static String label(String text4) {
      return switch (text4) {
         case "watermark" -> "Watermark / server / FPS";
         case "speed" -> "Speed graph";
         case "info" -> "Coordinates";
         case "modules" -> "Active modules";
         case "target" -> "TargetHUD";
         case "effects" -> "Potions";
         case "keybinds" -> "Keybinds";
         case "armor" -> "Armor";
         case "notifications" -> "Notifications";
         case "crosshair" -> "Custom crosshair";
         case "cooldowns" -> "Cooldowns";
         case "staffs" -> "Staff List";
         case "inventory" -> "Inventory";
         case "radar" -> "Radar";
         case "keystrokes" -> "Keystrokes";
         case "island" -> "Island Lyrics";
         default -> text4;
      };
   }

   public static boolean isAvailable(HudRenderer.Widget widget5) {
      if (widget5.isChatOpen()) {
         return false;
      } else {
         HUD hUD3 = HUD.getHUD();
         String text5 = widget5.text;

         return switch (text5) {
            case "crosshair" -> CustomCrosshair.isActive();
            case "notifications" -> true;
            case "target" -> {
               TargetHUD targetHUD = LarpClient.getInstance().getModuleManager().get(TargetHUD.class);
               yield targetHUD != null && targetHUD.isOperational();
            }
            case "watermark" -> hUD3 != null && hUD3.showsWatermark();
            case "info" -> hUD3 != null && hUD3.showsInfo();
            case "modules" -> hUD3 != null && hUD3.showsModuleList();
            case "armor" -> hUD3 != null && hUD3.showsArmor();
            case "keybinds" -> hUD3 != null && hUD3.showsKeybinds();
            case "effects" -> hUD3 != null && hUD3.showsPotions();
            case "speed" -> hUD3 != null && hUD3.showsSpeed();
            case "staffs" -> StaffList.isActive();
            case "island" -> IslandLyrics.isActive();
            case "cooldowns", "inventory", "radar", "keystrokes" -> hUD3 != null && hUD3.isWidgetEnabled(widget5.text);
            default -> hUD3 != null && hUD3.isOperational();
         };
      }
   }

   public static void resetAll() {
      resetWhere(arg12 -> true);
   }

   public static void resetWhere(Predicate<HudRenderer.Widget> filter2) {
      for (HudRenderer.Widget widget6 : WIDGETS) {
         if (filter2.test(widget6)) {
            GuiWorkspace.HUD_POSITION_BY_STRING.remove(widget6.text);
            GuiWorkspace.HudScale hudScale = GuiWorkspace.HUD_SCALE_BY_STRING.get(widget6.text);
            if (hudScale != null) {
               GuiWorkspace.HUD_SCALE_BY_STRING.put(widget6.text, new GuiWorkspace.HudScale(widget6.defaultScale(), hudScale.hidden()));
            }
         }
      }
   }

   public static void setVisible(HudRenderer.Widget widget7, boolean flag2) {
      apply(widget7, flag2, arg13 -> LarpClient.getInstance().getModuleManager().getModule(arg13));
   }

   public static void apply(HudRenderer.Widget widget8, boolean flag3, Function<String, Module> fn) {
      widget8.setHidden(!flag3);
      if (flag3 && !widget8.text.equals("notifications")) {
         Module module4 = fn.apply(
            widget8.text.equals("crosshair")
               ? "CustomCrosshair"
               : (
                  widget8.text.equals("target")
                     ? "TargetHUD"
                     : (widget8.text.equals("staffs") ? "Staff List" : (widget8.text.equals("island") ? "Island Lyrics" : "HUD"))
               )
         );
         if (module4 != null) {
            String text7 = widget8.text;

            String text6 = switch (text7) {
               case "watermark" -> "Watermark";
               case "info" -> "Info Panel";
               case "modules" -> "Module List";
               case "armor" -> "Armor";
               case "keybinds" -> "Keybinds";
               case "effects" -> "Potions";
               case "speed" -> "Speed";
               case "cooldowns" -> "Cooldowns";
               case "inventory" -> "Inventory";
               case "radar" -> "Radar";
               case "keystrokes" -> "Keystrokes";
               default -> "";
            };

            for (Setting setting : module4.getSettings()) {
               if (setting.getName().equals(text6) && setting instanceof BooleanSetting booleanSetting) {
                  booleanSetting.setValue(true);
               }
            }

            module4.setEnabled(true);
         }
      }
   }

   public void register() {
      HudElementRegistry.addLast(
         Identifier.of("larp-client", "hudoverlay"),
         (arg14, arg15) -> {
            MinecraftClient client6 = MinecraftClient.getInstance();
            beginFrame(arg14);
            if (client6.player != null && !client6.options.hudHidden && !(client6.currentScreen instanceof ClickGuiScreen)) {
               drawBuildWatermark(arg14);
            }

            if (client6.player != null
               && !client6.options.hudHidden
               && !ModuleSearchPanel.isGuiScreen(client6.currentScreen)
               && !(client6.currentScreen instanceof HudEditorScreen)) {
               renderLive(arg14, false);
            }
         }
      );
      ClientLog.info("HUD", "Registered {} Larp-styled movable elements; native fonts, saved placement and chat controls retained", WIDGETS.size());
   }

   public static void tick(MinecraftClient client7) {
      HUD hUD4 = HUD.getHUD();
      if (client7.world == null || client7.player == null || hUD4 == null || !hUD4.isOperational()) {
         FRAME_TIME_GRAPH.clear();
      } else if (!client7.isPaused() && client7.world.getTickManager().shouldTick()) {
         FRAME_TIME_GRAPH.recordValue(client7.world, client7.player, client7.player.getX(), client7.player.getZ(), client7.world.getTickManager().getTickRate());
      } else {
         FRAME_TIME_GRAPH.reset();
      }
   }

   private static List<ItemStack> sampleItems() {
      if (itemStacks == null) {
         itemStacks = List.of(
            new ItemStack(Items.DIAMOND_HELMET),
            new ItemStack(Items.DIAMOND_CHESTPLATE),
            new ItemStack(Items.DIAMOND_LEGGINGS),
            new ItemStack(Items.DIAMOND_BOOTS)
         );
      }

      return itemStacks;
   }

   public static void renderLive(DrawContext context3, boolean flag4) {
      render(context3, flag4, null, false);
   }

   public static void renderEditor(DrawContext context4, HudRenderer.Widget widget9, boolean flag5) {
      render(context4, true, widget9, flag5);
   }

   public static List<HudRenderer.ElementBounds> bounds() {
      return longValue == GuiWorkspace.longValue ? elementBoundss : List.of();
   }

   public static void clearBounds() {
      elementBoundss = List.of();
   }

   public static void renderPreview(DrawContext context5, HudRenderer.Widget widget10, boolean flag6, boolean flag7) {
      if (flag7) {
         beginFrame(context5);
         renderLive(context5, false);
         elementBoundss = currentBounds();
         longValue = GuiWorkspace.longValue;
      } else {
         renderEditor(context5, widget10, flag6);
      }
   }

   private static void render(DrawContext context6, boolean flag8, HudRenderer.Widget widget11, boolean flag9) {
      MinecraftClient client8 = MinecraftClient.getInstance();
      if (client8.player != null || flag8) {
         ArrayList list5 = flag8 ? new ArrayList() : null;
         if (flag8) {
            elementBoundss = List.of();
         }

         long l = DebugProfiler.startTimer();
         HUD hUD5 = HUD.getHUD();
         int i2 = client8.getWindow().getScaledWidth();
         int i3 = client8.getWindow().getScaledHeight();
         int i4 = !flag8 && isChatOpen() ? 1 : 0;
         if (!flag8 && i4 != (flag ? 1 : 0)) {
            flag = i4 != 0;
            ClientLog.debug("HUD", i4 != 0 ? "Chat open; enabled overlays without content show samples" : "Chat closed; overlay samples removed");
         }

         List<ArrayListLayout.Entry> list6 = ARRAY_LIST_LAYOUT.layout(
            SkySelector.wrap(LarpClient.getInstance().getModuleManager().getModules(), LarpClient.getInstance().getProfileManager().getX()),
            client8.textRenderer,
            TextDrawing.getRevision(),
            BloomQuality.intValue,
            HudWidgets::textWidth
         );
         if ((flag8 || i4 != 0) && list6.isEmpty()) {
            list6 = List.of(
               new ArrayListLayout.Entry("Sprint", HudWidgets.textWidth("Sprint")), new ArrayListLayout.Entry("Fullbright", HudWidgets.textWidth("Fullbright"))
            );
         }

         HudRenderer.Widget widget12 = byId("modules");
         double d = widget12.scale();
         int i5 = Math.max(1, (int)((i3 - 24) / d / 17.0));
         int i6 = Math.max(1, (list6.size() + i5 - 1) / i5);
         int i7 = Math.max(20, list6.stream().mapToInt(arg16 -> MenuLogoLayout.contentX(arg16.width())).max().orElse(0));
         widget12.intValue = i6 * i7 + (i6 - 1) * 8;
         widget12.y = Math.max(20, Math.min(i5, list6.size()) * 17);
         widget12.doubleValue = Math.max(0.1, Math.min(2.5, Math.min((i2 - 16.0) / widget12.intValue, (i3 - 16.0) / widget12.y)));
         ArrayList<ItemStack> list7 = new ArrayList<>();
         if (client8.player != null && hUD5 != null) {
            for (EquipmentSlot equipmentSlot : EQUIPMENT_SLOTS) {
               if (equipmentSlot != EquipmentSlot.MAINHAND && equipmentSlot != EquipmentSlot.OFFHAND || hUD5.armorHeldItems.getValue()) {
                  ItemStack stack = client8.player.getEquippedStack(equipmentSlot);
                  if (!stack.isEmpty() || hUD5.armorEmptySlots.getValue()) {
                     list7.add(stack);
                  }
               }
            }

            if (hUD5.armorReverse.getValue()) {
               Collections.reverse(list7);
            }
         }

         if ((flag8 || i4 != 0) && list7.stream().allMatch(ItemStack::isEmpty)) {
            list7.clear();
            list7.addAll(sampleItems());
            if (hUD5 != null && hUD5.armorReverse.getValue()) {
               Collections.reverse(list7);
            }
         }

         int i21 = hUD5 != null && hUD5.armorDurability.is("Remaining") ? 46 : 26;
         int i22 = hUD5 != null && !hUD5.armorDurability.is("Off") ? 37 : 27;
         int i23 = hUD5 == null ? 5 : hUD5.armorSpacing.getValue().intValue();
         int i24 = hUD5 != null && hUD5.armorLayout.is("Vertical") ? 1 : 0;
         if (i24 != 0 && hUD5 != null && !hUD5.armorDurability.is("Off")) {
            i21 += 38;
            i22 = 26;
         }

         int i25 = Math.max(1, list7.size());
         byId("armor").intValue = 6 + (i24 != 0 ? i21 : i25 * (i21 + i23) - i23);
         byId("armor").y = 6 + (i24 != 0 ? i25 * (i22 + i23) - i23 : i22);
         String text8 = client8.getCurrentFps() + " fps";
         String text9 = client8.player == null ? "Player" : DisplayAppearance.displayNameOr(client8.player.getUuid(), client8.player.getName().getString());
         text9 = HudWidgets.ellipsize(text9, 130.0, 13.0);
         String text10 = !client8.isIntegratedServerRunning() && client8.getCurrentServerEntry() != null ? client8.getCurrentServerEntry().address : "singleplayer";
         text10 = HudWidgets.ellipsize(text10, 154.0, 13.0);
         String text11 = LocalTime.now().format(DateTimeFormatter.ofPattern("HH:mm"));
         byId("watermark").intValue = MenuLogoLayout.barWidth(text9, text10, text8, text11);
         byId("watermark").y = 42;
         String text12 = client8.player == null
            ? "128.0, 64.0, -32.0"
            : String.format(Locale.ROOT, "%.1f, %.1f, %.1f", client8.player.getX(), client8.player.getY(), client8.player.getZ());
         byId("info").intValue = MenuLogoLayout.coordsWidth(text12);
         int i8 = i4 != 0 && SharedRenderEffects.getLivingEntity() == null && (livingEntity == null || ANIMATED_VALUE2.current() < 0.01) ? 1 : 0;
         HashMap map2 = new HashMap();

         for (String text13 : List.of("cooldowns", "staffs", "inventory", "radar")) {
            StaffDetector.Panel panel = StaffDetector.cooldownsPanel(text13, flag8);
            map2.put(text13, panel);
            byId(text13).intValue = panel.width();
            byId(text13).y = panel.height();
         }

         if (hUD5 != null) {
            byId("keystrokes").intValue = KeystrokesHud.height(hUD5);
            byId("keystrokes").y = KeystrokesHud.width(hUD5);
         }

         HudWidgets.Panel panel2 = HudWidgets.keybindsPanel(flag8);
         HudWidgets.Panel panel3 = HudWidgets.effectsPanel(flag8);
         int i26 = i4 != 0 && (client8.player == null || client8.player.getStatusEffects().isEmpty()) ? 1 : 0;
         if (i26 != 0) {
            panel3 = HudWidgets.effectsPanel(true);
         }

         byId("keybinds").intValue = panel2.width();
         byId("keybinds").y = panel2.height();
         byId("effects").intValue = panel3.width();
         byId("effects").y = panel3.height();
         Iterator it = WIDGETS.iterator();

         while (true) {
            HudRenderer.Widget widget13;
            boolean flag10;
            label1025:
            while (true) {
               if (!it.hasNext()) {
                  if (flag8) {
                     elementBoundss = List.copyOf(list5);
                     longValue = GuiWorkspace.longValue;
                  }

                  if (!flag8 && Boolean.getBoolean("larp.debug")) {
                     int i27 = i3 - 15;

                     for (Entry entry : DebugProfiler.snapshot().entrySet()) {
                        String text16 = (String)entry.getKey() + " " + entry.getValue();
                        TextDrawing.drawText(context6, text16, i2 - TextDrawing.regularWidth(text16) - 5, i27, GuiTheme.intValue7);
                        i27 -= 11;
                     }

                     for (Entry entry2 : DebugProfiler.unmodifiableMap().entrySet()) {
                        String text17 = String.format(Locale.ROOT, "%s %.2f ms CPU", entry2.getKey(), entry2.getValue());
                        TextDrawing.drawText(context6, text17, i2 - TextDrawing.regularWidth(text17) - 5, i27, GuiTheme.intValue7);
                        i27 -= 11;
                     }
                  }

                  DebugProfiler.addSample("HUD", l);
                  return;
               }

               widget13 = (HudRenderer.Widget)it.next();
               widget13.setSize(i2, i3);
               int i9 = widget13.x(i2);
               int i10 = widget13.y(i3);
               flag10 = isAvailable(widget13);
               if ((flag8 ? HudLayoutMath.any(flag10, flag9, widget11 == widget13) : flag10)
                  && (flag8 || (!widget13.text.equals("modules") || !list6.isEmpty()) && (!widget13.text.equals("armor") || hasItems(list7)))
                  && (flag8 || i4 != 0 || !map2.containsKey(widget13.text) || StaffDetector.hasRows(widget13.text, (StaffDetector.Panel)map2.get(widget13.text)))
                  && (flag8 || i26 != 0 || !widget13.text.equals("effects") || client8.player != null && !client8.player.getStatusEffects().isEmpty())) {
                  int i11 = flag8 || i4 != 0 && !IslandLyrics.isVisible() ? 1 : 0;
                  if (flag8 || !widget13.text.equals("island") || i11 != 0 || IslandLyrics.isVisible()) {
                     int i12 = !widget13.text.equals("notifications") && !widget13.text.equals("crosshair") ? 0 : 1;
                     if (i12 == 0 || flag8) {
                        widget13.beginTransform(context6, i9, i10);

                        try {
                           String text14 = widget13.text;
                           switch (text14) {
                              case "cooldowns":
                              case "staffs":
                              case "inventory":
                              case "radar":
                                 StaffDetector.draw(context6, widget13.text, (StaffDetector.Panel)map2.get(widget13.text), i9, i10, flag8);
                                 break label1025;
                              case "island":
                                 IslandLyrics islandLyrics2 = IslandLyrics.getIslandLyrics();
                                 if (islandLyrics2 == null) {
                                    break;
                                 }

                                 islandLyrics2.render(context6, i9, i10, widget13.intValue, i11 != 0);
                                 break label1025;
                              case "keystrokes":
                                 if (hUD5 == null) {
                                    break;
                                 }

                                 if (hUD5.blursPanels() && !(client8.currentScreen instanceof ClickGuiScreen)) {
                                    blurBehind(context6, i9, i10, widget13.intValue, widget13.y);
                                 }

                                 KeystrokesHud.render(context6, hUD5, i9, i10, flag8);
                                 break label1025;
                              case "notifications":
                                 NotificationHud.drawPreview(context6, i9, i10);
                                 break label1025;
                              case "crosshair":
                                 CustomCrosshair.renderPreview(context6, i9 + widget13.intValue / 2, i10 + widget13.y / 2);
                                 break label1025;
                              case "watermark":
                                 if (!flag8 && !hUD5.showsWatermark()) {
                                    break;
                                 }

                                 if (hUD5 != null && hUD5.blursPanels() && !(client8.currentScreen instanceof ClickGuiScreen)) {
                                    blurBehind(context6, i9, i10, widget13.intValue, widget13.y);
                                 }

                                 MenuLogoLayout.drawWatermark(context6, i9, i10, widget13.intValue, text9, text10, text8, text11);
                                 break label1025;
                              case "speed":
                                 MenuLogoLayout.drawSpeedGraph(context6, i9, i10, FRAME_TIME_GRAPH, flag8);
                                 break label1025;
                              case "info":
                                 if (!flag8 && !hUD5.showsInfo()) {
                                    break;
                                 }

                                 if (hUD5 != null && hUD5.blursPanels() && !(client8.currentScreen instanceof ClickGuiScreen)) {
                                    blurBehind(context6, i9, i10, widget13.intValue, widget13.y);
                                 }

                                 MenuLogoLayout.drawCoords(context6, i9, i10, widget13.intValue, text12);
                                 break label1025;
                              case "modules":
                                 if (!flag8 && !hUD5.showsModuleList()) {
                                    break;
                                 }

                                 int i28 = 0;

                                 for (; i28 < list6.size(); i28++) {
                                    String text18 = list6.get(i28).name();
                                    int i30 = i28 / i5;
                                    int i31 = i28 % i5;
                                    int i32 = i9 + widget13.scaledWidth() / 2 > i2 / 2 ? 1 : 0;
                                    int i33 = i32 != 0
                                       ? i9 + widget13.intValue - i30 * (i7 + 8)
                                       : i9 + i30 * (i7 + 8) + MenuLogoLayout.contentX(list6.get(i28).width());
                                    int i34 = list6.get(i28).width();
                                    int i18 = MenuLogoLayout.contentX(i34);
                                    int i35 = i33 - i18;
                                    int i36 = i10 + i31 * 17;
                                    MenuLogoLayout.drawBadge(context6, text18, i34, i33, i36, i32 != 0);
                                    if (!flag8) {
                                       recordBounds(
                                          widget13,
                                          new HudLayoutMath.Rect(
                                             i9 + (int)Math.floor((i35 - i9) * widget13.effectiveScale()),
                                             i10 + (int)Math.floor((i36 - i10) * widget13.effectiveScale()),
                                             (int)Math.ceil(i18 * widget13.effectiveScale()),
                                             (int)Math.ceil(17.0 * widget13.effectiveScale())
                                          )
                                       );
                                    }
                                 }

                                 if (flag8 && list6.isEmpty()) {
                                    TextDrawing.drawText(context6, "No active modules", i9 + 4, i10 + 5, GuiTheme.intValue7);
                                 }
                                 break label1025;
                              case "target":
                                 if (!flag8 && i8 == 0) {
                                    drawTargetHud(context6, i9, i10);
                                    break label1025;
                                 }

                                 drawSampleTarget(context6, i9, i10);
                                 break label1025;
                              case "keybinds":
                              case "effects":
                                 HudWidgets.Panel panel4 = widget13.text.equals("keybinds") ? panel2 : panel3;
                                 int i29 = i9 + widget13.scaledWidth() / 2 > i2 / 2 ? 1 : 0;
                                 if (hUD5 != null && hUD5.blursPanels() && !(client8.currentScreen instanceof ClickGuiScreen)) {
                                    for (HudLayoutMath.Rect rect5 : HudWidgets.rowBounds(panel4, i9, i10, i29 != 0)) {
                                       blurBehind(context6, rect5.x(), rect5.y(), rect5.width(), rect5.height());
                                    }
                                 }

                                 HudWidgets.drawPanel(context6, panel4, i9, i10, i29 != 0);
                                 if (flag8) {
                                    break label1025;
                                 }

                                 Iterator it2 = HudWidgets.rowBounds(panel4, i9, i10, i29 != 0).iterator();

                                 while (true) {
                                    if (!it2.hasNext()) {
                                       break label1025;
                                    }

                                    HudLayoutMath.Rect rect6 = (HudLayoutMath.Rect)it2.next();
                                    recordBounds(
                                       widget13,
                                       new HudLayoutMath.Rect(
                                          i9 + (int)Math.floor((rect6.x() - i9) * widget13.effectiveScale()),
                                          i10 + (int)Math.floor((rect6.y() - i10) * widget13.effectiveScale()),
                                          (int)Math.ceil(rect6.width() * widget13.effectiveScale()),
                                          (int)Math.ceil(rect6.height() * widget13.effectiveScale())
                                       )
                                    );
                                 }
                              case "armor":
                                 if (!flag8 && !hUD5.showsArmor()) {
                                    break;
                                 }

                                 if (hUD5.armorBackground.getValue() && hasItems(list7)) {
                                    GuiTextureDrawing.fillRounded(context6, i9, i10, widget13.intValue, widget13.y, 6.0F, MenuLogoLayout.panelColor());
                                    MenuLogoLayout.drawPanelBackground(context6, i9, i10, widget13.intValue, widget13.y, 6);
                                 }

                                 for (int i13 = 0; i13 < list7.size(); i13++) {
                                    ItemStack stack2 = list7.get(i13);
                                    int i14 = i9 + 3 + (i24 != 0 ? 0 : i13 * (i21 + i23));
                                    int i15 = i10 + 3 + (i24 != 0 ? i13 * (i22 + i23) : 0);
                                    if (!stack2.isEmpty()) {
                                       int i16 = i24 != 0 ? i14 : i14 + (i21 - 21) / 2;
                                       context6.getMatrices().pushMatrix();
                                       context6.getMatrices().translate(i16, i15).scale(1.3125F);
                                       context6.drawItem(stack2, 0, 0);
                                       context6.getMatrices().popMatrix();
                                       if (stack2.isDamageable()) {
                                          int i17 = Math.max(0, stack2.getMaxDamage() - stack2.getDamage());
                                          double d2 = (double)i17 / Math.max(1, stack2.getMaxDamage());
                                          int i19 = ColorMath.lerpColor(-43434, -8790368, d2);
                                          if (hUD5.armorBars.getValue()) {
                                             GuiTextureDrawing.fill(context6, i14 + 2, i15 + 23, i21 - 4, 2, 1879048192);
                                             GuiTextureDrawing.fill(context6, i14 + 2, i15 + 23, (int)Math.round((i21 - 4) * d2), 2, i19);
                                          }

                                          if (!hUD5.armorDurability.is("Off")) {
                                             String text15 = hUD5.armorDurability.is("Percent") ? (int)Math.ceil(d2 * 100.0) + "%" : Integer.toString(i17);
                                             int i20 = i24 != 0 ? i14 + 28 : i14 + (i21 - HudWidgets.textWidthAt(text15, 10.4)) / 2;
                                             HudWidgets.drawTextSized(context6, text15, i20, i15 + (i24 != 0 ? 7 : 28), 10.4, i19);
                                          }
                                       }
                                    }
                                 }
                              default:
                                 break label1025;
                           }
                        } finally {
                           widget13.endTransform(context6);
                        }
                     }
                  }
               }
            }

            if (!flag8
               && (widget13.text.equals("target") ? i8 != 0 : !widget13.text.equals("modules") && !widget13.text.equals("keybinds") && !widget13.text.equals("effects"))
               )
             {
               recordBounds(widget13, widget13.bounds(i2, i3));
            }

            if (flag8) {
               list5.add(new HudRenderer.ElementBounds(widget13, widget13.bounds(i2, i3)));
            }

            if (flag8 && !flag10) {
               HudLayoutMath.Rect rect4 = widget13.bounds(i2, i3);
               GuiTextureDrawing.fill(context6, rect4.x(), rect4.y(), rect4.width(), rect4.height(), 1882207290);
            }
         }
      }
   }

   private static void blurBehind(DrawContext context7, int i37, int i38, int i39, int i40) {
      Vector2f vector2f = context7.getMatrices().transformPosition(i37, i38, new Vector2f());
      BloomQuality.addBlurRegion(
         Math.round(vector2f.x), Math.round(vector2f.y), Math.round(i39 * context7.getMatrices().m00()), Math.round(i40 * context7.getMatrices().m11())
      );
   }

   public static void resetAnimations() {
      livingEntity = null;
      ANIMATED_VALUE.snapTo(1.0);
      ANIMATED_VALUE3.snapTo(1.0);
      doubleValue = 1.0;
      longValue2 = 0L;
      ANIMATED_VALUE2.snapTo(0.0);
      HUD_PARTICLE_FIELD.clear();
      longValue3 = 0L;
      floatValue = 0.0F;
   }

   public static void drawSampleTarget(DrawContext context8, int i41, int i42) {
      drawTarget(context8, i41, i42, MinecraftClient.getInstance().player, "Sample opponent", 14.0F, 20.0F, 2.0F, 6.0, 1.0, 0.7, 0.7, true);
   }

   private static void drawTargetHud(DrawContext context9, int i43, int i44) {
      long l2 = DebugProfiler.startTimer();

      try {
         MinecraftClient client9 = MinecraftClient.getInstance();
         if (livingEntity != null && livingEntity.getEntityWorld() != client9.world) {
            resetAnimations();
         }

         LivingEntity living = SharedRenderEffects.getLivingEntity();
         if (living != null && living != livingEntity) {
            livingEntity = living;
            ClientLog.debug(
               "TargetHUD",
               "Target {}: {} x {} blocks, portrait scale {} before HUD transform",
               living.getType(),
               living.getWidth(),
               living.getHeight(),
               headYaw(living.getWidth(), living.getHeight())
            );
            HUD_PARTICLE_FIELD.clear();
            floatValue = ScoreboardHealthResolver.healthOf(living);
            longValue3 = System.nanoTime();
            double d3 = ScoreboardHealthResolver.healthFraction(living);
            ANIMATED_VALUE.snapTo(d3);
            ANIMATED_VALUE3.snapTo(d3);
            doubleValue = d3;
            longValue2 = 0L;
         }

         long l3 = System.nanoTime();
         if (longValue3 != 0L) {
            HUD_PARTICLE_FIELD.prune((l3 - longValue3) / 1.0E9);
         }

         longValue3 = l3;
         float f = livingEntity == null ? 0.0F : ScoreboardHealthResolver.healthOf(livingEntity);
         if (livingEntity != null) {
            HUD_PARTICLE_FIELD.tick(floatValue - f, ThreadLocalRandom.current());
            floatValue = f;
         }

         double d4 = ANIMATED_VALUE2.value(living == null ? 0.0 : 1.0, 200);
         if (livingEntity == null || d4 < 0.01) {
            if (living == null) {
               livingEntity = null;
               HUD_PARTICLE_FIELD.clear();
            }

            return;
         }

         HudRenderer.Widget widget14 = byId("target");
         double d5 = 0.92 + 0.08 * d4;
         recordBounds(widget14, scaledRect(i43, i44, widget14.effectiveScale(), d5, new HudLayoutMath.Rect(0, 0, 224, 72)));
         double d6 = Math.clamp(f / Math.max(1.0F, livingEntity.getMaxHealth()), 0.0F, 1.0F);
         double d7 = ANIMATED_VALUE.value(d6, 220);
         drawTarget(
            context9,
            i43,
            i44,
            livingEntity,
            DisplayAppearance.displayNameOr(livingEntity.getUuid(), livingEntity.getName().getString()),
            Math.max(0.0F, f),
            Math.max(1.0F, livingEntity.getMaxHealth()),
            Math.max(0.0F, livingEntity.getAbsorptionAmount()),
            client9.player == null ? 0.0 : client9.player.distanceTo(livingEntity),
            d4,
            d7,
            animateHealth(d6, d7, l3),
            false
         );
      } finally {
         DebugProfiler.addSample("TargetHUD", l2);
      }
   }

   private static double animateHealth(double d8, double d9, long l4) {
      if (d8 < doubleValue) {
         ANIMATED_VALUE3.snapTo(Math.max(ANIMATED_VALUE3.current(), d9));
         longValue2 = l4 + 400000000L;
      }

      doubleValue = d8;
      double d10 = l4 < longValue2 ? ANIMATED_VALUE3.current() : ANIMATED_VALUE3.valueWithEasing(d8, 450, AnimatedValue.Easing.QUAD_OUT);
      return Math.max(d10, d9);
   }

   public static HudLayoutMath.Rect scaledRect(int i45, int i46, double d11, double d12, HudLayoutMath.Rect rect7) {
      double d13 = 112.0;
      double d14 = 36.0;
      double d15 = i45 + (d13 + (rect7.x() - d13) * d12) * d11;
      double d16 = i46 + (d14 + (rect7.y() - d14) * d12) * d11;
      int i47 = (int)Math.floor(d15);
      int i48 = (int)Math.floor(d16);
      return new HudLayoutMath.Rect(
         i47, i48, (int)Math.ceil(d15 + rect7.width() * d12 * d11) - i47, (int)Math.ceil(d16 + rect7.height() * d12 * d11) - i48
      );
   }

   public static float headYaw(float f2, float f3) {
      return Float.isFinite(f2) && Float.isFinite(f3) && !(f2 <= 0.0F) && !(f3 <= 0.0F) ? Math.min(32.0F, 42.0F / Math.max(f2, f3)) : 0.0F;
   }

   private static void drawEntity(DrawContext context10, int i49, int i50, LivingEntity living2) {
      EntityRenderer entityRenderer = MinecraftClient.getInstance().getEntityRenderDispatcher().getRenderer(living2);
      EntityRenderState entityRenderState = entityRenderer.getAndUpdateRenderState(living2, 1.0F);
      float f4 = headYaw(entityRenderState.width, entityRenderState.height);
      if (f4 <= 0.0F) {
         ClientLog.errorOnce("TargetHUD", "Invalid portrait dimensions; using an icon until target state recovers", null);
         HudWidgets.drawIcon(context10, "user", i49 + 10, i50 + 10, 30, -5592406);
      } else {
         entityRenderState.shadowPieces.clear();
         entityRenderState.outlineColor = 0;
         if (entityRenderState instanceof LivingEntityRenderState livingEntityRenderState) {
            livingEntityRenderState.bodyYaw = 180.0F;
            livingEntityRenderState.relativeHeadYaw = 0.0F;
            livingEntityRenderState.pitch = 0.0F;
         }

         ScreenRect screenRect = new ScreenRect(i49, i50, 50, 50).transform(context10.getMatrices());
         context10.enableScissor(i49, i50, i49 + 50, i50 + 50);

         try {
            context10.addEntity(
               entityRenderState,
               f4 * context10.getMatrices().m00(),
               new Vector3f(0.0F, entityRenderState.height / 2.0F, 0.0F),
               new Quaternionf().rotateZ((float) Math.PI),
               new Quaternionf(),
               screenRect.getLeft(),
               screenRect.getTop(),
               screenRect.getRight(),
               screenRect.getBottom()
            );
         } finally {
            context10.disableScissor();
         }
      }
   }

   private static void drawTarget(
      DrawContext context11,
      int i51,
      int i52,
      LivingEntity living3,
      String text19,
      float f5,
      float f6,
      float f7,
      double d17,
      double d18,
      double d19,
      double d20,
      boolean flag11
   ) {
      MinecraftClient client10 = MinecraftClient.getInstance();
      TargetHUD targetHUD2 = LarpClient.getInstance().getModuleManager().get(TargetHUD.class);
      short s2 = 224;
      byte b = 72;
      double d21 = 0.92 + 0.08 * d18;
      context11.getMatrices().pushMatrix();
      context11.getMatrices().translate(i51 + s2 / 2.0F, i52 + b / 2.0F).scale((float)d21).translate(-i51 - s2 / 2.0F, -i52 - b / 2.0F);

      try {
         HUD hUD6 = HUD.getHUD();
         if (hUD6 != null && hUD6.blursPanels() && !(client10.currentScreen instanceof ClickGuiScreen)) {
            blurBehind(context11, i51, i52, s2, b);
         }

         GuiTextureDrawing.fillRounded(context11, i51, i52, s2, b, 12.0F, ColorMath.fade(-603321844, d18));
         if (!flag11 && !HUD_PARTICLE_FIELD.unmodifiableList().isEmpty()) {
            context11.enableScissor(i51, i52, i51 + s2, i52 + b);

            try {
               for (HudParticleField.Particle particle : HUD_PARTICLE_FIELD.unmodifiableList()) {
                  double d22 = Math.clamp(particle.doubleValue5 / particle.doubleValue6, 0.0, 1.0);
                  double d23 = d18 * (1.0 - d22) * (particle.flag ? 1.0 : 0.72);
                  int i55 = Math.max(1, (int)Math.round(particle.z * (1.0 - d22 * 0.35)));
                  int i56 = i51 + 36 + (int)Math.round(particle.doubleValue);
                  int i57 = i52 + 36 + (int)Math.round(particle.doubleValue2);
                  int i58 = particle.flag ? GuiTheme.intValue : -419430401;
                  GuiTextureDrawing.fillRect(context11, i56, i57, (int)Math.ceil(i55 * 1.125), ColorMath.fade(i58, d23 * 0.22));
                  GuiTextureDrawing.fillRect(context11, i56, i57, Math.max(1, i55 / 2), ColorMath.fade(i58, d23));
               }
            } finally {
               context11.disableScissor();
            }
         }

         if (living3 instanceof AbstractClientPlayerEntity abstractClientPlayerEntity) {
            int i72 = Math.min(140, abstractClientPlayerEntity.hurtTime * 16);
            context11.getMatrices().pushMatrix();
            float f8 = (float)Math.sin(abstractClientPlayerEntity.hurtTime / 10.0 * Math.PI * 2.0) * 0.07F;
            context11.getMatrices().translate(i51 + 36, i52 + 36).rotate(f8).translate(-i51 - 36, -i52 - 36);
            PlayerSkinDrawer.draw(context11, abstractClientPlayerEntity.getSkin(), i51 + 11, i52 + 11, 50, ColorMath.fade(-65536 | 255 - i72 << 8 | 255 - i72, d18));
            context11.getMatrices().popMatrix();
         } else if (living3 != null) {
            drawEntity(context11, i51 + 11, i52 + 11, living3);
         } else {
            HudWidgets.drawIcon(context11, "user", i51 + 21, i52 + 21, 30, ColorMath.fade(-5592406, d18));
         }

         int i71 = targetHUD2 != null && !targetHUD2.equipmentPos.is("Above") ? 0 : 1;
         int i73 = targetHUD2 != null && targetHUD2.healthBar.is("Above") ? 1 : 0;
         int i74 = i51 + 72;
         int i53 = i51 + s2 - 11;
         int i75 = i53 - i74;
         int i54 = i52 + 10;
         int i76 = i71 != 0 ? i54 : i54 + 17 + 6 + 5 + 6;
         int i77 = i71 != 0 ? i54 + 19 + 6 : i54;
         int i78 = i73 != 0 ? i77 + 5 + 6 : i77;
         int i79 = i73 != 0 ? i77 : i77 + 17 + 6;
         String text20 = String.format(Locale.ROOT, "%.1f", f5);
         int i59 = i53 - HudWidgets.textWidthAt(text20, 16.0);
         HudWidgets.drawTextSized(context11, text20, i59, i78 - 1, 16.0, ColorMath.fade(-1, d18));
         int i60 = i59 - 13;
         int i61 = i78 + 3;
         context11.drawGuiTexture(RenderPipelines.GUI_TEXTURED, IDENTIFIER, i60, i61, 9, 9, ColorMath.fade(-1, d18));
         context11.drawGuiTexture(RenderPipelines.GUI_TEXTURED, IDENTIFIER2, i60, i61, 9, 9, ColorMath.fade(-1, d18));
         int i62 = i60 - 6;
         if (f7 > 0.0F) {
            String text21 = String.format(Locale.ROOT, "+%.1f", f7);
            int i63 = i60 - 4 - HudWidgets.textWidthAt(text21, 11.0);
            HudWidgets.drawTextSized(context11, text21, i63, i78 + 3, 11.0, ColorMath.fade(-11443, d18));
            i62 = i63 - 6;
         }

         String text22 = HudWidgets.ellipsize(text19, Math.max(0, i62 - i74), 13.0);
         HudWidgets.drawTextSized(context11, text22, i74, i78 + 1, 13.0, ColorMath.fade(-1, d18));
         double d24 = f6 / (f6 + Math.max(0.0F, f7));
         GuiTextureDrawing.fillRounded(context11, i74, i79, i75, 5.0F, 2.0F, ColorMath.fade(788529151, d18));
         int i64 = (int)Math.round(i75 * Math.clamp(d19, 0.0, 1.0) * d24);
         int i65 = (int)Math.round(i75 * Math.clamp(d20, 0.0, 1.0) * d24);
         if (i65 > i64) {
            GuiTextureDrawing.fillRounded(context11, i74, i79, i65, 5.0F, 2.0F, ColorMath.fade(-922746881, d18));
         }

         if (i64 > 0) {
            RoundedShapePipeline.drawRotated(
               context11,
               i74,
               i79,
               i64,
               5.0F,
               2.0F,
               ColorMath.fade(-3790808, d18),
               ColorMath.fade(ColorMath.lerpColor(-3790808, -38050, (double)i64 / i75), d18)
            );
         }

         if (f7 > 0.0F) {
            int i66 = Math.min(i75 - i64, Math.round(i75 * f7 / (f6 + f7)));
            if (i66 > 0) {
               GuiTextureDrawing.fillRounded(context11, i74 + i64, i79, i66, 5.0F, 2.0F, ColorMath.fade(-11443, d18));
            }
         }

         String text23 = String.format(Locale.ROOT, d17 >= 100.0 ? "%.0fm" : "%.1fm", d17);
         int i67 = ColorMath.fade(-5592406, d18);
         if (living3 instanceof AbstractClientPlayerEntity) {
            int i68 = targetHUD2 != null && targetHUD2.handsItems.is("Left") ? 1 : 0;
            int i69 = i68 != 0 ? i74 + 36 + 6 : i74;
            int i70 = i68 != 0 ? i74 : i74 + 72 + 6;
            drawArmor(context11, living3, i69, i76, Arrays.copyOfRange(EQUIPMENT_SLOTS, 0, 4), d18);
            drawArmor(context11, living3, i70, i76, Arrays.copyOfRange(EQUIPMENT_SLOTS, 4, 6), d18);
            HudWidgets.drawTextSized(context11, text23, i53 - HudWidgets.textWidthAt(text23, 11.0), i76 + 4, 11.0, i67);
         } else {
            HudWidgets.drawTextSized(context11, text23, i74, i76 + 4, 11.0, i67);
         }
      } finally {
         context11.getMatrices().popMatrix();
      }
   }

   private static void drawArmor(DrawContext context12, LivingEntity living4, int i80, int i81, EquipmentSlot[] equipmentSlots, double d25) {
      for (int i82 = 0; i82 < equipmentSlots.length; i82++) {
         ItemStack stack3 = living4.getEquippedStack(equipmentSlots[i82]);
         int i83 = i80 + i82 * 18;
         if (stack3.isEmpty()) {
            GuiTextureDrawing.fillRounded(context12, i83 + 2, i81 + 2, 12.0F, 12.0F, 3.0F, ColorMath.fade(352321535, d25));
         } else {
            if (d25 > 0.5) {
               context12.drawItem(stack3, i83, i81);
            }

            if (stack3.isDamageable()) {
               double d26 = Math.clamp((double)(stack3.getMaxDamage() - stack3.getDamage()) / Math.max(1, stack3.getMaxDamage()), 0.0, 1.0);
               GuiTextureDrawing.fillRounded(context12, i83, i81 + 17, 16.0F, 2.0F, 1.0F, ColorMath.fade(-938208236, d25));
               GuiTextureDrawing.fillRounded(
                  context12, i83, i81 + 17, (int)Math.round(16.0 * d26), 2.0F, 1.0F, ColorMath.fade(ColorMath.lerpColor(-43434, -13710223, d26), d25)
               );
            }
         }
      }
   }

   public record ElementBounds(HudRenderer.Widget element, HudLayoutMath.Rect bounds) {
   }

   public static final class Widget {
      public final String text;
      public int intValue;
      public int y;
      private double doubleValue = 2.5;
      private final GuiWorkspace.HudPosition z;

      Widget(String text24, int i84, int i85, double d27, double d28) {
         this.text = text24;
         this.intValue = i84;
         this.y = i85;
         this.z = new GuiWorkspace.HudPosition(d27, d28);
      }

      public double defaultScale() {
         String text25 = this.text;

         return switch (text25) {
            case "watermark" -> 0.55;
            case "keybinds", "modules", "info" -> 0.7;
            case "inventory" -> 0.7;
            default -> 1.0;
         };
      }

      public double scale() {
         GuiWorkspace.HudScale hudScale2 = GuiWorkspace.HUD_SCALE_BY_STRING.get(this.text);
         return hudScale2 == null ? this.defaultScale() : hudScale2.scale();
      }

      public double effectiveScale() {
         return Math.min(this.doubleValue, this.scale());
      }

      public void setSize(int i86, int i87) {
         this.doubleValue = Math.max(0.1, Math.min(2.5, Math.min((double)Math.max(1, i86) / this.intValue, (double)Math.max(1, i87) / this.y)));
      }

      public HudLayoutMath.Rect bounds(int i88, int i89) {
         if (this.text.equals("crosshair")) {
            int i90 = CustomCrosshair.size();
            return new HudLayoutMath.Rect(
               this.x(i88) + (int)Math.round((this.intValue / 2.0 - i90) * this.effectiveScale()),
               this.y(i89) + (int)Math.round((this.y / 2.0 - i90) * this.effectiveScale()),
               (int)Math.ceil(i90 * 2 * this.effectiveScale()),
               (int)Math.ceil(i90 * 2 * this.effectiveScale())
            );
         } else {
            return new HudLayoutMath.Rect(
               this.x(i88),
               this.y(i89),
               this.scaledWidth(),
               this.text.equals("notifications") ? (int)Math.round(30.0 * this.effectiveScale()) : this.scaledHeight()
            );
         }
      }

      public HudLayoutMath.Rect rect(int i91, int i92) {
         return new HudLayoutMath.Rect(this.x(i91), this.y(i92), this.scaledWidth(), this.scaledHeight());
      }

      public void clearBounds() {
         GuiWorkspace.HUD_POSITION_BY_STRING.remove(this.text);
         this.setScale(this.defaultScale());
      }

      public void register() {
         GuiWorkspace.HUD_POSITION_BY_STRING.remove(this.text);
         GuiWorkspace.HUD_SCALE_BY_STRING.remove(this.text);
      }

      public void resetAll() {
         GuiWorkspace.HUD_POSITION_BY_STRING.put(this.text, new GuiWorkspace.HudPosition(0.5, 0.5));
      }

      public boolean isChatOpen() {
         return GuiWorkspace.HUD_SCALE_BY_STRING.getOrDefault(this.text, HudRenderer.HUD_SCALE).hidden();
      }

      public int scaledWidth() {
         return (int)Math.round(this.intValue * this.effectiveScale());
      }

      public int scaledHeight() {
         return (int)Math.round(this.y * this.effectiveScale());
      }

      public void setHidden(boolean flag12) {
         GuiWorkspace.HUD_SCALE_BY_STRING.put(this.text, new GuiWorkspace.HudScale(this.scale(), flag12));
      }

      public void setScale(double d29) {
         GuiWorkspace.HUD_SCALE_BY_STRING.put(this.text, new GuiWorkspace.HudScale(d29, this.isChatOpen()));
      }

      public void beginTransform(DrawContext context13, int i93, int i94) {
         context13.getMatrices().pushMatrix();
         context13.getMatrices().translate(i93, i94).scale((float)this.effectiveScale()).translate(-i93, -i94);
      }

      public void endTransform(DrawContext context14) {
         context14.getMatrices().popMatrix();
      }

      public int x(int i95) {
         return this.text.equals("crosshair") && !GuiWorkspace.HUD_POSITION_BY_STRING.containsKey(this.text)
            ? Math.max(0, i95 / 2 - this.scaledWidth() / 2)
            : (int)Math.round(GuiWorkspace.HUD_POSITION_BY_STRING.getOrDefault(this.text, this.z).x() * Math.max(0, i95 - this.scaledWidth()));
      }

      public int y(int i96) {
         return this.text.equals("crosshair") && !GuiWorkspace.HUD_POSITION_BY_STRING.containsKey(this.text)
            ? Math.max(0, i96 / 2 - this.scaledHeight() / 2)
            : (int)Math.round(GuiWorkspace.HUD_POSITION_BY_STRING.getOrDefault(this.text, this.z).y() * Math.max(0, i96 - this.scaledHeight()));
      }

      public void setPosition(int i97, int i98, int i99, int i100) {
         GuiWorkspace.HUD_POSITION_BY_STRING
            .put(
               this.text,
               new GuiWorkspace.HudPosition((double)i97 / Math.max(1, i99 - this.scaledWidth()), (double)i98 / Math.max(1, i100 - this.scaledHeight()))
            );
      }
   }
}
