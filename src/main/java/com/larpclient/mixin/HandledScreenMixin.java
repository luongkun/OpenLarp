package com.larpclient.mixin;

import com.larpclient.module.GUIAnimation;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import net.minecraft.screen.slot.Slot;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HandledScreen.class})
public abstract class HandledScreenMixin {
   @Shadow
   protected Slot focusedSlot;
   @Unique
   private boolean flag;

   @Inject(
      method = {"drawSlot(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/screen/slot/Slot;II)V"},
      at = {@At("HEAD")}
   )
   private void onDrawSlot2(DrawContext context, Slot slot2, int i, int i2, CallbackInfo callbackInfo) {
      GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
      this.flag = gUIAnimation != null && gUIAnimation.animatesItems();
      if (this.flag) {
         float f = gUIAnimation.slotScale(slot2, slot2 == this.focusedSlot && slot2.isEnabled());
         context.getMatrices().pushMatrix();
         context.getMatrices().translate(slot2.x + 8.0F, slot2.y + 8.0F);
         context.getMatrices().scale(f, f);
         context.getMatrices().translate(-slot2.x - 8.0F, -slot2.y - 8.0F);
      }
   }

   @Inject(
      method = {"drawSlot(Lnet/minecraft/client/gui/DrawContext;Lnet/minecraft/screen/slot/Slot;II)V"},
      at = {@At("RETURN")}
   )
   private void onDrawSlot(DrawContext context2, Slot slot3, int i3, int i4, CallbackInfo callbackInfo2) {
      if (this.flag) {
         context2.getMatrices().popMatrix();
         this.flag = false;
      }
   }
}
