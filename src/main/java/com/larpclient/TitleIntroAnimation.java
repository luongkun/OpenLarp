package com.larpclient;

import java.util.HashSet;
import java.util.Set;
import java.util.function.IntPredicate;

public final class TitleIntroAnimation {
   public static final double DOUBLE_VALUE = 1420.0;
   private static final double DOUBLE_VALUE2 = 150.0;
   private static final double DOUBLE_VALUE3 = 610.0;
   private static final double DOUBLE_VALUE4 = 720.0;
   private static final double DOUBLE_VALUE5 = 600.0;
   private static final double DOUBLE_VALUE6 = 0.28;
   public static final int INT_VALUE = 12;
   private static final double z = 1.4;
   private final TitleIntroAnimation.Factory factory;
   private TitleIntroAnimation.Stage stage;
   private long longValue = -1L;
   private double doubleValue;
   private double doubleValue2;
   private boolean flag;
   private final Set<Integer> integerSet = new HashSet<>();

   private TitleIntroAnimation(TitleIntroAnimation.Factory factory2, boolean flag2) {
      this.factory = factory2;
      this.stage = flag2 ? TitleIntroAnimation.Stage.WAITING : TitleIntroAnimation.Stage.ACTIVE;
   }

   public TitleIntroAnimation.Stage getStage() {
      return this.stage;
   }

   public boolean isWaiting() {
      return this.stage == TitleIntroAnimation.Stage.WAITING;
   }

   public boolean isActive() {
      return this.stage == TitleIntroAnimation.Stage.ACTIVE;
   }

   public double getProgress() {
      return this.doubleValue2;
   }

   public void tick(long l, boolean flag3, boolean flag4) {
      double d = this.longValue >= 0L && l >= this.longValue && l - this.longValue <= 500000000L ? (l - this.longValue) / 1000000.0 : 0.0;
      this.longValue = l;
      if (flag3 && this.flag) {
         if (this.isWaiting()) {
            this.doubleValue += d;
         } else if (this.stage == TitleIntroAnimation.Stage.REVEAL) {
            this.doubleValue2 += d;
         } else if (this.stage == TitleIntroAnimation.Stage.RETURN) {
            this.doubleValue2 -= d * 1.4;
         }
      }

      this.flag = flag3;
      if (this.stage == TitleIntroAnimation.Stage.REVEAL && (!flag4 || this.doubleValue2 >= 1420.0)) {
         this.skip();
      }

      if (this.stage == TitleIntroAnimation.Stage.RETURN && (!flag4 || this.doubleValue2 <= 0.0)) {
         this.skip();
      }
   }

   public boolean canStart(boolean flag5) {
      if (this.flag && this.isWaiting()) {
         this.factory.flag = true;
         this.stage = flag5 ? TitleIntroAnimation.Stage.REVEAL : TitleIntroAnimation.Stage.ACTIVE;
         this.doubleValue2 = 0.0;
         return true;
      } else {
         return false;
      }
   }

   public boolean isActiveOrSkipped(boolean flag6) {
      if (this.flag && this.isActive()) {
         this.stage = flag6 ? TitleIntroAnimation.Stage.RETURN : TitleIntroAnimation.Stage.WAITING;
         this.doubleValue2 = flag6 ? 1420.0 : 0.0;
         return true;
      } else {
         return false;
      }
   }

   public void skip() {
      if (this.stage == TitleIntroAnimation.Stage.RETURN) {
         this.stage = TitleIntroAnimation.Stage.WAITING;
         this.doubleValue2 = 0.0;
      } else if (!this.isWaiting()) {
         this.stage = TitleIntroAnimation.Stage.ACTIVE;
         this.doubleValue2 = 1420.0;
      }
   }

   public void reset() {
      this.factory.flag = true;
      this.stage = TitleIntroAnimation.Stage.ACTIVE;
      this.doubleValue2 = 1420.0;
   }

   public boolean markShown(int i) {
      return this.integerSet.add(i);
   }

   public boolean isShown(int i2) {
      return this.integerSet.contains(i2);
   }

   public boolean unmark(int i3) {
      return this.integerSet.remove(i3);
   }

   public void retain(IntPredicate intPredicate) {
      this.integerSet.removeIf(arg -> !intPredicate.test(arg));
   }

