package com.larpclient;

import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.RotationAxis;

public final class SwingAnimations {
   public static final String[] STRINGS = new String[]{
      "Mode 1",
      "Mode 2",
      "Mode 3",
      "Mode 4",
      "Mode 5",
      "Module 1",
      "Module 2",
      "Module 3",
      "Module 4",
      "Module 5",
      "Module 6",
      "Module 7",
      "Module 8",
      "360",
      "Slant",
      "Triangle",
      "Shift",
      "Break",
      "Lunge",
      "Spear",
      "Down",
      "Jelly",
      "Shake"
   };

   private SwingAnimations() {
   }

   public static float clamp01(float f) {
      return Float.isFinite(f) ? Math.clamp(f, 0.0F, 1.0F) : 0.0F;
   }

   public static int fadeColor(int i, double d) {
      double d2 = Double.isFinite(d) ? Math.clamp(d, 0.25, 3.0) : 1.0;
      return Math.max(1, (int)Math.round(i * d2));
   }

   public static float swingCurve(float f2, boolean flag2, float f3, float f4) {
      float f5 = clamp01(f2);
      if (Math.abs(f4 - 1.0F) > 0.001F) {
         f5 = (float)Math.pow(f5, f4);
      }

      if (!flag2) {
         return f5;
      } else {
         float f6 = f5 < 0.5F ? 4.0F * f5 * f5 * f5 : 1.0F - (float)Math.pow(-2.0F * f5 + 2.0F, 3.0) / 2.0F;
         return f5 + (f6 - f5) * Math.clamp(f3, 0.0F, 1.0F);
      }
   }

