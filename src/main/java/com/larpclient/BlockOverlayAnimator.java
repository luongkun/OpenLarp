package com.larpclient;

import net.minecraft.util.math.Box;

public final class BlockOverlayAnimator {
   private Box box;
   private Box box2;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private double doubleValue5;

   public void reset() {
      this.box = this.box2 = null;
      this.doubleValue3 = this.doubleValue4 = 0.0;
   }

   public BlockOverlayAnimator.Frame frame(double d) {
      if (this.box2 == null) {
         return new BlockOverlayAnimator.Frame(null, 0.0);
      } else {
         double d2 = easeOut(this.doubleValue2 <= 0.0 ? 1.0 : (d - this.doubleValue) / this.doubleValue2);
         double d3 = easeOut((d - this.doubleValue5) / 0.1);
         return new BlockOverlayAnimator.Frame(
            new Box(
               lerp(this.box.minX, this.box2.minX, d2),
               lerp(this.box.minY, this.box2.minY, d2),
               lerp(this.box.minZ, this.box2.minZ, d2),
               lerp(this.box.maxX, this.box2.maxX, d2),
               lerp(this.box.maxY, this.box2.maxY, d2),
               lerp(this.box.maxZ, this.box2.maxZ, d2)
            ),
            lerp(this.doubleValue3, this.doubleValue4, d3)
         );
      }
   }

   public BlockOverlayAnimator.Frame frameFor(Box box3, double d4, double d5) {
      BlockOverlayAnimator.Frame frame2 = this.frame(d4);
      if (box3 != null && !box3.equals(this.box2)) {
         int i = frame2.bounds != null && !(frame2.alpha < 0.001) && !(box3.getCenter().distanceTo(frame2.bounds.getCenter()) > 8.0) ? 0 : 1;
         this.box = i != 0 ? box3 : frame2.bounds;
         this.box2 = box3;
         this.doubleValue = d4;
         this.doubleValue2 = Math.max(0.0, d5);
         if (i != 0) {
            this.doubleValue3 = 0.0;
            this.doubleValue4 = 1.0;
            this.doubleValue5 = d4;
         }
      }

      double d6 = box3 == null ? 0.0 : 1.0;
      if (d6 != this.doubleValue4) {
         this.doubleValue3 = frame2.alpha;
         this.doubleValue4 = d6;
         this.doubleValue5 = d4;
      }

      return this.frame(d4);
   }

   private static double easeOut(double d7) {
      d7 = Math.clamp(d7, 0.0, 1.0);
      return 1.0 - Math.pow(1.0 - d7, 3.0);
   }

   private static double lerp(double d8, double d9, double d10) {
      return d8 + (d9 - d8) * d10;
   }

   public record Frame(Box bounds, double alpha) {
   }
}
