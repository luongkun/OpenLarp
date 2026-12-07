package com.larpclient;

import java.util.List;
import java.util.function.Predicate;

public final class VanillaEffectFilters {
   public static final List<String> STRINGS = List.of(
      "hurtCam",
      "scoreboard",
      "bossBar",
      "portal",
      "fire",
      "clip",
      "water",
      "nausea",
      "blindness",
      "darkness",
      "pumpkin",
      "fov",
      "breakParticles",
      "weather",
      "glowing",
      "lava"
   );
   public static final List<String> STRINGS2 = List.of("beacon", "weatherSound", "phantoms", "waterSound", "lavaSound");

   private VanillaEffectFilters() {
   }

   public static boolean hidesScreenOverlay(Predicate<String> filter) {
      return filter.test("nausea") || filter.test("blindness") || filter.test("darkness");
   }

   public static boolean hidesOverlay(Predicate<String> filter2) {
      return hidesScreenOverlay(filter2);
   }

   public static boolean isMuted(String text, Predicate<String> filter3) {
      if (text == null) {
         return false;
      } else {
         int i = text.indexOf(58);
         String text2;
         if (i < 0) {
            text2 = text;
         } else {
            if (!text.substring(0, i).equals("minecraft")) {
               return false;
            }

            text2 = text.substring(i + 1);
         }
         return switch (text2) {
            case "block.beacon.activate", "block.beacon.ambient", "block.beacon.power_select", "block.beacon.deactivate" -> filter3.test("beacon");
            case "weather.rain", "weather.rain.above", "entity.lightning_bolt.thunder" -> filter3.test("weatherSound");
            case "entity.parrot.imitate.phantom", "entity.phantom.ambient", "entity.phantom.bite", "entity.phantom.flap", "entity.phantom.death", "entity.phantom.hurt", "entity.phantom.swoop" -> filter3.test(
               "phantoms"
            );
            case "ambient.underwater.enter", "ambient.underwater.exit", "ambient.underwater.loop", "ambient.underwater.loop.additions", "ambient.underwater.loop.additions.rare", "ambient.underwater.loop.additions.ultra_rare" -> filter3.test(
               "waterSound"
            );
            case "block.lava.ambient", "block.lava.pop" -> filter3.test("lavaSound");
            default -> false;
         };
      }
   }
}
