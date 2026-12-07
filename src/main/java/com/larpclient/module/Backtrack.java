package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.ColorMath;
import com.larpclient.CosmeticSubmissionHandler;
import com.larpclient.DebugProfiler;
import com.larpclient.EffectGeometryRenderer;
import com.larpclient.HoldHistory;
import com.larpclient.LarpClient;
import com.larpclient.ParticleCurves;
import com.larpclient.ParticleEmitterEngine;
import com.larpclient.ParticleStyle;
import com.larpclient.RenderClock;
import com.larpclient.RibbonCapacity;
import com.larpclient.SharedRenderEffects;
import com.larpclient.WorldEffect;
import io.netty.channel.ChannelFutureListener;
import java.util.ArrayDeque;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents;
import net.fabricmc.fabric.api.client.rendering.v1.world.WorldRenderEvents.DebugRender;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.render.DrawStyle;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.EntityPosition;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.TrackedPosition;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.NetworkThreadUtils;
import net.minecraft.network.listener.PacketListener;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.s2c.common.CommonPingS2CPacket;
import net.minecraft.network.packet.s2c.common.CustomPayloadS2CPacket;
import net.minecraft.network.packet.s2c.common.DisconnectS2CPacket;
import net.minecraft.network.packet.s2c.common.KeepAliveS2CPacket;
import net.minecraft.network.packet.s2c.play.BundleS2CPacket;
import net.minecraft.network.packet.s2c.play.ChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ChunkSentS2CPacket;
import net.minecraft.network.packet.s2c.play.DebugSampleS2CPacket;
import net.minecraft.network.packet.s2c.play.EndCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.EnterCombatS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitiesDestroyS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityPositionSyncS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityS2CPacket;
import net.minecraft.network.packet.s2c.play.EntitySetHeadYawS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityTrackerUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.EntityVelocityUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.ExplosionS2CPacket;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.HealthUpdateS2CPacket;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ParticleS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.PlayerPositionLookS2CPacket;
import net.minecraft.network.packet.s2c.play.ProfilelessChatMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.StartChunkSendS2CPacket;
import net.minecraft.network.packet.s2c.query.PingResultS2CPacket;
import net.minecraft.sound.SoundEvents;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;
import net.minecraft.world.debug.gizmo.GizmoDrawing;

public final class Backtrack extends Module implements WorldEffect {
   private static Backtrack backtrack;
   private static final int y = 65536;
   private static final long z = System.nanoTime();
   private final ModeSetting version = this.addSetting(new ModeSetting("Version", "Packet delay algorithm", "New", "Old", "New"));
   private final NumberSetting rangeMin = this.addSetting(new NumberSetting("Range Min", "Lower bound of the box distance to the target", 1.0, 0.0, 10.0, 0.1));
   private final NumberSetting rangeMax = this.addSetting(new NumberSetting("Range Max", "Upper bound of the box distance to the target", 3.0, 0.0, 10.0, 0.1));
   private final NumberSetting delayMin = this.addSetting(new NumberSetting("Delay Min", "Shortest hold window in milliseconds", 280.0, 0.0, 2000.0, 1.0));
   private final NumberSetting delayMax = this.addSetting(new NumberSetting("Delay Max", "Longest hold window in milliseconds", 480.0, 0.0, 2000.0, 1.0));
   private final NumberSetting nextBacktrackDelayMin = this.addSetting(
      new NumberSetting("Next Backtrack Delay Min", "Shortest wait before the next window in milliseconds", 0.0, 0.0, 2000.0, 1.0)
   );
   private final NumberSetting nextBacktrackDelayMax = this.addSetting(
      new NumberSetting("Next Backtrack Delay Max", "Longest wait before the next window in milliseconds", 10.0, 0.0, 2000.0, 1.0)
   );
   private final NumberSetting trackingBuffer = this.addSetting(
      new NumberSetting("Tracking Buffer", "Keep windows available after the target leaves range, in milliseconds", 500.0, 0.0, 2000.0, 1.0)
   );
   private final NumberSetting chance = this.addSetting(new NumberSetting("Chance", "Chance that an attack allows windows, in percent", 50.0, 0.0, 100.0, 1.0));
   private final BooleanSetting pauseOnHurtTime = this.addSetting(new BooleanSetting("Pause On Hurt Time", "Skip windows while the target is hurt", false));
   private final NumberSetting hurtTime = this.addSetting(new NumberSetting("Hurt Time", "Target hurt time that pauses windows", 3.0, 0.0, 10.0, 1.0));
   private final ModeSetting targetMode = this.addSetting(
      new ModeSetting("Target Mode", "Use the attacked entity or the nearest one in range", "Attack", "Attack", "Range")
   );
   private final NumberSetting timeSinceLastAttack = this.addSetting(
      new NumberSetting("Time Since Last Attack", "How long an attack keeps windows available, in milliseconds", 1000.0, 0.0, 5000.0, 1.0)
   );
   private final BooleanSetting releaseOutOfReach = this.addSetting(
      new BooleanSetting("Release Out Of Reach", "Release held packets as soon as the target's server position is too far to hit", true)
   );
   private final NumberSetting releaseDistance = this.addSetting(
      new NumberSetting(
         "Release Distance", "Server position distance from your eyes that releases held packets. Vanilla ignores hits past 6", 6.0, 1.0, 10.0, 0.1
      )
   );
   private final ModeSetting esp = this.addSetting(new ModeSetting("ESP", "Draw the target's server position", "Box", "Box", "Wireframe", "Fill", "None"));
   private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Server position box color", -1));
   private final ColorSetting gradient = this.addSetting(new ColorSetting("Gradient", "Second ESP color, blended toward the top", -6862849));
   private final BooleanSetting ghostModel = this.addSetting(new BooleanSetting("Ghost Model", "Draw a hologram of the target at its server position", true));
   private final BooleanSetting tether = this.addSetting(new BooleanSetting("Tether", "Link the displayed target to its server position", true));
   private final BooleanSetting bloom = this.addSetting(new BooleanSetting("Bloom", "Glow pass for the ESP", true));
   private final BooleanSetting throughWalls = this.addSetting(new BooleanSetting("Through Walls", "Keep a faint outline visible behind blocks", true));
   private final NumberSetting newRangeMin = this.addSetting(
      new NumberSetting("New Range Min", "Lower bound of the distance to the target player", 0.0, 0.0, 10.0, 0.01)
   );
   private final NumberSetting newRangeMax = this.addSetting(
      new NumberSetting("New Range Max", "Upper bound of the distance to the target player", 10.0, 0.0, 10.0, 0.01)
   );
   private final NumberSetting newDelay = this.addSetting(
      new NumberSetting("New Delay", "How long each held update waits, in milliseconds", 15000.0, 0.0, 15000.0, 1.0)
   );
   private final BooleanSetting onlyAttack = this.addSetting(new BooleanSetting("Only Attack", "Release held updates when the target moves closer", true));
   private Entity entity;
   private String text = "Old";
   private final HoldHistory holdHistory = new HoldHistory(65536);
   private final ArrayDeque<Runnable> runnables = new ArrayDeque<>();
   private final TrackedPosition x = new TrackedPosition();
   private boolean flag;
   private boolean flag2;
   private long longValue;
   private long longValue2;
   private long longValue3;
   private int intValue;
   private final ArrayDeque<Runnable> runnables2 = new ArrayDeque<>();
   private final ArrayDeque<Long> longs = new ArrayDeque<>();
   private TrackedPosition trackedPosition;
   private boolean flag3;
   private ClientPlayNetworkHandler clientPlayNetworkHandler;
   private ClientWorld clientWorld;
   private volatile int intValue2;
   private static final double DOUBLE_VALUE = 0.55;
   private static final int[][] INTS = new int[][]{{0, 1}, {2, 3}, {4, 5}, {6, 7}, {0, 2}, {1, 3}, {4, 6}, {5, 7}, {0, 4}, {1, 5}, {2, 6}, {3, 7}};
   private final RibbonCapacity.State2 state2 = new RibbonCapacity.State2(25);
   private boolean flag4;
   private boolean flag5;
   private Object lock;
   private int intValue3 = -1;
   private int intValue4;
   private int intValue5;
   private Vec3d vec3d;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private double doubleValue5;
   private double doubleValue6 = -1.0;
   private EntityRenderState entityRenderState;
   private Vec3d vec3d2;
   private double doubleValue7;
   private double doubleValue8;
   private double doubleValue9 = -10.0;

