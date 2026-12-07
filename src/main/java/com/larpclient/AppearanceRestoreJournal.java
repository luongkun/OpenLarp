package com.larpclient;

import com.google.gson.Gson;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.larpclient.module.ChinaHat;
import com.larpclient.module.CustomSky;
import com.larpclient.module.HitFX;
import com.larpclient.module.JumpFX;
import com.larpclient.module.Module;
import com.larpclient.module.Setting;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;

public final class AppearanceRestoreJournal {
   private static final Gson GSON = new Gson();
   private boolean flag;
   private boolean flag2;
   private String text = "";
   private JsonObject jsonObject;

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
      if (this.flag && this.jsonObject != null) {
         json.addProperty("profile", this.text);
         json.add("previous", this.jsonObject.deepCopy());
      }

      return json;
   }

   public static AppearanceRestoreJournal fromJson(JsonObject json2) {
      AppearanceRestoreJournal appearanceRestoreJournal = new AppearanceRestoreJournal();

      try {
         if (!ProfileCodec.requireBoolean(json2.get("active"))) {
            return appearanceRestoreJournal;
         }

         String text4 = ProfileCodec.validateName(ProfileCodec.boundedString(json2, "profile", 128));
         JsonObject json3 = json2.getAsJsonObject("previous");
         if (json3 == null || json3.size() != 4) {
            throw new IllegalArgumentException("Incomplete restore journal");
         }

         appearanceRestoreJournal.flag = true;
         appearanceRestoreJournal.text = text4;
         appearanceRestoreJournal.jsonObject = json3.deepCopy();
      } catch (RuntimeException e) {
         ClientLog.warn("Israel mode", "Invalid local restore journal ignored; profile values retained: {}", e.toString());
      }

      return appearanceRestoreJournal;
   }

   private static <T extends Module> T findModule(List<Module> list, Class<T> classValue) {
      return list.stream()
         .filter(classValue::isInstance)
         .map(classValue::cast)
         .findFirst()
         .orElseThrow(() -> new IllegalStateException("Missing cosmetic: " + classValue.getSimpleName()));
   }

   private static List<AppearanceRestoreJournal.ModuleValues> captureCurrent(List<Module> list2) {
      CustomSky customSky = findModule(list2, CustomSky.class);
      ChinaHat chinaHat = findModule(list2, ChinaHat.class);
      JumpFX jumpFX = findModule(list2, JumpFX.class);
      HitFX hitFX = findModule(list2, HitFX.class);
      return List.of(
         new AppearanceRestoreJournal.ModuleValues(customSky, Map.of(customSky.getSkyStyle(), "Israel Flag")),
         new AppearanceRestoreJournal.ModuleValues(chinaHat, Map.of(chinaHat.getMode(), "Kippah", chinaHat.getZ(), true)),
         new AppearanceRestoreJournal.ModuleValues(jumpFX, Map.of(jumpFX.getMode(), "Star of David")),
         new AppearanceRestoreJournal.ModuleValues(hitFX, Map.of(hitFX.getPreset(), "Cash", hitFX.getParticles(), true))
      );
   }

   private static JsonObject serialize(List<AppearanceRestoreJournal.ModuleValues> list3) {
      JsonObject json4 = new JsonObject();

      for (AppearanceRestoreJournal.ModuleValues moduleValues : list3) {
         JsonObject json5 = new JsonObject();
         json5.addProperty("enabled", moduleValues.module.isEnabled());
         JsonObject json6 = new JsonObject();
         moduleValues.values.keySet().forEach(arg -> json6.add(arg.getName(), GSON.toJsonTree(arg.getValue())));
         json5.add("settings", json6);
         json4.add(moduleValues.module.getName(), json5);
      }

      return json4;
   }

   private static List<AppearanceRestoreJournal.ModuleValues> parseRestore(List<AppearanceRestoreJournal.ModuleValues> list4, JsonObject json7) {
      if (json7 != null && json7.size() == list4.size()) {
         ArrayList list5 = new ArrayList();

         for (AppearanceRestoreJournal.ModuleValues moduleValues2 : list4) {
            JsonObject json8 = json7.getAsJsonObject(moduleValues2.module.getName());
            ProfileCodec.requireBoolean(json8.get("enabled"));
            JsonObject json9 = json8.getAsJsonObject("settings");
            if (json9.size() != moduleValues2.values.size()) {
               throw new IllegalArgumentException("Unexpected restore settings");
            }

            LinkedHashMap map2 = new LinkedHashMap();

            for (Setting setting : moduleValues2.values.keySet()) {
               map2.put(setting, SettingValueCodec.decode(setting, json9.get(setting.getName()), true));
            }

            list5.add(new AppearanceRestoreJournal.ModuleValues(moduleValues2.module, map2));
         }

         return list5;
      } else {
         throw new IllegalArgumentException("Invalid restore journal");
      }
   }

   private static void applyStates(List<AppearanceRestoreJournal.ModuleValues> list6, JsonObject json10) {
      for (AppearanceRestoreJournal.ModuleValues moduleValues3 : list6) {
         moduleValues3.values.forEach((arg2, arg3) -> {
            if (!Objects.equals(arg2.getValue(), arg3)) {
               ((Setting<? super Object>)arg2).setValue(arg3);
            }
         });
         int i = json10 != null && !ProfileCodec.requireBoolean(json10.getAsJsonObject(moduleValues3.module.getName()).get("enabled")) ? 0 : 1;
         moduleValues3.module.setEnabled(i != 0);
         if ((moduleValues3.module.isEnabled() ? 1 : 0) != i) {
            throw new IllegalStateException("Cosmetic activation failed: " + moduleValues3.module.getName());
         }
      }
   }

   public boolean resume(boolean flag3, List<Module> list7, String text5, BooleanSupplier condition) {
      if (flag3 == this.isActive()) {
         return true;
      } else {
         try {
            List list8 = captureCurrent(list7);
            if (flag3) {
               this.jsonObject = serialize(list8);
               this.text = ProfileCodec.validateName(text5);
               this.flag = true;
               if (!condition.getAsBoolean()) {
                  this.flag = false;
                  this.jsonObject = null;
                  return false;
               }

               this.flag2 = true;

               try {
                  applyStates(list8, null);
               } catch (RuntimeException e5) {
                  try {
                     applyStates(parseRestore(list8, this.jsonObject), this.jsonObject);
                     this.flag = this.flag2 = false;
                  } catch (RuntimeException e3) {
                     e5.addSuppressed(e3);
                  }

                  condition.getAsBoolean();
                  throw e5;
               }
            } else {
               List list9 = parseRestore(list8, this.jsonObject);
               this.flag = false;
               if (!condition.getAsBoolean()) {
                  this.flag = true;
                  return false;
               }

               try {
                  applyStates(list9, this.jsonObject);
                  this.flag2 = false;
                  this.jsonObject = null;
                  this.text = "";
               } catch (RuntimeException e4) {
                  this.flag = true;

                  try {
                     applyStates(list8, null);
                  } catch (RuntimeException e2) {
                     e4.addSuppressed(e2);
                  }

                  condition.getAsBoolean();
                  throw e4;
               }
            }

            ClientLog.info("Israel mode", flag3 ? "Enabled four cosmetics; previous choices saved locally" : "Disabled; previous cosmetic choices restored");
            return true;
         } catch (RuntimeException e6) {
            ClientLog.error("Israel mode", "Could not change cosmetic preset; restore journal retained where needed", e6);
            return false;
         }
      }
   }

   public boolean apply(List<Module> list10, String text6, BooleanSupplier condition2) {
      if (this.flag && !this.flag2) {
         try {
            if (!this.text.equals(text6)) {
               throw new IllegalArgumentException("Active profile changed outside the client");
            } else {
               List list11 = captureCurrent(list10);
               List list12 = parseRestore(list11, this.jsonObject);

               try {
                  applyStates(list11, null);
                  this.flag2 = true;
               } catch (RuntimeException e8) {
                  try {
                     applyStates(list12, this.jsonObject);
                  } catch (RuntimeException e7) {
                     e8.addSuppressed(e7);
                     this.flag2 = true;
                     ClientLog.error("Israel mode", "Preset recovery failed; local restore journal retained for Off retry", e8);
                     return false;
                  }

                  throw e8;
               }

               ClientLog.info("Israel mode", "Resumed local cosmetic preset for {}", this.text);
               return true;
            }
         } catch (RuntimeException e9) {
            this.flag = this.flag2 = false;
            this.jsonObject = null;
            this.text = "";
            condition2.getAsBoolean();
            ClientLog.error("Israel mode", "Could not resume preset; loaded profile retained", e9);
            return false;
         }
      } else {
         return true;
      }
   }

   public void restore(List<Module> list13, BooleanSupplier condition3) {
      if (this.isActive() && !this.resume(false, list13, this.text, condition3)) {
         throw new IllegalStateException("Israel mode restore/save failed; configuration load cancelled");
      }
   }

   public void recordModule(Module module2, JsonObject json11) {
      if (this.isActive() && this.jsonObject != null && this.jsonObject.has(module2.getName())) {
         JsonObject json12 = this.jsonObject.getAsJsonObject(module2.getName());
         json11.add("enabled", json12.get("enabled").deepCopy());
         JsonObject json13 = json11.getAsJsonObject("settings");
         json12.getAsJsonObject("settings").entrySet().forEach(arg4 -> json13.add((String)arg4.getKey(), ((JsonElement)arg4.getValue()).deepCopy()));
      }
   }

   private record ModuleValues(Module module, Map<Setting<?>, Object> values) {
   }
}
