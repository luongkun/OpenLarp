package com.larpclient;

import com.larpclient.module.HUD;
import com.larpclient.module.MCFriend;
import com.larpclient.module.StaffList;
import java.text.Normalizer;
import java.text.Normalizer.Form;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.PlayerSkinDrawer;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.Entity;
import net.minecraft.entity.mob.MobEntity;
import net.minecraft.entity.player.ItemCooldownManager;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Items;

public final class StaffDetector {
   private static final List<String> STRINGS = List.of(
      "helper", "admin", "owner", "founder", "manager", "curator", "developer", "staff", "куратор", "админ", "хелпер", "помощн", "стаж", "владел", "разраб"
   );
   private static final String TEXT = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡʏᴢ";
   private static final String TEXT2 = "abcdefghijklmnopqrstuvwyz";
   private static final Pattern PATTERN = Pattern.compile("§.?");
   private static final Pattern PATTERN2 = Pattern.compile("[^\\p{L}]+");
   private static final Map<String, Boolean> BOOLEAN_BY_STRING = new ConcurrentHashMap<>();

   private StaffDetector() {
   }

   public static boolean isStaff(String text2) {
      if (text2.isBlank()) {
         return false;
      } else {
         if (BOOLEAN_BY_STRING.size() > 1024) {
            BOOLEAN_BY_STRING.clear();
         }

         return BOOLEAN_BY_STRING.computeIfAbsent(text2, StaffDetector::isStaffName);
      }
   }

   private static boolean isStaffName(String text3) {
      String text4 = Normalizer.normalize(PATTERN.matcher(text3).replaceAll(""), Form.NFKC).toLowerCase(Locale.ROOT);
      StringBuilder builder = new StringBuilder(text4.length());

      for (int i = 0; i < text4.length(); i++) {
         int i2 = "ᴀʙᴄᴅᴇꜰɢʜɪᴊᴋʟᴍɴᴏᴘǫʀꜱᴛᴜᴠᴡʏᴢ".indexOf(text4.charAt(i));
         builder.append(i2 < 0 ? text4.charAt(i) : "abcdefghijklmnopqrstuvwyz".charAt(i2));
      }

      String text6 = builder.toString();
      if (STRINGS.stream().anyMatch(text6::contains)) {
         return true;
      } else {
         for (String text5 : PATTERN2.split(text6)) {
            if (text5.endsWith("mod")
               || text5.endsWith("мод")
               || text5.equals("mods")
               || text5.equals("dev")
               || text5.contains("moder") && !text5.contains("modern")
               || text5.contains("модер") && !text5.contains("модерн")) {
               return true;
            }
         }

         return false;
      }
   }

   public static double[] radarPosition(double d, double d2, double d3, double d4) {
      double d5 = Math.hypot(d, d2);
      if (d5 > d4) {
         return null;
      } else {
         double d6 = Math.atan2(d2, d) - Math.toRadians(d3 + 180.0);
         return new double[]{42.0 + d5 / d4 * 24.0 * Math.cos(d6), 42.0 + d5 / d4 * 24.0 * Math.sin(d6)};
      }
   }

