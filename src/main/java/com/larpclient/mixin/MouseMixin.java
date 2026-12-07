package com.larpclient.mixin;

import com.larpclient.ContainerScaleAccess;
import com.larpclient.GuiWarp;
import com.larpclient.MenuPopupAnimation;
import com.larpclient.MenuPopupHost;
import com.larpclient.module.GUIAnimation;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.Mouse;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArgs;
import org.spongepowered.asm.mixin.injection.invoke.arg.Args;

@Mixin({Mouse.class})
public abstract class MouseMixin {
   @Unique
   private static float containerScale() {
      Screen screen2 = MinecraftClient.getInstance().currentScreen;
      return screen2 instanceof HandledScreen && screen2 instanceof ContainerScaleAccess containerScaleAccess ? containerScaleAccess.larpContainerScale() : 1.0F;
   }

   @Unique
   private static double[] warpMouse(double d, double d2) {
      Screen screen3 = MinecraftClient.getInstance().currentScreen;
      if (screen3 == null) {
         return new double[]{d, d2};
      } else {
         GuiWarp.Warp warp = GuiWarp.activeWarp(screen3);
         if (warp != null) {
            double[] ds = warp.inverse(d, d2);
            d = ds[0];
            d2 = ds[1];
         }

         MenuPopupAnimation.PopupFrame popupFrame = MenuPopupHost.frameFor(screen3);
         d = popupFrame.localX(d, screen3.width / 2.0);
         d2 = popupFrame.localY(d2, screen3.height / 2.0);
         GUIAnimation gUIAnimation = GUIAnimation.getGUIAnimation();
         return gUIAnimation == null
            ? new double[]{d, d2}
            : new double[]{gUIAnimation.approach(d, screen3.width / 2.0, containerScale()), gUIAnimation.approach(d2, screen3.height / 2.0, containerScale())};
      }
   }

   @Unique
   private static Click warpClick(Click click) {
      double[] ds2 = warpMouse(click.x(), click.y());
      return new Click(ds2[0], ds2[1], click.buttonInfo());
   }

   @ModifyArgs(
      method = {"onMouseButton(JLnet/minecraft/client/input/MouseInput;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screen/Screen;mouseClicked(Lnet/minecraft/client/gui/Click;Z)Z"
      )}
   )
   private void modifyArgsOnMouseButton(Args args) {
      args.set(0, warpClick((Click)args.get(0)));
   }

   @ModifyArgs(
      method = {"onMouseButton(JLnet/minecraft/client/input/MouseInput;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screen/Screen;mouseReleased(Lnet/minecraft/client/gui/Click;)Z"
      )}
   )
   private void modifyArgsOnMouseButton2(Args args2) {
      args2.set(0, warpClick((Click)args2.get(0)));
   }

   @ModifyArgs(
      method = {"tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screen/Screen;mouseDragged(Lnet/minecraft/client/gui/Click;DD)Z"
      )}
   )
   private void modifyArgsTick2(Args args3) {
      Click click2 = (Click)args3.get(0);
      double d3 = (Double)args3.get(1);
      double d4 = (Double)args3.get(2);
      double[] ds3 = warpMouse(click2.x() - d3, click2.y() - d4);
      double[] ds4 = warpMouse(click2.x(), click2.y());
      args3.set(0, warpClick(click2));
      args3.set(1, ds4[0] - ds3[0]);
      args3.set(2, ds4[1] - ds3[1]);
   }

   @ModifyArgs(
      method = {"tick()V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screen/Screen;mouseMoved(DD)V"
      )}
   )
   private void modifyArgsTick(Args args4) {
      double[] ds5 = warpMouse((Double)args4.get(0), (Double)args4.get(1));
      args4.set(0, ds5[0]);
      args4.set(1, ds5[1]);
   }

   @ModifyArgs(
      method = {"onMouseScroll(JDD)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/screen/Screen;mouseScrolled(DDDD)Z"
      )}
   )
   private void modifyArgsOnMouseScroll(Args args5) {
      double[] ds6 = warpMouse((Double)args5.get(0), (Double)args5.get(1));
      args5.set(0, ds6[0]);
      args5.set(1, ds6[1]);
   }
}
