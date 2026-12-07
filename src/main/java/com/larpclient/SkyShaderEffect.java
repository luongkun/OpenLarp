package com.larpclient;

import com.larpclient.module.CustomSky;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import java.io.IOException;
import java.nio.ByteBuffer;
import org.lwjgl.system.MemoryStack;

public abstract class SkyShaderEffect implements SkyRenderer {
   private final RenderPipeline renderPipeline;
   private boolean flag;
   protected double doubleValue;
   protected double doubleValue2;

   protected SkyShaderEffect(String text, String... var2) {
      this.renderPipeline = SkyPalette.pipeline(text, var2);
   }

   public final RenderPipeline getRenderPipeline() {
      return this.renderPipeline;
   }

   @Override
   public final void render(SkyRenderContext skyRenderContext) throws IOException {
      if (!this.flag) {
         WorldLabelLayout.precompile(this.renderPipeline);
         this.load(skyRenderContext);
         this.flag = true;
         ClientLog.info("Sky", "Shader compiled and resources ready: {}", this.renderPipeline.getFragmentShader());
      }

      this.advance(skyRenderContext);
      MemoryStack memoryStack = MemoryStack.stackPush();

      try {
         ByteBuffer buffer = memoryStack.calloc(160);
         this.write(skyRenderContext, buffer);
         buffer.position(0).limit(160);
         skyRenderContext.skyPalette.render(skyRenderContext, this, buffer);
      } catch (Throwable t2) {
         if (memoryStack != null) {
            try {
               memoryStack.close();
            } catch (Throwable t) {
               t2.addSuppressed(t);
            }
         }

         throw t2;
      }

      if (memoryStack != null) {
         memoryStack.close();
      }
   }

   protected void advance(SkyRenderContext skyRenderContext2) {
      this.doubleValue = this.doubleValue + skyRenderContext2.doubleValue * skyRenderContext2.customSky.getAnimationSpeed();
      this.doubleValue2 = (this.doubleValue2 + skyRenderContext2.doubleValue * Math.toRadians(skyRenderContext2.customSky.getRotationSpeed())) % (Math.PI * 2);
   }

   protected void load(SkyRenderContext skyRenderContext3) throws IOException {
   }

   public void bindTextures(RenderPass renderPass) {
   }

   protected abstract void write(SkyRenderContext var1, ByteBuffer var2);

   protected void write2(SkyRenderContext skyRenderContext4, ByteBuffer buffer2) {
      this.writeColors(skyRenderContext4, buffer2, 1.0F, 1.0F);
   }

   protected void writeColors(SkyRenderContext skyRenderContext5, ByteBuffer buffer3, float f, float f2) {
      CustomSky customSky2 = skyRenderContext5.customSky;
      putColor(buffer3, customSky2.getThemePreset().zenith());
      putColor(buffer3, customSky2.getThemePreset().horizon());
      putVec4(buffer3, (float)this.doubleValue, (float)this.doubleValue2, customSky2.getExposure(), customSky2.isHorizonBlend() ? 1.0F : 0.0F);
      putVec4(buffer3, customSky2.flagBrightness() * f, customSky2.getStarDensity() * f2, 0.0F, customSky2.qualityLevel());
      putColor(buffer3, customSky2.getOceanBaseColor());
      putColor(buffer3, customSky2.getOceanHighlightColor());
   }

   protected static void putVec4(ByteBuffer buffer4, float f3, float f4, float f5, float f6) {
      buffer4.putFloat(f3).putFloat(f4).putFloat(f5).putFloat(f6);
   }

   protected static void putColor(ByteBuffer buffer5, int i) {
      putVec4(buffer5, (i >> 16 & 0xFF) / 255.0F, (i >> 8 & 0xFF) / 255.0F, (i & 0xFF) / 255.0F, 1.0F);
   }

   @Override
   public final void reload() {
      this.close();
   }

   @Override
   public void close() {
      this.flag = false;
   }
}
