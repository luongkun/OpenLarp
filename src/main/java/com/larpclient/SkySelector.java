package com.larpclient;

import com.larpclient.module.CustomSky;
import com.larpclient.module.KeybindSetting;
import com.larpclient.module.ModeSetting;
import com.larpclient.module.Module;
import com.larpclient.module.Setting;
import com.larpclient.module.SkyShader;
import java.util.ArrayList;
import java.util.List;

public final class SkySelector extends Module {
   private final CustomSky customSky;
   private final SkyShader skyShader;
   private final ClientPreferences clientPreferences;
   private final ModeSetting style;
   private static SkySelector skySelector;
   private static List<Module> modules = List.of();
   private static List<Module> modules2 = List.of();

   public SkySelector(CustomSky customSky2, SkyShader skyShader2, ClientPreferences clientPreferences2) {
      super(customSky2.getName(), "Choose a sky effect and adjust its appearance", customSky2.getCategory(), -1);
      this.customSky = customSky2;
      this.skyShader = skyShader2;
      this.clientPreferences = clientPreferences2;
      ArrayList<String> list = new ArrayList<>();
      customSky2.getSkyStyle().getModes().forEach(text -> list.add("World: " + text));
      skyShader2.getMode().getModes().forEach(text -> list.add("Shader: " + text));
      this.style = new ModeSetting(
         "Style", "Choose a sky. Classic and shader skies retain their own appearance settings", "World: Nebula", list.toArray(String[]::new)
      ) {
         public String getValue() {
            return SkySelector.this.currentKind() + ": " + (SkySelector.this.currentKind().equals("World") ? customSky2.getSkyStyle() : skyShader2.getMode()).getValue();
         }

         @Override
         public String getModeLabel(String text) {
            String text2 = text.substring(text.indexOf(": ") + 2);
            return text.startsWith("World:") ? text2 + " (Classic)" : text2;
         }

         @Override
         public boolean isSearchable() {
            return true;
         }

         @Override
         public void setValue(String text) {
            if (!this.acceptsValue(text)) {
               throw new IllegalArgumentException("Unknown sky: " + text);
            } else {
               boolean text2 = SkySelector.this.isEnabled();
               boolean flag = text.startsWith("World:");
               (flag ? customSky2.getSkyStyle() : skyShader2.getMode()).setValue(text.substring(text.indexOf(": ") + 2));
               clientPreferences2.text11 = flag ? "World" : "Shader";
               if (text2) {
                  SkySelector.this.switchTo(flag);
               }

               ClientLog.info("Sky", "Selected {}; enabled={}", text, text2);
            }
         }
      };
   }

   private static KeybindSetting keybind(String text3, Module module2) {
      KeybindSetting keybindSetting = new KeybindSetting(
         text3, "Retains the original sky shortcut. Takes a key or a middle or side mouse button; Escape/Delete clears it", module2.getKeyBind()
      );
      keybindSetting.onChanged(module2::setKeyBind);
      return keybindSetting;
   }

   private String currentKind() {
      if (this.customSky.isEnabled()) {
         this.clientPreferences.text11 = "World";
      } else if (this.skyShader.isEnabled()) {
         this.clientPreferences.text11 = "Shader";
      }

      return this.clientPreferences.text11;
   }

   private void switchTo(boolean flag2) {
      if (flag2) {
         this.skyShader.disable();
         this.customSky.enable();
      } else {
         this.customSky.disable();
         this.skyShader.enable();
      }
   }

   public ModeSetting getStyle() {
      return this.style;
   }

   public List<Setting<?>> keybinds() {
      return List.of(keybind("Classic sky keybind", this.customSky), keybind("Larp sky keybind", this.skyShader));
   }

   public Module getModule() {
      return (Module)(this.currentKind().equals("World") ? this.customSky : this.skyShader);
   }

   public List<Setting<?>> settings() {
      Module module3 = (Module)(this.currentKind().equals("World") ? this.customSky : this.skyShader);
      ModeSetting modeSetting = module3 == this.customSky ? this.customSky.getSkyStyle() : this.skyShader.getMode();
      return module3.getSettings().stream().filter(arg -> arg != modeSetting).toList();
   }

   @Override
   public String getDisplayName() {
      return "Sky";
   }

   @Override
   public boolean hasSettings() {
      return true;
   }

   @Override
   public List<Setting<?>> getSettings() {
      ArrayList list2 = new ArrayList<>(this.customSky.getSettings());
      list2.addAll(this.skyShader.getSettings());
      return list2;
   }

   @Override
   public boolean isEnabled() {
      return this.customSky.isEnabled() || this.skyShader.isEnabled();
   }

   @Override
   public boolean isOperational() {
      return this.isEnabled() ? this.customSky.isOperational() || this.skyShader.isOperational() : false;
   }

   @Override
   public boolean isRuntimeActive() {
      return this.isEnabled() ? this.customSky.isRuntimeActive() || this.skyShader.isRuntimeActive() : false;
   }

   @Override
   public void toggle() {
      this.setEnabled(!this.isEnabled());
   }

   @Override
   public void setEnabled(boolean flag3) {
      if (flag3) {
         this.enable();
      } else {
         this.disable();
      }
   }

   @Override
   public void enable() {
      this.switchTo(this.currentKind().equals("World"));
   }

   @Override
   public void disable() {
      this.currentKind();
      this.customSky.disable();
      this.skyShader.disable();
   }

   public static List<Module> wrap(List<Module> list3, ClientPreferences clientPreferences3) {
      if (skySelector != null && skySelector.clientPreferences == clientPreferences3 && modules.equals(list3)) {
         return modules2;
      } else {
         CustomSky customSky3 = null;
         SkyShader skyShader3 = null;

         for (Module module4 : list3) {
            if (module4 instanceof CustomSky customSky4) {
               customSky3 = customSky4;
            }

            if (module4 instanceof SkyShader skyShader4) {
               skyShader3 = skyShader4;
            }
         }

         if (customSky3 != null && skyShader3 != null) {
            if (skySelector == null || skySelector.customSky != customSky3 || skySelector.skyShader != skyShader3 || skySelector.clientPreferences != clientPreferences3) {
               skySelector = new SkySelector(customSky3, skyShader3, clientPreferences3);
            }

            ArrayList list4 = new ArrayList(list3.size() - 1);

            for (Module module5 : list3) {
               if (module5 == customSky3) {
                  list4.add(skySelector);
               } else if (module5 != skyShader3) {
                  list4.add(module5);
               }
            }

            modules = List.copyOf(list3);
            modules2 = List.copyOf(list4);
            return modules2;
         } else {
            return list3;
         }
      }
   }

   public static Module resolve(Module module6, List<Module> list5, ClientPreferences clientPreferences4) {
      return !(module6 instanceof CustomSky) && !(module6 instanceof SkyShader)
         ? module6
         : wrap(list5, clientPreferences4).stream().filter(arg2 -> arg2 instanceof SkySelector).findFirst().orElse(module6);
   }
}
