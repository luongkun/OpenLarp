package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.EmoteCatalog;
import com.larpclient.EmoteSoundInstance;
import com.larpclient.EmoteStateAccess;
import com.larpclient.EmoteWheelScreen;
import com.larpclient.EmotecraftJsonReader;
import com.larpclient.KeybindNames;
import com.larpclient.ViewController;
import java.util.Arrays;
import java.util.List;
import java.util.Set;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.option.GameOptions;
import net.minecraft.client.option.Perspective;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.sound.SoundSystem.PlayResult;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Vec3d;

public final class Emotes extends Module {
   private static final int INT_VALUE = 3;
   private static final int INT_VALUE2 = 4;
   private static Emotes emotes;
   public final KeybindSetting wheelKey = this.addSetting(new KeybindSetting("Wheel Key", "Hold to open the emote wheel, release over an emote to play it", 66));
   private final ModeSetting[] modeSettings = new ModeSetting[]{
      this.addSetting(new ModeSetting("Slot 1", "Top emote on the wheel", "Take the L", EmoteCatalog.getStrings())),
      this.addSetting(new ModeSetting("Slot 2", "Right emote on the wheel", "Floss", EmoteCatalog.getStrings())),
      this.addSetting(new ModeSetting("Slot 3", "Bottom emote on the wheel", "Maybach Bounce", EmoteCatalog.getStrings())),
      this.addSetting(new ModeSetting("Slot 4", "Left emote on the wheel", "Money Spread", EmoteCatalog.getStrings()))
   };
   public final BooleanSetting thirdPerson = this.addSetting(
      new BooleanSetting("Third Person", "Switch to third person while an emote plays, then switch back", true)
   );
   public final NumberSetting x = this.addSetting(
      new NumberSetting(
         "Music Volume",
         "Loudness of your emote songs from the emote music resource pack; 0% is silent. Players and Master sliders also apply",
         0.3,
         0.0,
         1.0,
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
         public void setFromEditString(String text2) {
            this.setClampedValue(Double.parseDouble(text2.trim().replace("%", "")) / 100.0);
         }
      }
   );
   private EmotecraftJsonReader emotecraftJsonReader;
   private EmoteCatalog.Emote emote;
   private String text = "";
   private int intValue;
   private int intValue2;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private Perspective perspective = Perspective.FIRST_PERSON;
   private Perspective perspective2 = Perspective.THIRD_PERSON_BACK;
   private final float[] floats = new float[EmotecraftJsonReader.INT_VALUE11];
   private float y;
   private int intValue3;
   private Object z;
   private Object lock;
   private EmoteSoundInstance emoteSoundInstance;
   public static boolean flag4;
   private static final String[] STRINGS = new String[]{"none", "none", "Emotes", "Playing {} from slot {} (camera switch={}, prop={})"};

   public Emotes() {
      super("Emotes", "Hold a key to pick an emote from a wheel, like Fortnite", Category.RENDER, -1);
      emotes = this;
   }

   public static Emotes getEmotes() {
      return emotes;
   }

   @Override
   public Set<NetworkImpact> getNetworkImpacts() {
      return Set.of(NetworkImpact.RENDER_ONLY);
   }

   public List<String> slotEmotes() {
      return Arrays.stream(this.modeSettings).map(Setting::getValue).toList();
   }

   public int getWheelKey() {
      return this.wheelKey.getValue();
   }

   public boolean isPlaying() {
      return this.isEnabled() ? this.emotecraftJsonReader != null && !this.flag : false;
   }

   public String currentEmote() {
      return this.isPlaying() ? this.text : "";
   }

   @Override
   public void onEnable() {
      this.flag2 = this.isWheelKeyHeld();
      ClientLog.debug("Emotes", "Ready; wheel key={}, slots={}", this.wheelKey.getValue(), this.slotEmotes());
   }

   @Override
   public void onDisable() {
      if (getMc().currentScreen instanceof EmoteWheelScreen emoteWheelScreen) {
         emoteWheelScreen.close();
      }

      this.stopSilently("module disabled");
   }

