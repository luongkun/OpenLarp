package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.dimension.DimensionType.Skybox;

public final class HalloweenWorldEffects {
   private final HalloweenCinders halloweenCinders = new HalloweenCinders();
   private final CinematicBurst cinematicBurst = new CinematicBurst();
   private Object lock;
   private Object x;
   private Vec3d vec3d;
   private int intValue = -1;
   private int intValue2;
   private int intValue3 = -1;
   private boolean flag;
   private boolean flag2;

   private boolean isVisible(MinecraftClient client2, boolean flag3) {
      if (client2.world != null && client2.player != null) {
         Vec3d vec = client2.gameRenderer.getCamera().getCameraPos();
         boolean flag4 = client2.options.getPerspective().isFirstPerson();
         if (this.lock != client2.world
            || this.x != client2.player
            || this.intValue != BloomQuality.intValue
            || this.vec3d != null && this.vec3d.squaredDistanceTo(vec) > 256.0) {
            this.reset();
            this.lock = client2.world;
            this.x = client2.player;
            this.intValue = BloomQuality.intValue;
            if (flag3) {
               WeaponTrailRenderer.reset();
            }

            ClientLog.debug("Halloween", "World effects initialized; reload and relocation clear transient geometry");
         }

         if (flag3 && flag4 != this.flag2) {
            WeaponTrailRenderer.reset();
         }

         this.flag2 = flag4;
         this.vec3d = vec;
         return true;
      } else {
         this.reset();
         return false;
      }
   }

   public void spawnAmbient(MinecraftClient client3, CinematicQuality cinematicQuality, boolean flag5, boolean flag6) {
      if (this.isVisible(client3, flag6)) {
         if (flag5 && client3.world.getDimension().skybox() == Skybox.OVERWORLD) {
            if (this.intValue2++ % 5 == 0) {
               BlockPos pos = BlockPos.ofFloored(this.vec3d);
               this.flag = client3.world.isChunkLoaded(pos) && client3.world.isSkyVisible(pos);
            }

            this.halloweenCinders.spawn(this.vec3d, cinematicQuality, this.flag);
         } else {
            this.halloweenCinders.reset();
         }

         if (flag6) {
            this.cinematicBurst.tick();
            int i = client3.player.getInventory().getSelectedSlot();
            if (i != this.intValue3 || !this.flag2 || !client3.player.isAlive()) {
               WeaponTrailRenderer.reset();
            }

            this.intValue3 = i;
            WeaponTrailRenderer.prune(RenderClock.tickSeconds(), 0.22);
         } else {
            this.cinematicBurst.clear();
         }
      }
   }

   public void onDamage(MinecraftClient client4, EntityDamageS2CPacket entityDamageS2CPacket, CinematicQuality cinematicQuality2) {
      if (this.isVisible(client4, true) && entityDamageS2CPacket.sourceCauseId() == client4.player.getId()) {
         Entity entity2 = client4.world.getEntityById(entityDamageS2CPacket.entityId());
         if (entity2 instanceof LivingEntity living
            && entity2 != client4.player
            && !entity2.isRemoved()
            && !(entity2.getEntityPos().squaredDistanceTo(client4.player.getEntityPos()) > 1600.0)) {
            Vec3d vec2 = living.getEntityPos().add(0.0, living.getHeight() * 0.6, 0.0);
            this.cinematicBurst.burst(vec2, vec2.subtract(client4.player.getEyePos()).normalize(), cinematicQuality2);
         }
      }
   }

   public void tick(float f, CameraRenderState cameraRenderState, boolean flag7, boolean flag8) {
      MinecraftClient client5 = MinecraftClient.getInstance();
      if (this.lock == client5.world && this.x == client5.player && this.intValue == BloomQuality.intValue) {
         float f2 = client5.isPaused() ? 1.0F : f;
         if (flag7) {
            this.halloweenCinders.tick(f2, cameraRenderState);
         }

         if (flag8) {
            this.cinematicBurst.prepare(f2, cameraRenderState);
         }
      } else {
         this.reset();
      }
   }

   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag9, boolean flag10, boolean flag11) {
      if (this.intValue == BloomQuality.intValue) {
         if (flag10) {
            this.halloweenCinders.render(effectGeometryRenderer, flag9);
         }

         if (flag11) {
            this.cinematicBurst.render(effectGeometryRenderer, flag9);
         }
      }
   }

   public boolean hasContent(boolean flag12, boolean flag13) {
      return flag12 && this.halloweenCinders.hasContent() || flag13 && this.cinematicBurst.hasContent();
   }

   public boolean hasParticles(boolean flag14, boolean flag15) {
      return flag14 && this.halloweenCinders.hasParticles() || flag15 && this.cinematicBurst.hasParticles();
   }

   public void clearCinders() {
      this.halloweenCinders.reset();
   }

   public void clearBurst() {
      this.cinematicBurst.clear();
   }

   public void reset() {
      this.halloweenCinders.reset();
      this.cinematicBurst.clear();
      this.lock = this.x = null;
      this.vec3d = null;
      this.intValue = -1;
      this.intValue2 = 0;
      this.intValue3 = -1;
      this.flag = false;
   }
}
