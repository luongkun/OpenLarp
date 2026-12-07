package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.larpclient.module.AimAssist;
import com.larpclient.module.Animations;
import com.larpclient.module.AutoClicker;
import com.larpclient.module.AutoSell;
import com.larpclient.module.CustomCrosshair;
import com.larpclient.module.FakePay;
import com.larpclient.module.Jesus;
import com.larpclient.module.Module;
import com.larpclient.module.PlayerModel;
import com.larpclient.module.Setting;
import java.util.Collections;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

public record ModuleConfigCodec(boolean enabled, int keybind, Map<Setting<?>, Object> settings, JsonObject archive) {
   public static ModuleConfigCodec decode(Module module2, JsonObject json) {
      if (module2 instanceof AimAssist) {
         json = ModuleMigrationNames.migrateAimAssist(json);
      }

      if (module2 instanceof PlayerModel) {
         json = ModuleMigrationNames.migrateChams(json);
      }

      if (module2 instanceof Jesus) {
         json = ModuleMigrationNames.migrateJesus(json);
      }

      ModuleMigrationNames.migrateLegacySettings(json);
      boolean flag = json.has("enabled") ? ProfileCodec.requireBoolean(json.get("enabled")) : module2.isEnabled();
      int i = module2.getKeyBind();
      if (json.has("keybind")) {
         JsonElement json2 = json.get("keybind");
         if (!json2.isJsonPrimitive()) {
            throw new IllegalArgumentException("Invalid module keybind");
         }

         double d = json2.getAsDouble();
         if (!Double.isFinite(d) || d != Math.rint(d) || d < -1.0 || d > 348.0) {
            throw new IllegalArgumentException("Invalid module keybind");
         }

         i = (int)d;
      }

      JsonObject json3 = json.has("settings") ? json.getAsJsonObject("settings").deepCopy() : new JsonObject();
      if (module2 instanceof AutoClicker) {
         AutoClicker.migrate(json3);
      }

      if (module2 instanceof FakePay) {
         FakePay.migrate(json3);
      }

      if (module2 instanceof CustomCrosshair) {
         CustomCrosshair.migrate(json3);
      }

      if (module2 instanceof Animations) {
         Animations.migrate(json3);
      }

      if (module2 instanceof AutoSell) {
         SelectionSettings.migrate(json3);
      }

      LinkedHashMap map = new LinkedHashMap();

      for (Entry entry : json3.entrySet()) {
         Setting setting2 = module2.getSettings().stream().filter(arg -> arg.getName().equals(entry.getKey())).findFirst().orElse(null);
         if (setting2 == null) {
            ClientLog.warn("Config", "Unknown setting {}.{} ignored", module2.getName(), entry.getKey());
         } else {
            try {
               map.put(setting2, SettingValueCodec.decode(setting2, (JsonElement)entry.getValue(), true));
            } catch (RuntimeException e) {
               ClientLog.warn("Config", "Invalid {}.{}; keeping prior/default value: {}", module2.getName(), setting2.getName(), e.toString());
            }
         }
      }

      JsonObject json4 = json.has("legacySettings") ? json.getAsJsonObject("legacySettings").deepCopy() : null;
      return new ModuleConfigCodec(flag, i, Collections.unmodifiableMap(map), json4);
   }

   public void apply(Module module3) {
      boolean flag2 = module3.isEnabled();
      int i2 = module3.getKeyBind();
      LinkedHashMap map2 = new LinkedHashMap();

      for (Setting setting3 : module3.getSettings()) {
         map2.put(setting3, setting3.getValue());
      }

      try {
         if (flag2) {
            module3.disable();
         }

         module3.setKeyBind(this.keybind);
         this.settings.forEach((arg2, arg3) -> ((Setting) arg2).setValue(arg3));
         module3.setEnabled(this.enabled);
      } catch (RuntimeException e3) {
         RuntimeException e4 = e3;
         module3.setKeyBind(i2);

         for (Entry entry2 : (Iterable<Entry>) (Iterable<?>) map2.entrySet()) {
            try {
               ((Setting)entry2.getKey()).setValue(entry2.getValue());
            } catch (RuntimeException e2) {
               e4.addSuppressed(e2);
            }
         }

         module3.setEnabled(flag2);
         throw e4;
      }
   }
}
