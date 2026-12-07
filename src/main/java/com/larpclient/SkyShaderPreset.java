package com.larpclient;

public final class SkyShaderPreset {
   private SkyShaderPreset() {
   }

   public static int color(String text, int i, float f) {
      double[] ds = new double[]{(i >> 16 & 0xFF) / 255.0, (i >> 8 & 0xFF) / 255.0, (i & 0xFF) / 255.0};
      double d = f * 100.0;

      double[] ds2 = switch (text) {
         case "Water" -> scale(ds, 0.2);
         case "Caustic" -> scale(ds, 0.25);
         case "Nebula" -> scale(ds, 0.5 * d + 0.1);
         case "Aurora" -> lerp(vec(0.0186, 0.028, 0.059), ds, 0.044 * d);
         case "Starfall" -> tonemap(lerp(vec(0.0109, 0.0163, 0.0388), ds, 0.0157 * d));
         case "BlackHole" -> vec(0.006, 0.006, 0.01);
         case "Plasma" -> scale(ds, 0.65 * d);
         case "Voronoi" -> scale(ds, 0.3 * d);
         case "Core Caustic" -> auroraPalette(saturate(ds));
         case "Core Nebula" -> waterPalette(saturate(ds));
         case "Sunset" -> causticPalette(saturate(ds));
         case "Thunderstorm" -> nebulaPalette(saturate(ds));
         default -> scale(ds, 0.2);
      };
      return 0xFF000000 | toByte(ds2[0]) << 16 | toByte(ds2[1]) << 8 | toByte(ds2[2]);
   }

   private static double[] auroraPalette(double[] ds3) {
      double[] ds4 = mix(ds3, vec(1.0, 1.0, 1.0), 0.55);
      return gamma(lerp(scale(ds3, 0.46275), ds4, 0.018), 0.55);
   }

   private static double[] waterPalette(double[] ds5) {
      double[] ds6 = lerp(scale(ds5, 0.16), vec(0.004, 0.003, 0.014), 1.0);
      double[] ds7 = mix(ds6, scale(ds5, 0.55), 0.55);
      double[] ds8 = mix(ds5, vec(1.0, 0.54, 0.2), 0.42);
      double[] ds9 = mix(ds5, vec(0.16, 0.52, 1.0), 0.45);
      ds7 = lerp(ds7, mix(ds9, ds8, 0.5), 0.42);
      ds7 = lerp(ds7, mix(scale(ds6, 2.0), ds8, 0.55), 0.35);
      return gamma(ds7, 0.45);
   }

   private static double[] nebulaPalette(double[] ds10) {
      double[] ds11 = vec(0.064, 0.071, 0.088);
      ds11 = mix(ds11, multiply(ds11, lerp(vec(0.55, 0.55, 0.55), ds10, 0.9)), 0.34);
      return vec(1.0 - Math.exp(-ds11[0] * 1.15), 1.0 - Math.exp(-ds11[1] * 1.15), 1.0 - Math.exp(-ds11[2] * 1.15));
   }

   private static double[] causticPalette(double[] ds12) {
      double[] ds13 = multiply(vec(1.0, 0.62, 0.25), lerp(vec(0.835, 0.835, 0.835), ds12, 0.264));
      ds13 = lerp(ds13, vec(1.0, 0.65, 0.25), 0.075);
      ds13 = lerp(ds13, vec(1.0, 0.85, 0.4), 0.068);
      ds13 = lerp(ds13, vec(1.0, 0.9, 0.7), 0.0175);
      ds13 = lerp(ds13, vec(1.0, 0.65, 0.3), 0.014);
      ds13 = lerp(ds13, vec(1.0, 0.72, 0.38), 0.077);
      double[] ds14 = mix(vec(0.45, 0.05, 0.1), vec(1.0, 0.62, 0.25), 0.6);
      ds13 = mix(ds13, lerp(scale(ds13, 0.85), ds14, 0.25), 0.55);
      return gamma(ds13, 0.45);
   }

   private static double[] gamma(double[] ds15, double d2) {
      double[] ds16 = new double[3];

      for (int i2 = 0; i2 < 3; i2++) {
         ds16[i2] = Math.pow(Math.max(0.0, ds15[i2] / (1.0 + ds15[i2] * d2)), 0.92);
      }

      return ds16;
   }

   private static double[] saturate(double[] ds17) {
      return vec(Math.max(ds17[0], 0.05), Math.max(ds17[1], 0.05), Math.max(ds17[2], 0.05));
   }

   private static double[] tonemap(double[] ds18) {
      return vec(Math.tanh(ds18[0]), Math.tanh(ds18[1]), Math.tanh(ds18[2]));
   }

   private static double[] vec(double d3, double d4, double d5) {
      return new double[]{d3, d4, d5};
   }

   private static double[] scale(double[] ds19, double d6) {
      return vec(ds19[0] * d6, ds19[1] * d6, ds19[2] * d6);
   }

   private static double[] multiply(double[] ds20, double[] ds21) {
      return vec(ds20[0] * ds21[0], ds20[1] * ds21[1], ds20[2] * ds21[2]);
   }

   private static double[] lerp(double[] ds22, double[] ds23, double d7) {
      return vec(ds22[0] + ds23[0] * d7, ds22[1] + ds23[1] * d7, ds22[2] + ds23[2] * d7);
   }

   private static double[] mix(double[] ds24, double[] ds25, double d8) {
      return vec(ds24[0] + (ds25[0] - ds24[0]) * d8, ds24[1] + (ds25[1] - ds24[1]) * d8, ds24[2] + (ds25[2] - ds24[2]) * d8);
   }

   private static int toByte(double d9) {
      return (int)Math.round(Math.clamp(d9, 0.0, 1.0) * 255.0);
   }
}
