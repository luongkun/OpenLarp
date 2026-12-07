package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ThemeSettings;
import java.util.ArrayList;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.entity.Entity;
import net.minecraft.entity.ExperienceOrbEntity;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.util.math.Box;

public class ItemESP extends Module {
   private final NumberSetting range = this.addSetting(new NumberSetting("Range", "Max render range", 48.0, 8.0, 128.0, 8.0));
   private final NumberSetting maxItems = this.addSetting(new NumberSetting("Max Items", "Nearest drops drawn", 128.0, 16.0, 512.0, 16.0));
   private final ModeSetting x = this.addSetting(new ModeSetting("Mode", "Drop highlight style", "Corners", "Box", "Corners", "Filled"));
   private final BooleanSetting xpOrbs = this.addSetting(new BooleanSetting("XP Orbs", "Include experience orbs", false));
   private final BooleanSetting labels = this.addSetting(new BooleanSetting("Labels", "Item name, count and distance within 24 blocks", true));
   private final ThemeSettings themeSettings = new ThemeSettings(var1 -> this.addSetting(var1));

   public ItemESP() {
      super("ItemESP", "Highlight dropped items and experience orbs", Category.RENDER, -1);
      this.themeSettings.bindVisibility(() -> true, () -> true, () -> true, () -> this.x.is("Filled"));
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)arg -> this.render());
   }

   private void render() {
      if (this.isEnabled() && this.isOperational() && this.isInGame()) {
         float f = mc.getRenderTickCounter().getTickProgress(false);

         try {
            int i = 0;

            for (Entity entity2 : ThemeSettings.nearby(
               mc.world.getEntities(),
               mc.player,
               this.range.getValue(),
               this.maxItems.getValue().intValue(),
               arg2 -> arg2 instanceof ItemEntity || this.xpOrbs.getValue() && arg2 instanceof ExperienceOrbEntity
            )) {
               double d = mc.player.distanceTo(entity2);
               int i2 = this.themeSettings.colorFor(entity2 instanceof ItemEntity ? -3627265 : -7677757, d, this.range.getValue(), 1.0, entity2.getId());
               Box box = ThemeSettings.interpolatedBox(entity2, f);
               this.themeSettings.drawBox(box, this.x.getValue(), i2);
               if (this.labels.getValue() && d <= 24.0 && entity2 instanceof ItemEntity itemEntity && i++ < 24) {
                  ItemStack stack = itemEntity.getStack();
                  this.themeSettings
                     .label(
                        box.getCenter().add(0.0, box.getLengthY() * 0.5 + 0.18, 0.0),
                        stack.getName().getString() + " ×" + stack.getCount() + " · " + (int)d + "m",
                        i2
                     );
               }
            }
         } catch (RuntimeException e) {
            ClientLog.errorOnce("ESP", "Item overlay failed", e);
         }
      }
   }

   public List<Setting<?>> displaySettings() {
      return List.of(this.x, this.range, this.xpOrbs, this.labels);
   }

   public List<Setting<?>> colorSettings() {
      ArrayList list = new ArrayList<>(this.themeSettings.getColor());
      list.addAll(this.themeSettings.getLineWidth());
      list.addAll(this.themeSettings.getFillOpacity());
      return List.copyOf(list);
   }

   public List<Setting<?>> getMaxItems() {
      return List.of(this.maxItems);
   }
}
