package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import com.larpclient.InteractionCoordinator;
import com.larpclient.KeybindNames;
import java.util.Set;
import java.util.function.BooleanSupplier;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.KeyBinding;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.EquipmentSlot;
import net.minecraft.entity.LivingEntity;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.Items;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket;
import net.minecraft.network.packet.c2s.play.ClientCommandC2SPacket.Mode;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;

public final class ElytraHelper extends Module {
   private final KeybindSetting z = this.addSetting(new KeybindSetting("Firework Key", "Hold this key to use hotbar fireworks while gliding", -1));
   private final BooleanSetting autoStart = this.addSetting(new BooleanSetting("Auto Start", "Start gliding when falling with an elytra equipped", true));
   private final BooleanSetting fastStart = this.addSetting(new BooleanSetting("Fast Start", "Use a firework on the first automatic takeoff", true));
   private final BooleanSetting y = this.addSetting(new BooleanSetting("Combat Relaunch", "Jump and relaunch when landing with an elytra equipped", true));
   private final NumberSetting relaunchDelay = this.addSetting(
      new NumberSetting("Relaunch Delay", "Delay after the relaunch jump in milliseconds", 175.0, 0.0, 1000.0, 25.0)
   );
   private final BooleanSetting relaunchFirework = this.addSetting(new BooleanSetting("Relaunch Firework", "Use a firework after the relaunch", true));
   private final BooleanSetting autoFirework = this.addSetting(new BooleanSetting("Auto Firework", "Use hotbar fireworks when flight speed drops", false));
   private final NumberSetting delay = this.addSetting(new NumberSetting("Delay", "Minimum time between fireworks in milliseconds", 650.0, 100.0, 2000.0, 25.0));
   private final BooleanSetting onlyWithTarget = this.addSetting(
      new BooleanSetting("Only With Target", "Automatic fireworks require the current Kill Aura target", false)
   );
   private final BooleanSetting onlyWhileGliding = this.addSetting(new BooleanSetting("Only While Gliding", "Automatic fireworks require active gliding", true));
   private ClientPlayerEntity clientPlayerEntity;
   private ClientWorld clientWorld;
   private KeyBinding keyBinding;
   private boolean flag;
   private long longValue;
   private long longValue2;
   private static boolean flag2;
   private int intValue;
   private int intValue2;
   private boolean flag3;
   private boolean flag4;
   private boolean flag5;
   private boolean flag6;

