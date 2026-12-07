package com.larpclient;

import com.larpclient.module.BooleanSetting;
import com.larpclient.module.Category;
import com.larpclient.module.ColorSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.entity.Entity;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.math.Vec3d;
import org.joml.Quaternionf;

public final class CrystalChams extends Module {
   private static CrystalChams crystalChams;
   private final ModeSetting model = this.addSetting(new ModeSetting("Model", "Crystal appearance", "Vanilla", "Vanilla", "Gem", "Orb", "Prism"));
   private final ModeSetting colorMode = this.addSetting(new ModeSetting("Color mode", "Crystal palette", "Theme", "Theme", "Custom", "Rainbow", "Original"));
   private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Custom crystal tint", -1459895));
   private final NumberSetting opacity = this.addSetting(new NumberSetting("Opacity", "Crystal opacity in percent", 100.0, 10.0, 100.0, 5.0));
   private final BooleanSetting glow = this.addSetting(new BooleanSetting("Glow", "Full brightness and luminous core", true));
   private final BooleanSetting rings = this.addSetting(new BooleanSetting("Rings", "Thin orbiting rings", true));
   private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Visual scale in percent", 100.0, 20.0, 300.0, 5.0));
   private final NumberSetting spinRate = this.addSetting(new NumberSetting("Spin rate", "Rotation speed in percent", 100.0, 0.0, 600.0, 10.0));
   private final NumberSetting bounce = this.addSetting(new NumberSetting("Bounce", "Bob height in percent", 100.0, 0.0, 300.0, 10.0));
   private final ModeSetting base = this.addSetting(new ModeSetting("Base", "Base plate visibility", "Default", "Default", "Always", "Never"));
   private CrystalChams.Snapshot2 snapshot2;

   public CrystalChams() {
      super("Crystal Chams", "Crystal colors, motion and Gem, Orb or Prism models", Category.RENDER, -1);
      crystalChams = this;
      this.color.visibleWhen(() -> this.colorMode.is("Custom"));
      this.rings.visibleWhen(() -> !this.model.is("Vanilla"));
   }

   public static CrystalChams getCrystalChams() {
      return crystalChams;
   }

   public List<Setting<?>> modelSettings() {
      return List.of(this.model, this.size, this.rings, this.base);
   }

   public List<Setting<?>> colorSettings() {
      return List.of(this.colorMode, this.color, this.opacity, this.glow);
   }

   public List<Setting<?>> getSpinRate() {
      return List.of(this.spinRate, this.bounce);
   }

   public boolean isCustomModel() {
      return this.isEnabled() ? this.isRuntimeActive() && !this.model.is("Vanilla") : false;
   }

   public float sizeScale() {
      return this.isRuntimeActive() ? this.size.getValue().floatValue() / 100.0F : 1.0F;
   }

   public float spinScale() {
      return this.isRuntimeActive() ? this.spinRate.getValue().floatValue() / 100.0F : 1.0F;
   }

   public float bounceScale() {
      return this.isRuntimeActive() ? this.bounce.getValue().floatValue() / 100.0F : 1.0F;
   }

   public boolean isGlowing() {
      return this.isEnabled() ? this.isRuntimeActive() && this.glow.getValue() : false;
   }

   public boolean isTranslucent() {
      return this.isEnabled() ? this.opacity.getValue() < 100.0 : false;
   }

   public boolean isRecoloring() {
      return this.isEnabled() ? this.isRuntimeActive() && (!this.colorMode.is("Original") || this.isTranslucent() || this.glow.getValue()) : false;
   }

   public Boolean baseVisibility() {
      return this.isRuntimeActive() && !this.base.is("Default") ? this.base.is("Always") : null;
   }

   public int colorFor(int i) {
      double d = RenderClock.getTime();
      String text = this.colorMode.getValue();

      int i2 = switch (text) {
         case "Custom" -> this.color.getValue();
         case "Original" -> -1;
         case "Rainbow" -> ColorMath.HSBtoRGB((float)((d * 0.12 + i * 0.13) % 1.0), 0.7F, 1.0F);
         default -> ColorMath.lerpColor(GuiTheme.intValue, GuiTheme.intValue2, 0.5 + 0.5 * Math.sin(d + i * 0.1));
      };
      return ColorMath.withAlpha(i2, this.opacity.getValue() / 100.0);
   }

