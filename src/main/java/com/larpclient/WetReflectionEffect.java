package com.larpclient;

import com.larpclient.module.Module;
import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.FilterMode;
import com.mojang.blaze3d.textures.GpuTexture;
import com.mojang.blaze3d.textures.GpuTextureView;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.nio.ByteBuffer;
import java.util.IdentityHashMap;
import java.util.OptionalInt;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents;
import net.fabricmc.fabric.api.client.networking.v1.ClientPlayConnectionEvents.Disconnect;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterEntities;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.BeforeTranslucent;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.EndMain;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.StartMain;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.block.enums.CameraSubmersionType;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GlGpuBuffer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.util.Identifier;
import org.joml.Matrix4f;
import org.lwjgl.system.MemoryStack;

public final class WetReflectionEffect {
   private static final IdentityHashMap<RenderPipeline, RenderPipeline> RENDER_PIPELINE_BY_RENDER_PIPELINE = new IdentityHashMap<>();
   private static final IdentityHashMap<RenderPipeline, RenderPipeline> RENDER_PIPELINE_BY_RENDER_PIPELINE2 = new IdentityHashMap<>();
   private static final RenderPipeline RENDER_PIPELINE = postPipeline("wet_reflection");
   private static final RenderPipeline RENDER_PIPELINE2 = postPipeline("underwater");
   public static final int INT_VALUE = 1088;
   private static final WetReflectionEffect.State STATE = new WetReflectionEffect.State();
   private static GpuBuffer gpuBuffer;
   private static boolean flag;
   private static boolean flag2;
   private static boolean flag3;
   private static boolean flag4;
   private static boolean flag5;
   private static boolean y;
   private static int intValue = -1;
   private static Object lock;
   private static WorldRenderState worldRenderState;
   private static double doubleValue;
   private static double doubleValue2;
   private static boolean flag6;

