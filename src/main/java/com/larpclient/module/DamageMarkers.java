package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.DamageNumberTracker;
import com.larpclient.LarpClient;
import com.larpclient.RenderCamera;
import com.larpclient.RenderClock;
import com.larpclient.WorldTextRenderer;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.Entity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.packet.s2c.play.EntityAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityDamageS2CPacket;
import net.minecraft.util.math.Vec3d;
import org.joml.Vector3f;

public final class DamageMarkers extends Module {
   private static DamageMarkers damageMarkers;
   private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Damage text size", 1.0, 0.5, 2.5, 0.1));
   private final NumberSetting lifeTime = this.addSetting(new NumberSetting("Life Time", "Marker lifetime in milliseconds", 1000.0, 300.0, 2500.0, 100.0));
   private final BooleanSetting selfDamage = this.addSetting(new BooleanSetting("Self Damage", "Show your own health loss", true));
   private final BooleanSetting friendHits = this.addSetting(new BooleanSetting("Friend Hits", "Show damage attributed to friends", true));
   private final ModeSetting color = this.addSetting(new ModeSetting("Color", "Color by damage or a chosen tint", "Damage", "Damage", "Custom"));
   private final ColorSetting customColor = this.addSetting(new ColorSetting("Custom Color", "Chosen damage marker tint", -48060));
   private final DamageNumberTracker x = new DamageNumberTracker(21463920019784013L);
   private final HashMap<LivingEntity, Double> doubleByLivingEntity = new HashMap<>();
   private WorldTextRenderer worldTextRenderer;
   private Object lock;
   private Object lock2;
   private Vec3d vec3d;

   public DamageMarkers() {
      super("Damage Markers", "Show dealt damage and your own health loss as floating numbers", Category.VISUALS, -1);
      damageMarkers = this;
      this.customColor.visibleWhen(() -> this.color.is("Custom"));
   }

   public static DamageMarkers getDamageMarkers() {
      return damageMarkers;
   }

   public List<Setting<?>> getSelfDamage() {
      return List.of(this.selfDamage, this.friendHits);
   }

   public List<Setting<?>> displaySettings() {
      return List.of(this.size, this.lifeTime, this.color, this.customColor);
   }

