package com.larpclient.mixin;

import net.minecraft.client.option.GameOptions;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;
import org.spongepowered.asm.mixin.injection.Slice;

@Mixin({GameOptions.class})
public abstract class GameOptionsMixin {
   @ModifyArg(
      method = {"<init>"},
      slice = {@Slice(
         from = @At(
            value = "CONSTANT",
            args = {"stringValue=options.guiScale"}
         ),
         to = @At(
            value = "FIELD",
            target = "Lnet/minecraft/client/option/GameOptions;guiScale:Lnet/minecraft/client/option/SimpleOption;"
         )
      )},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/option/SimpleOption;<init>(Ljava/lang/String;Lnet/minecraft/client/option/SimpleOption$TooltipFactory;Lnet/minecraft/client/option/SimpleOption$ValueTextGetter;Lnet/minecraft/client/option/SimpleOption$Callbacks;Ljava/lang/Object;Ljava/util/function/Consumer;)V"
      )},
      index = 4,
      require = 1,
      allow = 1
   )
   private Object modifyArgInit(Object obj) {
      return 2;
   }
}
