package com.larpclient.mixin;

import com.larpclient.DisplayAppearance;
import com.larpclient.module.Capes;
import com.larpclient.module.SkinChanger;
import java.util.UUID;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({AbstractClientPlayerEntity.class})
public class AbstractClientPlayerEntityMixin {
   @Inject(
      method = {"getSkin()Lnet/minecraft/entity/player/SkinTextures;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetSkin(CallbackInfoReturnable<SkinTextures> callbackInfoReturnable) {
      UUID uuid = ((AbstractClientPlayerEntity)((AbstractClientPlayerEntity) (Object) this)).getUuid();
      SkinTextures skinTextures = DisplayAppearance.skinFor(uuid, (SkinTextures)callbackInfoReturnable.getReturnValue());
      SkinChanger skinChanger = SkinChanger.getY();
      if (skinChanger != null) {
         skinTextures = skinChanger.skinFor(uuid, skinTextures);
      }

      Capes capes = Capes.getCapes();
      callbackInfoReturnable.setReturnValue(capes == null ? skinTextures : capes.skinFor(uuid, skinTextures));
   }
}
