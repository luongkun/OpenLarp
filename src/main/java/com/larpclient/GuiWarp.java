package com.larpclient;

import com.larpclient.mixin.DrawContextAccessor;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.VertexConsumer;

public final class GuiWarp {
   public static final ScreenRect SCREEN_RECT = new ScreenRect(0, 0, 1, 1);
   private static final double DOUBLE_VALUE = -10000.0;
   private static GuiWarp.Warp warp;
   private static Object lock;
   private static GuiWarp.Warp warp2;
   private static boolean flag;
   private static int intValue;
   private static int intValue2 = -1;
   private static final double[] DOUBLES = new double[4];
   private static final double[] y = new double[4];
   private static boolean flag2;
   private static boolean flag3;
   private static Object lock2;
   private static double doubleValue = 1.0;
   private static double doubleValue2;
   private static double doubleValue3;
   private static final GuiWarp.WarpingVertexConsumer WARPING_VERTEX_CONSUMER = new GuiWarp.WarpingVertexConsumer();

   private GuiWarp() {
   }

   private static int clamp(double d, int i) {
      return (int)Math.clamp(d, 0.0, (double)Math.max(1, i));
   }

   public static void beginWarp(Object obj, GuiWarp.Warp warp3) {
      if (flag2 && lock != null) {
         System.arraycopy(DOUBLES, 0, y, 0, 4);
         lock2 = lock;
         flag3 = true;
      }

      flag2 = false;
      if (obj != lock2) {
         flag3 = false;
      }

      lock = warp3 == null ? null : obj;
      warp = warp3;
   }

   public static void renderWarped(DrawContext context, GuiWarp.Warp warp4, boolean flag4, Runnable task) {
      GuiWarp.WarpHooks warpHooks = (GuiWarp.WarpHooks)((DrawContextAccessor)context).larpGuiRenderState();
      warpHooks.larpWarpBegin(warp4, flag4);
      intValue++;

      try {
         task.run();
      } finally {
         intValue--;
         warpHooks.larpWarpEnd();
      }
   }

   public static boolean isActive() {
      return intValue > 0;
   }

   public static void setTilt(double d2, double d3, double d4) {
      doubleValue = Math.max(0.01, d2);
      doubleValue2 = d3;
      doubleValue3 = d4;
   }

   public static double[] bounds(Object obj2) {
      return flag3 && obj2 == lock2 ? (double[])y.clone() : null;
   }

   public static GuiWarp.Warp activeWarp(Object obj3) {
      return obj3 != null && obj3 == lock ? warp : null;
   }

   public static void setPanel(int i2, GuiWarp.Warp warp5, boolean flag5) {
      intValue2 = warp5 == null ? -1 : i2;
      warp2 = warp5;
      flag = flag5;
   }

   public static GuiWarp.Warp getWarp() {
      return intValue2 >= 0 ? warp2 : null;
   }

   private static void applyTilt(float f, float f2) {
      if (flag && intValue2 >= 0 && intValue2 <= 1) {
         double d5 = doubleValue2 + (f - doubleValue2) / doubleValue;
         double d6 = doubleValue3 + (f2 - doubleValue3) / doubleValue;
         if (!flag2) {
            DOUBLES[0] = DOUBLES[2] = d5;
            DOUBLES[1] = DOUBLES[3] = d6;
            flag2 = true;
         } else {
            DOUBLES[0] = Math.min(DOUBLES[0], d5);
            DOUBLES[1] = Math.min(DOUBLES[1], d6);
            DOUBLES[2] = Math.max(DOUBLES[2], d5);
            DOUBLES[3] = Math.max(DOUBLES[3], d6);
         }
      }
   }

   public static GuiWarp.WarpingVertexConsumer wrapDefault(VertexConsumer consumer, GuiWarp.Warp warp6, boolean flag6) {
      return wrap(consumer, warp6, flag6, null, GuiWarp.ClipMode.PLAIN);
   }

   public static GuiWarp.WarpingVertexConsumer wrap(VertexConsumer consumer2, GuiWarp.Warp warp7, boolean flag7, ScreenRect screenRect2, GuiWarp.ClipMode clipMode) {
      return WARPING_VERTEX_CONSUMER.init(consumer2, warp7, flag7, warp7.clipsFlat() && clipMode != GuiWarp.ClipMode.CORNERS ? screenRect2 : null, clipMode);
   }

