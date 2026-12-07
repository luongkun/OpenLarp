package com.larpclient;

import com.larpclient.module.HandChams;
import net.minecraft.client.MinecraftClient;

public final class HandChamsRenderer {
   private static final ChamsOutlineEffect CHAMS_OUTLINE_EFFECT = new ChamsOutlineEffect("HandChams");
   private static GradientOutlineSettings.Snapshot snapshot;
   private static Object lock;
   private static Object lock2;

   public static boolean isActive() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      HandChams handChams = HandChams.getHandChams();
      return handChams != null
         && handChams.isRuntimeActive()
         && client2.world != null
         && client2.player != null
         && client2.options.getPerspective().isFirstPerson()
         && !client2.options.hudHidden
         && !client2.player.isSleeping()
         && !client2.player.isSpectator();
   }

   public static boolean prepare() {
      if (!isActive()) {
         close();
         return false;
      } else {
         MinecraftClient client3 = MinecraftClient.getInstance();
         if (lock != client3.world || lock2 != client3.player) {
            close();
         }

         lock = client3.world;
         lock2 = client3.player;
         snapshot = HandChams.getHandChams().gradientOutlineSettings.snapshot(false);
         if (CHAMS_OUTLINE_EFFECT.prepareHand()) {
            return true;
         } else {
            snapshot = null;
            return false;
         }
      }
   }

   public static void render() {
      if (snapshot != null) {
         if (isActive() && lock == MinecraftClient.getInstance().world && lock2 == MinecraftClient.getInstance().player) {
            GradientOutlineSettings.Snapshot snapshot2 = snapshot;
            snapshot = null;
            CHAMS_OUTLINE_EFFECT.renderHand(snapshot2);
         } else {
            close();
         }
      }
   }

   public static void renderMask() {
      if (!isActive() || lock != null && (lock != MinecraftClient.getInstance().world || lock2 != MinecraftClient.getInstance().player)) {
         close();
      }
   }

   public static void close() {
      snapshot = null;
      lock2 = null;
      lock = null;
      CHAMS_OUTLINE_EFFECT.close();
   }

   private HandChamsRenderer() {
   }
}
