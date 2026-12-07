package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.EffectDrawBuffers;
import com.larpclient.GlyphAtlas;
import com.larpclient.GuiTheme;
import com.larpclient.RenderClock;
import java.util.ArrayList;
import java.util.Random;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

public final class LineGlyphs extends Module {
   private static LineGlyphs lineGlyphs;
   private final NumberSetting count = this.addSetting(new NumberSetting("Count", "Active line glyphs", 70.0, 10.0, 200.0, 5.0));
   private final BooleanSetting slowSpeed = this.addSetting(new BooleanSetting("Slow Speed", "Slow the segment growth", false));
   private final ModeSetting color = this.addSetting(new ModeSetting("Color", "Glyph palette", "Theme", "Theme", "Rainbow", "Single"));
   private final ArrayList<LineGlyphs.State> x = new ArrayList<>();
   private final Random random = new Random(40506L);
   private Object lock;
   private Object lock2;
   private Vec3d vec3d;

   public LineGlyphs() {
      super("Line Glyphs", "Show animated angular lines around you", Category.VISUALS, -1);
      lineGlyphs = this;
   }

   public static LineGlyphs getLineGlyphs() {
      return lineGlyphs;
   }

   public void reset() {
      this.x.clear();
      this.lock = this.lock2 = null;
      this.vec3d = null;
   }