   public static MenuLayout.Rect iconRect(int i4, int i5) {
      int i6 = Math.min(188, i4 - 32);
      return new MenuLayout.Rect((i4 - i6) / 2, (int)(i5 * 0.48) + iconSize(i5) / 2 + 42, i6, 28);
   }

   private static int iconSize(int i7) {
      return (int)Math.clamp(i7 * 0.16, 30.0, 86.0);
   }

   public TitleIntroAnimation.LogoPose logoPose(RootMenuLayout rootMenuLayout, boolean flag7) {
      MenuLayout.Rect rect = rootMenuLayout.logo();
      double d2 = rootMenuLayout.width() / 2.0;
      double d3 = rootMenuLayout.height() * 0.48;
      double d4 = rect.x() + rect.width() / 2.0;
      double d5 = rect.y() + rect.height() / 2.0;
      double d6 = iconSize(rootMenuLayout.height());
      if (this.isActive()) {
         return new TitleIntroAnimation.LogoPose(d4, d5, rect.width(), 1.0, 0.0);
      } else {
         double d7 = flag7 ? Math.sin(this.doubleValue / 1800.0) * 0.025 : 0.0;
         if (this.isWaiting()) {
            return new TitleIntroAnimation.LogoPose(d2, d3, d6, 1.0, d7);
         } else {
            double d8 = Math.pow(Math.sin(Math.PI * clamp(this.doubleValue2 / 150.0)), 2.0);
            if (this.doubleValue2 < 150.0) {
               return new TitleIntroAnimation.LogoPose(d2, d3 + 5.0 * d8, d6 * (1.0 + 0.06 * d8), 1.0 - 0.15 * d8, d7 - 0.055 * d8);
            } else {
               double d9 = clamp((this.doubleValue2 - 150.0) / 610.0);
               double d10 = smootherstep(d9);
               double d11 = Math.sin(Math.PI * d10);
               double d12 = Math.sin((Math.PI * 2) * d9) * Math.pow(1.0 - d9, 2.0);
               return new TitleIntroAnimation.LogoPose(
                  d2 + (d4 - d2) * d10 + Math.min(42.0, rootMenuLayout.width() * 0.06) * d11,
                  d3 + (d5 - d3) * d10 - 24.0 * d11,
                  d6 + (rect.width() - d6) * d10,
                  1.0 + 0.13 * d12,
                  d7 * (1.0 - d10) - 0.28 * d11 + 0.1 * d12
               );
            }
         }
      }
   }

   public TitleIntroAnimation.ButtonPose buttonPose(RootMenuLayout rootMenuLayout2, boolean flag8) {
      MenuLayout.Rect rect2 = rootMenuLayout2.logo();
      MenuLayout.Rect rect3 = rootMenuLayout2.title();
      TitleIntroAnimation.LogoPose logoPose2 = this.logoPose(rootMenuLayout2, flag8);
      double d13 = logoPose2.x() + logoPose2.size() * 0.28;
      if (this.isActive()) {
         return new TitleIntroAnimation.ButtonPose(rect3.x(), 0.0, d13, 1.0);
      } else {
         double d14 = this.isWaiting() ? 0.0 : clamp((this.doubleValue2 - 720.0) / 600.0);
         double d15 = 1.0 - Math.pow(1.0 - d14, 3.0);
         double d16 = rect2.width() * 0.28 - rect3.width() - 2.0;
         double d17 = rect3.x() - (rect2.x() + rect2.width() / 2.0);
         double d18 = logoPose2.y() - (rect2.y() + rect2.height() / 2.0);
         return new TitleIntroAnimation.ButtonPose(logoPose2.x() + d16 + (d17 - d16) * d15, d18, d13, smoothstep(d14 / 0.25));
      }
   }

   public TitleIntroAnimation.Transform logoTransform(boolean flag9) {
      double d19 = this.isWaiting() ? 1.0 : 1.0 - smoothstep(this.doubleValue2 / 150.0);
      return new TitleIntroAnimation.Transform(0.0, 0.0, 1.0, 1.0, 0.0, d19);
   }

