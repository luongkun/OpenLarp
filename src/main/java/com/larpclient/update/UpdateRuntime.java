package com.larpclient.update;

import com.larp.updater.UpdateManifest;
import com.larpclient.ClientLog;
import com.larpclient.ClientPreferences;
import com.larpclient.LarpClient;
import com.larpclient.ProfileManager;
import java.io.IOException;
import java.io.InputStream;
import java.net.URI;
import java.nio.file.Files;
import java.nio.file.Path;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.util.Util;

public final class UpdateRuntime {
   private static UpdateService service;
   private static String unavailable = "Updates are unavailable. Use the official downloads page.";
   private static String dismissed = "";
   private static String shownReceipt = "";
   private static final int INSTALLER_LIMIT = 8388608;

   private UpdateRuntime() {
   }

   public static synchronized void start() {
   }

   public static UpdateService service() {
      return service;
   }

   public static String unavailable() {
      return unavailable;
   }

   private static ClientPreferences preferences() {
      return LarpClient.getInstance().getProfileManager().getX();
   }

   public static void open(Screen screen2) {
      MinecraftClient.getInstance().setScreen(new UpdateScreen(screen2));
   }

   public static void officialDownloads() {
   }

   public static boolean automatic(boolean flag) {
      ProfileManager profileManager = LarpClient.getInstance().getProfileManager();
      boolean flag3 = preferences().flag2;
      preferences().flag2 = flag;
      if (!profileManager.savePreferencesNow()) {
         preferences().flag2 = flag3;
         return false;
      } else {
         if (flag && service != null) {
            service.check();
         }

         return true;
      }
   }

   public static boolean skip() {
      if (service != null && service.snapshot().release() != null) {
         ProfileManager profileManager2 = LarpClient.getInstance().getProfileManager();
         String text3 = preferences().text;
         preferences().text = service.snapshot().release().releaseId();
         if (!profileManager2.savePreferencesNow()) {
            preferences().text = text3;
            return false;
         } else {
            later();
            return true;
         }
      } else {
         return false;
      }
   }

   public static void later() {
      dismissed = noticeKey();
   }

   public static boolean notice() {
      return UpdateNotices.visible(noticeKey(), dismissed, preferences().text);
   }

   private static String noticeKey() {
      return UpdateNotices.key(service == null ? null : service.snapshot(), preferences().text2, shownReceipt);
   }

   public static String noticeAction() {
      return noticeKey().startsWith("installed:") ? "What's new" : "View update";
   }

   public static String noticeDetail() {
      if (noticeKey().startsWith("installed:")) {
         return "What's new in this version";
      } else {
         UpdateManifest.Release release2 = service == null ? null : service.snapshot().release();
         return release2 == null ? "Client updates" : "Version " + release2.version() + " / " + release2.minecraft();
      }
   }

   public static String noticeTitle() {
      if (service == null) {
         return "Updates";
      } else {
         UpdateService.Snapshot snapshot2 = service.snapshot();
         if (noticeKey().startsWith("installed:")) {
            return snapshot2.installedNotice().startsWith("local-restore:") ? "Previous build restored" : "Updated to " + service.identity().version();
         } else {
            return switch (snapshot2.state()) {
               case QUEUED -> "Updates on close";
               case READY -> "Update downloaded";
               case DOWNLOADING -> "Downloading update";
               default -> "Update available";
            };
         }
      }
   }

   public static void noticeShown() {
      if (noticeKey().startsWith("installed:")) {
         String text4 = service.snapshot().installedNotice();
         if (!text4.equals(shownReceipt)) {
            shownReceipt = text4;
            if (!text4.equals(preferences().text2)) {
               ProfileManager profileManager3 = LarpClient.getInstance().getProfileManager();
               String text5 = preferences().text2;
               preferences().text2 = text4;
               if (!profileManager3.savePreferencesNow()) {
                  preferences().text2 = text5;
               }
            }
         }
      }
   }

   public static void stop() {
      if (service != null) {
         boolean flag4 = service.snapshot().state() == UpdateService.State.QUEUED;
         service.close();
         if (flag4) {
            try (InputStream inputStream = UpdateRuntime.class.getResourceAsStream("/assets/larp-client/updates/LarpUpdater.jar")) {
               if (inputStream == null) {
                  throw new IOException("Bundled installer is missing");
               }

               byte[] bs = inputStream.readNBytes(8388609);
               if (bs.length > 8388608) {
                  throw new IOException("Bundled installer size limit");
               }

               service.launchInstaller(bs, installerJava());
               ClientLog.info(
                  "Updates",
                  "Installer started; version {} installs after Minecraft exits (config/larp-client/updates/installer.log)",
                  service.snapshot().release().version()
               );
            } catch (Exception e) {
               ClientLog.error("Updates", "Could not start the installer; the approved update stays queued for the next close", e);
            }
         }
      }
   }

   static Path installerJava() {
      Path path = ProcessHandle.current()
         .info()
         .command()
         .map(arg -> Path.of(arg))
         .orElseGet(() -> Path.of(System.getProperty("java.home"), "bin", "java"));
      Path path2 = path.resolveSibling("javaw.exe");
      return path.getFileName().toString().equalsIgnoreCase("java.exe") && Files.isRegularFile(path2) ? path2 : path;
   }
}
