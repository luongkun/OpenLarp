package com.larpclient.mixin;

import com.larpclient.SelfCometsRenderer;
import com.larpclient.module.AimAssist;
import com.larpclient.module.GrimSpeed;
import com.larpclient.module.Speed;
import com.larpclient.module.TargetStrafe;
import com.larpclient.module.WTap;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class})
public class EntityMixin {
   @Inject(
      method = {"updatePosition(DDD)V", "refreshPositionAndAngles(DDDFF)V", "setPosition(Lnet/minecraft/entity/EntityPosition;Lnet/minecraft/entity/EntityPosition;Ljava/util/Set;)V"},
      at = {@At("RETURN")}
   )
   private void onUpdatePosition(CallbackInfo callbackInfo) {
      if ((Object) this instanceof ClientPlayerEntity player) {
         Speed.onCorrection(player);
         TargetStrafe.onCorrection(player);
         GrimSpeed.onCorrection(player);
         AimAssist.reset(player);
         WTap.onCorrection(player);
         SelfCometsRenderer.clear();
      }
   }
}
