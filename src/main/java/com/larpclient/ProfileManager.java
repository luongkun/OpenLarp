package com.larpclient;

import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.larpclient.module.Halloween;
import com.larpclient.module.Module;
import com.larpclient.module.Setting;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.FileAlreadyExistsException;
import java.nio.file.Files;
import java.nio.file.LinkOption;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.Map.Entry;
import java.util.stream.Stream;
import net.fabricmc.loader.api.FabricLoader;

public final class ProfileManager {
   private static final Gson GSON = new GsonBuilder().serializeNulls().setPrettyPrinting().create();
   private final Path path;
   private final Path path2;
   private final Path path3;
   private final PreferenceSaveQueue preferenceSaveQueue = new PreferenceSaveQueue(ProfileManager::writeAtomically);
   private String text = "Default";
   private String text2;
   private ClientPreferences x = new ClientPreferences();
   private final Map<String, JsonObject> jsonObjectByString = new HashMap<>();
   private JsonObject jsonObject = new JsonObject();
   private JsonObject jsonObject2 = new JsonObject();
   public static int intValue;
   public static int intValue2;
   public static boolean flag;
   public static int intValue3;
   public static int intValue4;
   public static int intValue5;
   public static int intValue6;
   public static boolean flag2;
   public static boolean flag3;
   public static boolean flag4;
   public static boolean z;
   public static int intValue7;
   public static boolean flag5;
   public static int intValue8;
   public static int intValue9;
   public static boolean flag6;
   public static boolean flag7;
   public static int intValue10;
   public static boolean flag8;
   public static int intValue11;
   public static boolean flag9;
   public static boolean flag10;
   public static int intValue12;
   public static boolean flag11;
   public static int intValue13;
   public static int intValue14;
   public static boolean flag12;
   public static boolean flag13;
   public static boolean flag14;
   public static boolean flag15;
   public static boolean flag16;
   public static int intValue15;
   public static int intValue16;
   public static boolean flag17;
   public static int intValue17;
   public static int intValue18;
   public static int intValue19;
   public static boolean flag18;
   public static int intValue20;
   public static boolean y;
   public static boolean flag19;
   public static int intValue21;
   public static int intValue22;
   public static boolean flag20;
   public static boolean flag21;
   public static int intValue23;
   public static int intValue24;
   public static int intValue25;

   public ProfileManager() {
      this(FabricLoader.getInstance().getConfigDir().resolve("larp-client"));
   }

   public ProfileManager(Path path4) {
      this.path = path4;
      this.path2 = path4.resolve("profiles");
      this.path3 = path4.resolve("active-profile.txt");
   }

   public ClientPreferences getX() {
      return this.x;
   }

   public boolean setUpdateCheck(boolean flag22) {
      boolean flag23 = this.x.flag3;
      if (flag23 == flag22) {
         return true;
      } else {
         this.x.flag3 = flag22;
         if (!this.savePreferencesNow()) {
            this.x.flag3 = flag23;
            return false;
         } else {
            LarpClient larpClient = LarpClient.getInstance();
            if (larpClient != null) {
               larpClient.setDiscordEnabled(flag22);
            }

            return true;
         }
      }
   }

   public boolean applyIsraelMode(boolean flag24, List<Module> list2) {
      return flag24 && this.x.appearanceRestoreJournal.isActive() && !this.x.appearanceRestoreJournal.resume(false, list2, this.text, this::savePreferencesNow)
         ? false
         : this.x.activeProfileJournal.resume(flag24, list2, this.text, this::savePreferencesNow);
   }

   public boolean applyPreset(boolean flag25, List<Module> list3) {
      return flag25 && this.x.activeProfileJournal.isActive() && !this.x.activeProfileJournal.resume(false, list3, this.text, this::savePreferencesNow)
         ? false
         : this.x.appearanceRestoreJournal.resume(flag25, list3, this.text, this::savePreferencesNow);
   }

