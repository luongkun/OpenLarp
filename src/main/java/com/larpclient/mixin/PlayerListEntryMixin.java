package com.larpclient.mixin;

import com.larpclient.DisplayAppearance;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.entity.player.SkinTextures;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({PlayerListEntry.class})
public class PlayerListEntryMixin {
   @Inject(
      method = {"getSkinTextures()Lnet/minecraft/entity/player/SkinTextures;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetSkinTextures(CallbackInfoReturnable<SkinTextures> callbackInfoReturnable) {
      callbackInfoReturnable.setReturnValue(DisplayAppearance.skinFor(((PlayerListEntry)((PlayerListEntry) (Object) this)).getProfile().id(), (SkinTextures)callbackInfoReturnable.getReturnValue()));
   }
}
