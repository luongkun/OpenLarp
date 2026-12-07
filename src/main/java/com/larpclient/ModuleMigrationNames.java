package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.larpclient.module.Animations;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.stream.Stream;

public final class ModuleMigrationNames {
   private static final List<String> STRINGS = List.of(
      "NameProtect",
      "AntiAFK",
      "Aimbot",
      "HitBoxes",
      "InventoryMove",
      "LongJump",
      "Spider",
      "Velocity",
      "Grim anti-KB",
      "Derp",
      "Spin",
      "Particles",
      "NoHurtCam",
      "FastEat",
      "Render Animations"
   );
   private static final List<String> STRINGS2 = List.of(
      "FOV",
      "Players",
      "Mobs",
      "Animals",
      "Invisibles",
      "FOV Cone",
      "Indicator Width",
      "Visible Lines",
      "Hit Zone",
      "Zone Width",
      "Zone Opacity",
      "Zone Fill",
      "Zone Bloom",
      "Zone Motion"
   );
   private static final List<String> STRINGS3 = List.of("Bitcoin", "Solana", "Ethereum", "Litecoin");
   private static final Map<String, Double> DOUBLE_BY_STRING = Map.ofEntries(
      Map.entry("Item Scale", 0.4),
      Map.entry("Hand X", 0.0),
      Map.entry("Hand Y", 0.2),
      Map.entry("Hand Z", 0.0),
      Map.entry("Pitch", 0.0),
      Map.entry("Yaw", 0.0),
      Map.entry("Roll", 0.0),
      Map.entry("Right X", 0.0),
      Map.entry("Right Y", 0.0),
      Map.entry("Right Z", 0.0),
      Map.entry("Left X", 0.0),
      Map.entry("Left Y", 0.0),
      Map.entry("Left Z", 0.0)
   );
   private static final List<String> STRINGS4 = List.of("Custom Position", "Offsets only with aura");
   private static final List<String> STRINGS5 = List.of(
      "Fast Place",
      "Place Delay",
      "Break Recovery",
      "Work with Crystal",
      "Work with Sword",
      "Work with Totem",
      "Work with Fist",
      "Switch Delay Min",
      "Switch Delay Max",
      "Place Delay Min",
      "Place Delay Max",
      "Break Delay Min",
      "Break Delay Max",
      "Swap Back",
      "Swap Back Delay Min",
      "Swap Back Delay Max",
      "Highlight",
      "Highlight Color Mode",
      "Highlight Color",
      "Highlight Opacity",
      "Highlight Thickness",
      "Highlight Fill",
      "Highlight Fill Opacity",
      "Highlight Glow"
   );
   public static boolean flag;
   private static final String[] STRINGS6 = new String[]{
      "Staff Heads", "Staff Heads", "Staff List", "enabled", "Staff List", "Player Heads", "HUD", "keybind", "enabled", "settings", "settings"
   };