   public boolean setDiscordSharing(boolean flag26) {
      if (this.x.flag10 == flag26) {
         return true;
      } else {
         boolean flag27 = this.x.flag10;
         this.x.flag10 = flag26;
         if (!this.savePreferencesNow()) {
            this.x.flag10 = flag27;
            return false;
         } else {
            SoftParticlePipeline.flag = flag26;
            return true;
         }
      }
   }

   public boolean setBloom(BloomQuality.Level level2) {
      Objects.requireNonNull(level2);
      BloomQuality.Level level3 = this.x.level;
      if (level2 == level3) {
         return true;
      } else {
         this.x.level = level2;
         if (!this.savePreferencesNow()) {
            this.x.level = level3;
            return false;
         } else {
            RenderQuality.level = level2;
            return true;
         }
      }
   }

   public boolean bindShortcut(Module module2, Setting<?> setting, int i) {
      SettingShortcuts settingShortcuts2 = this.x.settingShortcuts.getSettingShortcuts();
      this.x.settingShortcuts.bind(module2, setting, i);
      if (this.savePreferencesNow()) {
         ClientLog.info("Input", "Setting shortcut {}.{} set to code {}", module2.getName(), setting.getName(), i);
         return true;
      } else {
         this.x.settingShortcuts = settingShortcuts2;
         return false;
      }
   }

   public boolean savePreferencesNow() {
      try {
         this.preferenceSaveQueue.saveNow(this.path.resolve("menu.json"), GSON.toJson(this.x.getJsonObject()));
         return true;
      } catch (IOException e) {
         ClientLog.error("Menu", "Could not save local interface preferences", e);
         return false;
      }
   }

   public void savePreferences() {
      this.preferenceSaveQueue.schedule(this.path.resolve("menu.json"), GSON.toJson(this.x.getJsonObject()));
   }

   public void saveRecovery() {
      if (this.text2 != null) {
         this.writeRecovery();
      } else {
         String text3;
         try {
            text3 = serialize(this.getJsonObject());
         } catch (IllegalArgumentException e2) {
            ClientLog.error("Config", "Profile " + this.text + " was not saved; its previous saved copy is unchanged", e2);
            return;
         }

         this.preferenceSaveQueue.schedule(this.pathOf(this.text), text3);
         this.preferenceSaveQueue.schedule(this.path3, this.text);
         this.savePreferences();
      }
   }

   public String lastSaveError() {
      return this.preferenceSaveQueue.getLastError();
   }

   public void shutdown() {
      try {
         this.preferenceSaveQueue.close();
      } catch (IOException e3) {
         ClientLog.error("Config", "Final preference flush failed", e3);
      }
   }

   private void loadPreferences() {
      Path path5 = this.path.resolve("menu.json");
      if (Files.exists(path5)) {
         try {
            if (Files.isSymbolicLink(path5) || Files.size(path5) > 131072L) {
               throw new IOException("Unsafe menu preferences");
            }

            this.x = ClientPreferences.fromJson(this.readJson(path5));
         } catch (Exception e4) {
            ClientLog.error("Menu", "Local interface preferences unavailable; using safe defaults", e4);
         }
      }
   }

   public synchronized void rename(String text4, String text5) throws IOException {
      this.preferenceSaveQueue.close2();
      Path path6 = this.pathOf(text4);
      Path path7 = this.pathOf(text5);
      if (!text4.equals(text5)) {
         if (Files.isSymbolicLink(this.path2) || Files.isSymbolicLink(path6) || Files.isSymbolicLink(path7)) {
            throw new IOException("Unsafe profile path");
         }

         if (Files.exists(path7)) {
            throw new FileAlreadyExistsException("That profile name already exists");
         }

         Files.createLink(path7, path6);

         try {
            if (this.text.equals(text4)) {
               writeAtomically(this.path3, text5);
            }
         } catch (IOException e6) {
            Files.deleteIfExists(path7);
            throw e6;
         }

         try {
            Files.delete(path6);
         } catch (IOException e5) {
            if (this.text.equals(text4)) {
               writeAtomically(this.path3, text4);
            }

            Files.deleteIfExists(path7);
            throw e5;
         }

         if (this.text.equals(text4)) {
            this.text = text5;
         }

         this.x.resetModule(text4, text5);
         this.savePreferencesNow();
         ClientLog.info("Config", "Renamed profile {} to {}", text4, text5);
      }
   }

