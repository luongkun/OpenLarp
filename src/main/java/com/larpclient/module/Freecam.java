package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.FreecamMotion;
import com.larpclient.KeybindNames;
import com.larpclient.SessionManager;
import com.larpclient.ViewController;
import com.larpclient.mixin.ClientPlayNetworkHandlerAccessor;
import com.larpclient.mixin.WorldRendererAccessor;
import java.util.Locale;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.world.ClientChunkManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.ChunkPos;
import net.minecraft.util.math.Vec2f;

public class Freecam extends Module {
   private final NumberSetting speed = this.addSetting(new NumberSetting("Speed", "Detached camera speed", 1.0, 0.1, 50.0, 0.1));
   private final NumberSetting vertical = this.addSetting(new NumberSetting("Vertical", "Vertical speed multiplier", 1.0, 0.2, 5.0, 0.05) {
      @Override
      public String getValueAsString() {
         return String.format(Locale.ROOT, "%.2f", this.getValue());
      }
   });
   private final BooleanSetting smooth = this.addSetting(new BooleanSetting("Smooth", "Use smooth half-speed camera travel", true));
   private final BooleanSetting body = this.addSetting(new BooleanSetting("Body", "Show your body from the detached camera", true));
   private final BooleanSetting hands = this.addSetting(new BooleanSetting("Hands", "Show first-person hands while detached", true));
   private final BooleanSetting keysMoveBody = this.addSetting(new BooleanSetting("Keys Move Body", "Also steer your body with movement keys", false));
   private final BooleanSetting keepWalking = this.addSetting(new BooleanSetting("Keep Walking", "Carry movement held when Freecam starts", true));
   private final BooleanSetting x = this.addSetting(new BooleanSetting("Scroll Speed", "Adjust camera speed with the mouse wheel", true));
   private final BooleanSetting resetScrollSpeed = this.addSetting(
      new BooleanSetting("Reset Scroll Speed", "Keep wheel changes temporary until Freecam ends", true)
   );
   private final NumberSetting chunks = this.addSetting(
      new NumberSetting("Chunks", "Client chunk-view radius, within server-provided terrain", 12.0, 2.0, 32.0, 1.0)
   );
   private final ModeSetting activation = this.addSetting(
      new ModeSetting("Activation", "Toggle the module key or keep it held to use Freecam", "Toggle", "Toggle", "Hold")
   );
   private final FreecamMotion freecamMotion = new FreecamMotion();
   private static Freecam freecam;
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;
   private FreecamMotion.ChunkWindow chunkWindow;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.CAMERA;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }

   public Freecam() {
      super("Freecam", "Explore with a detached camera", Category.PLAYER, -1);
      freecam = this;
      this.resetScrollSpeed.visibleWhen(this.x::getValue);
      this.speed.onChanged(arg -> this.freecamMotion.resetSpeed());
      this.keepWalking.onChanged(arg -> {
         if (!arg) {
            this.freecamMotion.resetInput();
         }
      });
      this.activation.onChanged(arg -> {
         if (this.isActivation() || this.flag3) {
            this.setEnabled(false);
         }
      });
   }

   public boolean isActivation() {
      return this.activation.is("Hold");
   }

   private boolean isKeyHeld() {
      return KeybindNames.isPressed(getMc().getWindow().getHandle(), this.getKeyBind());
   }

   public boolean onKeyPress() {
      if (this.isEnabled()) {
         if (this.isActivation() && this.isKeyHeld()) {
            this.flag3 = true;
            this.enable();
            return this.isEnabled();
         } else {
            return false;
         }
      } else {
         return false;
      }
   }

   @Override
   public void enable() {
      if (!this.isActivation() || this.flag3) {
         super.enable();
      }
   }

   @Override
   public void disable() {
      this.flag3 = false;
      super.disable();
   }

   @Override
   public void suspendForDisconnect() {
      if (this.isActivation()) {
         this.disable();
      } else {
         super.suspendForDisconnect();
      }
   }

   public static void checkHeld() {
      Freecam freecam2 = freecam;
      if (freecam2 != null && freecam2.isActivation() && freecam2.isEnabled()) {
         MinecraftClient client2 = getMc();
         if (client2 == null
            || client2.player == null
            || client2.world == null
            || !client2.player.isAlive()
            || client2.currentScreen != null
            || client2.getOverlay() != null
            || !client2.isWindowFocused()
            || !SessionManager.isAuthorized()
            || freecam2.clientPlayerEntity != null && (freecam2.clientPlayerEntity != client2.player || freecam2.clientWorld != client2.world)
            || !freecam2.isKeyHeld()) {
            freecam2.setEnabled(false);
         }
      }
   }

   @Override
   public void setKeyBind(int i) {
      if (this.isActivation() && i != this.getKeyBind()) {
         this.setEnabled(false);
      }

      super.setKeyBind(i);
   }

   @Override
   public void onEnable() {
      MinecraftClient client3 = getMc();
      this.clientPlayerEntity = client3.player;
      this.clientWorld = client3.world;
      ViewController.acquire(ViewController.Owner.FREECAM);
      this.freecamMotion
         .applyInput(
            FreecamMotion.merge(getPlayerInput(), this.clientPlayerEntity.input.playerInput), this.clientPlayerEntity.isSneaking(), this.keepWalking.getValue()
         );
      this.moveCamera(true);
      this.restoreFlight();
      this.loadChunks();
      ClientLog.info(
         "Freecam",
         "Detached camera acquired; activation={}, speed={}, smooth={}, carry={}, body keys={}",
         this.activation.getValue(),
         this.speed.getValue(),
         this.smooth.getValue(),
         this.keepWalking.getValue(),
         this.keysMoveBody.getValue()
      );
      ClientLog.debug("Freecam", "Terrain visibility starts from loaded columns in view, including across unloaded camera chunks");
   }

   @Override
   public void onDisable() {
      MinecraftClient client4 = getMc();

      try {
         if (this.clientWorld != null && this.clientPlayerEntity != null) {
            ChunkPos chunkPos = this.clientPlayerEntity.getChunkPos();
            this.clientWorld.getChunkManager().setChunkMapCenter(chunkPos.x, chunkPos.z);
            this.clientWorld.getChunkManager().updateLoadDistance(this.chunkRadius());
         }

         if (this.clientPlayerEntity == client4.player && this.clientWorld == client4.world && this.clientPlayerEntity != null && this.clientPlayerEntity.isAlive()) {
            if (this.flag && this.clientPlayerEntity.getAbilities().allowFlying && !this.clientPlayerEntity.getAbilities().flying) {
               this.clientPlayerEntity.getAbilities().flying = this.flag2;
            }

            this.clientPlayerEntity.input.playerInput = PlayerInput.DEFAULT;
         }
      } finally {
         this.flag3 = false;
         this.flag = false;
         this.clientPlayerEntity = null;
         this.clientWorld = null;
         this.chunkWindow = null;
         this.freecamMotion.reset();
         ViewController.tick(ViewController.Owner.FREECAM);
         if (client4.world != null) {
            ((WorldRendererAccessor)client4.worldRenderer).larpOcclusionGraph().scheduleTerrainUpdate();
         }

         ClientLog.info("Freecam", "Released camera, body input and chunk view");
      }
   }

   @Override
   public void onTick() {
      checkHeld();
      if (this.isRuntimeActive()) {
         ViewController.acquire(ViewController.Owner.FREECAM);
         this.moveCamera(false);
         this.restoreFlight();
         ViewController.moveFreecam(
            this.freecamMotion.scaleSpeed(this.speed.getValue(), this.resetScrollSpeed.getValue()), this.vertical.getValue(), this.smooth.getValue()
         );
         this.loadChunks();
      }
   }

   public static boolean isDetached() {
      return freecam != null && freecam.isEnabled() ? ViewController.isFreecam() : false;
   }

   public static boolean isActive() {
      return freecam != null && freecam.isEnabled() ? freecam != null && freecam.body.getValue() : false;
   }

   public static boolean isEnabledStatic() {
      return freecam != null && freecam.isEnabled() ? freecam != null && freecam.hands.getValue() : false;
   }

   public static PlayerInput filterInput(PlayerInput playerInput2) {
      if (freecam != null && freecam.isEnabled()) {
         Freecam freecam3 = freecam;
         MinecraftClient client5 = MinecraftClient.getInstance();
         return freecam3 != null && client5.currentScreen == null && client5.isWindowFocused()
            ? freecam3.freecamMotion.filterInput(playerInput2, freecam3.keysMoveBody.getValue())
            : PlayerInput.DEFAULT;
      } else {
         return playerInput2;
      }
   }

   public static PlayerInput getPlayerInput() {
      GameOptions gameOptions = MinecraftClient.getInstance().options;
      return new PlayerInput(
         gameOptions.forwardKey.isPressed(),
         gameOptions.backKey.isPressed(),
         gameOptions.leftKey.isPressed(),
         gameOptions.rightKey.isPressed(),
         gameOptions.jumpKey.isPressed(),
         gameOptions.sneakKey.isPressed(),
         gameOptions.sprintKey.isPressed()
      );
   }

   private void moveCamera(boolean flag4) {
      if (this.clientPlayerEntity != null) {
         this.freecamMotion
            .tick(
               FreecamMotion.merge(getPlayerInput(), this.clientPlayerEntity.input.playerInput),
               this.keepWalking.getValue(),
               this.keysMoveBody.getValue(),
               this.clientPlayerEntity.isSneaking(),
               new Vec2f(this.clientPlayerEntity.sidewaysSpeed, this.clientPlayerEntity.forwardSpeed),
               this.clientPlayerEntity.getVelocity(),
               this.clientPlayerEntity.getYaw(),
               flag4
            );
      }
   }

   private void restoreFlight() {
      if (this.clientPlayerEntity != null && this.clientPlayerEntity.getAbilities().allowFlying) {
         if (!this.flag) {
            this.flag2 = this.clientPlayerEntity.getAbilities().flying;
            this.flag = true;
         }

         this.clientPlayerEntity.getAbilities().flying = false;
      }
   }

   public static void clearHeld() {
      if (freecam != null) {
         freecam.flag = false;
      }
   }

   private void loadChunks() {
      if (this.clientWorld != null && this.clientPlayerEntity != null) {
         ChunkPos chunkPos2 = this.clientPlayerEntity.getChunkPos();
         FreecamMotion.ChunkWindow chunkWindow2 = FreecamMotion.chunkWindow(
            ViewController.cameraPos(1.0F), chunkPos2.x, chunkPos2.z, this.chunks.getValue().intValue(), this.chunkRadius()
         );
         ClientChunkManager clientChunkManager = this.clientWorld.getChunkManager();
         clientChunkManager.setChunkMapCenter(chunkWindow2.x(), chunkWindow2.z());
         clientChunkManager.updateLoadDistance(chunkWindow2.radius());
         if (!chunkWindow2.equals(this.chunkWindow)) {
            ((WorldRendererAccessor)getMc().worldRenderer).larpOcclusionGraph().scheduleTerrainUpdate();
            this.chunkWindow = chunkWindow2;
         }
      }
   }

   private int chunkRadius() {
      return this.clientPlayerEntity == null
         ? getMc().options.getClampedViewDistance()
         : ((ClientPlayNetworkHandlerAccessor)this.clientPlayerEntity.networkHandler).larpServerChunkRadius();
   }

   public static boolean onScroll(double d) {
      if (freecam != null && freecam.isEnabled()) {
         Freecam freecam4 = freecam;
         MinecraftClient client6 = MinecraftClient.getInstance();
         if (freecam4 != null
            && ViewController.isFreecam()
            && freecam4.x.getValue()
            && client6.currentScreen == null
            && client6.getOverlay() == null
            && client6.isWindowFocused()) {
            if (!freecam4.freecamMotion.shouldBoost(d, freecam4.speed.getValue(), freecam4.resetScrollSpeed.getValue())) {
               return false;
            } else {
               if (!freecam4.resetScrollSpeed.getValue()) {
                  freecam4.speed.setClampedValue(freecam4.speed.getValue() * (d > 0.0 ? 1.2 : 0.8333333333333334));
               }

               ClientLog.debug("Freecam", "Wheel camera speed={}", freecam4.freecamMotion.scaleSpeed(freecam4.speed.getValue(), freecam4.resetScrollSpeed.getValue()));
               return true;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
