package com.larpclient;

import com.larpclient.module.Module;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.CameraRenderState;

final class RenderPerformanceStats {
   private static List<WorldEffect> worldEffects = List.of();

   static void register(List<Module> list) {
      worldEffects = list.stream().filter(arg -> arg instanceof WorldEffect).map(arg -> (WorldEffect)arg).toList();
   }

   static void tickAll(MinecraftClient client2) {
      for (WorldEffect worldEffect : worldEffects) {
         if (isEffectActive(worldEffect)) {
            SharedRenderEffects.runEffect(worldEffect.effectName(), () -> worldEffect.tick(client2));
         }
      }
   }

   static void prepareAll(float f, CameraRenderState cameraRenderState) {
      for (WorldEffect worldEffect2 : worldEffects) {
         if (isEffectActive(worldEffect2)) {
            SharedRenderEffects.runEffect(worldEffect2.effectName(), () -> {
               long l = DebugProfiler.startTimer();

               try {
                  worldEffect2.prepare(f, cameraRenderState);
               } finally {
                  DebugProfiler.addSample(worldEffect2.effectName() + " preparation CPU", l);
               }
            });
         }
      }
   }

   static void renderAll(EffectGeometryRenderer effectGeometryRenderer, boolean flag) {
      if (!flag || RenderQuality.level != BloomQuality.Level.Off) {
         for (WorldEffect worldEffect3 : worldEffects) {
            if (isEffectActive(worldEffect3)) {
               SharedRenderEffects.runEffect(worldEffect3.effectName(), () -> {
                  long l2 = DebugProfiler.startTimer();

                  try {
                     worldEffect3.render(effectGeometryRenderer, flag);
                  } finally {
                     effectGeometryRenderer.setSoft(false);
                     effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
                     DebugProfiler.addSample(worldEffect3.effectName() + (flag ? " glow CPU" : " base CPU"), l2);
                  }
               });
            }
         }
      }
   }

   private static boolean isEffectActive(WorldEffect worldEffect4) {
      return !(worldEffect4 instanceof Module module2 && !module2.isRuntimeActive());
   }

   static boolean anyGlowing() {
      return RenderQuality.level != BloomQuality.Level.Off
         && worldEffects.stream().anyMatch(arg2 -> isEffectActive(arg2) && !SharedRenderEffects.isReady(arg2.effectName()) && arg2.glowing());
   }

   static boolean anySoft() {
      return RenderQuality.level != BloomQuality.Level.Off
         && worldEffects.stream().anyMatch(arg3 -> isEffectActive(arg3) && !SharedRenderEffects.isReady(arg3.effectName()) && arg3.soft());
   }

   static void clearAll() {
      for (WorldEffect worldEffect5 : worldEffects) {
         clearEffect(worldEffect5.effectName());
      }
   }

   static void clearEffect(String text) {
      for (WorldEffect worldEffect6 : worldEffects) {
         if (worldEffect6.effectName().equals(text)) {
            try {
               worldEffect6.clear();
            } catch (RuntimeException e) {
               ClientLog.errorOnce("Render", "Effect cleanup failed: " + text, e);
            }
         }
      }
   }

   private RenderPerformanceStats() {
   }
}