   @Override
   public void onEnable() {
      this.reset();
      ClientLog.info("LineGlyphs", "Enabled; bounded world-fixed glyphs, count={}", this.count.getValue());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   @Override
   public void onTick() {
      if (this.isRuntimeActive() && this.isInGame()) {
         Vec3d vec = this.getPlayer().getEntityPos();
         double d4;
         if (this.lock != getMc().world
            || this.lock2 != this.getPlayer()
            || this.vec3d != null && ((d4 = vec.squaredDistanceTo(this.vec3d) - 256.0) == 0.0 ? 0 : (d4 < 0.0 ? -1 : 1)) > 0) {
            this.reset();
         }

         this.lock = getMc().world;
         this.lock2 = this.getPlayer();
         this.vec3d = vec;
         double d = RenderClock.tickSeconds();
         this.x.removeIf(arg -> arg.tick(d));
         int i = this.count.getValue().intValue();

         while (this.x.size() > i) {
            this.x.removeFirst();
         }

         for (int i2 = 0; i2 < 8 && this.x.size() < i; i2++) {
            double d2 = getMc().options.getFov().getValue().intValue();
            double d3 = Math.toRadians(this.getPlayer().getYaw() + (this.random.nextDouble() - 0.5) * d2 * 1.5);
            int i3 = this.random.nextInt(6, 24);
            Vec3d vec2 = new Vec3d(
               (int)vec.x - (int)(Math.sin(d3) * i3), (int)vec.y + this.random.nextInt(12), (int)vec.z + (int)(Math.cos(d3) * i3)
            );
            this.x.add(new LineGlyphs.State(vec2, this.random.nextInt(7, 13), d, this.random));
         }

         for (LineGlyphs.State state2 : this.x) {
            state2.advance(d, this.slowSpeed.getValue(), this.random);
         }
      } else {
         this.reset();
      }
   }

   public boolean tick(double d5) {
      if (!this.isEnabled()) {
         return false;
      } else if (this.isRuntimeActive() && this.isInGame() && this.lock == getMc().world) {
         int i4 = 0;

         for (LineGlyphs.State state3 : this.x) {
            double d6 = state3.age(d5);

            for (int i5 = 1; i5 < state3.vec3ds.size() && d6 > 0.0; i5++) {
               int i6 = this.colorAt(i4 + i5 * 180, d5, d6 * (0.25 + (i5 - 1.0) / state3.vec3ds.size() / 1.75));
               int i7 = this.colorAt(i4 + (i5 + 1) * 180, d5, d6 * (0.25 + (double)i5 / state3.vec3ds.size() / 1.75));
               if ((i6 | i7) >>> 24 != 0 && state3.vec3ds.get(i5 - 1).squaredDistanceTo(this.positionAt(state3, i5)) >= 1.0E-10) {
                  return true;
               }
            }

            i4++;
         }

         return false;
      } else {
         return false;
      }
   }

   private Vec3d positionAt(LineGlyphs.State state4, int i8) {
      Vec3d vec3 = state4.vec3ds.get(i8);
      return i8 == state4.vec3ds.size() - 1
         ? state4.vec3ds
            .get(i8 - 1)
            .lerp(
               vec3,
               Math.clamp(
                  1.0 - (state4.intValue - RenderClock.getTickDelta() * (this.slowSpeed.getValue() ? 1 : 2)) / Math.max(1.0, (double)state4.intValue2), 0.0, 1.0
               )
            )
         : vec3;
   }

   public void render(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers, CameraRenderState cameraRenderState, double d7, boolean flag) {
      if (this.isEnabled() && this.isRuntimeActive() && this.lock == getMc().world) {
         GlyphAtlas glyphAtlas = new GlyphAtlas(matrices, effectDrawBuffers, cameraRenderState);
         int i9 = 0;

         for (LineGlyphs.State state5 : this.x) {
            double d8 = state5.age(d7);
            double d9 = (0.15 + 2.85 * Math.clamp(1.0 - state5.vec3d.distanceTo(cameraRenderState.pos) / 20.0, 0.0, 1.0)) * 0.008;

            for (int i10 = 1; i10 < state5.vec3ds.size(); i10++) {
               Vec3d vec4 = state5.vec3ds.get(i10 - 1);
               Vec3d vec5 = this.positionAt(state5, i10);
               int i11 = this.colorAt(i9 + i10 * 180, d7, d8 * (0.25 + (i10 - 1.0) / state5.vec3ds.size() / 1.75));
               int i12 = this.colorAt(i9 + (i10 + 1) * 180, d7, d8 * (0.25 + (double)i10 / state5.vec3ds.size() / 1.75));
               if (!flag) {
                  glyphAtlas.renderLine(vec4, vec5, d9 * 3.0, ColorMath.fade(i11, 0.35), ColorMath.fade(i12, 0.35));
               }

               glyphAtlas.renderLine(vec4, vec5, d9, i11, i12);
               int i13 = ColorMath.lerpColor(i11, i11 & 0xFF000000 | 16777215, 0.28);
               int i14 = ColorMath.lerpColor(i12, i12 & 0xFF000000 | 16777215, i10 == state5.vec3ds.size() - 1 ? 0.6 : 0.35);
               glyphAtlas.renderLine(vec4, vec5, d9 * 0.42, i13, i14);
            }

            i9++;
         }
      }
   }

   private int colorAt(int i15, double d10, double d11) {
      int i16 = this.color.is("Rainbow")
         ? ColorMath.HSBtoRGB((float)((d10 * 0.1 + i15 / 360.0) % 1.0), 1.0F, 1.0F)
         : (
            this.color.is("Single")
               ? GuiTheme.intValue
               : ColorMath.lerpColor(GuiTheme.intValue, GuiTheme.intValue2, 0.5 + 0.5 * Math.sin(d10 * 2.0 + i15 * 0.02))
         );
      return ColorMath.withAlpha(i16, d11);
   }

   private static final class State {
      final Vec3d vec3d;
      final ArrayList<Vec3d> vec3ds = new ArrayList<>();
      final double doubleValue;
      int z;
      int intValue;
      int intValue2;
      int intValue3;
      int intValue4;
      double doubleValue2 = Double.NaN;

      State(Vec3d vec6, int i17, double d12, Random random2) {
         this.vec3d = vec6;
         this.z = i17;
         this.doubleValue = d12;
         this.vec3ds.add(vec6);
         this.intValue3 = random2.nextInt(4) * 90;
         this.intValue4 = random2.nextInt(-1, 2) * 90;
      }

      void advance(double d13, boolean flag2, Random random3) {
         if (this.z == 0) {
            if (Double.isNaN(this.doubleValue2)) {
               this.doubleValue2 = d13;
            }
         } else if (this.intValue > 0) {
            this.intValue = Math.max(0, this.intValue - (flag2 ? 1 : 2));
         } else {
            int i18 = this.intValue3;
            int i19 = this.intValue4;

            for (int i20 = 0; i20 < 150 && Math.abs(this.intValue4 - i19) != 90; i20++) {
               this.intValue4 = random3.nextInt(-2, 2) * 90;
            }

            for (int i21 = 0; i21 < 5 && Math.abs(this.intValue3 - i18) != 90; i21++) {
               this.intValue3 = random3.nextInt(4) * 90;
            }

            this.intValue = this.intValue2 = random3.nextInt(3);
            int i22 = Math.max(1, this.intValue);
            Vec3d vec7 = this.vec3ds.getLast();
            this.vec3ds
               .add(
                  vec7.add(
                     this.intValue4 == 0 ? Math.round(-Math.sin(Math.toRadians(this.intValue3)) * i22) : 0.0,
                     Math.round(Math.sin(Math.toRadians(this.intValue4)) * i22),
                     this.intValue4 == 0 ? Math.round(Math.cos(Math.toRadians(this.intValue3)) * i22) : 0.0
                  )
               );
            this.z--;
         }
      }

      double age(double d14) {
         return Double.isNaN(this.doubleValue2)
            ? Math.clamp((d14 - this.doubleValue) / 0.6, 0.0, 1.0)
            : Math.clamp(1.0 - (d14 - this.doubleValue2) / 0.4, 0.0, 1.0);
      }

      boolean tick(double d15) {
         return !Double.isNaN(this.doubleValue2) && d15 - this.doubleValue2 >= 0.4 || d15 - this.doubleValue > 5.0;
      }
   }
}