   @Override
   public void onEnable() {
      this.reset();
      ClientLog.info("DamageMarkers", "Enabled; observed health loss, 8-block trigger range, 256 marker budget");
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   public void reset() {
      this.x.clear();
      this.doubleByLivingEntity.clear();
      this.lock = this.lock2 = null;
      this.vec3d = null;
      if (this.worldTextRenderer != null) {
         this.worldTextRenderer.close();
         this.worldTextRenderer = null;
      }
   }

   private boolean isExcluded(Entity entity2) {
      LarpClient larpClient = LarpClient.getInstance();
      if (entity2 instanceof PlayerEntity && larpClient != null) {
         MCFriend mCFriend = larpClient.getModuleManager().get(MCFriend.class);
         return mCFriend != null && mCFriend.contains(entity2.getName().getString());
      } else {
         return false;
      }
   }

   private boolean isReady() {
      if (this.isRuntimeActive() && this.isInGame()) {
         if (this.lock != getMc().world || this.lock2 != this.getPlayer()) {
            this.reset();
            this.lock = getMc().world;
            this.lock2 = this.getPlayer();
         }

         return true;
      } else {
         return false;
      }
   }

   public void onHit(Entity entity3) {
      if (this.isEnabled() && this.isReady() && entity3 instanceof LivingEntity living && entity3 != this.getPlayer()) {
         this.x.recordHealth(entity3.getId(), entity3, living.getHealth(), RenderClock.tickSeconds());
      }
   }

   public void onEntityDamage(EntityDamageS2CPacket entityDamageS2CPacket) {
      if (this.isEnabled() && this.isReady()) {
         Entity entity4 = getMc().world.getEntityById(entityDamageS2CPacket.entityId());
         if (entity4 instanceof LivingEntity living2 && (entity4 != this.getPlayer() || this.selfDamage.getValue())) {
            Entity entity5 = entityDamageS2CPacket.createDamageSource(getMc().world).getAttacker();
            if (entity4 == this.getPlayer() || entity5 == this.getPlayer() || this.friendHits.getValue() && this.isExcluded(entity5)) {
               this.x.recordHealth(entity4.getId(), entity4, living2.getHealth(), RenderClock.tickSeconds());
            }
         }
      }
   }

   public void onEntityAnimation(EntityAnimationS2CPacket entityAnimationS2CPacket) {
      if (this.isEnabled()
         && this.isReady()
         && this.friendHits.getValue()
         && (entityAnimationS2CPacket.getAnimationId() == 0 || entityAnimationS2CPacket.getAnimationId() == 3)
         && getMc().world.getEntityById(entityAnimationS2CPacket.getEntityId()) instanceof LivingEntity living3
         && this.isExcluded(living3)
         && (this.doubleByLivingEntity.size() < 128 || this.doubleByLivingEntity.containsKey(living3))) {
         this.doubleByLivingEntity.put(living3, RenderClock.tickSeconds() + 2.5);
      }
   }

   @Override
   public void onTick() {
      if (!this.isReady()) {
         this.reset();
      } else {
         Vec3d vec = this.getPlayer().getEntityPos();
         double d2;
         if (this.vec3d != null && ((d2 = vec.squaredDistanceTo(this.vec3d) - 256.0) == 0.0 ? 0 : (d2 < 0.0 ? -1 : 1)) > 0) {
            this.reset();
            this.lock = getMc().world;
            this.lock2 = this.getPlayer();
         }

         this.vec3d = vec;
         double d = RenderClock.tickSeconds();
         this.doubleByLivingEntity.entrySet().removeIf(arg2 -> d > arg2.getValue() || arg2.getKey().isRemoved());
         this.x.prune(d, arg -> ((Entity)arg).isRemoved());

         for (Entity entity6 : getMc().world.getEntities()) {
            if (entity6 instanceof LivingEntity living4 && !entity6.isRemoved() && !(entity6.squaredDistanceTo(this.getPlayer()) > 64.0)) {
               Object obj = living4.getAttacker();
               if (obj == null) {
                  obj = living4.getAttackingPlayer();
               }

               int i = entity6 == this.getPlayer() ? (this.selfDamage.getValue() ? 1 : 0) : (obj == this.getPlayer() ? 1 : 0);
               if (entity6 != this.getPlayer() && this.friendHits.getValue()) {
                  i |= this.isExcluded((Entity)obj) ? 1 : 0;
                  if (i == 0) {
                     for (LivingEntity living5 : this.doubleByLivingEntity.keySet()) {
                        if (entity6.squaredDistanceTo(living5) <= 16.0) {
                           i = 1;
                           break;
                        }
                     }
                  }
               }

               if (entity6 == this.getPlayer() && !this.selfDamage.getValue()) {
                  this.x.clearCooldown(entity6.getId());
               }

               Vec3d vec2 = entity6.getEntityPos();
               this.x
                  .recordDamage(
                     entity6.getId(), entity6, living4.getHealth(), vec2.x, vec2.y, vec2.z, living4.getHeight(), i != 0, d, this.lifeTime.getValue() / 1000.0
                  );
            }
         }
      }
   }

   public void prepare(CameraRenderState cameraRenderState) {
      if (this.isEnabled() && this.isReady()) {
         if (this.worldTextRenderer == null) {
            this.worldTextRenderer = new WorldTextRenderer();
         }

         ArrayList list = new ArrayList();
         double d3 = RenderClock.getTime();
         Vector3f vec3 = new Vector3f(0.0F, 0.0F, -1.0F).rotate(cameraRenderState.orientation);
         double d4 = Math.max(0.01, (double)Math.abs(RenderCamera.getProjection().m11()));
         double d5 = Math.max(1, getMc().getWindow().getScaledHeight());

         for (DamageNumberTracker.Marker marker2 : this.x.activeMarkers(d3)) {
            double d6 = marker2.x() - cameraRenderState.pos.x;
            double d7 = marker2.y() - cameraRenderState.pos.y;
            double d8 = marker2.z() - cameraRenderState.pos.z;
            double d9 = d6 * vec3.x + d7 * vec3.y + d8 * vec3.z;
            if (!(d9 <= 0.05)) {
               int i2 = this.color.is("Custom") ? this.customColor.getValue() : DamageNumberTracker.damageColor(marker2.damage());
               double d10 = 0.5 * d9 / (d5 * d4 * 0.01890625);
               list.add(
                  new WorldTextRenderer.Snapshot(
                     marker2.text(), marker2.x(), marker2.y(), marker2.z(), d10 * this.size.getValue() * marker2.scale(), ColorMath.withAlpha(i2, marker2.opacity())
                  )
               );
            }
         }

         this.worldTextRenderer.renderLabels(list, cameraRenderState);
      }
   }

   public void render(MatrixStack matrices, CameraRenderState cameraRenderState2) {
      if (this.isEnabled() && this.isRuntimeActive() && this.worldTextRenderer != null && this.lock == getMc().world) {
         this.worldTextRenderer.renderDefault(matrices, cameraRenderState2, true);
      }
   }

   public void close() {
      if (this.worldTextRenderer != null) {
         this.worldTextRenderer.close2();
      }
   }
}
