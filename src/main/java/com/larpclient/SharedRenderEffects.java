package com.larpclient;

import com.larpclient.module.AmbientParticles;
import com.larpclient.module.AttackRaycast;
import com.larpclient.module.BlockOverlay;
import com.larpclient.module.Chams;
import com.larpclient.module.ChinaHat;
import com.larpclient.module.DamageMarkers;
import com.larpclient.module.HitFX;
import com.larpclient.module.JumpFX;
import com.larpclient.module.KillFX;
import com.larpclient.module.LineGlyphs;
import com.larpclient.module.PearlParticles;
import com.larpclient.module.PlayerModel;
import com.larpclient.module.SelfVisuals;
import com.larpclient.module.SkyShader;
import com.larpclient.module.TargetAura;
import com.larpclient.module.Wings;
import com.larpclient.module.WorldLyrics;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientLifecycleEvents.ClientStopping;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.EndTick;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents.StartTick;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldExtractionContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.AfterBlockOutlineExtraction;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.BeforeBlockOutline;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.render.state.WorldRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.LivingEntity;

public final class SharedRenderEffects {
   public static final ParticleEmitterEngine PARTICLE_EMITTER_ENGINE = new ParticleEmitterEngine();
   public static final RibbonTrailEngine RIBBON_TRAIL_ENGINE = new RibbonTrailEngine();
   public static final BodyTrailEngine BODY_TRAIL_ENGINE = new BodyTrailEngine();
   public static final GhostTrail GHOST_TRAIL = new GhostTrail();
   private static List<PlacementPreview> x = List.of();
   private static EffectDrawBuffers effectDrawBuffers;
   private static ClientWorld clientWorld;
   private static boolean flag;
   private static int intValue = -1;
   private static LivingEntity livingEntity;
   private static double doubleValue;
   private static WorldRenderState worldRenderState;
   private static float floatValue;
   private static EntityRenderState entityRenderState;
   private static CosmeticSubmissionHandler.Material material;
   private static double doubleValue2;
   private static double doubleValue3;
   private static int intValue2;
   private static boolean flag2;
   private static boolean flag3;
   private static Boolean booleanValue;
   private static final Set<String> STRING_SET = new HashSet<>();
   private static int intValue3 = -1;

   static void runEffect(String text, Runnable task) {
      if (intValue3 != BloomQuality.intValue) {
         STRING_SET.clear();
         intValue3 = BloomQuality.intValue;
      }

      if (!STRING_SET.contains(text)) {
         try {
            task.run();
         } catch (RuntimeException e) {
            STRING_SET.add(text);
            RenderPerformanceStats.clearEffect(text);
            if (text.equals("Chams")) {
               Chams chams = Chams.getChams();
               if (chams != null) {
                  chams.close();
               }
            }

            if (text.equals("CrystalChams")) {
               CrystalChams crystalChams = CrystalChams.getCrystalChams();
               if (crystalChams != null) {
                  crystalChams.clearCache();
               }
            }

            if (text.equals("Pets")) {
               Pets pets = Pets.getY();
               if (pets != null) {
                  pets.reset();
               }
            }

            if (text.equals("CryptoPets")) {
               CryptoPets cryptoPets = CryptoPets.getCryptoPets();
               if (cryptoPets != null) {
                  cryptoPets.reset();
               }
            }

            if (text.equals("EmoteProps")) {
               EmotePropRenderer.clear();
            }

            if (text.equals("PlayerModel")) {
               PlayerModel playerModel = PlayerModel.getPlayerModel();
               if (playerModel != null) {
                  playerModel.reload();
               }
            }

            if (text.equals("SnowGround")) {
               SnowGround snowGround = SnowGround.getSnowGround();
               if (snowGround != null) {
                  snowGround.reload();
               }
            }

            if (text.equals("KillFX")) {
               KillFX killFX = KillFX.getX();
               if (killFX != null) {
                  killFX.reset();
               }
            }

            if (effectDrawBuffers != null) {
               effectDrawBuffers.clear();
            }

            ClientLog.error("Render", "Cosmetic stage=" + text + "; isolated until resource reload", e);
         }
      }
   }

   static boolean isReady(String text2) {
      return !needsInit(text2);
   }

   public static boolean needsInit(String text3) {
      return intValue3 != BloomQuality.intValue || !STRING_SET.contains(text3);
   }

   private static void renderGroup(String text4, EffectGeometryRenderer effectGeometryRenderer, Runnable task2) {
      runEffect(text4, () -> {
         try {
            task2.run();
         } finally {
            effectGeometryRenderer.setSoft(false);
            effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
         }
      });
   }

