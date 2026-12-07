package com.larpclient;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.larpclient.module.AmbientParticles;
import com.larpclient.module.CustomSky;
import com.larpclient.module.HitFX;
import com.larpclient.module.JumpFX;
import com.larpclient.module.Module;
import com.larpclient.module.PlayerTrail;
import com.larpclient.module.SelfVisuals;
import com.larpclient.module.Setting;
import com.larpclient.module.TargetAura;
import com.larpclient.module.WorldColor;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Set;
import java.util.function.BooleanSupplier;
import java.util.stream.Collectors;

public final class ActiveProfileJournal {
   private static final Gson GSON = new Gson();
   private boolean flag;
   private boolean flag2;
   private String text = "";
   private JsonObject jsonObject;
   private int intValue = 3;

   public boolean isActive() {
      return this.flag && this.flag2;
   }

   public void setActiveProfile(String text2, String text3) {
      if (this.flag && this.text.equals(text2)) {
         this.text = ProfileCodec.validateName(text3);
      }
   }

   public JsonObject getJsonObject() {
      JsonObject json = new JsonObject();
      json.addProperty("active", this.flag);
      json.addProperty("version", this.intValue);
      if (this.flag && this.jsonObject != null) {
         json.addProperty("profile", this.text);
         json.add("previous", this.jsonObject.deepCopy());
      }

      return json;
   }

   public static ActiveProfileJournal fromJson(JsonObject json2) {
      ActiveProfileJournal activeProfileJournal = new ActiveProfileJournal();

      try {
         if (!ProfileCodec.requireBoolean(json2.get("active"))) {
            return activeProfileJournal;
         }

         String text4 = ProfileCodec.validateName(ProfileCodec.boundedString(json2, "profile", 128));
         JsonObject json3 = json2.getAsJsonObject("previous");
         if (json2.has("version")) {
            ProfileCodec.requireNumber(json2.get("version"), 1.0, 3.0, true);
         }

         int i = json2.has("version") ? json2.get("version").getAsInt() : 1;
         if (json3 == null || json3.size() != (i == 1 ? 6 : 8)) {
            throw new IllegalArgumentException("Incomplete restore journal");
         }

         activeProfileJournal.intValue = i;
         activeProfileJournal.flag = true;
         activeProfileJournal.text = text4;
         activeProfileJournal.jsonObject = json3.deepCopy();
      } catch (RuntimeException e) {
         ClientLog.warn("Larp Preset", "Invalid local restore journal ignored; profile values retained: {}", e.toString());
      }

      return activeProfileJournal;
   }

   private static <T extends Module> T findModule(List<Module> list, Class<T> classValue) {
      return list.stream()
         .filter(classValue::isInstance)
         .map(classValue::cast)
         .findFirst()
         .orElseThrow(() -> new IllegalStateException("Missing cosmetic: " + classValue.getSimpleName()));
   }

   private static ActiveProfileJournal.ModuleValues snapshotModules(List<Module> list2, Class<? extends Module> classValue2, Object... var2) {
      Module module2 = findModule(list2, classValue2);
      LinkedHashMap map2 = new LinkedHashMap();

      for (int i2 = 0; i2 < var2.length; i2 += 2) {
         String text5 = (String)var2[i2];
         Setting setting = module2.getSettings()
            .stream()
            .filter(arg -> arg.getName().equals(text5))
            .findFirst()
            .orElseThrow(() -> new IllegalStateException("Missing preset field: " + module2.getName() + "/" + text5));
         Object obj = SettingValueCodec.decode(setting, GSON.toJsonTree(var2[i2 + 1]), true);
         map2.put(setting, obj);
      }

      return new ActiveProfileJournal.ModuleValues(module2, map2);
   }