   @Override
   public void onTick() {
      MinecraftClient client2 = getMc();
      byte b = (byte)(this.isWheelKeyHeld() ? 1 : 0);
      if (b != 0
         && !this.flag2
         && client2.currentScreen == null
         && client2.getOverlay() == null
         && client2.isWindowFocused()
         && client2.player != null
         && client2.player.isAlive()) {
         client2.setScreen(new EmoteWheelScreen(this));
         ClientLog.debug("Emotes", "Wheel opened");
      }

      this.flag2 = b != 0;
      this.tick();
   }

   private boolean isWheelKeyHeld() {
      MinecraftClient client3 = getMc();
      return client3.getWindow() != null && KeybindNames.isPressed(client3.getWindow().getHandle(), this.wheelKey.getValue());
   }

   public void play(int i) {
      if (this.isEnabled() && i >= 0 && i < this.modeSettings.length && this.isRuntimeActive() && this.isInGame()) {
         EmoteCatalog.Emote emote2 = EmoteCatalog.find(this.modeSettings[i].getValue());
         if (emote2 != null) {
            EmotecraftJsonReader emotecraftJsonReader2 = EmoteCatalog.load(emote2);
            if (emotecraftJsonReader2 != null) {
               MinecraftClient client4 = getMc();
               ClientPlayerEntity player2 = client4.player;
               this.emotecraftJsonReader = emotecraftJsonReader2;
               this.emote = emote2;
               this.text = emote2.label();
               this.intValue = this.intValue2 = 0;
               this.flag = false;
               this.z = player2;
               this.lock = client4.world;
               this.intValue3 = player2.hurtTime;
               this.y = player2.getYaw();
               this.playMusic(emote2);
               this.start(emote2);
               String[] texts = STRINGS;
               String text3 = texts[2];
               String text4 = texts[3];
               Object[] objs = new Object[]{this.text, (i | 1) + (i & 1), null, null};
               Object obj;
               if (this.flag3) {
                  obj = this.perspective2;
               } else {
                  texts = STRINGS;
                  obj = texts[0];
               }

               objs[2] = obj;
               objs[3] = emote2.prop() == null ? STRINGS[1] : emote2.prop();
               ClientLog.info(text3, text4, objs);
            }
         }
      }
   }

   private void start(EmoteCatalog.Emote emote3) {
      GameOptions gameOptions = getMc().options;
      Perspective perspective3 = gameOptions.getPerspective();
      Perspective perspective4 = emote3.prop() != null ? Perspective.THIRD_PERSON_FRONT : Perspective.THIRD_PERSON_BACK;
      int i2 = this.flag3 && perspective3 == this.perspective2 ? 1 : 0;
      int i3 = perspective3.isFirstPerson() || i2 != 0 || emote3.prop() != null && perspective3 == Perspective.THIRD_PERSON_BACK ? 1 : 0;
      if (this.thirdPerson.getValue() && ViewController.getOwner() == ViewController.Owner.NONE && i3 != 0 && perspective3 != perspective4) {
         if (i2 == 0) {
            this.perspective = perspective3;
         }

         gameOptions.setPerspective(perspective4);
         this.flag3 = true;
         this.perspective2 = perspective4;
      }
   }

   public void stop(String text5) {
      if (this.emotecraftJsonReader != null && !this.flag) {
         this.flag = true;
         this.intValue2 = 0;
         if (this.emoteSoundInstance != null) {
            this.emoteSoundInstance.startTicking();
         }

         this.restorePerspective();
         ClientLog.info("Emotes", "Stopped {} after {} ticks: {}", this.text, this.intValue, text5);
      }
   }

   private void stopSilently(String text6) {
      if (this.emotecraftJsonReader != null && !this.flag) {
         ClientLog.info("Emotes", "Stopped {} after {} ticks: {}", this.text, this.intValue, text6);
      }

      this.restorePerspective();
      this.stopSound();
      this.emotecraftJsonReader = null;
      this.emote = null;
      this.text = "";
      this.flag = false;
      this.z = this.lock = null;
   }

