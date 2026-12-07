package com.larpclient.module;

import com.google.gson.JsonObject;
import com.larpclient.ClientLog;
import com.larpclient.ProfileManager;
import com.larpclient.RenderClock;
import com.larpclient.SmoothedValue;
import com.larpclient.SwingAnimations;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.RotationAxis;

public class Animations extends Module {
   private final ModeSetting swing;
   private final BooleanSetting onlyWithAura;
   private final NumberSetting legacyStrength;
   private final NumberSetting swingStrength;
   private final NumberSetting angle;
   private final NumberSetting turn;
   private final NumberSetting downStrength;
   private final NumberSetting distance;
   private final BooleanSetting smoothMotion;
   private final NumberSetting smoothAmount;
   private final NumberSetting motionCurve;
   private final BooleanSetting item360;
   private final ModeSetting spinAxis;
   private final NumberSetting spinSpeed;
   private final BooleanSetting slow;
   private final NumberSetting speed;
   private final SwingAnimations.SwingTracker y;
   private Object lock;
   private Object lock2;
   private final SmoothedValue smoothedValue;
   private static Animations animations;
   public static int intValue;
   private static final String[] STRINGS = new String[]{
      "Mode 4", "Mode 2", "None", "Mode 1", "Swipe", "Twist", "Module 6", "Mode 5", "Mode 3", "Default", "Spin", "Smooth 2", "Smooth", "Old", "Normal"
   };

   public Animations() {
      super("Animations", "Customize swing presets and held-item spin", Category.VISUALS, -1);
      this.swing = this.addSetting(new ModeSetting("Swing", "Swing preset", "Module 6", SwingAnimations.STRINGS) {
         @Override
         public String getDisplayName() {
            return "Mode";
         }

         @Override
         public void setValue(String text) {
            super.setValue(Animations.migrateKey(text));
         }
      });
      this.onlyWithAura = this.bool("Only with aura", "Use swing presets while Kill Aura has a target", false);
      this.legacyStrength = this.number("Legacy Strength", "Classic preset strength", 20.0, 20.0, 75.0, 0.1);
      this.swingStrength = this.number("Swing Strength", "Preset movement strength", 8.0, 1.0, 10.0, 0.1);
      this.angle = this.number("Angle", "Module 2 and Module 4 angle", 100.0, 0.0, 360.0, 1.0);
      this.turn = this.number("Turn", "Shift and Break turn", 0.0, -90.0, 90.0, 0.5);
      this.downStrength = this.number("Down Strength", "Additional downward swing movement", 0.0, 0.0, 1.0, 0.05);
      this.distance = this.number("Distance", "Preset depth", 0.25, 0.0, 0.8, 0.01);
      this.smoothMotion = this.bool("Smooth Motion", "Ease swing progress", true);
      this.smoothAmount = this.number("Smooth Amount", "Blend cubic easing", 0.65, 0.0, 1.0, 0.05);
      this.motionCurve = this.number("Motion Curve", "Progress curve exponent", 1.0, 0.45, 2.5, 0.05);
      this.item360 = this.bool("Item 360", "Continuously rotate held items", false);
      this.spinAxis = this.addSetting(new ModeSetting("Spin Axis", "Continuous spin axis", "X", "X", "Y", "Z"));
      this.spinSpeed = this.number("Spin Speed", "Continuous spin speed", 3.6, 0.2, 12.0, 0.1);
      this.slow = this.bool("Slow", "Override local hand swing duration", false);
      this.speed = this.number("Speed", "Swing duration in ticks", 12.0, 1.0, 50.0, 1.0);
      this.y = new SwingAnimations.SwingTracker();
      this.smoothedValue = new SmoothedValue();
      animations = this;
      this.legacyStrength.visibleWhen(() -> this.swing.is("Mode 2") || this.swing.is("Mode 3") || this.swing.is("Mode 4"));
      this.swingStrength.visibleWhen(() -> {
         String text = this.swing.getValue();

         return switch (text) {
            case "Module 1", "Module 2", "Module 3", "Module 4", "Module 6", "Module 7", "Shift", "Break", "Lunge", "Spear", "Jelly", "Shake" -> true;
            default -> false;
         };
      });
      this.downStrength.visibleWhen(() -> {
         String text = this.swing.getValue();

         return switch (text) {
            case "Mode 1", "Mode 2", "Mode 3", "Mode 4", "Mode 5", "Module 8" -> false;
            default -> true;
         };
      });
      this.distance.visibleWhen(() -> {
         String text = this.swing.getValue();

         return switch (text) {
            case "Module 2", "Module 4", "Slant", "Triangle", "Shift", "Break", "Lunge", "Spear", "Down", "Jelly", "Shake" -> true;
            default -> false;
         };
      });
      this.angle.visibleWhen(() -> this.swing.is("Module 2") || this.swing.is("Module 4"));
      this.turn.visibleWhen(() -> this.swing.is("Shift") || this.swing.is("Break"));
      this.smoothAmount.visibleWhen(this.smoothMotion::getValue);
      this.spinAxis.visibleWhen(this.item360::getValue);
      this.spinSpeed.visibleWhen(this.item360::getValue);
      this.speed.visibleWhen(this.slow::getValue);
      this.swing.onChanged(text -> this.y.reset());
      this.number("Duration", "Retained legacy value", 1.0, 0.25, 3.0, 0.05).visibleWhen(() -> false);
      this.number("Strength", "Retained legacy value", 1.0, 0.0, 3.0, 0.05).visibleWhen(() -> false);
      this.bool("Only During Swing", "Retained legacy value", false).visibleWhen(() -> false);
      this.bool("Equip Motion", "Retained legacy value", false).visibleWhen(() -> false);
      this.bool("Animate Offhand", "Retained legacy value", false).visibleWhen(() -> false);
   }

