package com.larpclient.module;

import com.google.gson.JsonObject;
import com.larpclient.ClickScheduler;
import com.larpclient.ClientLog;
import com.larpclient.InputUtil;
import com.larpclient.InteractionCoordinator;
import com.larpclient.ViewController;
import java.util.List;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import java.util.function.Consumer;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.Entity;
import net.minecraft.util.hit.EntityHitResult;
import net.minecraft.util.hit.HitResult;
import net.minecraft.util.hit.HitResult.Type;

public final class AutoClicker extends Module {
   private static AutoClicker autoClicker;
   private final ModeSetting activation = this.addSetting(
      new ModeSetting("Activation", "Hold each attack/use bind, or click while the module is enabled", "Hold", "Hold", "Automatic")
   );
   private final BooleanSetting leftClick = this.addSetting(new BooleanSetting("Left Click", "Repeat attacks", true));
   private final BooleanSetting rightClick = this.addSetting(new BooleanSetting("Right Click", "Repeat item use and placement", false));
   private final NumberSetting cps = this.addSetting(new NumberSetting("CPS", "Maximum left clicks per second", 10.0, 1.0, 20.0, 1.0));
   private final NumberSetting rightCps = this.addSetting(new NumberSetting("Right CPS", "Maximum right clicks per second", 10.0, 1.0, 20.0, 1.0));
   private final BooleanSetting randomizeCps = this.addSetting(
      new BooleanSetting("Randomize CPS", "Choose a rate within each button's range after a click", false)
   );
   private final NumberSetting minCps = this.addSetting(new NumberSetting("Min CPS", "Minimum left rate, capped by CPS", 8.0, 1.0, 20.0, 1.0));
   private final NumberSetting x = this.addSetting(new NumberSetting("Min Right CPS", "Minimum right rate, capped by Right CPS", 8.0, 1.0, 20.0, 1.0));
   private final BooleanSetting onlyWeapon = this.addSetting(new BooleanSetting("Only Weapon", "Only click while holding a weapon", false));
   private final BooleanSetting waitCooldown = this.addSetting(new BooleanSetting("Wait Cooldown", "Wait for a fully charged attack", false));
   private final BooleanSetting onlyEntities = this.addSetting(
      new BooleanSetting("Only Entities", "Left clicks require an entity under your actual aim", false)
   );
   private final BooleanSetting breakBlocks = this.addSetting(new BooleanSetting("Break Blocks", "Keep native continuous mining while aiming at blocks", true));
   private final ClickScheduler y = new ClickScheduler();
   private final ClickScheduler clickScheduler = new ClickScheduler();
   private boolean flag;
   private boolean flag2;
   private String text = "Waiting for input";
   private long z;
   private int intValue;
   private int intValue2;

   public AutoClicker() {
      super("AutoClicker", "Customizable attack and use clicking", Category.COMBAT, -1);
      autoClicker = this;
      this.cps.visibleWhen(this.leftClick::getValue);
      this.rightCps.visibleWhen(this.rightClick::getValue);
      this.minCps.visibleWhen(() -> this.leftClick.getValue() && this.randomizeCps.getValue());
      this.x.visibleWhen(() -> this.rightClick.getValue() && this.randomizeCps.getValue());
      this.waitCooldown.visibleWhen(this.leftClick::getValue);
      this.onlyEntities.visibleWhen(this.leftClick::getValue);
      this.breakBlocks.visibleWhen(() -> this.leftClick.getValue() && !this.onlyEntities.getValue());

      for (Setting setting : this.getSettings()) {
         setting.onChanged(arg -> this.reset());
      }
   }

   public static AutoClicker getAutoClicker() {
      return autoClicker;
   }

   public static void migrate(JsonObject json) {
      if (!json.has("Right CPS") && json.has("CPS")) {
         json.add("Right CPS", json.get("CPS").deepCopy());
      }
   }

