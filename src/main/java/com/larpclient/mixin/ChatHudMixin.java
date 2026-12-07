package com.larpclient.mixin;

import com.larpclient.DisplayAliasManager;
import java.util.List;
import net.minecraft.client.gui.hud.ChatHud;
import net.minecraft.client.gui.hud.ChatHudLine.Visible;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ChatHud.class})
public abstract class ChatHudMixin {
   @Shadow
   private int scrolledLines;
   @Shadow
   private boolean hasUnreadNewMessages;
   @Shadow
   @Final
   private List<Visible> visibleMessages;
   @Unique
   private long longValue = -1L;

   @Shadow
   private void refresh() {
      throw new AssertionError();
   }

   @Shadow
   public abstract int getVisibleLineCount();

   @Inject(
      method = {"tickRemovalQueueIfExists()V"},
      at = {@At("HEAD")}
   )
   private void onTickRemovalQueueIfExists(CallbackInfo callbackInfo) {
      if (this.longValue != DisplayAliasManager.getRevision()) {
         this.longValue = DisplayAliasManager.getRevision();
         int i = this.scrolledLines;
         boolean flag = this.hasUnreadNewMessages;
         this.refresh();
         this.scrolledLines = Math.max(0, Math.min(i, this.visibleMessages.size() - this.getVisibleLineCount()));
         this.hasUnreadNewMessages = flag;
      }
   }
}
