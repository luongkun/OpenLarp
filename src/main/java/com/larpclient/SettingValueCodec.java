package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonPrimitive;
import com.larpclient.module.BooleanSetting;
import com.larpclient.module.KeybindSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.NumberSetting;
import com.larpclient.module.Setting;
import com.larpclient.module.TextSetting;

public final class SettingValueCodec {
   public static Object decode(Setting<?> setting2, JsonElement json, boolean flag) {
      if (json != null && json.isJsonPrimitive()) {
         JsonPrimitive jsonPrimitive = json.getAsJsonPrimitive();
         if (setting2 instanceof BooleanSetting) {
            if (!jsonPrimitive.isBoolean()) {
               throw new IllegalArgumentException("Expected boolean");
            } else {
               return jsonPrimitive.getAsBoolean();
            }
         } else if (setting2 instanceof TextSetting) {
            if (!jsonPrimitive.isString()) {
               throw new IllegalArgumentException("Expected text");
            } else {
               return TextSetting.sanitize(jsonPrimitive.getAsString());
            }
         } else if (setting2 instanceof ModeSetting modeSetting) {
            if (jsonPrimitive.isString() && modeSetting.acceptsValue(jsonPrimitive.getAsString())) {
               return jsonPrimitive.getAsString();
            } else {
               throw new IllegalArgumentException("Unsupported mode");
            }
         } else if (flag && !jsonPrimitive.isNumber()) {
            throw new IllegalArgumentException("Expected number");
         } else {
            double d = jsonPrimitive.getAsDouble();
            if (!Double.isFinite(d)) {
               throw new IllegalArgumentException("Nonfinite setting");
            } else if (setting2 instanceof NumberSetting numberSetting) {
               if (flag && (d < numberSetting.getMin() || d > numberSetting.getMax())) {
                  throw new IllegalArgumentException("Setting outside range");
               } else {
                  return d;
               }
            } else if (!flag || d == Math.rint(d) && !(d < -2.1474836E9F) && !(d > 2.147483647E9)) {
               int i = jsonPrimitive.getAsInt();
               if (setting2 instanceof KeybindSetting && (i < -1 || i > 348)) {
                  throw new IllegalArgumentException("Invalid keybind");
               } else {
                  return i;
               }
            } else {
               throw new IllegalArgumentException("Expected integer");
            }
         }
      } else {
         throw new IllegalArgumentException("Expected setting primitive");
      }
   }

   public static void apply(Setting setting3, JsonElement json2) {
      setting3.setValue(decode(setting3, json2, false));
   }
}