   @Override
   public void onEnable() {
      ClientLog.debug("CrystalChams", "Native crystal appearance activated: {}", this.model.getValue());
   }

   @Override
   public void onDisable() {
      this.clearCache();
   }

   public void clearCache() {
      this.snapshot2 = null;
   }

   public boolean isCustomCrystal(Object obj) {
      if (!this.isEnabled()) {
         return false;
      } else {
         CrystalChams.Snapshot2 snapshot22 = this.snapshot2;
         return SharedRenderEffects.isEnabled() && this.isCustomModel() && snapshot22 != null && obj instanceof CrystalIdAccess crystalIdAccess
            ? snapshot22.crystals.stream().anyMatch(arg -> arg.id == crystalIdAccess.larpCrystalId())
            : false;
      }
   }

   public void tick(float f) {
      if (this.isEnabled()) {
         this.snapshot2 = null;
         if (this.isCustomModel() && this.isInGame()) {
            ArrayList list = new ArrayList();

            for (Entity entity2 : getMc().world.getEntities()) {
               if (entity2 instanceof EndCrystalEntity endCrystalEntity && !(entity2.squaredDistanceTo(getMc().player) > 9216.0)) {
                  if (list.size() >= 128) {
                     break;
                  }

                  float f2 = endCrystalEntity.endCrystalAge + f;
                  double d2 = Math.sin(f2 * 0.2) / 2.0 + 0.5;
                  double d3 = (d2 * d2 + d2) * 0.4 * this.bounceScale();
                  Vec3d vec = endCrystalEntity.getLerpedPos(f);
                  Vec3d vec2 = vec.add(0.0, 1.2 + d3, 0.0);
                  int i3 = this.colorMode.is("Original")
                     ? ColorMath.withAlpha(-3707905, this.opacity.getValue() / 100.0)
                     : this.colorFor((int)(vec.x * 7.0 + vec.z * 13.0));
                  list.add(
                     new CrystalChams.Snapshot(
                        endCrystalEntity.getId(),
                        vec2,
                        vec,
                        f2,
                        Math.toRadians(f2 * 3.0F * this.spinScale()),
                        i3,
                        this.baseVisibility() == null ? endCrystalEntity.shouldShowBottom() : this.baseVisibility()
                     )
                  );
               }
            }

            this.snapshot2 = new CrystalChams.Snapshot2(
               this.model.getValue(), (double)this.sizeScale(), this.rings.getValue(), this.glow.getValue(), List.copyOf(list)
            );
         }
      }
   }

   public boolean isModelVisible() {
      return this.isEnabled() ? this.snapshot2 != null && this.snapshot2.glow && !this.snapshot2.crystals.isEmpty() : false;
   }

