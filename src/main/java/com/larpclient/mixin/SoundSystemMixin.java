package com.larpclient.mixin;

import com.larpclient.module.Removals;
import java.util.HashSet;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundSystem;
import net.minecraft.client.sound.Channel.SourceManager;
import net.minecraft.client.sound.SoundSystem.PlayResult;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({SoundSystem.class})
public abstract class SoundSystemMixin {
   @Shadow
   @Final
   private Map<SoundInstance, SourceManager> sources;
   @Unique
   private final Set<SoundInstance> soundInstanceSet = new HashSet<>();

   @Shadow
   private float getAdjustedVolume(SoundInstance soundInstance) {
      throw new AssertionError("Mixin shadow");
   }

   @Inject(
      method = {"tick()V"},
      at = {@At("TAIL")}
   )
   private void onTick(CallbackInfo callbackInfo) {
      if (Removals.getRemovals() != null && (Removals.getRemovals().isRuntimeActive() || !this.soundInstanceSet.isEmpty())) {
         this.soundInstanceSet.retainAll(this.sources.keySet());

         for (Entry entry : this.sources.entrySet()) {
            SoundInstance soundInstance2 = (SoundInstance)entry.getKey();
            if (Removals.isMuted(soundInstance2.getId().toString())) {
               if (this.soundInstanceSet.add(soundInstance2)) {
                  ((SourceManager)entry.getValue()).run(arg -> arg.setVolume(0.0F));
               }
            } else if (this.soundInstanceSet.remove(soundInstance2)) {
               float f = this.getAdjustedVolume(soundInstance2);
               ((SourceManager)entry.getValue()).run(arg2 -> arg2.setVolume(f));
            }
         }
      }
   }

   @Inject(
      method = {"play(Lnet/minecraft/client/sound/SoundInstance;)Lnet/minecraft/client/sound/SoundSystem$PlayResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onPlay(SoundInstance soundInstance3, CallbackInfoReturnable<PlayResult> callbackInfoReturnable) {
      if (Removals.isMuted(soundInstance3.getId().toString())) {
         callbackInfoReturnable.setReturnValue(PlayResult.NOT_STARTED);
      }
   }

   @Inject(
      method = {"getAdjustedVolume(Lnet/minecraft/client/sound/SoundInstance;)F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetAdjustedVolume(SoundInstance soundInstance4, CallbackInfoReturnable<Float> callbackInfoReturnable2) {
      if (Removals.isMuted(soundInstance4.getId().toString())) {
         callbackInfoReturnable2.setReturnValue(0.0F);
      }
   }
}
