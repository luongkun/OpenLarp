package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.DurationHistory;
import io.netty.channel.ChannelFutureListener;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.network.ClientConnection;
import net.minecraft.network.packet.Packet;
import net.minecraft.network.packet.c2s.common.CommonPongC2SPacket;
import net.minecraft.network.packet.c2s.common.KeepAliveC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientTickEndC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerInputC2SPacket;
import net.minecraft.network.packet.c2s.play.PlayerMoveC2SPacket;
import net.minecraft.util.math.Vec3d;

public final class FakeLag extends Module {
   private static FakeLag x;
   public static final int INT_VALUE = 256;
   private static final int INT_VALUE2 = 10;
   private static final double DOUBLE_VALUE = 1.0E-6;
   private static final long LONG_VALUE = 150000000L;
   private final NumberSetting delay = this.addSetting(
      new NumberSetting("Delay", "Delay native movement and its input state in milliseconds", 200.0, 0.0, 1000.0, 10.0)
   );
   private final BooleanSetting grimCompatibility = this.addSetting(new BooleanSetting("Grim Compatibility", "Delay pong replies with movement", false));
   private final DurationHistory durationHistory = new DurationHistory(256);
   private ClientPlayNetworkHandler clientPlayNetworkHandler;
   private ClientWorld clientWorld;
   private ClientPlayerEntity clientPlayerEntity;
   private int intValue;
   private boolean flag;
   private long longValue;
   private static ClientPlayerEntity clientPlayerEntity2;
   private static ClientWorld clientWorld2;
   private static ClientPlayNetworkHandler clientPlayNetworkHandler2;
   private boolean flag2;
   private int intValue2;
   private boolean flag3;
   private boolean flag4;
   private int intValue3;
   private int intValue4;
   private long longValue2;

