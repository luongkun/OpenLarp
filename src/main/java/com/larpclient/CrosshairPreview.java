package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.resource.metadata.TextureResourceMetadata;
import net.minecraft.client.texture.MipmapStrategy;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureContents;
import net.minecraft.client.texture.TextureManager;
import net.minecraft.resource.ResourceManager;
import net.minecraft.util.Identifier;

public final class CrosshairPreview {
   private static final CrosshairPreview.State STATE = new CrosshairPreview.State("live");
   private static final CrosshairPreview.State STATE2 = new CrosshairPreview.State("preview");

   private CrosshairPreview() {
   }

   private static CrosshairPreview.ReloadableTextureImpl uploadTexture(CrosshairPreview.State state, CrosshairShape.Drawing drawing) {
      TextureManager textureManager2 = MinecraftClient.getInstance().getTextureManager();
      if (state.textureManager != textureManager2) {
         state.reloadableTextureImpl = null;
         state.y = null;
         state.textureManager = textureManager2;
      }

      if (drawing.equals(state.y)) {
         return null;
      } else {
         if (state.reloadableTextureImpl == null || !state.reloadableTextureImpl.y.equals(drawing)) {
            CrosshairPreview.ReloadableTextureImpl reloadableTextureImpl2 = null;

            try {
               reloadableTextureImpl2 = new CrosshairPreview.ReloadableTextureImpl(state.identifier, drawing);
               textureManager2.registerTexture(state.identifier, (ReloadableTexture)reloadableTextureImpl2);
            } catch (RuntimeException e) {
               if (reloadableTextureImpl2 != null) {
                  reloadableTextureImpl2.close();
               }

               state.y = drawing;
               ClientLog.errorOnce("Crosshair", "Mask upload failed; using simple cross until settings change", e);
               return null;
            }

            state.reloadableTextureImpl = reloadableTextureImpl2;
            state.y = null;
            ClientLog.debug("Crosshair", "Prepared {} mask at {} pixels per GUI unit", drawing.style(), drawing.scale());
         }

         return state.reloadableTextureImpl;
      }
   }

   public static void render(
      DrawContext context, int i, int i2, String text, int i3, int i4, CrosshairDrawingCodec crosshairDrawingCodec, int i5, boolean flag, double d, boolean flag2
   ) {
      if (i5 >>> 24 != 0) {
         CrosshairPreview.State state2 = flag2 ? STATE2 : STATE;
         double d2 = MinecraftClient.getInstance().getWindow().getScaleFactor();
         double d3 = CrosshairShape.snapScale(Math.hypot(context.getMatrices().m00(), context.getMatrices().m01()) * d2);
         CrosshairShape.Drawing drawing2 = new CrosshairShape.Drawing(text, i3, i4, flag, d3, crosshairDrawingCodec);
         CrosshairPreview.ReloadableTextureImpl reloadableTextureImpl3 = uploadTexture(state2, drawing2);
         if (reloadableTextureImpl3 == null) {
            int i6 = Math.min(i3, i4 + 1);
            GuiTextureDrawing.fill(context, i - i6, i2, 2 * i6 + 1, 1, i5);
            GuiTextureDrawing.fill(context, i, i2 - i6, 1, 2 * i6 + 1, i5);
         } else {
            context.getMatrices().pushMatrix();

            try {
               context.getMatrices().translate(i, i2);
               double d4 = reloadableTextureImpl3.intValue % 2 == 0 ? 0.0 : 0.5;
               double d5 = context.getMatrices().m20() * d2;
               double d6 = context.getMatrices().m21() * d2;
               context.getMatrices()
                  .translateLocal((float)((Math.round(d5 - d4) + d4 - d5) / d2), (float)((Math.round(d6 - d4) + d4 - d6) / d2));
               if (d != 0.0) {
                  context.getMatrices().rotate((float)d);
               }

               context.getMatrices().scale((float)(1.0 / d3));
               context.getMatrices().translate(-reloadableTextureImpl3.intValue / 2.0F, -reloadableTextureImpl3.intValue2 / 2.0F);
               drawCrosshairTexture(context, state2.identifier, reloadableTextureImpl3, i5, flag);
            } finally {
               context.getMatrices().popMatrix();
            }
         }
      }
   }

