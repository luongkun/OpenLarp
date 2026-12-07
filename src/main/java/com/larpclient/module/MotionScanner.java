package com.larpclient.module;

import com.larpclient.CandidateGroup;
import com.larpclient.ClientLog;
import com.larpclient.NotificationHud;
import java.util.List;
import java.util.Set;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientChunkEvents.Unload;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.packet.s2c.play.LightData;
import net.minecraft.sound.SoundEvents;
import net.minecraft.text.Text;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;
import org.joml.Vector3f;

public final class MotionScanner extends Module {
   private final NumberSetting opacity = this.addSetting(new NumberSetting("Opacity", "Opacity of detected chunk volumes", 140.0, 10.0, 255.0, 1.0));
   private final NumberSetting sensitivity = this.addSetting(
      new NumberSetting("Sensitivity", "Minimum nearby anomalous chunks required for a discovery", 1.0, 1.0, 5.0, 1.0)
   );
   private final BooleanSetting hudNotification = this.addSetting(new BooleanSetting("HUD Notification", "Show a local discovery notification", true));
   private final BooleanSetting soundNotification = this.addSetting(
      new BooleanSetting("Sound Notification", "Play the source note-block chime on a discovery", true)
   );
   private final BooleanSetting chatNotifications = this.addSetting(new BooleanSetting("Chat Notifications", "Write discoveries to local chat", true));
   private final BooleanSetting showCoords = this.addSetting(new BooleanSetting("Show Coords", "Include representative chunk-center coordinates in chat", true));
   private final BooleanSetting showTracers = this.addSetting(new BooleanSetting("Show Tracers", "Draw camera-to-discovery lines", false));
   private final NumberSetting x = this.addSetting(new NumberSetting("Tracers Alpha", "Opacity of camera-to-discovery lines", 70.0, 0.0, 255.0, 1.0));
   private final ColorSetting highlightColor = this.addSetting(
      new ColorSetting("Highlight Color", "Detected chunk and tracer color; source blue by default", -14122241)
   );
   private final CandidateGroup candidateGroup = new CandidateGroup();
   private Set<Long> longSet = Set.of();
   private ClientWorld clientWorld;
   private boolean flag;
   private static MotionScanner motionScanner;

