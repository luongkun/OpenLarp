package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.larpclient.module.LARP;
import java.io.InputStream;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.Base64;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.TimeUnit;
import java.util.concurrent.atomic.AtomicBoolean;
import java.util.concurrent.atomic.AtomicLong;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;

public final class AppearanceAssets {
   private static final ExecutorService EXECUTOR_SERVICE = Executors.newSingleThreadExecutor(arg -> {
      Thread thread = new Thread(arg, "Larp-Assets");
      thread.setDaemon(true);
      return thread;
   });
   private static final AtomicLong ATOMIC_LONG = new AtomicLong();
   private static volatile AppearanceCodec appearanceCodec = AppearanceCodec.EMPTY;
   public static volatile String y = "Local only";
   public static volatile String text = "";
   private static boolean flag;
   private static final AtomicBoolean ATOMIC_BOOLEAN = new AtomicBoolean();
   private static volatile long longValue;

   public static boolean isBusy() {
      return ATOMIC_BOOLEAN.get();
   }

   private static Path getPath() {
      return MinecraftClient.getInstance().runDirectory.toPath().resolve("config/larp-appearance.json");
   }

   public static AppearanceCodec getAppearanceCodec() {
      return appearanceCodec;
   }

   public static void load() {
      ClientLog.info("Appearance", "Local appearance enabled; multiplayer sharing is removed");
      long l = ATOMIC_LONG.incrementAndGet();
      EXECUTOR_SERVICE.execute(() -> {
         try {
            AppearanceCodec appearanceCodec2 = appearanceCodec;
            if (!flag) {
               Path path = getPath();
               if (Files.exists(path) && Files.size(path) <= 360000L) {
                  appearanceCodec2 = AppearanceCodec.parse(JsonParser.parseString(Files.readString(path)).getAsJsonObject());
               }

               flag = true;
            }

            saveAndApply(appearanceCodec2, l, false);
         } catch (Exception e) {
            text = "Could not load appearance: " + e.getMessage();
         }
      });
   }

   public static void clear() {
      ATOMIC_LONG.incrementAndGet();
      AppearanceOverrides.clear();
      ClientLog.debug("Appearance", "Local appearance disabled; original textures restored");
   }

   public static void resetPart(String text2) {
      long l2 = ATOMIC_LONG.incrementAndGet();
      EXECUTOR_SERVICE.execute(
         () -> {
            AppearanceCodec appearanceCodec3 = appearanceCodec;
            saveAsync(
               new AppearanceCodec(
                  !text2.equals("skin") && !text2.equals("all") ? appearanceCodec3.skin() : "",
                  !text2.equals("cape") && !text2.equals("all") ? appearanceCodec3.cape() : "",
                  appearanceCodec3.slim(),
                  !text2.equals("cape") && !text2.equals("all") ? appearanceCodec3.hideCape() : false,
                  !text2.equals("name") && !text2.equals("all") ? appearanceCodec3.name() : "",
                  new JsonObject()
               ),
               l2
            );
         }
      );
   }

   public static void resetAll(boolean flag2) {
      long l3 = ATOMIC_LONG.incrementAndGet();
      EXECUTOR_SERVICE.execute(() -> {
         AppearanceCodec appearanceCodec4 = appearanceCodec;
         saveAsync(new AppearanceCodec(appearanceCodec4.skin(), appearanceCodec4.cape(), flag2, appearanceCodec4.hideCape(), appearanceCodec4.name(), new JsonObject()), l3);
      });
   }

   public static void importFile(String text3, boolean flag3) {
      long l4 = ATOMIC_LONG.incrementAndGet();
      text = "Loading PNG...";
      EXECUTOR_SERVICE.execute(
         () -> {
            try {
               Path path2 = Path.of(text3);
               if (Files.size(path2) > 131072L) {
                  throw new IllegalArgumentException("PNG exceeds 128 KiB");
               }

               byte[] bs;
               try (InputStream inputStream = Files.newInputStream(path2)) {
                  bs = inputStream.readNBytes(131073);
               }

               SkinImageValidation.validate(bs, flag3);
               String text4 = Base64.getEncoder().encodeToString(bs);
               AppearanceCodec appearanceCodec5 = appearanceCodec;
               saveAndApply(
                  new AppearanceCodec(
                     flag3 ? text4 : appearanceCodec5.skin(), flag3 ? appearanceCodec5.cape() : text4, appearanceCodec5.slim(), flag3 && appearanceCodec5.hideCape(), appearanceCodec5.name(), new JsonObject()
                  ),
                  l4,
                  true
               );
            } catch (Exception e2) {
               text = "Load failed: " + e2.getMessage();
            }
         }
      );
   }