   public static enum ClipMode {
      PLAIN,
      CORNERS,
      SIZED;
   }

   public static final class CurvedWarp implements GuiWarp.Warp {
      public static final double DOUBLE_VALUE = 0.02;
      private final double doubleValue;
      private final double doubleValue2;
      private final double doubleValue3;
      private final double doubleValue4;
      private final double doubleValue5;
      private final double doubleValue6;
      private final double y;
      private final double doubleValue7;
      private final double doubleValue8;
      private final double doubleValue9;
      private final double doubleValue10;
      private final double doubleValue11;
      private final double doubleValue12;
      private final double doubleValue13;
      private final double doubleValue14;
      private final double doubleValue15;
      private final double doubleValue16;
      private final double doubleValue17;

      public CurvedWarp(double d7, double d8, double d9, double d10, double d11, double d12, double d13, double d14, double d15) {
         this.doubleValue = d7;
         this.doubleValue2 = d8;
         this.doubleValue3 = d9;
         this.doubleValue4 = d10;
         this.doubleValue5 = d11;
         this.doubleValue6 = d12;
         this.y = d13;
         this.doubleValue7 = d14;
         this.doubleValue8 = d15;
         this.doubleValue9 = d11 * d15 - d12 * d14;
         this.doubleValue10 = d9 * d14 - d8 * d15;
         this.doubleValue11 = d8 * d12 - d9 * d11;
         this.doubleValue12 = d12 * d13 - d10 * d15;
         this.doubleValue13 = d7 * d15 - d9 * d13;
         this.doubleValue14 = d9 * d10 - d7 * d12;
         this.doubleValue15 = d10 * d14 - d11 * d13;
         this.doubleValue16 = d8 * d13 - d7 * d14;
         this.doubleValue17 = d7 * d11 - d8 * d10;
      }

      public double depth(double d16, double d17) {
         return this.y * d16 + this.doubleValue7 * d17 + this.doubleValue8;
      }

      @Override
      public boolean front(double d18, double d19) {
         return this.depth(d18, d19) >= 0.02;
      }

      @Override
      public boolean clipsFlat() {
         return true;
      }

      @Override
      public double[] forward(double d20, double d21) {
         double d22 = Math.max(0.02, this.depth(d20, d21));
         return new double[]{
            (this.doubleValue * d20 + this.doubleValue2 * d21 + this.doubleValue3) / d22,
            (this.doubleValue4 * d20 + this.doubleValue5 * d21 + this.doubleValue6) / d22
         };
      }

      @Override
      public double[] inverse(double d23, double d24) {
         double d25 = this.doubleValue9 * d23 + this.doubleValue10 * d24 + this.doubleValue11;
         double d26 = this.doubleValue12 * d23 + this.doubleValue13 * d24 + this.doubleValue14;
         double d27 = this.doubleValue15 * d23 + this.doubleValue16 * d24 + this.doubleValue17;
         if (Math.abs(d27) < 1.0E-12) {
            return new double[]{-10000.0, -10000.0};
         } else {
            double d28 = d25 / d27;
            double d29 = d26 / d27;
            return Double.isFinite(d28) && Double.isFinite(d29) && this.front(d28, d29) ? new double[]{d28, d29} : new double[]{-10000.0, -10000.0};
         }
      }

      @Override
      public double[] bounds(double d30, double d31, double d32, double d33) {
         double[][] ds = new double[][]{{d30, d31}, {d30, d33}, {d32, d33}, {d32, d31}};
         double d34 = Double.POSITIVE_INFINITY;
         double d35 = d34;
         double d36 = Double.NEGATIVE_INFINITY;
         double d37 = d36;
         byte b = 0;

         for (int i3 = 0; i3 < 4; i3++) {
            double[] ds2 = ds[i3];
            double[] ds3 = ds[i3 + 1 & 3];
            double d38 = this.depth(ds2[0], ds2[1]) - 0.02;
            double d39 = this.depth(ds3[0], ds3[1]) - 0.02;
            if (d38 >= 0.0) {
               double[] ds4 = this.forward(ds2[0], ds2[1]);
               b = 1;
               d34 = Math.min(d34, ds4[0]);
               d35 = Math.min(d35, ds4[1]);
               d36 = Math.max(d36, ds4[0]);
               d37 = Math.max(d37, ds4[1]);
            }

            if (d38 >= 0.0 != d39 >= 0.0) {
               double d40 = d38 / (d38 - d39);
               double[] ds5 = this.forward(ds2[0] + (ds3[0] - ds2[0]) * d40, ds2[1] + (ds3[1] - ds2[1]) * d40);
               b = 1;
               d34 = Math.min(d34, ds5[0]);
               d35 = Math.min(d35, ds5[1]);
               d36 = Math.max(d36, ds5[0]);
               d37 = Math.max(d37, ds5[1]);
            }
         }

         return b != 0 ? new double[]{d34, d35, d36, d37} : new double[]{-10000.0, -10000.0, -10000.0, -10000.0};
      }
   }

