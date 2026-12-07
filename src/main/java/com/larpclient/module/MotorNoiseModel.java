package com.larpclient.module;

import java.util.SplittableRandom;
import net.minecraft.util.math.MathHelper;

public final class MotorNoiseModel {
   public static final MotorNoiseModel.Profile PROFILE = new MotorNoiseModel.Profile(
      5, 0.68F, 1.1F, 2, 5, 0.09F, 0.56F, 0.04F, 18.0F, 0.34, 0.78F, 0.12F, 0.48F, 0.19F, 0.23F, 0.1, 0.07F, 0.042F, 0.32F, 0.062F
   );
   public static final MotorNoiseModel.Profile PROFILE2 = new MotorNoiseModel.Profile(
      9, 0.74F, 1.14F, 1, 4, 0.125F, 0.66F, 0.048F, 24.0F, 0.28, 0.72F, 0.15F, 0.54F, 0.24F, 0.27F, 0.28, 0.055F, 0.055F, 0.35F, 0.078F
   );
   private final SplittableRandom splittableRandom = new SplittableRandom();
   private final MotorNoiseModel.Profile profile;
   private final MotorNoiseModel.NoiseChannel noiseChannel;
   private final MotorNoiseModel.NoiseChannel noiseChannel2;
   private float floatValue;
   private boolean flag;
   private float floatValue2;
   private float floatValue3;

   public MotorNoiseModel(MotorNoiseModel.Profile profile2) {
      this.profile = profile2;
      this.noiseChannel = new MotorNoiseModel.NoiseChannel(profile2.noiseSources());
      this.noiseChannel2 = new MotorNoiseModel.NoiseChannel(profile2.noiseSources());
      this.tickWrist();
   }

   public void tickWrist() {
      this.refreshGain(this.noiseChannel, 1.0F);
      this.refreshGain(this.noiseChannel2, 0.86F);
      this.floatValue = this.randomRange(-this.profile.wristLimit(), this.profile.wristLimit());
      this.flag = false;
      this.floatValue2 = 0.0F;
      this.floatValue3 = 1.0F;
   }

   public float noise(MotorNoiseModel.Axis axis) {
      MotorNoiseModel.NoiseChannel noiseChannel3 = this.channelFor(axis);
      this.refreshChannel(noiseChannel3);
      if (this.splittableRandom.nextDouble() < this.profile.additionalNoiseRefreshChance()) {
         this.refreshChannel(noiseChannel3);
      }

      float f = 0.0F;

      for (float f2 : noiseChannel3.floats) {
         f += f2;
      }

      return MathHelper.clamp(f / noiseChannel3.floats.length, -1.0F, 1.0F);
   }

   public float gain(MotorNoiseModel.Axis axis2, boolean flag2) {
      MotorNoiseModel.NoiseChannel noiseChannel4 = this.channelFor(axis2);
      if (noiseChannel4.intValue <= 0) {
         float f3 = axis2 == MotorNoiseModel.Axis.PITCH ? 0.86F : 1.0F;
         noiseChannel4.floatValue2 = 1.0F + (this.randomRange(this.profile.minimumGain(), this.profile.maximumGain()) - 1.0F) * f3;
         noiseChannel4.intValue = this.splittableRandom.nextInt(this.profile.minimumGainDuration(), this.profile.maximumGainDuration() + 1);
      }

      noiseChannel4.intValue--;
      float f5 = this.profile.gainAdjustmentPerTick();
      noiseChannel4.floatValue = noiseChannel4.floatValue + MathHelper.clamp(noiseChannel4.floatValue2 - noiseChannel4.floatValue, -f5, f5);
      if (!flag2) {
         return noiseChannel4.floatValue;
      } else {
         float f4 = (noiseChannel4.floatValue - 1.0F) * this.profile.precisionGainCompression();
         return 1.0F + MathHelper.clamp(f4, -this.profile.maximumPrecisionGainDeviation(), this.profile.maximumPrecisionGainDeviation());
      }
   }

