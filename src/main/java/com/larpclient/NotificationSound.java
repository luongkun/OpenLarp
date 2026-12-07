package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.client.sound.SoundSystem.PlayResult;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

public final class NotificationSound {
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "notification");
   private static boolean flag;

   private NotificationSound() {
   }

   public static PositionedSoundInstance getPositionedSoundInstance() {
      return new PositionedSoundInstance(
         IDENTIFIER, SoundCategory.MASTER, 1.0F, 1.0F, SoundInstance.createRandom(), false, 0, AttenuationType.NONE, 0.0, 0.0, 0.0, true
      );
   }

   public static void play() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2 != null) {
         if (!client2.isOnThread()) {
            client2.execute(NotificationSound::play);
         } else if (!(client2.options.getSoundVolume(SoundCategory.MASTER) <= 0.0F)) {
            try {
               PlayResult playResult = client2.getSoundManager().play(getPositionedSoundInstance());
               if (!flag) {
                  flag = true;
                  ClientLog.info("ESP", "Notification sound uses Minecraft Master volume; playback={}", playResult);
               }
            } catch (RuntimeException e) {
               ClientLog.errorOnce("ESP", "Notification playback failed; alerts remain available, reload resources to retry", e);
            }
         }
      }
   }
}
