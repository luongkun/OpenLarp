package com.larpclient.mixin;

import com.larpclient.CombatState;
import com.larpclient.InteractionCoordinator;
import com.larpclient.LarpClient;
import com.larpclient.MovementInput;
import com.larpclient.module.Aura;
import com.larpclient.module.AutoSprint;
import com.larpclient.module.GrimSpeed;
import com.larpclient.module.Mace;
import com.larpclient.module.TargetStrafe;
import com.larpclient.module.WTap;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.util.math.Vec2f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerEntity.class})
public class ClientPlayerEntityTickMovementMixin {
   @Inject(
      method = {"tickMovement()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/input/Input;tick()V",
         shift = Shift.AFTER
      )}
   )
   private void onTickMovement(CallbackInfo callbackInfo) {
      ClientPlayerEntity player = (ClientPlayerEntity)((ClientPlayerEntity) (Object) this);
      player.input.playerInput = AutoSprint.applySprint(player, player.input.playerInput);
      player.input.playerInput = Aura.applySprint(player, player.input.playerInput);
      player.input.playerInput = TargetStrafe.applyInput(player, player.input.playerInput);
      player.input.playerInput = GrimSpeed.applyInput(player, player.input.playerInput);
      player.input.playerInput = WTap.applyInput(player, player.input.playerInput);
      player.input.playerInput = Mace.applySprint(player, player.input.playerInput);
      player.input.playerInput = MovementInput.strafeInput(player, player.input.playerInput);
      if (Mace.isAimActive() || Aura.isRunning()) {
         player.input.playerInput = CombatState.withoutMovement(player.input.playerInput);
      }

      Aura.applyMovementFix(player, "input-final");
   }

   @Inject(
      method = {"canStartSprinting()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onCanStartSprinting(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (WTap.isActive() || Mace.isAimActive() || Aura.isRunning()) {
         callbackInfoReturnable.setReturnValue(false);
      }
   }

   @Inject(
      method = {"tick()V"},
      at = {@At("HEAD")}
   )
   private void onTick(CallbackInfo callbackInfo2) {
      if (LarpClient.getInstance() != null && LarpClient.getInstance().getModuleManager() != null) {
         LarpClient.getInstance().getModuleManager().refresh();
      }
   }

   @Inject(
      method = {"tick()V"},
      at = {@At("RETURN")}
   )
   private void onTick3(CallbackInfo callbackInfo3) {
      Aura.applyMovementFix((ClientPlayerEntity)((ClientPlayerEntity) (Object) this), "tick-end");
   }

   @Inject(
      method = {"applyMovementSpeedFactors(Lnet/minecraft/util/math/Vec2f;)Lnet/minecraft/util/math/Vec2f;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onApplyMovementSpeedFactors(Vec2f vec2f, CallbackInfoReturnable<Vec2f> callbackInfoReturnable2) {
      callbackInfoReturnable2.setReturnValue(MovementInput.movementVector((Vec2f)callbackInfoReturnable2.getReturnValue()));
   }

   @Inject(
      method = {"tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/network/AbstractClientPlayerEntity;tick()V"
      )}
   )
   private void onTick2(CallbackInfo callbackInfo4) {
      InteractionCoordinator.tick();
      InteractionCoordinator.process();
   }
}