   public Backtrack() {
      super("Backtrack", "Backtracks player position to a hittable state", Category.COMBAT, -1);
      backtrack = this;
      this.rangeMin.linkRange(this.rangeMax).displayName("Range");
      this.delayMin.linkRange(this.delayMax).displayName("Delay");
      this.nextBacktrackDelayMin.linkRange(this.nextBacktrackDelayMax).displayName("Next Backtrack Delay");
      this.newRangeMin.linkRange(this.newRangeMax).displayName("New Range");
      this.trackingBuffer.withSuffix("ms");
      this.chance.withSuffix("%");
      this.hurtTime.withSuffix("");
      this.timeSinceLastAttack.withSuffix("ms").displayName("Last Attack Time To Work");
      this.newDelay.withSuffix("ms");

      for (Setting setting : new Setting[]{
         this.rangeMin,
         this.rangeMax,
         this.delayMin,
         this.delayMax,
         this.nextBacktrackDelayMin,
         this.nextBacktrackDelayMax,
         this.trackingBuffer,
         this.chance,
         this.pauseOnHurtTime,
         this.targetMode,
         this.timeSinceLastAttack
      }) {
         setting.visibleWhen(() -> this.version.is("Old"));
      }

      this.hurtTime.visibleWhen(() -> this.version.is("Old") && this.pauseOnHurtTime.getValue());
      this.releaseDistance.visibleWhen(this.releaseOutOfReach::getValue);

      for (Setting setting2 : new Setting[]{this.color, this.gradient, this.ghostModel, this.tether, this.bloom, this.throughWalls}) {
         setting2.visibleWhen(() -> !this.esp.is("None"));
      }

      for (Setting setting3 : new Setting[]{this.newRangeMin, this.newRangeMax, this.newDelay, this.onlyAttack}) {
         setting3.visibleWhen(() -> this.version.is("New"));
      }

      WorldRenderEvents.BEFORE_DEBUG_RENDER.register((DebugRender)arg -> this.renderAll());
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      if (!this.isRuntimeActive()) {
         return "Inactive";
      } else if (this.entity == null) {
         return "Waiting for target";
      } else {
         int i = this.holdHistory.size() + this.runnables2.size();
         return "Tracking " + this.entity.getName().getString() + (i > 0 ? " · " + i + " held" : "");
      }
   }

   @Override
   public void onEnable() {
      this.text = this.version.getValue();
      this.intValue = ThreadLocalRandom.current().nextInt(0, 101);
      this.release(false, false, false, null);
      this.discard(false, false, null);
      this.clear();
      this.tickOldMode();
   }

   @Override
   public void onDisable() {
      this.intValue2 = 0;
      this.release(true, false, true, "Stopped");
      this.discard(true, false, "Stopped");
      this.clear();
   }

   private void tickOldMode() {
      this.intValue2 = !this.isRuntimeActive()
         ? 0
         : (this.version.is("Old") ? (this.entity == null && this.holdHistory.size() <= 0 ? 0 : 1) : (!this.runnables2.isEmpty() ? 2 : 0));
   }

   public static void forceMainThread(Packet<?> packet2, PacketListener packetListener) {
      if (backtrack != null && backtrack.isEnabled()) {
         Backtrack backtrack2 = backtrack;
         if (backtrack2 != null && backtrack2.intValue2 != 0 && packetListener instanceof ClientPlayNetworkHandler clientPlayNetworkHandler2) {
            MinecraftClient client2 = getMc();
            if (client2 != null && !client2.isOnThread() && (backtrack2.intValue2 == 1 ? isHeldPacket(packet2) : packet2 instanceof DisconnectS2CPacket)) {
               NetworkThreadUtils.forceMainThread((Packet) packet2, clientPlayNetworkHandler2, client2.getPacketApplyBatcher());
            }
         }
      }
   }

   static boolean isHeldPacket(Packet<?> packet3) {
      return packet3 instanceof KeepAliveS2CPacket
         || packet3 instanceof DisconnectS2CPacket
         || packet3 instanceof CustomPayloadS2CPacket
         || packet3 instanceof StartChunkSendS2CPacket
         || packet3 instanceof ChunkSentS2CPacket
         || packet3 instanceof DebugSampleS2CPacket
         || packet3 instanceof EnterCombatS2CPacket
         || packet3 instanceof EndCombatS2CPacket
         || packet3 instanceof PingResultS2CPacket;
   }

   public static boolean isActiveStatic() {
      Backtrack backtrack3 = backtrack;
      return backtrack3 != null && backtrack3.holdHistory.size() > 0;
   }

   private static long elapsedMs() {
      return (System.nanoTime() - z) / 1000000L;
   }

   private void onVersionChange() {
      String text2 = this.version.getValue();
      if (!text2.equals(this.text)) {
         this.release(true, false, false, "Version changed");
         this.discard(true, false, "Version changed");
         this.text = text2;
      }
   }

   private boolean isConnected() {
      MinecraftClient client3 = getMc();
      return this.clientPlayNetworkHandler != null
         && client3.getNetworkHandler() == this.clientPlayNetworkHandler
         && client3.world == this.clientWorld
         && this.clientPlayNetworkHandler.getConnection().isOpen();
   }

   private void flushNetwork() {
      if (this.holdHistory.size() <= 0 && this.runnables.isEmpty() && this.runnables2.isEmpty()) {
         this.clientPlayNetworkHandler = mc.getNetworkHandler();
         this.clientWorld = mc.world;
      }
   }