   public MotionScanner() {
      super("Motion Scanner", "Detect unusual received skylight patterns below sea level", Category.RENDER, -1);
      motionScanner = this;
      this.x.visibleWhen(this.showTracers::getValue);
      this.showCoords.visibleWhen(this.chatNotifications::getValue);
      this.sensitivity.onChanged(arg -> this.flag = true);
      ClientChunkEvents.CHUNK_UNLOAD.register((Unload)(arg, arg2) -> {
         if (arg == this.clientWorld) {
            this.candidateGroup.remove(arg2.getPos().toLong());
            this.flag = true;
            this.longSet = this.candidateGroup.copyOf();
         }
      });
      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)arg -> this.render());
   }

   public List<Setting<?>> getSensitivity() {
      return List.of(this.sensitivity);
   }

   public List<Setting<?>> scanSettings() {
      return List.of(this.hudNotification, this.soundNotification, this.chatNotifications, this.showCoords);
   }

   public List<Setting<?>> renderSettings() {
      return List.of(this.opacity, this.highlightColor, this.showTracers, this.x);
   }

   private void reset(ClientWorld world2) {
      this.candidateGroup.clear();
      this.longSet = Set.of();
      this.flag = false;
      this.clientWorld = world2;
      NotificationHud.getInstance().dismiss(this.getName());
   }

   @Override
   public void onEnable() {
      this.reset(getMc().world);
      ClientLog.info("BaseFinding", "Motion Scanner active: explicit zeroed sky-light sections below Y 62, cluster threshold {}", this.sensitivity.getValue());
   }

   @Override
   public void onDisable() {
      ClientLog.debug("BaseFinding", "Motion Scanner cleanup: {} tracked chunks", this.candidateGroup.size());
      this.reset(null);
   }

   public static void onLightUpdate(ClientWorld world3, int i, int i2, LightData lightData) {
      if (motionScanner != null && motionScanner.isEnabled()) {
         MotionScanner motionScanner2 = motionScanner;
         if (motionScanner2 != null && motionScanner2.isRuntimeActive() && world3 != null && lightData != null) {
            MinecraftClient client2 = getMc();
            if (client2.isOnThread() && client2.world == world3 && client2.player != null && !(client2.player.getY() < 0.0)) {
               if (motionScanner2.clientWorld != world3) {
                  motionScanner2.reset(world3);
               }

               if (world3.getChunkManager().getWorldChunk(i, i2) != null) {
                  try {
                     List list = lightData.getSkyNibbles().stream().map(CandidateGroup::classify).toList();
                     boolean flag2 = motionScanner2.candidateGroup
                        .recordSection(i, i2, world3.countVerticalSections(), world3.getBottomSectionCoord(), lightData.getInitedSky(), lightData.getUninitedSky(), list);
                     motionScanner2.flag |= flag2;
                  } catch (RuntimeException e) {
                     ClientLog.errorOnce("BaseFinding", "Motion Scanner packet classification failed; later light updates can recover", e);
                  }
               }
            }
         }
      }
   }

   @Override
   public void onTick() {
      if (this.isInGame()) {
         if (this.clientWorld != mc.world) {
            this.reset(mc.world);
         }

         if (this.candidateGroup.retain(arg3 -> {
            ChunkPos chunkPos2 = new ChunkPos(arg3);
            return this.clientWorld.getChunkManager().getWorldChunk(chunkPos2.x, chunkPos2.z) != null;
         })) {
            this.longSet = this.candidateGroup.copyOf();
         }

         double d;
         if (((d = mc.player.getY() - 0.0) == 0.0 ? 0 : (d < 0.0 ? -1 : 1)) >= 0 && this.flag) {
            ChunkPos chunkPos = mc.player.getChunkPos();

            for (long l : this.candidateGroup.pickCandidates(this.sensitivity.getValue().intValue(), chunkPos.x, chunkPos.z)) {
               this.announce(l);
            }

            this.longSet = this.candidateGroup.copyOf();
            this.flag = false;
         }
      }
   }

   private void announce(long l2) {
      ChunkPos chunkPos3 = new ChunkPos(l2);
      int i3 = chunkPos3.getStartX() + 8;
      int i4 = chunkPos3.getStartZ() + 8;
      ClientLog.debug("BaseFinding", "Motion Scanner discovery: chunk [{}, {}], center {}, {}", chunkPos3.x, chunkPos3.z, i3, i4);
      if (this.soundNotification.getValue()) {
         mc.player.playSound(SoundEvents.BLOCK_NOTE_BLOCK_CHIME.value(), 1.2F, 1.2F);
      }

      if (this.chatNotifications.getValue()) {
         mc.getMessageHandler()
            .onGameMessage(Text.literal("(Motion Scanner) Base detected" + (this.showCoords.getValue() ? ": " + i3 + ", " + i4 : "")), false);
      }

      if (this.hudNotification.getValue()) {
         NotificationHud.getInstance().show(this.getName(), "Base detected", NotificationHud.Severity.INFO);
      }
   }

   private void render() {
      if (this.isRuntimeActive() && this.isInGame() && this.clientWorld == mc.world) {
         ChunkPos chunkPos4 = mc.player.getChunkPos();
         int i5 = this.highlightColor.getValue() & 16777215 | this.opacity.getValue().intValue() << 24;
         Camera camera2 = mc.gameRenderer.getCamera();
         Vector3f vec = new Vector3f(0.0F, 0.0F, -1.0F).rotate(camera2.getRotation());
         Vec3d vec2 = camera2.getCameraPos().add(vec.x * 0.1, vec.y * 0.1, vec.z * 0.1);

         try {
            for (long l3 : this.longSet) {
               ChunkPos chunkPos5 = new ChunkPos(l3);
               if (Math.abs((long)chunkPos5.x - chunkPos4.x) <= 17L
                  && Math.abs((long)chunkPos5.z - chunkPos4.z) <= 17L
                  && this.clientWorld.getChunkManager().getWorldChunk(chunkPos5.x, chunkPos5.z) != null) {
                  Box box2 = new Box(chunkPos5.getStartX(), -64.0, chunkPos5.getStartZ(), chunkPos5.getStartX() + 16, 320.0, chunkPos5.getStartZ() + 16);
                  GizmoDrawing.box(box2, DrawStyle.filled(i5)).ignoreOcclusion();
                  if (this.showTracers.getValue() && this.x.getValue() > 0.0) {
                     GizmoDrawing.line(vec2, box2.getCenter(), i5 & 16777215 | this.x.getValue().intValue() << 24, 1.0F).ignoreOcclusion();
                  }
               }
            }
         } catch (RuntimeException e2) {
            ClientLog.errorOnce("BaseFinding", "Motion Scanner render failed; evidence retained", e2);
         }
      }
   }

   @Override
   public String getStatus() {
      return this.longSet.size() + " discoveries";
   }
}