   public FakeLag() {
      super("Fake Lag", "Delay native movement updates", Category.PLAYER, -1);
      x = this;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public String getStatus() {
      return !this.isRuntimeActive()
         ? "Inactive"
         : (
            this.delay.getValue() == 0.0
               ? "No delay"
               : (this.flag4 ? "Recovery: stand still" : (this.intValue2 < 2 ? "Settling" : (this.flag2 ? "Resyncing" : this.durationHistory.size() + " held")))
         );
   }

   public static boolean isActive() {
      return x != null && x.isEnabled() ? x != null && x.isRuntimeActive() : false;
   }

   public static boolean isExempt(Packet<?> packet2) {
      return packet2 instanceof PlayerMoveC2SPacket || packet2 instanceof PlayerInputC2SPacket || packet2 instanceof ClientCommandC2SPacket;
   }

   public static boolean isMovementPacket(Packet<?> packet3) {
      return !isExempt(packet3) && !(packet3 instanceof ClientTickEndC2SPacket) && !(packet3 instanceof KeepAliveC2SPacket) && !(packet3 instanceof CommonPongC2SPacket);
   }

   @Override
   public void onEnable() {
      this.durationHistory.clear();
      this.intValue4 = 0;
      this.flag3 = false;
      this.flag4 = false;
      this.intValue3 = 0;
      this.clientPlayNetworkHandler = mc.getNetworkHandler();
      this.clientWorld = mc.world;
      this.clientPlayerEntity = mc.player;
      this.intValue = this.delay.getValue().intValue();
      this.flag = this.grimCompatibility.getValue();
      this.intValue2 = 2;
      this.flag2 = clientPlayerEntity2 == this.clientPlayerEntity
         && clientWorld2 == this.clientWorld
         && clientPlayNetworkHandler2 == this.clientPlayNetworkHandler;
      this.longValue2 = System.nanoTime();
      ClientLog.info(
         "FakeLag", "Enabled; outgoing delay={} ms, compatibility={}, capacity={}; native packet values and FIFO order retained", this.intValue, this.flag, 256
      );
   }

   private boolean isConnected() {
      return this.clientPlayNetworkHandler != null
         && mc != null
         && mc.getNetworkHandler() == this.clientPlayNetworkHandler
         && this.clientPlayNetworkHandler.getConnection().isOpen();
   }

   private boolean isReady() {
      return this.isConnected()
         && mc.world == this.clientWorld
         && mc.player == this.clientPlayerEntity
         && this.clientPlayerEntity != null
         && this.clientPlayerEntity.isAlive();
   }

   @Override
   public void onDisable() {
      try {
         if (this.isReady()) {
            int i = this.durationHistory.size();
            int i2 = this.intValue4;
            this.flush("Stopped; preserve live trajectory");
            if (i > 0) {
               ClientLog.info("FakeLag", "Stopped; released {} queued packets including {} movement reports in FIFO order; no new position resend", i, i2);
            }
         } else {
            this.release("Stopped after session change");
         }
      } finally {
         if (!this.isReady() && clientPlayerEntity2 == this.clientPlayerEntity) {
            clearSession();
         }

         this.durationHistory.clear();
         this.intValue4 = 0;
         this.clientPlayNetworkHandler = null;
         this.clientWorld = null;
         this.clientPlayerEntity = null;
         this.flag2 = false;
         this.intValue2 = 0;
         this.flag4 = false;
         this.intValue3 = 0;
      }
   }

   @Override
   public void onTick() {
      if (!this.isReady()) {
         this.flush("Player or world changed; retain live pong replies");
      } else {
         this.onSettingsChanged();
         if (this.flag4) {
            this.longValue2 = System.nanoTime();
            Vec3d vec = this.clientPlayerEntity.getVelocity();
            double d;
            if (!this.clientPlayerEntity.isOnGround() || ((d = vec.horizontalLengthSquared() - 1.0E-6) == 0.0 ? 0 : (d < 0.0 ? -1 : 1)) > 0) {
               this.intValue3 = 0;
               return;
            }

            if (++this.intValue3 < 10) {
               return;
            }

            this.flag4 = false;
            this.intValue2 = 0;
            ClientLog.info("FakeLag", "Correction recovery complete; resuming {} ms delay after grounded settling", this.intValue);
         }

         this.intValue2 = Math.min(2, this.intValue2 + 1);
         long l = System.nanoTime();
         this.checkStall(l);
         this.durationHistory.tick(l, false, this::isConnected);
         if (this.durationHistory.size() == 0) {
            this.intValue4 = 0;
         }
      }
   }

   private void onSettingsChanged() {
      int i3 = this.delay.getValue().intValue();
      boolean flag5 = this.grimCompatibility.getValue();
      if (i3 != this.intValue || flag5 != this.flag) {
         this.release("Settings changed");
         this.intValue = i3;
         this.flag = flag5;
      }
   }

   private void flush(String text) {
      int i4 = this.durationHistory.size();
      this.durationHistory.tick(System.nanoTime(), true, this::isConnected);
      this.intValue4 = 0;
      if (i4 > 0) {
         ClientLog.debug("FakeLag", "Released or discarded {} held packets: {}", i4, text);
      }
   }

   private void release(String text2) {
      this.longValue++;
      if (this.intValue4 > 0 && this.isReady()) {
         clientPlayerEntity2 = this.clientPlayerEntity;
         clientWorld2 = this.clientWorld;
         clientPlayNetworkHandler2 = this.clientPlayNetworkHandler;
         this.flag2 = true;
      }

      this.flush(text2);
   }

   private void checkStall(long l2) {
      if (l2 - this.longValue2 > 150000000L) {
         this.release("Client stalled; resume native movement");
      }

      this.longValue2 = l2;
   }

   private static void clearSession() {
      clientPlayerEntity2 = null;
      clientWorld2 = null;
      clientPlayNetworkHandler2 = null;
   }

   public static void reset() {
      clearSession();
   }

   public static boolean isSameSession(ClientPlayerEntity player2) {
      if (clientPlayerEntity2 == null) {
         return false;
      } else if (clientPlayerEntity2 == player2
         && getMc() != null
         && getMc().player == player2
         && getMc().world == clientWorld2
         && getMc().getNetworkHandler() == clientPlayNetworkHandler2) {
         clearSession();
         return true;
      } else {
         clearSession();
         return false;
      }
   }

   public static boolean interceptSend(ClientConnection clientConnection, Packet<?> packet4, ChannelFutureListener channelFutureListener, boolean flag6) {
      if (x != null && x.isEnabled()) {
         FakeLag fakeLag = x;
         MinecraftClient client2 = getMc();
         if (fakeLag == null || client2 == null || !client2.isOnThread() || !fakeLag.isRuntimeActive() || fakeLag.durationHistory.isRunning()) {
            return false;
         } else if (!fakeLag.isReady()) {
            fakeLag.flush("Player or world changed; retain live pong replies");
            return false;
         } else if (clientConnection != fakeLag.clientPlayNetworkHandler.getConnection()) {
            return false;
         } else {
            fakeLag.onSettingsChanged();
            long l3 = System.nanoTime();
            fakeLag.checkStall(l3);
            if (fakeLag.flag4 && packet4 instanceof PlayerMoveC2SPacket playerMoveC2SPacket && !playerMoveC2SPacket.isOnGround()) {
               fakeLag.intValue3 = 0;
            }

            if (!fakeLag.flag4 && fakeLag.intValue2 >= 2 && !fakeLag.flag2) {
               fakeLag.durationHistory.tick(l3, false, fakeLag::isConnected);
               if (fakeLag.durationHistory.size() == 0) {
                  fakeLag.intValue4 = 0;
               }

               int i5 = packet4 instanceof ClientTickEndC2SPacket || fakeLag.flag && packet4 instanceof CommonPongC2SPacket ? 1 : 0;
               if (!isExempt(packet4) && i5 == 0) {
                  if (isMovementPacket(packet4)) {
                     fakeLag.release("Interaction or state change");
                  }

                  return false;
               } else if (fakeLag.intValue == 0) {
                  return false;
               } else {
                  long l4 = fakeLag.longValue;
                  if (!fakeLag.durationHistory.schedule(l3, fakeLag.intValue * 1000000L, () -> {
                     if (packet4 instanceof PlayerMoveC2SPacket) {
                        fakeLag.intValue4 = Math.max(0, fakeLag.intValue4 - 1);
                     }

                     if (packet4 instanceof CommonPongC2SPacket || fakeLag.isReady() && (!(packet4 instanceof PlayerMoveC2SPacket) || l4 == fakeLag.longValue)) {
                        clientConnection.send(packet4, channelFutureListener, flag6);
                     }
                  })) {
                     fakeLag.release("Capacity reached; resume native movement");
                     return false;
                  } else {
                     if (packet4 instanceof PlayerMoveC2SPacket) {
                        fakeLag.intValue4++;
                        if (!fakeLag.flag3) {
                           fakeLag.flag3 = true;
                           ClientLog.info(
                              "FakeLag",
                              "Holding native movement at {} ms; input, sprint changes and airborne reports keep their original order",
                              fakeLag.intValue
                           );
                        }
                     }

                     return true;
                  }
               }
            } else {
               if (packet4 instanceof ClientTickEndC2SPacket && clientPlayerEntity2 == null) {
                  fakeLag.flag2 = false;
               }

               return false;
            }
         }
      } else {
         return false;
      }
   }

   public static void onCorrection(ClientPlayerEntity player3) {
      FakeLag fakeLag2 = x;
      if (fakeLag2 != null && fakeLag2.isRuntimeActive() && player3 == fakeLag2.clientPlayerEntity) {
         int i6 = !fakeLag2.flag4 ? 1 : 0;
         fakeLag2.flag4 = true;
         fakeLag2.intValue3 = 0;
         fakeLag2.intValue2 = 0;
         fakeLag2.release("Server position correction; discard rejected movement");
         fakeLag2.longValue2 = System.nanoTime();
         if (i6 != 0) {
            ClientLog.info(
               "FakeLag",
               "Server position correction at {} ms delay; enabled preference retained, native packets pass until {} stationary grounded ticks",
               fakeLag2.intValue,
               10
            );
         }
      }
   }
}