   public static boolean isHolding() {
      Backtrack backtrack4 = backtrack;
      return backtrack4 != null && (backtrack4.holdHistory.isReleased() || backtrack4.flag3 || backtrack4.flag2);
   }

   public static boolean shouldHold(Packet<?> packet4, PacketListener packetListener2, Runnable task) {
      if (backtrack != null && backtrack.isEnabled()) {
         Backtrack backtrack5 = backtrack;
         MinecraftClient client4 = getMc();
         if (backtrack5 != null
            && !isHolding()
            && client4.isOnThread()
            && !(packet4 instanceof BundleS2CPacket)
            && packetListener2 instanceof ClientPlayNetworkHandler
            && packetListener2 == client4.getNetworkHandler()
            && backtrack5.isRuntimeActive()) {
            boolean flag6;
            try {
               backtrack5.onVersionChange();
               flag6 = backtrack5.version.is("New") ? backtrack5.interceptPacket(packet4, task) : backtrack5.intercept(packet4, task);
            } finally {
               backtrack5.tickOldMode();
            }

            return flag6;
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean interceptSend(ClientConnection clientConnection, Packet<?> packet5, ChannelFutureListener channelFutureListener, boolean flag7) {
      if (backtrack != null && backtrack.isEnabled()) {
         Backtrack backtrack6 = backtrack;
         MinecraftClient client5 = getMc();
         if (backtrack6 != null
            && !isHolding()
            && client5 != null
            && client5.isOnThread()
            && backtrack6.isRuntimeActive()
            && client5.player != null
            && client5.world != null
            && client5.getNetworkHandler() != null
            && !client5.isInSingleplayer()
            && clientConnection == client5.getNetworkHandler().getConnection()) {
            backtrack6.onVersionChange();
            if (!backtrack6.version.is("New") && packet5 instanceof CommonPongC2SPacket && backtrack6.holdHistory.size() != 0) {
               backtrack6.runnables.addLast(() -> clientConnection.send(packet5, channelFutureListener, flag7));
               return true;
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   public static boolean isHoldingStatic() {
      Backtrack backtrack7 = backtrack;
      return backtrack7 != null && backtrack7.flag2;
   }

   public static void onAttack(Entity entity2) {
      if (backtrack != null && backtrack.isEnabled()) {
         Backtrack backtrack8 = backtrack;
         if (backtrack8 != null && entity2 != null && backtrack8.isRuntimeActive() && backtrack8.isInGame()) {
            try {
               backtrack8.onVersionChange();
               if (backtrack8.version.is("New")) {
                  backtrack8.setTarget(entity2);
                  return;
               }

               backtrack8.longValue2 = elapsedMs();
               backtrack8.intValue = ThreadLocalRandom.current().nextInt(0, 101);
               if (backtrack8.targetMode.is("Attack")) {
                  backtrack8.retarget(entity2);
               }
            } finally {
               backtrack8.tickOldMode();
            }

            return;
         }
      }
   }

   @Override
   public void onTick() {
      try {
         this.tickNewMode();
      } finally {
         this.tickOldMode();
      }
   }

   private void tickNewMode() {
      this.onVersionChange();
      if (this.version.is("New")) {
         this.tickRange();
      } else if (mc.player != null && mc.world != null) {
         if (this.targetMode.is("Range")) {
            Entity entity3 = this.getEntity();
            if (entity3 == null) {
               this.release(true, false, true, "No target in range");
            } else {
               this.retarget(entity3);
            }
         }

         int i2 = this.holdHistory.size() > 0 ? 1 : 0;
         if (i2 == 0 || !this.isInReach(this.serverBox())) {
            if (this.isTargetValid()) {
               if (i2 != 0 && this.holdHistory.isElapsed(elapsedMs())) {
                  this.releasePackets("Window ended");
                  this.release(false, false, true, null);
               }
            } else if (i2 != 0) {
               this.releasePackets("Target no longer eligible");
               this.release(false, false, true, null);
            }
         }
      } else {
         this.release(false, true, false, "World unavailable");
      }
   }

   private boolean intercept(Packet<?> packet6, Runnable task2) {
      if (mc.player == null || mc.world == null || mc.getNetworkHandler() == null || mc.isInSingleplayer()) {
         return false;
      } else if (isSoundPacket(packet6)) {
         return false;
      } else if (this.isTargetRemoval(packet6)) {
         this.release(true, false, true, "Server boundary packet");
         return false;
      } else {
         boolean flag8 = this.isTargetValid();
         int i3 = this.holdHistory.size() > 0 ? 1 : 0;
         if (i3 == 0 && !flag8) {
            return false;
         } else {
            Entity entity4 = this.entity;
            if (i3 == 0 && !(packet6 instanceof CommonPingS2CPacket)) {
               this.trackedPos(packet6, entity4);
               return false;
            } else {
               if (entity4 != null) {
                  Vec3d vec = this.trackedPos(packet6, entity4);
                  if (vec != null && this.isInReach(entity4.getType().getDimensions().getBoxAt(vec))) {
                     return false;
                  }

                  if (vec != null && this.isDesynced(entity4, vec)) {
                     this.releasePackets("Target moved closer");
                     return false;
                  }
               }

               if (i3 == 0) {
                  if (entity4 != null && this.isWithinReach(this.serverBox())) {
                     return false;
                  }

                  this.flushNetwork();
                  long l = randomDelay(this.delayMin, this.delayMax);
                  if (this.holdHistory.isHolding()) {
                     this.holdHistory.reset();
                  }

                  this.holdHistory.begin(elapsedMs(), l);
                  ClientLog.debug("Backtrack", "Old window opened for {} ms", l);
               }

               if (this.holdHistory.addAction(task2)) {
                  return true;
               } else {
                  this.releasePackets("Packet capacity reached");
                  return false;
               }
            }
         }
      }
   }

   private static boolean isSoundPacket(Packet<?> packet7) {
      return packet7 instanceof ChatMessageS2CPacket
         || packet7 instanceof GameMessageS2CPacket
         || packet7 instanceof ProfilelessChatMessageS2CPacket
         || packet7 instanceof OverlayMessageS2CPacket
         || packet7 instanceof PlaySoundS2CPacket playSoundS2CPacket && playSoundS2CPacket.getSound().value() == SoundEvents.ENTITY_PLAYER_HURT;
   }

   private boolean isTargetRemoval(Packet<?> packet8) {
      return packet8 instanceof PlayerPositionLookS2CPacket
         || packet8 instanceof DisconnectS2CPacket
         || packet8 instanceof HealthUpdateS2CPacket healthUpdateS2CPacket && healthUpdateS2CPacket.getHealth() <= 0.0F
         || packet8 instanceof EntitiesDestroyS2CPacket entitiesDestroyS2CPacket && this.entity != null && entitiesDestroyS2CPacket.getEntityIds().contains(this.entity.getId());
   }

   private Vec3d trackedPos(Packet<?> packet9, Entity entity5) {
      return entity5 != null && mc.world != null ? applyDelta(this.x, packet9, mc.world, entity5) : null;
   }

   static Vec3d applyDelta(TrackedPosition trackedPosition2, Packet<?> packet10, ClientWorld world2, Entity entity6) {
      Vec3d vec2 = null;
      if (packet10 instanceof EntityS2CPacket entityS2CPacket && entityS2CPacket.isPositionChanged() && entityS2CPacket.getEntity(world2) == entity6) {
         vec2 = trackedPosition2.withDelta(entityS2CPacket.getDeltaX(), entityS2CPacket.getDeltaY(), entityS2CPacket.getDeltaZ());
      } else if (packet10 instanceof EntityPositionS2CPacket entityPositionS2CPacket && entityPositionS2CPacket.entityId() == entity6.getId()) {
         vec2 = entityPositionS2CPacket.relatives().isEmpty()
            ? entityPositionS2CPacket.change().position()
            : EntityPosition.apply(new EntityPosition(trackedPosition2.getPos(), entity6.getVelocity(), entity6.getYaw(), entity6.getPitch()), entityPositionS2CPacket.change(), entityPositionS2CPacket.relatives())
               .position();
      } else if (packet10 instanceof EntityPositionSyncS2CPacket entityPositionSyncS2CPacket && entityPositionSyncS2CPacket.id() == entity6.getId()) {
         vec2 = entityPositionSyncS2CPacket.values().position();
      }

      if (vec2 != null) {
         trackedPosition2.setPos(vec2);
      }

      return vec2;
   }

   private boolean isDesynced(Entity entity7, Vec3d vec3) {
      Box box2 = entity7.getType().getDimensions().getBoxAt(vec3);
      Box box3 = mc.player.getBoundingBox();
      return boxDistance(box3, box2) < boxDistance(box3, entity7.getBoundingBox());
   }

   private boolean isTargetValid() {
      return this.entity != null && this.entity.isAlive() && this.isWithinLimits(this.entity);
   }

   private boolean isWithinLimits(Entity entity8) {
      if (mc.player != null && entity8 != null) {
         boolean flag9 = this.isInRange(entity8);
         long l2 = elapsedMs();
         if (flag9) {
            this.longValue = l2;
         }

         return (flag9 || this.longValue != 0L && l2 - this.longValue <= this.trackingBuffer.getValue().longValue())
            && this.isValidTarget(entity8)
            && mc.player.age > 10
            && this.intValue < this.chance.getValue()
            && l2 >= this.longValue3
            && (!this.pauseOnHurtTime.getValue() || !this.flag)
            && this.longValue2 != 0L
            && l2 - this.longValue2 <= this.timeSinceLastAttack.getValue().longValue();
      } else {
         return false;
      }
   }

   private boolean isValidTarget(Entity entity9) {
      if (!(entity9 instanceof LivingEntity living && mc.player != null && entity9 != mc.player)) {
         return false;
      } else if (!living.isAlive() || living.isRemoved() || living.isSpectator() || !living.canHit()) {
         return false;
      } else if (!(entity9 instanceof PlayerEntity)) {
         return true;
      } else {
         MCFriend mCFriend = LarpClient.getInstance().getModuleManager().get(MCFriend.class);
         return mCFriend == null || !mCFriend.contains(entity9.getName().getString());
      }
   }

   private boolean isInRange(Entity entity10) {
      double d = Math.sqrt(boxDistance(mc.player.getBoundingBox(), entity10.getBoundingBox()));
      return d >= Math.min(this.rangeMin.getValue(), this.rangeMax.getValue()) && d <= Math.max(this.rangeMin.getValue(), this.rangeMax.getValue());
   }

   private Entity getEntity() {
      double d2 = Math.min(this.rangeMin.getValue(), this.rangeMax.getValue());
      double d3 = Math.max(this.rangeMin.getValue(), this.rangeMax.getValue());
      Box box4 = mc.player.getBoundingBox();
      Entity entity11 = null;
      double d4 = Double.MAX_VALUE;

      for (Entity entity12 : mc.world.getOtherEntities(mc.player, box4.expand(d3 + 1.0), this::isValidTarget)) {
         double d5 = Math.sqrt(boxDistance(box4, entity12.getBoundingBox()));
         if (d5 >= d2 && d5 <= d3 && d5 < d4) {
            entity11 = entity12;
            d4 = d5;
         }
      }

      return entity11;
   }

   private void retarget(Entity entity13) {
      this.flag = entity13 instanceof LivingEntity living2 && living2.hurtTime >= this.hurtTime.getValue();
      if (this.isWithinLimits(entity13)) {
         if (entity13 != this.entity) {
            this.release(true, false, false, "Target changed");
            this.x.setPos(entity13.getTrackedPosition().getPos());
         }

         this.entity = entity13;
      }
   }

   private void release(boolean flag10, boolean flag11, boolean flag12, String text3) {
      if (flag10 && !flag11) {
         this.releasePackets(text3);
      } else if (flag11) {
         this.discardPackets(text3);
      }

      if (this.entity != null && flag12) {
         this.longValue3 = elapsedMs() + randomDelay(this.nextBacktrackDelayMin, this.nextBacktrackDelayMax);
      }

      this.entity = null;
      this.flag = false;
      this.x.setPos(Vec3d.ZERO);
   }

   private void releasePackets(String text4) {
      int i4 = this.holdHistory.size() + this.runnables.size();
      if (i4 == 0) {
         this.holdHistory.reset();
      } else if (mc.getNetworkHandler() != null && this.isConnected()) {
         this.flag2 = true;

         try {
            while (!this.runnables.isEmpty() && this.isConnected()) {
               this.runnables.removeFirst().run();
            }
         } finally {
            this.flag2 = false;
            this.runnables.clear();
         }

         this.holdHistory.drain(this::isConnected);
         if (text4 != null) {
            ClientLog.debug("Backtrack", "Released {} held packets: {}", i4, text4);
         }
      } else {
         this.discardPackets(text4 + "; session changed");
      }
   }

   private void discardPackets(String text5) {
      int i5 = this.holdHistory.size() + this.runnables.size();
      this.holdHistory.reset();
      this.runnables.clear();
      if (i5 > 0 && text5 != null) {
         ClientLog.debug("Backtrack", "Discarded {} held packets: {}", i5, text5);
      }
   }

   private void tickRange() {
      if (mc.player == null || mc.world == null) {
         this.discard(true, true, "World unavailable");
      } else if (!this.isTargetCloser()) {
         this.discard(true, false, "Target left New range");
      } else if (!this.isInReach(this.serverBox())) {
         this.releaseUpdates(false, null);
      }
   }

   private boolean interceptPacket(Packet<?> packet11, Runnable task3) {
      if (mc.player == null || mc.world == null) {
         this.discard(true, true, "World unavailable");
         return false;
      } else if (packet11 instanceof PlayerPositionLookS2CPacket
         || packet11 instanceof DisconnectS2CPacket
         || packet11 instanceof HealthUpdateS2CPacket healthUpdateS2CPacket2 && healthUpdateS2CPacket2.getHealth() <= 0.0F) {
         this.discard(true, false, "Server boundary packet");
         return false;
      } else if (this.runnables2.isEmpty() && !this.isTargetCloser()) {
         return false;
      } else {
         this.trackMovement(packet11);
         if (this.entity == null || isClientPacket(packet11) || !isBoundaryPacket(packet11)) {
            return false;
         } else if (this.runnables2.size() >= 65536) {
            this.releaseUpdates(true, "Packet capacity reached");
            return false;
         } else {
            if (this.runnables2.isEmpty()) {
               this.flushNetwork();
               ClientLog.debug("Backtrack", "New queue opened with {} ms delay", this.newDelay.getValue().longValue());
            }

            this.runnables2.addLast(task3);
            this.longs.addLast(elapsedMs());
            return true;
         }
      }
   }

   private static boolean isClientPacket(Packet<?> packet12) {
      return packet12 instanceof PlaySoundS2CPacket || packet12 instanceof HealthUpdateS2CPacket || packet12 instanceof EntityTrackerUpdateS2CPacket;
   }

   private static boolean isBoundaryPacket(Packet<?> packet13) {
      return packet13 instanceof CommonPingS2CPacket
         || packet13 instanceof EntitySetHeadYawS2CPacket
         || packet13 instanceof EntityPositionS2CPacket
         || packet13 instanceof EntityPositionSyncS2CPacket
         || packet13 instanceof EntityVelocityUpdateS2CPacket
         || packet13 instanceof EntityS2CPacket
         || packet13 instanceof ParticleS2CPacket
         || packet13 instanceof ExplosionS2CPacket;
   }

   private void trackMovement(Packet<?> packet14) {
      if (mc.player != null && mc.world != null && this.entity != null) {
         Vec3d vec4 = null;
         if (packet14 instanceof EntityS2CPacket entityS2CPacket2 && entityS2CPacket2.isPositionChanged() && entityS2CPacket2.getEntity(mc.world) == this.entity && this.trackedPosition != null) {
            vec4 = this.trackedPosition.withDelta(entityS2CPacket2.getDeltaX(), entityS2CPacket2.getDeltaY(), entityS2CPacket2.getDeltaZ());
         } else if (packet14 instanceof EntityPositionS2CPacket entityPositionS2CPacket2 && entityPositionS2CPacket2.entityId() == this.entity.getId()) {
            vec4 = entityPositionS2CPacket2.change().position();
         } else if (packet14 instanceof EntityPositionSyncS2CPacket entityPositionSyncS2CPacket2 && entityPositionSyncS2CPacket2.id() == this.entity.getId()) {
            vec4 = entityPositionSyncS2CPacket2.values().position();
         }

         if (vec4 != null) {
            if (this.trackedPosition == null) {
               this.trackedPosition = new TrackedPosition();
            }

            this.trackedPosition.setPos(vec4);
            Box box5 = this.entity.getBoundingBox().offset(vec4.subtract(this.entity.getEntityPos()));
            if (!this.isInReach(box5) && this.onlyAttack.getValue()) {
               Vec3d vec5 = mc.player.getEntityPos();
               if (distanceTo(vec5, box5) < distanceTo(vec5, this.entity.getBoundingBox())) {
                  this.releaseUpdates(true, "Target moved closer");
               }
            }
         }
      }
   }

   private boolean isTargetCloser() {
      return this.entity != null && this.entity.isAlive() && this.isCloser(this.entity);
   }

   private boolean isCloser(Entity entity14) {
      if (mc.player != null && entity14 instanceof PlayerEntity && entity14 != mc.player) {
         double d6 = distanceTo(mc.player.getEntityPos(), entity14.getBoundingBox());
         double d7 = Math.min(this.newRangeMin.getValue(), this.newRangeMax.getValue());
         double d8 = Math.max(this.newRangeMin.getValue(), this.newRangeMax.getValue());
         return d6 >= d7 * d7 && d6 <= d8 * d8;
      } else {
         return false;
      }
   }

   private void setTarget(Entity entity15) {
      if (this.isCloser(entity15)) {
         if (entity15 != this.entity) {
            this.discard(true, false, "Target changed");
            this.trackedPosition = new TrackedPosition();
            this.trackedPosition.setPos(entity15.getEntityPos());
            ClientLog.debug("Backtrack", "New target {}", entity15.getName().getString());
         }

         this.entity = entity15;
      }
   }

   private void discard(boolean flag13, boolean flag14, String text6) {
      if (flag14) {
         this.discardUpdates(text6);
      } else if (flag13) {
         this.releaseUpdates(true, text6);
      }

      this.entity = null;
      this.trackedPosition = null;
   }

   private void releaseUpdates(boolean flag15, String text7) {
      if (!this.flag3 && !this.runnables2.isEmpty()) {
         if (mc.getNetworkHandler() != null && this.isConnected()) {
            long l3 = elapsedMs();
            long l4 = this.newDelay.getValue().longValue();
            int i6 = 0;
            this.flag3 = true;

            try {
               while (!this.runnables2.isEmpty() && (flag15 || l3 - this.longs.peekFirst() >= l4) && this.isConnected()) {
                  this.longs.removeFirst();
                  this.runnables2.removeFirst().run();
                  i6++;
               }

               if (!this.isConnected()) {
                  this.discardUpdates("Session changed during release");
               }
            } catch (Error | RuntimeException e) {
               this.runnables2.clear();
               this.longs.clear();
               throw e;
            } finally {
               this.flag3 = false;
            }

            if (i6 > 0 && text7 != null) {
               ClientLog.debug("Backtrack", "Released {} held updates: {}", i6, text7);
            }
         } else {
            this.discardUpdates(text7 == null ? "Session changed" : text7 + "; session changed");
         }
      }
   }

   private void discardUpdates(String text8) {
      int i7 = this.runnables2.size();
      this.runnables2.clear();
      this.longs.clear();
      if (i7 > 0 && text8 != null) {
         ClientLog.debug("Backtrack", "Discarded {} held updates: {}", i7, text8);
      }
   }

   static long randomDelay(NumberSetting numberSetting, NumberSetting numberSetting2) {
      int i8 = Math.round((float)Math.min(numberSetting.getValue(), numberSetting2.getValue()));
      int i9 = Math.round((float)Math.max(numberSetting.getValue(), numberSetting2.getValue()));
      return i9 > i8 ? ThreadLocalRandom.current().nextInt(i8, i9 + 1) : Math.max(0, i8);
   }

   static double boxDistance(Box box6, Box box7) {
      double d9 = Math.max(0.0, Math.max(box6.minX - box7.maxX, box7.minX - box6.maxX));
      double d10 = Math.max(0.0, Math.max(box6.minY - box7.maxY, box7.minY - box6.maxY));
      double d11 = Math.max(0.0, Math.max(box6.minZ - box7.maxZ, box7.minZ - box6.maxZ));
      return d9 * d9 + d10 * d10 + d11 * d11;
   }

   static double distanceTo(Vec3d vec6, Box box8) {
      return vec6.squaredDistanceTo(
         new Vec3d(
            MathHelper.clamp(vec6.x, box8.minX, box8.maxX), MathHelper.clamp(vec6.y, box8.minY, box8.maxY), MathHelper.clamp(vec6.z, box8.minZ, box8.maxZ)
         )
      );
   }

   private boolean isWithinReach(Box box9) {
      if (box9 != null && mc.player != null && this.releaseOutOfReach.getValue()) {
         double d12 = this.releaseDistance.getValue();
         return distanceTo(mc.player.getEyePos(), box9) > d12 * d12;
      } else {
         return false;
      }
   }

   private boolean isInReach(Box box10) {
      if (!this.isWithinReach(box10)) {
         return false;
      } else {
         String text9 = String.format(Locale.ROOT, "Target out of reach (%.1f blocks)", Math.sqrt(distanceTo(mc.player.getEyePos(), box10)));
         if (this.holdHistory.size() + this.runnables2.size() > 0) {
            this.animateBox(box10);
         }

         if (this.version.is("New")) {
            this.discard(true, false, text9);
         } else {
            this.releasePackets(text9);
            this.release(false, false, true, null);
         }

         return true;
      }
   }

   private Box serverBox() {
      if (this.entity == null) {
         return null;
      } else if (this.version.is("New")) {
         return this.trackedPosition == null ? null : this.entity.getBoundingBox().offset(this.trackedPosition.getPos().subtract(this.entity.getEntityPos()));
      } else {
         return this.entity.isAlive() && !this.x.getPos().equals(Vec3d.ZERO) ? this.entity.getType().getDimensions().getBoxAt(this.x.getPos()) : null;
      }
   }

   private void animateBox(Box box11) {
      this.vec3d2 = new Vec3d((box11.minX + box11.maxX) / 2.0, box11.minY, (box11.minZ + box11.maxZ) / 2.0);
      this.doubleValue7 = Math.max(box11.getLengthX(), box11.getLengthZ()) / 2.0;
      this.doubleValue8 = box11.getLengthY();
      this.doubleValue9 = RenderClock.getTime();
   }

   @Override
   public String effectName() {
      return "Backtrack";
   }

   @Override
   public void tick(MinecraftClient client6) {
      if (this.isEnabled()) {
      }
   }

   @Override
   public boolean glowing() {
      return this.isEnabled() ? this.flag4 && this.flag5 : false;
   }

   @Override
   public void clear() {
      this.flag4 = false;
      this.vec3d = this.vec3d2 = null;
      this.entityRenderState = null;
      this.lock = null;
      this.intValue3 = -1;
      this.doubleValue5 = this.doubleValue4 = 0.0;
      this.doubleValue6 = -1.0;
      this.doubleValue9 = -10.0;
      this.state2.clear();
   }

   @Override
   public void prepare(float f, CameraRenderState cameraRenderState) {
      if (this.isEnabled()) {
         this.flag4 = false;
         this.entityRenderState = null;
         this.state2.clear();
         if (this.isInGame() && !this.esp.is("None")) {
            double d13 = RenderClock.getTime();
            double d14 = RenderClock.getFrameDelta();
            this.flag5 = this.bloom.getValue();
            this.intValue4 = this.color.getValue();
            this.intValue5 = this.gradient.getValue();
            this.doubleValue6 = this.vec3d2 != null && d13 - this.doubleValue9 < 0.55 ? Math.max(0.0, d13 - this.doubleValue9) / 0.55 : -1.0;
            Box box12 = this.serverBox();
            if (box12 == null) {
               this.vec3d = null;
               this.intValue3 = -1;
               this.doubleValue5 = 0.0;
               this.flag4 = this.doubleValue6 >= 0.0;
            } else {
               Vec3d vec7 = new Vec3d((box12.minX + box12.maxX) / 2.0, box12.minY, (box12.minZ + box12.maxZ) / 2.0);
               int i10 = this.vec3d != null && this.intValue3 == this.entity.getId() && this.lock == mc.world && this.vec3d.squaredDistanceTo(vec7) < 16.0
                  ? 1
                  : 0;
               this.vec3d = i10 != 0 ? this.vec3d.lerp(vec7, 1.0 - Math.exp(-d14 * 24.0)) : vec7;
               this.intValue3 = this.entity.getId();
               this.lock = mc.world;
               this.doubleValue = box12.getLengthX() / 2.0;
               this.doubleValue2 = box12.getLengthZ() / 2.0;
               this.doubleValue3 = box12.getLengthY();
               this.doubleValue5 = this.doubleValue5
                  + ((this.holdHistory.size() + this.runnables2.size() > 0 ? 1 : 0) - this.doubleValue5) * (1.0 - Math.exp(-d14 * 10.0));
               Vec3d vec8 = this.entity.getLerpedPos(f);
               this.doubleValue4 = ParticleCurves.smoothstep((vec8.distanceTo(this.vec3d) - 0.05) / 0.45);
               if (this.ghostModel.getValue() && this.doubleValue4 > 0.01) {
                  EntityRenderState entityRenderState2 = CosmeticSubmissionHandler.renderStateOf(this.entity, f);
                  entityRenderState2.x = this.vec3d.x;
                  entityRenderState2.y = this.vec3d.y;
                  entityRenderState2.z = this.vec3d.z;
                  entityRenderState2.displayName = null;
                  if (entityRenderState2 instanceof PlayerEntityRenderState playerEntityRenderState) {
                     playerEntityRenderState.playerName = null;
                  }

                  entityRenderState2.leashDatas = null;
                  entityRenderState2.onFire = false;
                  entityRenderState2.shadowPieces.clear();
                  entityRenderState2.outlineColor = 0;
                  this.entityRenderState = entityRenderState2;
               }

               if (this.tether.getValue() && this.doubleValue4 > 0.01) {
                  Vec3d vec9 = vec8.add(0.0, this.doubleValue3 * 0.55, 0.0);
                  Vec3d vec10 = this.vec3d.add(0.0, this.doubleValue3 * 0.55, 0.0);
                  double d15 = Math.min(0.3, vec9.distanceTo(vec10) * 0.12);

                  for (int i11 = 0; i11 <= 24; i11++) {
                     double d16 = i11 / 24.0;
                     double d17 = Math.pow(0.5 + 0.5 * Math.cos((d16 * 2.5 - d13 * 1.6) * Math.PI * 2.0), 6.0);
                     double d18 = ParticleCurves.smoothstep(d16 / 0.12) * ParticleCurves.smoothstep((1.0 - d16) / 0.12);
                     this.state2
                        .add(
                           vec9.lerp(vec10, d16).add(0.0, Math.sin(Math.PI * d16) * d15, 0.0),
                           0.03 * (1.0 + 0.7 * d17) * (0.35 + 0.65 * d18),
                           ColorMath.fade(ColorMath.lerpColor(this.intValue4, this.intValue5, d16), this.doubleValue4 * (0.3 + 0.7 * d17))
                        );
                  }

                  this.state2.addPoint(cameraRenderState.pos);
               }

               this.flag4 = true;
            }
         } else {
            this.clear();
         }
      }
   }

   @Override
   public void render(EffectGeometryRenderer effectGeometryRenderer, boolean flag16) {
      if (this.isEnabled() && this.flag4 && (!flag16 || this.flag5)) {
         long l5 = DebugProfiler.startTimer();
         double d19 = RenderClock.getTime();
         if (this.vec3d != null) {
            double d20 = 0.65 + 0.35 * this.doubleValue5;
            Box box13 = new Box(
                  this.vec3d.x - this.doubleValue,
                  this.vec3d.y,
                  this.vec3d.z - this.doubleValue2,
                  this.vec3d.x + this.doubleValue,
                  this.vec3d.y + this.doubleValue3,
                  this.vec3d.z + this.doubleValue2
               )
               .expand(0.03);
            if (this.entityRenderState != null) {
               effectGeometryRenderer.renderEntity(
                  this.entityRenderState,
                  CosmeticSubmissionHandler.Material.HOLOGRAM,
                  ColorMath.lerpColor(this.intValue4, this.intValue5, 0.4),
                  0.55 * this.doubleValue4 * (flag16 ? 0.5 : 1.0)
               );
            }

            effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);
            if (!this.esp.is("Fill")) {
               this.renderGhost(effectGeometryRenderer, box13, d19, d20);
            }

            if (!this.esp.is("Wireframe")) {
               this.renderPulse(effectGeometryRenderer, box13, d19, d20);
            }

            this.renderWireframe(effectGeometryRenderer, box13, d19, d20);
            this.renderBox(effectGeometryRenderer, box13, d19, d20, flag16);
            if (this.state2.getCount() > 1) {
               effectGeometryRenderer.particleColored(this.state2, true);
            }

            effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
            if (!flag16 && !this.esp.is("Wireframe")) {
               this.renderFill(effectGeometryRenderer, box13, d20);
            }
         }

         if (this.doubleValue6 >= 0.0) {
            effectGeometryRenderer.blend(ParticleStyle.Blend.ADDITIVE);
            this.renderGlow(effectGeometryRenderer, this.doubleValue6);
            effectGeometryRenderer.blend(ParticleStyle.Blend.ALPHA);
         }

         DebugProfiler.addSample("Backtrack ESP", l5);
      }
   }

   private static Vec3d cornerOf(Box box14, int i12) {
      return new Vec3d((i12 & 1) == 0 ? box14.minX : box14.maxX, (i12 & 2) == 0 ? box14.minY : box14.maxY, (i12 & 4) == 0 ? box14.minZ : box14.maxZ);
   }

   private void renderGhost(EffectGeometryRenderer effectGeometryRenderer2, Box box15, double d21, double d22) {
      Vec3d vec11 = box15.getCenter();

      for (int[] is2 : INTS) {
         Vec3d vec12 = cornerOf(box15, is2[0]);
         Vec3d vec13 = cornerOf(box15, is2[1]);

         for (int i13 = 0; i13 < 6; i13++) {
            Vec3d vec14 = vec12.lerp(vec13, i13 / 6.0);
            Vec3d vec15 = vec12.lerp(vec13, (i13 + 1) / 6.0);
            effectGeometryRenderer2.triangleGradient(
               vec14.x,
               vec14.y,
               vec14.z,
               vec15.x,
               vec15.y,
               vec15.z,
               0.045,
               0.045,
               this.gradientAt(box15, vec11, vec14, d21, d22),
               this.gradientAt(box15, vec11, vec15, d21, d22)
            );
         }
      }
   }

   private int gradientAt(Box box16, Vec3d vec16, Vec3d vec17, double d23, double d24) {
      double d25 = Math.clamp((vec17.y - box16.minY) / Math.max(1.0E-6, box16.getLengthY()), 0.0, 1.0);
      double d26 = Math.atan2(vec17.z - vec16.z, vec17.x - vec16.x);
      double d27 = Math.pow(0.5 + 0.5 * Math.cos(d26 * 2.0 + d25 * 4.0 - d23 * 3.2), 10.0);
      int i14 = ColorMath.lerpColor(this.intValue4, this.intValue5, d25);
      return ColorMath.fade(ColorMath.lerpColor(i14, i14 | 16777215, d27 * 0.6), d24 * (0.6 + 0.4 * d27));
   }

   private void renderPulse(EffectGeometryRenderer effectGeometryRenderer3, Box box17, double d28, double d29) {
      double d30 = d28 * 1.6;
      double d31 = 0.5 - 0.5 * Math.cos(d30);
      double d32 = Math.sin(d30);

      for (int i15 = 0; i15 < 3; i15++) {
         double d33 = Math.clamp(d31 - Math.signum(d32) * i15 * 0.07, 0.0, 1.0);
         double d34 = i15 == 0 ? 0.85 : 0.4 / i15 * Math.abs(d32);
         int i16 = ColorMath.fade(ColorMath.lerpColor(this.intValue4, this.intValue5, d33), d34 * d29);
         double d35 = box17.minY + box17.getLengthY() * d33;
         double d36 = i15 == 0 ? 0.04 : 0.025;
         effectGeometryRenderer3.triangleGradient(box17.minX, d35, box17.minZ, box17.maxX, d35, box17.minZ, d36, d36, i16, i16);
         effectGeometryRenderer3.triangleGradient(box17.maxX, d35, box17.minZ, box17.maxX, d35, box17.maxZ, d36, d36, i16, i16);
         effectGeometryRenderer3.triangleGradient(box17.maxX, d35, box17.maxZ, box17.minX, d35, box17.maxZ, d36, d36, i16, i16);
         effectGeometryRenderer3.triangleGradient(box17.minX, d35, box17.maxZ, box17.minX, d35, box17.minZ, d36, d36, i16, i16);
      }
   }

   private void renderWireframe(EffectGeometryRenderer effectGeometryRenderer4, Box box18, double d37, double d38) {
      Vec3d vec18 = box18.getCenter();
      double d39 = Math.max(box18.getLengthX(), box18.getLengthZ()) * 0.75;
      double d40 = box18.minY + 0.02;
      double d41 = d37 / 1.3 - Math.floor(d37 / 1.3);
      effectGeometryRenderer4.spriteDefault(vec18.x, d40, vec18.z, d39 * (1.0 + 0.04 * Math.sin(d37 * 3.0)), 0.14, ColorMath.fade(this.intValue5, 0.7 * d38));
      effectGeometryRenderer4.spriteDefault(vec18.x, d40, vec18.z, d39 * (1.0 + d41 * 1.1), 0.1, ColorMath.fade(this.intValue4, 0.5 * d38 * (1.0 - d41) * (1.0 - d41)));
   }

   private void renderBox(EffectGeometryRenderer effectGeometryRenderer5, Box box19, double d42, double d43, boolean flag17) {
      for (int i17 = 0; i17 < 8; i17++) {
         Vec3d vec19 = cornerOf(box19, i17);
         double d44 = 0.5 + 0.5 * Math.sin(d42 * 4.5 + i17 * 1.9);
         int i18 = ColorMath.lerpColor((i17 & 2) == 0 ? this.intValue4 : this.intValue5, -1, 0.45);
         effectGeometryRenderer5.spriteShaped(
            vec19.x, vec19.y, vec19.z, flag17 ? 0.22 : 0.16, 0.0, ColorMath.fade(i18, (flag17 ? 0.35 : 0.2) * d43), ParticleEmitterEngine.Shape.Glow, 0.0, 0.0, 0.0
         );
         if (!flag17) {
            effectGeometryRenderer5.quad(vec19.x, vec19.y, vec19.z, 0.05 + 0.035 * d44, d42 * 0.8 + i17, ColorMath.fade(i18, d43 * (0.55 + 0.45 * d44)));
         }
      }
   }

   private void renderFill(EffectGeometryRenderer effectGeometryRenderer6, Box box20, double d45) {
      double d46 = this.esp.is("Fill") ? 1.8 : 1.0;
      int i19 = ColorMath.fade(this.intValue4, 0.16 * d46 * d45);
      int i20 = ColorMath.fade(this.intValue5, 0.035 * d46 * d45);
      double[][] ds = new double[][]{
         {box20.minX, box20.minZ, box20.maxX, box20.minZ},
         {box20.maxX, box20.minZ, box20.maxX, box20.maxZ},
         {box20.maxX, box20.maxZ, box20.minX, box20.maxZ},
         {box20.minX, box20.maxZ, box20.minX, box20.minZ}
      };

      for (double[] ds2 : ds) {
         effectGeometryRenderer6.vertex(ds2[0], box20.minY, ds2[1], i19);
         effectGeometryRenderer6.vertex(ds2[2], box20.minY, ds2[3], i19);
         effectGeometryRenderer6.vertex(ds2[2], box20.maxY, ds2[3], i20);
         effectGeometryRenderer6.vertex(ds2[0], box20.maxY, ds2[1], i20);
      }

      effectGeometryRenderer6.vertex(box20.minX, box20.maxY, box20.minZ, i20);
      effectGeometryRenderer6.vertex(box20.maxX, box20.maxY, box20.minZ, i20);
      effectGeometryRenderer6.vertex(box20.maxX, box20.maxY, box20.maxZ, i20);
      effectGeometryRenderer6.vertex(box20.minX, box20.maxY, box20.maxZ, i20);
   }

   private void renderGlow(EffectGeometryRenderer effectGeometryRenderer7, double d47) {
      double d48 = 1.0 - Math.pow(1.0 - d47, 3.0);
      double d49 = Math.pow(1.0 - d47, 1.5);
      Vec3d vec20 = this.vec3d2;
      double d50 = this.doubleValue7 * 1.5 * (1.0 + d48 * 2.2);
      double d51 = vec20.y + 0.03;
      effectGeometryRenderer7.spriteDefault(vec20.x, d51, vec20.z, d50, 0.05 + 0.22 * (1.0 - d47), ColorMath.fade(this.intValue4, 0.9 * d49));
      effectGeometryRenderer7.spriteDefault(vec20.x, d51, vec20.z, d50 * 0.7, 0.12, ColorMath.fade(this.intValue5, 0.6 * d49));
      Box box21 = new Box(
            vec20.x - this.doubleValue7, vec20.y, vec20.z - this.doubleValue7, vec20.x + this.doubleValue7, vec20.y + this.doubleValue8, vec20.z + this.doubleValue7
         )
         .expand(0.35 * d48);
      int i21 = ColorMath.fade(ColorMath.lerpColor(this.intValue4, this.intValue5, 0.5), d49 * d49);

      for (int[] is3 : INTS) {
         Vec3d vec21 = cornerOf(box21, is3[0]);
         Vec3d vec22 = cornerOf(box21, is3[1]);
         effectGeometryRenderer7.triangleGradient(vec21.x, vec21.y, vec21.z, vec22.x, vec22.y, vec22.z, 0.05, 0.05, i21, i21);
      }

      int i22 = ColorMath.fade(ColorMath.lerpColor(this.intValue5, -1, 0.5), d49);

      for (int i23 = 0; i23 < 12; i23++) {
         double d53 = i23 * Math.PI / 6.0 + d47;
         double d54 = Math.cos(d53);
         double d52 = Math.sin(d53);
         effectGeometryRenderer7.spriteShaped(
            vec20.x + d54 * d50,
            d51 + 0.1 + i23 % 2 * d48 * 0.4,
            vec20.z + d52 * d50,
            0.02 + 0.06 * (1.0 - d47),
            d53,
            i22,
            ParticleEmitterEngine.Shape.Spark,
            d54,
            0.0,
            d52
         );
      }
   }

   private void renderAll() {
      if (this.isRuntimeActive() && this.isInGame() && this.entity != null && !this.esp.is("None")) {
         int i24 = SharedRenderEffects.isEnabled() && SharedRenderEffects.needsInit(this.effectName()) ? 1 : 0;
         Box box22 = i24 != 0 && this.vec3d != null && this.intValue3 == this.entity.getId()
            ? new Box(
               this.vec3d.x - this.doubleValue,
               this.vec3d.y,
               this.vec3d.z - this.doubleValue2,
               this.vec3d.x + this.doubleValue,
               this.vec3d.y + this.doubleValue3,
               this.vec3d.z + this.doubleValue2
            )
            : this.serverBox();
         if (box22 != null) {
            int i25 = this.color.getValue() & 16777215;
            if (i24 == 0) {
               int i26 = this.esp.is("Fill") ? 0 : -520093696 | i25;
               int i27 = this.esp.is("Wireframe") ? 0 : 754974720 | i25;
               GizmoDrawing.box(box22, DrawStyle.filledAndStroked(i26, 1.0F, i27)).ignoreOcclusion();
            } else if (this.throughWalls.getValue()) {
               int i28 = this.esp.is("Fill") ? 0 : 1174405120 | i25;
               int i29 = this.esp.is("Fill") ? 503316480 | i25 : 0;
               GizmoDrawing.box(box22, DrawStyle.filledAndStroked(i28, 1.0F, i29)).ignoreOcclusion();
            }
         }
      }
   }
}