   public static void detectRenderer() {
      if (!flag) {
         flag = true;
         flag5 = FabricLoader.getInstance().isModLoaded("sodium") || FabricLoader.getInstance().isModLoaded("iris");
         y = flag5 && SodiumTerrainMaterialBridge.isSupported();
         if (y) {
            ClientLog.info(
               "TerrainMaterials",
               "Sodium {} detected; Wet Ground and Snow Ground draw through a variant of Sodium's chunk program, other terrain materials keep Sodium output",
               SodiumTerrainMaterialBridge.sodiumVersion()
            );
         } else if (flag5) {
            ClientLog.warn(
               "TerrainMaterials", "Sodium/Iris detected; native terrain material hooks are unavailable, preserving renderer output and saved module choices"
            );
         }

         WorldRenderEvents.START_MAIN.register((StartMain)arg -> prepareFrame(arg.worldState()));
         WorldRenderEvents.AFTER_ENTITIES.register((AfterEntities)arg -> captureWet());
         WorldRenderEvents.BEFORE_TRANSLUCENT.register((BeforeTranslucent)arg -> captureWater());
         WorldRenderEvents.END_MAIN.register((EndMain)arg -> {
            if (isPassReady()) {
               try {
                  DropletSurfaceRenderer.render();
               } catch (RuntimeException e) {
                  fail("volumetric-surface", e);
               }
            }

            captureUnderwater();
         });
         ClientTickEvents.END_CLIENT_TICK.register(VolumetricWaterEngine::tick);
         ClientPlayConnectionEvents.DISCONNECT.register((Disconnect)(arg, arg2) -> reset());
         ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)arg -> reset());
      }
   }

   public static boolean isEnabled() {
      return flag2 || flag5;
   }

   public static boolean isPassReady() {
      return flag3 && !isEnabled();
   }

   public static boolean isFailing() {
      return flag2 || flag5 && (!y || SodiumTerrainMaterialBridge.isWarning() || SodiumTerrainMaterialBridge.isPatched());
   }

   public static boolean isTerrainPatched() {
      return isFailing() || flag5 && (SodiumTerrainMaterialBridge.isEnabled() || SodiumTerrainMaterialBridge.isFailing());
   }

   static boolean isSodiumReady() {
      return !flag2 && (!flag5 || y && !SodiumTerrainMaterialBridge.isPatched() && !SodiumTerrainMaterialBridge.isEnabled());
   }

   private static boolean isPending() {
      return flag3 && !isFailing();
   }

   private static boolean needsDepth() {
      return flag5 ? !isFailing() && (isActive(WetGround.getWetGround()) || isActive(SnowGround.getSnowGround())) : !flag2;
   }

   static boolean needsWetPass() {
      return y && gpuBuffer != null && isPending() && (isActive(WetGround.getWetGround()) || isActive(SnowGround.getSnowGround()));
   }

   static int bufferId() {
      return ((GlGpuBuffer)gpuBuffer).id;
   }

   private static boolean isActive(Module module2) {
      return module2 != null && module2.isRuntimeActive();
   }

   private static boolean anyActive() {
      return isActive(WavingFoliage.getWavingFoliage())
         || isActive(WetGround.getWetGround())
         || isActive(SnowGround.getSnowGround())
         || isActive(RealisticWater.getRealisticWater());
   }

   public static void logStatus() {
      ClientLog.debug("TerrainMaterials", "Native terrain material activated; generations follow shader reloads");
   }

   static void announceSnow(int i) {
      if (!flag5) {
         ClientLog.info("SnowGround", "Subdivided drift surfaces; cells per top={}, maximum relief={} blocks", i >= 2 ? 9 : 4, 0.55F);
      } else if (y) {
         ClientLog.info(
            "SnowGround",
            "Sodium {} chunk meshes carry snow tags; drift relief follows block corners without subdivision, maximum relief={} blocks",
            SodiumTerrainMaterialBridge.sodiumVersion(),
            0.55F
         );
      } else {
         ClientLog.warn("SnowGround", "Sodium/Iris without a supported terrain hook; snow terrain keeps renderer output, snowfall still draws");
      }
   }

   public static void reloadTerrain() {
      TerrainMaterialClassifier.refreshFlags();
      MinecraftClient client2 = MinecraftClient.getInstance();
      int i2 = !isActive(WavingFoliage.getWavingFoliage()) && !isActive(RealisticWater.getRealisticWater()) && !isActive(SnowGround.getSnowGround()) ? 0 : 1;
      if (client2 != null && (i2 != 0 || flag6)) {
         flag6 = i2 != 0;
         client2.execute(() -> {
            if (client2.world != null) {
               client2.worldRenderer.reload();
            }
         });
      }
   }

   public static void releaseIfIdle() {
      if (!anyActive()) {
         close();
      }
   }

   private static void prepareFrame(WorldRenderState worldRenderState2) {
      worldRenderState = worldRenderState2;
      flag4 = false;
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (lock != client3.world) {
         close();
         lock = client3.world;
         doubleValue = RenderClock.getTime();
         doubleValue2 = 0.0;
         TerrainMaterialClassifier.refreshFlags();
      }

      if (intValue != BloomQuality.intValue) {
         close();
         flag2 = false;
         intValue = BloomQuality.intValue;
         RENDER_PIPELINE_BY_RENDER_PIPELINE.clear();
         RENDER_PIPELINE_BY_RENDER_PIPELINE2.clear();
         SodiumTerrainMaterialBridge.releaseAll();
         reloadTerrain();
      }

      if (anyActive() && needsDepth() && worldRenderState2.cameraRenderState.pos != null && RenderCamera.isSubmerged()) {
         long l = DebugProfiler.startTimer();

         try {
            if (gpuBuffer == null) {
               gpuBuffer = RenderSystem.getDevice().createBuffer(() -> "Larp terrain material parameters", 136, 1088L);
               if (y) {
                  WorldLabelLayout.precompile(RENDER_PIPELINE);
                  ClientLog.info("TerrainMaterials", "Sodium Wet Ground and Snow Ground material parameters and wet reflection shader ready");
               } else {
                  decodePipeline(RenderPipelines.SOLID_TERRAIN);
                  decodePipeline(RenderPipelines.CUTOUT_TERRAIN);
                  decodePipeline(RenderPipelines.TRANSLUCENT);
                  terrainPipeline(RenderPipelines.SOLID_TERRAIN);
                  terrainPipeline(RenderPipelines.CUTOUT_TERRAIN);
                  terrainPipeline(RenderPipelines.TRANSLUCENT);
                  WorldLabelLayout.precompile(RENDER_PIPELINE);
                  WorldLabelLayout.precompile(RENDER_PIPELINE2);
                  ClientLog.info("TerrainMaterials", "Terrain, water, foliage, wet reflection, snow and underwater shaders ready");
               }
            }

            writeParameters(worldRenderState2);
            if (y) {
               SodiumTerrainMaterialBridge.disable(TerrainMaterialClassifier.isWetActive());
            }

            flag3 = true;
         } catch (RuntimeException e2) {
            fail(y ? "sodium-prepare" : "prepare", e2);
         } finally {
            DebugProfiler.addSample("TerrainMaterials", l);
         }
      }
   }

   public static RenderPipeline terrainPipeline(RenderPipeline renderPipeline) {
      if (flag5) {
         return renderPipeline;
      } else if (!flag2 && anyActive() && (renderPipeline != RenderPipelines.TRANSLUCENT || isActive(RealisticWater.getRealisticWater()))) {
         return renderPipeline != RenderPipelines.SOLID_TERRAIN && renderPipeline != RenderPipelines.CUTOUT_TERRAIN && renderPipeline != RenderPipelines.TRANSLUCENT
            ? renderPipeline
            : RENDER_PIPELINE_BY_RENDER_PIPELINE.computeIfAbsent(
               renderPipeline,
               arg3 -> {
                  int i3 = arg3 == RenderPipelines.TRANSLUCENT ? 1 : 0;
                  Builder builder2 = WorldLabelLayout.copyBuilder(arg3)
                     .withLocation(id("pipeline/temple/" + arg3.getLocation().getPath()))
                     .withVertexShader(id("temple/terrain"))
                     .withFragmentShader(id("temple/terrain"))
                     .withUniform("LarpMaterial", UniformType.UNIFORM_BUFFER);
                  if (i3 != 0) {
                     builder2.withSampler("SceneColor").withSampler("SceneDepth");
                  }

                  if (i3 != 0) {
                     builder2.withShaderDefine("LARP_WATER");
                  }

                  RenderPipeline renderPipeline2 = builder2.build();
                  WorldLabelLayout.precompile(renderPipeline2);
                  return renderPipeline2;
               }
            );
      } else {
         return RENDER_PIPELINE_BY_RENDER_PIPELINE2.getOrDefault(renderPipeline, renderPipeline);
      }
   }

   private static RenderPipeline decodePipeline(RenderPipeline renderPipeline3) {
      return RENDER_PIPELINE_BY_RENDER_PIPELINE2.computeIfAbsent(
         renderPipeline3,
         arg4 -> {
            Builder builder3 = WorldLabelLayout.copyBuilder(arg4)
               .withLocation(id("pipeline/temple/decode/" + arg4.getLocation().getPath()))
               .withVertexShader(id("temple/terrain_decode"));
            RenderPipeline renderPipeline4 = builder3.build();
            WorldLabelLayout.precompile(renderPipeline4);
            return renderPipeline4;
         }
      );
   }

   public static void bindUniforms(RenderPass renderPass, RenderPipeline renderPipeline5) {
      if (gpuBuffer != null && !flag2 && RENDER_PIPELINE_BY_RENDER_PIPELINE.containsValue(renderPipeline5)) {
         renderPass.setUniform("LarpMaterial", gpuBuffer.slice());
         if (renderPipeline5.getShaderDefines().flags().contains("LARP_WATER") && STATE.gpuTextureView != null) {
            renderPass.bindTexture("SceneColor", STATE.gpuTextureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
            renderPass.bindTexture("SceneDepth", STATE.gpuTextureView2, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
         }
      }
   }

   private static void writeParameters(WorldRenderState worldRenderState3) {
      WavingFoliage wavingFoliage = WavingFoliage.getWavingFoliage();
      RealisticWater realisticWater = RealisticWater.getRealisticWater();
      WetGround wetGround = WetGround.getWetGround();
      SnowGround snowGround = SnowGround.getSnowGround();
      boolean flag7 = isActive(snowGround);
      boolean flag8 = isActive(wavingFoliage);
      boolean flag9 = isActive(realisticWater);
      boolean flag10 = isActive(wetGround);
      double d = RenderClock.getTime();
      doubleValue2 = doubleValue2 + Math.clamp(d - doubleValue, 0.0, 0.1) * (flag8 ? wavingFoliage.speed.getValue() : 1.0);
      doubleValue = d;
      float f = Math.clamp(worldRenderState3.weatherRenderState.intensity, 0.0F, 1.0F);
      float f2 = flag10 ? wetGround.puddles.getValue().floatValue() / 100.0F : 0.0F;
      float f3 = flag10 ? wetGround.shine.getValue().floatValue() / 100.0F : 0.0F;
      float f4 = flag10 ? wetGround.wetness.getValue().floatValue() / 100.0F : 0.0F;
      if (flag10 && wetGround.wetterInRain.getValue()) {
         f2 = Math.min(1.0F, f2 + f * 0.35F);
         f3 = Math.min(1.0F, f3 + f * 0.25F);
         f4 = Math.min(1.0F, f4 + f * 0.25F);
      }

      CameraRenderState cameraRenderState2 = worldRenderState3.cameraRenderState;
      Matrix4f matrix = new Matrix4f(RenderCamera.getProjection()).mul(RenderCamera.getView());
      Matrix4f matrix2 = new Matrix4f(matrix).invert();
      float f5 = worldRenderState3.skyRenderState.sunAngle;
      float f6 = -((float)Math.sin(f5));
      float f7 = (float)Math.cos(f5);
      float f8 = Math.clamp(f7 * 1.8F + 0.15F, 0.0F, 1.0F) * (1.0F - f * 0.9F);
      int i4 = worldRenderState3.skyRenderState.skyColor;
      MemoryStack memoryStack = MemoryStack.stackPush();

      try {
         ByteBuffer buffer = memoryStack.malloc(1088);
         putVec4(
            buffer,
            (float)doubleValue2,
            flag8 ? wavingFoliage.strength.getValue().floatValue() : 0.0F,
            flag8 ? wavingFoliage.gusts.getValue().floatValue() / 100.0F : 0.0F,
            (float)d
         );
         putVec4(
            buffer,
            flag9 ? realisticWater.intensity.getValue().floatValue() / 100.0F : 0.0F,
            flag9 ? realisticWater.waves.getValue().floatValue() / 100.0F : 0.0F,
            flag9 && realisticWater.worldReflections.getValue() ? 1.0F : 0.0F,
            flag9 ? 1.0F : 0.0F
         );
         putVec4(
            buffer,
            flag9 && realisticWater.foam.getValue() ? 1.0F : 0.0F,
            flag9 && realisticWater.caustics.getValue() ? 1.0F : 0.0F,
            flag9 && realisticWater.underwater.getValue() ? 1.0F : 0.0F,
            0.0F
         );
         putVec4(buffer, f2, f3, flag10 && wetGround.raindrops.getValue() ? 1.0F + f : 0.0F, flag10 && wetGround.style.is("Flooded") ? 1.0F : 0.0F);
         putVec4(
            buffer,
            flag10 ? 1.0F : 0.0F,
            flag10 && wetGround.worldReflections.getValue() ? 1.0F : 0.0F,
            flag4 ? 1.0F : 0.0F,
            RenderCamera.getX() == CameraSubmersionType.WATER ? 1.0F : 0.0F
         );
         putVec4(buffer, f6, f7, 0.0F, f8);
         putVec4(buffer, (i4 >> 16 & 0xFF) / 255.0F, (i4 >> 8 & 0xFF) / 255.0F, (i4 & 0xFF) / 255.0F, f);
         putVec4(buffer, (float)(cameraRenderState2.pos.x % 8192.0), (float)cameraRenderState2.pos.y, (float)(cameraRenderState2.pos.z % 8192.0), f4);
         putVec4(
            buffer,
            flag7 ? snowGround.coverage.getValue().floatValue() / 100.0F : 0.0F,
            flag7 ? snowGround.depth.getValue().floatValue() / 100.0F : 0.0F,
            flag7 ? snowGround.sparkle.getValue().floatValue() / 100.0F : 0.0F,
            flag7 ? snowGround.qualityLevel() : 0.0F
         );
         matrix.get(buffer);
         buffer.position(buffer.position() + 64);
         matrix2.get(buffer);
         buffer.position(buffer.position() + 64);
         if (snowGround != null) {
            snowGround.writeUniforms(buffer, cameraRenderState2.pos, d, flag7);
         } else {
            for (int i5 = 0; i5 < 100; i5++) {
               buffer.putLong(0L);
            }
         }

         putVec4(buffer, (float)cameraRenderState2.pos.x, (float)cameraRenderState2.pos.y, (float)cameraRenderState2.pos.z, 0.0F);
         buffer.flip();
         RenderSystem.getDevice().createCommandEncoder().writeToBuffer(gpuBuffer.slice(), buffer);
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

   private static void captureWater() {
      if (isPassReady() && isActive(RealisticWater.getRealisticWater())) {
         try {
            STATE.ensureTargets(MinecraftClient.getInstance().getFramebuffer());
            flag4 = true;
            writeParameters(worldRenderState);
         } catch (RuntimeException e3) {
            fail("capture-water-scene", e3);
         }
      }
   }

   private static void captureWet() {
      WetGround wetGround2 = WetGround.getWetGround();
      if (isPending() && isActive(wetGround2) && wetGround2.worldReflections.getValue()) {
         try {
            Framebuffer framebuffer = MinecraftClient.getInstance().getFramebuffer();
            STATE.ensureTargets(framebuffer);
            flag4 = true;
            writeParameters(worldRenderState);
            runPass(RENDER_PIPELINE, framebuffer);
         } catch (RuntimeException e4) {
            fail("wet-reflection", e4);
         }
      }
   }

   private static void captureUnderwater() {
      RealisticWater realisticWater2 = RealisticWater.getRealisticWater();
      if (isPassReady() && isActive(realisticWater2) && realisticWater2.underwater.getValue() && RenderCamera.getX() == CameraSubmersionType.WATER) {
         try {
            Framebuffer framebuffer2 = MinecraftClient.getInstance().getFramebuffer();
            STATE.ensureTargets(framebuffer2);
            flag4 = true;
            writeParameters(worldRenderState);
            runPass(RENDER_PIPELINE2, framebuffer2);
         } catch (RuntimeException e5) {
            fail("underwater", e5);
         }
      }
   }

   private static void runPass(RenderPipeline renderPipeline6, Framebuffer framebuffer3) {
      CommandEncoder commandEncoder = RenderSystem.getDevice().createCommandEncoder();

      try (RenderPass renderPass2 = commandEncoder.createRenderPass(() -> "Larp " + renderPipeline6.getLocation(), framebuffer3.getColorAttachmentView(), OptionalInt.empty())) {
         renderPass2.setPipeline(renderPipeline6);
         renderPass2.setUniform("LarpMaterial", gpuBuffer.slice());
         renderPass2.bindTexture("SceneColor", STATE.gpuTextureView, RenderSystem.getSamplerCache().get(FilterMode.LINEAR));
         renderPass2.bindTexture("SceneDepth", STATE.gpuTextureView2, RenderSystem.getSamplerCache().get(FilterMode.NEAREST));
         renderPass2.draw(0, 3);
      }
   }

   static GpuBuffer getGpuBuffer() {
      return gpuBuffer;
   }

   static GpuTextureView sceneColor() {
      return STATE.gpuTextureView;
   }

   static GpuTextureView getGpuTextureView() {
      return STATE.gpuTextureView2;
   }

   static WorldRenderState getWorldRenderState() {
      return worldRenderState;
   }

   static void captureScene() {
      STATE.ensureTargets(MinecraftClient.getInstance().getFramebuffer());
      flag4 = true;
      writeParameters(worldRenderState);
   }

   private static RenderPipeline postPipeline(String text) {
      return RenderPipeline.builder()
         .withLocation(id("pipeline/temple/" + text))
         .withVertexShader(id("post/fullscreen"))
         .withFragmentShader(id("temple/" + text))
         .withUniform("LarpMaterial", UniformType.UNIFORM_BUFFER)
         .withSampler("SceneColor")
         .withSampler("SceneDepth")
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build();
   }

   private static void putVec4(ByteBuffer buffer2, float f9, float f10, float f11, float f12) {
      buffer2.putFloat(f9).putFloat(f10).putFloat(f11).putFloat(f12);
   }

   private static Identifier id(String text2) {
      return Identifier.of("larp-client", text2);
   }

   private static void fail(String text3, RuntimeException e6) {
      flag2 = true;
      close();
      reloadTerrain();
      ClientLog.error("TerrainMaterials", "stage=" + text3 + "; restored vanilla terrain; retry after resource reload", e6);
   }

   public static void close() {
      flag4 = false;
      flag3 = false;
      if (gpuBuffer != null) {
         gpuBuffer.close();
         gpuBuffer = null;
      }

      STATE.capture();
      DropletSurfaceRenderer.close();
   }

   public static void reset() {
      VolumetricWaterEngine.reset();
      close();
      worldRenderState = null;
      lock = null;
      doubleValue2 = 0.0;
      doubleValue = RenderClock.getTime();
   }

   private WetReflectionEffect() {
   }

   private static final class State {
      private GpuTexture gpuTexture;
      private GpuTexture gpuTexture2;
      private GpuTextureView gpuTextureView;
      private GpuTextureView gpuTextureView2;

      private void ensureTargets(Framebuffer framebuffer4) {
         if (framebuffer4.getDepthAttachment() == null) {
            throw new IllegalStateException("Terrain target has no depth texture");
         } else {
            if (this.gpuTexture == null
               || this.gpuTexture.getWidth(0) != framebuffer4.textureWidth
               || this.gpuTexture.getHeight(0) != framebuffer4.textureHeight
               || this.gpuTexture.getFormat() != framebuffer4.getColorAttachment().getFormat()
               || this.gpuTexture2.getFormat() != framebuffer4.getDepthAttachment().getFormat()) {
               this.capture();
               GpuDevice gpuDevice = RenderSystem.getDevice();
               byte b = 5;
               this.gpuTexture = gpuDevice.createTexture(
                  "Larp material scene", b, framebuffer4.getColorAttachment().getFormat(), framebuffer4.textureWidth, framebuffer4.textureHeight, 1, 1
               );
               this.gpuTexture2 = gpuDevice.createTexture(
                  "Larp material depth", b, framebuffer4.getDepthAttachment().getFormat(), framebuffer4.textureWidth, framebuffer4.textureHeight, 1, 1
               );
               this.gpuTextureView = gpuDevice.createTextureView(this.gpuTexture);
               this.gpuTextureView2 = gpuDevice.createTextureView(this.gpuTexture2);
            }

            CommandEncoder commandEncoder2 = RenderSystem.getDevice().createCommandEncoder();
            commandEncoder2.copyTextureToTexture(framebuffer4.getColorAttachment(), this.gpuTexture, 0, 0, 0, 0, 0, framebuffer4.textureWidth, framebuffer4.textureHeight);
            commandEncoder2.copyTextureToTexture(framebuffer4.getDepthAttachment(), this.gpuTexture2, 0, 0, 0, 0, 0, framebuffer4.textureWidth, framebuffer4.textureHeight);
         }
      }

      private void capture() {
         if (this.gpuTextureView != null) {
            this.gpuTextureView.close();
            this.gpuTextureView = null;
         }

         if (this.gpuTextureView2 != null) {
            this.gpuTextureView2.close();
            this.gpuTextureView2 = null;
         }

         if (this.gpuTexture != null) {
            this.gpuTexture.close();
            this.gpuTexture = null;
         }

         if (this.gpuTexture2 != null) {
            this.gpuTexture2.close();
            this.gpuTexture2 = null;
         }
      }
   }
}