   public static StaffDetector.Panel cooldownsPanel(String text7, boolean flag) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      HUD hUD = HUD.getHUD();
      ArrayList list = new ArrayList();
      switch (text7) {
         case "cooldowns":
            if (client2.player != null) {
               HashSet set = new HashSet();
               ItemCooldownManager itemCooldownManager = client2.player.getItemCooldownManager();

               for (int i3 = 0; i3 < client2.player.getInventory().size(); i3++) {
                  ItemStack stack = client2.player.getInventory().getStack(i3);
                  if (!stack.isEmpty()
                     && (hUD == null || !hUD.cooldownItems.is("Combat") || StaffDetector.NotableItems.ITEM_SET.contains(stack.getItem()))
                     && itemCooldownManager.isCoolingDown(stack)
                     && set.add(itemCooldownManager.getGroup(stack))) {
                     list.add(
                        new StaffDetector.Row(
                           stack.getName().getString(),
                           String.format(Locale.ROOT, "%.1fs", itemCooldownManager.getCooldownProgress(stack, 0.0F) * 3.0F),
                           stack.copy(),
                           null,
                           -1250068
                        )
                     );
                  }
               }
            }

            if (flag && list.isEmpty()) {
               list.add(new StaffDetector.Row("Ender Pearl", "1.8s", new ItemStack(Items.ENDER_PEARL), null, -1250068));
            }

            return panel("Cooldowns", "gauge", list, 23);
         case "staffs":
            for (StaffList.Snapshot snapshot : StaffList.onlineStaff()) {
               list.add(new StaffDetector.Row(snapshot.name(), snapshot.status().x, ItemStack.EMPTY, snapshot.info(), snapshot.status().intValue));
            }

            if (flag && list.isEmpty()) {
               list.add(new StaffDetector.Row("Staff", "Online", ItemStack.EMPTY, null, -10551483));
            }

            if (list.isEmpty()) {
               list.add(new StaffDetector.Row("No staff online", "", ItemStack.EMPTY, null, -7697772));
            }

            return panel("StaffList", "user", list, 19);
         case "inventory":
            return new StaffDetector.Panel("Inventory", "panels-top-left", 250, hUD != null && !hUD.inventoryHeader.getValue() ? 90 : 120, List.of());
         case "radar":
            return new StaffDetector.Panel("Radar", "crosshair", 84, 84, List.of());
         default:
            throw new IllegalArgumentException(text7);
      }
   }

   private static StaffDetector.Panel panel(String text8, String text9, List<StaffDetector.Row> list2, int i4) {
      int i5 = 168;

      for (StaffDetector.Row row : list2) {
         i5 = Math.max(i5, Math.min(300, HudWidgets.textWidthAt(row.label(), 13.0) + HudWidgets.textWidthAt(row.value(), 13.0) + 64));
      }

      return new StaffDetector.Panel(text8, text9, i5, 48 + list2.size() * i4, List.copyOf(list2));
   }

   public static boolean hasRows(String text10, StaffDetector.Panel panel2) {
      return switch (text10) {
         case "cooldowns" -> panel2 != null && !panel2.rows().isEmpty();
         default -> true;
      };
   }

   public static void drawPanel(DrawContext context, int i6, int i7, int i8, int i9, String text11, String text12, boolean flag2) {
      GuiTextureDrawing.fillRounded(context, i6, i7, i8, i9, 12.0F, -603321844);
      if (flag2) {
         context.enableScissor(i6, i7, i6 + i8, i7 + 32);

         try {
            GuiTextureDrawing.fillRounded(context, i6, i7, i8, i9, 12.0F, -267645934);
         } finally {
            context.disableScissor();
         }
      }

      MenuLogoLayout.drawPanelBackground(context, i6, i7, i8, i9, 12);
      if (flag2) {
         RoundedShapePipeline.fillRounded(context, i6 + 2, i7 + 32, i8 - 4, 1.0F, 0.5F, 675036230);
         HudWidgets.drawTextSized(context, text11, i6 + 12, i7 + 10, 13.0, -1250068);
         HudWidgets.drawIcon(context, text12, i6 + i8 - 26, i7 + 9, 14, GuiTheme.intValue);
      }
   }

   public static void draw(DrawContext context2, String text13, StaffDetector.Panel panel3, int i10, int i11, boolean flag3) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      HUD hUD2 = HUD.getHUD();
      switch (text13) {
         case "inventory":
            int i17 = hUD2 != null && !hUD2.inventoryHeader.getValue() ? 0 : 1;
            drawPanel(context2, i10, i11, panel3.width(), panel3.height(), panel3.title(), panel3.icon(), i17 != 0);
            int i18 = i11 + (i17 != 0 ? 37 : 8);

            for (int i19 = 0; i19 < 27; i19++) {
               int i20 = i10 + 8 + i19 % 9 * 26;
               int i21 = i18 + i19 / 9 * 26;
               GuiTextureDrawing.fillRounded(context2, i20, i21, 25.0F, 25.0F, 2.0F, 676352089);
               ItemStack stack2 = client3.player == null ? ItemStack.EMPTY : client3.player.getInventory().getStack(i19 + 9);
               if (flag3 && stack2.isEmpty() && i19 < 3) {
                  stack2 = new ItemStack(i19 == 0 ? Items.ENDER_PEARL : (i19 == 1 ? Items.DIAMOND_SWORD : Items.GOLDEN_APPLE));
               }

               if (!stack2.isEmpty()) {
                  context2.drawItem(stack2, i20 + 5, i21 + 5);
                  context2.drawStackOverlay(client3.textRenderer, stack2, i20 + 5, i21 + 5);
               }
            }
            break;
         case "radar":
            drawPanel(context2, i10, i11, 84, 84, "", "", false);
            GuiTextureDrawing.fill(context2, i10 + 42, i11 + 14, 1, 56, ColorMath.withAlpha(GuiTheme.intValue, 0.23));
            GuiTextureDrawing.fill(context2, i10 + 14, i11 + 42, 56, 1, ColorMath.withAlpha(GuiTheme.intValue, 0.23));
            GuiTextureDrawing.fillRect(context2, i10 + 42, i11 + 42, 2, GuiTheme.intValue);
            double d7 = hUD2 == null ? 47.0 : hUD2.radarRange.getValue();
            if (client3.player != null && client3.world != null) {
               MCFriend mCFriend = LarpClient.getInstance().getModuleManager().get(MCFriend.class);

               for (Entity entity2 : client3.world.getEntities()) {
                  boolean flag4 = entity2 instanceof PlayerEntity;
                  if (entity2 != client3.player && entity2.isAlive() && (flag4 || hUD2 != null && hUD2.radarMobs.getValue() && entity2 instanceof MobEntity)) {
                     double[] ds = radarPosition(entity2.getX() - client3.player.getX(), entity2.getZ() - client3.player.getZ(), client3.player.getYaw(), d7);
                     if (ds != null) {
                        int i16 = !flag4
                           ? -922768896
                           : (
                              entity2 == SharedRenderEffects.getLivingEntity()
                                 ? -44462
                                 : (mCFriend != null && mCFriend.contains(entity2.getName().getString()) ? -10551483 : -335544321)
                           );
                        GuiTextureDrawing.fillRect(context2, i10 + (int)Math.round(ds[0]), i11 + (int)Math.round(ds[1]), 2, i16);
                     }
                  }
               }
            }

            if (flag3) {
               GuiTextureDrawing.fillRect(context2, i10 + 54, i11 + 29, 2, -335544321);
            }
            break;
         default:
            drawPanel(context2, i10, i11, panel3.width(), panel3.height(), panel3.title(), panel3.icon(), true);
            int i12 = text13.equals("staffs") ? 19 : 23;
            int i13 = i11 + 39;

            for (StaffDetector.Row row2 : panel3.rows()) {
               int i14 = i10 + 12;
               if (!row2.item().isEmpty()) {
                  context2.drawItem(row2.item(), i14, i13 + 2);
                  i14 += 22;
               } else if (row2.player() != null && StaffList.isEnabledStatic()) {
                  PlayerSkinDrawer.draw(context2, row2.player().getSkinTextures(), i14, i13 + 2, 15);
                  i14 += 21;
               }

               int i15 = row2.value().isEmpty() ? 0 : HudWidgets.textWidthAt(row2.value(), 13.0) + 8;
               HudWidgets.drawTextSized(
                  context2,
                  HudWidgets.ellipsize(row2.label(), i10 + panel3.width() - 12 - i15 - i14, 13.0),
                  i14,
                  FontPreset.scaleFor(i13, i12, 13.0),
                  13.0,
                  row2.value().isEmpty() ? row2.tint() : -1250068
               );
               HudWidgets.drawTextSized(
                  context2,
                  row2.value(),
                  i10 + panel3.width() - 12 - HudWidgets.textWidthAt(row2.value(), 13.0),
                  FontPreset.scaleFor(i13, i12, 13.0),
                  13.0,
                  row2.tint()
               );
               i13 += i12;
            }
      }
   }

   private static final class NotableItems {
      static final Set<Item> ITEM_SET = Set.of(Items.ENDER_PEARL, Items.CHORUS_FRUIT, Items.GOLDEN_APPLE, Items.ENCHANTED_GOLDEN_APPLE, Items.SHIELD);
   }

   public record Panel(String title, String icon, int width, int height, List<StaffDetector.Row> rows) {
   }

   public record Row(String label, String value, ItemStack item, PlayerListEntry player, int tint) {
   }
}