   public static void drawRotated(DrawContext context2, int i7, int i8, CrosshairSettings.Snapshot snapshot2, int i9, int i10, double d7) {
      if (i10 >>> 24 != 0) {
         double d8 = 2.0 * i9 / Math.max(snapshot2.width(), snapshot2.height());
         float f = (float)(snapshot2.width() * d8);
         float f2 = (float)(snapshot2.height() * d8);
         context2.getMatrices().pushMatrix();

         try {
            context2.getMatrices().translate(i7, i8);
            if (d7 != 0.0) {
               context2.getMatrices().rotate((float)d7);
            }

            context2.getMatrices().scale(f / 64.0F, f2 / 64.0F);
            context2.drawTexture(
               RenderPipelines.GUI_TEXTURED,
               snapshot2.id(),
               -32,
               -32,
               0.0F,
               0.0F,
               64,
               64,
               snapshot2.width(),
               snapshot2.height(),
               snapshot2.width(),
               snapshot2.height(),
               GuiScaleScope.apply(i10 | 16777215)
            );
         } finally {
            context2.getMatrices().popMatrix();
         }
      }
   }

   public static int textureSize(CrosshairSettings.Snapshot snapshot3, int i11, boolean flag3) {
      double d9 = 2.0 * i11 / Math.max(snapshot3.width(), snapshot3.height());
      double d10 = flag3 ? Math.hypot(snapshot3.width(), snapshot3.height()) * d9 / 2.0 : i11;
      return (int)Math.ceil(d10 + 1.0);
   }

   private static void drawCrosshairTexture(DrawContext context3, Identifier id2, CrosshairPreview.ReloadableTextureImpl reloadableTextureImpl4, int i12, boolean flag4) {
      if (flag4) {
         context3.drawTexture(
            RenderPipelines.GUI_TEXTURED,
            id2,
            0,
            0,
            0.0F,
            reloadableTextureImpl4.intValue2,
            reloadableTextureImpl4.intValue,
            reloadableTextureImpl4.intValue2,
            reloadableTextureImpl4.intValue,
            reloadableTextureImpl4.intValue2,
            reloadableTextureImpl4.intValue,
            reloadableTextureImpl4.intValue2 * 2,
            GuiScaleScope.apply(i12 & 0xFF000000)
         );
      }

      context3.drawTexture(
         RenderPipelines.GUI_TEXTURED,
         id2,
         0,
         0,
         0.0F,
         0.0F,
         reloadableTextureImpl4.intValue,
         reloadableTextureImpl4.intValue2,
         reloadableTextureImpl4.intValue,
         reloadableTextureImpl4.intValue2,
         reloadableTextureImpl4.intValue,
         reloadableTextureImpl4.intValue2 * 2,
         GuiScaleScope.apply(i12)
      );
   }

   private static final class ReloadableTextureImpl extends ReloadableTexture {
      final CrosshairShape.Drawing y;
      final int intValue;
      final int intValue2;
      final CrosshairShape.Snapshot snapshot;

      ReloadableTextureImpl(Identifier id3, CrosshairShape.Drawing drawing3) {
         super(id3);
         this.y = drawing3;
         this.snapshot = new CrosshairShape(drawing3).build();
         this.intValue = this.snapshot.width();
         this.intValue2 = this.snapshot.height();
      }

      @Override
      public TextureContents loadContents(ResourceManager resourceManager) {
         NativeImage nativeImage = new NativeImage(this.intValue, this.intValue2 * 2, false);

         try {
            for (int i13 = 0; i13 < this.intValue2 * 2; i13++) {
               for (int i14 = 0; i14 < this.intValue; i14++) {
                  nativeImage.setColorArgb(i14, i13, this.snapshot.pixels()[i13 * this.intValue + i14]);
               }
            }

            return new TextureContents(nativeImage, new TextureResourceMetadata(true, true, MipmapStrategy.MEAN, 0.0F));
         } catch (RuntimeException e2) {
            nativeImage.close();
            throw e2;
         }
      }
   }

   private static final class State {
      final Identifier identifier;
      CrosshairPreview.ReloadableTextureImpl reloadableTextureImpl;
      TextureManager textureManager;
      CrosshairShape.Drawing y;

      State(String text2) {
         this.identifier = Identifier.of("larp-client", "crosshair/" + text2);
      }
   }
}
