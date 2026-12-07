package com.larpclient;

import java.nio.ByteBuffer;

public final class IsraelFlagSkyEffect extends SkyShaderEffect {
   public IsraelFlagSkyEffect() {
      super("israel_flag");
   }

   @Override
   protected void write(SkyRenderContext skyRenderContext, ByteBuffer buffer) {
      putVec4(buffer, (float)this.doubleValue2, skyRenderContext.customSky.getExposure(), skyRenderContext.customSky.isHorizonBlend() ? 1.0F : 0.0F, 0.0F);
   }
}