   private NumberSetting number(String text2, String text3, double d, double d2, double d3, double d4) {
      return this.addSetting(new NumberSetting(text2, text3, d, d2, d3, d4));
   }

   private BooleanSetting bool(String text4, String text5, boolean flag) {
      return this.addSetting(new BooleanSetting(text4, text5, flag));
   }

   public static Animations getAnimations() {
      return animations;
   }

   public List<Setting<?>> swingSettings() {
      return List.of(
         this.swing,
         this.onlyWithAura,
         this.legacyStrength,
         this.swingStrength,
         this.angle,
         this.turn,
         this.downStrength,
         this.distance,
         this.smoothMotion,
         this.slow,
         this.speed
      );
   }

   public List<Setting<?>> spinSettings() {
      return List.of(this.smoothAmount, this.motionCurve, this.item360, this.spinAxis, this.spinSpeed);
   }

   @Override
   public String getDisplayName() {
      return "SwingAnimation";
   }

   public String getSwing() {
      return this.swing.getValue();
   }

   private boolean hasAuraTarget() {
      Aura aura2 = Aura.getAura();
      return aura2 != null && aura2.getLivingEntity() != null;
   }

   public boolean isArmActive(Arm arm) {
      if (!this.isEnabled()) {
         return false;
      } else {
         ClientPlayerEntity player2 = getMc().player;
         return this.isRuntimeActive() && player2 != null && player2.getMainArm() == arm;
      }
   }

   public boolean isAnimated(Arm arm2) {
      return this.isEnabled() ? this.isArmActive(arm2) && (!this.onlyWithAura.getValue() || this.hasAuraTarget()) : false;
   }

   public boolean isLegacy() {
      return false;
   }

   public boolean isSlow() {
      return this.isEnabled() ? this.slow.getValue() : false;
   }

   public int swingDuration(int i) {
      if (this.isEnabled()) {
         return this.slow.getValue() ? this.speed.getValue().intValue() : i;
      } else {
         return i;
      }
   }

   private void reset() {
      MinecraftClient client2 = getMc();
      if (this.lock != client2.player || this.lock2 != client2.world) {
         this.y.reset();
         this.smoothedValue.reset();
         this.lock = client2.player;
         this.lock2 = client2.world;
      }
   }

   public void applySwing(MatrixStack matrices, Arm arm3, float f) {
      if (this.isEnabled()) {
         this.reset();
         SwingAnimations.apply(
            matrices,
            this.swing.getValue(),
            arm3 == Arm.LEFT,
            f,
            new SwingAnimations.Params(
               this.legacyStrength.getValue().floatValue(),
               this.swingStrength.getValue().floatValue(),
               this.angle.getValue().floatValue(),
               this.turn.getValue().floatValue(),
               this.downStrength.getValue().floatValue(),
               this.distance.getValue().floatValue(),
               this.smoothMotion.getValue(),
               this.smoothAmount.getValue().floatValue(),
               this.motionCurve.getValue().floatValue()
            ),
            this.y
         );
      }
   }

