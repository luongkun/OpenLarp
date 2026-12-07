package com.larpclient;

import com.larpclient.module.Halloween;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.texture.TextureSetup;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2f;
import org.joml.Matrix3x2fc;

public final class MenuLogoAssets {
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "textures/gui/logo.png");
   private static final Identifier IDENTIFIER2 = Identifier.of("larp-client", "textures/gui/logo-halloween.png");
   private static final MenuLogoSparkles MENU_LOGO_SPARKLES = new MenuLogoSparkles();
   private static int intValue = -1;
   private static boolean flag;
   private static boolean flag2;
   private static boolean flag3;
   private static Identifier identifier;

   private MenuLogoAssets() {
   }

   public static Identifier getIdentifier() {
      if (intValue != BloomQuality.intValue) {
         intValue = BloomQuality.intValue;
         ResourceManager resourceManager = MinecraftClient.getInstance().getResourceManager();
         flag = resourceManager.getResource(IDENTIFIER).isPresent();
         flag2 = resourceManager.getResource(IDENTIFIER2).isPresent();
         if (!flag) {
            ClientLog.warn("Menu", "Logo texture missing; monochrome waves remain available, retry after resource reload");
         }

         if (!flag2) {
            ClientLog.warn("Menu", "Halloween logo missing; using the regular logo, retry after resource reload");
         }

         identifier = null;
         flag3 = false;
      }

      Identifier id = Halloween.isOperationalStatic() && flag2 ? IDENTIFIER2 : IDENTIFIER;
      if (!id.equals(identifier)) {
         identifier = id;
         ClientLog.info("Menu", "Menu logo: {}; standard backdrop and navigation retained", id);
      }

      return id;
   }

   public static void render(DrawContext context, int i, int i2) {
      if (i > 0 && i2 > 0) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         ClientPreferences clientPreferences = LarpClient.getInstance().getProfileManager().getX();
         int i3 = clientPreferences.flag && clientPreferences.speed != WorldTimePreset.Speed.STATIC ? 1 : 0;
         Identifier id2 = getIdentifier();
         double d = client2.currentScreen instanceof ClientTitleScreen clientTitleScreen ? clientTitleScreen.getTitleIntroAnimation().progress() : 1.0;
         MENU_LOGO_SPARKLES.tick(System.nanoTime(), i3 != 0, client2.options.getPanoramaSpeed().getValue());
         context.fill(0, 0, i, i2, ColorMath.lerpColor(-16777216, -16185079, d));
         context.createNewRootLayer();
         float f2 = 1 / Math.max(1, client2.getWindow().getScaleFactor());

         for (int i6 = 0; i6 < 2; i6++) {
            int i4 = i6 == 1 ? 1 : 0;
            float f = (float)((1.0 - d) * MenuLogoSparkles.menuWidth(i, i2) * (i4 != 0 ? 1 : -1));
            Matrix3x2f matrix3x2f = new Matrix3x2f(context.getMatrices()).translate(f, 0.0F);
            int i5 = (int)Math.ceil(MenuLogoSparkles.menuWidth(i, i2) + f2);
            ScreenRect screenRect = new ScreenRect(i4 != 0 ? i - i5 : 0, 0, i5, i2).transformEachVertex(matrix3x2f);
            if (context.scissorStack.peekLast() != null) {
               screenRect = context.scissorStack.peekLast().intersection(screenRect);
            }

            context.state
               .addSimpleElement(
                  new MenuLogoAssets.Snapshot(matrix3x2f, i, i2, i4 != 0, MENU_LOGO_SPARKLES.getTime(), f2, context.scissorStack.peekLast(), screenRect)
               );
         }

         if ((id2.equals(IDENTIFIER2) || flag) && clientPreferences.flag10) {
            context.createNewRootLayer();

            for (int i7 = 0; i7 < 18; i7++) {
               MenuLogoSparkles.Sparkle sparkle = MENU_LOGO_SPARKLES.sparkleAt(i7, i, i2);
               if (!(sparkle.alpha() < 0.001)) {
                  int i8 = (int)Math.round(sparkle.size());
                  context.getMatrices().pushMatrix();

                  try {
                     double d2 = (1.0 - d) * MenuLogoSparkles.menuWidth(i, i2) * (i7 % 2 == 0 ? -1 : 1);
                     context.getMatrices().translate((float)(sparkle.x() + d2), (float)sparkle.y());
                     context.getMatrices().rotate((float)sparkle.rotation());
                     context.drawTexture(
                        RenderPipelines.GUI_TEXTURED,
                        id2,
                        -i8 / 2,
                        -i8 / 2,
                        0.0F,
                        0.0F,
                        i8,
                        i8,
                        64,
                        64,
                        64,
                        64,
                        ColorMath.withAlpha(-1, sparkle.alpha() * d)
                     );
                  } finally {
                     context.getMatrices().popMatrix();
                  }
               }
            }
         }

         if (!flag3) {
            flag3 = true;
            ClientLog.info("Menu", "Lit monochrome side waves ready; {} logo slots, shaded folds, Minecraft panorama speed controls motion", 18);
         }
      }
   }

   public static void reset() {
      intValue = -1;
      identifier = null;
      flag3 = false;
   }

   record Snapshot(Matrix3x2fc pose, int width, int height, boolean right, double time, float feather, ScreenRect scissorArea, ScreenRect bounds)
      implements SimpleGuiElementRenderState {
      @Override
      public RenderPipeline pipeline() {
         return RenderPipelines.GUI;
      }

      @Override
      public TextureSetup textureSetup() {
         return TextureSetup.empty();
      }

      @Override
      public void setupVertices(VertexConsumer consumer) {
         float f3 = (float)MenuLogoSparkles.menuWidth(this.width, this.height);
         float f4 = this.right ? this.width : 0.0F;

         for (int i9 = 0; i9 < 6; i9++) {
            for (int i10 = 0; i10 < 96; i10++) {
               double d3 = i10 / 96.0;
               double d4 = (i10 + 1.0) / 96.0;
               float f5 = (float)(d3 * this.height);
               float f6 = (float)(d4 * this.height);
               float f7 = (float)(f3 * MenuLogoSparkles.flicker(d3, this.time, i9, this.right));
               float f8 = (float)(f3 * MenuLogoSparkles.flicker(d4, this.time, i9, this.right));
               if (this.right) {
                  f7 = this.width - f7;
                  f8 = this.width - f8;
               }

               int i11 = MenuLogoSparkles.glowRadiusDefault(d3, i9, this.right);
               int i12 = MenuLogoSparkles.glowRadiusDefault(d4, i9, this.right);

               for (int i13 = 0; i13 < 4; i13++) {
                  double d5 = MenuLogoSparkles.keyframe(i13);
                  double d6 = MenuLogoSparkles.keyframe(i13 + 1);
                  this.quad(
                     consumer,
                     (float)(f4 + (f7 - f4) * d5),
                     f5,
                     (float)(f4 + (f8 - f4) * d5),
                     f6,
                     (float)(f4 + (f8 - f4) * d6),
                     f6,
                     (float)(f4 + (f7 - f4) * d6),
                     f5,
                     MenuLogoSparkles.glowRadius(d3, i9, this.right, d5),
                     MenuLogoSparkles.glowRadius(d4, i9, this.right, d5),
                     MenuLogoSparkles.glowRadius(d4, i9, this.right, d6),
                     MenuLogoSparkles.glowRadius(d3, i9, this.right, d6)
                  );
               }

               float f9 = this.right ? -this.feather : this.feather;
               this.quad(consumer, f7, f5, f8, f6, f8 + f9, f6, f7 + f9, f5, i11, i12, i12 & 16777215, i11 & 16777215);
            }
         }
      }

      private void quad(
         VertexConsumer consumer2,
         float f10,
         float f11,
         float f12,
         float f13,
         float f14,
         float f15,
         float f16,
         float f17,
         int i14,
         int i15,
         int i16,
         int i17
      ) {
         if (this.right) {
            consumer2.vertex(this.pose, f16, f17).color(i17);
            consumer2.vertex(this.pose, f14, f15).color(i16);
            consumer2.vertex(this.pose, f12, f13).color(i15);
            consumer2.vertex(this.pose, f10, f11).color(i14);
         } else {
            consumer2.vertex(this.pose, f10, f11).color(i14);
            consumer2.vertex(this.pose, f12, f13).color(i15);
            consumer2.vertex(this.pose, f14, f15).color(i16);
            consumer2.vertex(this.pose, f16, f17).color(i17);
         }
      }
   }
}
