package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import java.util.Map.Entry;
import java.util.stream.Stream;

public final class ClientPreferences {
   public MenuAtmosphere menuAtmosphere = MenuAtmosphere.NEBULA;
   public boolean flag = true;
   public boolean flag2 = true;
   public String text = "";
   public String text2 = "";
   public boolean flag3 = true;
   public WorldTimePreset.Season season = WorldTimePreset.Season.SUMMER;
   public WorldTimePreset.Speed speed = WorldTimePreset.Speed.HIGH;
   public double doubleValue = 0.33;
   public boolean flag4 = true;
   public boolean flag5 = true;
   public boolean flag6;
   public boolean flag7;
   public String text3 = "Fade";
   public static final List<String> STRINGS = List.of("Reverse", "Shatter", "Crumble", "Slice", "Implode", "CRT");
   public String text4 = "Reverse";
   public int intValue = 280;
   public double doubleValue2 = 0.67;
   public static final double DOUBLE_VALUE = 0.5;
   public static final double DOUBLE_VALUE2 = 2.0;
   public double doubleValue3 = 1.0;
   public static final List<String> STRINGS2 = List.of("Aurora", "Nebula", "Waves", "Gradient", "Dim", "None");
   public String text5 = "None";
   public static final double DOUBLE_VALUE3 = 0.9;
   public double doubleValue4 = 0.42;
   public static final int x = 4;
   public int intValue2 = 2;
   public static final List<String> STRINGS3 = List.of("Window", "Everywhere");
   public String text6 = "Window";
   public static final List<String> STRINGS4 = List.of("Filled", "Outline", "Flat");
   public static final List<String> STRINGS5 = List.of("Glow", "Tint", "Text", "None");
   public static final List<String> STRINGS6 = List.of("Pill", "Square", "Minimal");
   public static final List<String> STRINGS7 = List.of("Pill", "Minimal", "Classic");
   public static final double DOUBLE_VALUE4 = 2.0;
   public String text7 = "Filled";
   public String text8 = "Glow";
   public String text9 = "Pill";
   public String text10 = "Pill";
   public double doubleValue5 = 1.0;
   public boolean flag8 = true;
   public boolean z = true;
   public boolean flag9 = true;
   private static final int INT_VALUE = 2;
   public boolean flag10 = true;
   public BloomQuality.Level level = BloomQuality.Level.Medium;
   public String text11 = "World";
   public AppearanceRestoreJournal appearanceRestoreJournal = new AppearanceRestoreJournal();
   public ActiveProfileJournal activeProfileJournal = new ActiveProfileJournal();
   public SettingShortcuts settingShortcuts = new SettingShortcuts();
   public PanelLayoutCodec y = new PanelLayoutCodec();
   private final Set<String> stringSet = new LinkedHashSet<>();
   private final Set<String> stringSet2 = new LinkedHashSet<>();
   private final Set<String> stringSet3 = new LinkedHashSet<>();
   public boolean flag11;
   private final Map<String, Long> longByString = new LinkedHashMap<>();
   public static int intValue3;
   private static final String[] STRINGS8 = new String[]{
      "clickGuiAnimation",
      "larpPreset",
      "updateSeenReceipt",
      "skySource",
      "legacyClickGui",
      "background",
      "effectsQuality",
      "clickGuiSliderStyle",
      "clickGuiOpacity",
      "israelMode",
      "moduleFavoritesOpen",
      "cinematicMenu",
      "menuQuality",
      "recent",
      "menuSeason",
      "settingBinds",
      "clickGuiLight",
      "clickGuiDuration",
      "clickGuiEnabledStyle",
      "clickGuiHoverLift",
      "moduleFavorites",
      "clickGuiCloseAnimation",
      "clickGuiRounding",
      "clickGuiBlurArea",
      "softParticles",
      "clickGuiBackdrop",
      "updateAutoCheck",
      "motion",
      "clickGuiCardStyle",
      "clickGuiGradient",
      "customMenu",
      "hudLocks",
      "clickGuiSwitchStyle",
      "clickGuiBlur",
      "menuTime",
      "clickGuiDim",
      "clickGuiScale",
      "clickGuiBackdropRevision",
      "clickGuiRipple",
      "discordPresence",
      "clickGuiAccentGlow",
      "updateSkippedRelease",
      "favorites"
   };

   public GuiTheme.Look getLook() {
      return new GuiTheme.Look(this.text7, this.text8, this.text9, this.text10, this.doubleValue5, this.flag8, this.z, this.flag9);
   }

