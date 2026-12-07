package com.larpclient;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;

public final class SplashRenderer {
   private SplashRenderer() {
   }

   public static void render(DrawContext context, long l, boolean flag) {
      StartupTimeline startupTimeline = StartupTimeline.INSTANCE;
      int i = context.getScaledWindowWidth();
      int i2 = context.getScaledWindowHeight();
      context.fill(0, 0, i, i2, ColorMath.withAlpha(-16777216, 1.0 - startupTimeline.menuAlpha(l, flag)));
      double d = startupTimeline.backgroundAlpha(l, flag);
      if (!(d <= 0.0)) {
         MenuBrandLayout.Layout layout2 = MenuBrandLayout.layout(i, i2);
         MenuLayout.Rect rect = layout2.glow();
         double d2 = d * startupTimeline.fadeIn(l, flag);
         context.createNewRootLayer();
         context.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            StartupPresentation.IDENTIFIER2,
            rect.x(),
            rect.y(),
            0.0F,
            MenuBrandLayout.INT_VALUE3,
            rect.width(),
            rect.height(),
            256,
            256,
            512,
            MenuBrandLayout.INT_VALUE4,
            ColorMath.withAlpha(-1379585, d2 * 0.2)
         );
         MenuLayout.Rect rect2 = layout2.logo();
         context.createNewRootLayer();
         context.getMatrices().pushMatrix();

         try {
            context.getMatrices().translate(rect2.x() + rect2.width() / 2.0F, rect2.y() + rect2.height() / 2.0F);
            context.getMatrices().rotate((float)startupTimeline.brandAlpha(l, flag));
            float f = (float)startupTimeline.logoScale(l, flag);
            context.getMatrices().scale(f, f);
            context.drawTexture(
               RenderPipelines.GUI_TEXTURED,
               StartupPresentation.IDENTIFIER,
               -rect2.width() / 2,
               -rect2.height() / 2,
               0.0F,
               0.0F,
               rect2.width(),
               rect2.height(),
               64,
               64,
               64,
               64,
               ColorMath.withAlpha(-1, d2)
            );
         } finally {
            context.getMatrices().popMatrix();
         }

         MenuLayout.Rect rect3 = layout2.title();
         int i3 = startupTimeline.revealedChars(l, flag);
         if (i3 > 0) {
            context.createNewRootLayer();
            context.drawTexture(
               RenderPipelines.GUI_TEXTURED,
               StartupPresentation.IDENTIFIER2,
               rect3.x(),
               rect3.y(),
               0.0F,
               i3 * 96,
               rect3.width(),
               rect3.height(),
               512,
               96,
               512,
               MenuBrandLayout.INT_VALUE4,
               ColorMath.withAlpha(-723722, d)
            );
         }
      }
   }
}