   public TitleIntroAnimation.Transform titleTransform(boolean flag10) {
      double d20 = this.isWaiting() ? (flag10 ? 0.78 + 0.12 * Math.sin(this.doubleValue / 900.0) : 1.0) : 1.0 - smoothstep(this.doubleValue2 / 110.0);
      return new TitleIntroAnimation.Transform(0.0, 0.0, 1.0, 1.0, 0.0, d20);
   }

   public TitleIntroAnimation.Transform buttonTransform(int i8) {
      return this.transform(
         i8 == 5 ? 960.0 : 700 + i8 * 70, 440.0, i8 < 2 ? 27.0 : 16.0, i8 == 5 ? -10.0 : (i8 % 2 == 0 ? -7 : 7), i8 < 2 ? 0.78 : 0.9
      );
   }

   private TitleIntroAnimation.Transform transform(double d21, double d22, double d23, double d24, double d25) {
      if (this.isActive()) {
         return TitleIntroAnimation.Transform.REST;
      } else {
         double d26 = this.isWaiting() ? 0.0 : clamp((this.doubleValue2 - d21) / d22);
         double d27 = smoothstep(d26 / 0.42);
         double d28 = overshoot(d26);
         double d29 = Math.sin(Math.PI * d26) * (1.0 - d26);
         return new TitleIntroAnimation.Transform(
            d24 * d29, d23 * (1.0 - d28), d25 + (1.0 - d25) * d28, d25 + (1.0 - d25) * d28, 0.022 * d24 / 10.0 * d29, d27
         );
      }
   }

   public double progress() {
      return this.isActive() ? 1.0 : (this.isWaiting() ? 0.12 : 0.12 + 0.88 * smootherstep((this.doubleValue2 - 110.0) / 820.0));
   }

   public TitleIntroAnimation.IconPose iconPose(int i9, RootMenuLayout rootMenuLayout3) {
      double d30 = !this.isWaiting() && !this.isActive() ? clamp((this.doubleValue2 - 180.0 - i9 % 3 * 20) / 660.0) : 0.0;
      double d31 = i9 % 2 == 0 ? -1.0 : 1.0;
      double d32 = -0.9 + i9 / 2.0 * 0.29;
      double d33 = Math.min(rootMenuLayout3.width() * 0.43, 270.0) * (1.0 - Math.pow(1.0 - d30, 3.0));
      double d34 = rootMenuLayout3.width() / 2.0 + d31 * (20.0 + d33 * Math.cos(d32));
      double d35 = rootMenuLayout3.height() * 0.48 + d33 * 0.35 * Math.sin(d32) - 44.0 * Math.sin(Math.PI * d30) + 35.0 * d30 * d30;
      return new TitleIntroAnimation.IconPose(
         d34, d35, (3 + i9 % 3 * 2) * (1.0 - 0.6 * d30), d31 * d30 * 2.3, 0.32 * smoothstep(d30 / 0.15) * (1.0 - smoothstep((d30 - 0.35) / 0.65))
      );
   }

   public static double clamp(double d36) {
      return Math.clamp(d36, 0.0, 1.0);
   }

   private static double smoothstep(double d37) {
      d37 = clamp(d37);
      return d37 * d37 * (3.0 - 2.0 * d37);
   }

   private static double smootherstep(double d38) {
      d38 = clamp(d38);
      return d38 * d38 * d38 * (d38 * (d38 * 6.0 - 15.0) + 10.0);
   }

   private static double overshoot(double d39) {
      d39 = clamp(d39);
      double d40 = d39 - 1.0;
      return 1.0 + 2.4 * d40 * d40 * d40 + 1.4 * d40 * d40;
   }

   public record ButtonPose(double x, double lift, double clip, double alpha) {
   }

   public static final class Factory {
      private boolean flag;

      public TitleIntroAnimation getTitleIntroAnimation() {
         return new TitleIntroAnimation(this, !this.flag);
      }
   }

   public record IconPose(double x, double y, double size, double rotation, double alpha) {
   }

   public record LogoPose(double x, double y, double size, double stretch, double rotation) {
   }

   public static enum Stage {
      WAITING,
      REVEAL,
      RETURN,
      ACTIVE;
   }

   public record Transform(double x, double y, double scaleX, double scaleY, double rotation, double alpha) {
      public static final TitleIntroAnimation.Transform REST = new TitleIntroAnimation.Transform(0.0, 0.0, 1.0, 1.0, 0.0, 1.0);
   }
}