   public boolean contains(String text12) {
      return this.stringSet3.contains(text12);
   }

   public void setHudVisible(String text13, boolean flag12) {
      if (text13 != null && text13.matches("[a-z][a-z0-9_-]{0,63}")) {
         if (flag12 && this.stringSet3.size() < 128) {
            this.stringSet3.add(text13);
         } else if (!flag12) {
            this.stringSet3.remove(text13);
         }
      } else {
         throw new IllegalArgumentException("Invalid HUD identifier");
      }
   }

   public boolean isSkyModule(String text14) {
      return this.stringSet2.contains(text14) || "CustomSky".equals(text14) && this.stringSet2.contains("Sky Shader");
   }

   public void setSkyFavorite(String text15, boolean flag13) {
      if (text15 != null && text15.matches("[A-Za-z0-9 _-]{1,128}") && !text15.isBlank()) {
         if (flag13) {
            if (this.stringSet2.size() >= 1000 && !this.stringSet2.contains(text15)) {
               return;
            }

            this.stringSet2.add(text15);
         } else {
            this.stringSet2.remove(text15);
            if (text15.equals("CustomSky")) {
               this.stringSet2.remove("Sky Shader");
            }
         }
      } else {
         throw new IllegalArgumentException("Invalid module identifier");
      }
   }

   public boolean contains2(String text16) {
      return this.stringSet.contains(text16);
   }

   public void setFavorite(String text17, boolean flag14) {
      ProfileCodec.validateName(text17);
      if (flag14) {
         this.stringSet.add(text17);
      } else {
         this.stringSet.remove(text17);
      }
   }

   public long lastUsed(String text18) {
      return this.longByString.getOrDefault(text18, 0L);
   }

   public void recordUse(String text19, long l) {
      ProfileCodec.validateName(text19);
      if (l > 0L) {
         this.longByString.put(text19, l);
      }
   }

   public void forget(String text20) {
      this.stringSet.remove(text20);
      this.longByString.remove(text20);
   }

   public void resetModule(String text21, String text22) {
      ProfileCodec.validateName(text22);
      this.appearanceRestoreJournal.setActiveProfile(text21, text22);
      this.activeProfileJournal.setActiveProfile(text21, text22);
      if (this.stringSet.remove(text21)) {
         this.stringSet.add(text22);
      }

      Long longValue = this.longByString.remove(text21);
      if (longValue != null) {
         this.longByString.put(text22, longValue);
      }
   }

   public List<String> sortModules(List<String> list, String text23, String text24) {
      Stream<String> stream2 = list.stream().filter(arg -> arg.toLowerCase(Locale.ROOT).contains(text23.toLowerCase(Locale.ROOT)));
      if (text24.equals("Favorites")) {
         stream2 = stream2.filter(this::contains2);
      }

      if (text24.equals("Recent")) {
         stream2 = stream2.filter(arg -> this.lastUsed(arg) > 0L)
            .sorted(Comparator.comparingLong(this::lastUsed).reversed().thenComparing(Comparator.naturalOrder()));
      }

      return stream2.toList();
   }

   public JsonObject getJsonObject() {
      JsonObject json = new JsonObject();
      String[] texts = STRINGS8;
      json.addProperty(texts[5], this.menuAtmosphere.x);
      json.addProperty(texts[27], this.flag);
      json.addProperty(texts[26], this.flag2);
      json.addProperty(texts[41], this.text);
      json.addProperty(texts[2], this.text2);
      json.addProperty(texts[14], this.season.name());
      json.addProperty(texts[12], this.speed.name());
      json.addProperty(texts[34], this.doubleValue);
      json.addProperty(texts[11], this.flag4);
      json.addProperty(texts[30], this.flag5);
      json.addProperty(texts[39], this.flag3);
      json.addProperty(texts[24], this.flag10);
      json.addProperty(texts[6], this.level.name());
      json.addProperty(texts[3], this.text11);
      json.addProperty(texts[16], this.flag6);
      json.addProperty(texts[29], this.flag7);
      json.addProperty(texts[0], this.text3);
      json.addProperty(texts[21], this.text4);
      int i2 = intValue3;
      json.addProperty(texts[17], this.intValue);
      json.addProperty(texts[8], this.doubleValue2);
      json.addProperty(texts[36], this.doubleValue3);
      json.addProperty(texts[25], this.text5);
      json.addProperty(texts[37], 2);
      json.addProperty(texts[35], this.doubleValue4);
      json.addProperty(texts[33], this.intValue2);
      json.addProperty(texts[23], this.text6);
      json.addProperty(texts[28], this.text7);
      json.addProperty(texts[18], this.text8);
      json.addProperty(texts[32], this.text9);
      json.addProperty(texts[7], this.text10);
      json.addProperty(texts[22], this.doubleValue5);
      json.addProperty(texts[40], this.flag8);
      json.addProperty(texts[38], this.z);
      json.addProperty(texts[19], this.flag9);
      JsonArray array = new JsonArray();
      this.stringSet.forEach(array::add);
      json.add(texts[42], array);
      JsonObject json2 = new JsonObject();
      this.longByString.forEach(json2::addProperty);
      json.add(texts[13], json2);
      JsonArray array2 = new JsonArray();
      this.stringSet2.forEach(array2::add);
      json.add(texts[20], array2);
      json.addProperty(texts[10], this.flag11);
      JsonArray array3 = new JsonArray();
      this.stringSet3.forEach(array3::add);
      json.add(texts[31], array3);
      json.add(texts[9], this.appearanceRestoreJournal.getJsonObject());
      json.add(texts[1], this.activeProfileJournal.getJsonObject());
      json.add(texts[15], this.settingShortcuts.getJsonObject());
      json.add(texts[4], this.y.getJsonObject());
      if (i2 != 0) {
         int i = ProfileManager.intValue;
         ProfileManager.intValue = ++i;
      }

      return json;
   }

