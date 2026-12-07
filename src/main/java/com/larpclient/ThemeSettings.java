package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.ColorSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.util.Comparator;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import java.util.stream.StreamSupport;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import net.minecraft.world.debug.gizmo.VisibilityConfigurable;
import net.minecraft.world.debug.gizmo.TextGizmo.Style;

public final class ThemeSettings {
   private final ModeSetting color = new ModeSetting(
      "Color", "Theme follows your live accent colors", "Theme", "Theme", "Category", "Custom", "Distance", "Health", "Rainbow"
   );
   private final ColorSetting customColor = new ColorSetting("Custom Color", "Color used by Custom mode", -4291585);
   private final NumberSetting lineWidth = new NumberSetting("Line Width", "Outline width in pixels", 1.5, 0.5, 4.0, 0.25);
   private final NumberSetting fillOpacity = new NumberSetting("Fill Opacity", "Soft fill for Filled mode", 0.12, 0.0, 0.5, 0.02);
   private final BooleanSetting y = new BooleanSetting("Through Walls", "Show boxes and lines behind solid blocks; silhouettes always show through", true);

   public ThemeSettings(Consumer<Setting<?>> consumer) {
      this(consumer, true);
   }

   public ThemeSettings(Consumer<Setting<?>> consumer2, boolean flag) {
      this.customColor.visibleWhen(() -> this.color.is("Custom"));

      for (Setting setting : List.of(this.color, this.customColor, this.lineWidth, this.y)) {
         consumer2.accept(setting);
      }

      if (flag) {
         consumer2.accept(this.fillOpacity);
      }
   }

   public void bindVisibility(BooleanSupplier condition, BooleanSupplier condition2, BooleanSupplier condition3, BooleanSupplier condition4) {
      this.color.visibleWhen(condition);
      this.customColor.visibleWhen(() -> condition.getAsBoolean() && this.color.is("Custom"));
      this.lineWidth.visibleWhen(condition2);
      this.y.visibleWhen(condition3);
      this.fillOpacity.visibleWhen(condition4);
   }

   public List<Setting<?>> getColor() {
      return List.of(this.color, this.customColor);
   }

   public List<Setting<?>> getLineWidth() {
      return List.of(this.lineWidth, this.y);
   }

   public List<Setting<?>> getFillOpacity() {
      return List.of(this.fillOpacity);
   }

   public boolean isY() {
      return this.y.getValue();
   }

   public double fillOpacity() {
      return this.fillOpacity.getValue();
   }

   public float lineWidth() {
      return this.lineWidth.getValue().floatValue();
   }

   public int colorFor(int i, double d, double d2, double d3, int i2) {
      String text2 = this.color.getValue();

      int i3 = switch (text2) {
         case "Category" -> i;
         case "Custom" -> this.customColor.getValue();
         case "Distance" -> GuiTheme.accentAt(Math.clamp(d / d2, 0.0, 1.0));
         case "Health" -> ColorMath.lerpColor(-1017711, -7347266, d3);
         case "Rainbow" -> ColorMath.HSBtoRGB((float)(System.currentTimeMillis() % 6000L) / 6000.0F + i2 * 0.037F, 0.45F, 1.0F);
         default -> GuiTheme.accentAt(0.25);
      };
      return ColorMath.fade(i3, distanceFade(d, d2));
   }

   public static double distanceFade(double d4, double d5) {
      if (!(d5 <= 0.0) && !(d4 >= d5)) {
         double d6 = Math.clamp((d4 / d5 - 0.65) / 0.35, 0.0, 1.0);
         return 1.0 - d6 * d6 * (3.0 - 2.0 * d6);
      } else {
         return 0.0;
      }
   }

   public static List<Entity> nearby(Iterable<Entity> iterable, Entity entity2, double d7, int i4, Predicate<Entity> filter2) {
      double d8 = d7 * d7;
      return StreamSupport.stream(iterable.spliterator(), false)
         .filter(arg -> arg != entity2 && arg.isAlive() && entity2.squaredDistanceTo(arg) <= d8 && filter2.test(arg))
         .sorted(Comparator.comparingDouble(entity2::squaredDistanceTo))
         .limit(i4)
         .toList();
   }

   public static Box interpolatedBox(Entity entity3, float f) {
      return entity3.getBoundingBox().offset(entity3.getLerpedPos(f).subtract(entity3.getEntityPos())).expand(0.025);
   }

   private void applyOcclusion(VisibilityConfigurable visibilityConfigurable) {
      if (this.y.getValue()) {
         visibilityConfigurable.ignoreOcclusion();
      }
   }

   public void line(Vec3d vec, Vec3d vec2, int i5) {
      this.applyOcclusion(GizmoDrawing.line(vec, vec2, i5, this.lineWidth()));
   }

   public void drawBox(Box box2, String text3, int i6) {
      if (i6 >>> 24 != 0) {
         if (text3.equals("Corners")) {
            double d9 = box2.getLengthX() * 0.25;
            double d10 = box2.getLengthY() * 0.18;
            double d11 = box2.getLengthZ() * 0.25;

            for (int i7 = 0; i7 < 2; i7++) {
               for (int i8 = 0; i8 < 2; i8++) {
                  for (int i9 = 0; i9 < 2; i9++) {
                     Vec3d vec3 = new Vec3d(i7 == 0 ? box2.minX : box2.maxX, i8 == 0 ? box2.minY : box2.maxY, i9 == 0 ? box2.minZ : box2.maxZ);
                     this.line(vec3, vec3.add(i7 == 0 ? d9 : -d9, 0.0, 0.0), i6);
                     this.line(vec3, vec3.add(0.0, i8 == 0 ? d10 : -d10, 0.0), i6);
                     this.line(vec3, vec3.add(0.0, 0.0, i9 == 0 ? d11 : -d11), i6);
                  }
               }
            }
         } else {
            int i10 = text3.equals("Filled") ? ColorMath.fade(i6, this.fillOpacity.getValue()) : 0;
            this.applyOcclusion(GizmoDrawing.box(box2, DrawStyle.filledAndStroked(i6, this.lineWidth(), i10)));
         }
      }
   }

   public void drawHealthBar(Box box3, double d12, int i11) {
      Vec3d vec4 = new Vec3d(box3.minX - 0.08, box3.minY, box3.minZ);
      this.applyOcclusion(
         GizmoDrawing.line(vec4, vec4.add(0.0, box3.getLengthY(), 0.0), ColorMath.fade(GuiTheme.intValue8, (i11 >>> 24) / 255.0), this.lineWidth() + 1.0F)
      );
      int i12 = ColorMath.lerpColor(-1017711, -7347266, d12);
      this.line(vec4, vec4.add(0.0, box3.getLengthY() * Math.clamp(d12, 0.0, 1.0), 0.0), ColorMath.withAlpha(i12, (i11 >>> 24) / 255.0));
   }

   public void label(Vec3d vec5, String text4, int i13) {
      this.applyOcclusion(GizmoDrawing.text(text4, vec5, Style.left(i13).scaled(0.7F)));
   }

   public static double healthFraction(LivingEntity living) {
      return ScoreboardHealthResolver.healthFraction(living);
   }
}
