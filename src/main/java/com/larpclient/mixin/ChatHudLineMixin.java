package com.larpclient.mixin;

import com.larpclient.DisplayAliasManager;
import net.minecraft.client.gui.hud.ChatHudLine;
import net.minecraft.text.StringVisitable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({ChatHudLine.class})
public class ChatHudLineMixin {
   @ModifyArg(
      method = {"breakLines(Lnet/minecraft/client/font/TextRenderer;I)Ljava/util/List;"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/util/ChatMessages;breakRenderedChatMessageLines(Lnet/minecraft/text/StringVisitable;ILnet/minecraft/client/font/TextRenderer;)Ljava/util/List;"
      )},
      index = 0
   )
   private StringVisitable modifyArgBreakLines(StringVisitable stringVisitable) {
      return DisplayAliasManager.applyAliases(stringVisitable);
   }
}
