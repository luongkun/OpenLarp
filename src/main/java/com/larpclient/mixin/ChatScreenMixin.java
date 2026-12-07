package com.larpclient.mixin;

import com.larpclient.ChatOverlayEditor;
import com.larpclient.ClientLog;
import com.larpclient.HudEditorController;
import com.larpclient.HudRenderer;
import java.util.List;
import net.minecraft.client.font.DrawnTextConsumer.ClickHandler;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatInputSuggestor;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ChatScreen.class})
public abstract class ChatScreenMixin extends Screen {
   @Shadow
   protected TextFieldWidget chatField;
   @Shadow
   private ChatInputSuggestor chatInputSuggestor;
   @Unique
   private final HudEditorController hudEditorController = new HudEditorController();
   @Unique
   private final ChatOverlayEditor chatOverlayEditor = new ChatOverlayEditor();
   @Unique
   private Object lock;

   protected ChatScreenMixin(Text text2) {
      super(text2);
   }

   @Unique
   private boolean isChatScreen() {
      return (Object) this.getClass() == ChatScreen.class && this.client.player != null && this.client.world != null;
   }

   @Unique
   private boolean isOverCommandSuggestion(double d, double d2) {
      if (!(d2 >= this.height - 14) && !this.chatField.isMouseOver(d, d2)) {
         if (this.chatInputSuggestor.window != null && this.chatInputSuggestor.window.area.contains((int)d, (int)d2)) {
            return true;
         } else {
            ClickHandler clickHandler = new ClickHandler(this.getTextRenderer(), (int)d, (int)d2).insert(true);
            this.client.inGameHud.getChatHud().render(clickHandler, this.height, this.client.inGameHud.getTicks(), true);
            return clickHandler.getStyle() != null;
         }
      } else {
         return true;
      }
   }

   @Inject(
      method = {"init()V"},
      at = {@At("HEAD")}
   )
   private void onInit2(CallbackInfo callbackInfo) {
      this.hudEditorController.finishDrag(this.client.isWindowFocused(), this.lock == null || this.lock == this.client.world);
      this.hudEditorController.cancel();
      this.chatOverlayEditor.cancel();
   }

   @Inject(
      method = {"init()V"},
      at = {@At("TAIL")}
   )
   private void onInit(CallbackInfo callbackInfo2) {
      this.lock = this.client.world;
      if (this.isChatScreen()) {
         ClientLog.debug("HUD editor", "Chat mouse editing ready");
      }
   }