   public record TiltWarp(double pivotX, double pivotY, double targetX, double targetY, double scale, double sin, double cos, double focal)
      implements GuiWarp.Warp {
      public static GuiWarp.TiltWarp ofAsXt_Type_n(double d41, double d42, double d43, double d44, double d45, double d46, double d47) {
         return new GuiWarp.TiltWarp(d41, d42, d43, d44, d45, Math.sin(d46), Math.cos(d46), d47);
      }

      @Override
      public double[] forward(double d48, double d49) {
         double d50 = (d48 - this.pivotX) * this.scale;
         double d51 = (d49 - this.pivotY) * this.scale;
         double d52 = this.focal / Math.max(this.focal * 0.2, this.focal + d50 * this.sin);
         return new double[]{this.targetX + d50 * this.cos * d52, this.targetY + d51 * d52};
      }

      @Override
      public double[] inverse(double d53, double d54) {
         double d55 = d53 - this.targetX;
         double d56 = d54 - this.targetY;
         double d57 = this.focal * this.cos - d55 * this.sin;
         if (d57 <= this.focal * 0.001) {
            return new double[]{-10000.0, -10000.0};
         } else {
            double d58 = d55 * this.focal / d57;
            double d59 = this.focal / Math.max(this.focal * 0.2, this.focal + d58 * this.sin);
            return new double[]{this.pivotX + d58 / this.scale, this.pivotY + d56 / d59 / this.scale};
         }
      }

      @Override
      public double[] bounds(double d60, double d61, double d62, double d63) {
         double[] ds6 = this.forward(d60, d61);
         double[] ds7 = this.forward(d60, d63);
         double[] ds8 = this.forward(d62, d63);
         double[] ds9 = this.forward(d62, d61);
         return new double[]{
            Math.min(Math.min(ds6[0], ds7[0]), Math.min(ds8[0], ds9[0])),
            Math.min(Math.min(ds6[1], ds7[1]), Math.min(ds8[1], ds9[1])),
            Math.max(Math.max(ds6[0], ds7[0]), Math.max(ds8[0], ds9[0])),
            Math.max(Math.max(ds6[1], ds7[1]), Math.max(ds8[1], ds9[1]))
         };
      }
   }

   public interface Warp {
      double[] forward(double var1, double var3);

      double[] inverse(double var1, double var3);

      double[] bounds(double var1, double var3, double var5, double var7);

      default boolean front(double d64, double d65) {
         return true;
      }

      default boolean clipsFlat() {
         return false;
      }

      default ScreenRect warpedRect(ScreenRect screenRect3, int i4, int i5) {
         if (screenRect3 == null) {
            return null;
         } else {
            double[] ds10 = this.bounds(screenRect3.getLeft(), screenRect3.getTop(), screenRect3.getRight(), screenRect3.getBottom());
            int i6 = GuiWarp.clamp(Math.floor(ds10[0]), i4);
            int i7 = GuiWarp.clamp(Math.floor(ds10[1]), i5);
            int i8 = GuiWarp.clamp(Math.ceil(ds10[2]), i4);
            int i9 = GuiWarp.clamp(Math.ceil(ds10[3]), i5);
            return i8 > i6 && i9 > i7 ? new ScreenRect(i6, i7, i8 - i6, i9 - i7) : GuiWarp.SCREEN_RECT;
         }
      }
   }

   public interface WarpHooks {
      void larpWarpBegin(GuiWarp.Warp var1, boolean var2);

      void larpWarpEnd();
   }

