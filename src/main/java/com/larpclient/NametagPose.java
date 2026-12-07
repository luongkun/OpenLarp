package com.larpclient;

public final class NametagPose {
   private NametagPose() {
   }

   public static NametagPose.Pose pose(boolean flag, boolean flag2, boolean flag3, double d, double d2, double d3, double d4, double d5) {
      if (flag3) {
         return new NametagPose.Pose(-d3 + 0.1125, 0.0, 0.0, 0.0, true);
      } else if (flag) {
         double d7 = d5 + 0.005;
         return new NametagPose.Pose(d7, d2 * Math.PI * 2.0, Math.PI / 2, 0.0, false);
      } else if (flag2) {
         double d6 = d / 8.0 + d2 * Math.PI * 2.0;
         return new NametagPose.Pose(
            0.1 + Math.sin(d6) * 0.02,
            d2 * Math.PI * 2.0 + d * 0.004,
            (Math.PI / 2) + Math.toRadians(Math.sin(d6 * 0.7) * 4.0),
            Math.toRadians(Math.cos(d6 * 0.5) * 3.0),
            false
         );
      } else {
         return new NametagPose.Pose(-d3 + 0.0625, d / 20.0 + d2, Math.toRadians(d * 7.5), Math.toRadians(d * 3.25), false);
      }
   }

   public record Pose(double height, double yaw, double pitch, double roll, boolean billboard) {
   }
}
