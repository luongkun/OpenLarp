package com.larpclient.module;

import com.larpclient.BloomQuality;
import com.larpclient.ClientLog;
import com.larpclient.EffectDrawBuffers;
import com.larpclient.SahurPetPose;
import com.larpclient.SahurPetRenderer;
import com.larpclient.SahurPetRig;
import com.larpclient.ViewController;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Arm;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class PlayerModel extends Module {
   private static PlayerModel playerModel;
   private final NumberSetting scale = this.addSetting(new NumberSetting("Scale", "Visual character size", 1.0, 0.5, 2.0, 0.05));
   private final BooleanSetting showTiming = this.addSetting(new BooleanSetting("Show Timing", "Show CPU model submission timing", false));
   private Object lock;
   private Object lock2;
   private long x;
   private long longValue;
   private long longValue2;
   private boolean flag;
   private LivingEntityRenderState livingEntityRenderState;
   private int intValue = -1;
   private final Matrix4f matrix4f = new Matrix4f();
   private float floatValue;
   private boolean flag2;
   private SahurPetRig sahurPetRig;

   public PlayerModel() {
      super("Player Model", "Replace your rendered player with Tung Tung Tung Sahur", Category.VISUALS, -1);
      playerModel = this;
   }

   public static PlayerModel getPlayerModel() {
      return playerModel;
   }

   public List<Setting<?>> getScale() {
      return List.of(this.scale);
   }

   public List<Setting<?>> getShowTiming() {
      return List.of(this.showTiming);
   }

   public boolean isReady() {
      return this.isEnabled() ? this.isRuntimeActive() && this.intValue != BloomQuality.intValue && SahurPetRenderer.isLoaded() : false;
   }

   public boolean isReplaced(EntityRenderState entityRenderState) {
      return this.isEnabled() ? this.isReady() && this.livingEntityRenderState == entityRenderState : false;
   }

   public void setRenderState(LivingEntityRenderState livingEntityRenderState2) {
      if (this.isEnabled()) {
         this.livingEntityRenderState = livingEntityRenderState2;
      }
   }

   @Override
   public void onEnable() {
      this.reset();

      try {
         this.load();
      } catch (Exception e) {
         ClientLog.error("PlayerModel", "Mesh stage failed; retaining native body", e);
         this.setEnabled(false);
      }
   }

   private void load() {
      SahurPetRenderer.load();
      if (this.sahurPetRig == null || this.sahurPetRig.getMesh2() != SahurPetRenderer.getMesh()) {
         this.sahurPetRig = new SahurPetRig(SahurPetRenderer.getMesh());
      }

      ClientLog.debug("PlayerModel", "Sahur ready: walk rig, {} triangles, scale={}", this.sahurPetRig.getMesh().triangles(), this.scale.getValue());
   }

   @Override
   public void onDisable() {
      this.reset();
   }

   public void reset() {
      this.flag = false;
      this.livingEntityRenderState = null;
      this.lock = this.lock2 = null;
      this.longValue2 = this.longValue = 0L;
   }

   public void reload() {
      this.reset();
      this.intValue = BloomQuality.intValue;
   }

   public void tick(float f, Vec3d vec) {
      if (this.isEnabled()) {
         this.flag = false;
         if (this.isRuntimeActive() && this.isInGame() && this.intValue != BloomQuality.intValue) {
            if (!SahurPetRenderer.isLoaded() || this.sahurPetRig == null || this.sahurPetRig.getMesh2() != SahurPetRenderer.getMesh()) {
               this.load();
            }

            if (this.isReady() && this.isInGame()) {
               ClientPlayerEntity player2 = mc.player;
               if (this.lock != player2 || this.lock2 != mc.world) {
                  LivingEntityRenderState livingEntityRenderState3 = this.livingEntityRenderState;
                  this.reset();
                  this.livingEntityRenderState = livingEntityRenderState3;
                  this.lock = player2;
                  this.lock2 = mc.world;
               }

               if ((!mc.options.getPerspective().isFirstPerson() || ViewController.isFreecam()) && this.livingEntityRenderState != null) {
                  this.floatValue = this.scale.getValue().floatValue();
                  this.flag2 = player2.isInSneakingPose();
                  this.sahurPetRig.animate(this.livingEntityRenderState.limbSwingAnimationProgress, this.livingEntityRenderState.limbSwingAmplitude);
                  SahurPetPose.transform(
                     this.matrix4f,
                     SahurPetRenderer.getMesh(),
                     (float)(MathHelper.lerp((double)f, player2.lastRenderX, player2.getX()) - vec.x),
                     (float)(MathHelper.lerp((double)f, player2.lastRenderY, player2.getY()) - vec.y),
                     (float)(MathHelper.lerp((double)f, player2.lastRenderZ, player2.getZ()) - vec.z),
                     (float)Math.toRadians(Module3DUI.bodyYaw(player2, MathHelper.lerpAngleDegrees(f, player2.lastBodyYaw, player2.bodyYaw), f)),
                     this.floatValue,
                     this.flag2
                  );
                  this.flag = true;
               }
            }
         }
      }
   }

   public void render(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers) {
      if (this.isEnabled() && this.flag && this.isReady() && this.lock == mc.player && this.lock2 == mc.world) {
         long l = System.nanoTime();

         try {
            SahurPetRenderer.renderWith(matrices, effectDrawBuffers, this.matrix4f, this.sahurPetRig.getVertices(), this.sahurPetRig.getMesh().colors());
         } catch (RuntimeException e2) {
            ClientLog.error("PlayerModel", "Submission failed; restoring native body", e2);
            this.setEnabled(false);
         }

         if (this.showTiming.getValue()) {
            this.longValue = this.longValue + (System.nanoTime() - l);
            this.longValue2++;
            if (System.nanoTime() - this.x > 1000000000L) {
               mc.player
                  .sendMessage(
                     Text.literal(
                        String.format(Locale.ROOT, "%s: %.3f ms CPU/frame", "Tung Tung Tung Sahur", this.longValue / 1000000.0 / Math.max(1L, this.longValue2))
                     ),
                     true
                  );
               this.x = System.nanoTime();
               this.longValue = this.longValue2 = 0L;
            }
         }
      }
   }

   public boolean transformArm(EntityRenderState entityRenderState2, Arm arm, MatrixStack matrices2) {
      if (this.isEnabled()) {
         if (this.isReplaced(entityRenderState2) && this.flag) {
            int i = arm == Arm.RIGHT ? 1 : 0;
            SahurPetPose.applyPivot(
               matrices2,
               SahurPetRenderer.getMesh(),
               i != 0,
               this.sahurPetRig.project(i != 0, SahurPetPose.basePivot(i != 0)),
               this.floatValue,
               this.flag2,
               this.livingEntityRenderState.baseScale
            );
            return true;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