   private static List<ActiveProfileJournal.ModuleValues> captureCurrent(List<Module> list3) {
      return List.of(
         snapshotModules(
            list3,
            CustomSky.class,
            "Sky Style",
            "Nebula",
            "Nebula Brightness",
            0.75,
            "Nebula Saturation",
            0.85,
            "Nebula Intensity",
            0.65,
            "Nebula Motion",
            "Flow",
            "Nebula Animation Speed",
            1.0,
            "Nebula Flow Strength",
            0.35,
            "Nebula Scale",
            1.0,
            "Nebula Color",
            -1,
            "Nebula Rotation Speed",
            0.02,
            "Match Fog",
            true,
            "Clouds",
            false
         ),
         snapshotModules(
            list3,
            SelfVisuals.class,
            "Style",
            "Outline",
            "Model Opacity",
            0.85,
            "Outline",
            true,
            "Outline Color",
            -988929,
            "Outline Thickness",
            1.5,
            "Outline Opacity",
            0.8,
            "Outline Bloom",
            true,
            "Model Bloom",
            false,
            "Third Person",
            true
         ),
         snapshotModules(
            list3,
            PlayerTrail.class,
            "Style",
            "Glow",
            "Player",
            true,
            "Width",
            0.09,
            "Lifetime",
            0.8,
            "Bloom",
            true,
            "Smoothing",
            true,
            "Color",
            -2043905,
            "Gradient",
            -7909428,
            "Trail Particles",
            true
         ),
         snapshotModules(
            list3,
            TargetAura.class,
            "Style",
            "Halo",
            "Speed",
            0.45,
            "Width",
            0.035,
            "Particles Per Second",
            12.0,
            "Bloom",
            true,
            "Theme Colors",
            false,
            "Color",
            -1780481,
            "Gradient",
            -7054365
         ),
         snapshotModules(
            list3,
            HitFX.class,
            "Preset",
            "Energy",
            "Particles",
            true,
            "Hit Rings",
            true,
            "Amount",
            14.0,
            "Size",
            0.07,
            "Lifetime",
            0.6,
            "Bloom",
            true,
            "Color",
            -2571009,
            "Gradient",
            -7977523,
            "Ring Size",
            0.7,
            "Ring Fade",
            0.55
         ),
         snapshotModules(
            list3,
            JumpFX.class,
            "Mode",
            "Terrain",
            "Color Theme",
            "Custom",
            "Color",
            -3758859,
            "Maximum Radius",
            3.0,
            "Pulse Duration",
            0.9,
            "Opacity",
            0.7,
            "Glow Intensity",
            0.55
         ),
         snapshotModules(
            list3,
            WorldColor.class,
            "Ambient Color",
            -5342721,
            "Ambient Strength",
            0.65,
            "Tint",
            -1517057,
            "Shadow Tint",
            -3363084,
            "Highlight Tint",
            -923393,
            "Saturation",
            0.85,
            "Contrast",
            1.0,
            "Exposure",
            0.05,
            "Gamma",
            1.0,
            "Vignette",
            0.08
         ),
         snapshotModules(
            list3,
            AmbientParticles.class,
            "Style",
            "Both",
            "Radius",
            12.0,
            "Height",
            10.0,
            "Density",
            160.0,
            "Lifetime",
            5.0,
            "Speed",
            1.5,
            "Size",
            0.05,
            "Comet Count",
            12.0,
            "Vertical Travel",
            3.0,
            "Sideways Travel",
            2.5,
            "Motion Period",
            5.0,
            "Maximum Particles",
            1536.0,
            "Trail Length",
            0.8,
            "Trail Width",
            0.025,
            "Color",
            -1517057,
            "Tail Color",
            -6794006,
            "Opacity",
            0.7,
            "Bloom",
            true
         )
      );
   }

   private static JsonObject serialize(List<ActiveProfileJournal.ModuleValues> list4) {
      JsonObject json4 = new JsonObject();

      for (ActiveProfileJournal.ModuleValues moduleValues : list4) {
         JsonObject json5 = new JsonObject();
         json5.addProperty("enabled", moduleValues.module.isEnabled());
         JsonObject json6 = new JsonObject();
         moduleValues.values.keySet().forEach(arg2 -> json6.add(arg2.getName(), GSON.toJsonTree(arg2.getValue())));
         json5.add("settings", json6);
         json4.add(moduleValues.module.getName(), json5);
      }

      return json4;
   }

   private static List<ActiveProfileJournal.ModuleValues> parseRestore(List<ActiveProfileJournal.ModuleValues> list5, JsonObject json7) {
      if (json7 != null && json7.size() == list5.size()) {
         ArrayList list6 = new ArrayList();

         for (ActiveProfileJournal.ModuleValues moduleValues2 : list5) {
            JsonObject json8 = json7.getAsJsonObject(moduleValues2.module.getName());
            ProfileCodec.requireBoolean(json8.get("enabled"));
            JsonObject json9 = json8.getAsJsonObject("settings");
            if (json9.size() != moduleValues2.values.size()) {
               throw new IllegalArgumentException("Unexpected restore settings");
            }

            LinkedHashMap map3 = new LinkedHashMap();

            for (Setting setting2 : moduleValues2.values.keySet()) {
               map3.put(setting2, SettingValueCodec.decode(setting2, json9.get(setting2.getName()), true));
            }

            list6.add(new ActiveProfileJournal.ModuleValues(moduleValues2.module, map3));
         }

         return list6;
      } else {
         throw new IllegalArgumentException("Invalid restore journal");
      }
   }

