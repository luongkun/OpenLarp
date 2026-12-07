package com.larpclient;

import com.larpclient.module.SkyShader;
import java.nio.ByteBuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;

public final class ShaderFileSkyEffect extends SkyShaderEffect {
   private final SkyShader skyShader;

   public ShaderFileSkyEffect(String text, SkyShader skyShader2) {
      super("larp/" + text);
      this.skyShader = skyShader2;
   }

   @Override
   protected void advance(SkyRenderContext skyRenderContext) {
      this.doubleValue = this.doubleValue + skyRenderContext.doubleValue * this.skyShader.getSpeed();
   }

   @Override
   protected void write(SkyRenderContext skyRenderContext2, ByteBuffer buffer) {
      Camera camera = MinecraftClient.getInstance().gameRenderer.getCamera();
      putVec4(buffer, (float)this.doubleValue, skyRenderContext2.framebuffer.textureWidth, skyRenderContext2.framebuffer.textureHeight, 0.0F);
      int i = this.skyShader.baseColor();
      putVec4(buffer, (i >> 16 & 0xFF) / 255.0F, (i >> 8 & 0xFF) / 255.0F, (i & 0xFF) / 255.0F, this.skyShader.alpha());
      putVec4(buffer, 1.0F, this.skyShader.getScale(), this.skyShader.getIntensity(), this.skyShader.getLightningRate());
      putVec4(buffer, (float)Math.toRadians(camera.getYaw()), (float)Math.toRadians(camera.getPitch()), RenderCamera.getZ(), 0.0F);
   }
}
