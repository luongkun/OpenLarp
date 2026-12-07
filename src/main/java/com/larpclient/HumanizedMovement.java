package com.larpclient;

import com.larpclient.module.Aura;
import com.larpclient.module.MotorNoiseModel;
import com.larpclient.module.RotationAngles;
import com.larpclient.module.RotationFilter;
import java.util.SplittableRandom;
import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public final class HumanizedMovement {
   static final double DOUBLE_VALUE = 0.546;
   static final double DOUBLE_VALUE2 = 0.4;
   static final double DOUBLE_VALUE3 = 1.5;
   private static final float FLOAT_VALUE = 6.0F;
   private static final int INT_VALUE = Integer.MIN_VALUE;
   private final MotorNoiseModel motorNoiseModel = new MotorNoiseModel(MotorNoiseModel.PROFILE);
   private final RotationFilter rotationFilter = new RotationFilter();
   private final SplittableRandom splittableRandom = new SplittableRandom();
   private float floatValue;
   private float floatValue2;
   private float floatValue3;
   private boolean flag;
   private boolean z;
   private int intValue = -1;
   private int intValue2 = Integer.MIN_VALUE;

   public HumanizedMovement() {
      this.reset();
   }

   public void reset() {
      this.floatValue = this.floatValue2 = 0.0F;
      this.flag = this.z = false;
      this.intValue = -1;
      this.intValue2 = Integer.MIN_VALUE;
      this.floatValue3 = this.randomGain();
      this.motorNoiseModel.tickWrist();
      this.rotationFilter.reset();
   }

   public float[] smoothLook(float f, float f2, float f3, float f4, boolean flag2) {
      float f5 = MathHelper.wrapDegrees(f3 - f);
      float f6 = MathHelper.clamp(f4, -90.0F, 90.0F) - f2;
      float f7 = (float)Math.hypot(f5, f6);
      if (!flag2 || !(f7 <= this.floatValue3) && (!this.flag || !(f7 <= 3.5F))) {
         this.flag = false;
         int i = f7 < 6.0F ? 1 : 0;
         this.motorNoiseModel.updateWrist();
         float f8 = this.motorNoiseModel.subMovement(f7, i != 0);
         this.floatValue = humanize(
            f5,
            this.floatValue,
            12.0F * this.motorNoiseModel.gain(MotorNoiseModel.Axis.YAW, i != 0) * f8,
            3.0F,
            this.motorNoiseModel.noise(MotorNoiseModel.Axis.YAW) * 0.08F
         );
         this.floatValue2 = humanize(
            f6,
            this.floatValue2,
            9.0F * this.motorNoiseModel.gain(MotorNoiseModel.Axis.PITCH, i != 0) * f8,
            2.25F,
            this.motorNoiseModel.noise(MotorNoiseModel.Axis.PITCH) * 0.06F
         );
         this.floatValue2 = deadzone(this.floatValue2 + this.motorNoiseModel.wristPitch(this.floatValue), f6);
         RotationAngles rotationAngles = this.rotationFilter.filter(new RotationAngles(f, f2), new RotationAngles(f + this.floatValue, f2 + this.floatValue2));
         return new float[]{rotationAngles.yaw, rotationAngles.pitch};
      } else {
         if (!this.flag) {
            this.floatValue3 = this.randomGain();
         }

         this.flag = true;
         this.floatValue = this.floatValue2 = 0.0F;
         return new float[]{f, f2};
      }
   }

   private static float humanize(float f9, float f10, float f11, float f12, float f13) {
      float f14 = MathHelper.clamp(f9 * 0.32F * (1.0F + f13), -f11, f11);
      return deadzone(f10 + MathHelper.clamp(f14 - f10, -f12, f12), f9);
   }

   private static float deadzone(float f15, float f16) {
      return Math.signum(f15) != Math.signum(f16) ? 0.0F : Math.copySign(Math.min(Math.abs(f15), Math.abs(f16)), f16);
   }

   private float randomGain() {
      return 0.8F + (float)this.splittableRandom.nextDouble() * 1.2F;
   }

   public boolean shouldStrafe(double d, double d2, boolean flag3) {
      if (flag3 && !(d <= 0.0)) {
         if (this.z) {
            if (d <= normalizedSpeed(d2) + 0.04) {
               this.z = false;
            }
         } else if (d > 0.4) {
            if (this.intValue < 0) {
               this.intValue = this.splittableRandom.nextInt(1, 5);
            } else if (--this.intValue <= 0) {
               this.z = true;
               this.intValue = -1;
            }
         } else {
            this.intValue = -1;
         }

         return this.z;
      } else {
         this.z = false;
         this.intValue = -1;
         return false;
      }
   }

   public boolean isZ() {
      return this.z;
   }

   public static double normalizedSpeed(double d3) {
      return Math.max(0.0, d3) * 0.546 / 0.45399999999999996;
   }

   public PlayerInput inputToward(float f17, Vec3d vec) {
      double d4 = Math.toDegrees(Math.atan2(vec.z, vec.x)) - 90.0;
      double d5 = MathHelper.wrapDegrees(d4 - f17);
      int i2 = (int)Math.round(d5 / 45.0);
      if (i2 == -4) {
         i2 = 4;
      }

      if (this.intValue2 != Integer.MIN_VALUE && Math.abs(MathHelper.wrapDegrees(d5 - this.intValue2 * 45.0)) < 28.5) {
         i2 = this.intValue2;
      }

      this.intValue2 = i2;
      float[] fs = Aura.sinCos(f17 + i2 * 45.0, f17);
      return new PlayerInput(fs[0] > 0.0F, fs[0] < 0.0F, fs[1] > 0.0F, fs[1] < 0.0F, false, false, false);
   }

   public static Vec2f movementOf(PlayerInput playerInput) {
      float f18 = playerInput.forward() == playerInput.backward() ? 0.0F : (playerInput.forward() ? 1.0F : -1.0F);
      float f19 = playerInput.left() == playerInput.right() ? 0.0F : (playerInput.left() ? 1.0F : -1.0F);
      return new Vec2f(f19, f18).normalize();
   }

   public static double forwardOffset(Vec3d vec2, Vec3d vec3, Direction direction) {
      return (vec3.x - vec2.x) * direction.getOffsetX() + (vec3.z - vec2.z) * direction.getOffsetZ();
   }

   public static double lateralOffset(Vec3d vec4, Vec3d vec5, Direction direction2) {
      Direction direction3 = direction2.rotateYClockwise();
      return (vec5.x - vec4.x) * direction3.getOffsetX() + (vec5.z - vec4.z) * direction3.getOffsetZ();
   }

   public static Vec3d projectOnLane(Vec3d vec6, Vec3d vec7, Direction direction4) {
      Direction direction5 = direction4.rotateYClockwise();
      double d6 = lateralOffset(vec6, vec7, direction4);
      return new Vec3d(direction4.getOffsetX() * 1.5 + direction5.getOffsetX() * d6, 0.0, direction4.getOffsetZ() * 1.5 + direction5.getOffsetZ() * d6);
   }
}