   public static JsonObject migrateFinders(JsonObject json) {
      JsonObject json2 = json.deepCopy();
      JsonObject json3 = json2.has("modules") ? json2.getAsJsonObject("modules") : json2;
      STRINGS.forEach(json3::remove);

      for (String text : new String[]{"Base Finder", "SusChunkFinder"}) {
         if (json3.has(text) && json3.get(text).isJsonObject()) {
            JsonObject json4 = json3.getAsJsonObject(text);
            JsonObject json5 = settingsOrNull(json4);
            int i = text.equals("Base Finder") ? 320 : 128;

            for (String text2 : new String[]{"Min Scan Y", "Max Scan Y"}) {
               JsonElement json6 = json5.get(text2);
               if (json6 != null && json6.isJsonPrimitive() && json6.getAsJsonPrimitive().isNumber()) {
                  double d = json6.getAsDouble();
                  if (Double.isFinite(d) && d > 60.0 && d <= i) {
                     putLegacy(json4, text2, json6);
                     json5.addProperty(text2, 60);
                  }
               }
            }
         }
      }

      if (json3.has("AltLook") && json3.get("AltLook").isJsonObject()) {
         JsonObject json7 = json3.remove("AltLook").getAsJsonObject();
         boolean flag2 = json3.has("Freelook");
         JsonObject json14 = flag2 ? json3.getAsJsonObject("Freelook") : json7.deepCopy();
         JsonObject json15 = settingsOrNull(json14);
         JsonObject json16 = settingsOrNull(json7);
         if (flag2) {
            if (json7.has("enabled")) {
               putLegacy(json14, "AltLook Enabled", json7.get("enabled"));
            }

            if (json7.has("keybind")) {
               putLegacy(json14, "AltLook Keybind", json7.get("keybind"));
            }

            if (json16.has("Distance")) {
               putLegacy(json14, "AltLook Distance", json16.get("Distance"));
            }
         }

         for (String text6 : new String[]{"Sensitivity", "Smoothing"}) {
            if (json16.has(text6)) {
               putLegacy(json14, text6, json16.get(text6));
            }

            json15.remove(text6);
         }

         json3.add("Freelook", json14);
      }

      renameSetting(json3, "Criticals", "Mode", "Packet", "Jump");
      renameSetting(json3, "Reach", "Mode", "Spoof", "Normal");
      renameSetting(json3, "Reach", "Mode", "Backtrack", "Normal");
      if (json3.has("Reach") && json3.get("Reach").isJsonObject()) {
         JsonObject json8 = json3.getAsJsonObject("Reach");
         JsonObject json12 = settingsOrNull(json8);

         for (String text5 : new String[]{"LagComp", "PacketSpoof", "Backtrack"}) {
            if (json12.has(text5)) {
               putLegacy(json8, text5, json12.remove(text5));
            }
         }
      }

      migrateKillAura(json3);
      if (json3.has("Animations") && json3.get("Animations").isJsonObject()) {
         JsonObject json9 = json3.getAsJsonObject("Animations");
         JsonObject json13 = settingsOrNull(json9);
         if (json13.has("Swing") && json13.get("Swing").isJsonPrimitive() && json13.getAsJsonPrimitive("Swing").isString()) {
            String text3 = json13.get("Swing").getAsString();
            String text4 = Animations.migrateKey(text3);
            if (!text3.equals(text4)) {
               putLegacy(json9, "Mode", json13.get("Swing"));
            }
         }

         Animations.migrate(json13);
      }

      migrateAnimations(json3);
      if (json3.has("Aim Assist") && json3.get("Aim Assist").isJsonObject()) {
         json3.add("Aim Assist", migrateAimAssist(json3.getAsJsonObject("Aim Assist")));
      }

      if (json3.get("Player Model") instanceof JsonObject json10) {
         json3.add("Player Model", migrateChams(json10));
      }

      if (json3.get("Jesus") instanceof JsonObject json11) {
         json3.add("Jesus", migrateJesus(json11));
      }

      migrateCrystalOptimizer(json3);
      migrateLunge(json3);
      migrateRemovals(json3);
      migratePets(json3);
      ScanVisualizationSettings.migrate(json3);
      return json2;
   }

   private static void migrateKillAura(JsonObject json17) {
      if (json17.get("KillAura") instanceof JsonObject json18) {
         JsonObject json20 = json18.get("settings") instanceof JsonObject json19 ? json19 : new JsonObject();
         migrateTargetAura(json17, json18, json20);
         if (!json17.has("Aura")) {
            JsonObject json21 = new JsonObject();
            if (json18.get("enabled") instanceof JsonPrimitive jsonPrimitive && jsonPrimitive.isBoolean()) {
               json21.add("enabled", jsonPrimitive.deepCopy());
            }

            if (json18.get("keybind") instanceof JsonPrimitive jsonPrimitive2 && jsonPrimitive2.isNumber()) {
               json21.add("keybind", jsonPrimitive2.deepCopy());
            }

            JsonObject json22 = new JsonObject();

            for (String text7 : STRINGS2) {
               if (json20.has(text7)) {
                  json22.add(text7, json20.get(text7).deepCopy());
               }
            }

            if (json20.has("Range")) {
               json22.add("Attack Range", json20.get("Range").deepCopy());
            }

            json21.add("settings", json22);
            json17.add("Aura", json21);
            ClientLog.info("Config", "Replaced KillAura with Aura; shared range, target and indicator values carried over");
         }

         json17.remove("KillAura");
      }
   }

