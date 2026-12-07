package com.larpclient;

import java.nio.ByteBuffer;

public final class CausticsSkyEffect extends SkyShaderEffect {
   public CausticsSkyEffect() {
      super("caustics");
   }

   @Override
   protected void write(SkyRenderContext skyRenderContext, ByteBuffer buffer) {
      this.write2(skyRenderContext, buffer);
      putVec4(buffer, skyRenderContext.customSky.getCausticScale(), skyRenderContext.customSky.getCausticIntensity(), skyRenderContext.customSky.getCausticDistortion(), 0.0F);
   }
}