   public float subMovement(float f6, boolean flag3) {
      if (!flag3 && Float.isFinite(f6)) {
         if (f6 > this.profile.subMovementThreshold() && !this.flag && this.splittableRandom.nextDouble() < this.profile.subMovementProbability()) {
            this.flag = true;
            this.floatValue2 = 0.0F;
            this.floatValue3 = this.profile.ballisticMinimum() + (float)this.splittableRandom.nextDouble() * this.profile.ballisticRange();
         }

         if (!this.flag) {
            return 1.0F;
         } else {
            this.floatValue2 = this.floatValue2 + this.profile.subMovementProgressPerTick();
            if (this.floatValue2 < 1.0F) {
               return this.floatValue3;
            } else if (this.floatValue2 < 1.75F) {
               return this.profile.correctionMinimum() + (float)this.splittableRandom.nextDouble() * this.profile.correctionRange();
            } else {
               this.reset();
               return 1.0F;
            }
         }
      } else {
         this.reset();
         return 1.0F;
      }
   }

   public float wristPitch(float f7) {
      return f7 * this.profile.wristPitchCoupling() * MathHelper.sin(this.floatValue);
   }

   public void updateWrist() {
      if (this.splittableRandom.nextDouble() < this.profile.wristUpdateChance()) {
         this.floatValue = MathHelper.clamp(
            this.floatValue + this.randomRange(-this.profile.wristAngleChange(), this.profile.wristAngleChange()),
            -this.profile.wristLimit(),
            this.profile.wristLimit()
         );
      }
   }

   private void refreshGain(MotorNoiseModel.NoiseChannel noiseChannel5, float f8) {
      for (int i = 0; i < noiseChannel5.floats.length; i++) {
         noiseChannel5.floats[i] = this.randomSigned();
      }

      noiseChannel5.floatValue = 1.0F;
      noiseChannel5.floatValue2 = 1.0F + (this.randomRange(this.profile.minimumGain(), this.profile.maximumGain()) - 1.0F) * f8;
      noiseChannel5.intValue = this.splittableRandom.nextInt(this.profile.minimumGainDuration(), this.profile.maximumGainDuration() + 1);
   }

   private void refreshChannel(MotorNoiseModel.NoiseChannel noiseChannel6) {
      noiseChannel6.floats[this.splittableRandom.nextInt(noiseChannel6.floats.length)] = this.randomSigned();
   }

   private MotorNoiseModel.NoiseChannel channelFor(MotorNoiseModel.Axis axis3) {
      return axis3 == MotorNoiseModel.Axis.YAW ? this.noiseChannel : this.noiseChannel2;
   }

   private void reset() {
      this.flag = false;
      this.floatValue2 = 0.0F;
      this.floatValue3 = 1.0F;
   }

   private float randomSigned() {
      return (float)(this.splittableRandom.nextDouble() * 2.0 - 1.0);
   }

   private float randomRange(float f9, float f10) {
      return f9 + (float)this.splittableRandom.nextDouble() * (f10 - f9);
   }

   public static enum Axis {
      YAW,
      PITCH;
   }

   private static final class NoiseChannel {
      final float[] floats;
      float floatValue;
      float floatValue2;
      int intValue;

      NoiseChannel(int i2) {
         this.floats = new float[i2];
      }
   }

   public record Profile(
      int noiseSources,
      float minimumGain,
      float maximumGain,
      int minimumGainDuration,
      int maximumGainDuration,
      float gainAdjustmentPerTick,
      float precisionGainCompression,
      float maximumPrecisionGainDeviation,
      float subMovementThreshold,
      double subMovementProbability,
      float ballisticMinimum,
      float ballisticRange,
      float correctionMinimum,
      float correctionRange,
      float subMovementProgressPerTick,
      double additionalNoiseRefreshChance,
      float wristUpdateChance,
      float wristAngleChange,
      float wristLimit,
      float wristPitchCoupling
   ) {
   }
}
