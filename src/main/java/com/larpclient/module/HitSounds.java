package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.CriticalHitState;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.concurrent.ThreadLocalRandom;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.sound.PositionedSoundInstance;
import net.minecraft.client.sound.Sound;
import net.minecraft.client.sound.SoundInstance;
import net.minecraft.client.sound.SoundInstance.AttenuationType;
import net.minecraft.client.sound.SoundSystem.PlayResult;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.sound.SoundCategory;
import net.minecraft.util.Identifier;

public final class HitSounds extends Module {
   private static HitSounds hitSounds;
   public static final String[] STRINGS = new String[]{
      "Attack Crit",
      "Attack Strong",
      "Attack Weak",
      "Attack Sweep",
      "Attack Knockback",
      "Orb Pickup",
      "Level Up",
      "Totem Use",
      "Anvil Land",
      "Bell",
      "Anime",
      "Blade Ball",
      "Chink",
      "Click",
      "Copper Bell",
      "Crystal",
      "Glass 1",
      "Glass 2",
      "Metal Bat",
      "Neverlose",
      "Punch",
      "Slice",
      "Tap",
      "Water",
      "Rust Headshot"
   };
   private static final String TEXT = "Impact";
   private final ModeSetting sound = this.addSetting(soundSetting("Sound", "Choose the hit sound", "Attack Crit", soundNames(false)));
   private final NumberSetting volume = this.addSetting(
      new NumberSetting(
         "Volume",
         "Custom hit sound loudness; 0% is silent, 100% is original volume, 200% boosts playback. Players and Master sliders also apply",
         1.0,
         0.0,
         2.0,
         0.05
      ) {
         @Override
         public String getEditValueAsString() {
            return Long.toString(Math.round(this.getValue() * 100.0));
         }

         @Override
         public String getValueAsString() {
            return this.getEditValueAsString() + "%";
         }

         @Override
         public void setFromEditString(String text) {
            this.setClampedValue(Double.parseDouble(text.trim().replace("%", "")) / 100.0);
         }
      }
   );
   private final NumberSetting pitch = this.addSetting(
      new NumberSetting("Pitch", "1 is the original sound; lower is deeper and higher is brighter", 1.0, 0.5, 2.0, 0.05)
   );
   private final BooleanSetting mobSounds = this.addSetting(
      new BooleanSetting("Mob Sounds", "Also play hit sounds for mobs and other non-player entities", true)
   );
   private final BooleanSetting muteNormalHitSounds = this.addSetting(
      new BooleanSetting("Mute normal hit sounds", "Mute vanilla attack impacts, critical hits and sweeps locally; other sounds stay audible", true)
   );
   private static final Set<Identifier> z = Set.of(
      Identifier.ofVanilla("entity.player.attack.strong"),
      Identifier.ofVanilla("entity.player.attack.weak"),
      Identifier.ofVanilla("entity.player.attack.crit"),
      Identifier.ofVanilla("entity.player.attack.sweep"),
      Identifier.ofVanilla("entity.player.attack.knockback"),
      Identifier.ofVanilla("entity.player.attack.nodamage")
   );
   private final NumberSetting pitchRandom = this.addSetting(
      new NumberSetting("Pitch Random", "Random pitch variation around the chosen pitch", 0.0, 0.0, 1.0, 0.05)
   );
   private final BooleanSetting onlyPlayers = this.addSetting(new BooleanSetting("Only Players", "Play feedback only for player targets", false));
   private final BooleanSetting onlyCrit = this.addSetting(new BooleanSetting("Only Crit", "Play feedback only for critical attacks", false));
   private final BooleanSetting randomSound = this.addSetting(new BooleanSetting("Random Sound", "Choose a random sound on each hit", false));
   private final ModeSetting secondSound = this.addSetting(soundSetting("Second Sound", "Layer an additional hit sound", "None", soundNames(true)));
   private PositionedSoundInstance positionedSoundInstance;
   private long longValue;
   private PositionedSoundInstance positionedSoundInstance2;
   private ClientWorld clientWorld;
   private ClientPlayerEntity clientPlayerEntity;
   private int intValue = Integer.MIN_VALUE;
   private boolean flag;
   private boolean flag2;

   private static String[] soundNames(boolean flag3) {
      ArrayList<String> list = new ArrayList<>(List.of(STRINGS));
      if (flag3) {
         list.addFirst("None");
      } else {
         list.addAll(List.of("Glass", "Round Hit", "Crisp Tick"));
      }

      return list.toArray(String[]::new);
   }

