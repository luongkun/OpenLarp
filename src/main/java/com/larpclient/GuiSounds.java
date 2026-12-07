package com.larpclient;

import com.larpclient.module.WorldMenu;
import java.util.Locale;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

public final class GuiSounds {
   private static long longValue;
   private static boolean flag;

   private GuiSounds() {
   }

   public static PositionedSoundInstance createSound(GuiSounds.Sound sound2) {
      return new PositionedSoundInstance(
         sound2.getIdentifier(), SoundCategory.MASTER, sound2.x, 1.0F, SoundInstance.createRandom(), false, 0, AttenuationType.NONE, 0.0, 0.0, 0.0, true
      );
   }

   public static void play(GuiSounds.Sound sound3) {
      if (sound3 != null) {
         MinecraftClient client2 = MinecraftClient.getInstance();
         if (client2 != null
            && client2.inGameHud != null
            && (ModuleSearchPanel.isGuiScreen(client2.currentScreen) || client2.currentScreen instanceof ChatScreen || WorldMenu.isActive())) {
            if (sound3 == GuiSounds.Sound.SLIDER) {
               long l = System.nanoTime();
               if (l - longValue < 40000000L) {
                  return;
               }

               longValue = l;
            }

            try {
               client2.getSoundManager().play(createSound(sound3));
            } catch (RuntimeException e) {
               if (!flag) {
                  flag = true;
                  ClientLog.error("GUI", "GUI sample playback failed; controls remain available", e);
               }
            }
         }
      }
   }

   public static enum Sound {
      OPEN("open-gui", 0.8F),
      CLOSE("close-gui", 0.8F),
      CLICK("buttonclick", 0.8F),
      SLIDER("slider", 0.8F),
      TYPING("searchtyping", 0.7F),
      CATEGORY("switchcategory", 0.8F),
      OFF("switch-left", 0.8F),
      INSTANCE("switch-right", 0.8F),
      SETTINGS_OPEN("settings-open", 0.8F),
      SETTINGS_CLOSE("settings-close", 0.8F);

      public final String text;
      public final float x;

      private Sound(String text2, float f) {
         this.text = text2;
         this.x = f;
      }

      public Identifier getIdentifier() {
         return Identifier.of("larp-client", "gui." + this.name().toLowerCase(Locale.ROOT));
      }
   }
}