   private static void extract(WorldExtractionContext worldExtractionContext) {
      RenderCamera.setY(worldExtractionContext.frustum());
      worldRenderState = worldExtractionContext.worldState();
      flag3 = false;

      for (PlacementPreview placementPreview : x) {
         runEffect(placementPreview.label(), () -> placementPreview.extract(worldExtractionContext));
      }

      floatValue = worldExtractionContext.tickCounter().getTickProgress(false);
      CameraRenderState cameraRenderState2 = worldRenderState.cameraRenderState;
      EntityMaterialRenderer.prepare(cameraRenderState2);
      RenderPerformanceStats.prepareAll(floatValue, cameraRenderState2);
      PlayerModel playerModel2 = PlayerModel.getPlayerModel();
      if (playerModel2 != null) {
         runEffect("PlayerModel", () -> playerModel2.tick(floatValue, cameraRenderState2.pos));
      }

      JumpFX jumpFX = JumpFX.getJumpFX();
      if (jumpFX != null) {
         runEffect("JumpFX", jumpFX::spawnParticles);
      }

      KillFX killFX2 = KillFX.getX();
      if (killFX2 != null) {
         runEffect("KillFX", () -> killFX2.prepare(cameraRenderState2));
      }

      CrystalChams crystalChams2 = CrystalChams.getCrystalChams();
      if (crystalChams2 != null) {
         runEffect("CrystalChams", () -> crystalChams2.tick(floatValue));
      }

      Pets pets2 = Pets.getY();
      if (pets2 != null) {
         runEffect("Pets", () -> pets2.tick(floatValue, cameraRenderState2));
      }

      CryptoPets cryptoPets2 = CryptoPets.getCryptoPets();
      if (cryptoPets2 != null) {
         runEffect("CryptoPets", () -> cryptoPets2.tick(floatValue, cameraRenderState2));
      }

      runEffect("EmoteProps", () -> EmotePropRenderer.tick(floatValue));
      SnowGround snowGround2 = SnowGround.getSnowGround();
      if (snowGround2 != null) {
         runEffect("SnowGround", () -> snowGround2.tick(floatValue, cameraRenderState2));
      }

      runEffect("Trails", () -> RIBBON_TRAIL_ENGINE.tick(cameraRenderState2.pos, floatValue));
      runEffect("Body Trails", () -> BODY_TRAIL_ENGINE.tick(cameraRenderState2.pos, floatValue));
      runEffect("GhostEcho", () -> GHOST_TRAIL.capture(cameraRenderState2.pos));
      runEffect("Comets", () -> SelfCometsRenderer.tick(floatValue));
      runEffect("HitZone", AttackRaycast::renderRay);
      TargetAura targetAura = TargetAura.getTargetAura();
      if (targetAura != null) {
         runEffect("TargetAura", () -> targetAura.tick(floatValue));
      }

      runEffect("Particles", () -> PARTICLE_EMITTER_ENGINE.prepare(cameraRenderState2.pos, floatValue, worldExtractionContext.frustum()));
      AmbientParticles ambientParticles = AmbientParticles.getAmbientParticles();
      if (ambientParticles != null && ambientParticles.isOperational()) {
         runEffect("Ambient Particles", () -> ambientParticles.getAmbientEmitter().tickPosition(cameraRenderState2.pos, floatValue, worldExtractionContext.frustum()));
      }

      Chams chams2 = Chams.getChams();
      if (chams2 != null) {
         runEffect("Chams", () -> chams2.prepare(floatValue));
      }

      ChinaHat chinaHat = ChinaHat.getChinaHat();
      if (chinaHat != null) {
         runEffect("ChinaHat", () -> chinaHat.tick(floatValue));
      }

      Wings wings = Wings.getWings();
      if (wings != null) {
         runEffect("Wings", () -> wings.tick(floatValue));
      }

      DamageMarkers damageMarkers = DamageMarkers.getDamageMarkers();
      if (damageMarkers != null) {
         runEffect("DamageMarkers", () -> damageMarkers.prepare(cameraRenderState2));
      }

      WorldLyrics worldLyrics = WorldLyrics.getWorldLyrics();
      if (worldLyrics != null) {
         runEffect("WorldLyrics", () -> worldLyrics.tick(cameraRenderState2));
      }

      entityRenderState = null;
      SelfVisuals selfVisuals = SelfVisuals.getSelfVisuals();
      material = null;
      flag2 = false;
      doubleValue3 = 0.0;
      if (selfVisuals != null && selfVisuals.isActive() && selfVisuals.hasOutline()) {
         runEffect("SelfVisuals", () -> {
            entityRenderState = CosmeticSubmissionHandler.renderStateOf(MinecraftClient.getInstance().player, floatValue);
            material = !selfVisuals.isMaterial() ? null : (selfVisuals.getMaterial() == null ? CosmeticSubmissionHandler.Material.TINT : selfVisuals.getMaterial());
            doubleValue2 = selfVisuals.opacity();
            intValue2 = GuiTheme.intValue;
            doubleValue3 = selfVisuals.isZ() && selfVisuals.enhancedRefraction.getValue() ? selfVisuals.refractionStrength.getValue() : 0.0;
            flag2 = selfVisuals.isMaterial() && selfVisuals.modelBloom.getValue() && (!selfVisuals.isZ() || RenderQuality.level != BloomQuality.Level.Off);
         });
      }
   }