   public synchronized void deleteInternal(String text6) throws IOException {
      this.preferenceSaveQueue.close2();
      if (this.text.equals(text6)) {
         throw new IOException("Load another profile before deleting the current one");
      } else {
         Path path8 = this.pathOf(text6);
         if (!Files.isSymbolicLink(this.path2) && !Files.isSymbolicLink(path8)) {
            Files.delete(path8);
            this.x.forget(text6);
            this.savePreferencesNow();
            ClientLog.info("Config", "Deleted profile {}", text6);
         } else {
            throw new IOException("Unsafe profile path");
         }
      }
   }

   public synchronized void saveAs(String text7, boolean flag28) throws IOException {
      this.importProfile(text7, this.getJsonObject(), flag28, true);
   }

   public synchronized void importJson(String text8, String text9) throws IOException {
      this.importProfile(text9, this.read(text8), false, true);
   }

   public String getActive() {
      return this.text;
   }

   private Path pathOf(String text10) {
      ProfileCodec.validateName(text10);
      return this.path2.resolve(text10 + ".json");
   }

   public List<String> list() {
      try {
         if (!Files.isDirectory(this.path2)) {
            return List.of();
         } else {
            List list4;
            try (Stream<Path> stream2 = Files.list(this.path2)) {
               list4 = stream2.filter(arg -> arg.toString().endsWith(".json") && Files.isRegularFile(arg, LinkOption.NOFOLLOW_LINKS))
                  .map(arg -> arg.getFileName().toString().replaceFirst("\\.json$", ""))
                  .filter(arg -> {
                     try {
                        ProfileCodec.validateName(arg);
                        return true;
                     } catch (IllegalArgumentException e7) {
                        return false;
                     }
                  })
                  .sorted()
                  .toList();
            }

            return list4;
         }
      } catch (IOException e8) {
         ClientLog.error("Config", "Cannot list profiles at " + this.path2, e8);
         return List.of();
      }
   }

   public void saveCurrent() {
      if (this.text2 != null) {
         this.writeRecovery();
      } else {
         this.save(this.text);
      }
   }

   public boolean save(String text11) {
      try {
         this.preferenceSaveQueue.close2();
         Path path9 = this.pathOf(text11);
         writeAtomically(path9, serialize(this.getJsonObject()));
         writeAtomically(this.path3, text11);
         this.x.appearanceRestoreJournal.setActiveProfile(this.text, text11);
         this.x.activeProfileJournal.setActiveProfile(this.text, text11);
         this.text = text11;
         this.text2 = null;
         if (this.x.appearanceRestoreJournal.isActive() || this.x.activeProfileJournal.isActive()) {
            this.savePreferencesNow();
         }

         ClientLog.info("Config", "Saved {}", path9);
         return true;
      } catch (Exception e9) {
         ClientLog.error("Config", "Failed to save profile " + text11, e9);
         return false;
      }
   }

   public boolean load(String text12) {
      try {
         this.preferenceSaveQueue.close2();
         Path path10 = this.pathOf(text12);
         if (!Files.exists(path10)) {
            ClientLog.warn("Config", "Profile not found: {}", path10);
            return false;
         } else {
            JsonObject json2 = this.read(text12);
            String text13 = this.text;
            writeAtomically(this.path3, text12);

            try {
               this.apply(json2);
            } catch (RuntimeException e10) {
               writeAtomically(this.path3, text13);
               throw e10;
            }

            this.text = text12;
            this.text2 = null;
            this.x.recordUse(text12, System.currentTimeMillis());
            this.savePreferencesNow();
            ClientLog.info("Config", "Loaded {}", path10);
            return true;
         }
      } catch (Exception e11) {
         ClientLog.error("Config", "Failed to load profile " + text12 + "; existing values retained where possible", e11);
         return false;
      }
   }

