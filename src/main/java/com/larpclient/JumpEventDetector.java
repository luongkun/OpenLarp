package com.larpclient;

import net.minecraft.util.math.Vec3d;

public final class JumpEventDetector {
   private JumpEventDetector.Sample sample;
   private boolean flag;
   private boolean flag2;
   private Vec3d z;

   public void reset() {
      this.sample = null;
      this.flag = this.flag2 = false;
      this.z = null;
   }

   public JumpEventDetector.Result detect(JumpEventDetector.Sample sample2) {
      JumpEventDetector.Result result = this.detectNow(sample2);
      if (sample2.eligible && sample2.grounded && this.flag) {
         this.z = sample2.position;
      }

      return result;
   }

   public JumpEventDetector.Result detectNow(JumpEventDetector.Sample sample3) {
      if (this.sample != null
         && this.sample.world == sample3.world
         && this.sample.player == sample3.player
         && sample3.eligible
         && this.sample.eligible
         && !(this.sample.position.squaredDistanceTo(sample3.position) > 16.0)) {
         JumpEventDetector.Result result2 = JumpEventDetector.Result.NONE;
         if (sample3.grounded) {
            if (this.flag && this.flag2) {
               result2 = new JumpEventDetector.Result(JumpEventDetector.Event.LAND, sample3.position);
            }

            this.flag = true;
            this.flag2 = false;
            this.z = null;
         } else if (this.flag) {
            if (this.z != null && sample3.position.y > this.z.y + 0.001) {
               result2 = new JumpEventDetector.Result(JumpEventDetector.Event.JUMP, this.z);
            }

            this.flag2 = this.flag2 | this.sample.position.squaredDistanceTo(sample3.position) > 1.0E-6;
            this.z = null;
         }

         this.sample = sample3;
         return result2;
      } else {
         this.reset();
         this.sample = sample3;
         return JumpEventDetector.Result.NONE;
      }
   }

   public static boolean matches(String text, JumpEventDetector.Event event2) {
      return event2 != JumpEventDetector.Event.NONE && (text.equals("Both") || text.equals(event2 == JumpEventDetector.Event.JUMP ? "Jump" : "Land"));
   }

   public static enum Event {
      NONE,
      JUMP,
      LAND;
   }

   public record Result(JumpEventDetector.Event event, Vec3d source) {
      public static final JumpEventDetector.Result NONE = new JumpEventDetector.Result(JumpEventDetector.Event.NONE, Vec3d.ZERO);
   }

   public record Sample(Object world, Object player, Vec3d position, boolean grounded, boolean eligible) {
   }
}
