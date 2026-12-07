package com.larpclient.mixin;

import com.larpclient.TextDrawing;
import net.minecraft.client.font.FontManager;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({FontManager.class})
public class FontManagerMixin {
   @Inject(
      method = {"reload(Lnet/minecraft/client/font/FontManager$ProviderIndex;Lnet/minecraft/util/profiler/Profiler;)V", "setActiveFilters(Lnet/minecraft/client/option/GameOptions;)V"},
      at = {@At("TAIL")}
   )
   private void onReload(CallbackInfo callbackInfo) {
      TextDrawing.invalidate();
   }
}