   public static boolean isEnabled() {
      return !flag;
   }

   public static boolean isHidden(EntityRenderState entityRenderState2) {
      return entityRenderState != null && material != null && worldRenderState != null && worldRenderState.entityRenderStates.contains(entityRenderState2);
   }

   public static void init() {
      RenderPerformanceStats.register(LarpClient.getInstance().getModuleManager().getModules());
      x = LarpClient.getInstance()
         .getModuleManager()
         .getModules()
         .stream()
         .filter(arg -> arg instanceof PlacementPreview.Callback)
         .map(arg -> ((PlacementPreview.Callback)arg).placementHighlight())
         .toList();
      ClientTickEvents.END_CLIENT_TICK.register((EndTick)arg -> {
         JumpFX jumpFX2 = JumpFX.getJumpFX();
         if (jumpFX2 != null && !arg.isPaused()) {
            jumpFX2.tick();
         }

         if (!arg.isPaused()) {
            RenderPerformanceStats.tickAll(arg);
         }
      });
      ClientTickEvents.START_CLIENT_TICK.register((StartTick)arg -> {
         FlameParticles.tick();
         if (arg.world != clientWorld) {
            RenderPerformanceStats.clearAll();
            runEffect("Scene resource cleanup", SceneRenderResources::releaseAll);
            runEffect("Refraction cleanup", RefractionPostEffect::close);
            HandEffectRenderer.close();
            HandChamsRenderer.close();
            FlameParticles.reset();
            CrystalChams jumpFX2 = CrystalChams.getCrystalChams();
            if (jumpFX2 != null) {
               jumpFX2.clearCache();
            }

            Pets pets3 = Pets.getY();
            if (pets3 != null) {
               pets3.reset();
            }

            CryptoPets cryptoPets3 = CryptoPets.getCryptoPets();
            if (cryptoPets3 != null) {
               cryptoPets3.reset();
            }

            DamageMarkers damageMarkers2 = DamageMarkers.getDamageMarkers();
            if (damageMarkers2 != null) {
               damageMarkers2.reset();
            }

            WorldLyrics worldLyrics2 = WorldLyrics.getWorldLyrics();
            if (worldLyrics2 != null) {
               worldLyrics2.reset();
            }

            KillFX killFX3 = KillFX.getX();
            if (killFX3 != null) {
               killFX3.reset();
            }

            x.forEach(PlacementPreview::clearFades);
            clientWorld = arg.world;
            worldRenderState = null;
            entityRenderState = null;
            PARTICLE_EMITTER_ENGINE.clearCounts();
            RIBBON_TRAIL_ENGINE.clear();
            BODY_TRAIL_ENGINE.clear();
            GHOST_TRAIL.clear();
            SelfCometsRenderer.clear();
            AmbientParticles ambientParticles2 = AmbientParticles.getAmbientParticles();
            if (ambientParticles2 != null) {
               ambientParticles2.clear();
            }

            JumpFX jumpFX3 = JumpFX.getJumpFX();
            if (jumpFX3 != null) {
               jumpFX3.reset();
            }

            BlockOverlay blockOverlay = BlockOverlay.getBlockOverlay();
            if (blockOverlay != null) {
               blockOverlay.reset();
            }

            WorldColorPostEffect.reset();
            MotionBlurEffect.close();
            EntityHaloEffect.close();
            LightmapTintEffect.close();
            SoftParticlePipeline.close();
            CosmeticSubmissionHandler.clearCache();
            Chams chams3 = Chams.getChams();
            if (chams3 != null) {
               chams3.close();
            }

            PlayerModel playerModel3 = PlayerModel.getPlayerModel();
            if (playerModel3 != null) {
               playerModel3.reset();
            }

            livingEntity = null;
            HudRenderer.resetAnimations();
            HudRenderer.invalidate();
            ClientLog.debug("Render", "World changed; transient effects cleared");
         }

         if (!arg.isPaused()) {
            RenderClock.tick();
            GHOST_TRAIL.prune();
            PARTICLE_EMITTER_ENGINE.tick(1.0, (arg2, arg3) -> WorldRaycast.cast(arg.world, arg2, arg3));
            RIBBON_TRAIL_ENGINE.prune();
            BODY_TRAIL_ENGINE.prune();
            KillFX killFX4 = KillFX.getX();
            if (killFX4 != null) {
               runEffect("KillFX", () -> killFX4.tick());
            }
         }
      });
      WorldRenderEvents.AFTER_BLOCK_OUTLINE_EXTRACTION.register((AfterBlockOutlineExtraction)(arg, jumpFX2) -> {
         BlockOverlay pets3 = BlockOverlay.getBlockOverlay();
         if (pets3 != null) {
            pets3.extract(arg, jumpFX2);
         }
      });
      WorldRenderEvents.BEFORE_BLOCK_OUTLINE.register((BeforeBlockOutline)(arg, jumpFX2) -> {
         BlockOverlay pets3 = BlockOverlay.getBlockOverlay();
         return pets3 == null || !pets3.isTargeted(jumpFX2.pos(), arg.worldState());
      });
      WorldRenderEvents.END_EXTRACTION.register(SharedRenderEffects::extract);
      WorldRenderEvents.BEFORE_TRANSLUCENT.register(SharedRenderEffects::renderTranslucent);
      WorldRenderEvents.END_MAIN.register(SharedRenderEffects::renderOpaque);
      ClientLifecycleEvents.CLIENT_STOPPING.register((ClientStopping)arg -> {
         RenderPerformanceStats.clearAll();
         runEffect("Scene resource cleanup", SceneRenderResources::releaseAll);
         runEffect("Refraction cleanup", RefractionPostEffect::close);
         HandEffectRenderer.close();
         FlameParticles.reset();
         DamageMarkers damageMarkers3 = DamageMarkers.getDamageMarkers();
         if (damageMarkers3 != null) {
            damageMarkers3.reset();
         }

         WorldLyrics pets3 = WorldLyrics.getWorldLyrics();
         if (pets3 != null) {
            pets3.stop();
         }

         KillFX cryptoPets3 = KillFX.getX();
         if (cryptoPets3 != null) {
            cryptoPets3.reset();
         }

         x.forEach(PlacementPreview::clearFades);
         BloomQuality.close();
         SoftParticlePipeline.close();
         EntityHaloEffect.close();
         LightmapTintEffect.close();
         Chams damageMarkers2 = Chams.getChams();
         if (damageMarkers2 != null) {
            damageMarkers2.close();
         }

         GHOST_TRAIL.clear();
         SelfCometsRenderer.clear();
         AmbientParticles worldLyrics2 = AmbientParticles.getAmbientParticles();
         if (worldLyrics2 != null) {
            worldLyrics2.clear();
         }

         JumpFX killFX3 = JumpFX.getJumpFX();
         if (killFX3 != null) {
            killFX3.reset();
         }

         BlockOverlay ambientParticles2 = BlockOverlay.getBlockOverlay();
         if (ambientParticles2 != null) {
            ambientParticles2.reset();
         }

         LineGlyphs jumpFX3 = LineGlyphs.getLineGlyphs();
         if (jumpFX3 != null) {
            jumpFX3.reset();
         }

         PearlParticles blockOverlay = PearlParticles.getPearlParticles();
         if (blockOverlay != null) {
            blockOverlay.clear();
         }

         SkyShader chams3 = SkyShader.getSkyShader();
         if (chams3 != null) {
            chams3.reset();
         }

         SnowGround playerModel3 = SnowGround.getSnowGround();
         if (playerModel3 != null) {
            playerModel3.reset();
         }

         MenuNebulaRenderer.close();
         GuiAuroraRenderer.close();
         ClickGuiTextRenderer.close();
         ColoredGeometryPipeline.releaseFramebuffer();
         if (effectDrawBuffers != null) {
            effectDrawBuffers.close();
         }
      });
      ClientLog.info("Render", "Shared effects initialized; depth-tested ribbons, particle pool, bloom and blur");
   }