   private static void migrateTargetAura(JsonObject json23, JsonObject json24, JsonObject json25) {
      if (!json23.has("TargetAura") && json25.has("Indicator")) {
         if (json25.remove("Indicator") instanceof JsonPrimitive jsonPrimitive3 && jsonPrimitive3.isBoolean()) {
            JsonObject json26 = new JsonObject();
            json26.addProperty("enabled", jsonPrimitive3.getAsBoolean() && json24.get("enabled") instanceof JsonPrimitive jsonPrimitive4 && jsonPrimitive4.isBoolean() && jsonPrimitive4.getAsBoolean());
            JsonObject json27 = new JsonObject();
            json27.addProperty("Style", "Orbit");
            json27.addProperty("Source", "Aura");
            json26.add("settings", json27);
            json23.add("TargetAura", json26);
            ClientLog.info("Config", "Migrated KillAura.Indicator to TargetAura (explicit TargetAura settings take priority)");
         } else {
            ClientLog.warn("Config", "Invalid legacy target indicator ignored");
         }
      }
   }

   private static void migrateRemovals(JsonObject json28) {
      int i3 = ClientPreferences.intValue3;
      String[] texts = STRINGS6;
      if (json28.get(texts[6]) instanceof JsonObject json29 && json29.get(texts[9]) instanceof JsonObject json30 && i3 == 0) {
         texts = STRINGS6;
         JsonPrimitive jsonPrimitive6 = json30.get(texts[4]) instanceof JsonPrimitive jsonPrimitive5 && jsonPrimitive5.isBoolean() ? jsonPrimitive5 : null;
         texts = STRINGS6;
         JsonPrimitive jsonPrimitive7 = json30.get(texts[1]) instanceof JsonPrimitive jsonPrimitive8 && jsonPrimitive8.isBoolean() ? jsonPrimitive8 : null;
         if (jsonPrimitive6 != null || jsonPrimitive7 != null) {
            if (jsonPrimitive6 != null) {
               texts = STRINGS6;
               putLegacy(json29, texts[2], json30.remove(texts[2]));
            }

            if (jsonPrimitive7 != null) {
               texts = STRINGS6;
               putLegacy(json29, texts[0], json30.remove(texts[0]));
            }

            texts = STRINGS6;
            if (!json28.has(texts[2])) {
               texts = STRINGS6;
               int i2 = !(json29.get(texts[3]) instanceof JsonPrimitive jsonPrimitive9 && jsonPrimitive9.isBoolean() && !jsonPrimitive9.getAsBoolean()) ? 1 : 0;
               JsonObject json31 = new JsonObject();
               texts = STRINGS6;
               json31.addProperty(texts[8], i2 != 0 && jsonPrimitive6 != null && jsonPrimitive6.getAsBoolean());
               texts = STRINGS6;
               json31.addProperty(texts[7], -1);
               JsonObject json32 = new JsonObject();
               if (jsonPrimitive7 != null) {
                  json32.add(texts[5], jsonPrimitive7.deepCopy());
               }

               texts = STRINGS6;
               json31.add(texts[10], json32);
               json28.add(texts[2], json31);
            }
         }
      }
   }

   private static void migratePets(JsonObject json33) {
      if (json33.get("Pets") instanceof JsonObject json34 && json34.get("settings") instanceof JsonObject json35) {
         int i4 = json35.get("Realism") instanceof JsonPrimitive jsonPrimitive10 && jsonPrimitive10.isBoolean() && jsonPrimitive10.getAsBoolean() ? 1 : 0;
         String text9 = null;

         for (String text8 : List.of("Pet", "Realistic Pet")) {
            if (json35.get(text8) instanceof JsonPrimitive jsonPrimitive11 && jsonPrimitive11.isString() && STRINGS3.contains(jsonPrimitive11.getAsString())) {
               if (text8.equals(i4 != 0 ? "Realistic Pet" : "Pet")) {
                  text9 = jsonPrimitive11.getAsString();
               }

               putLegacy(json34, text8, json35.remove(text8));
            }
         }

         if (text9 != null && !json33.has("Crypto Pets")) {
            JsonObject json36 = new JsonObject();
            json36.addProperty("enabled", isEnabled(json34));
            json36.addProperty("keybind", -1);
            JsonObject json37 = new JsonObject();

            for (String text10 : STRINGS3) {
               json37.addProperty(text10, text10.equals(text9));
            }

            json37.addProperty("Count", 1);
            if (json35.get(i4 != 0 ? "Realistic Size" : "Size") instanceof JsonPrimitive jsonPrimitive12 && jsonPrimitive12.isNumber() && Double.isFinite(jsonPrimitive12.getAsDouble())) {
               json37.addProperty("Size", Math.clamp(jsonPrimitive12.getAsDouble(), 0.5, 2.5));
            }

            json36.add("settings", json37);
            json33.add("Crypto Pets", json36);
            if (isEnabled(json34)) {
               putLegacy(json34, "Coin enabled", json34.get("enabled"));
               json34.addProperty("enabled", false);
            }
         }
      }
   }