   public void renderCrystals(EffectGeometryRenderer effectGeometryRenderer, boolean flag) {
      if (this.isEnabled()) {
         CrystalChams.Snapshot2 snapshot23 = this.snapshot2;
         if (snapshot23 != null && (!flag || snapshot23.glow)) {
            for (CrystalChams.Snapshot snapshot : snapshot23.crystals) {
               int i5;
               PetPrimitiveBuilder petPrimitiveBuilder;
               label106: {
                  int i4 = snapshot.tint;
                  i5 = ColorMath.lerpColor(i4, ColorMath.withAlpha(-1, (i4 >>> 24) / 255.0), 0.35);
                  petPrimitiveBuilder = new PetPrimitiveBuilder(effectGeometryRenderer, snapshot.center, new Quaternionf(), snapshot23.scale, flag);
                  if (!flag && snapshot.base) {
                     PetPrimitiveBuilder petPrimitiveBuilder2 = new PetPrimitiveBuilder(effectGeometryRenderer, snapshot.foot, new Quaternionf(), 1.0, false);
                     petPrimitiveBuilder2.cuboid(0.0, 0.125, 0.0, 0.375, 0.125, 0.375, -14278098);
                     petPrimitiveBuilder2.sphere(0.27, 0.012, new Quaternionf(), i4);
                  }

                  String text2 = snapshot23.model;
                  int i6;
                  int i7;
                  PetPrimitiveBuilder petPrimitiveBuilder4;
                  switch (text2) {
                     case "Gem":
                        petPrimitiveBuilder.ellipsoid(0.13, 0.24, 0.07, -snapshot.angle * 1.7, i5);
                        if (!flag) {
                           petPrimitiveBuilder.ellipsoid(0.36, 0.6, 0.22, snapshot.angle, ColorMath.fade(i4, 0.85));
                        }
                        break label106;
                     case "Orb":
                        double d4 = 0.85 + 0.15 * Math.sin(snapshot.age * 0.25);
                        petPrimitiveBuilder.box(0.0, 0.0, 0.0, 0.15 * d4, 0.15 * d4, 0.15 * d4, i5);
                        if (!flag) {
                           petPrimitiveBuilder.box(0.0, 0.0, 0.0, 0.42, 0.42, 0.42, ColorMath.fade(i4, 0.7));
                           petPrimitiveBuilder.sphere(0.48, 0.03, new Quaternionf().rotationY((float)snapshot.angle).rotateX(0.35F), ColorMath.lerpColor(i4, -1459895, 0.4));
                        }
                        break label106;
                     default:
                        float f3 = (float)Math.sqrt(0.5);
                        Quaternionf rotation2 = new Quaternionf().rotationY((float)snapshot.angle).rotateAxis((float) (Math.PI / 3), f3, 0.0F, f3);
                        Quaternionf rotation = new Quaternionf(rotation2)
                           .mul(new Quaternionf().setAngleAxis((float) (Math.PI / 3), f3, 0.0F, f3).rotateY((float)snapshot.angle * 1.4F));
                        PetPrimitiveBuilder petPrimitiveBuilder3 = new PetPrimitiveBuilder(effectGeometryRenderer, snapshot.center, rotation, snapshot23.scale, flag);
                        petPrimitiveBuilder3.cuboid(0.0, 0.0, 0.0, 0.126, 0.126, 0.126, i5);
                        if (flag) {
                           break label106;
                        }

                        petPrimitiveBuilder3.cuboid(0.0, 0.0, 0.0, 0.225, 0.225, 0.225, ColorMath.fade(i4, 0.55));
                        petPrimitiveBuilder4 = new PetPrimitiveBuilder(effectGeometryRenderer, snapshot.center, rotation2, snapshot23.scale, false);
                        petPrimitiveBuilder4.cuboid(0.0, 0.0, 0.0, 0.3, 0.3, 0.3, ColorMath.fade(i4, 0.5));
                        i6 = ColorMath.lerpColor(i4, -1459895, 0.55);
                        i7 = 0;
                  }

                  while (i7 < 3) {
                     for (int side = -1; side <= 1; side += 2) {
                        for (int i8 = -1; i8 <= 1; i8 += 2) {
                           double[] ds = new double[3];
                           double[] ds2 = new double[]{0.022, 0.022, 0.022};
                           ds[(i7 + 1) % 3] = side * 0.3;
                           ds[(i7 + 2) % 3] = i8 * 0.3;
                           ds2[i7] = 0.322;
                           petPrimitiveBuilder4.cuboid(ds[0], ds[1], ds[2], ds2[0], ds2[1], ds2[2], i6);
                        }
                     }

                     i7++;
                  }
               }

               if (snapshot23.rings) {
                  for (int i9 = 0; i9 < 2; i9++) {
                     petPrimitiveBuilder.sphere(
                        0.62 + i9 * 0.1,
                        0.008,
                        new Quaternionf().rotationY((float)(snapshot.angle * (i9 == 0 ? 1.6 : -1.2) + i9)).rotateX(0.5F + i9 * 0.6F),
                        ColorMath.fade(i5, 0.9)
                     );
                  }
               }
            }
         }
      }
   }

   private record Snapshot(int id, Vec3d center, Vec3d foot, float age, double angle, int tint, boolean base) {
   }

   private record Snapshot2(String model, double scale, boolean rings, boolean glow, List<CrystalChams.Snapshot> crystals) {
   }
}
