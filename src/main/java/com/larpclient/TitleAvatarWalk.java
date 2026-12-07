package com.larpclient;

public final class TitleAvatarWalk {
   public static final double DOUBLE_VALUE = 0.12;
   public static final double DOUBLE_VALUE2 = 0.48;
   private static final double DOUBLE_VALUE3 = 3.8;
   private static final double DOUBLE_VALUE4 = 0.14;
   private static final double DOUBLE_VALUE5 = 0.22;
   private final TitleAvatarWalk.Factory factory;
   private long longValue = -1L;
   private boolean flag;
   private boolean flag2;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private double doubleValue5;
   static final double DOUBLE_VALUE6 = 2.101;
   static final double DOUBLE_VALUE7 = 0.15963829787234074;

   public TitleAvatarWalk() {
      this(new TitleAvatarWalk.Factory());
   }

   private TitleAvatarWalk(TitleAvatarWalk.Factory factory2) {
      this.factory = factory2;
   }

   public static TitleAvatarWalk.Layout layout(RootMenuLayout rootMenuLayout) {
      return layoutOffset(rootMenuLayout, 0.0);
   }

   public static TitleAvatarWalk.Layout layoutOffset(RootMenuLayout rootMenuLayout2, double d) {
      int i = rootMenuLayout2.width();
      int i2 = rootMenuLayout2.height();
      int i3 = rootMenuLayout2.navigation(0).x() + rootMenuLayout2.menuWidth() + 18;
      int i4 = Math.max(0, i - 16 - i3);
      if (i4 >= 64 && i2 >= 180) {
         int i5 = Math.min(240, i4);
         int i6 = (int)Math.min(360.0, Math.min(i2 * 0.59, i5 * 1.5));
         int i7 = Math.clamp((long)((int)(i * 0.738 - i5 / 2.0)), i3, i - 16 - i5);
         int i8 = Math.min(i2 - 18, (i2 + i6) / 2);
         int i9 = Math.max(58, i8 - i6);
         i6 = i8 - i9;
         float f = d > 0.15963829787234074 ? (float)(i6 / (2.101 + d)) : 0.94F * i6 / 2.125F;
         int i10 = Math.round(i8 - 0.101F * f);
         return new TitleAvatarWalk.Layout(new MenuLayout.Rect(i7, i9, i5, i6), new MenuLayout.Rect(i7, i9 - 24, i5, 18), f, i10, true);
      } else {
         return new TitleAvatarWalk.Layout(new MenuLayout.Rect(i, 0, 0, 0), new MenuLayout.Rect(i, 0, 0, 0), 0.0F, 0, false);
      }
   }

   public static double startX(TitleAvatarWalk.Layout layout2, int i11) {
      return i11 + layout2.scale() + 8.0F - layout2.centerX();
   }

   public static double walkDuration(double d2) {
      return d2 / 3.8 + 0.18;
   }

