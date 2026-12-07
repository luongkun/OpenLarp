package com.larpclient;

import com.larpclient.module.ChunkFinderModule;
import com.larpclient.module.FakePay;
import com.larpclient.module.FakeSpawner;
import com.larpclient.module.Module;
import com.larpclient.module.Performance;
import com.larpclient.module.StorageESP;
import java.util.Comparator;
import java.util.List;
import java.util.Set;

public enum GuiCategory {
   FAVORITES("Favorites", "star"),
   COMBAT("Combat", "swords"),
   MOVEMENT("Movement", "footprints"),
   PLAYER("Player", "user"),
   VISUALS("Visuals", "eye"),
   COSMETICS("Cosmetics", "paintbrush"),
   BASE_FINDING("Base Finding", "search"),
   MISC("Misc", "list");

   public final String text;
   public final String text2;
   private static final Set<String> STRING_SET = Set.of("AutoArmor", "AutoGap", "Fake Lag");
   private static final Set<String> STRING_SET2 = Set.of("IgnoreEntity");
   private static final Set<String> STRING_SET3 = Set.of("Freecam", "SmoothCamera", "TargetHUD", "CustomCrosshair", "Damage Markers", "Stretched Res");
   private static final Set<String> STRING_SET4 = Set.of("Light Debug", "Motion Scanner", "Prime Chunk Finder", "Holes ESP");
   private static final Set<String> STRING_SET5 = Set.of(
      "Animations",
      "ViewModel",
      "Sword Models",
      "Player Trail",
      "HitFX",
      "Hit Sounds",
      "Click Pulse",
      "JumpFX",
      "TargetAura",
      "SelfVisuals",
      "CustomSky",
      "Sky Shader",
      "China Hat",
      "Wings",
      "Headless Korblox",
      "Ambient Particles",
      "Item Physic",
      "EchoHand",
      "Hand Chams",
      "Flame Hands",
      "Player Model",
      "Skin Changer",
      "Capes",
      "Crystal Chams",
      "Walk Style",
      "Emotes",
      "Pets",
      "Crypto Pets",
      "Astral Weapon Trails",
      "Celestial Weather",
      "WorldLyrics",
      "KillFX",
      "GUI Animation",
      "3D UI",
      "World Menu",
      "Line Glyphs",
      "Pearl Particles",
      "No Block Rotation",
      "TimeChanger",
      "WorldColor",
      "Motion Blur",
      "Realistic Water",
      "Waving Foliage",
      "Wet Ground",
      "Snow Ground"
   );

   private GuiCategory(String text3, String text4) {
      this.text = text3;
      this.text2 = text4;
   }

   public boolean select(GuiCategory guiCategory, Runnable task) {
      if (this == guiCategory) {
         return false;
      } else {
         task.run();
         return true;
      }
   }

   public static GuiCategory categoryOf(Module module2) {
      if (module2.getName().equals("LARP") || module2.getName().equals("Name Changer") || module2 instanceof Performance) {
         return MISC;
      } else if (STRING_SET.contains(module2.getName())) {
         return COMBAT;
      } else if (STRING_SET2.contains(module2.getName())) {
         return PLAYER;
      } else if (STRING_SET3.contains(module2.getName())) {
         return VISUALS;
      } else if (STRING_SET5.contains(module2.getName())) {
         return COSMETICS;
      } else if (STRING_SET4.contains(module2.getName()) || module2 instanceof ChunkFinderModule || module2 instanceof StorageESP) {
         return BASE_FINDING;
      } else if (!(module2 instanceof FakeSpawner) && !(module2 instanceof FakePay)) {
         return switch (module2.getCategory()) {
            case COMBAT -> COMBAT;
            case MOVEMENT -> MOVEMENT;
            case PLAYER -> PLAYER;
            case RENDER, VISUALS -> VISUALS;
         };
      } else {
         return MISC;
      }
   }

   public boolean matches(Module module3, String text5, ClientPreferences clientPreferences) {
      if (!text5.isBlank()) {
         return SkyShaderSettings.matchScore(module3, text5) != Integer.MAX_VALUE;
      } else {
         return this == FAVORITES ? clientPreferences.isSkyModule(module3.getName()) : categoryOf(module3) == this;
      }
   }

   public List<Module> filter(List<Module> list2, String text6, ClientPreferences clientPreferences2) {
      return SkySelector.wrap(list2, clientPreferences2)
         .stream()
         .filter(arg2 -> this.matches(arg2, text6, clientPreferences2))
         .sorted(
            Comparator.<Module, Boolean>comparing(arg -> !clientPreferences2.isSkyModule(arg.getName()))
               .thenComparing(Module::getDisplayName, String.CASE_INSENSITIVE_ORDER)
               .thenComparing(Module::getName)
         )
         .toList();
   }

   public static GuiCategory fromName(String text7) {
      if (text7 == null) {
         return VISUALS;
      } else if (!text7.equals("RENDER") && !text7.equals("WORLD")) {
         try {
            return valueOf(text7);
         } catch (IllegalArgumentException e) {
            return VISUALS;
         }
      } else {
         return VISUALS;
      }
   }
}