   private static void rotateX(MatrixStack matrices, float f7) {
      matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(f7));
   }

   private static void rotateY(MatrixStack matrices2, float f8) {
      matrices2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f8));
   }

   private static void rotateZ(MatrixStack matrices3, float f9) {
      matrices3.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f9));
   }

   private static void baseTransform(MatrixStack matrices4, float f10) {
      matrices4.translate(f10 * 0.56F, -0.52F, -0.72F);
   }

   private static void offset(MatrixStack matrices5, float f11, float f12) {
      matrices5.translate(
         f11 * -0.4F * (float)Math.sin(Math.sqrt(f12) * Math.PI),
         0.2F * (float)Math.sin(Math.sqrt(f12) * 2.0 * Math.PI),
         -0.2F * (float)Math.sin(f12 * Math.PI)
      );
   }

   private static void rotateAll(MatrixStack matrices6, float f13, float f14) {
      float f15 = (float)Math.sin(Math.sqrt(f14) * Math.PI);
      rotateY(matrices6, f13 * (45.0F - 20.0F * (float)Math.sin(f14 * f14 * Math.PI)));
      rotateZ(matrices6, f13 * -20.0F * f15);
      rotateX(matrices6, -80.0F * f15);
      rotateY(matrices6, f13 * -45.0F);
   }

   public static void apply(MatrixStack matrices7, String text, boolean flag3, float f16, SwingAnimations.Params params, SwingAnimations.SwingTracker swingTracker) {
      float f17 = swingCurve(f16, params.smooth, params.smoothAmount, params.curve);
      float f18 = (float)Math.sin(Math.sqrt(f17) * Math.PI);
      float f19 = (float)Math.sin(f17 * Math.PI);
      float f20 = flag3 ? -1.0F : 1.0F;
      float f21 = params.strength * 10.0F;
      if (text.equals("Module 8")) {
         offset(matrices7, f20, f17);
      }

      baseTransform(matrices7, f20);
      if (!text.equals("Mode 1") && !text.equals("Module 8")) {
         switch (text) {
            case "Mode 2":
               rotateX(matrices7, 50.0F);
               rotateY(matrices7, f20 * -60.0F);
               rotateZ(matrices7, f20 * (110.0F + params.legacyStrength * f18));
               return;
            case "Mode 3":
               rotateX(matrices7, 50.0F);
               rotateY(matrices7, f20 * (-30.0F * (1.0F - f18) - 30.0F + (params.legacyStrength - 20.0F) * f18));
               rotateZ(matrices7, f20 * 110.0F);
               return;
            case "Mode 4":
               rotateY(matrices7, f20 * 90.0F);
               rotateZ(matrices7, f20 * -30.0F);
               rotateX(matrices7, -80.0F - params.legacyStrength * f19);
               return;
            case "Mode 5":
               rotateX(matrices7, -360.0F * f17);
               return;
            default:
               if (params.down > 0.0F) {
                  matrices7.translate(0.0F, -params.down * 0.18F * f19, 0.0F);
               }

               switch (text) {
                  case "Module 1":
                     rotateY(matrices7, f20 * (-45.0F - 20.0F * f18));
                     rotateZ(matrices7, f20 * -20.0F * f18);
                     rotateX(matrices7, -80.0F * f18);
                     rotateY(matrices7, f20 * 45.0F);
                     rotateX(matrices7, -f21 * f19);
                     break;
                  case "Module 2":
                     matrices7.translate(0.0F, 0.15F, -0.3F - params.distance);
                     rotateY(matrices7, f20 * 90.0F);
                     rotateZ(matrices7, f20 * -60.0F);
                     rotateX(matrices7, -params.angle - f21 * f19);
                     break;
                  case "Module 3":
                     rotateX(matrices7, f17 * (float) Math.PI - f21 * f19);
                     break;
                  case "Module 4":
                     matrices7.translate(0.0F, 0.15F, -0.3F - params.distance);
                     rotateY(matrices7, f20 * 70.0F);
                     rotateZ(matrices7, f20 * -30.0F);
                     matrices7.scale(0.9F, 0.9F, 0.9F);
                     rotateX(matrices7, -params.angle - f21 * f19);
                     break;
                  case "Module 5":
                     rotateY(matrices7, f20 * 45.0F);
                     rotateX(matrices7, -20.0F * f19);
                     rotateZ(matrices7, f20 * -20.0F * f19);
                     rotateX(matrices7, -80.0F * f19);
                     rotateY(matrices7, f20 * -45.0F);
                     break;
                  case "Module 6":
                     rotateY(matrices7, f20 * (45.0F - 20.0F * f19));
                     rotateZ(matrices7, f20 * -20.0F * f19);
                     rotateX(matrices7, -80.0F * f19);
                     rotateY(matrices7, f20 * -45.0F);
                     rotateX(matrices7, -f21 * f19);
                     break;
                  case "Module 7":
                     matrices7.translate(0.0F, 0.0F, -0.1F * params.strength * f19);
                     rotateY(matrices7, f20 * 75.0F);
                     rotateZ(matrices7, f20 * (-37.5F * f19 - 60.0F));
                     rotateX(matrices7, -75.0F);
                     break;
                  case "360":
                     rotateX(matrices7, -360.0F * f17);
                     break;
                  case "Slant":
                     matrices7.translate(0.0F, 0.0F, -(0.3F + params.distance) * f19);
                     rotateX(matrices7, -35.0F * f19);
                     rotateZ(matrices7, f20 * 35.0F * f19);
                     break;
                  case "Triangle":
                     float f23 = swingTracker.progress(clamp01(f16), f17);
                     matrices7.translate(0.0F, 0.02F * f19, -params.distance * 0.35F * f19);
                     rotateY(matrices7, f20 * 45.0F);
                     rotateX(matrices7, -f23);
                     rotateZ(matrices7, f20 * 10.0F * f19);
                     rotateY(matrices7, f20 * -45.0F);
                     break;
                  case "Shift":
                  case "Break":
                     matrices7.translate(f20 * 0.18F, 0.17F, -0.35F - params.distance);
                     rotateY(matrices7, f20 * 90.0F);
                     rotateZ(matrices7, f20 * (text.equals("Shift") ? -60 : -30));
                     rotateX(matrices7, -90.0F - f21 * f19 + params.turn);
                     break;
                  case "Lunge":
                     matrices7.translate(f20 * (0.22F + 0.2F * f19), -0.04F + 0.1F * f19, -0.35F - params.distance - 0.28F * f19);
                     rotateY(matrices7, f20 * (45.0F - f19 * f21 * 0.35F));
                     rotateZ(matrices7, f20 * f19 * -f21 * 0.3F);
                     rotateX(matrices7, -f19 * f21);
                     rotateY(matrices7, f20 * 30.0F);
                     break;
                  case "Spear":
                     matrices7.translate(0.0F, 0.07F, -0.18F - params.distance - 0.22F * f19);
                     matrices7.scale(1.0F, 1.0F, 1.0F + f19 * params.strength * 0.03F);
                     rotateX(matrices7, -90.0F);
                     rotateY(matrices7, f20 * 20.0F);
                     break;
                  case "Down":
                     matrices7.translate(f20 * -0.18F * f19, 0.05F + 0.18F * f19, -0.22F - params.distance);
                     rotateY(matrices7, f20 * 65.0F);
                     rotateZ(matrices7, f20 * 5.0F);
                     rotateX(matrices7, -110.0F - 80.0F * f19);
                     break;
                  case "Jelly":
                     matrices7.translate(0.0F, 0.04F, -0.2F - params.distance - 0.2F * f19);
                     rotateY(matrices7, f20 * 35.0F);
                     matrices7.scale(1.0F, 1.0F, 1.0F + f19 * f17 * params.strength * 0.06F);
                     rotateX(matrices7, -90.0F);
                     break;
                  case "Shake":
                     float f22 = (float)Math.sin(f17 * Math.PI * 8.0) * params.strength;
                     matrices7.translate(0.0F, 0.04F * f19, -0.2F - params.distance * 0.5F);
                     rotateY(matrices7, f20 * (110.0F + f22));
                     rotateX(matrices7, -110.0F);
                     rotateY(matrices7, f20 * 75.0F);
                     rotateX(matrices7, 35.0F + f22);
                     break;
                  default:
                     throw new IllegalArgumentException("Unknown swing mode: " + text);
               }
         }
      } else {
         rotateAll(matrices7, f20, f17);
      }
   }

   public record Params(
      float legacyStrength, float strength, float angle, float turn, float down, float distance, boolean smooth, float smoothAmount, float curve
   ) {
   }

   public static final class SwingTracker {
      private boolean flag = true;
      private int intValue;
      private int intValue2;

      public float progress(float f24, float f25) {
         if (f24 < 0.03F) {
            this.flag = true;
            return this.intValue * 120.0F;
         } else {
            if (this.flag && f24 > 0.08F) {
               this.intValue2 = this.intValue;
               this.intValue = (this.intValue + 1) % 3;
               this.flag = false;
            }

            return this.intValue2 * 120.0F + f25 * 120.0F;
         }
      }

      public void reset() {
         this.flag = true;
         this.intValue = this.intValue2 = 0;
      }
   }
}