   public TitleAvatarWalk.Frame frame(
      long l, boolean flag3, boolean flag4, boolean flag5, boolean flag6, TitleAvatarWalk.Layout layout3, int i12, int i13, int i14
   ) {
      double d3 = this.longValue >= 0L && l >= this.longValue && l - this.longValue <= 500000000L ? (l - this.longValue) / 1.0E9 : 0.0;
      this.longValue = l;
      if (!flag3 || !this.flag || !flag6) {
         d3 = 0.0;
      }

      this.flag = flag3 && flag6;
      if (flag6 && layout3.visible()) {
         if (!flag4 || !flag5) {
            this.factory.flag = true;
         }

         if (!this.flag2 && flag3) {
            this.flag2 = true;
            this.doubleValue3 = startX(layout3, i12) / layout3.scale();
            d3 = 0.0;
         }

         if (flag4) {
            this.doubleValue2 += d3;
            int i15 = i13 >= 0 && i14 >= 0 ? 1 : 0;
            double d4 = i15 != 0 ? Math.clamp((i13 - layout3.centerX()) / Math.max(80.0, layout3.model().height() * 0.8), -1.0, 1.0) : 0.0;
            double d5 = i15 != 0
               ? Math.clamp((i14 - layout3.model().y() - layout3.model().height() * 0.15) / Math.max(60.0, layout3.model().height() * 0.7), -1.0, 1.0)
               : 0.0;
            double d6 = -Math.expm1(-d3 * 9.0);
            this.doubleValue4 = this.doubleValue4 + (d4 - this.doubleValue4) * d6;
            this.doubleValue5 = this.doubleValue5 + (d5 - this.doubleValue5) * d6;
         } else {
            this.doubleValue2 = this.doubleValue4 = this.doubleValue5 = 0.0;
         }

         float f6 = (float)(-16.0 + this.doubleValue4 * 4.0);
         float f7 = flag4 ? (float)(-this.doubleValue4 * 0.3) : 0.0F;
         float f2 = (float)(this.doubleValue5 * 0.2);
         if (this.factory.flag) {
            return new TitleAvatarWalk.Frame(
               TitleAvatarWalk.Stage.IDLE, 0.0, 1.0, new TitleAvatarWalk.Pose(f6, f7, f2, 0.0F, 0.0F, (float)(this.doubleValue2 * 20.0))
            );
         } else if (!this.flag2) {
            return new TitleAvatarWalk.Frame(TitleAvatarWalk.Stage.HIDDEN, 0.0, 0.0, new TitleAvatarWalk.Pose(-90.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
         } else {
            double d10 = 0.12 + walkDuration(this.doubleValue3) + 0.48;
            this.doubleValue = Math.min(this.doubleValue + d3, d10);
            double d11 = this.doubleValue - 0.12;
            if (d11 < 0.0) {
               return new TitleAvatarWalk.Frame(
                  TitleAvatarWalk.Stage.HIDDEN, 0.0, 0.0, new TitleAvatarWalk.Pose(-90.0F, 0.0F, 0.0F, 0.0F, 0.0F, (float)(this.doubleValue2 * 20.0))
               );
            } else {
               TitleAvatarWalk.Motion motion2 = motion(d11, this.doubleValue3);
               float f3 = (float)(motion2.distance * 4.0);
               if (d11 < walkDuration(this.doubleValue3)) {
                  return new TitleAvatarWalk.Frame(
                     TitleAvatarWalk.Stage.WALKING,
                     startX(layout3, i12) * (1.0 - motion2.distance / this.doubleValue3),
                     0.0,
                     new TitleAvatarWalk.Pose(-90.0F, 0.0F, 0.0F, f3, (float)(motion2.speed / 5.0), (float)(this.doubleValue2 * 20.0))
                  );
               } else if (this.doubleValue >= d10) {
                  this.factory.flag = true;
                  return new TitleAvatarWalk.Frame(
                     TitleAvatarWalk.Stage.IDLE, 0.0, 1.0, new TitleAvatarWalk.Pose(f6, f7, f2, 0.0F, 0.0F, (float)(this.doubleValue2 * 20.0))
                  );
               } else {
                  double d7 = d11 - walkDuration(this.doubleValue3);
                  double d8 = ease(d7 / 0.48);
                  double d9 = ease(d7 / 0.33599999999999997);
                  float f4 = (float)(-90.0 + (f6 + 90.0F) * d8);
                  float f5 = (float)(Math.clamp(Math.toRadians(f4 - f6) + f7, -0.75, 0.75) * d9);
                  return new TitleAvatarWalk.Frame(
                     TitleAvatarWalk.Stage.TURNING,
                     0.0,
                     0.0,
                     new TitleAvatarWalk.Pose(f4, f5, (float)(f2 * d9), f3, 0.0F, (float)(this.doubleValue2 * 20.0))
                  );
               }
            }
         }
      } else {
         return new TitleAvatarWalk.Frame(TitleAvatarWalk.Stage.HIDDEN, 0.0, 0.0, new TitleAvatarWalk.Pose(-90.0F, 0.0F, 0.0F, 0.0F, 0.0F, 0.0F));
      }
   }

   private static TitleAvatarWalk.Motion motion(double d12, double d13) {
      double d14 = Math.max(0.0, d13 / 3.8 - 0.18);
      if (d12 >= walkDuration(d13)) {
         return new TitleAvatarWalk.Motion(d13, 0.0);
      } else if (d12 < 0.14) {
         double d16 = Math.max(0.0, d12);
         return new TitleAvatarWalk.Motion(
            3.8 * (d16 / 2.0 - 0.02228169203286535 * Math.sin(Math.PI * d16 / 0.14)), 3.8 * (0.5 - 0.5 * Math.cos(Math.PI * d16 / 0.14))
         );
      } else if (d12 < 0.14 + d14) {
         return new TitleAvatarWalk.Motion(3.8 * (0.07 + d12 - 0.14), 3.8);
      } else {
         double d15 = d12 - 0.14 - d14;
         return new TitleAvatarWalk.Motion(
            3.8 * (0.07 + d14 + d15 / 2.0 + 0.03501408748021698 * Math.sin(Math.PI * d15 / 0.22)), 3.8 * (0.5 + 0.5 * Math.cos(Math.PI * d15 / 0.22))
         );
      }
   }

   private static double ease(double d17) {
      d17 = Math.clamp(d17, 0.0, 1.0);
      return d17 * d17 * d17 * (d17 * (d17 * 6.0 - 15.0) + 10.0);
   }

   public void setSkipped(boolean flag7) {
      if (flag7) {
         this.factory.flag = true;
      }

      this.restart();
   }

   public void reset() {
      this.factory.flag = this.flag2 = false;
      this.doubleValue = 0.0;
      this.restart();
   }

   public void restart() {
      this.longValue = -1L;
      this.flag = false;
   }

   public static final class Factory {
      private boolean flag;

      public TitleAvatarWalk getTitleAvatarWalk() {
         return new TitleAvatarWalk(this);
      }
   }

   public record Frame(TitleAvatarWalk.Stage stage, double xOffset, double nameOpacity, TitleAvatarWalk.Pose pose) {
   }

   public record Layout(MenuLayout.Rect model, MenuLayout.Rect name, float scale, int floorY, boolean visible) {
      public float centerX() {
         return this.model.x() + this.model.width() / 2.0F;
      }

      public int renderWidth() {
         return Math.max(this.model.width(), (int)Math.ceil(this.scale * 2.3));
      }
   }

   private record Motion(double distance, double speed) {
   }

   public record Pose(float bodyYaw, float headYaw, float headPitch, float walkPosition, float walkSpeed, float ageInTicks) {
   }

   public static enum Stage {
      HIDDEN,
      WALKING,
      TURNING,
      IDLE;
   }
}
