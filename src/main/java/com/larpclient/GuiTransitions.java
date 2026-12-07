package com.larpclient;

import java.util.List;
import org.joml.Matrix3x2f;

public final class GuiTransitions {
   public static final List<String> STRINGS = List.of("Fade", "Tilt", "Slide", "Pop", "Zoom", "CRT");

   private GuiTransitions() {
   }

   public static Matrix3x2f transform(String text, double d, double d2, double d3) {
      float f = (float)Math.clamp(d, 0.0, 1.0);
      Matrix3x2f matrix3x2f = new Matrix3x2f();
      if (text.equals("Slide")) {
         return matrix3x2f;
      } else {
         matrix3x2f.translate((float)d2, (float)d3);
         switch (text) {
            case "Pop":
               matrix3x2f.translate(0.0F, (1.0F - f) * 13.0F).scale(0.9F + 0.1F * (float)AnimatedValue.Easing.BACK_OUT.apply(f));
               break;
            case "Zoom":
               matrix3x2f.scale(0.55F + 0.45F * f);
               break;
            case "CRT":
               matrix3x2f.scale(Math.max(0.003F, easeIn(f)), 0.01F + 0.99F * easeOut(f));
               break;
            case "Tilt":
               matrix3x2f.rotate((float)Math.toRadians((1.0F - f) * -22.0F));
               matrix3x2f.scale(1.0F, (float)Math.cos(Math.toRadians((1.0F - f) * 12.0F)));
               matrix3x2f.scale(0.5F + f * 0.5F);
               break;
            default:
               matrix3x2f.scale(0.5F + f * 0.5F);
         }

         return matrix3x2f.translate((float)(-d2), (float)(-d3));
      }
   }

   public static double progress(String text2, double d4) {
      double d5 = Math.clamp(d4, 0.0, 1.0);
      return text2.equals("CRT") ? Math.min(1.0, d5 * 4.0) : d5;
   }

   public static double alpha(String text3, double d6) {
      return text3.equals("CRT") ? (1.0F - easeOut((float)Math.clamp(d6, 0.0, 1.0))) * 0.85 : 0.0;
   }

   private static float easeIn(float f2) {
      return (float)AnimatedValue.Easing.CUBIC_OUT.apply(Math.min(1.0F, f2 / 0.4F));
   }

   private static float easeOut(float f3) {
      return (float)AnimatedValue.Easing.CUBIC_OUT.apply(Math.max(0.0F, (f3 - 0.35F) / 0.65F));
   }
}
