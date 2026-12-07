package com.larpclient.mixin;

import com.larpclient.module.FastUse;
import net.minecraft.client.MinecraftClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.Constant;
import org.spongepowered.asm.mixin.injection.ModifyConstant;

@Mixin({MinecraftClient.class})
public class MinecraftClientDoItemUseMixin {
   @ModifyConstant(
      method = {"doItemUse()V"},
      constant = {@Constant(
         intValue = 4
      )},
      require = 1,
      allow = 1
   )
   private int modifyConstantDoItemUse(int i) {
      return FastUse.useDelay(i);
   }
}
