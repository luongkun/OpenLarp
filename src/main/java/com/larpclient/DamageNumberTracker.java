package com.larpclient;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Random;
import java.util.function.Predicate;

public final class DamageNumberTracker {
   public static final int INT_VALUE = 512;
   public static final int x = 256;
   public static final double DOUBLE_VALUE = 2.5;
   private final HashMap<Integer, DamageNumberTracker.HealthSample> healthSampleByInteger = new HashMap<>();
   private final HashMap<Integer, DamageNumberTracker.Cooldown> cooldownByInteger = new HashMap<>();
   private final ArrayList<DamageNumberTracker.Pending> pendings = new ArrayList<>();
   private final Random random;

   public DamageNumberTracker(long l) {
      this.random = new Random(l);
   }

   public void clear() {
      this.healthSampleByInteger.clear();
      this.cooldownByInteger.clear();
      this.pendings.clear();
   }

   public int size2() {
      return this.pendings.size();
   }

   public int size() {
      return this.healthSampleByInteger.size();
   }

   public void clearCooldown(int i) {
      this.cooldownByInteger.remove(i);
   }

   public void recordHealth(int i2, Object obj, float f, double d) {
      if (obj != null && Float.isFinite(f) && Double.isFinite(d) && (this.cooldownByInteger.size() < 512 || this.cooldownByInteger.containsKey(i2))) {
         this.cooldownByInteger.put(i2, new DamageNumberTracker.Cooldown(obj, d + 2.5));
         DamageNumberTracker.HealthSample healthSample = this.healthSampleByInteger.get(i2);
         if ((healthSample == null || healthSample.identity != obj) && this.healthSampleByInteger.size() < 512) {
            this.healthSampleByInteger.put(i2, new DamageNumberTracker.HealthSample(obj, f, d));
         }
      }
   }

   public void recordDamage(int i3, Object obj2, float f2, double d2, double d3, double d4, double d5, boolean flag, double d6, double d7) {
      if (obj2 != null
         && Float.isFinite(f2)
         && Double.isFinite(d6)
         && Double.isFinite(d2)
         && Double.isFinite(d3)
         && Double.isFinite(d4)
         && Double.isFinite(d5)
         && Double.isFinite(d7)
         && !(d7 <= 0.0)) {
         DamageNumberTracker.HealthSample healthSample2 = this.healthSampleByInteger.get(i3);
         if (healthSample2 != null || this.healthSampleByInteger.size() < 512) {
            this.healthSampleByInteger.put(i3, new DamageNumberTracker.HealthSample(obj2, f2, d6));
            if (healthSample2 != null && healthSample2.identity == obj2) {
               float f3 = healthSample2.value - f2;
               DamageNumberTracker.Cooldown cooldown = this.cooldownByInteger.get(i3);
               int i4 = cooldown != null && cooldown.identity == obj2 && d6 <= cooldown.until ? 1 : 0;
               if (f3 > 0.0F && (flag || i4 != 0)) {
                  if (this.pendings.size() >= 256) {
                     this.pendings.removeFirst();
                  }

                  this.pendings
                     .add(
                        new DamageNumberTracker.Pending(
                           obj2,
                           formatDamage(f3),
                           f3,
                           d2 + this.random.nextDouble(-0.25, 0.25),
                           d3 + d5 * 0.62 + this.random.nextDouble(-0.05, 0.12),
                           d4 + this.random.nextDouble(-0.25, 0.25),
                           d6,
                           Math.clamp(d7, 0.3, 2.5)
                        )
                     );
               }
            } else {
               this.cooldownByInteger.remove(i3);
            }
         }
      }
   }

   public void prune(double d8, Predicate<Object> filter) {
      this.healthSampleByInteger.entrySet().removeIf(arg -> d8 - arg.getValue().seen > 2.5 || filter.test(arg.getValue().identity));
      this.cooldownByInteger.entrySet().removeIf(arg -> d8 > arg.getValue().until || filter.test(arg.getValue().identity));
      this.pendings.removeIf(arg -> d8 - arg.born >= arg.lifetime || filter.test(arg.owner));
   }

   public List<DamageNumberTracker.Marker> activeMarkers(double d9) {
      ArrayList list = new ArrayList(this.pendings.size());

      for (DamageNumberTracker.Pending pending : this.pendings) {
         double d10 = Math.clamp((d9 - pending.born) / pending.lifetime, 0.0, 1.0);
         if (!(d10 >= 1.0)) {
            list.add(new DamageNumberTracker.Marker(pending.text, pending.damage, pending.x, pending.y + d10 * 0.55, pending.z, 1.0 - d10, 1.0 + 0.12 * (1.0 - d10)));
         }
      }

      return List.copyOf(list);
   }

   public static String formatDamage(float f4) {
      return BigDecimal.valueOf((double)f4).setScale(1, RoundingMode.HALF_UP).toPlainString();
   }

   public static int damageColor(float f5) {
      return f5 >= 5.0F ? -48060 : (f5 >= 3.0F ? -22016 : (f5 >= 1.0F ? -171 : -11141291));
   }

   private record Cooldown(Object identity, double until) {
   }

   private record HealthSample(Object identity, float value, double seen) {
   }

   public record Marker(String text, float damage, double x, double y, double z, double opacity, double scale) {
   }

   private record Pending(Object owner, String text, float damage, double x, double y, double z, double born, double lifetime) {
   }
}
