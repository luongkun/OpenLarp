package com.larpclient;

import com.larpclient.module.CustomSky;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import java.io.IOException;
import java.nio.ByteBuffer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.ResourceTexture;
import net.minecraft.util.Identifier;

public final class NebulaSkyRenderer extends SkyShaderEffect {
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "textures/sky/nebula/nebula_clouds.png");
   private ResourceTexture resourceTexture;

   public NebulaSkyRenderer() {
      super("nebula", "NebulaClouds");
   }

   @Override
   protected void load(SkyRenderContext skyRenderContext) throws IOException {
      this.resourceTexture = new ResourceTexture(IDENTIFIER);
      this.resourceTexture.reload(this.resourceTexture.loadContents(MinecraftClient.getInstance().getResourceManager()));
   }

   @Override
   protected void advance(SkyRenderContext skyRenderContext2) {
      this.doubleValue = this.doubleValue + skyRenderContext2.doubleValue * skyRenderContext2.customSky.getNebulaAnimationSpeed();
      this.doubleValue2 = (this.doubleValue2 + skyRenderContext2.doubleValue * Math.toRadians(skyRenderContext2.customSky.getNebulaRotationSpeed())) % (Math.PI * 2);
   }

   @Override
   protected void write(SkyRenderContext skyRenderContext3, ByteBuffer buffer) {
      CustomSky customSky2 = skyRenderContext3.customSky;
      ThemePreset themePreset = customSky2.getThemePreset();
      putColor(buffer, themePreset.zenith());
      putColor(buffer, themePreset.horizon());
      putVec4(buffer, customSky2.animationTime(), 0.0F, customSky2.flagBrightness(), 0.0F);
      putVec4(buffer, customSky2.getNebulaBrightness(), customSky2.getNebulaSaturation(), customSky2.getNebulaIntensity(), customSky2.getStarDensity());
      putVec4(buffer, (float)this.doubleValue, (float)this.doubleValue2, 0.0F, 0.0F);
      putVec4(buffer, customSky2.isNebulaMotion() ? 1.0F : 0.0F, customSky2.getNebulaFlowStrength(), customSky2.getNebulaScale(), 0.0F);
      putColor(buffer, customSky2.getNebulaColor());
   }

   @Override
   public void bindTextures(RenderPass renderPass) {
      renderPass.bindTexture("NebulaClouds", this.resourceTexture.getGlTextureView(), RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
   }

   @Override
   public void close() {
      super.close();
      if (this.resourceTexture != null) {
         this.resourceTexture.close();
         this.resourceTexture = null;
      }
   }
}
