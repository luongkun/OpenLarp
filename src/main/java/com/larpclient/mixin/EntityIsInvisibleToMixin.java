package com.larpclient.mixin;

import com.larpclient.ViewController;
import com.larpclient.module.Freecam;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({Entity.class})
public abstract class EntityIsInvisibleToMixin {
   @Inject(
      method = {"isInvisibleTo(Lnet/minecraft/entity/player/PlayerEntity;)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onIsInvisibleTo(PlayerEntity player2, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (ViewController.isFreecam() && Freecam.isActive() && (Object) this == MinecraftClient.getInstance().player && player2 == (Object) this) {
         callbackInfoReturnable.setReturnValue(false);
      }
   }
}
