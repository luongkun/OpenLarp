package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

public final class GuiTextureDrawing {
   public static void fill(DrawContext context, int i, int i2, int i3, int i4, int i5) {
      if (i3 > 0 && i4 > 0) {
         context.fill(i, i2, i + i3, i2 + i4, GuiScaleScope.apply(i5));
      }
   }

   public static void drawLine(DrawContext context2, float f, float f2, float f3, float f4, float f5, int i6) {
      float f6 = f3 - f;
      float f7 = f4 - f2;
      float f8 = (float)Math.hypot(f6, f7);
      if (!(f5 <= 0.0F) && i6 >>> 24 != 0 && Float.isFinite(f8)) {
         context2.getMatrices().pushMatrix();

         try {
            context2.getMatrices().translate(f, f2);
            context2.getMatrices().rotate((float)Math.atan2(f7, f6));
            context2.getMatrices().translate(-f5 / 2.0F, -f5 / 2.0F);
            context2.getMatrices().scale(f8 + f5, f5);
            context2.fill(0, 0, 1, 1, GuiScaleScope.apply(i6));
         } finally {
            context2.getMatrices().popMatrix();
         }
      }
   }

   public static void drawCrispOutline(DrawContext context3, int i7, int i8, int i9, boolean flag, int i10) {
      if (i9 > 0 && i10 >>> 24 != 0) {
         Matrix3x2fStack matrix3x2fStack = context3.getMatrices();
         float f9 = flag ? matrix3x2fStack.m00() : matrix3x2fStack.m11();
         float f10 = f9 * MinecraftClient.getInstance().getWindow().getScaleFactor();
         if (!(f10 <= 1.001F) && matrix3x2fStack.m01() == 0.0F && matrix3x2fStack.m10() == 0.0F) {
            float f11 = flag ? matrix3x2fStack.m20() : matrix3x2fStack.m21();
            float f12 = (float)Math.floor((f9 * (flag ? i7 : i8) + f11) * f10 / f9 + 0.001F);
            float f13 = (f12 * f9 / f10 - f11) / f9;
            matrix3x2fStack.pushMatrix();

            try {
               if (flag) {
                  matrix3x2fStack.translate(f13, i8).scale(1.0F / f10, i9);
               } else {
                  matrix3x2fStack.translate(i7, f13).scale(i9, 1.0F / f10);
               }

               context3.fill(0, 0, 1, 1, GuiScaleScope.apply(i10));
            } finally {
               matrix3x2fStack.popMatrix();
            }
         } else {
            fill(context3, i7, i8, flag ? 1 : i9, flag ? i9 : 1, i10);
         }
      }
   }

   public static void fillRounded(DrawContext context4, float f14, float f15, float f16, float f17, float f18, int i11) {
      RoundedShapePipeline.fillRounded(context4, f14, f15, f16, f17, f18, i11);
   }

   public static void fillAt(DrawContext context5, int i12, int i13, int i14, int i15, int i16) {
      fill(context5, i12, i13, i14, 1, i16);
      fill(context5, i12, i13 + i15 - 1, i14, 1, i16);
      fill(context5, i12, i13, 1, i15, i16);
      fill(context5, i12 + i14 - 1, i13, 1, i15, i16);
   }

   public static void fillGradient(DrawContext context6, int i17, int i18, int i19, int i20, int i21, int i22) {
      context6.fillGradient(i17, i18, i17 + i19, i18 + i20, GuiScaleScope.apply(i21), GuiScaleScope.apply(i22));
   }

   public static void fillRect(DrawContext context7, int i23, int i24, int i25, int i26) {
      if (i25 >= 0) {
         RoundedShapePipeline.fillRounded(context7, i23 - i25, i24 - i25, i25 * 2 + 1, i25 * 2 + 1, i25 + 0.5F, i26);
      }
   }

   public static void fillScaled(DrawContext context8, int i27, int i28, int i29, double d, double d2, int i30) {
      int i31 = Math.max(4, Math.min(96, i29 * 4));

      for (int i32 = 0; i32 <= i31; i32++) {
         double d3 = d + (d2 - d) * i32 / i31;
         fill(context8, i27 + (int)(Math.cos(d3) * i29), i28 + (int)(Math.sin(d3) * i29), 1, 1, i30);
      }
   }

   public static void drawTexture(DrawContext context9, Identifier id, int i33, int i34, int i35, int i36, int i37, int i38) {
      context9.drawTexture(RenderPipelines.GUI_TEXTURED, id, i33, i34, 0.0F, 0.0F, i35, i36, i37, i38, i37, i38);
   }

   public static void drawSeparator(DrawContext context10, int i39, int i40, int i41, int i42) {
      GuiDrawing.drawSunken(context10, i39, i40, i41, i42);
      GuiDrawing.drawSurface(context10, i39, i40, i41, i42, GuiTheme.intValue17, GuiTheme.intValue4, 0.8);
   }

   public static boolean contains(double d4, double d5, int i43, int i44, int i45, int i46) {
      return d4 >= i43 && d4 < i43 + i45 && d5 >= i44 && d5 < i44 + i46;
   }
}