   public void delete(String text14) {
      try {
         this.deleteInternal(text14);
      } catch (Exception e12) {
         ClientLog.error("Config", "Failed to delete profile " + text14, e12);
      }
   }

   public void init() {
      ClientLog.info("Config", "Configuration directory: {}", this.path);
      this.loadPreferences();

      try {
         Files.createDirectories(this.path2);
         if (Files.exists(this.path3)) {
            String text15 = Files.readString(this.path3).trim();

            try {
               this.pathOf(text15);
               this.text = text15;
            } catch (IllegalArgumentException e13) {
               ClientLog.warn("Config", "Invalid active profile; using Default");
            }
         }

         Path path12 = this.pathOf(this.text);
         if (Files.exists(path12, LinkOption.NOFOLLOW_LINKS)) {
            if (!this.load(this.text)) {
               this.text2 = this.text;
               this.writeRecovery();
            }
         } else {
            Path path11 = this.path.resolve("modules.json");
            if (Files.exists(path11)) {
               this.apply(this.readJson(path11));
               ClientLog.info("Config", "Migrated legacy {} to schema 2", path11);
               this.saveCurrent();
            }
         }
      } catch (Exception e14) {
         this.text2 = this.text;
         ClientLog.error("Config", "Configuration load failed; protecting original profile and retaining defaults", e14);
         this.writeRecovery();
      }

      SoftParticlePipeline.flag = this.x.flag10;
      RenderQuality.level = this.x.level;
      this.recover(allModules());
   }

   private synchronized void writeRecovery() {
      String text16 = this.text2;
      if (text16 != null) {
         try {
            if (Files.isSymbolicLink(this.path2)) {
               throw new IOException("Unsafe profile path");
            }

            Files.createDirectories(this.path2);
            Path path13 = Files.createTempFile(this.path2, "larp-recovery-", ".tmp");

            try {
               Files.writeString(path13, serialize(this.getJsonObject()));
               long l = 1L;

               String text17;
               while (true) {
                  text17 = "Recovery " + l;

                  try {
                     Files.createLink(this.pathOf(text17), path13);
                     break;
                  } catch (FileAlreadyExistsException fileAlreadyExistsException) {
                     l++;
                  }
               }

               writeAtomically(this.path3, text17);
               this.x.appearanceRestoreJournal.setActiveProfile(this.text, text17);
               this.x.activeProfileJournal.setActiveProfile(this.text, text17);
               this.text = text17;
               this.text2 = null;
               this.savePreferencesNow();
               ClientLog.warn("Config", "Rejected startup profile {} preserved; fallback saved as {}", text16, text17);
            } finally {
               Files.deleteIfExists(path13);
            }
         } catch (Exception e15) {
            ClientLog.error("Config", "Recovery save failed; automatic saves will preserve rejected profile " + text16, e15);
         }
      }
   }

   void recover(List<Module> list5) {
      if (this.x.appearanceRestoreJournal.getJsonObject().get("active").getAsBoolean()
         && this.x.activeProfileJournal.getJsonObject().get("active").getAsBoolean()) {
         this.x.appearanceRestoreJournal = new AppearanceRestoreJournal();
         this.x.activeProfileJournal = new ActiveProfileJournal();
         this.savePreferencesNow();
         ClientLog.warn("Menu", "Conflicting cosmetic preset journals ignored; loaded profile retained");
      }

      this.x.appearanceRestoreJournal.apply(list5, this.text, this::savePreferencesNow);
      this.x.activeProfileJournal.apply(list5, this.text, this::savePreferencesNow);
   }

