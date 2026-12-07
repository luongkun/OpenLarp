package com.larp.updater;

import java.util.Locale;
import java.util.Set;

public record Host(String platform, int javaVersion, String loaderVersion) {
   public Host(String platform, int javaVersion, String loaderVersion) {
      if (platform != null
         && Set.of("linux-x64", "windows-x64", "other").contains(platform)
         && javaVersion >= 21
         && javaVersion <= 99
         && loaderVersion != null
         && loaderVersion.length() <= 128
         && loaderVersion.matches("[0-9]+(?:\\.[0-9]+){1,3}(?:[-+][A-Za-z0-9.-]+)?")) {
         this.platform = platform;
         this.javaVersion = javaVersion;
         this.loaderVersion = loaderVersion;
      } else {
         throw new IllegalArgumentException("Invalid update host");
      }
   }

   public static Host current(String text) {
      String text2 = System.getProperty("os.name", "").toLowerCase(Locale.ROOT);
      String text3 = System.getProperty("os.arch", "").toLowerCase(Locale.ROOT);
      boolean flag = text3.equals("amd64") || text3.equals("x86_64");
      String text4 = flag && text2.startsWith("windows") ? "windows-x64" : (flag && text2.equals("linux") ? "linux-x64" : "other");
      return new Host(text4, Runtime.version().feature(), text);
   }
}
