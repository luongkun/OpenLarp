package com.larpclient.mixin;

import com.larpclient.CaretAnimator;
import com.larpclient.module.GUIAnimation;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.text.OrderedText;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({TextFieldWidget.class})
public abstract class TextFieldWidgetMixin {
   @Shadow
   private String text;
   @Shadow
   private int textX;
   @Unique
   private final CaretAnimator caretAnimator = new CaretAnimator();
   @Unique
   private int intValue;

   @Shadow
   public abstract int getInnerWidth();

   @Inject(
      method = {"renderWidget(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("HEAD")}
   )
   private void onRenderWidget(DrawContext context, int i, int i2, float f, CallbackInfo callbackInfo) {
      GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
      this.caretAnimator
         .update(this.text, System.nanoTime(), gUIAnimation != null && gUIAnimation.animatesChat() && MinecraftClient.getInstance().currentScreen instanceof ChatScreen);
   }

   @WrapOperation(
      method = {"renderWidget(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/widget/TextFieldWidget;format(Ljava/lang/String;I)Lnet/minecraft/text/OrderedText;"
      )}
   )
   private OrderedText wrapRenderWidget2(TextFieldWidget textFieldWidget, String text2, int i3, Operation<OrderedText> operation) {
      this.intValue = i3;
      return (OrderedText)operation.call(new Object[]{textFieldWidget, text2, i3});
   }

   @WrapOperation(
      method = {"renderWidget(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/DrawContext;drawText(Lnet/minecraft/client/font/TextRenderer;Lnet/minecraft/text/OrderedText;IIIZ)V"
      )}
   )
   private void wrapRenderWidget(DrawContext context2, TextRenderer textRenderer, OrderedText orderedText, int i4, int i5, int i6, boolean flag, Operation<Void> operation2) {
      if (!this.caretAnimator.isAnimating()) {
         operation2.call(new Object[]{context2, textRenderer, orderedText, i4, i5, i6, flag});
      } else {
         float[] fs = new float[]{0.0F};
         CaretAnimator.Blink blink = new CaretAnimator.Blink(this.intValue);
         TextFieldWidget textFieldWidget2 = (TextFieldWidget)((TextFieldWidget) (Object) this);
         context2.enableScissor(this.textX, textFieldWidget2.getY(), this.textX + this.getInnerWidth(), textFieldWidget2.getY() + textFieldWidget2.getHeight());

         try {
            orderedText.accept((arg3, arg2, arg) -> {
               int i7 = blink.next(arg);
               OrderedText orderedText2 = OrderedText.styled(arg, arg2);
               context2.getMatrices().pushMatrix();
               context2.getMatrices().translate(fs[0], (float)this.caretAnimator.offsetAt(i7));

               try {
                  operation2.call(new Object[]{context2, textRenderer, orderedText2, i4, i5, this.caretAnimator.animatedIndex(i6, i7), flag});
               } finally {
                  context2.getMatrices().popMatrix();
               }

               fs[0] += textRenderer.getTextHandler().getWidth(orderedText2);
               return true;
            });
         } finally {
            context2.disableScissor();
         }
      }
   }
}