   private static void applyStates(List<ActiveProfileJournal.ModuleValues> list7, JsonObject json10) {
      for (ActiveProfileJournal.ModuleValues moduleValues3 : list7) {
         moduleValues3.values.forEach((arg3, arg4) -> {
            if (!Objects.equals(arg3.getValue(), arg4)) {
               ((Setting<? super Object>)arg3).setValue(arg4);
            }
         });
         int i3 = json10 != null && !ProfileCodec.requireBoolean(json10.getAsJsonObject(moduleValues3.module.getName()).get("enabled")) ? 0 : 1;
         moduleValues3.module.setEnabled(i3 != 0);
         if ((moduleValues3.module.isEnabled() ? 1 : 0) != i3) {
            throw new IllegalStateException("Cosmetic activation failed: " + moduleValues3.module.getName());
         }
      }
   }

   private static void rollbackFailed(BooleanSupplier condition, RuntimeException e2) {
      try {
         if (!condition.getAsBoolean()) {
            ClientLog.warn("Larp Preset", "Recovery preference save failed; in-memory state retained for retry");
         }
      } catch (RuntimeException e3) {
         e2.addSuppressed(e3);
      }
   }

   public boolean resume(boolean flag3, List<Module> list8, String text6, BooleanSupplier condition2) {
      if (flag3 == this.isActive()) {
         return true;
      } else {
         try {
            List list9 = captureCurrent(list8);
            if (flag3) {
               this.intValue = 3;
               this.jsonObject = serialize(list9);
               this.text = ProfileCodec.validateName(text6);
               this.flag = true;

               try {
                  if (!condition2.getAsBoolean()) {
                     this.flag = false;
                     this.jsonObject = null;
                     this.text = "";
                     return false;
                  }
               } catch (RuntimeException e8) {
                  this.flag = false;
                  this.jsonObject = null;
                  this.text = "";
                  throw e8;
               }

               this.flag2 = true;

               try {
                  applyStates(list9, null);
               } catch (RuntimeException e7) {
                  try {
                     applyStates(parseRestore(list9, this.jsonObject), this.jsonObject);
                     this.flag = this.flag2 = false;
                  } catch (RuntimeException e5) {
                     e7.addSuppressed(e5);
                  }

                  rollbackFailed(condition2, e7);
                  throw e7;
               }
            } else {
               List list10 = parseRestore(list9, this.jsonObject);
               this.flag = false;

               try {
                  if (!condition2.getAsBoolean()) {
                     this.flag = true;
                     return false;
                  }
               } catch (RuntimeException e9) {
                  this.flag = true;
                  throw e9;
               }

               try {
                  applyStates(list10, this.jsonObject);
                  this.flag2 = false;
                  this.jsonObject = null;
                  this.text = "";
               } catch (RuntimeException e6) {
                  this.flag = true;

                  try {
                     applyStates(list9, null);
                  } catch (RuntimeException e4) {
                     e6.addSuppressed(e4);
                  }

                  rollbackFailed(condition2, e6);
                  throw e6;
               }
            }

            ClientLog.info("Larp Preset", flag3 ? "Enabled eight cosmetics; previous choices saved locally" : "Disabled; previous cosmetic choices restored");
            return true;
         } catch (RuntimeException e10) {
            ClientLog.error("Larp Preset", "Could not change cosmetic preset; restore journal retained where needed", e10);
            return false;
         }
      }
   }

