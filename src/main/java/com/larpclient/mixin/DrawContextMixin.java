package com.larpclient.mixin;

import com.larpclient.DisplayAliasManager;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({DrawContext.class})
public class DrawContextMixin {
   @ModifyVariable(
      method = {"drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/Text;IIIZ)V"},
      at = {@At("HEAD")},
      argsOnly = true
   )
   private Text modifyVarDrawText(Text text2) {
      return DisplayAliasManager.applyAliasesText(text2);
   }
}
