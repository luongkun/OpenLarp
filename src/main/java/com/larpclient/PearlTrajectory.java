package com.larpclient;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;
import net.minecraft.util.math.Box;
import net.minecraft.util.math.MathHelper;
import net.minecraft.util.math.Vec3d;

public final class PearlTrajectory {
   public static final double DOUBLE_VALUE = 1.5;
   public static final double DOUBLE_VALUE2 = 0.03;
   public static final double DOUBLE_VALUE3 = 0.99;
   public static final double DOUBLE_VALUE4 = 0.8;
   public static final double DOUBLE_VALUE5 = 0.0172275;
   public static final double DOUBLE_VALUE6 = 0.1F;
   public static final int INT_VALUE = 60;
   static final int INT_VALUE2 = 8;
   static final double DOUBLE_VALUE7 = 0.15625;
   static final double DOUBLE_VALUE8 = 0.15F;
   static final double DOUBLE_VALUE9 = 0.3125;
   static final double DOUBLE_VALUE10 = 0.3F;
   static final double DOUBLE_VALUE11 = 1.8F;
   private static final double DOUBLE_VALUE12 = 0.0103365;
   private static final Vec3d[] VEC3DS = new Vec3d[]{
      Vec3d.ZERO,
      new Vec3d(0.0103365, 0.0, 0.0),
      new Vec3d(-0.0103365, 0.0, 0.0),
      new Vec3d(0.0, 0.0103365, 0.0),
      new Vec3d(0.0, -0.0103365, 0.0),
      new Vec3d(0.0, 0.0, 0.0103365),
      new Vec3d(0.0, 0.0, -0.0103365)
   };
   public static final PearlTrajectory.Collider COLLIDER = new PearlTrajectory.EmptyCollider();

   public static PearlTrajectory.Path simulate(PearlTrajectory.PearlState pearlState, PearlTrajectory.Collider collider) {
      PearlTrajectory.Path path = new PearlTrajectory.Path();
      Vec3d vec = pearlState.position();
      Vec3d vec2 = pearlState.velocity();

      for (int i = 0; i < 60; i++) {
         double d = collider.water(vec) ? 0.8 : 0.99;
         vec2 = new Vec3d(vec2.x, vec2.y - 0.03, vec2.z).multiply(d);
         Vec3d vec3 = vec.add(vec2);
         double d2 = collider.clip(vec, vec3);
         path.vec3ds[i] = vec;
         path.vec3ds2[i] = d2 < 1.0 ? vec.add(vec2.multiply(d2)) : vec3;
         path.doubles[i] = chargeFactor(pearlState.age() + i + 1);
         path.intValue = i + 1;
         if (d2 < 1.0) {
            path.vec3d = path.vec3ds2[i];
            break;
         }

         vec = vec3;
      }

      return path;
   }

   public static List<PearlTrajectory.Path> backtrace(PearlTrajectory.PearlState pearlState2, PearlTrajectory.Collider collider2) {
      ArrayList list = new ArrayList(3);
      list.add(simulate(pearlState2, collider2));
      list.add(simulate(pearlState2.step(collider2), collider2));
      if (pearlState2.age() > 0) {
         list.add(simulate(pearlState2.back(), collider2));
      }

      return list;
   }

   public static List<PearlTrajectory.Path> sweep(Vec3d vec4, Vec3d vec5, Vec3d vec6, int i2, PearlTrajectory.Collider collider3) {
      List list2 = backtrace(PearlTrajectory.PearlState.thrown(vec4, vec5, vec6).after(i2, collider3), collider3);

      for (int i3 = 1; i3 < VEC3DS.length; i3++) {
         list2.add(simulate(PearlTrajectory.PearlState.thrown(vec4, vec5.add(VEC3DS[i3]), vec6).after(i2, collider3), collider3));
      }

      return list2;
   }

   public static List<PearlTrajectory.Path> trajectories(Vec3d vec7, Vec3d vec8, Vec3d vec9, PearlTrajectory.Collider collider4) {
      ArrayList list3 = new ArrayList(VEC3DS.length);

      for (Vec3d vec10 : VEC3DS) {
         list3.add(simulate(PearlTrajectory.PearlState.thrown(vec7, vec8.add(vec10), vec9), collider4));
      }

      return list3;
   }