   private static ModeSetting soundSetting(String text2, String text3, String text4, String[] texts) {
      return new ModeSetting(text2, text3, text4, texts) {
         @Override
         public boolean acceptsValue(String text3) {
            return "Impact".equals(text3) || super.acceptsValue(text3);
         }

         @Override
         public void setValue(String text3) {
            super.setValue("Impact".equals(text3) ? "Rust Headshot" : text3);
         }
      };
   }

   public HitSounds() {
      super("Hit Sounds", "Play custom sounds when you hit targets", Category.VISUALS, -1);
      hitSounds = this;
      this.mobSounds.visibleWhen(() -> !this.onlyPlayers.getValue());
      this.sound.visibleWhen(() -> !this.randomSound.getValue());
      this.muteNormalHitSounds.onChanged(arg -> ClientLog.info("HitSounds", "Vanilla attack sounds muted: {}", arg));
      this.sound.onChanged(arg -> ClientLog.info("HitSounds", "Sound selected: {}", arg));
   }

   public static HitSounds getHitSounds() {
      return hitSounds;
   }

   public List<Setting<?>> soundSettings() {
      return List.of(this.volume, this.sound, this.pitch, this.pitchRandom, this.randomSound, this.secondSound);
   }

   public List<Setting<?>> filterSettings() {
      return List.of(this.onlyPlayers, this.onlyCrit, this.muteNormalHitSounds, this.mobSounds);
   }

   public boolean shouldMute(SoundInstance soundInstance2) {
      return this.isEnabled()
         ? this.isRuntimeActive()
            && this.muteNormalHitSounds.getValue()
            && soundInstance2 != null
            && soundInstance2 != this.positionedSoundInstance2
            && soundInstance2 != this.positionedSoundInstance
            && (this.flag2 || System.nanoTime() <= this.longValue)
            && z.contains(soundInstance2.getId())
         : false;
   }

   public Identifier getSound() {
      return soundId(this.sound.getValue());
   }

   public static Identifier soundId(String text5) {
      String text6 = switch (text5) {
         case "Attack Crit" -> "entity.player.attack.crit";
         case "Attack Strong" -> "entity.player.attack.strong";
         case "Attack Weak" -> "entity.player.attack.weak";
         case "Attack Sweep" -> "entity.player.attack.sweep";
         case "Attack Knockback" -> "entity.player.attack.knockback";
         case "Orb Pickup" -> "entity.experience_orb.pickup";
         case "Level Up" -> "entity.player.levelup";
         case "Totem Use" -> "item.totem.use";
         case "Anvil Land" -> "block.anvil.land";
         case "Bell" -> "block.bell.use";
         default -> null;
      };
      if (text6 != null) {
         return Identifier.ofVanilla(text6);
      } else {
         String text7 = switch (text5) {
            case "Glass" -> "glass";
            case "Round Hit" -> "round_hit";
            case "Crisp Tick" -> "crisp_tick";
            case "Rust Headshot" -> "impact";
            default -> "clarity_" + text5.toLowerCase(Locale.ROOT).replace(" ", "");
         };
         return Identifier.of("larp-client", "hit." + text7);
      }
   }

   public PositionedSoundInstance getPositionedSoundInstance() {
      return this.soundInstance(this.sound.getValue());
   }

   private PositionedSoundInstance soundInstance(String text8) {
      float f = (float)Math.clamp(this.pitch.getValue() + ThreadLocalRandom.current().nextDouble(-1.0, 1.0) * this.pitchRandom.getValue(), 0.5, 2.0);
      return new PositionedSoundInstance(
         soundId(text8),
         SoundCategory.PLAYERS,
         this.volume.getValue().floatValue(),
         f,
         SoundInstance.createRandom(),
         false,
         0,
         AttenuationType.NONE,
         0.0,
         0.0,
         0.0,
         true
      );
   }

