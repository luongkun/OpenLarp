package com.larpclient;

import com.larpclient.module.Halloween;
import java.nio.ByteBuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;

public final class AfterDarkSkyEffect extends SkyShaderEffect {
   private static int intValue = -15260879;

   public AfterDarkSkyEffect() {
      super("larp/after_dark");
   }

   public static void setSkyColor(int i) {
      intValue = i;
   }

   @Override
   protected void advance(SkyRenderContext skyRenderContext) {
      this.doubleValue = this.doubleValue + skyRenderContext.doubleValue;
   }

   @Override
   protected void write(SkyRenderContext skyRenderContext2, ByteBuffer buffer) {
      Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
      CinematicQuality cinematicQuality = Halloween.getHalloween().intensity();
      putVec4(buffer, (float)this.doubleValue, skyRenderContext2.framebuffer.textureWidth, skyRenderContext2.framebuffer.textureHeight, 0.0F);
      putColor(buffer, intValue);
      putVec4(buffer, (float)cinematicQuality.doubleValue3, (float)cinematicQuality.doubleValue4, cinematicQuality.particleBudget() > 12 ? 4.0F : 3.0F, 0.0F);
      putVec4(buffer, (float)Math.toRadians(camera.getYaw()), (float)Math.toRadians(camera.getPitch()), RenderCamera.getZ(), 0.0F);
   }
}
