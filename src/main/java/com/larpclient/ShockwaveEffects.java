package com.larpclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.util.math.Vec3d;

public final class ShockwaveEffects {
   public static final int INT_VALUE = 6;
   private final List<ShockwaveEffects.Shockwave> shockwaves = new ArrayList<>();

   public void add(ShockwaveEffects.Shockwave shockwave) {
      if (this.shockwaves.size() == 6) {
         this.shockwaves.removeFirst();
      }

      this.shockwaves.add(shockwave);
   }

   public void prune(double d) {
      this.shockwaves.removeIf(arg -> d - arg.born >= arg.duration);
   }

   public void clear() {
      this.shockwaves.clear();
   }

   public List<ShockwaveEffects.Shockwave> unmodifiableList() {
      return Collections.unmodifiableList(this.shockwaves);
   }

   public static double radius(ShockwaveEffects.Shockwave shockwave2, double d2) {
      double d3 = Math.clamp((d2 - shockwave2.born) / shockwave2.duration, 0.0, 1.0);
      return shockwave2.radius * (1.0 - Math.pow(1.0 - d3, 3.0));
   }

   public static double fade(ShockwaveEffects.Shockwave shockwave3, double d4) {
      double d5 = (d4 - shockwave3.born) / shockwave3.duration;
      return !(d5 < 0.0) && !(d5 >= 1.0) ? ParticleCurves.FadeCurve.HOLD_FADE.apply(d5) : 0.0;
   }

   public static double intensity(ShockwaveEffects.Shockwave shockwave4, double d6, double d7) {
      double d8 = (d7 - shockwave4.born) / shockwave4.duration;
      if (!(d8 < 0.0) && !(d8 >= 1.0) && !(d6 > shockwave4.radius)) {
         double d9 = shockwave4.radius * (1.0 - Math.pow(1.0 - d8, 3.0));
         double d10 = ParticleCurves.smoothstep(1.0 - Math.abs(d6 - d9) / shockwave4.waveWidth);
         return d10 * ParticleCurves.FadeCurve.HOLD_FADE.apply(d8);
      } else {
         return 0.0;
      }
   }

   public record Shockwave(
      Vec3d source,
      double born,
      double radius,
      double duration,
      double waveWidth,
      double thickness,
      int from,
      int to,
      double opacity,
      double glow,
      List<ShockwaveEdgeTracer.Edge> edges,
      ShockwaveEffects.Style style
   ) {
      public Shockwave(
         Vec3d vec,
         double d11,
         double d12,
         double d13,
         double d14,
         double d15,
         int i,
         int i2,
         double d16,
         double d17,
         List<ShockwaveEdgeTracer.Edge> list
      ) {
         this(vec, d11, d12, d13, d14, d15, i, i2, d16, d17, list, ShockwaveEffects.Style.TERRAIN);
      }
   }

   public static enum Style {
      TERRAIN,
      STAR_OF_DAVID;
   }
}