   private JsonObject readJson(Path path14) throws IOException {
      try {
         return JsonParser.parseString(Files.readString(path14)).getAsJsonObject();
      } catch (RuntimeException e16) {
         Path path15 = path14.resolveSibling(path14.getFileName() + ".invalid-" + System.currentTimeMillis());
         Files.copy(path14, path15);
         ClientLog.error("Config", "Malformed JSON preserved at " + path15, e16);
         throw e16;
      }
   }

   public JsonObject read(String text18) throws IOException {
      this.preferenceSaveQueue.close2();
      Path path16 = this.pathOf(text18);
      if (!Files.isSymbolicLink(path16) && !Files.isSymbolicLink(this.path2) && Files.size(path16) <= 131072L) {
         return this.readJson(path16);
      } else {
         throw new IOException("Unsafe or oversized profile");
      }
   }

   public boolean exists(String text19) {
      return Files.exists(this.pathOf(text19), LinkOption.NOFOLLOW_LINKS);
   }

   public synchronized void importAs(String text20, JsonObject json3, boolean flag29, List<Module> list6) throws IOException {
      this.importProfile(text20, json3, flag29, false);
   }

   private synchronized void importProfile(String text21, JsonObject json4, boolean flag30, boolean flag31) throws IOException {
      this.preferenceSaveQueue.close2();
      json4 = flag31 ? ProfileCodec.sanitize(json4) : ProfileCodec.sanitizeStrict(json4);
      Path path17 = this.pathOf(text21);
      if (!Files.isSymbolicLink(this.path2) && !Files.isSymbolicLink(path17)) {
         if (Files.exists(path17, LinkOption.NOFOLLOW_LINKS) && !flag30) {
            throw new FileAlreadyExistsException("Choose a new profile name or explicitly confirm replacement.");
         } else {
            String text22 = serialize(json4);
            if (flag30) {
               writeAtomically(path17, text22);
            } else {
               Files.createDirectories(this.path2);
               Path path18 = Files.createTempFile(this.path2, "larp-import-", ".tmp");

               try {
                  Files.writeString(path18, text22);
                  Files.createLink(path17, path18);
               } finally {
                  Files.deleteIfExists(path18);
               }
            }

            ClientLog.debug("Config", "Imported profile saved locally");
         }
      } else {
         throw new IOException("Unsafe profile path");
      }
   }

   private JsonObject getJsonObject() {
      return this.snapshotMerged(allModules());
   }

   private static String serialize(JsonObject json5) {
      ProfileCodec.sanitize(json5);
      String text23 = GSON.toJson(json5);
      return text23.getBytes(StandardCharsets.UTF_8).length <= 131072 ? text23 : json5.toString();
   }

   JsonObject snapshotMerged(List<Module> list7) {
      return merge(this.jsonObject, this.snapshot(list7), this.jsonObject2).getAsJsonObject();
   }

   private static JsonElement merge(JsonElement json6, JsonElement json7, JsonElement json8) {
      if (json6 instanceof JsonObject json9 && json7 instanceof JsonObject json10) {
         JsonObject json11 = json9.deepCopy();

         for (Entry entry2 : json10.entrySet()) {
            JsonElement json12 = json8 instanceof JsonObject json13 ? json13.get((String)entry2.getKey()) : null;
            json11.add((String)entry2.getKey(), merge(json9.get((String)entry2.getKey()), (JsonElement)entry2.getValue(), json12));
         }

         return json11;
      } else {
         return json6 != null && json7.equals(json8) ? json6.deepCopy() : json7.deepCopy();
      }
   }

