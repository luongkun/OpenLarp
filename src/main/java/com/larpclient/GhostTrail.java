package com.larpclient;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;

public final class GhostTrail {
   private final ArrayDeque<GhostTrail.Snapshot> snapshots = new ArrayDeque<>();
   private double doubleValue = -100.0;
   private Vec3d vec3d;
   private boolean flag;
   private List<GhostTrail.Ghost> ghosts = List.of();
   private boolean flag2;
   public double doubleValue2 = 1.2;
   public double doubleValue3 = 2.4;
   public double doubleValue4 = 0.45;
   public int intValue = 6;
   public int intValue2 = -8798209;
   public boolean flag3 = true;
   public String text = "Original";
   public String text2 = "Smooth";

   public boolean hasGhosts() {
      return this.flag2;
   }

   public void capture(Vec3d vec) {
      if (this.flag) {
         this.flag = false;
         this.sample();
      }

      ArrayList list = new ArrayList();
      this.flag2 = false;

      for (GhostTrail.Snapshot snapshot : this.snapshots) {
         EntityRenderState entityRenderState = snapshot.state;
         double d = entityRenderState.x - vec.x;
         double d2 = entityRenderState.y - vec.y;
         double d3 = entityRenderState.z - vec.z;
         if (!(d * d + d2 * d2 + d3 * d3 > 2304.0)) {
            double d4 = Math.clamp((RenderClock.getTime() - snapshot.born) / snapshot.lifetime, 0.0, 1.0);
            double d5 = this.doubleValue4 * (this.text2.equals("Linear") ? 1.0 - d4 : ParticleCurves.smoothstep(1.0 - d4));
            if (!(d5 <= 0.0)) {
               String text3 = this.text;

               CosmeticSubmissionHandler.Material material2 = switch (text3) {
                  case "Original" -> CosmeticSubmissionHandler.Material.ORIGINAL;
                  case "Silhouette" -> CosmeticSubmissionHandler.Material.SILHOUETTE;
                  case "Hologram" -> CosmeticSubmissionHandler.Material.HOLOGRAM;
                  default -> CosmeticSubmissionHandler.Material.TINT;
               };
               list.add(new GhostTrail.Ghost(entityRenderState, material2, this.text.equals("Theme Tint") ? GuiTheme.intValue : this.intValue2, d5, this.flag3));
               this.flag2 = this.flag2 | this.flag3;
            }
         }
      }

      this.ghosts = List.copyOf(list);
   }

   public void prune() {
      while (this.snapshots.size() > Math.clamp((long)this.intValue, 1, 12)) {
         this.snapshots.removeFirst();
      }

      this.snapshots.removeIf(arg -> RenderClock.tickSeconds() - arg.born >= arg.lifetime);
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.player == null || !client2.player.isAlive()) {
         this.clear();
      }
   }

   public void requestCapture() {
      this.flag = true;
   }

   private void sample() {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (client3.player != null && client3.player.isAlive()) {
         double d6 = RenderClock.tickSeconds();
         Vec3d vec2 = client3.player.getEntityPos();
         if (!(d6 - this.doubleValue < this.doubleValue2) && (this.vec3d == null || !(this.vec3d.squaredDistanceTo(vec2) < 0.04))) {
            if (this.vec3d == null) {
               this.vec3d = vec2;
               this.doubleValue = d6;
            } else if (this.vec3d.squaredDistanceTo(vec2) > 64.0) {
               this.clear();
               this.vec3d = vec2;
               this.doubleValue = d6;
            } else {
               EntityRenderState entityRenderState2 = CosmeticSubmissionHandler.renderStateOf(client3.player, 1.0F);
               entityRenderState2.displayName = null;
               if (entityRenderState2 instanceof PlayerEntityRenderState playerEntityRenderState) {
                  playerEntityRenderState.playerName = null;
               }

               entityRenderState2.shadowPieces.clear();
               entityRenderState2.outlineColor = 0;

               while (this.snapshots.size() >= Math.clamp((long)this.intValue, 1, 12)) {
                  this.snapshots.removeFirst();
               }

               this.snapshots.addLast(new GhostTrail.Snapshot(entityRenderState2, d6, this.doubleValue3));
               this.vec3d = vec2;
               this.doubleValue = d6;
            }
         }
      }
   }

   public boolean isEmpty() {
      return this.snapshots.isEmpty();
   }

   public void clear() {
      this.snapshots.clear();
      this.ghosts = List.of();
      this.flag2 = this.flag = false;
      this.vec3d = null;
      this.doubleValue = -100.0;
   }

   public void render(MatrixStack matrices, EffectDrawBuffers effectDrawBuffers, boolean flag4) {
      long l = DebugProfiler.startTimer();

      for (GhostTrail.Ghost ghost : this.ghosts) {
         if (!flag4 || ghost.bloom) {
            CosmeticSubmissionHandler.render(ghost.state, matrices, effectDrawBuffers, ghost.material, ghost.color, ghost.alpha * (flag4 ? 0.5 : 1.0), false);
         }
      }

      DebugProfiler.addSample("GhostEcho", l);
   }

   private record Ghost(EntityRenderState state, CosmeticSubmissionHandler.Material material, int color, double alpha, boolean bloom) {
   }

   private record Snapshot(EntityRenderState state, double born, double lifetime) {
   }
}