   public boolean apply(List<Module> list11, String text7, BooleanSupplier condition3) {
      if (this.flag && !this.flag2) {
         try {
            if (!this.text.equals(text7)) {
               throw new IllegalArgumentException("Active profile changed outside the client");
            } else {
               List list12 = captureCurrent(list11);
               if (this.intValue < 3 && !this.matchesCurrent(list12, condition3)) {
                  return false;
               } else {
                  List list13 = parseRestore(list12, this.jsonObject);

                  try {
                     applyStates(list12, null);
                     this.flag2 = true;
                  } catch (RuntimeException e12) {
                     try {
                        applyStates(list13, this.jsonObject);
                     } catch (RuntimeException e11) {
                        e12.addSuppressed(e11);
                        this.flag2 = true;
                        ClientLog.error("Larp Preset", "Preset recovery failed; local restore journal retained for Off retry", e12);
                        return false;
                     }

                     throw e12;
                  }

                  ClientLog.info("Larp Preset", "Resumed local cosmetic preset for {}", this.text);
                  return true;
               }
            }
         } catch (RuntimeException e13) {
            this.flag = this.flag2 = false;
            this.jsonObject = null;
            this.text = "";
            rollbackFailed(condition3, e13);
            ClientLog.error("Larp Preset", "Could not resume preset; loaded profile retained", e13);
            return false;
         }
      } else {
         return true;
      }
   }

   private boolean matchesCurrent(List<ActiveProfileJournal.ModuleValues> list14, BooleanSupplier condition4) {
      JsonObject json11 = serialize(list14);
      Set set = Set.of("Sky Style", "Nebula Brightness", "Nebula Saturation", "Nebula Intensity");
      Set set2 = Set.of("Vertical Travel", "Sideways Travel", "Motion Period", "Maximum Particles");
      int i4 = 0;

      for (ActiveProfileJournal.ModuleValues moduleValues4 : list14) {
         if (this.intValue != 1 || !(moduleValues4.module instanceof WorldColor) && !(moduleValues4.module instanceof AmbientParticles)) {
            JsonObject json12 = this.jsonObject.getAsJsonObject(moduleValues4.module.getName());
            ProfileCodec.requireBoolean(json12.get("enabled"));
            JsonObject json13 = json12.getAsJsonObject("settings");
            Set set3 = this.intValue == 1 && moduleValues4.module instanceof CustomSky
               ? set
               : moduleValues4.values
                  .keySet()
                  .stream()
                  .map(Setting::getName)
                  .filter(arg5 -> !(moduleValues4.module instanceof AmbientParticles) || !set2.contains(arg5))
                  .collect(Collectors.toSet());
            if (!json13.keySet().equals(set3)) {
               throw new IllegalArgumentException("Invalid legacy restore fields");
            }

            JsonObject json14 = json11.getAsJsonObject(moduleValues4.module.getName());
            json14.add("enabled", json12.get("enabled").deepCopy());

            for (Setting setting3 : moduleValues4.values.keySet()) {
               if (json13.has(setting3.getName())) {
                  SettingValueCodec.decode(setting3, json13.get(setting3.getName()), true);
                  json14.getAsJsonObject("settings").add(setting3.getName(), json13.get(setting3.getName()).deepCopy());
               }
            }

            i4++;
         }
      }

      if (i4 != this.jsonObject.size()) {
         throw new IllegalArgumentException("Invalid legacy restore modules");
      } else {
         JsonObject json15 = this.jsonObject;
         int i5 = this.intValue;
         this.jsonObject = json11;
         this.intValue = 3;

         try {
            if (condition4.getAsBoolean()) {
               return true;
            }
         } catch (RuntimeException e14) {
            ClientLog.warn("Larp Preset", "Preset journal upgrade save failed; loaded profile retained: {}", e14.toString());
         }

         this.jsonObject = json15;
         this.intValue = i5;
         return false;
      }
   }

   public void restore(List<Module> list15, BooleanSupplier condition5) {
      if (this.isActive() && !this.resume(false, list15, this.text, condition5)) {
         throw new IllegalStateException("Larp Preset restore/save failed; configuration load cancelled");
      }
   }

   public void recordModule(Module module3, JsonObject json16) {
      if (this.isActive() && this.jsonObject != null && this.jsonObject.has(module3.getName())) {
         JsonObject json17 = this.jsonObject.getAsJsonObject(module3.getName());
         json16.add("enabled", json17.get("enabled").deepCopy());
         JsonObject json18 = json16.getAsJsonObject("settings");
         json17.getAsJsonObject("settings").entrySet().forEach(arg6 -> json18.add((String)arg6.getKey(), ((JsonElement)arg6.getValue()).deepCopy()));
      }
   }

   private record ModuleValues(Module module, Map<Setting<?>, Object> values) {
   }
}
