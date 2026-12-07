package com.larpclient;

import java.util.Random;

public final class FloatingTextSystem {
   public static final int INT_VALUE = 96;
   private static final double DOUBLE_VALUE = 48.0;
   private final FloatingTextParticle[] floatingTextParticles = new FloatingTextParticle[96];
   private final Random random;
   private final FloatingTextSpawner floatingTextSpawner;
   private TextSource textSource;
   private boolean flag;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private double y;
   private int intValue;
   public double doubleValue4;
   public double doubleValue5;
   public double doubleValue6;
   public double doubleValue7;

   public FloatingTextSystem(long l, TextSource textSource2) {
      this.random = new Random(l);
      this.floatingTextSpawner = new FloatingTextSpawner(this.random);
      this.textSource = textSource2;

      for (int i = 0; i < 96; i++) {
         this.floatingTextParticles[i] = new FloatingTextParticle();
      }
   }

   public FloatingTextParticle[] getFloatingTextParticles() {
      return this.floatingTextParticles;
   }

   public double getY() {
      return this.y;
   }

   public void setSource(TextSource textSource3) {
      this.textSource = textSource3;
      this.bumpGeneration();
   }

   public void bumpGeneration() {
      this.intValue++;
   }

   public void clear() {
      this.flag = false;
      this.y = 0.0;
      this.doubleValue7 = 0.0;

      for (FloatingTextParticle floatingTextParticle : this.floatingTextParticles) {
         floatingTextParticle.flag = false;
         floatingTextParticle.phase = FloatingTextParticle.Phase.RECYCLE;
         floatingTextParticle.doubleValue13 = floatingTextParticle.doubleValue16 = 0.0;
         floatingTextParticle.text = "";
      }
   }

   public static double approach(double d, double d2) {
      return -Math.expm1(-d * Math.max(0.0, d2));
   }

   public static double wrapRadians(double d3) {
      return Math.atan2(Math.sin(d3), Math.cos(d3));
   }

   public boolean tick(FloatingTextSettings floatingTextSettings, double d4, double d5, double d6, double d7, double d8, double d9, double d10, double d11) {
      d11 = Math.clamp(d11, 0.0, 0.1);
      double d12 = d4 - this.doubleValue;
      double d13 = d5 - this.doubleValue2;
      double d14 = d6 - this.doubleValue3;
      int i2 = this.flag && d12 * d12 + d13 * d13 + d14 * d14 > 2304.0 ? 1 : 0;
      if (!this.flag || i2 != 0) {
         this.clear();
         this.doubleValue4 = d4;
         this.doubleValue5 = d5;
         this.doubleValue6 = d6;
         this.flag = true;
         this.doubleValue7 = floatingTextSettings.z == FloatingTextSettings.Space.PLAYER ? d7 : 0.0;
      }

      this.doubleValue = d4;
      this.doubleValue2 = d5;
      this.doubleValue3 = d6;
      double d15 = approach(floatingTextSettings.doubleValue8, d11);
      this.doubleValue4 = this.doubleValue4 + (d4 - this.doubleValue4) * d15;
      this.doubleValue5 = this.doubleValue5 + (d5 - this.doubleValue5) * d15;
      this.doubleValue6 = this.doubleValue6 + (d6 - this.doubleValue6) * d15;
      double d16 = floatingTextSettings.z == FloatingTextSettings.Space.WORLD ? 0.0 : d7;
      this.doubleValue7 = wrapRadians(this.doubleValue7 + wrapRadians(d16 - this.doubleValue7) * approach(2.5, d11));
      this.y += d11;
      int i3 = d9 * d9 + d10 * d10 > 1.0E-4 ? 1 : 0;
      int i4 = floatingTextSettings.spacing == FloatingTextSettings.Spacing.LOOK_DIRECTION || floatingTextSettings.spacing == FloatingTextSettings.Spacing.MOVEMENT_DIRECTION && i3 != 0
         ? 1
         : 0;
      double d17 = (floatingTextSettings.spacing == FloatingTextSettings.Spacing.MOVEMENT_DIRECTION ? Math.atan2(d9, d10) : d8) - this.doubleValue7;
      int i5 = Math.clamp((long)floatingTextSettings.intValue, 0, 96);

      for (int i6 = 0; i6 < 96; i6++) {
         FloatingTextParticle floatingTextParticle2 = this.floatingTextParticles[i6];
         if (i6 >= i5 || floatingTextParticle2.intValue != this.intValue) {
            floatingTextParticle2.reset();
         }

         if (floatingTextParticle2.phase != FloatingTextParticle.Phase.RECYCLE) {
            FloatingTextAnimator.animate(floatingTextParticle2, floatingTextSettings, d11);
         }

         if (floatingTextParticle2.phase == FloatingTextParticle.Phase.RECYCLE && i6 < i5) {
            floatingTextParticle2.doubleValue16 -= d11;
            if (!(floatingTextParticle2.doubleValue16 > 0.0)) {
               String text2 = this.textSource.next(this.y, this.random);
               if (text2 == null || text2.isBlank()) {
                  floatingTextParticle2.doubleValue16 = 0.1;
               } else if (!this.floatingTextSpawner.trySpawn(floatingTextParticle2, this.floatingTextParticles, floatingTextSettings, this.random, d17, i4 != 0)) {
                  floatingTextParticle2.doubleValue16 = 0.75 + this.random.nextDouble() * 0.5;
               } else {
                  floatingTextParticle2.text = text2;
                  floatingTextParticle2.doubleValue4 = this.random.nextDouble() * 2.0 - 1.0;
                  floatingTextParticle2.doubleValue5 = this.random.nextDouble() * Math.PI * 2.0;
                  floatingTextParticle2.doubleValue6 = 0.5 + this.random.nextDouble() * 0.7;
                  floatingTextParticle2.doubleValue7 = this.random.nextDouble() * Math.PI * 2.0;
                  floatingTextParticle2.doubleValue8 = (this.random.nextDouble() - 0.5) * 0.3;
                  floatingTextParticle2.doubleValue9 = (this.random.nextDouble() - 0.5) * 0.16;
                  floatingTextParticle2.doubleValue10 = floatingTextParticle2.doubleValue12 = floatingTextParticle2.doubleValue13 = 0.0;
                  floatingTextParticle2.doubleValue11 = floatingTextSettings.doubleValue14 * (0.65 + this.random.nextDouble() * 0.7);
                  floatingTextParticle2.intValue = this.intValue;
                  floatingTextParticle2.flag = true;
                  floatingTextParticle2.phase = FloatingTextParticle.Phase.SPAWNING;
                  FloatingTextAnimator.animate(floatingTextParticle2, floatingTextSettings, 0.0);
               }
            }
         }
      }

      return i2 != 0;
   }
}
