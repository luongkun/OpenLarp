package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.larpclient.module.BooleanSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.Setting;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;

public final class SettingShortcuts {
   private static final int INT_VALUE = 256;
   private final Map<String, Map<String, Integer>> mapByString = new LinkedHashMap<>();
   private List<SettingShortcuts.Snapshot> snapshots;
   private List<Module> modules;

   public static boolean isBindable(Setting<?> setting2) {
      return setting2 instanceof BooleanSetting || setting2 instanceof ModeSetting modeSetting && !modeSetting.isSearchable();
   }

   public static Module ownerOf(List<Module> list2, Setting<?> setting3) {
      for (Module module2 : list2) {
         for (Setting setting4 : module2.getSettings()) {
            if (setting4 == setting3) {
               return module2;
            }
         }
      }

      return null;
   }

   public int bindingOf(Module module3, Setting<?> setting5) {
      Map<String, Integer> map = this.mapByString.get(module3.getName());
      return map == null ? -1 : map.getOrDefault(setting5.getName(), -1);
   }

   public void bind(Module module4, Setting<?> setting6, int i) {
      if (!isBindable(setting6)) {
         throw new IllegalArgumentException("Only toggle and choice settings take a shortcut");
      } else if (i != -1 && !KeybindNames.isBound(i)) {
         throw new IllegalArgumentException("Invalid bind code");
      } else {
         String text = moduleKey(module4.getName());
         String text2 = settingKey(setting6.getName());
         if (i == -1) {
            Map map2 = this.mapByString.get(text);
            if (map2 != null && map2.remove(text2) != null && map2.isEmpty()) {
               this.mapByString.remove(text);
            }
         } else {
            if (this.bindingOf(module4, setting6) == -1 && this.count() >= 256) {
               throw new IllegalArgumentException("Too many setting shortcuts");
            }

            this.mapByString.computeIfAbsent(text, arg -> new LinkedHashMap<>()).put(text2, i);
         }

         this.snapshots = null;
      }
   }

   public int count() {
      return this.mapByString.values().stream().mapToInt(Map::size).sum();
   }

   public List<SettingShortcuts.Snapshot> list(List<Module> list3) {
      if (this.snapshots != null && this.modules == list3) {
         return this.snapshots;
      } else {
         ArrayList list4 = new ArrayList();

         for (Module module5 : list3) {
            Map map3 = this.mapByString.get(module5.getName());
            if (map3 != null) {
               for (Setting setting7 : module5.getSettings()) {
                  Integer integer = (Integer)map3.get(setting7.getName());
                  if (integer != null && isBindable(setting7)) {
                     list4.add(new SettingShortcuts.Snapshot(module5, setting7, integer));
                  }
               }
            }
         }

         this.modules = list3;
         return this.snapshots = List.copyOf(list4);
      }
   }

   public SettingShortcuts getSettingShortcuts() {
      return fromJson(this.getJsonObject());
   }

   public JsonObject getJsonObject() {
      JsonObject json = new JsonObject();
      this.mapByString.forEach((arg3, arg2) -> {
         JsonObject json2 = new JsonObject();
         arg2.forEach(json2::addProperty);
         json.add(arg3, json2);
      });
      return json;
   }

   public static SettingShortcuts fromJson(JsonElement json3) {
      SettingShortcuts settingShortcuts = new SettingShortcuts();
      if (json3 != null && json3.isJsonObject()) {
         for (Entry entry : json3.getAsJsonObject().entrySet()) {
            if (((JsonElement)entry.getValue()).isJsonObject()) {
               for (Entry entry2 : ((JsonElement)entry.getValue()).getAsJsonObject().entrySet()) {
                  try {
                     if (settingShortcuts.count() >= 256) {
                        return settingShortcuts;
                     }

                     JsonElement json4 = (JsonElement)entry2.getValue();
                     if (json4.isJsonPrimitive() && json4.getAsJsonPrimitive().isNumber()) {
                        double d = json4.getAsDouble();
                        if (d == Math.rint(d) && KeybindNames.isBound((int)d)) {
                           settingShortcuts.mapByString
                              .computeIfAbsent(moduleKey((String)entry.getKey()), arg4 -> new LinkedHashMap<>())
                              .put(settingKey((String)entry2.getKey()), (int)d);
                        }
                     }
                  } catch (RuntimeException e) {
                  }
               }
            }
         }

         return settingShortcuts;
      } else {
         return settingShortcuts;
      }
   }

   private static String moduleKey(String text3) {
      if (text3 != null && text3.matches("[A-Za-z0-9 _-]{1,128}") && !text3.isBlank()) {
         return text3;
      } else {
         throw new IllegalArgumentException("Invalid module identifier");
      }
   }

   private static String settingKey(String text4) {
      if (text4 != null && !text4.isEmpty() && text4.length() <= 128 && !text4.chars().anyMatch(Character::isISOControl)) {
         return text4;
      } else {
         throw new IllegalArgumentException("Invalid setting identifier");
      }
   }

   public record Snapshot(Module module, Setting<?> setting, int code) {
   }
}