   private JsonObject snapshot(List<Module> list8) {
      JsonObject json14 = new JsonObject();
      json14.addProperty("schema", 2);
      json14.add("ui", GuiWorkspace.getJsonObject());
      JsonObject json15 = new JsonObject();

      for (Module module3 : list8) {
         JsonObject json16 = new JsonObject();
         json16.addProperty("enabled", module3.isEnabledPreference());
         json16.addProperty("keybind", module3.getKeyBind());
         JsonObject json17 = new JsonObject();

         for (Setting setting2 : module3.getSettings()) {
            json17.add(setting2.getName(), GSON.toJsonTree(setting2.getValue()));
         }

         json16.add("settings", json17);
         this.x.appearanceRestoreJournal.recordModule(module3, json16);
         this.x.activeProfileJournal.recordModule(module3, json16);
         if (this.jsonObjectByString.containsKey(module3.getName())) {
            json16.add("legacySettings", this.jsonObjectByString.get(module3.getName()).deepCopy());
         }

         json15.add(module3.getName(), json16);
      }

      json14.add("modules", json15);
      return json14;
   }

   private void apply(JsonObject json18) {
      this.applyTo(json18, allModules());
   }

   private static List<Module> allModules() {
      LarpClient larpClient2 = LarpClient.getInstance();
      return larpClient2 == null ? List.of() : larpClient2.getModuleManager().getModules();
   }

   void applyTo(JsonObject json19, List<Module> list9) {
      JsonObject json20 = ProfileCodec.sanitize(json19);
      ModuleMigrationNames.migrate(json19, json20);
      JsonObject json21 = json20.has("modules") ? json20.getAsJsonObject("modules") : json20;
      this.x.appearanceRestoreJournal.restore(list9, this::savePreferencesNow);
      this.x.activeProfileJournal.restore(list9, this::savePreferencesNow);
      if (json20.has("ui")) {
         GuiWorkspace.load(json20.getAsJsonObject("ui"));
      } else {
         GuiWorkspace.longValue++;
      }

      if (!json20.has("schema")) {
         ClientLog.info("Config", "Reading legacy module configuration");
      }

      CustomSkySettings.migrate(json21);
      JsonObject json22 = new JsonObject();

      for (Entry entry3 : json21.entrySet()) {
         String text24 = list9.stream().map(Module::getName).filter(((String)entry3.getKey())::equalsIgnoreCase).findFirst().orElse((String)entry3.getKey());
         json22.add(text24, (JsonElement)entry3.getValue());
      }

      json21 = json22;
      json20.add("modules", json22);
      this.jsonObjectByString.clear();

      for (Module module5 : list9) {
         if (module5 instanceof Halloween halloween) {
            halloween.onToggle(json21.keySet().stream().anyMatch("Halloween"::equalsIgnoreCase));
         }
      }

      for (Entry entry4 : json21.entrySet()) {
         String text25 = (String)entry4.getKey();
         Module module4 = list9.stream().filter(arg2 -> arg2.getName().equalsIgnoreCase(text25)).findFirst().orElse(null);
         if (module4 == null) {
            ClientLog.warn("Config", "Unknown module {} ignored", text25);
         } else {
            try {
               JsonObject json23 = ((JsonElement)entry4.getValue()).getAsJsonObject();
               ModuleConfigCodec moduleConfigCodec = ModuleConfigCodec.decode(module4, json23);
               moduleConfigCodec.apply(module4);
               if (moduleConfigCodec.archive() != null) {
                  this.jsonObjectByString.put(module4.getName(), moduleConfigCodec.archive());
               }
            } catch (RuntimeException e17) {
               ClientLog.error("Config", "Invalid module entry " + text25, e17);
            }
         }
      }

      this.jsonObject = json20.deepCopy();
      this.jsonObject2 = this.snapshot(list9);
      ClientLog.info("Config", "Applied supported profile values; unfamiliar values retained for future saves");
   }

   private static void writeAtomically(Path path19, String text26) throws IOException {
      Files.createDirectories(path19.getParent());
      Path path20 = Files.createTempFile(path19.getParent(), "larp-", ".tmp");

      try {
         Files.writeString(path20, text26);

         try {
            Files.move(path20, path19, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
         } catch (AtomicMoveNotSupportedException atomicMoveNotSupportedException) {
            Files.move(path20, path19, StandardCopyOption.REPLACE_EXISTING);
         }
      } finally {
         Files.deleteIfExists(path20);
      }
   }
}
