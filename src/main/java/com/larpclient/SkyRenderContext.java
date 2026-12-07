package com.larpclient;

import com.larpclient.module.CustomSky;
import net.minecraft.client.gl.Framebuffer;

public final class SkyRenderContext {
   public final SkyPalette skyPalette = new SkyPalette();
   public Framebuffer framebuffer;
   public CustomSky customSky;
   public double doubleValue;
}
