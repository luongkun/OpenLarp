package com.larpclient;

import java.util.Locale;
import java.util.function.BiPredicate;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public final class ActionOwnership {
   public static final float FLOAT_VALUE = 1.15F;
   public static final double DOUBLE_VALUE = 0.35;
   public static final double DOUBLE_VALUE2 = -0.3;
   public static final double DOUBLE_VALUE3 = 0.1;
   public static final double DOUBLE_VALUE4 = 16.0;
   public static final double DOUBLE_VALUE5 = 1.8;
   public static final double DOUBLE_VALUE6 = 0.3;

   public static int bestMaceSlot(ActionOwnership.Snapshot[] snapshots, boolean flag, boolean flag2) {
      int i = -1;
      int i2 = 0;
      float f = 0.0F;

      for (ActionOwnership.Snapshot snapshot : snapshots) {
         if (snapshot != null && snapshot.mace() && !snapshot.breaksNextUse() && (flag || snapshot.breach() != 0)) {
            int i3 = flag && flag2 && snapshot.windBurst() > 0 ? 1 : 0;
            if (i < 0 || (i2 == 0 || i3 != 0) && (i2 != i3 || !(snapshot.damage() <= f))) {
               i = snapshot.slot();
               i2 = i3;
               f = snapshot.damage();
            }
         }
      }

      return i;
   }

   public static boolean isChargeReady(boolean flag3, float f2, float f3) {
      return flag3 || !(f2 < f3 * 1.15F);
   }

   public static double smashCurve(double d) {
      if (d <= 3.0) {
         return 4.0 * d;
      } else {
         return d <= 8.0 ? 12.0 + 2.0 * (d - 3.0) : 22.0 + d - 8.0;
      }
   }

   public static float fallBonus(float f4, float f5, float f6, int i4) {
      float f7 = Math.clamp(f5 - f4 / (2.0F + f6 / 4.0F), f5 * 0.2F, 20.0F) / 25.0F;
      return f4 * (1.0F - Math.clamp(f7 - 0.15F * i4, 0.0F, 1.0F));
   }

   public static float maceDamageEstimate(
      double d2, float f8, double d3, boolean flag4, boolean flag5, int i5, boolean flag6, int i6, float f9, float f10, int i7
   ) {
      float f11 = (float)(1.0 + d2) * (0.2F + 0.8F * f8 * f8);
      if (flag4 && flag5) {
         f11 += (float)(smashCurve(d3) + 0.5 * i5 * d3);
      }

      if (flag6) {
         f11 *= 1.5F;
      }

      if (i6 > 0) {
         f11 += f8 * (0.5F * i6 + 0.5F);
      }

      return fallBonus(f11, f9, f10, i7);
   }

   public static boolean canSmash(boolean flag7, boolean flag8, boolean flag9, double d4, double d5, boolean flag10, boolean flag11, boolean flag12) {
      return flag7 && !flag8 && flag9 && d4 >= d5 && (flag10 || flag11 && flag12);
   }

   public static boolean shouldSwap(boolean flag13, boolean flag14, float f12, float f13, int i8, boolean flag15) {
      int i9 = f12 <= 0.9F && f13 > 0.9F ? 1 : 0;
      return flag13 && (flag14 || i9 != 0 || i8 > 0 || flag15);
   }

   public static ActionOwnership.Timing timingOf(String text, boolean flag16, boolean flag17, boolean flag18, boolean flag19) {
      if (!flag16 || flag17 || !flag18) {
         return ActionOwnership.Timing.NONE;
      } else if (flag19 && !"Off".equals(text)) {
         return "Next Tick".equals(text) ? ActionOwnership.Timing.NEXT_TICK : ActionOwnership.Timing.SAME_TICK;
      } else {
         return ActionOwnership.Timing.BREAK_ONLY;
      }
   }

   public static String describeBlocker(
      boolean flag20,
      boolean flag21,
      boolean flag22,
      boolean flag23,
      boolean flag24,
      boolean flag25,
      boolean flag26,
      double d6,
      double d7,
      boolean flag27,
      boolean flag28,
      boolean flag29,
      boolean flag30
   ) {
      if (flag20) {
         return "another action this tick";
      } else if (flag21) {
         return "your own click this tick";
      } else if (flag22) {
         return "an item use this tick";
      } else if (flag23) {
         return "another rotation owner";
      } else if (!flag24) {
         return "busy hands";
      } else if (!flag25) {
         return "not falling";
      } else if (!flag26) {
         return "fall of 1.5 blocks not reached";
      } else if (d6 < d7) {
         return String.format(Locale.ROOT, "fall %.1f under Min Fall %.1f", d6, d7);
      } else if (flag27) {
         return "smash already landed this fall";
      } else if (flag28) {
         return "waiting for the server to confirm the last smash";
      } else if (!flag29) {
         return "no usable mace";
      } else {
         return !flag30 ? "facing not on the target yet" : null;
      }
   }

   public static boolean isFallingFast(double d8, double d9, int i10, int i11) {
      return d8 < -0.3 && d9 > -0.1 || i11 > i10;
   }

   public static int cooldownTicks(int i12) {
      return Math.max(0, i12) + 3;
   }

   public static double attackWindow(double d10, boolean flag31, double d11, int i13, double d12) {
      return flag31 && !(d11 <= 0.0) ? Math.max(d10, Math.min(16.0, d12 + d11 * (Math.max(0, i13) + 1))) : d10;
   }

   public static double lerpDamage(double d13, double d14, double d15) {
      double d16 = Math.max(0.0, d14 - (d15 + 1.8));
      return !(d13 <= 0.0) && !(d16 >= d13) ? Math.sqrt(d13 * d13 - d16 * d16) + 0.3 : 0.0;
   }

   public static boolean hasClearPath(
      boolean flag32, double d17, Vec3d vec, Vec3d vec2, Box box, Vec3d vec3, float f14, Vec3d vec4, BiPredicate<Vec3d, Vec3d> biPredicate
   ) {
      double d18 = d17 - 0.35;
      if (flag32 && !(d18 <= 0.0)) {
         Vec3d vec5 = vec.add(vec2);
         Box box2 = box.offset(vec3).expand(f14);
         return box2.contains(vec5) ? true : box2.raycast(vec5, vec5.add(vec4.multiply(d18))).filter(arg -> biPredicate.test(vec5, arg)).isPresent();
      } else {
         return false;
      }
   }

   private ActionOwnership() {
   }

   public record Snapshot(int slot, boolean mace, boolean breaksNextUse, int breach, int windBurst, float damage) {
   }

   public static enum Timing {
      NONE,
      SAME_TICK,
      NEXT_TICK,
      BREAK_ONLY;
   }
}