   private void playMusic(EmoteCatalog.Emote emote4) {
      this.stopSound();
      if (!(this.x.getValue() <= 0.0)) {
         if (getMc().getSoundManager().get(emote4.music()) == null) {
            ClientLog.debug("Emotes", "No music for {}: add {} with the emote music resource pack", emote4.label(), emote4.music());
         } else {
            EmoteSoundInstance emoteSoundInstance2 = new EmoteSoundInstance(emote4, this.x::getValue, 4);

            try {
               PlayResult playResult = getMc().getSoundManager().play(emoteSoundInstance2);
               this.emoteSoundInstance = emoteSoundInstance2;
               ClientLog.debug("Emotes", "Music {} started at {}% volume: {}", emote4.music(), Math.round(this.x.getValue() * 100.0), playResult);
            } catch (RuntimeException e) {
               ClientLog.errorOnce("Emotes", "Emote music failed to start; the dance plays silently, reload resources to retry", e);
            }
         }
      }
   }

   private void stopSound() {
      if (this.emoteSoundInstance != null) {
         EmoteSoundInstance emoteSoundInstance3 = this.emoteSoundInstance;
         this.emoteSoundInstance = null;

         try {
            getMc().getSoundManager().stop(emoteSoundInstance3);
         } catch (RuntimeException e2) {
            ClientLog.errorOnce("Emotes", "Emote music stop failed; it ends with the sound engine", e2);
         }
      }
   }

   private void restorePerspective() {
      GameOptions gameOptions2 = getMc().options;
      if (this.flag3 && gameOptions2.getPerspective() == this.perspective2) {
         gameOptions2.setPerspective(this.perspective);
      }

      this.flag3 = false;
   }

   private void tick() {
      if (this.emotecraftJsonReader != null) {
         MinecraftClient client5 = getMc();
         ClientPlayerEntity player3 = client5.player;
         if (player3 == null || player3 != this.z || client5.world != this.lock || !player3.isAlive()) {
            this.stopSilently("world or player changed");
         } else if (this.flag) {
            if (++this.intValue2 >= 4) {
               this.stopSilently("blend finished");
            }
         } else {
            this.intValue++;
            String text7 = this.interruptReason(player3);
            if (text7 != null) {
               this.stop(text7);
            } else if (this.emotecraftJsonReader.hasStarted(this.intValue)) {
               this.stop("emote finished");
            }
         }
      }
   }

   private String interruptReason(ClientPlayerEntity player4) {
      PlayerInput playerInput2 = player4.input.playerInput;
      if (playerInput2.forward() || playerInput2.backward() || playerInput2.left() || playerInput2.right()) {
         return "movement input";
      } else if (playerInput2.jump()) {
         return "jump";
      } else if (playerInput2.sneak()) {
         return "sneak";
      } else {
         int i4 = player4.hurtTime;
         int i5 = i4 > this.intValue3 ? 1 : 0;
         this.intValue3 = i4;
         if (i5 != 0) {
            return "took damage";
         } else if (!player4.handSwinging && !player4.isUsingItem()) {
            return !player4.hasVehicle() && !player4.isGliding() && !player4.isSwimming() && !player4.isSleeping() && !player4.getAbilities().flying ? null : "pose changed";
         } else {
            return "attack or item use";
         }
      }
   }

