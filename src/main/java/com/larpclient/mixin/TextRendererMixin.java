package com.larpclient.mixin;

import com.larpclient.DisplayAliasManager;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.text.StringVisitable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({TextRenderer.class})
public class TextRendererMixin {
   @ModifyVariable(
      method = {"getWidth(Lnet/minecraft/text/StringVisitable;)I", "wrapLines(Lnet/minecraft/text/StringVisitable;I)Ljava/util/List;"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private StringVisitable modifyVarGetWidth(StringVisitable stringVisitable) {
      return DisplayAliasManager.applyAliases(stringVisitable);
   }
}