   public static final class WarpingVertexConsumer implements VertexConsumer {
      private static final float FLOAT_VALUE = 12.0F;
      private static final int INT_VALUE = 1;
      private static final int INT_VALUE2 = 2;
      private static final int INT_VALUE3 = 4;
      private static final int INT_VALUE4 = 8;
      private static final int INT_VALUE5 = 16;
      private static final int INT_VALUE6 = 32;
      private VertexConsumer vertexConsumer;
      private GuiWarp.Warp warp;
      private ScreenRect screenRect;
      private boolean x;
      private boolean flag;
      private boolean flag2;
      private int intValue = -1;
      private int intValue2;
      private int intValue3;
      private int intValue4;
      private final float[] floats = new float[4];
      private final float[] floats2 = new float[4];
      private final float[] floats3 = new float[4];
      private final float[] floats4 = new float[4];
      private final float[] floats5 = new float[4];
      private final int[] ints = new int[4];
      private final int[] ints2 = new int[4];
      private final int[] ints3 = new int[4];
      private final int[] ints4 = new int[4];
      private final int[] ints5 = new int[4];
      private float floatValue;
      private float floatValue2;
      private float floatValue3;
      private float floatValue4;

      private GuiWarp.WarpingVertexConsumer init(VertexConsumer consumer3, GuiWarp.Warp warp8, boolean flag8, ScreenRect screenRect4, GuiWarp.ClipMode clipMode2) {
         this.vertexConsumer = consumer3;
         this.warp = warp8;
         this.x = flag8;
         this.screenRect = screenRect4;
         this.flag = clipMode2 == GuiWarp.ClipMode.CORNERS;
         this.flag2 = clipMode2 == GuiWarp.ClipMode.SIZED;
         this.intValue = -1;
         this.intValue2 = 0;
         return this;
      }

      public void flush() {
         if (this.intValue == 3) {
            this.emitQuad();
         } else {
            for (int i10 = 0; i10 <= this.intValue; i10++) {
               this.emit(i10);
            }
         }

         this.intValue = -1;
         this.intValue2 = 0;
         this.vertexConsumer = null;
      }

      @Override
      public VertexConsumer vertex(float f3, float f4, float f5) {
         GuiWarp.applyTilt(f3, f4);
         if (!this.x) {
            double[] ds11 = this.warp.forward(f3, f4);
            this.vertexConsumer.vertex((float)ds11[0], (float)ds11[1], f5);
            return this;
         } else {
            if (this.intValue == 3) {
               this.emitQuad();
               this.intValue = -1;
               this.intValue2 = 0;
            }

            this.intValue++;
            this.floats[this.intValue] = f3;
            this.floats2[this.intValue] = f4;
            this.floats3[this.intValue] = f5;
            return this;
         }
      }

      @Override
      public VertexConsumer color(int i11, int i12, int i13, int i14) {
         return this.color((i14 & 0xFF) << 24 | (i11 & 0xFF) << 16 | (i12 & 0xFF) << 8 | i13 & 0xFF);
      }

      @Override
      public VertexConsumer color(int i15) {
         if (!this.x) {
            this.vertexConsumer.color(i15);
            return this;
         } else {
            this.ints[this.intValue] = i15;
            this.intValue2 |= 1;
            return this;
         }
      }

      @Override
      public VertexConsumer texture(float f6, float f7) {
         if (!this.x) {
            this.vertexConsumer.texture(f6, f7);
            return this;
         } else {
            this.floats4[this.intValue] = f6;
            this.floats5[this.intValue] = f7;
            this.intValue2 |= 2;
            return this;
         }
      }

      @Override
      public VertexConsumer overlay(int i16, int i17) {
         if (!this.x) {
            this.vertexConsumer.overlay(i16, i17);
            return this;
         } else {
            this.ints2[this.intValue] = i16;
            this.ints3[this.intValue] = i17;
            this.intValue2 |= 4;
            return this;
         }
      }

      @Override
      public VertexConsumer light(int i18, int i19) {
         if (!this.x) {
            this.vertexConsumer.light(i18, i19);
            return this;
         } else {
            this.ints4[this.intValue] = i18;
            this.ints5[this.intValue] = i19;
            this.intValue2 |= 8;
            return this;
         }
      }

      @Override
      public VertexConsumer normal(float f8, float f9, float f10) {
         if (!this.x) {
            this.vertexConsumer.normal(f8, f9, f10);
            return this;
         } else {
            this.floatValue = f8;
            this.floatValue2 = f9;
            this.floatValue3 = f10;
            this.intValue2 |= 16;
            return this;
         }
      }

      @Override
      public VertexConsumer lineWidth(float f11) {
         if (!this.x) {
            this.vertexConsumer.lineWidth(f11);
            return this;
         } else {
            this.floatValue4 = f11;
            this.intValue2 |= 32;
            return this;
         }
      }