   public static JsonObject migrateAimAssist(JsonObject json38) {
      JsonObject json39 = json38.deepCopy();
      JsonObject json40 = settingsOrNull(json39);
      JsonElement json41 = json40.remove("Mode");
      if (json41 != null) {
         if (!json41.isJsonPrimitive() || json41.toString().length() > 128 || json41.getAsJsonPrimitive().isNumber() && !Double.isFinite(json41.getAsDouble())) {
            ClientLog.warn("Config", "Invalid retired Aim Assist.Mode ignored");
         } else {
            putLegacy(json39, "Mode", json41);
         }
      }

      return json39;
   }

   public static JsonObject migrateJesus(JsonObject json42) {
      JsonObject json43 = json42.deepCopy();
      JsonElement json44 = settingsOrNull(json43).remove("Mode");
      if (json44 == null
         || !json44.isJsonPrimitive()
         || json44.toString().length() > 128
         || json44.getAsJsonPrimitive().isNumber() && !Double.isFinite(json44.getAsDouble())) {
         if (json44 != null) {
            ClientLog.warn("Config", "Invalid retired Jesus.Mode ignored");
         }
      } else {
         putLegacy(json43, "Mode", json44);
      }

      return json43;
   }

   public static JsonObject migrateChams(JsonObject json45) {
      JsonObject json46 = json45.deepCopy();
      JsonObject json47 = settingsOrNull(json46);

      for (String text11 : List.of("Model", "Through Walls")) {
         JsonElement json48 = json47.remove(text11);
         if (json48 != null) {
            if (!json48.isJsonPrimitive() || json48.toString().length() > 128 || json48.getAsJsonPrimitive().isNumber() && !Double.isFinite(json48.getAsDouble())) {
               ClientLog.warn("Config", "Invalid retired Player Model.{} ignored", text11);
            } else {
               putLegacy(json46, text11, json48);
            }
         }
      }

      return json46;
   }

   private static void migrateAnimations(JsonObject json49) {
      if (json49.get("Animations") instanceof JsonObject json50) {
         JsonObject json51 = settingsOf(json50);
         int i5 = !STRINGS4.stream().anyMatch(json51::has) && !DOUBLE_BY_STRING.keySet().stream().anyMatch(json51::has) ? 0 : 1;
         if (i5 != 0 || isEnabled(json50)) {
            HashMap map = new HashMap();
            DOUBLE_BY_STRING.forEach(
               (arg, arg2) -> map.put(
                  arg,
                  json51.get(arg) instanceof JsonPrimitive jsonPrimitive16 && jsonPrimitive16.isNumber() && Double.isFinite(jsonPrimitive16.getAsDouble()) ? jsonPrimitive16.getAsDouble() : arg2
               )
            );
            int i6 = json51.get("Custom Position") instanceof JsonPrimitive jsonPrimitive14
                  && jsonPrimitive14.isBoolean()
                  && jsonPrimitive14.getAsBoolean()
                  && !(json51.get("Offsets only with aura") instanceof JsonPrimitive jsonPrimitive13 && jsonPrimitive13.isBoolean() && jsonPrimitive13.getAsBoolean())
               ? 1
               : 0;

            for (String text15 : Stream.concat(DOUBLE_BY_STRING.keySet().stream(), STRINGS4.stream()).sorted().toList()) {
               JsonElement json54 = json51.remove(text15);
               if (json54 instanceof JsonPrimitive jsonPrimitive15 && jsonPrimitive15.toString().length() <= 128 && (!jsonPrimitive15.isNumber() || Double.isFinite(jsonPrimitive15.getAsDouble()))) {
                  putLegacy(json50, text15, jsonPrimitive15);
               } else if (json54 != null) {
                  ClientLog.warn("Config", "Invalid retired Animations.{} ignored", text15);
               }
            }

            if (!json49.has("ViewModel")) {
               JsonObject json52 = new JsonObject();

               for (String text12 : new String[]{"Main", "Off"}) {
                  String text13 = text12.equals("Main") ? "Right" : "Left";
                  json52.addProperty(text12 + " Scale", Math.clamp((Double)map.get("Item Scale"), 0.1, 2.0));
                  json52.addProperty(text12 + " X", Math.clamp((Double)map.get("Hand X") + (i6 != 0 ? (Double)map.get(text13 + " X") : 0.0), -2.5, 2.5));
                  json52.addProperty(text12 + " Y", Math.clamp((Double)map.get("Hand Y") + (i6 != 0 ? (Double)map.get(text13 + " Y") : 0.0), -2.0, 2.0));
                  json52.addProperty(text12 + " Z", Math.clamp((Double)map.get("Hand Z") + (i6 != 0 ? (Double)map.get(text13 + " Z") : 0.0), -2.0, 1.0));

                  for (String text14 : new String[]{"Pitch", "Yaw", "Roll"}) {
                     json52.addProperty(text12 + " " + text14, Math.clamp((Double)map.get(text14), -180.0, 180.0));
                  }
               }

               JsonObject json53 = new JsonObject();
               json53.addProperty("enabled", isEnabled(json50));
               json53.addProperty("keybind", -1);
               json53.add("settings", json52);
               json49.add("ViewModel", json53);
               ClientLog.info("Config", "Moved SwingAnimation hand size and position to ViewModel; old values archived");
            }
         }
      }
   }

