package com.larpclient.mixin;

import com.larpclient.module.AntiTrap;
import com.larpclient.module.IgnoreEntity;
import com.llamalad7.mixinextras.injector.ModifyExpressionValue;
import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({ClientPlayerEntity.class})
public class ClientPlayerEntityGetCrosshairTargetMixin {
   @ModifyExpressionValue(
      method = {"getCrosshairTarget(Lnet/minecraft/entity/Entity;DDF)Lnet/minecraft/util/hit/HitResult;"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/predicate/entity/EntityPredicates;CAN_HIT:Ljava/util/function/Predicate;"
      )}
   )
   private static Predicate<Entity> modifyValueGetCrosshairTarget2(Predicate<Entity> filter) {
      return !MinecraftClient.getInstance().options.useKey.isPressed()
         ? filter
         : filter.and(arg -> !AntiTrap.ignoresEntity(arg) && !IgnoreEntity.isIgnored(arg));
   }

   @ModifyExpressionValue(
      method = {"getCrosshairTarget(FLnet/minecraft/entity/Entity;)Lnet/minecraft/util/hit/HitResult;"},
      at = {@At(
         value = "FIELD",
         target = "Lnet/minecraft/predicate/entity/EntityPredicates;CAN_HIT:Ljava/util/function/Predicate;"
      )}
   )
   private Predicate<Entity> modifyValueGetCrosshairTarget(Predicate<Entity> filter2) {
      return modifyValueGetCrosshairTarget2(filter2);
   }
}
