package com.larpclient;

import com.larpclient.module.CustomSky;
import com.larpclient.module.Halloween;
import java.io.IOException;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;

public final class SkyEffectManager implements AutoCloseable {
   private static SkyEffectManager skyEffectManager;
   private static final Set<String> STRING_SET = new HashSet<>();
   private static int intValue = -1;
   private static boolean flag;
   private final SkyRenderContext skyRenderContext = new SkyRenderContext();
   private final Map<String, SkyRenderer> skyRendererByString = new HashMap<>();
   private SkyRenderer skyRenderer;
   private String text;
   private int intValue2 = -1;
   private double doubleValue = Double.NaN;
   private boolean flag2;

   public SkyEffectManager() {
      skyEffectManager = this;
   }

   public static boolean needsInit(String text2) {
      return flag || intValue != BloomQuality.intValue || !STRING_SET.contains(text2);
   }

   public static boolean isNebula() {
      return needsInit("Nebula");
   }

   public static void requestReload() {
      flag = true;
   }

   public static void reinit() {
      if (skyEffectManager != null) {
         skyEffectManager.flag2 = false;
      }

      if (flag || intValue != BloomQuality.intValue) {
         STRING_SET.clear();
         intValue = BloomQuality.intValue;
         flag = false;
         if (skyEffectManager != null) {
            skyEffectManager.reloadRenderers();
         }
      }

      CustomSky customSky2 = CustomSky.getCustomSky();
      if (skyEffectManager != null
         && (!Halloween.isHarvestMoonVisible() && (customSky2 == null || !customSky2.isOperational()) || MinecraftClient.getInstance().world == null)
         && skyEffectManager.skyRenderer != null) {
         skyEffectManager.close();
         ClientLog.info("Sky", "Sky renderer disabled; GPU resources released");
      }
   }

   public static boolean isHarvestMoon() {
      return skyEffectManager != null && skyEffectManager.flag2 && Halloween.isHarvestMoonVisible() && needsInit("Harvest Moon");
   }

   public boolean renderHalloween(Framebuffer framebuffer2) {
      this.flag2 = false;
      if (Halloween.isHarvestMoonVisible() && needsInit("Harvest Moon")) {
         long l = DebugProfiler.startTimer();

         boolean flag3;
         try {
            if (this.intValue2 != BloomQuality.intValue) {
               this.reloadRenderers();
            }

            if (!"Harvest Moon".equals(this.text)) {
               if (this.skyRenderer != null) {
                  this.skyRenderer.close();
               }

               this.text = "Harvest Moon";
               this.doubleValue = Double.NaN;
               this.skyRenderer = this.skyRendererByString.computeIfAbsent(this.text, arg -> new AfterDarkSkyEffect());
               ClientLog.info("Halloween", "Harvest Moon owns the sky; existing selections retained");
            }

            double d = RenderClock.getTime();
            this.skyRenderContext.doubleValue = Double.isNaN(this.doubleValue) ? 0.0 : Math.clamp(d - this.doubleValue, 0.0, 0.1);
            this.doubleValue = d;
            this.skyRenderContext.framebuffer = framebuffer2;
            this.skyRenderer.render(this.skyRenderContext);
            this.flag2 = true;
            return true;
         } catch (IOException | RuntimeException e) {
            STRING_SET.add("Harvest Moon");
            intValue = BloomQuality.intValue;
            this.close();
            ClientLog.error("Halloween", "Harvest Moon shader failed; existing or native sky restored until F3+T or toggle", e);
            flag3 = false;
         } finally {
            this.skyRenderContext.framebuffer = null;
            DebugProfiler.addSample("Harvest Moon CPU", l);
         }

         return flag3;
      } else {
         return false;
      }
   }

   public boolean renderCustom(Framebuffer framebuffer3, CustomSky customSky3) {
      if (!needsInit(customSky3.getStyle())) {
         return false;
      } else {
         long l2 = DebugProfiler.startTimer();

         boolean flag4;
         try {
            if (this.intValue2 != BloomQuality.intValue) {
               this.reloadRenderers();
            }

            if (!customSky3.getStyle().equals(this.text)) {
               if (this.skyRenderer != null) {
                  this.skyRenderer.close();
               }

               this.doubleValue = Double.NaN;
               this.text = customSky3.getStyle();
               this.skyRenderer = this.skyRendererByString.computeIfAbsent(this.text, arg2 -> {
                  return (SkyRenderer)(switch (arg2) {
                     case "Ocean" -> new CausticsSkyEffect();
                     case "Israel Flag" -> new IsraelFlagSkyEffect();
                     default -> new NebulaSkyRenderer();
                  });
               });
               ClientLog.info("Sky", "Sky mode switched: {}; resource generation={}", this.text, this.intValue2);
            }

            double d2 = RenderClock.getTime();
            this.skyRenderContext.doubleValue = Double.isNaN(this.doubleValue) ? 0.0 : Math.clamp(d2 - this.doubleValue, 0.0, 0.1);
            this.doubleValue = d2;
            this.skyRenderContext.framebuffer = framebuffer3;
            this.skyRenderContext.customSky = customSky3;
            this.skyRenderer.render(this.skyRenderContext);
            return true;
         } catch (IOException | RuntimeException e2) {
            STRING_SET.add(customSky3.getStyle());
            intValue = BloomQuality.intValue;
            this.close();
            ClientLog.error("Sky", customSky3.getStyle() + " failed; using vanilla sky until F3+T or disable/enable; generation=" + this.intValue2, e2);
            flag4 = false;
         } finally {
            this.skyRenderContext.framebuffer = null;
            this.skyRenderContext.customSky = null;
            DebugProfiler.addSample("Sky", l2);
         }

         return flag4;
      }
   }

   private void reloadRenderers() {
      for (SkyRenderer skyRenderer2 : this.skyRendererByString.values()) {
         skyRenderer2.reload();
      }

      this.skyRenderContext.skyPalette.close();
      this.intValue2 = BloomQuality.intValue;
      this.doubleValue = Double.NaN;
   }

   @Override
   public void close() {
      this.flag2 = false;

      for (SkyRenderer skyRenderer3 : this.skyRendererByString.values()) {
         skyRenderer3.close();
      }

      this.skyRenderer = null;
      this.skyRenderContext.skyPalette.close();
      this.text = null;
      this.doubleValue = Double.NaN;
   }
}