      private void emit(int i20) {
         double[] ds12 = this.warp.forward(this.floats[i20], this.floats2[i20]);
         this.vertexConsumer.vertex((float)ds12[0], (float)ds12[1], this.floats3[i20]);
         if ((this.intValue2 & 1) != 0) {
            this.vertexConsumer.color(this.ints[i20]);
         }

         if ((this.intValue2 & 2) != 0) {
            this.vertexConsumer.texture(this.floats4[i20], this.floats5[i20]);
         }

         if ((this.intValue2 & 4) != 0) {
            this.vertexConsumer.overlay(this.ints2[i20], this.ints3[i20]);
         }

         if ((this.intValue2 & 8) != 0) {
            this.vertexConsumer.light(this.ints4[i20], this.ints5[i20]);
         }

         if ((this.intValue2 & 16) != 0) {
            this.vertexConsumer.normal(this.floatValue, this.floatValue2, this.floatValue3);
         }

         if ((this.intValue2 & 32) != 0) {
            this.vertexConsumer.lineWidth(this.floatValue4);
         }

         if (this.flag2) {
            this.vertexConsumer.overlay(this.intValue3, this.intValue4);
         }
      }

      private void emitQuad() {
         if (this.flag2) {
            this.intValue3 = Math.clamp((long)Math.round((Math.abs(this.floats4[0]) - this.floats3[0]) * 64.0F), 0, 32767);
            this.intValue4 = Math.clamp((long)Math.round((Math.abs(this.floats5[0]) - this.floats3[0]) * 64.0F), 0, 32767);
         }

         if (this.flag) {
            for (int i24 = 0; i24 < 4; i24++) {
               if (!this.warp.front(this.floats[i24], this.floats2[i24])) {
                  return;
               }
            }

            for (int i25 = 0; i25 < 4; i25++) {
               this.emit(i25);
            }
         } else {
            float f12 = 0.0F;
            float f13 = 1.0F;
            float f14 = 0.0F;
            float f15 = 1.0F;
            if (this.screenRect != null) {
               float[] fs;
               float[] fs2;
               if (this.floats[0] == this.floats[1]
                  && this.floats[3] == this.floats[2]
                  && this.floats2[0] == this.floats2[3]
                  && this.floats2[1] == this.floats2[2]) {
                  fs = corners(this.floats[0], this.floats[3], this.screenRect.getLeft(), this.screenRect.getRight());
                  fs2 = corners(this.floats2[0], this.floats2[1], this.screenRect.getTop(), this.screenRect.getBottom());
               } else if (this.floats2[0] == this.floats2[1]
                  && this.floats2[3] == this.floats2[2]
                  && this.floats[0] == this.floats[3]
                  && this.floats[1] == this.floats[2]) {
                  fs = corners(this.floats2[0], this.floats2[3], this.screenRect.getTop(), this.screenRect.getBottom());
                  fs2 = corners(this.floats[0], this.floats[1], this.screenRect.getLeft(), this.screenRect.getRight());
               } else {
                  fs = fs2 = new float[]{0.0F, 1.0F};
               }

               if (fs == null || fs2 == null) {
                  return;
               }

               f12 = fs[0];
               f13 = fs[1];
               f14 = fs2[0];
               f15 = fs2[1];
            }

            int i26 = f12 == 0.0F && f13 == 1.0F && f14 == 0.0F && f15 == 1.0F ? 1 : 0;
            float f20 = 0.0F;

            for (int i21 = 0; i21 < 4; i21++) {
               int i22 = i21 + 1 & 3;
               f20 = Math.max(f20, (float)Math.hypot(this.floats[i22] - this.floats[i21], this.floats2[i22] - this.floats2[i21]));
            }

            f20 *= Math.max(f13 - f12, f15 - f14);
            int i27 = Math.clamp((long)((int)Math.ceil(f20 / 12.0F)), 1, 24);
            if (i27 == 1 && i26 != 0) {
               for (int i29 = 0; i29 < 4; i29++) {
                  if (!this.warp.front(this.floats[i29], this.floats2[i29])) {
                     return;
                  }
               }

               for (int i30 = 0; i30 < 4; i30++) {
                  this.emit(i30);
               }
            } else {
               for (int i28 = 0; i28 < i27; i28++) {
                  float f16 = f12 + (f13 - f12) * i28 / i27;
                  float f17 = f12 + (f13 - f12) * (i28 + 1) / i27;

                  for (int i23 = 0; i23 < i27; i23++) {
                     float f18 = f14 + (f15 - f14) * i23 / i27;
                     float f19 = f14 + (f15 - f14) * (i23 + 1) / i27;
                     if (this.isVisible(f16, f18) && this.isVisible(f16, f19) && this.isVisible(f17, f19) && this.isVisible(f17, f18)) {
                        this.emitWarped(f16, f18);
                        this.emitWarped(f16, f19);
                        this.emitWarped(f17, f19);
                        this.emitWarped(f17, f18);
                     }
                  }
               }
            }
         }
      }

