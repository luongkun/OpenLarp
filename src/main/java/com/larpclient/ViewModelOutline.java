package com.larpclient;

import java.util.ArrayList;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.util.Window;
import net.minecraft.util.Hand;

public final class ViewModelOutline {
   private static final ChamsOutlineEffect CHAMS_OUTLINE_EFFECT = new ChamsOutlineEffect("ViewModel outline");
   private static Hand hand;
   private static Hand hand2;
   private static boolean flag;

   public static void setHands(Hand hand3, Hand hand4) {
      hand = hand3;
      hand2 = hand4;
   }

   private static boolean isActive() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      return ViewModelHandBounds.isActive() && client2.options.getPerspective().isFirstPerson() && !client2.options.hudHidden;
   }

   public static boolean prepare() {
      if (!isActive()) {
         close();
         return false;
      } else {
         flag = true;
         return CHAMS_OUTLINE_EFFECT.prepareHand();
      }
   }

   public static void render() {
      if (!isActive()) {
         close();
      } else {
         Window window = MinecraftClient.getInstance().getWindow();
         double d = (double)window.getFramebufferWidth() / Math.max(1, window.getScaledWidth());
         float f = (float)Math.max(2.0, d);
         int i = (int)Math.ceil(f * 2.0F) + 2;
         ArrayList list = new ArrayList(2);

         for (Hand hand5 : Hand.values()) {
            ViewModelHandBounds.HandRect handRect = ViewModelHandBounds.rectOf(hand5);
            if (handRect != null) {
               int i2 = hand5 == hand ? ColorMath.withAlpha(GuiTheme.intValue, 0.95) : (hand5 == hand2 ? -922746881 : 1627389951);
               list.add(
                  new ChamsOutlineEffect.Snapshot(
                     (int)Math.floor(handRect.x() * d) - i,
                     (int)Math.floor(handRect.y() * d) - i,
                     (int)Math.ceil(handRect.width() * d) + i * 2,
                     (int)Math.ceil(handRect.height() * d) + i * 2,
                     new GradientOutlineSettings.Snapshot(i2, i2, f, 1.0F, 0.0F, 1.0F, 0.0F, 0.0F, 0.0F, false)
                  )
               );
            }
         }

         CHAMS_OUTLINE_EFFECT.composite(list);
      }
   }

   public static void close() {
      if (flag) {
         flag = false;
         hand2 = null;
         hand = null;
         CHAMS_OUTLINE_EFFECT.close();
      }
   }

   private ViewModelOutline() {
   }
}