   @Override
   public Module.TickPhase getTickPhase() {
      return Module.TickPhase.INTENT;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.VANILLA_INPUT);
   }

   public List<Setting<?>> generalSettings() {
      return List.of(this.activation, this.leftClick, this.rightClick, this.onlyWeapon);
   }

   public List<Setting<?>> timingSettings() {
      return List.of(this.cps, this.rightCps, this.randomizeCps, this.minCps, this.x, this.waitCooldown);
   }

   public List<Setting<?>> getOnlyEntities() {
      return List.of(this.onlyEntities, this.breakBlocks);
   }

   private boolean isReady() {
      return this.isRuntimeActive()
         && this.isInGame()
         && mc.interactionManager != null
         && mc.player.isAlive()
         && !mc.player.isSpectator()
         && mc.isWindowFocused()
         && mc.currentScreen == null
         && mc.getOverlay() == null
         && (!this.onlyWeapon.getValue() || Reach.isHoldingMace());
   }

   public boolean canLeftClick() {
      return this.isEnabled()
         ? this.isReady() && this.leftClick.getValue() && !mc.player.getMainHandStack().contains(DataComponentTypes.PIERCING_WEAPON)
         : false;
   }

   public boolean isRightEnabled() {
      return this.isEnabled() ? this.isReady() && this.rightClick.getValue() : false;
   }

   public boolean isClicking() {
      return this.flag;
   }

   private boolean isAutomatic(boolean flag3) {
      return this.activation.is("Automatic") || (flag3 ? mc.options.useKey : mc.options.attackKey).isPressed();
   }

   private boolean isAuraActive() {
      return InputUtil.isModuleActive("Aura") || ViewController.getOwner() != ViewController.Owner.NONE;
   }

   private boolean canClick(boolean flag4) {
      return (flag4 ? this.isRightEnabled() : this.canLeftClick())
         && this.isAutomatic(flag4)
         && InteractionCoordinator.canAct()
         && !this.isAuraActive()
         && !mc.player.isUsingItem()
         && !mc.player.isRiding()
         && (flag4 || !mc.options.useKey.isPressed());
   }

   public boolean canRightClick() {
      return this.isEnabled()
         ? this.isRightEnabled() && this.activation.is("Automatic") && !this.isAuraActive() && InteractionCoordinator.canAct() && mc.player.isUsingItem()
         : false;
   }

   @Override
   public void onTick() {
      if (this.isReady() && InteractionCoordinator.canAct() && !this.isAuraActive()) {
         long l = System.nanoTime();
         this.text = mc.player.isUsingItem() ? "Using held item" : "Waiting for input";
         if (!this.canClick(false)) {
            this.y.reset();
         }

         if (!this.canClick(true)) {
            this.clickScheduler.reset();
         }

         int i = this.canClick(true) && this.clickScheduler.isDue(l) ? 1 : 0;
         if (i != 0 && this.flag2) {
            this.useItem();
         } else {
            byte b = 0;
            if (this.canClick(false) && this.y.isDue(l)) {
               HitResult hitResult = this.getHitResult();
               if (hitResult instanceof EntityHitResult entityHitResult2) {
                  if (this.waitCooldown.getValue() && !InteractionCoordinator.isCooldownReady()) {
                     this.text = "Waiting for attack cooldown";
                  } else {
                     Entity entity2 = entityHitResult2.getEntity();
                     InteractionCoordinator.queueAttackFull(
                        this,
                        entity2,
                        mc.player.getEntityInteractionRange(),
                        this.waitCooldown.getValue(),
                        () -> this.canClick(false) && this.getHitResult() instanceof EntityHitResult entityHitResult && entityHitResult.getEntity() == entity2,
                        1,
                        () -> this.click(false),
                        arg2 -> this.text = "Waiting: " + arg2
                     );
                     b = 1;
                  }
               } else if (hitResult.getType() == Type.MISS && !this.onlyEntities.getValue()) {
                  InteractionCoordinator.submit(
                     this,
                     () -> this.withHitResult(() -> {
                        mc.doAttack();
                        this.click(false);
                     }),
                     () -> this.canClick(false)
                        && !this.onlyEntities.getValue()
                        && this.getHitResult().getType() == Type.MISS
                        && (!this.waitCooldown.getValue() || InteractionCoordinator.isCooldownReady())
                  );
                  b = 1;
               }
            }

            if (i != 0 && b == 0) {
               this.useItem();
            }
         }
      } else {
         this.reset();
         this.text = "Paused: camera or input unavailable";
      }
   }

   private void useItem() {
      InteractionCoordinator.submit(this, () -> this.withHitResult(() -> {
         mc.doItemUse();
         this.click(true);
      }), () -> this.canClick(true));
   }

   public void tick(Consumer<Boolean> consumer, boolean flag5) {
      if (!this.canLeftClick()) {
         consumer.accept(flag5);
      } else {
         this.withHitResult(
            () -> {
               int i2 = this.canClick(false) && this.breakBlocks.getValue() && !this.onlyEntities.getValue() && mc.crosshairTarget.getType() == Type.BLOCK
                  ? 1
                  : 0;
               consumer.accept(i2 != 0);
               if (i2 != 0) {
                  this.text = "Mining";
               }
            }
         );
      }
   }

   private void withHitResult(Runnable task) {
      HitResult hitResult2 = mc.crosshairTarget;
      boolean flag6 = this.flag;
      mc.crosshairTarget = this.getHitResult();
      this.flag = true;

      try {
         task.run();
      } finally {
         mc.crosshairTarget = hitResult2;
         this.flag = flag6;
      }
   }

   private HitResult getHitResult() {
      return mc.player.getCrosshairTarget(1.0F, mc.player);
   }

   private void click(boolean flag7) {
      long l2 = System.nanoTime();
      double d = (flag7 ? this.rightCps : this.cps).getValue();
      double d2 = this.randomizeCps.getValue() ? (flag7 ? this.x : this.minCps).getValue() : d;
      (flag7 ? this.clickScheduler : this.y).schedule(l2, d2, d, ThreadLocalRandom.current().nextDouble());
      if (flag7) {
         this.intValue2++;
      } else {
         this.intValue++;
      }

      this.flag2 = !flag7;
      this.text = flag7 ? "Using" : "Clicking";
      if (l2 - this.z >= 1000000000L) {
         this.z = l2;
         ClientLog.debug("AutoClicker", "Native clicks: left={}, right={}; activation={}", this.intValue, this.intValue2, this.activation.getValue());
      }
   }

   private void reset() {
      this.y.reset();
      this.clickScheduler.reset();
      InteractionCoordinator.cancel(this);
   }

   @Override
   public void onEnable() {
      this.reset();
      this.intValue = this.intValue2 = 0;
      this.z = 0L;
      this.flag2 = false;
      this.text = "Waiting for input";
      ClientLog.debug(
         "AutoClicker",
         "Enabled: activation={}, left={} CPS, right={} CPS, cooldown={}",
         this.activation.getValue(),
         this.cps.getValue(),
         this.rightCps.getValue(),
         this.waitCooldown.getValue()
      );
   }

   @Override
   public void onDisable() {
      this.reset();
      this.text = "Waiting for input";
      ClientLog.debug("AutoClicker", "Released pending clicks and button timers");
   }

   @Override
   public String getStatus() {
      return this.text;
   }
}