      private static float[] corners(float f21, float f22, int i31, int i32) {
         if (f21 != f22) {
            float f23 = (i31 - f21) / (f22 - f21);
            float f24 = (i32 - f21) / (f22 - f21);
            float f25 = Math.max(0.0F, Math.min(f23, f24));
            float f26 = Math.min(1.0F, Math.max(f23, f24));
            return f26 > f25 ? new float[]{f25, f26} : null;
         } else {
            return f21 >= i31 && f21 <= i32 ? new float[]{0.0F, 1.0F} : null;
         }
      }

      private boolean isVisible(float f27, float f28) {
         float f29 = (1.0F - f27) * (1.0F - f28);
         float f30 = (1.0F - f27) * f28;
         float f31 = f27 * f28;
         float f32 = f27 * (1.0F - f28);
         return this.warp.front(bilinear(this.floats, f29, f30, f31, f32), bilinear(this.floats2, f29, f30, f31, f32));
      }

      private void emitWarped(float f33, float f34) {
         float f35 = (1.0F - f33) * (1.0F - f34);
         float f36 = (1.0F - f33) * f34;
         float f37 = f33 * f34;
         float f38 = f33 * (1.0F - f34);
         double[] ds13 = this.warp.forward(bilinear(this.floats, f35, f36, f37, f38), bilinear(this.floats2, f35, f36, f37, f38));
         this.vertexConsumer.vertex((float)ds13[0], (float)ds13[1], bilinear(this.floats3, f35, f36, f37, f38));
         if ((this.intValue2 & 1) != 0) {
            this.vertexConsumer.color(this.lerpColor(f35, f36, f37, f38));
         }

         if ((this.intValue2 & 2) != 0) {
            this.vertexConsumer.texture(bilinear(this.floats4, f35, f36, f37, f38), bilinear(this.floats5, f35, f36, f37, f38));
         }

         if ((this.intValue2 & 4) != 0) {
            this.vertexConsumer
               .overlay(Math.round(bilinearInt(this.ints2, f35, f36, f37, f38)), Math.round(bilinearInt(this.ints3, f35, f36, f37, f38)));
         }

         if ((this.intValue2 & 8) != 0) {
            this.vertexConsumer.light(Math.round(bilinearInt(this.ints4, f35, f36, f37, f38)), Math.round(bilinearInt(this.ints5, f35, f36, f37, f38)));
         }

         if ((this.intValue2 & 16) != 0) {
            this.vertexConsumer.normal(this.floatValue, this.floatValue2, this.floatValue3);
         }

         if ((this.intValue2 & 32) != 0) {
            this.vertexConsumer.lineWidth(this.floatValue4);
         }

         if (this.flag2) {
            this.vertexConsumer.overlay(this.intValue3, this.intValue4);
         }
      }

      private static float bilinear(float[] fs3, float f39, float f40, float f41, float f42) {
         return fs3[0] * f39 + fs3[1] * f40 + fs3[2] * f41 + fs3[3] * f42;
      }

      private static float bilinearInt(int[] is, float f43, float f44, float f45, float f46) {
         return is[0] * f43 + is[1] * f44 + is[2] * f45 + is[3] * f46;
      }

      private int lerpColor(float f47, float f48, float f49, float f50) {
         int i33 = 0;

         for (int i34 = 0; i34 < 32; i34 += 8) {
            float f51 = (this.ints[0] >>> i34 & 0xFF) * f47
               + (this.ints[1] >>> i34 & 0xFF) * f48
               + (this.ints[2] >>> i34 & 0xFF) * f49
               + (this.ints[3] >>> i34 & 0xFF) * f50;
            i33 |= Math.clamp((long)Math.round(f51), 0, 255) << i34;
         }

         return i33;
      }
   }
}