   private static void migrateCrystalOptimizer(JsonObject json55) {
      if (json55.get("Crystal Optimizer") instanceof JsonObject json56 && json56.get("settings") instanceof JsonObject json57) {
         for (String text16 : STRINGS5) {
            if (json57.get(text16) instanceof JsonPrimitive jsonPrimitive17) {
               putLegacy(json56, text16, jsonPrimitive17);
               json57.remove(text16);
            }
         }
      }
   }

   private static void migrateLunge(JsonObject json58) {
      JsonObject json59 = json58.get("AutoLunge") instanceof JsonObject json60 ? json60 : null;
      JsonObject json63 = json58.get("Spear Swap") instanceof JsonObject json64 ? json64 : null;
      if (json59 != null || json63 != null) {
         if (!json58.has("Lunge Swap")) {
            int i7 = json59 == null ? -1 : keyCode(settingsOf(json59).get("Lunge Bind"));
            int i8 = json63 == null ? -1 : lungeKey(settingsOf(json63));
            JsonObject json61 = copyEnabled(json59, i7, json63, i8);
            JsonObject json62 = new JsonObject();
            json62.addProperty("enabled", isEnabled(json59) || isEnabled(json63));
            if (json61.get("keybind") instanceof JsonPrimitive jsonPrimitive18 && jsonPrimitive18.isNumber()) {
               json62.add("keybind", jsonPrimitive18.deepCopy());
            }

            JsonObject json65 = new JsonObject();
            int i9 = json61 == json59 ? i7 : i8;
            if (i9 < 0) {
               i9 = i7 >= 0 ? i7 : i8;
            }

            if (i9 >= 0) {
               json65.addProperty("Activation Key", i9);
            }

            if ((json61 == json59 ? settingsOf(json59).get("Swap Back") : settingsOf(json63).get("Switch Back")) instanceof JsonPrimitive jsonPrimitive19 && jsonPrimitive19.isBoolean()) {
               json65.add("Swap Back", jsonPrimitive19.deepCopy());
            }

            if (json59 != null && settingsOf(json59).get("Bind Hold Loop") instanceof JsonPrimitive jsonPrimitive20 && jsonPrimitive20.isBoolean()) {
               json65.add("Hold To Lunge", jsonPrimitive20.deepCopy());
            }

            json62.add("settings", json65);
            json58.add("Lunge Swap", json62);
            ClientLog.info("Config", "Replaced AutoLunge and Spear Swap with Lunge Swap; toggle, binds and swap back carried over");
         }

         json58.remove("AutoLunge");
         json58.remove("Spear Swap");
      }
   }

   private static JsonObject copyEnabled(JsonObject json66, int i10, JsonObject json67, int i11) {
      if (isEnabled(json66) && i10 >= 0) {
         return json66;
      } else if (isEnabled(json67) && i11 >= 0) {
         return json67;
      } else if (isEnabled(json66)) {
         return json66;
      } else if (isEnabled(json67)) {
         return json67;
      } else if (i10 >= 0) {
         return json66;
      } else if (i11 >= 0) {
         return json67;
      } else {
         return json66 != null ? json66 : json67;
      }
   }

   private static boolean isEnabled(JsonObject json68) {
      return json68 != null && json68.get("enabled") instanceof JsonPrimitive jsonPrimitive21 && jsonPrimitive21.isBoolean() && jsonPrimitive21.getAsBoolean();
   }

