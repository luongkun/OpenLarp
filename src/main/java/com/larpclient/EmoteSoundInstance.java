package com.larpclient;

import java.util.function.DoubleSupplier;
import net.minecraft.client.sound.MovingSoundInstance;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;

public final class EmoteSoundInstance extends MovingSoundInstance {
   private final DoubleSupplier doubleSupplier;
   private final int intValue;
   private int intValue2 = -1;

   public EmoteSoundInstance(EmoteCatalog.Emote emote, DoubleSupplier doubleSupplier2, int i) {
      super(SoundEvent.of(emote.music()), SoundCategory.PLAYERS, SoundInstance.createRandom());
      this.doubleSupplier = doubleSupplier2;
      this.intValue = Math.max(1, i);
      this.repeat = true;
      this.relative = true;
      this.attenuationType = AttenuationType.NONE;
      this.volume = (float)doubleSupplier2.getAsDouble();
   }

   public void startTicking() {
      if (this.intValue2 < 0) {
         this.intValue2 = this.intValue;
      }
   }

   public void setDone2() {
      this.setDone();
   }

   @Override
   public void tick() {
      float f = (float)Math.clamp(this.doubleSupplier.getAsDouble(), 0.0, 1.0);
      if (this.intValue2 >= 0) {
         if (this.intValue2-- <= 0) {
            this.setDone();
            return;
         }

         f *= (float)(this.intValue2 + 1) / (this.intValue + 1);
      }

      this.volume = f;
   }

   @Override
   public boolean shouldAlwaysPlay() {
      return true;
   }
}