   public static PearlTrajectory.Aim aim(Vec3d vec11, float f, float f2, Vec3d vec12, PearlTrajectory.Collider collider5, double d3) {
      float f3 = Math.max(-90.0F, Math.min(f2, 0.0F));
      int i4 = 0;

      while (true) {
         float f4 = Math.max(-90.0F, f3 - i4);
         Vec3d vec13 = direction(f, f4);
         if (impact(simulate(PearlTrajectory.PearlState.thrown(vec11, vec13, vec12), collider5), vec11, vec13.multiply(1.5).add(vec12), collider5) != null) {
            PearlTrajectory.Plan plan2 = refinePlan(trajectories(vec11, vec13, vec12, collider5), vec11, vec12, vec13, collider5);
            if (plan2 != null && plan2.reliability() >= d3) {
               return new PearlTrajectory.Aim(f4, plan2);
            }
         }

         if (f4 <= -90.0F) {
            return null;
         }

         i4++;
      }
   }

   public static double chargeFactor(int i5) {
      return Math.max(0.0F, Math.min(0.3F, (i5 - 2) / 20.0F));
   }

   static Box hitbox(Vec3d vec14) {
      return new Box(vec14.x - 0.15625, vec14.y - 0.15F, vec14.z - 0.15625, vec14.x + 0.15625, vec14.y - 0.15F + 0.3125, vec14.z + 0.15625);
   }

   static Box sweepBox(Vec3d vec15) {
      return new Box(vec15.x - 0.3F, vec15.y, vec15.z - 0.3F, vec15.x + 0.3F, vec15.y + 1.8F, vec15.z + 0.3F);
   }

   public static Vec3d direction(float f5, float f6) {
      float f7 = (float) (Math.PI / 180.0);
      return new Vec3d(
            -MathHelper.sin(f5 * f7) * MathHelper.cos(f6 * f7), -MathHelper.sin(f6 * f7), MathHelper.cos(f5 * f7) * MathHelper.cos(f6 * f7)
         )
         .normalize();
   }

   public static PearlTrajectory.Impact impact(PearlTrajectory.Path path2, Vec3d vec16, Vec3d vec17, PearlTrajectory.Collider collider6) {
      for (int i6 = 0; i6 < path2.intValue; i6++) {
         Vec3d vec18 = vec16.add(vec17.multiply(i6));
         if (!hitbox(vec18).expand(path2.doubles[i6]).raycast(path2.vec3ds[i6], path2.vec3ds2[i6]).isEmpty()) {
            if (i6 > 0 && collider6.clip(vec16, vec18) < 1.0) {
               return null;
            }

            Vec3d vec19 = path2.vec3ds[i6];
            boolean flag = sweepBox(vec19).expand(chargeFactor(i6 + 1)).raycast(vec18, vec18.add(vec17)).isPresent();
            return new PearlTrajectory.Impact(i6 + 1, vec19, flag);
         }
      }

      return null;
   }

   public static PearlTrajectory.Plan refinePlan(List<PearlTrajectory.Path> list4, Vec3d vec20, Vec3d vec21, Vec3d vec22, PearlTrajectory.Collider collider7) {
      Vec3d vec23 = vec22.normalize();
      PearlTrajectory.Impact impact2 = impact(list4.get(0), vec20, vec23.multiply(1.5).add(vec21), collider7);
      return impact2 == null ? null : planFor(list4, vec20, vec21, vec23, impact2);
   }

   private static PearlTrajectory.Plan planFor(List<PearlTrajectory.Path> list5, Vec3d vec24, Vec3d vec25, Vec3d vec26, PearlTrajectory.Impact impact3) {
      int i7 = 0;
      int i8 = 0;

      for (PearlTrajectory.Path path3 : list5) {
         for (Vec3d vec27 : VEC3DS) {
            i8++;
            if (impact(path3, vec24, vec26.add(vec27).multiply(1.5).add(vec25), COLLIDER) != null) {
               i7++;
            }
         }
      }

      return new PearlTrajectory.Plan(vec26, impact3, i7, i8);
   }

