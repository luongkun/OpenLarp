package com.larpclient;

import net.minecraft.util.PlayerInput;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec2f;
import net.minecraft.util.math.Vec3d;

public final class FreecamMotion {
   private PlayerInput playerInput = PlayerInput.DEFAULT;
   private int intValue;
   private double doubleValue = 1.0;

   public static Vec3d velocity(float f, PlayerInput playerInput2, double d, double d2, boolean flag) {
      double d3 = axis(playerInput2.forward(), playerInput2.backward());
      double d4 = axis(playerInput2.left(), playerInput2.right());
      double d5 = axis(playerInput2.jump(), playerInput2.sneak());
      double d6 = Math.toRadians(f);
      double d7 = d * (flag ? 0.5 : 1.0);
      return new Vec3d(
         (-Math.sin(d6) * d3 + Math.cos(d6) * d4) * d7, d5 * d7 * d2, (Math.cos(d6) * d3 + Math.sin(d6) * d4) * d7
      );
   }

   public void applyInput(PlayerInput playerInput3, boolean flag2, boolean flag3) {
      this.reset();
      this.playerInput = flag3 ? playerInput3 : PlayerInput.DEFAULT;
      if (flag2) {
         this.playerInput = merge(this.playerInput, new PlayerInput(false, false, false, false, false, true, false));
      }

      this.intValue = 40;
   }

   public void tick(PlayerInput playerInput4, boolean flag4, boolean flag5, boolean flag6, Vec2f vec2f, Vec3d vec, float f2, boolean flag7) {
      if (!flag7) {
         if (this.intValue <= 0) {
            return;
         }

         this.intValue--;
      }

      if (flag4 && flag5) {
         this.playerInput = merge(this.playerInput, playerInput4);
      }

      if (flag6) {
         this.playerInput = merge(this.playerInput, new PlayerInput(false, false, false, false, false, true, false));
      }

      if (flag4) {
         this.playerInput = merge(this.playerInput, new PlayerInput(vec2f.y > 0.02, vec2f.y < -0.02, vec2f.x > 0.02, vec2f.x < -0.02, false, false, false));
         if ((!flag7 || !this.playerInput.forward() && !this.playerInput.backward() && !this.playerInput.left() && !this.playerInput.right())
            && !(vec.horizontalLengthSquared() < 1.0E-8)) {
            double d8 = Math.toRadians(f2);
            double d9 = -vec.x * Math.sin(d8) + vec.z * Math.cos(d8);
            double d10 = -vec.z * Math.sin(d8) - vec.x * Math.cos(d8);
            int i = Math.abs(d9) >= Math.abs(d10) ? 1 : 0;
            this.playerInput = merge(
               this.playerInput,
               new PlayerInput(
                  i != 0 && d9 > 0.01, i != 0 && d9 < -0.01, i == 0 && d10 > 0.01, i == 0 && d10 < -0.01, false, false, false
               )
            );
         }
      }
   }

   public PlayerInput filterInput(PlayerInput playerInput5, boolean flag8) {
      PlayerInput playerInput6 = flag8
         ? merge(this.playerInput, new PlayerInput(playerInput5.forward(), playerInput5.backward(), playerInput5.left(), playerInput5.right(), false, playerInput5.sneak(), playerInput5.sprint()))
         : this.playerInput;
      if (flag8) {
         this.playerInput = new PlayerInput(
            this.playerInput.forward() && !playerInput5.backward(),
            this.playerInput.backward() && !playerInput5.forward(),
            this.playerInput.left() && !playerInput5.right(),
            this.playerInput.right() && !playerInput5.left(),
            this.playerInput.jump(),
            this.playerInput.sneak(),
            this.playerInput.sprint()
         );
      }

      return playerInput6;
   }

   public static Vec2f movementOf(PlayerInput playerInput7) {
      return new Vec2f(axis(playerInput7.left(), playerInput7.right()), axis(playerInput7.forward(), playerInput7.backward())).normalize();
   }

   public boolean shouldBoost(double d11, double d12, boolean flag9) {
      if (Double.isFinite(d11) && d11 != 0.0) {
         if (flag9) {
            this.doubleValue = Math.clamp(this.doubleValue * (d11 > 0.0 ? 1.2 : 0.8333333333333334), 0.1 / d12, 50.0 / d12);
         }

         return true;
      } else {
         return false;
      }
   }

   public double scaleSpeed(double d13, boolean flag10) {
      return flag10 ? Math.clamp(d13 * this.doubleValue, 0.1, 50.0) : d13;
   }

   public void resetSpeed() {
      this.doubleValue = 1.0;
   }

   public void resetInput() {
      this.playerInput = PlayerInput.DEFAULT;
      this.intValue = 0;
   }

   public void reset() {
      this.resetInput();
      this.resetSpeed();
   }

   public static FreecamMotion.ChunkWindow chunkWindow(Vec3d vec2, int i2, int i3, int i4, int i5) {
      int i6 = MathHelper.floor(vec2.x) >> 4;
      int i7 = MathHelper.floor(vec2.z) >> 4;
      int i8 = Math.max(Math.abs(i6 - i2), Math.abs(i7 - i3));
      int i9 = Math.clamp((long)i4, 2, 32);
      int i10 = Math.max(2, i5);
      int i11 = Math.max(i10, Math.clamp((long)Math.max(i9, i8 / 2 + 3), 2, 32));
      int i12 = i8 > i9 ? i2 + (i6 - i2) / 2 : i6;
      int i13 = i8 > i9 ? i3 + (i7 - i3) / 2 : i7;
      int i14 = i11 - i10;
      return new FreecamMotion.ChunkWindow(Math.clamp((long)i12, i2 - i14, i2 + i14), Math.clamp((long)i13, i3 - i14, i3 + i14), i11);
   }

   private static float axis(boolean flag11, boolean flag12) {
      return (flag11 ? 1 : 0) - (flag12 ? 1 : 0);
   }

   public static PlayerInput merge(PlayerInput playerInput8, PlayerInput playerInput9) {
      return new PlayerInput(
         playerInput8.forward() || playerInput9.forward(),
         playerInput8.backward() || playerInput9.backward(),
         playerInput8.left() || playerInput9.left(),
         playerInput8.right() || playerInput9.right(),
         playerInput8.jump() || playerInput9.jump(),
         playerInput8.sneak() || playerInput9.sneak(),
         playerInput8.sprint() || playerInput9.sprint()
      );
   }

   public record ChunkWindow(int x, int z, int radius) {
   }
}