   public static void applyPose(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f) {
      if (emotes != null && emotes.isEnabled()) {
         EmoteStateAccess emoteStateAccess = (EmoteStateAccess)playerEntityRenderState;
         Emotes emotes2 = emotes;
         if (emotes2 != null && emotes2.emotecraftJsonReader != null && emotes2.isRuntimeActive() && playerLikeEntity == getMc().player) {
            float f2 = emotes2.blendWeight(f);
            emoteStateAccess.larp$setEmoteWeight(f2);
            if (!(f2 <= 0.0F)) {
               int i6 = emotes2.intValue;
               float f3 = emotes2.flag ? 0.0F : f;
               emotes2.emotecraftJsonReader.sample(i6, f3, emoteStateAccess.larp$emoteSample());
               emoteStateAccess.larp$setEmoteProp(emotes2.emote.prop(), emotes2.emotecraftJsonReader.progress(i6, f3));
               Screen screen2 = getMc().currentScreen;
               if (screen2 == null || screen2 instanceof ChatScreen || screen2 instanceof EmoteWheelScreen) {
                  playerEntityRenderState.bodyYaw = emotes2.y;
                  playerEntityRenderState.relativeHeadYaw = 0.0F;
                  playerEntityRenderState.pitch = 0.0F;
               }
            }
         } else {
            emoteStateAccess.larp$setEmoteWeight(0.0F);
            emoteStateAccess.larp$setEmoteProp(null, 0.0F);
         }
      }
   }

   private float blendWeight(float f4) {
      float f5 = Math.min(1.0F, (this.intValue + (this.flag ? 0.0F : f4)) / 3.0F);
      float f6 = this.flag ? 1.0F - Math.min(1.0F, (this.intValue2 + f4) / 4.0F) : 1.0F;
      float f7 = Math.min(f5, f6);
      return f7 * f7 * (3.0F - 2.0F * f7);
   }

   public static Emotes.Snapshot propSnapshot(float f8) {
      Emotes emotes3 = emotes;
      if (emotes3 != null
         && emotes3.emotecraftJsonReader != null
         && emotes3.emote != null
         && emotes3.emote.prop() != null
         && !emotes3.emote.handProp()
         && emotes3.isRuntimeActive()) {
         ClientPlayerEntity player5 = getMc().player;
         if (player5 != null && player5 == emotes3.z) {
            emotes3.emotecraftJsonReader.sample(emotes3.intValue, emotes3.flag ? 0.0F : f8, emotes3.floats);
            int i7 = EmotecraftJsonReader.BodyPart.PROP.ordinal() * 10;
            float[] fs = new float[7];

            for (int i8 = 0; i8 < 7; i8++) {
               float f9 = emotes3.floats[i7 + (i8 == 6 ? 7 : i8)];
               fs[i8] = Float.isNaN(f9) ? (i8 == 6 ? 1 : 0) : f9;
            }

            float f10 = emotes3.flag ? Math.min(1.0F, (emotes3.intValue2 + f8) / 4.0F) : 0.0F;
            float f11 = 1.0F - f10 * f10 * (3.0F - 2.0F * f10);
            return new Emotes.Snapshot(
               emotes3.emote.prop(),
               player5.getLerpedPos(f8),
               emotes3.y,
               player5.getScale(),
               fs,
               f11,
               emotes3.intValue + (emotes3.flag ? 0.0F : f8),
               emotes3.flag ? emotes3.intValue2 + f8 : 0.0F,
               emotes3.flag
            );
         } else {
            return null;
         }
      } else {
         return null;
      }
   }

   public static boolean isPlaying(PlayerEntityRenderState playerEntityRenderState2) {
      return emotes != null && emotes.isEnabled() ? playerEntityRenderState2 instanceof EmoteStateAccess emoteStateAccess2 && emoteStateAccess2.larp$emoteWeight() > 0.0F : false;
   }

   @Override
   public String getStatus() {
      if (!this.isRuntimeActive()) {
         return "Idle";
      } else {
         int i9 = this.wheelKey.getValue();
         if (this.isPlaying()) {
            return this.text;
         } else {
            return i9 < 0 ? "Wheel key unbound" : "Hold " + KeybindNames.nameOf(i9);
         }
      }
   }

   public record Snapshot(String prop, Vec3d feet, float facing, float avatarScale, float[] track, float fade, float age, float stopAge, boolean stopping) {
   }
}