   public static void copyFromPlayer(String text5) {
      if (!text5.matches("[A-Za-z0-9_]{1,16}")) {
         text = "Enter a Minecraft username";
      } else if (System.nanoTime() >= longValue && ATOMIC_BOOLEAN.compareAndSet(false, true)) {
         longValue = System.nanoTime() + TimeUnit.SECONDS.toNanos(5L);
         long l5 = ATOMIC_LONG.incrementAndGet();
         text = "Looking up " + text5 + "...";
         EXECUTOR_SERVICE.execute(
            () -> {
               try {
                  JsonObject json2 = HttpsJsonClient.getJson("https://api.mojang.com/users/profiles/minecraft/" + text5, 8192);
                  String text6 = json2.get("id").getAsString();
                  if (!text6.matches("[0-9a-fA-F]{32}")) {
                     throw new IllegalArgumentException("Invalid profile");
                  }

                  JsonObject json3 = HttpsJsonClient.getJson("https://sessionserver.mojang.com/session/minecraft/profile/" + text6, 32768);
                  JsonObject json4 = null;

                  for (JsonElement json5 : json3.getAsJsonArray("properties")) {
                     JsonObject json6 = json5.getAsJsonObject();
                     if (json6.get("name").getAsString().equals("textures")) {
                        json4 = JsonParser.parseString(new String(Base64.getDecoder().decode(json6.get("value").getAsString()), StandardCharsets.UTF_8))
                           .getAsJsonObject()
                           .getAsJsonObject("textures");
                     }
                  }

                  if (json4 == null || !json4.has("SKIN")) {
                     throw new IllegalArgumentException("No public skin");
                  }

                  JsonObject json7 = json4.getAsJsonObject("SKIN");
                  int i = json7.has("metadata") && "slim".equals(json7.getAsJsonObject("metadata").get("model").getAsString()) ? 1 : 0;
                  saveAndApply(
                     new AppearanceCodec(
                        downloadTexture(json7, true),
                        json4.has("CAPE") ? downloadTexture(json4.getAsJsonObject("CAPE"), false) : "",
                        i != 0,
                        !json4.has("CAPE"),
                        json2.get("name").getAsString(),
                        new JsonObject()
                     ),
                     l5,
                     true
                  );
               } catch (Exception e3) {
                  text = "Import failed: " + e3.getMessage();
               } finally {
                  ATOMIC_BOOLEAN.set(false);
               }
            }
         );
      } else {
         text = "Please wait before starting another lookup";
      }
   }

   private static String downloadTexture(JsonObject json8, boolean flag4) throws Exception {
      String text7 = json8.get("url").getAsString().replace("http://", "https://");
      if (!text7.matches("https://textures\\.minecraft\\.net/texture/[a-fA-F0-9]+")) {
         throw new IllegalArgumentException("Untrusted texture URL");
      } else {
         byte[] bs2 = HttpsJsonClient.get(text7, 131072);
         SkinImageValidation.validate(bs2, flag4);
         return Base64.getEncoder().encodeToString(bs2);
      }
   }

   private static void saveAsync(AppearanceCodec appearanceCodec6, long l6) {
      try {
         saveAndApply(appearanceCodec6, l6, true);
      } catch (Exception e4) {
         text = "Appearance failed: " + e4.getMessage();
      }
   }

   private static void saveAndApply(AppearanceCodec appearanceCodec7, long l7, boolean flag5) throws Exception {
      NativeImage nativeImage = SkinImageValidation.decode(appearanceCodec7.skin(), true);
      NativeImage nativeImage2 = null;

      try {
         nativeImage2 = SkinImageValidation.decode(appearanceCodec7.cape(), false);
      } catch (Exception e5) {
         if (nativeImage != null) {
            nativeImage.close();
         }

         throw e5;
      }

      if (l7 != ATOMIC_LONG.get()) {
         if (nativeImage != null) {
            nativeImage.close();
         }

         if (nativeImage2 != null) {
            nativeImage2.close();
         }
      } else {
         try {
            if (flag5) {
               Path path3 = getPath();
               Files.createDirectories(path3.getParent());
               Path path4 = path3.resolveSibling(path3.getFileName() + ".tmp");
               Files.writeString(path4, appearanceCodec7.json().toString());
               Files.move(path4, path3, StandardCopyOption.REPLACE_EXISTING, StandardCopyOption.ATOMIC_MOVE);
            }
         } catch (Exception e6) {
            if (nativeImage != null) {
               nativeImage.close();
            }

            if (nativeImage2 != null) {
               nativeImage2.close();
            }

            throw e6;
         }

         appearanceCodec = appearanceCodec7;
         final NativeImage capeImage = nativeImage2;
         MinecraftClient.getInstance().execute(() -> {
            if (l7 != ATOMIC_LONG.get()) {
               if (nativeImage != null) {
                  nativeImage.close();
               }

               if (capeImage != null) {
                  capeImage.close();
               }
            } else {
               AppearanceOverrides.clear();
               LARP lARP = LARP.getLARP();
               if (lARP != null && lARP.isOperational()) {
                  AppearanceOverrides.appearance = AppearanceOverrides.create("own", appearanceCodec7, nativeImage, capeImage);
               } else {
                  if (nativeImage != null) {
                     nativeImage.close();
                  }

                  if (capeImage != null) {
                     capeImage.close();
                  }
               }

               text = "Appearance saved";
            }
         });
      }
   }
}