   public void applySpin(MatrixStack matrices2) {
      if (this.isEnabled() && this.isRuntimeActive() && this.item360.getValue()) {
         this.reset();
         float f2 = (float)Math.toDegrees(this.smoothedValue.smooth(RenderClock.getTime(), this.spinSpeed.getValue() / 4.0) % (Math.PI * 2));
         String text6 = this.spinAxis.getValue();

         matrices2.multiply(switch (text6) {
            case "Y" -> RotationAxis.POSITIVE_Y.rotationDegrees(f2);
            case "Z" -> RotationAxis.POSITIVE_Z.rotationDegrees(f2);
            default -> RotationAxis.POSITIVE_X.rotationDegrees(f2);
         });
      }
   }

   @Override
   public void onEnable() {
      this.resetState();
      ClientLog.info("SwingAnimation", "Activated preset {}", this.swing.getValue());
   }

   @Override
   public void onDisable() {
      this.resetState();
      ClientLog.info("SwingAnimation", "Cleared swing cycle and item spin state");
   }

   private void resetState() {
      this.y.reset();
      this.lock = this.lock2 = null;
      this.smoothedValue.reset();
   }

   public static String migrateKey(String text7) {
      byte b = -1;
      boolean flag2 = Emotes.flag4;
      switch (text7.hashCode()) {
         case -1955878649:
            String[] texts = STRINGS;
            if (!text7.equals(texts[14])) {
               break;
            }

            b = 0;
            if (!flag2) {
               break;
            }

            int i2 = ProfileManager.intValue;
            ProfileManager.intValue = ++i2;
         case -1085510111:
            String[] texts2 = STRINGS;
            if (!text7.equals(texts2[9])) {
               break;
            }

            b = 1;
            if (!flag2) {
               break;
            }
         case 2433880:
            String[] texts3 = STRINGS;
            if (!text7.equals(texts3[2])) {
               break;
            }

            b = 2;
            if (!flag2) {
               break;
            }
         case 80301850:
            String[] texts4 = STRINGS;
            if (!text7.equals(texts4[4])) {
               break;
            }

            b = 3;
            if (!flag2) {
               break;
            }
         case -1814666802:
            String[] texts5 = STRINGS;
            if (!text7.equals(texts5[12])) {
               break;
            }

            b = 4;
            if (!flag2) {
               break;
            }
         case 79367:
            String[] texts6 = STRINGS;
            if (!text7.equals(texts6[13])) {
               break;
            }

            b = 5;
            if (!flag2) {
               break;
            }
         case -138073504:
            String[] texts7 = STRINGS;
            if (!text7.equals(texts7[11])) {
               break;
            }

            b = 6;
            if (!flag2) {
               break;
            }
         case 81225479:
            String[] texts8 = STRINGS;
            if (!text7.equals(texts8[5])) {
               break;
            }

            b = 7;
            if (!flag2) {
               break;
            }
         case 2583650:
            String[] texts9 = STRINGS;
            if (text7.equals(texts9[10])) {
               b = 8;
            }
      }
      return switch (b) {
         case 0, 1, 2 -> {
            String[] texts14 = STRINGS;
            yield texts14[3];
         }
         case 3 -> {
            String[] texts13 = STRINGS;
            yield texts13[1];
         }
         case 4, 5 -> {
            String[] texts12 = STRINGS;
            yield texts12[6];
         }
         case 6 -> {
            String[] texts11 = STRINGS;
            yield texts11[8];
         }
         case 7 -> {
            String[] texts10 = STRINGS;
            yield texts10[0];
         }
         case 8 -> STRINGS[7];
         default -> text7;
      };
   }

   public static void migrate(JsonObject json) {
      if (json.has("Swing") && json.get("Swing").isJsonPrimitive() && json.getAsJsonPrimitive("Swing").isString()) {
         json.addProperty("Swing", migrateKey(json.get("Swing").getAsString()));
      }

      if (json.has("Swing Speed")) {
         if (!json.has("Duration")) {
            try {
               double d5 = json.get("Swing Speed").getAsDouble();
               if (Double.isFinite(d5)) {
                  json.addProperty("Duration", Math.clamp(d5 / 6.0, 0.25, 3.0));
               }
            } catch (RuntimeException e) {
            }
         }

         json.remove("Swing Speed");
      }
   }
}