   @Inject(
      method = {"mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onMouseClicked(Click click, boolean flag, CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      this.hudEditorController.finishDrag(this.client.isWindowFocused(), this.lock == this.client.world);
      if (!this.isChatScreen() || !this.hudEditorController.isDragging() && !this.chatOverlayEditor.isDragging()) {
         if (this.isChatScreen() && this.isOverCommandSuggestion(click.x(), click.y())) {
            this.hudEditorController.closeSettings();
            this.chatOverlayEditor.endDrag();
         }
      } else {
         callbackInfoReturnable.setReturnValue(true);
      }
   }

   @Inject(
      method = {"mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onMouseClicked2(Click click2, boolean flag2, CallbackInfoReturnable<Boolean> callbackInfoReturnable2) {
      if (!(Boolean)callbackInfoReturnable2.getReturnValue() && this.isChatScreen() && this.client.isWindowFocused()) {
         List list = HudRenderer.currentBounds();
         boolean flag3 = this.isOverCommandSuggestion(click2.x(), click2.y());
         if (!flag3
            && !this.hudEditorController.mouseReleased(click2.x(), click2.y(), this.width, this.height, list)
            && this.chatOverlayEditor.mouseScrolled(click2.x(), click2.y(), click2.button())) {
            this.hudEditorController.setHovered(null);
            callbackInfoReturnable2.setReturnValue(true);
         } else {
            this.chatOverlayEditor.endDrag();
            if (this.hudEditorController.mouseClicked(click2.x(), click2.y(), click2.button(), this.width, this.height, list, flag3)) {
               callbackInfoReturnable2.setReturnValue(true);
            }
         }
      }
   }

   @Override
   public boolean mouseDragged(Click click3, double d3, double d4) {
      this.hudEditorController.finishDrag(this.client.isWindowFocused(), this.lock == this.client.world);
      if (this.isChatScreen() && this.chatOverlayEditor.mouseClicked(click3.x(), click3.y(), click3.button())) {
         return true;
      } else {
         return this.isChatScreen()
               && this.hudEditorController.mouseDragged(click3.x(), click3.y(), click3.button(), this.width, this.height, this.client.isAltPressed())
            ? true
            : super.mouseDragged(click3, d3, d4);
      }
   }

   @Override
   public boolean mouseReleased(Click click4) {
      this.hudEditorController.finishDrag(this.client.isWindowFocused(), this.lock == this.client.world);
      if (this.isChatScreen() && this.chatOverlayEditor.mouseReleased(click4.button())) {
         return true;
      } else {
         return this.isChatScreen() && this.hudEditorController.keyPressed(click4.button()) ? true : super.mouseReleased(click4);
      }
   }

   @Inject(
      method = {"mouseScrolled(DDDD)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onMouseScrolled(double d5, double d6, double d7, double d8, CallbackInfoReturnable<Boolean> callbackInfoReturnable3) {
      if (this.isChatScreen() && this.client.isWindowFocused()) {
         boolean flag4 = this.isOverCommandSuggestion(d5, d6);
         if (this.hudEditorController.mouseScrolled(d5, d6, d8, flag4)
            || !flag4
               && !this.hudEditorController.mouseReleased(d5, d6, this.width, this.height, HudRenderer.currentBounds())
               && this.chatOverlayEditor.mouseDragged(d5, d6, d8)) {
            callbackInfoReturnable3.setReturnValue(true);
         }
      }
   }

   @Inject(
      method = {"keyPressed(Lnet/minecraft/client/input/KeyInput;)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onKeyPressed(KeyInput keyInput, CallbackInfoReturnable<Boolean> callbackInfoReturnable4) {
      if (this.isChatScreen() && this.client.isWindowFocused() && this.hudEditorController.charTyped(keyInput.key())) {
         callbackInfoReturnable4.setReturnValue(true);
      }
   }

   @Override
   public boolean charTyped(CharInput charInput) {
      return this.isChatScreen() && this.client.isWindowFocused() && this.hudEditorController.keyReleased(charInput.codepoint()) ? true : super.charTyped(charInput);
   }

   @Override
   public void tick() {
      super.tick();
      this.hudEditorController.finishDrag(this.client.isWindowFocused(), this.lock == this.client.world);
      this.chatOverlayEditor.onChatToggled(this.client.isWindowFocused());
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("HEAD")}
   )
   private void onRender(DrawContext context, int i, int i2, float f, CallbackInfo callbackInfo3) {
      this.hudEditorController.finishDrag(this.client.isWindowFocused(), this.lock == this.client.world);
      if (this.isChatScreen() && this.client.isWindowFocused()) {
         context.createNewRootLayer();
         boolean flag5 = this.isOverCommandSuggestion(i, i2);
         this.chatOverlayEditor
            .render(context, i, i2, flag5 || this.hudEditorController.mouseReleased(i, i2, this.width, this.height, HudRenderer.currentBounds()));
         this.hudEditorController.render(context, i, i2, this.width, this.height, flag5);
         context.createNewRootLayer();
      }
   }

   @Inject(
      method = {"removed()V"},
      at = {@At("HEAD")}
   )
   private void onRemoved(CallbackInfo callbackInfo4) {
      this.hudEditorController.finishDrag(true, true);
      this.hudEditorController.cancel();
      this.chatOverlayEditor.cancel();
   }
}