   public void onHit(Entity entity2) {
      if (this.isEnabled()
         && this.isRuntimeActive()
         && this.isInGame()
         && entity2 != null
         && entity2 != this.getPlayer()
         && entity2.isAlive()
         && !entity2.isRemoved()
         && (!this.onlyPlayers.getValue() && this.mobSounds.getValue() || entity2 instanceof PlayerEntity)
         && (!this.onlyCrit.getValue() || CriticalHitState.isStrictCritReady(this.getPlayer(), entity2))) {
         MinecraftClient client2 = getMc();
         this.stopPreview();
         int i = client2.player.age;
         if (this.intValue != i) {
            this.intValue = i;
            this.longValue = System.nanoTime() + 800000000L;
            if (this.volume.getValue() <= 0.0) {
               this.logOnce("Muted by Hit Sounds Volume=0");
            } else {
               try {
                  this.play(false);
               } catch (RuntimeException e) {
                  ClientLog.error("HitSounds", "Local sound playback failed; disabling Hit Sounds", e);
                  this.setEnabled(false);
               }
            }
         }
      }
   }

   public void preview() {
      MinecraftClient client3 = getMc();
      if (client3 != null) {
         try {
            this.stopPreview();
            this.play(true);
         } catch (RuntimeException e2) {
            ClientLog.error("HitSounds", "Sound preview failed; reload resources and retry", e2);
         }
      }
   }

   public void stopIfPlaying() {
      if (this.flag2) {
         this.stopAll();
      }
   }

   private void play(boolean flag4) {
      MinecraftClient client4 = getMc();
      if (this.positionedSoundInstance2 != null) {
         client4.getSoundManager().stop(this.positionedSoundInstance2);
      }

      if (this.positionedSoundInstance != null) {
         client4.getSoundManager().stop(this.positionedSoundInstance);
      }

      String text9 = this.randomSound.getValue() ? STRINGS[ThreadLocalRandom.current().nextInt(STRINGS.length)] : this.sound.getValue();
      this.positionedSoundInstance2 = this.soundInstance(text9);
      this.flag2 = flag4;
      PlayResult playResult = client4.getSoundManager().play(this.positionedSoundInstance2);
      this.positionedSoundInstance = this.secondSound.is("None") ? null : this.soundInstance(this.secondSound.getValue());
      if (this.positionedSoundInstance != null) {
         client4.getSoundManager().play(this.positionedSoundInstance);
      }

      Sound sound2 = this.positionedSoundInstance2.getSound();
      String text10 = (flag4 ? "Preview" : "Attack received")
         + "; sound="
         + this.getSound()
         + ", playback="
         + playResult
         + ", moduleVolume="
         + this.volume.getValue()
         + ", Players/Master gain="
         + client4.options.getSoundVolume(SoundCategory.PLAYERS)
         + ", resolved sample="
         + (sound2 == null ? "unresolved" : sound2.getIdentifier())
         + ", resolved volume="
         + (sound2 == null ? 0.0F : this.positionedSoundInstance2.getVolume())
         + ", resolved pitch="
         + (sound2 == null ? 0.0F : this.positionedSoundInstance2.getPitch());
      if (flag4) {
         ClientLog.info("HitSounds", text10);
      } else {
         this.logOnce(text10);
      }
   }

   private void logOnce(String text11) {
      if (!this.flag) {
         this.flag = true;
         ClientLog.info("HitSounds", text11);
      }
   }

   @Override
   public void onEnable() {
      this.stopAll();
      this.flag = false;
      ClientLog.info(
         "HitSounds", "Local attack feedback enabled: sound={}, reference sample gain, paired local voices, Minecraft Players volume", this.sound.getValue()
      );
   }

   @Override
   public void onTick() {
      this.stopPreview();
   }

   @Override
   public void onDisable() {
      this.stopAll();
   }

   private void stopPreview() {
      MinecraftClient client5 = getMc();
      if (this.clientWorld != client5.world || this.clientPlayerEntity != client5.player) {
         this.stopAll();
         this.clientWorld = client5.world;
         this.clientPlayerEntity = client5.player;
      }
   }

   private void stopAll() {
      MinecraftClient client6 = getMc();
      PositionedSoundInstance positionedSoundInstance3 = this.positionedSoundInstance2;
      if (this.positionedSoundInstance != null && client6 != null) {
         client6.getSoundManager().stop(this.positionedSoundInstance);
      }

      this.positionedSoundInstance = null;
      this.longValue = 0L;
      this.positionedSoundInstance2 = null;
      this.flag2 = false;
      this.clientWorld = null;
      this.clientPlayerEntity = null;
      this.intValue = Integer.MIN_VALUE;
      if (positionedSoundInstance3 != null && client6 != null) {
         client6.getSoundManager().stop(positionedSoundInstance3);
      }
   }
}