   public ElytraHelper() {
      super("ElytraHelper", "Automate elytra takeoff and fireworks", Category.MOVEMENT, -1);
      this.fastStart.visibleWhen(this.autoStart::getValue);
      this.relaunchDelay.visibleWhen(this.y::getValue);
      this.relaunchFirework.visibleWhen(this.y::getValue);
      this.delay.visibleWhen(this.autoFirework::getValue);
      this.onlyWithTarget.visibleWhen(this.autoFirework::getValue);
      this.onlyWhileGliding.visibleWhen(this.autoFirework::getValue);
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.SERVER_STATE_MODIFYING);
   }

   @Override
   public void onEnable() {
      this.tick();
      this.clientPlayerEntity = mc.player;
      this.clientWorld = mc.world;
      this.longValue = System.nanoTime();
   }

   @Override
   public void onDisable() {
      InteractionCoordinator.cancel(this);
      this.tick();
      this.clientPlayerEntity = null;
      this.clientWorld = null;
   }

   private void tick() {
      this.syncJump();
      this.intValue = 0;
      this.flag3 = false;
      this.flag4 = false;
      this.flag5 = false;
   }

   private void syncJump() {
      if (this.flag6 && this.keyBinding != null && this.keyBinding.isPressed() == this.flag) {
         this.keyBinding.setPressed(InputUtil.isKeyHeld(this.keyBinding));
      }

      this.flag6 = false;
      this.keyBinding = null;
   }

   private boolean canFly() {
      return this.isInGame()
         && mc.player == this.clientPlayerEntity
         && mc.world == this.clientWorld
         && InputUtil.canControl()
         && InteractionCoordinator.canAct()
         && !mc.player.getAbilities().flying
         && !mc.player.hasVehicle()
         && !mc.player.isTouchingWater()
         && !mc.player.isInLava()
         && mc.player.getEquippedStack(EquipmentSlot.CHEST).isOf(Items.ELYTRA)
         && !this.isAutopilotActive();
   }

   private boolean isAutopilotActive() {
      AirStuck airStuck = AirStuck.getAirStuck();
      ElytraMotion elytraMotion = ElytraMotion.getElytraMotion();
      return airStuck != null && airStuck.isFrozen() || elytraMotion != null && elytraMotion.isActive();
   }

   @Override
   public void onTick() {
      if (!this.canFly()) {
         InteractionCoordinator.cancel(this);
         this.tick();
      } else {
         long l = System.nanoTime();
         if (this.intValue != 0) {
            if (mc.player.age > this.intValue2) {
               InteractionCoordinator.cancel(this);
               this.tick();
               ClientLog.debug("ElytraHelper", "Takeoff timed out; released jump input");
            } else if (this.intValue == 1) {
               if (mc.player.isOnGround()) {
                  this.tick();
                  return;
               }

               InteractionCoordinator.submit(this, () -> {
                  if (this.intValue == 1 && this.canFly() && !mc.player.isOnGround()) {
                     startFlying();
                     this.setJump(true);
                     this.intValue = 2;
                     if (this.flag5) {
                        useFirework(() -> this.longValue = System.nanoTime());
                     }

                     ClientLog.debug("ElytraHelper", "Takeoff requested; firework={}", this.flag5);
                  }
               }, () -> this.intValue == 1 && this.canFly() && !mc.player.isOnGround());
            } else {
               this.syncJump();
               this.intValue = 0;
               this.flag5 = false;
            }
         } else if (mc.player.isOnGround()) {
            this.flag3 = false;
            if (this.y.getValue() && !this.flag4) {
               mc.player.jump();
               this.longValue2 = l;
               this.flag4 = true;
               ClientLog.debug("ElytraHelper", "Relaunch jump; waiting {} ms", this.relaunchDelay.getValue());
            }
         } else {
            if (this.flag4 && !this.y.getValue()) {
               this.flag4 = false;
            }

            if (this.flag4) {
               if (l - this.longValue2 >= (long)(this.relaunchDelay.getValue() * 1000000.0)) {
                  this.holdJump(this.relaunchFirework.getValue());
                  this.flag4 = false;
                  this.flag3 = true;
               }
            } else if (this.autoStart.getValue() && !mc.player.isGliding() && mc.player.fallDistance > 0.0) {
               this.holdJump(this.fastStart.getValue() && !this.flag3);
               this.flag3 = true;
            } else {
               int i = mc.player.isGliding() && KeybindNames.isPressed(mc.getWindow().getHandle(), this.z.getValue()) ? 1 : 0;
               if (i != 0 && l - this.longValue >= 180000000L) {
                  queueFirework(
                     this,
                     () -> this.canFly() && mc.player.isGliding() && KeybindNames.isPressed(mc.getWindow().getHandle(), this.z.getValue()),
                     () -> this.longValue = System.nanoTime()
                  );
               } else if (this.autoFirework.getValue() && this.isTargetEscaping() && l - this.longValue >= (long)(this.delay.getValue() * 1000000.0)) {
                  queueFirework(this, () -> this.canFly() && this.isTargetEscaping(), () -> this.longValue = System.nanoTime());
               }
            }
         }
      }
   }

   private void setJump(boolean flag7) {
      this.keyBinding = mc.options.jumpKey;
      this.keyBinding.setPressed(flag7);
      this.flag = flag7;
      this.flag6 = true;
   }

   private void holdJump(boolean flag8) {
      this.setJump(false);
      this.flag5 = flag8;
      this.intValue = 1;
      this.intValue2 = mc.player.age + 3;
   }

   private boolean isTargetEscaping() {
      if (this.onlyWhileGliding.getValue() && !mc.player.isGliding()) {
         return false;
      } else {
         LivingEntity living = getLivingEntity();
         if (this.onlyWithTarget.getValue() && living == null) {
            return false;
         } else {
            double d = mc.player.getVelocity().horizontalLength() * 20.0;
            return living == null ? d <= 22.0 : !(mc.player.distanceTo(living) < 5.0F) || !(d > living.getVelocity().horizontalLength() * 20.0 * 0.9);
         }
      }
   }

   static LivingEntity getLivingEntity() {
      Aura aura = Aura.getAura();
      LivingEntity living2 = aura == null ? null : aura.getLivingEntity();
      return living2 != null && living2.isAlive() && !living2.isRemoved() && living2.getEntityWorld() == getMc().world ? living2 : null;
   }

   static void startFlying() {
      getMc().player.startGliding();
      getMc().player.networkHandler.sendPacket(new ClientCommandC2SPacket(getMc().player, Mode.START_FALL_FLYING));
   }

   static void queueFirework(Module module2, BooleanSupplier condition, Runnable task) {
      InteractionCoordinator.submit(module2, () -> useFirework(task), condition);
   }

   static void useFirework(Runnable task2) {
      MinecraftClient client2 = getMc();
      if (InteractionCoordinator.canAct() && !client2.player.isUsingItem()) {
         PlayerInventory playerInventory = client2.player.getInventory();
         int i2 = -1;

         for (int i3 = 0; i3 < 9; i3++) {
            if (playerInventory.getStack(i3).isOf(Items.FIREWORK_ROCKET)) {
               i2 = i3;
               break;
            }
         }

         if (i2 < 0) {
            if (!flag2) {
               ClientLog.debug("ElytraHelper", "Firework unavailable in hotbar");
            }

            flag2 = true;
         } else {
            flag2 = false;
            int i4 = playerInventory.getSelectedSlot();
            playerInventory.setSelectedSlot(i2);

            try {
               ActionResult actionResult = client2.interactionManager.interactItem(client2.player, Hand.MAIN_HAND);
               if (actionResult.isAccepted()) {
                  client2.player.swingHand(Hand.MAIN_HAND);
                  task2.run();
               }
            } finally {
               playerInventory.setSelectedSlot(i4);
            }
         }
      }
   }

   @Override
   public String getStatus() {
      return this.intValue != 0 ? "Takeoff" : (this.flag4 ? "Relaunch" : "");
   }
}
