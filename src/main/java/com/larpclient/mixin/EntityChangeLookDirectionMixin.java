package com.larpclient.mixin;

import com.larpclient.ViewController;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.Entity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Entity.class})
public class EntityChangeLookDirectionMixin {
   @Inject(
      method = {"changeLookDirection(DD)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onChangeLookDirection(double d, double d2, CallbackInfo callbackInfo) {
      Entity entity2 = (Entity)((Entity) (Object) this);
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (ViewController.getOwner() != ViewController.Owner.NONE && entity2 == client2.player) {
         ViewController.rotateFreecam(d, d2);
         callbackInfo.cancel();
      }
   }
}