   public static void onHit(LivingEntity living) {
      setTarget(living);
      HitFX hitFX = HitFX.getHitFX();
      if (hitFX != null && hitFX.isOperational()) {
         hitFX.onHit(living);
      }
   }

   public static void setTarget(LivingEntity living2) {
      livingEntity = living2;
      doubleValue = RenderClock.tickSeconds();
   }

   public static LivingEntity getLivingEntity() {
      return livingEntity != null
            && livingEntity.isAlive()
            && livingEntity.getEntityWorld() == MinecraftClient.getInstance().world
            && RenderClock.tickSeconds() - doubleValue < 3.0
         ? livingEntity
         : null;
   }

   private static void reinit() {
      SceneRenderResources.reset();
      RefractionPostEffect.reset();
      if (intValue != BloomQuality.intValue) {
         intValue = BloomQuality.intValue;
         WorldLabelLayout.precompile(WorldLabelLayout.RENDER_PIPELINE);
         EffectGeometryRenderer.initPipelines();
      }
   }

   private static void renderTranslucent(WorldRenderContext worldRenderContext) {
      if (intValue != BloomQuality.intValue) {
         flag = false;
      }

      if (!flag && worldRenderContext.matrices() != null && worldRenderContext.worldState() == worldRenderState && MinecraftClient.getInstance().world != null) {
         if (effectDrawBuffers == null) {
            effectDrawBuffers = new EffectDrawBuffers();
         }

         GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride;
         GpuTextureView gpuTextureView2 = RenderSystem.outputDepthTextureOverride;
         String text5 = "shader initialization before translucent terrain";

         try {
            reinit();
            flag3 = true;
            EntityRenderState entityRenderState3 = entityRenderState;
            text5 = "SelfVisuals outline mask / player material before translucent terrain";
            renderSelf(worldRenderContext, entityRenderState3);
            text5 = "Comets before translucent terrain";
            EffectGeometryRenderer effectGeometryRenderer2 = new EffectGeometryRenderer(worldRenderContext.matrices(), effectDrawBuffers, worldRenderContext.worldState().cameraRenderState);
            renderGroup("Comets", effectGeometryRenderer2, () -> {
               SelfCometsRenderer.render(effectGeometryRenderer2, false);
               effectDrawBuffers.flush();
            });
            SceneRenderResources.markHudDrawn();
            SceneRenderResources.markWorldDrawn();
            if (entityRenderState3 != null && flag2 || SelfCometsRenderer.isActive()) {
               SceneRenderResources.captureTranslucentDepth();
            }
         } catch (RuntimeException e2) {
            flag = true;
            ClientLog.error("Render", "VisualRuntime stage=" + text5 + "; output attachments restored; retry on resource reload", e2);
         } finally {
            RenderSystem.outputColorTextureOverride = gpuTextureView;
            RenderSystem.outputDepthTextureOverride = gpuTextureView2;
         }
      }
   }

