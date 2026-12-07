package com.larpclient.mixin;

import com.larpclient.ContainerScaleAccess;
import com.larpclient.GuiWarp;
import com.larpclient.MenuPopupAnimation;
import com.larpclient.MenuPopupController;
import com.larpclient.MenuPopupHost;
import com.larpclient.module.GUIAnimation;
import com.larpclient.module.Module3DUI;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({Screen.class})
public abstract class ScreenInitMixin implements ContainerScaleAccess, MenuPopupHost {
   @Shadow
   public int width;
   @Shadow
   public int height;
   @Unique
   private long longValue;
   @Unique
   private float floatValue = 1.0F;
   @Unique
   private boolean flag;
   @Unique
   private boolean flag2;
   @Unique
   private MenuPopupController menuPopupController;
   @Unique
   private boolean flag3;

   @Override
   public void larpOpenMenuPopup() {
      this.menuPopupController = new MenuPopupController();
   }

   @Override
   public MenuPopupController larpMenuPopup() {
      return this.menuPopupController;
   }

   @Override
   public boolean larpDrawingMenuPopup() {
      return this.flag3;
   }

   @Inject(
      method = {"init(II)V"},
      at = {@At("TAIL")}
   )
   private void onInit(int i, int i2, CallbackInfo callbackInfo) {
      this.longValue = System.nanoTime();
      this.floatValue = 1.0F;
   }

   @Override
   public float larpContainerScale() {
      return this.floatValue;
   }

   @WrapMethod(
      method = {"renderWithTooltip(Lnet/minecraft/client/gui/DrawContext;IIF)V"}
   )
   private void wrapMethodRenderWithTooltip(DrawContext context, int i3, int i4, float f, Operation<Void> operation) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (this.menuPopupController != null && client2.world == null) {
         MenuPopupAnimation.PopupFrame popupFrame = this.menuPopupController
            .frame(System.nanoTime(), client2.getOverlay() == null && client2.isWindowFocused(), MenuPopupHost.isPanoramaEnabled());
         if (!this.menuPopupController.isOpen()) {
            context.getMatrices().pushMatrix();
            context.getMatrices().mul(popupFrame.matrix(this.width / 2.0, this.height / 2.0));
            this.flag3 = true;

            try {
               operation.call(new Object[]{context, (int)Math.round(popupFrame.localX(i3, this.width / 2.0)), (int)Math.round(popupFrame.localY(i4, this.height / 2.0)), f});
            } finally {
               this.flag3 = false;
               context.getMatrices().popMatrix();
            }

            return;
         }
      }

      GuiWarp.TiltWarp tiltWarp = Module3DUI.applyWarp((Screen)((Screen) (Object) this));
      if (tiltWarp == null) {
         this.wrapRender(context, i3, i4, f, operation);
      } else {
         context.createNewRootLayer();
         Module3DUI.drawBackdrop(context, this.width, this.height);
         MinecraftClient.getInstance().inGameHud.renderDeferredSubtitles();
         double[] ds = tiltWarp.inverse(i3, i4);

         try {
            GuiWarp.renderWarped(context, tiltWarp, true, () -> this.wrapRender(context, (int)Math.floor(ds[0]), (int)Math.floor(ds[1]), f, operation));
         } finally {
            context.createNewRootLayer();
            GuiWarp.setTilt(this.floatValue, this.width / 2.0, this.height / 2.0);
         }
      }
   }

   @Unique
   private void wrapRender(DrawContext context2, int i5, int i6, float f2, Operation<Void> operation2) {
      GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
      this.flag = (Object) this instanceof HandledScreen && gUIAnimation != null && gUIAnimation.animatesInventory();
      this.floatValue = this.flag ? gUIAnimation.openProgress(this.longValue) : 1.0F;
      if (!this.flag) {
         operation2.call(new Object[]{context2, i5, i6, f2});
      } else {
         context2.getMatrices().pushMatrix();
         this.applyTransition(context2, this.floatValue);
         int i7 = (int)Math.round(gUIAnimation.approach(i5, this.width / 2.0, this.floatValue));
         int i8 = (int)Math.round(gUIAnimation.approach(i6, this.height / 2.0, this.floatValue));

         try {
            operation2.call(new Object[]{context2, i7, i8, f2});
         } finally {
            context2.getMatrices().popMatrix();
            this.flag = false;
            this.flag2 = false;
         }
      }
   }

   @Unique
   private void applyTransition(DrawContext context3, float f3) {
      context3.getMatrices().translate(this.width / 2.0F, this.height / 2.0F);
      context3.getMatrices().scale(f3, f3);
      context3.getMatrices().translate(-this.width / 2.0F, -this.height / 2.0F);
   }

   @Inject(
      method = {"renderInGameBackground(Lnet/minecraft/client/gui/DrawContext;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRenderInGameBackground(DrawContext context4, CallbackInfo callbackInfo2) {
      if (GuiWarp.activeWarp(this) != null) {
         callbackInfo2.cancel();
      }
   }

   @Inject(
      method = {"renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("HEAD")}
   )
   private void onRenderBackground(DrawContext context5, int i9, int i10, float f4, CallbackInfo callbackInfo3) {
      this.flag2 = this.flag;
      if (this.flag2) {
         context5.getMatrices().pushMatrix();
         this.applyTransition(context5, 1.0F / this.floatValue);
      }
   }

   @Inject(
      method = {"renderBackground(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("RETURN")}
   )
   private void onRenderBackground2(DrawContext context6, int i11, int i12, float f5, CallbackInfo callbackInfo4) {
      if (this.flag2) {
         context6.getMatrices().popMatrix();
         this.flag2 = false;
      }
   }
}