   private static JsonObject settingsOf(JsonObject json69) {
      return json69.get("settings") instanceof JsonObject json70 ? json70 : new JsonObject();
   }

   private static int keyCode(JsonElement json71) {
      if (json71 instanceof JsonPrimitive jsonPrimitive22 && jsonPrimitive22.isNumber()) {
         double d2 = jsonPrimitive22.getAsDouble();
         return d2 == Math.rint(d2) && KeybindNames.isBound((int)d2) ? (int)d2 : -1;
      } else {
         return -1;
      }
   }

   private static int lungeKey(JsonObject json72) {
      int i12 = json72.get("Lunge Input") instanceof JsonPrimitive jsonPrimitive23 && jsonPrimitive23.isString() && jsonPrimitive23.getAsString().equals("Mouse") ? 1 : 0;
      if (i12 == 0) {
         return keyCode(json72.get("Lunge Key"));
      } else if (json72.get("Lunge Mouse") instanceof JsonPrimitive jsonPrimitive24 && jsonPrimitive24.isString()) {
         int i13 = List.of("Unbound", "Left", "Right", "Middle", "Mouse 4", "Mouse 5", "Mouse 6", "Mouse 7", "Mouse 8").indexOf(jsonPrimitive24.getAsString());
         return i13 > 0 ? KeybindNames.fromMouseButton(i13 - 1) : -1;
      } else {
         return -1;
      }
   }

   private static JsonObject settingsOrNull(JsonObject json73) {
      if (!json73.has("settings")) {
         json73.add("settings", new JsonObject());
      }

      return json73.getAsJsonObject("settings");
   }

   private static void renameSetting(JsonObject json74, String text17, String text18, String text19, String text20) {
      if (json74.has(text17) && json74.get(text17).isJsonObject()) {
         JsonObject json75 = json74.getAsJsonObject(text17);
         JsonObject json76 = settingsOrNull(json75);
         if (json76.has(text18) && json76.get(text18).isJsonPrimitive() && json76.get(text18).getAsJsonPrimitive().isString() && json76.get(text18).getAsString().equals(text19)) {
            putLegacy(json75, text18, json76.get(text18));
            json76.addProperty(text18, text20);
         }
      }
   }

   private static void putLegacy(JsonObject json77, String text21, JsonElement json78) {
      if (!json77.has("legacySettings")) {
         json77.add("legacySettings", new JsonObject());
      }

      json77.getAsJsonObject("legacySettings").add(text21, json78.deepCopy());
   }

   public static void migrateLegacySettings(JsonObject json79) {
      if (json79.has("legacySettings")) {
         JsonObject json80 = ProfileCodec.requireObject(json79.get("legacySettings"));
         if (json80.size() > 200) {
            throw new IllegalArgumentException("Too many legacy settings");
         }

         ProfileCodec.validateSize(json80, false);

         for (Entry entry2 : json80.entrySet()) {
            JsonElement json81 = (JsonElement)entry2.getValue();
            if (!((String)entry2.getKey()).equals("Text List")
               || !json81.isJsonPrimitive()
               || !json81.getAsJsonPrimitive().isString()
               || json81.getAsString().length() > 8192) {
               if (!json81.isJsonPrimitive() || json81.toString().length() > 128) {
                  throw new IllegalArgumentException("Invalid legacy value");
               }

               if (json81.getAsJsonPrimitive().isNumber() && !Double.isFinite(json81.getAsDouble())) {
                  throw new IllegalArgumentException("Invalid legacy number");
               }
            }
         }
      }
   }

   public static void migrate(JsonObject json82, JsonObject json83) {
      JsonObject json84 = json82.deepCopy();
      JsonObject json85 = json84.has("modules") ? json84.getAsJsonObject("modules") : json84;
      ArrayList list = new ArrayList();

      for (String text22 : STRINGS) {
         if (json85.remove(text22) != null) {
            list.add(text22);
         }
      }

      if (!list.isEmpty()) {
         ClientLog.info("Config", "Ignored retired modules {}; original profile bytes retained until explicit save", list);
      }

      if (!json84.equals(json83)) {
         ClientLog.info(
            "Config",
            "Migrated gameplay settings; retired values preserved in legacySettings. Unsupported combat variation/range claims retired; original values retained."
         );
      }
   }

   private ModuleMigrationNames() {
   }
}