   private static void renderSelf(WorldRenderContext worldRenderContext2, EntityRenderState entityRenderState4) {
      if (entityRenderState4 != null && !Boolean.valueOf(flag3).equals(booleanValue)) {
         booleanValue = flag3;
         if (flag3) {
            ClientLog.info("SelfVisuals", "Drawing before translucent terrain; glass, water and ice blend over the player");
         } else {
            ClientLog.warn("SelfVisuals", "Hook before translucent terrain did not run; drawing at END_MAIN, where glass hides the player");
         }
      }

      runEffect("SelfVisuals outline", () -> EntityHaloEffect.render(worldRenderContext2.matrices(), entityRenderState4));
      if (entityRenderState4 != null && material == CosmeticSubmissionHandler.Material.GLASS && doubleValue3 > 0.0 && EntityMaterialRenderer.ensureInitialized()) {
         runEffect(
            "Liquid Glass refraction",
            () -> RefractionPostEffect.apply(
               "Liquid Glass",
               () -> {
                  try {
                     CosmeticSubmissionHandler.renderWithBloom(
                        entityRenderState4, worldRenderContext2.matrices(), effectDrawBuffers, CosmeticSubmissionHandler.Material.GLASS_MASK, -1, doubleValue2, true, false
                     );
                     effectDrawBuffers.flush();
                  } finally {
                     effectDrawBuffers.clear();
                  }
               },
               doubleValue3
            )
         );
      }

      if (entityRenderState4 != null && material != null && (material != CosmeticSubmissionHandler.Material.GLASS || EntityMaterialRenderer.ensureInitialized())) {
         runEffect("SelfVisuals", () -> {
            long l = DebugProfiler.startTimer();
            CosmeticSubmissionHandler.render(entityRenderState4, worldRenderContext2.matrices(), effectDrawBuffers, material, intValue2, doubleValue2, true);
            effectDrawBuffers.flush();
            SceneRenderResources.markHudDrawn();
            SceneRenderResources.markWorldDrawn();
            DebugProfiler.addSample("SelfVisuals body material", l);
         });
      }
   }