   public static PearlTrajectory.Plan bestPlan(List<PearlTrajectory.Path> list6, Vec3d vec28, Vec3d vec29, PearlTrajectory.Collider collider8) {
      PearlTrajectory.Path path4 = list6.get(0);
      Vec3d vec30 = vec28.add(0.0, 0.006249994F, 0.0);
      ArrayList list7 = new ArrayList();

      for (int i9 = 1; i9 < path4.intValue; i9++) {
         Vec3d vec31 = vec30.add(vec29.multiply(i9));
         Vec3d vec32 = path4.vec3ds[i9];
         Vec3d vec33 = path4.vec3ds2[i9].subtract(vec32);
         double d4 = vec33.lengthSquared();
         if (!(d4 < 1.0E-9)) {
            Vec3d vec34 = vec32.subtract(vec31);
            double d5 = 1.5 * i9;
            double d6 = 2.0 * vec33.dotProduct(vec34);
            double d7 = vec34.lengthSquared() - d5 * d5;
            double d8 = d6 * d6 - 4.0 * d4 * d7;
            if (!(d8 < 0.0)) {
               double d9 = (0.15625 + path4.doubles[i9]) / Math.sqrt(d4);
               double d10 = Math.sqrt(d8);

               for (double d11 : new double[]{(-d6 - d10) / (2.0 * d4), (-d6 + d10) / (2.0 * d4)}) {
                  if (d11 >= -d9 && d11 <= 1.0 + d9) {
                     list7.add(vec32.add(vec33.multiply(d11)).subtract(vec31));
                  }
               }
            }
         }
      }

      ArrayList<PearlTrajectory.Plan> list8 = new ArrayList<>();

      for (Vec3d vec35 : (Iterable<Vec3d>) (Iterable<?>) list7) {
         if (!(vec35.lengthSquared() < 1.0E-12)) {
            Vec3d vec36 = vec35.normalize();
            PearlTrajectory.Impact impact4 = impact(path4, vec28, vec36.multiply(1.5).add(vec29), collider8);
            if (impact4 != null) {
               list8.add(new PearlTrajectory.Plan(vec36, impact4, 0, 0));
            }
         }
      }

      list8.sort(Comparator.comparingInt(arg -> arg.nominal().tick()));
      PearlTrajectory.Plan plan3 = null;

      for (int i10 = 0; i10 < Math.min(8, list8.size()); i10++) {
         PearlTrajectory.Plan plan4 = planFor(list6, vec28, vec29, list8.get(i10).direction(), list8.get(i10).nominal());
         if (plan3 == null || plan4.score() > plan3.score()) {
            plan3 = plan4;
         }
      }

      return plan3;
   }

   private PearlTrajectory() {
   }

   public record Aim(float pitch, PearlTrajectory.Plan plan) {
   }

   public interface Collider {
      double clip(Vec3d var1, Vec3d var2);

      boolean water(Vec3d var1);
   }

   private static final class EmptyCollider implements PearlTrajectory.Collider {
      @Override
      public double clip(Vec3d vec37, Vec3d vec38) {
         return 1.0;
      }

      @Override
      public boolean water(Vec3d vec39) {
         return false;
      }
   }

   public record Impact(int tick, Vec3d point, boolean burst) {
   }

   public static final class Path {
      final Vec3d[] vec3ds = new Vec3d[60];
      final Vec3d[] vec3ds2 = new Vec3d[60];
      final double[] doubles = new double[60];
      int intValue;
      Vec3d vec3d;

      public int getTicks() {
         return this.intValue;
      }

      public Vec3d getLanding() {
         return this.vec3d;
      }
   }

   public record PearlState(Vec3d position, Vec3d velocity, int age) {
      public static PearlTrajectory.PearlState thrown(Vec3d vec40, Vec3d vec41, Vec3d vec42) {
         return new PearlTrajectory.PearlState(vec40.subtract(0.0, 0.1F, 0.0), vec41.multiply(1.5).add(vec42), 0);
      }

      public PearlTrajectory.PearlState step(PearlTrajectory.Collider collider9) {
         double d12 = collider9.water(this.position) ? 0.8 : 0.99;
         Vec3d vec43 = new Vec3d(this.velocity.x, this.velocity.y - 0.03, this.velocity.z).multiply(d12);
         return new PearlTrajectory.PearlState(this.position.add(vec43), vec43, this.age + 1);
      }

      public PearlTrajectory.PearlState back() {
         return new PearlTrajectory.PearlState(
            this.position.subtract(this.velocity), this.velocity.multiply(1.0101010101010102).add(0.0, 0.03, 0.0), this.age - 1
         );
      }

      public PearlTrajectory.PearlState after(int i11, PearlTrajectory.Collider collider10) {
         PearlTrajectory.PearlState pearlState3 = this;

         for (int i12 = 0; i12 < i11; i12++) {
            pearlState3 = pearlState3.step(collider10);
         }

         return pearlState3;
      }
   }

   public record Plan(Vec3d direction, PearlTrajectory.Impact nominal, int score, int samples) {
      public double reliability() {
         return this.samples == 0 ? 0.0 : (double)this.score / this.samples;
      }
   }
}
