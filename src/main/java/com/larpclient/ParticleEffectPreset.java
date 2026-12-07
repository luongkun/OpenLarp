package com.larpclient;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import net.minecraft.particle.ParticleEffect;
import net.minecraft.particle.ParticleTypes;
import net.minecraft.util.math.Vec3d;

public final class ParticleEffectPreset {
   public static final List<String> STRINGS = List.of(
      "Ripple", "Shockwave", "Rune", "Bloom", "Corona", "Vortex", "Spectrum", "Cloud", "End Rod", "Crit", "Flame", "Soul Flame", "Happy Villager"
   );

   public static int indexOf(String text) {
      int i = STRINGS.indexOf(text);
      return i >= 0 && i < 7 ? i : -1;
   }

   public static boolean isCustom(String text2) {
      return STRINGS.indexOf(text2) >= 7;
   }

   public static boolean contains(String text3) {
      return STRINGS.contains(text3);
   }

   public static ParticleEffect effectOf(String text4) {
      return switch (text4) {
         case "Cloud" -> ParticleTypes.CLOUD;
         case "End Rod" -> ParticleTypes.END_ROD;
         case "Crit" -> ParticleTypes.CRIT;
         case "Flame" -> ParticleTypes.FLAME;
         case "Soul Flame" -> ParticleTypes.SOUL_FIRE_FLAME;
         case "Happy Villager" -> ParticleTypes.HAPPY_VILLAGER;
         default -> null;
      };
   }

   public static List<Vec3d> burstPoints(Vec3d vec, double d, int i2) {
      int i3 = Math.clamp((long)i2, 4, 64);
      ArrayList list = new ArrayList(i3);

      for (int i4 = 0; i4 < i3; i4++) {
         double d2 = (Math.PI * 2) * i4 / i3;
         list.add(vec.add(Math.cos(d2) * d, 0.05, Math.sin(d2) * d));
      }

      return List.copyOf(list);
   }

   private ParticleEffectPreset() {
   }

   public record Snapshot(Vec3d source, double born, float seed) {
   }

   public static final class State {
      private final ArrayList<ParticleEffectPreset.Snapshot> snapshots = new ArrayList<>();

      public void add(ParticleEffectPreset.Snapshot snapshot) {
         if (this.snapshots.size() == 6) {
            this.snapshots.removeFirst();
         }

         this.snapshots.add(snapshot);
      }

      public void prune(double d3, double d4) {
         this.snapshots.removeIf(arg -> d3 - arg.born() >= d4);
      }

      public List<ParticleEffectPreset.Snapshot> unmodifiableList() {
         return Collections.unmodifiableList(this.snapshots);
      }

      public void clear() {
         this.snapshots.clear();
      }
   }
}