   private static void renderOpaque(WorldRenderContext worldRenderContext3) {
      if (intValue != BloomQuality.intValue) {
         flag = false;
      }

      if (!flag && worldRenderContext3.matrices() != null && worldRenderContext3.worldState() == worldRenderState) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         if (client2.world != null) {
            if (effectDrawBuffers == null) {
               effectDrawBuffers = new EffectDrawBuffers();
            }

            GpuTextureView gpuTextureView3 = RenderSystem.outputColorTextureOverride;
            GpuTextureView gpuTextureView4 = RenderSystem.outputDepthTextureOverride;
            String text6 = "shader initialization";

            try {
               if (flag3) {
                  SceneRenderResources.markHudDrawn();
                  SceneRenderResources.markWorldDrawn();
               } else {
                  reinit();
               }

               float f = floatValue;
               EffectGeometryRenderer effectGeometryRenderer3 = new EffectGeometryRenderer(worldRenderContext3.matrices(), effectDrawBuffers, worldRenderContext3.worldState().cameraRenderState);
               text6 = "Wings Ender Dragon opaque pass";
               Wings wings2 = Wings.getWings();
               if (wings2 != null && wings2.isOperational() && wings2.isDragon()) {
                  runEffect("Wings", () -> {
                     if (wings2.renderModel(worldRenderContext3.matrices(), effectDrawBuffers)) {
                        effectDrawBuffers.flush();
                        SceneRenderResources.markHudDrawn();
                        SceneRenderResources.markWorldDrawn();
                     }
                  });
               }

               AmbientParticles ambientParticles3 = AmbientParticles.getAmbientParticles();
               int i = ambientParticles3 != null && ambientParticles3.isOperational() && !STRING_SET.contains("Ambient Particles") ? 1 : 0;
               SoftParticlePipeline.prepare(
                  !STRING_SET.contains("Particles") && PARTICLE_EMITTER_ENGINE.isActive()
                     || i != 0 && ambientParticles3.getAmbientEmitter().hasParticles()
                     || RenderPerformanceStats.anySoft()
               );
               text6 = "Particles/Trails/Body Trails/TargetAura/GhostEcho/Comets/HitZone/BlockOverlay base geometry";
               renderEffects(worldRenderContext3, effectGeometryRenderer3, f, false);
               PlayerModel playerModel4 = PlayerModel.getPlayerModel();
               if (playerModel4 != null) {
                  runEffect("PlayerModel", () -> playerModel4.render(worldRenderContext3.matrices(), effectDrawBuffers));
               }

               effectDrawBuffers.flush();
               SceneRenderResources.markHudDrawn();
               SceneRenderResources.markWorldDrawn();
               text6 = "Chams nearest-surface gradient silhouette";
               Chams chams4 = Chams.getChams();
               if (chams4 != null) {
                  runEffect("Chams", () -> chams4.render(worldRenderContext3.matrices(), effectDrawBuffers, f));
               }

               EntityRenderState entityRenderState5 = entityRenderState;
               text6 = "SelfVisuals outline mask / player material";
               if (!flag3) {
                  renderSelf(worldRenderContext3, entityRenderState5);
               }

               TargetAura targetAura2 = TargetAura.getTargetAura();
               DamageMarkers damageMarkers4 = DamageMarkers.getDamageMarkers();
               if (damageMarkers4 != null) {
                  runEffect("DamageMarkers", () -> damageMarkers4.render(worldRenderContext3.matrices(), worldRenderContext3.worldState().cameraRenderState));
               }

               WorldLyrics worldLyrics3 = WorldLyrics.getWorldLyrics();
               if (worldLyrics3 != null) {
                  runEffect("WorldLyrics", () -> worldLyrics3.render(worldRenderContext3.matrices(), worldRenderContext3.worldState().cameraRenderState, false));
               }

               JumpFX jumpFX4 = JumpFX.getJumpFX();
               BlockOverlay blockOverlay2 = BlockOverlay.getBlockOverlay();
               KillFX killFX5 = KillFX.getX();
               text6 = "ChinaHat after player materials";
               ChinaHat chinaHat2 = ChinaHat.getChinaHat();
               if (chinaHat2 != null) {
                  runEffect("ChinaHat", () -> {
                     chinaHat2.render(effectGeometryRenderer3, f);
                     effectDrawBuffers.flush();
                  });
               }

               text6 = "Wings after player materials";
               if (wings2 != null && wings2.isOperational() && !wings2.isDragon()) {
                  renderGroup("Wings", effectGeometryRenderer3, () -> wings2.renderMembrane(effectGeometryRenderer3, effectDrawBuffers));
               }

               Framebuffer framebuffer = RenderPerformanceStats.anyGlowing()
                     || hasActiveEffects(RenderClock.getTime())
                     || !STRING_SET.contains("Particles") && PARTICLE_EMITTER_ENGINE.hasPending()
                     || i != 0 && ambientParticles3.getAmbientEmitter().hasContent()
                     || !STRING_SET.contains("Trails") && RIBBON_TRAIL_ENGINE.isActive()
                     || !STRING_SET.contains("Body Trails") && BODY_TRAIL_ENGINE.isActive()
                     || !STRING_SET.contains("BlockOverlay") && blockOverlay2 != null && blockOverlay2.hasTarget(worldRenderContext3.worldState())
                     || x.stream().anyMatch(arg4 -> !STRING_SET.contains(arg4.label()) && arg4.hasPreview(worldRenderContext3.worldState()))
                     || !STRING_SET.contains("Comets") && SelfCometsRenderer.isActive()
                     || !STRING_SET.contains("JumpFX") && jumpFX4 != null && jumpFX4.hasGlow()
                     || !STRING_SET.contains("KillFX") && killFX5 != null && killFX5.hasPumpkin()
                     || !STRING_SET.contains("HitZone") && AttackRaycast.isZoneVisible()
                     || !STRING_SET.contains("GhostEcho") && GHOST_TRAIL.hasGhosts()
                     || !STRING_SET.contains("TargetAura") && targetAura2 != null && targetAura2.isActive()
                     || !STRING_SET.contains("SelfVisuals") && entityRenderState5 != null && flag2 && needsInit("SelfVisuals bloom")
                     || !STRING_SET.contains("Wings") && wings2 != null && wings2.hasVisibleWings()
                     || !STRING_SET.contains("ChinaHat") && chinaHat2 != null && chinaHat2.isActive()
                     || !STRING_SET.contains("WorldLyrics") && worldLyrics3 != null && worldLyrics3.isReady()
                  ? BloomQuality.getFramebuffer()
                  : null;
               text6 = "explicit bloom mask / composite";
               if (framebuffer != null) {
                  RenderSystem.outputColorTextureOverride = framebuffer.getColorAttachmentView();
                  RenderSystem.outputDepthTextureOverride = framebuffer.getDepthAttachmentView();
                  renderEffects(worldRenderContext3, effectGeometryRenderer3, f, true);
                  if (worldLyrics3 != null && worldLyrics3.isReady()) {
                     runEffect("WorldLyrics", () -> worldLyrics3.render(worldRenderContext3.matrices(), worldRenderContext3.worldState().cameraRenderState, true));
                  }

                  if (wings2 != null && wings2.hasVisibleWings()) {
                     renderGroup("Wings", effectGeometryRenderer3, () -> wings2.renderDragon(effectGeometryRenderer3, effectDrawBuffers));
                  }

                  if (chinaHat2 != null && !STRING_SET.contains("ChinaHat") && chinaHat2.isActive()) {
                     runEffect("ChinaHat", () -> chinaHat2.renderHorns(effectGeometryRenderer3, effectDrawBuffers));
                  }

                  GpuTextureView gpuTextureView5 = flag3 ? SceneRenderResources.translucentDepth() : null;
                  if (gpuTextureView5 != null) {
                     RenderSystem.outputDepthTextureOverride = gpuTextureView5;
                  }

                  if (flag3) {
                     renderGroup("Comets", effectGeometryRenderer3, () -> {
                        SelfCometsRenderer.render(effectGeometryRenderer3, true);
                        effectDrawBuffers.flush();
                     });
                  }

                  if (entityRenderState5 != null && flag2) {
                     runEffect(
                        "SelfVisuals bloom",
                        () -> {
                           CosmeticSubmissionHandler.renderWithBloom(
                              entityRenderState5,
                              worldRenderContext3.matrices(),
                              effectDrawBuffers,
                              material == CosmeticSubmissionHandler.Material.GLASS ? CosmeticSubmissionHandler.Material.GLASS_GLOW : material,
                              intValue2,
                              material == CosmeticSubmissionHandler.Material.GLASS ? doubleValue2 * 0.25 : 0.25,
                              true,
                              false
                           );
                           effectDrawBuffers.flush();
                        }
                     );
                  }

                  RenderSystem.outputColorTextureOverride = gpuTextureView3;
                  RenderSystem.outputDepthTextureOverride = gpuTextureView4;
                  BloomQuality.renderWorldBloom();
               }
            } catch (RuntimeException e3) {
               flag = true;
               ClientLog.error("Render", "VisualRuntime stage=" + text6 + "; output attachments restored; retry on resource reload", e3);
            } finally {
               RenderSystem.outputColorTextureOverride = gpuTextureView3;
               RenderSystem.outputDepthTextureOverride = gpuTextureView4;
               DamageMarkers damageMarkers5 = DamageMarkers.getDamageMarkers();
               if (damageMarkers5 != null) {
                  damageMarkers5.close();
               }

               WorldLyrics worldLyrics4 = WorldLyrics.getWorldLyrics();
               if (worldLyrics4 != null) {
                  worldLyrics4.close();
               }

               if (effectDrawBuffers != null) {
                  effectDrawBuffers.close2();
               }

               runEffect("Refraction cleanup", RefractionPostEffect::reportStats);
               runEffect("Scene resource cleanup", SceneRenderResources::reportStats);
            }
         }
      }
   }

   public static void renderHud(DrawContext context) {
      if (isEnabled()) {
         Pets pets4 = Pets.getY();
         if (pets4 != null) {
            runEffect("Pets", () -> pets4.drawBubbles(context));
         }
      }
   }

   private static boolean hasActiveEffects(double d) {
      LineGlyphs lineGlyphs = LineGlyphs.getLineGlyphs();
      PearlParticles pearlParticles = PearlParticles.getPearlParticles();
      CrystalChams crystalChams3 = CrystalChams.getCrystalChams();
      Pets pets5 = Pets.getY();
      CryptoPets cryptoPets4 = CryptoPets.getCryptoPets();
      return !STRING_SET.contains("Pets") && pets5 != null && pets5.isGlowing()
         || !STRING_SET.contains("CryptoPets") && cryptoPets4 != null && cryptoPets4.hasCoins()
         || !STRING_SET.contains("CrystalChams") && crystalChams3 != null && crystalChams3.isModelVisible()
         || !STRING_SET.contains("LineGlyphs") && lineGlyphs != null && lineGlyphs.tick(d)
         || !STRING_SET.contains("PearlParticles") && pearlParticles != null && pearlParticles.tick(d);
   }

   private static void renderEffects(WorldRenderContext worldRenderContext4, EffectGeometryRenderer effectGeometryRenderer4, float f2, boolean flag4) {
      EffectDrawBuffers effectDrawBuffers2 = effectDrawBuffers;
      RenderPerformanceStats.renderAll(effectGeometryRenderer4, flag4);

      for (PlacementPreview placementPreview2 : x) {
         renderGroup(placementPreview2.label(), effectGeometryRenderer4, () -> placementPreview2.render(effectGeometryRenderer4, flag4, worldRenderContext4.worldState()));
      }

      SnowGround snowGround3 = SnowGround.getSnowGround();
      if (!flag4 && snowGround3 != null) {
         renderGroup("SnowGround", effectGeometryRenderer4, () -> snowGround3.render(effectGeometryRenderer4));
      }

      CrystalChams crystalChams4 = CrystalChams.getCrystalChams();
      if (crystalChams4 != null) {
         renderGroup("CrystalChams", effectGeometryRenderer4, () -> crystalChams4.renderCrystals(effectGeometryRenderer4, flag4));
      }

      Pets pets6 = Pets.getY();
      if (pets6 != null) {
         renderGroup("Pets", effectGeometryRenderer4, () -> pets6.render(effectGeometryRenderer4, flag4));
      }

      CryptoPets cryptoPets5 = CryptoPets.getCryptoPets();
      if (cryptoPets5 != null) {
         renderGroup("CryptoPets", effectGeometryRenderer4, () -> cryptoPets5.render(effectGeometryRenderer4, flag4));
      }

      renderGroup("EmoteProps", effectGeometryRenderer4, () -> EmotePropRenderer.render(effectGeometryRenderer4, flag4));
      renderGroup("Particles", effectGeometryRenderer4, () -> PARTICLE_EMITTER_ENGINE.render(effectGeometryRenderer4, worldRenderContext4.worldState().cameraRenderState.pos, f2, flag4));
      renderGroup("Trails", effectGeometryRenderer4, () -> RIBBON_TRAIL_ENGINE.render(effectGeometryRenderer4, f2, flag4));
      renderGroup("Body Trails", effectGeometryRenderer4, () -> BODY_TRAIL_ENGINE.render(effectGeometryRenderer4, flag4));
      if (!flag3) {
         renderGroup("Comets", effectGeometryRenderer4, () -> SelfCometsRenderer.render(effectGeometryRenderer4, flag4));
      }

      AmbientParticles ambientParticles4 = AmbientParticles.getAmbientParticles();
      if (ambientParticles4 != null && ambientParticles4.isOperational()) {
         renderGroup("Ambient Particles", effectGeometryRenderer4, () -> ambientParticles4.getAmbientEmitter().render(effectGeometryRenderer4, worldRenderContext4.worldState().cameraRenderState.pos, f2, flag4));
      }

      JumpFX jumpFX5 = JumpFX.getJumpFX();
      if (jumpFX5 != null) {
         renderGroup("JumpFX", effectGeometryRenderer4, () -> jumpFX5.render(effectGeometryRenderer4, flag4));
      }

      KillFX killFX6 = KillFX.getX();
      if (killFX6 != null) {
         renderGroup("KillFX", effectGeometryRenderer4, () -> killFX6.render(effectGeometryRenderer4, worldRenderContext4.matrices(), effectDrawBuffers2, flag4));
      }

      BlockOverlay blockOverlay3 = BlockOverlay.getBlockOverlay();
      if (blockOverlay3 != null) {
         renderGroup("BlockOverlay", effectGeometryRenderer4, () -> blockOverlay3.render(effectGeometryRenderer4, flag4, worldRenderContext4.worldState()));
      }

      renderGroup("HitZone", effectGeometryRenderer4, () -> AttackRaycast.renderZone(effectGeometryRenderer4, flag4));
      TargetAura targetAura3 = TargetAura.getTargetAura();
      if (targetAura3 != null) {
         renderGroup("TargetAura", effectGeometryRenderer4, () -> targetAura3.render(effectGeometryRenderer4, f2, flag4));
      }

      renderGroup("GhostEcho", effectGeometryRenderer4, () -> GHOST_TRAIL.render(worldRenderContext4.matrices(), effectDrawBuffers2, flag4));
      LineGlyphs lineGlyphs2 = LineGlyphs.getLineGlyphs();
      if (lineGlyphs2 != null) {
         runEffect("LineGlyphs", () -> lineGlyphs2.render(worldRenderContext4.matrices(), effectDrawBuffers2, worldRenderContext4.worldState().cameraRenderState, RenderClock.getTime(), flag4));
      }

      PearlParticles pearlParticles2 = PearlParticles.getPearlParticles();
      if (pearlParticles2 != null) {
         runEffect("PearlParticles", () -> pearlParticles2.render(worldRenderContext4.matrices(), effectDrawBuffers2, worldRenderContext4.worldState().cameraRenderState, RenderClock.getTime(), flag4));
      }

      runEffect("Shared geometry", effectDrawBuffers2::flush);
   }
}
