package com.larpclient.mixin;

import com.larpclient.VecUtil;
import com.larpclient.ViewController;
import com.larpclient.module.Aura;
import com.larpclient.module.AutoAnchor;
import com.larpclient.module.AutoCrystal;
import com.larpclient.module.AutoTrap;
import com.larpclient.module.AutoWeb;
import com.larpclient.module.GrimSpeed;
import com.larpclient.module.JumpFX;
import com.larpclient.module.Scaffold;
import com.larpclient.module.TargetStrafe;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({LivingEntity.class})
public class LivingEntityApplyMovementInputMixin {
   @ModifyArg(
      method = {"applyMovementInput(Lnet/minecraft/util/math/Vec3d;F)Lnet/minecraft/util/math/Vec3d;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;move(Lnet/minecraft/entity/MovementType;Lnet/minecraft/util/math/Vec3d;)V"
      )},
      index = 1
   )
   private Vec3d modifyArgApplyMovementInput(Vec3d vec) {
      return (Object) this instanceof ClientPlayerEntity player2 ? TargetStrafe.applyVelocity(player2, vec) : vec;
   }

   @Inject(
      method = {"tickMovement()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;tickCramming()V"
      )}
   )
   private void onTickMovement(CallbackInfo callbackInfo) {
      if ((Object) this instanceof ClientPlayerEntity player3) {
         GrimSpeed.tickSafely(player3);
      }
   }

   @ModifyVariable(
      method = {"turnHead(F)V"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private float modifyVarTurnHead(float f) {
      if ((Object) this != MinecraftClient.getInstance().player) {
         return f;
      } else {
         Scaffold scaffold = Scaffold.getScaffold();
         if (scaffold != null) {
            f = scaffold.headYaw(f);
         }

         AutoTrap autoTrap = AutoTrap.getAutoTrap();
         if (autoTrap != null) {
            f = autoTrap.headYaw(f);
         }

         AutoWeb autoWeb = AutoWeb.getAutoWeb();
         if (autoWeb != null) {
            f = autoWeb.headYaw(f);
         }

         AutoAnchor autoAnchor = AutoAnchor.getAutoAnchor();
         if (autoAnchor != null) {
            f = autoAnchor.headYaw(f);
         }

         AutoCrystal autoCrystal = AutoCrystal.getAutoCrystal();
         return autoCrystal == null ? f : autoCrystal.headYaw(f);
      }
   }

   @Inject(
      method = {"jump()V"},
      at = {@At("HEAD")}
   )
   private void onJump(CallbackInfo callbackInfo2) {
      if ((Object) this == MinecraftClient.getInstance().player) {
         Aura.applyMovementFix((ClientPlayerEntity)((ClientPlayerEntity) (Object) this), "jump-before");
         JumpFX jumpFX = JumpFX.getJumpFX();
         if (jumpFX != null) {
            jumpFX.detect();
         }
      }
   }

   @Inject(
      method = {"jump()V"},
      at = {@At("RETURN")}
   )
   private void onJump2(CallbackInfo callbackInfo3) {
      if ((Object) this == MinecraftClient.getInstance().player) {
         Aura.applyMovementFix((ClientPlayerEntity)((ClientPlayerEntity) (Object) this), "jump-after");
      }
   }

   @Redirect(
      method = {"jump()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;getYaw()F"
      )}
   )
   private float redirectJump(LivingEntity living) {
      return living == MinecraftClient.getInstance().player && ViewController.getOwner() == ViewController.Owner.SCAFFOLD
         ? ViewController.yawOffset()
         : living.getYaw();
   }

   @ModifyArgs(
      method = {"takeKnockback(DDD)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/LivingEntity;setVelocity(DDD)V"
      )}
   )
   private void modifyArgsTakeKnockback(Args args, double d, double d2, double d3) {
      if ((Object) this == MinecraftClient.getInstance().player) {
         Vec3d vec2 = ((LivingEntity)((LivingEntity) (Object) this)).getVelocity();
         Vec3d vec3 = new Vec3d((Double)args.get(0), (Double)args.get(1), (Double)args.get(2));
         Vec3d vec4 = vec2.add(VecUtil.applyKnockback(vec3.subtract(vec2), false));
         args.set(0, vec4.x);
         args.set(1, vec4.y);
         args.set(2, vec4.z);
      }
   }
}