   public static ClientPreferences fromJson(JsonObject json3) {
      ClientPreferences clientPreferences = new ClientPreferences();

      try {
         if (json3.has("updateAutoCheck")) {
            clientPreferences.flag2 = ProfileCodec.requireBoolean(json3.get("updateAutoCheck"));
         }
      } catch (RuntimeException e39) {
      }

      try {
         String text25 = ProfileCodec.boundedString(json3, "updateSkippedRelease", 128);
         if (text25.isEmpty() || text25.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            clientPreferences.text = text25;
         }
      } catch (RuntimeException e46) {
      }

      try {
         String text26 = ProfileCodec.boundedString(json3, "updateSeenReceipt", 257);
         if (text26.isEmpty() || text26.matches("[A-Za-z0-9][A-Za-z0-9._-]{0,127}:[A-Za-z0-9][A-Za-z0-9._-]{0,127}")) {
            clientPreferences.text2 = text26;
         }
      } catch (RuntimeException e45) {
      }

      try {
         if (json3.has("discordPresence")) {
            clientPreferences.flag3 = ProfileCodec.requireBoolean(json3.get("discordPresence"));
         }
      } catch (RuntimeException e38) {
      }

      try {
         String text27 = ProfileCodec.boundedString(json3, "skySource", 16);
         if (Set.of("World", "Shader").contains(text27)) {
            clientPreferences.text11 = text27;
         }
      } catch (RuntimeException e37) {
      }

      try {
         clientPreferences.season = WorldTimePreset.Season.valueOf(ProfileCodec.boundedString(json3, "menuSeason", 16));
      } catch (RuntimeException e36) {
      }

      try {
         clientPreferences.speed = WorldTimePreset.Speed.valueOf(ProfileCodec.boundedString(json3, "menuQuality", 16));
      } catch (RuntimeException e35) {
      }

      try {
         ProfileCodec.requireNumber(json3.get("menuTime"), 0.0, 1.0, false);
         clientPreferences.doubleValue = json3.get("menuTime").getAsDouble();
      } catch (RuntimeException e34) {
      }

      try {
         if (json3.has("cinematicMenu")) {
            clientPreferences.flag4 = ProfileCodec.requireBoolean(json3.get("cinematicMenu"));
         }
      } catch (RuntimeException e33) {
      }

      try {
         if (json3.has("customMenu")) {
            clientPreferences.flag5 = ProfileCodec.requireBoolean(json3.get("customMenu"));
         }
      } catch (RuntimeException e32) {
      }

      try {
         if (json3.has("clickGuiGradient")) {
            clientPreferences.flag7 = ProfileCodec.requireBoolean(json3.get("clickGuiGradient"));
         }
      } catch (RuntimeException e31) {
      }

      try {
         if (json3.has("clickGuiLight")) {
            clientPreferences.flag6 = ProfileCodec.requireBoolean(json3.get("clickGuiLight"));
         }
      } catch (RuntimeException e30) {
      }

      try {
         String text28 = ProfileCodec.boundedString(json3, "clickGuiAnimation", 16);
         if (GuiTransitions.STRINGS.contains(text28)) {
            clientPreferences.text3 = text28;
         }
      } catch (RuntimeException e29) {
      }

      try {
         String text29 = ProfileCodec.boundedString(json3, "clickGuiCloseAnimation", 16);
         if (STRINGS.contains(text29)) {
            clientPreferences.text4 = text29;
         }
      } catch (RuntimeException e28) {
      }

      try {
         ProfileCodec.requireNumber(json3.get("clickGuiDuration"), 100.0, 1000.0, true);
         clientPreferences.intValue = json3.get("clickGuiDuration").getAsInt();
      } catch (RuntimeException e27) {
      }

      try {
         ProfileCodec.requireNumber(json3.get("clickGuiOpacity"), 0.0, 1.0, false);
         clientPreferences.doubleValue2 = json3.get("clickGuiOpacity").getAsDouble();
      } catch (RuntimeException e26) {
      }

      try {
         if (json3.has("clickGuiScale")) {
            ProfileCodec.requireNumber(json3.get("clickGuiScale"), 0.5, 2.0, false);
            clientPreferences.doubleValue3 = json3.get("clickGuiScale").getAsDouble();
         }
      } catch (RuntimeException e25) {
      }

      try {
         String text30 = ProfileCodec.boundedString(json3, "clickGuiBackdrop", 16);
         byte b = 0;

         try {
            b = (byte)(json3.get("clickGuiBackdropRevision").getAsInt() >= 2 ? 1 : 0);
         } catch (RuntimeException e24) {
         }

         if (text30.equals("Aurora") && b == 0) {
            ClientLog.debug("GUI", "Moved the former default Aurora backdrop to None");
         } else if (STRINGS2.contains(text30)) {
            clientPreferences.text5 = text30;
         }
      } catch (RuntimeException e44) {
      }

      try {
         if (json3.has("clickGuiDim")) {
            ProfileCodec.requireNumber(json3.get("clickGuiDim"), 0.0, 0.9, false);
            clientPreferences.doubleValue4 = json3.get("clickGuiDim").getAsDouble();
         }
      } catch (RuntimeException e23) {
      }

      try {
         if (json3.has("clickGuiBlur")) {
            ProfileCodec.requireNumber(json3.get("clickGuiBlur"), 0.0, 4.0, true);
            clientPreferences.intValue2 = json3.get("clickGuiBlur").getAsInt();
         }
      } catch (RuntimeException e22) {
      }

      try {
         String text31 = ProfileCodec.boundedString(json3, "clickGuiBlurArea", 16);
         if (STRINGS3.contains(text31)) {
            clientPreferences.text6 = text31;
         }
      } catch (RuntimeException e21) {
      }

      try {
         String text32 = ProfileCodec.boundedString(json3, "clickGuiCardStyle", 16);
         if (STRINGS4.contains(text32)) {
            clientPreferences.text7 = text32;
         }
      } catch (RuntimeException e20) {
      }

      try {
         String text33 = ProfileCodec.boundedString(json3, "clickGuiEnabledStyle", 16);
         if (STRINGS5.contains(text33)) {
            clientPreferences.text8 = text33;
         }
      } catch (RuntimeException e19) {
      }

      try {
         String text34 = ProfileCodec.boundedString(json3, "clickGuiSwitchStyle", 16);
         if (STRINGS6.contains(text34)) {
            clientPreferences.text9 = text34;
         }
      } catch (RuntimeException e18) {
      }

      try {
         String text35 = ProfileCodec.boundedString(json3, "clickGuiSliderStyle", 16);
         if (STRINGS7.contains(text35)) {
            clientPreferences.text10 = text35;
         }
      } catch (RuntimeException e17) {
      }

      try {
         if (json3.has("clickGuiRounding")) {
            ProfileCodec.requireNumber(json3.get("clickGuiRounding"), 0.0, 2.0, false);
            clientPreferences.doubleValue5 = json3.get("clickGuiRounding").getAsDouble();
         }
      } catch (RuntimeException e16) {
      }

      try {
         if (json3.has("clickGuiAccentGlow")) {
            clientPreferences.flag8 = ProfileCodec.requireBoolean(json3.get("clickGuiAccentGlow"));
         }
      } catch (RuntimeException e15) {
      }

      try {
         if (json3.has("clickGuiRipple")) {
            clientPreferences.z = ProfileCodec.requireBoolean(json3.get("clickGuiRipple"));
         }
      } catch (RuntimeException e14) {
      }

      try {
         if (json3.has("clickGuiHoverLift")) {
            clientPreferences.flag9 = ProfileCodec.requireBoolean(json3.get("clickGuiHoverLift"));
         }
      } catch (RuntimeException e13) {
      }

      try {
         clientPreferences.menuAtmosphere = MenuAtmosphere.fromName(ProfileCodec.boundedString(json3, "background", 32));
      } catch (RuntimeException e12) {
      }

      try {
         if (json3.has("softParticles")) {
            clientPreferences.flag10 = ProfileCodec.requireBoolean(json3.get("softParticles"));
         }
      } catch (RuntimeException e11) {
      }

      try {
         clientPreferences.level = BloomQuality.Level.valueOf(ProfileCodec.boundedString(json3, "effectsQuality", 16));
      } catch (RuntimeException e10) {
      }

      try {
         clientPreferences.flag = ProfileCodec.requireBoolean(json3.get("motion"));
      } catch (RuntimeException e9) {
      }

      try {
         JsonArray array4 = json3.getAsJsonArray("favorites");
         if (array4.size() <= 1000) {
            for (JsonElement json4 : array4) {
               try {
                  clientPreferences.setFavorite(ProfileCodec.validateName(json4.getAsString()), true);
               } catch (RuntimeException e8) {
               }
            }
         }
      } catch (RuntimeException e43) {
      }

      try {
         JsonObject json5 = json3.getAsJsonObject("recent");
         if (json5.size() <= 1000) {
            for (Entry entry : json5.entrySet()) {
               try {
                  ProfileCodec.requireNumber((JsonElement)entry.getValue(), 1.0, 9.223372E18F, true);
                  clientPreferences.recordUse((String)entry.getKey(), ((JsonElement)entry.getValue()).getAsLong());
               } catch (RuntimeException e7) {
               }
            }
         }
      } catch (RuntimeException e42) {
      }

      try {
         clientPreferences.flag11 = ProfileCodec.requireBoolean(json3.get("moduleFavoritesOpen"));
      } catch (RuntimeException e6) {
      }

      try {
         JsonArray array5 = json3.getAsJsonArray("hudLocks");
         if (array5.size() <= 128) {
            for (JsonElement json6 : array5) {
               try {
                  if (json6.isJsonPrimitive() && json6.getAsJsonPrimitive().isString()) {
                     clientPreferences.setHudVisible(json6.getAsString(), true);
                  }
               } catch (RuntimeException e5) {
               }
            }
         }
      } catch (RuntimeException e41) {
      }

      try {
         JsonArray array6 = json3.getAsJsonArray("moduleFavorites");
         if (array6.size() <= 1000) {
            for (JsonElement json7 : array6) {
               try {
                  if (json7.isJsonPrimitive() && json7.getAsJsonPrimitive().isString()) {
                     clientPreferences.setSkyFavorite(json7.getAsString(), true);
                  }
               } catch (RuntimeException e4) {
               }
            }
         }
      } catch (RuntimeException e40) {
      }

      try {
         if (json3.has("settingBinds")) {
            clientPreferences.settingShortcuts = SettingShortcuts.fromJson(json3.get("settingBinds"));
         }
      } catch (RuntimeException e3) {
         ClientLog.warn("Input", "Invalid setting shortcuts ignored: {}", e3.toString());
      }

      try {
         if (json3.has("legacyClickGui")) {
            clientPreferences.y = PanelLayoutCodec.fromJson(json3.getAsJsonObject("legacyClickGui"));
         }
      } catch (RuntimeException e2) {
         ClientLog.warn("GUI", "Invalid legacy ClickGUI preference ignored: {}", e2.toString());
      }

      try {
         if (json3.has("israelMode")) {
            clientPreferences.appearanceRestoreJournal = AppearanceRestoreJournal.fromJson(json3.getAsJsonObject("israelMode"));
         }
      } catch (RuntimeException e) {
         ClientLog.warn("Israel mode", "Invalid local preference ignored: {}", e.toString());
      }

      String text36 = json3.has("larpPreset") ? "larpPreset" : "moonMode";

      try {
         if (json3.has(text36)) {
            clientPreferences.activeProfileJournal = ActiveProfileJournal.fromJson(json3.getAsJsonObject(text36));
            if (!json3.has("larpPreset")) {
               ClientLog.debug("Larp Preset", "Loaded legacy cosmetic preset journal; next preference save uses larpPreset");
            }
         }
      } catch (RuntimeException text34) {
         ClientLog.warn("Larp Preset", "Invalid local preference ignored: {}", text34.toString());
      }

      return clientPreferences;
   }
}
