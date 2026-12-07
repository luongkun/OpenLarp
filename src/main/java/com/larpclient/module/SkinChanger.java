package com.larpclient.module;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.larpclient.ClientLog;
import com.larpclient.HttpsJsonClient;
import com.larpclient.SkinImageValidation;
import com.larpclient.mixin.PlayerSkinTextureDownloaderInvoker;
import java.io.ByteArrayInputStream;
import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.Base64;
import java.util.List;
import java.util.Locale;
import java.util.UUID;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.atomic.AtomicLong;
import java.util.stream.Stream;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.util.DefaultSkinHelper;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;
import net.minecraft.util.Identifier;
import net.minecraft.util.Util;
import net.minecraft.util.AssetInfo.TextureAsset;
import net.minecraft.util.AssetInfo.TextureAssetInfo;

public final class SkinChanger extends Module {
   private static SkinChanger y;
   private static final ExecutorService EXECUTOR_SERVICE = Executors.newSingleThreadExecutor(arg -> {
      Thread thread = new Thread(arg, "Larp-SkinChanger");
      thread.setDaemon(true);
      return thread;
   });
   private final ModeSetting skin = this.addSetting(new ModeSetting("Skin", "Choose a PNG from the skins folder", "None", "None", "Default") {
      @Override
      public boolean isSearchable() {
         return true;
      }

      @Override
      public boolean acceptsValue(String text5) {
         return super.acceptsValue(text5) || SkinChanger.isSkinFile(text5);
      }

      @Override
      public void setValue(String text5) {
         if (!this.getModes().contains(text5) && SkinChanger.isSkinFile(text5)) {
            ArrayList list2 = new ArrayList<>(this.getModes());
            list2.add(text5);
            this.setVisibleModes(list2);
         }

         super.setValue(text5);
      }
   });
   private final ModeSetting model = this.addSetting(new ModeSetting("Model", "Auto uses the copied player's arm type", "Auto", "Auto", "Wide", "Slim"));
   private final TextSetting copyPlayer = this.addSetting(new TextSetting("Copy Player", "Minecraft username; leave empty to use the selected skin", ""));
   private final AtomicLong atomicLong = new AtomicLong();
   private Identifier identifier;
   private boolean flag;
   private volatile boolean flag2;
   private volatile String text = "Select a skin or enter a username";
   private String text2 = "";
   private String text3 = "";
   private long longValue;
   private long longValue2;
   private String text4 = "";
   private boolean flag3;
   private boolean flag4;

   public SkinChanger() {
      super("Skin Changer", "Use a custom or copied skin locally", Category.VISUALS, -1);
      y = this;
      this.skin.visibleWhen(() -> this.copyPlayer.getValue().isBlank());
      this.model.visibleWhen(() -> !this.skin.is("None") || !this.copyPlayer.getValue().isBlank());
      this.skin.onChanged(arg2 -> {
         this.longValue2 = 0L;
         if (this.isActive()) {
            this.refresh();
         }
      });
      this.copyPlayer.onChanged(arg2 -> {
         this.atomicLong.incrementAndGet();
         this.flag3 = true;
         this.longValue2 = 0L;
         this.text2 = arg2.strip();
         this.longValue = System.nanoTime();
      });
   }

   public static SkinChanger getY() {
      return y;
   }

   private Path getPath() {
      return mc.runDirectory.toPath().resolve("config/larp-client/skins");
   }

   @Override
   public String getStatus() {
      return this.text;
   }

   public void openFolder() {
      Path path = this.getPath();
      EXECUTOR_SERVICE.execute(() -> {
         try {
            Files.createDirectories(path);
            mc.execute(() -> Util.getOperatingSystem().open(path));
         } catch (Exception e) {
            this.text = "Could not open skins folder";
            ClientLog.error("SkinChanger", "Folder stage failed", e);
         }
      });
   }

   public void listSkins() {
      Path path2 = this.getPath();
      EXECUTOR_SERVICE.execute(
         () -> {
            try {
               Files.createDirectories(path2);

               List list3;
               try (Stream<Path> stream2 = Files.list(path2)) {
                  list3 = stream2.filter(arg3 -> Files.isRegularFile(arg3) && arg3.getFileName().toString().toLowerCase(Locale.ROOT).endsWith(".png"))
                     .map(arg3 -> arg3.getFileName().toString())
                     .filter(arg3 -> arg3.length() <= 128)
                     .sorted(String.CASE_INSENSITIVE_ORDER)
                     .limit(256L)
                     .toList();
               }

               ArrayList list4 = new ArrayList<>(List.of("None", "Default"));
               list4.addAll(list3);
               mc.execute(() -> this.skin.setVisibleModes(list4));
            } catch (Exception e2) {
               this.text = "Could not read skins folder";
               ClientLog.error("SkinChanger", "Library stage failed", e2);
            }
         }
      );
   }

   @Override
   public void onEnable() {
      this.text3 = "";
      this.longValue2 = 0L;
      this.listSkins();
      this.refresh();
   }

   @Override
   public void onDisable() {
      this.atomicLong.incrementAndGet();
      this.release();
      this.text3 = this.text4 = "";
      this.text = "Original skin restored";
      ClientLog.info("SkinChanger", "Disabled; local texture released");
   }

   @Override
   public void onTick() {
      String text6 = this.copyPlayer.getValue().strip();
      long l = System.nanoTime();
      if (!text6.equals(this.text2)) {
         this.text2 = text6;
         this.longValue = l;
      }

      if (!this.flag2
         && (this.flag3 || !text6.equals(this.text3) || !this.skin.getValue().equals(this.text4))
         && l - this.longValue >= 600000000L
         && l >= this.longValue2) {
         this.refresh();
      }
   }

   public void refresh() {
      if (this.isEnabled() && this.isActive()) {
         if (this.flag2) {
            this.atomicLong.incrementAndGet();
            this.flag3 = true;
         } else {
            this.flag3 = false;
            String text7 = this.copyPlayer.getValue().strip();
            String text8 = this.skin.getValue();
            if (!text7.isEmpty() && !isValidUsername(text7)) {
               this.text = "Enter a Minecraft username (1 to 16 characters)";
            } else if (!text7.isEmpty() || !text8.equals("None") && !text8.equals("Default")) {
               long l2 = this.atomicLong.incrementAndGet();
               this.flag2 = true;
               this.text = text7.isEmpty() ? "Loading " + text8 : "Looking up " + text7 + "...";
               Path path3 = this.getPath();
               EXECUTOR_SERVICE.execute(
                  () -> {
                     NativeImage nativeImage = null;

                     try {
                        byte b = 0;
                        byte[] bs;
                        if (text7.isEmpty()) {
                           Path path4 = path3.resolve(text8).normalize();
                           if (!path4.getParent().equals(path3.normalize()) || !text8.toLowerCase(Locale.ROOT).endsWith(".png")) {
                              throw new IllegalArgumentException("Choose a PNG from the skins folder");
                           }

                           try (InputStream inputStream = Files.newInputStream(path4)) {
                              bs = inputStream.readNBytes(131073);
                           }
                        } else {
                           JsonObject json = HttpsJsonClient.getJson("https://api.mojang.com/users/profiles/minecraft/" + text7, 8192);
                           String text9 = json.get("id").getAsString();
                           if (!text9.matches("[a-fA-F0-9]{32}")) {
                              throw new IllegalArgumentException("Invalid player profile");
                           }

                           JsonObject json2 = HttpsJsonClient.getJson("https://sessionserver.mojang.com/session/minecraft/profile/" + text9, 32768);
                           JsonObject json3 = null;

                           for (JsonElement json4 : json2.getAsJsonArray("properties")) {
                              JsonObject json5 = json4.getAsJsonObject();
                              if (json5.get("name").getAsString().equals("textures")) {
                                 json3 = JsonParser.parseString(
                                       new String(Base64.getDecoder().decode(json5.get("value").getAsString()), StandardCharsets.UTF_8)
                                    )
                                    .getAsJsonObject()
                                    .getAsJsonObject("textures")
                                    .getAsJsonObject("SKIN");
                              }
                           }

                           if (json3 == null) {
                              throw new IllegalArgumentException("Player has no public skin");
                           }

                           String text10 = json3.get("url").getAsString().replace("http://", "https://");
                           if (!text10.matches("https://textures\\.minecraft\\.net/texture/[a-fA-F0-9]+")) {
                              throw new IllegalArgumentException("Unexpected texture URL");
                           }

                           b = (byte)(json3.has("metadata") && "slim".equals(json3.getAsJsonObject("metadata").get("model").getAsString()) ? 1 : 0);
                           bs = HttpsJsonClient.get(text10, 131072);
                        }

                        validateSkin(bs);
                        nativeImage = NativeImage.read(new ByteArrayInputStream(bs));
                        nativeImage = PlayerSkinTextureDownloaderInvoker.larpProcessSkin(nativeImage, "Skin Changer");
                        NativeImage nativeImage2 = nativeImage;
                        nativeImage = null;
                        byte b2 = b;
                        mc.execute(() -> {
                           if (l2 == this.atomicLong.get() && this.isActive()) {
                              try {
                                 Identifier id2 = SkinImageValidation.register("skin-changer-" + l2, nativeImage2);
                                 this.release();
                                 this.identifier = id2;
                                 this.flag = b2 != 0;
                                 this.text3 = text7;
                                 this.text4 = text8;
                                 this.text = text7.isEmpty() ? text8 : "Copied " + text7;
                                 ClientLog.info("SkinChanger", "Skin applied: {}, model={}", this.text, this.model.getValue());
                              } catch (RuntimeException e3) {
                                 nativeImage2.close();
                                 this.text = "Texture registration failed";
                                 ClientLog.error("SkinChanger", "GPU registration failed; previous skin retained", e3);
                              }
                           } else {
                              nativeImage2.close();
                           }
                        });
                     } catch (Exception e4) {
                        mc.execute(() -> {
                           if (l2 == this.atomicLong.get() && this.isActive()) {
                              this.text = "Skin failed: " + e4.getMessage();
                              this.longValue2 = System.nanoTime() + 30000000000L;
                              ClientLog.error("SkinChanger", "Resolve/decode failed; original or previous skin retained", e4);
                           }
                        });
                     } finally {
                        if (nativeImage != null) {
                           nativeImage.close();
                        }

                        mc.execute(() -> this.flag2 = false);
                     }
                  }
               );
            } else {
               this.atomicLong.incrementAndGet();
               this.release();
               this.text3 = text7;
               this.text4 = text8;
               this.text = text8.equals("Default") ? "Default Minecraft skin" : "Original skin";
            }
         }
      }
   }

   public static boolean isSkinFile(String text11) {
      return text11 != null
         && text11.length() <= 128
         && text11.length() > 4
         && !text11.contains("/")
         && !text11.contains("\\")
         && text11.codePoints().noneMatch(Character::isISOControl)
         && text11.toLowerCase(Locale.ROOT).endsWith(".png");
   }

   public static boolean isValidUsername(String text12) {
      return text12 != null && text12.matches("[A-Za-z0-9_]{1,16}");
   }

   public static void validateSkin(byte[] bs2) {
      if (bs2.length >= 33 && bs2.length <= 131072) {
         ByteBuffer buffer = ByteBuffer.wrap(bs2);
         if (buffer.getLong() == -8552249625308161526L && buffer.getInt() == 13 && buffer.getInt() == 1229472850) {
            int i = buffer.getInt();
            int i2 = buffer.getInt();
            if (i != 64 || i2 != 32 && i2 != 64) {
               throw new IllegalArgumentException("Skin must be 64x64 or legacy 64x32");
            }
         } else {
            throw new IllegalArgumentException("Expected PNG");
         }
      } else {
         throw new IllegalArgumentException("Skin must be a PNG of at most 128 KiB");
      }
   }

   private void release() {
      SkinImageValidation.release(this.identifier);
      this.identifier = null;
   }

   private boolean isActive() {
      return this.isRuntimeActive() || this.flag4 && this.isOperational();
   }

   public SkinTextures apply(SkinTextures skinTextures) {
      if (skinTextures == null || this.isRuntimeActive()) {
         return this.resolveSkin(skinTextures);
      } else if (this.isOperational()) {
         if (!this.flag4) {
            this.flag4 = true;
            this.text3 = this.text4 = "";
            this.longValue2 = 0L;
            ClientLog.debug("SkinChanger", "Menu preview loading the saved selection without a world");
         }

         this.onTick();
         return this.resolveSkin(skinTextures);
      } else {
         if (this.flag4 || this.identifier != null) {
            this.flag4 = false;
            this.atomicLong.incrementAndGet();
            this.release();
            this.text3 = this.text4 = "";
            ClientLog.debug("SkinChanger", "Menu preview ended; local texture released");
         }

         return skinTextures;
      }
   }

   public SkinTextures skinFor(UUID uuid, SkinTextures skinTextures2) {
      if (!this.isEnabled()) {
         return skinTextures2;
      } else {
         return this.isRuntimeActive() && skinTextures2 != null && mc.player != null && uuid.equals(mc.player.getUuid()) ? this.resolveSkin(skinTextures2) : skinTextures2;
      }
   }

   private SkinTextures resolveSkin(SkinTextures skinTextures3) {
      if (skinTextures3 == null) {
         return null;
      } else if (this.skin.is("None") && this.copyPlayer.getValue().isBlank() && this.identifier == null) {
         return skinTextures3;
      } else {
         Object obj = this.identifier == null
            ? (this.skin.is("Default") ? DefaultSkinHelper.getSteve().body() : skinTextures3.body())
            : new TextureAssetInfo(this.identifier, this.identifier);
         PlayerSkinType playerSkinType = this.identifier == null
            ? (this.skin.is("Default") ? DefaultSkinHelper.getSteve().model() : skinTextures3.model())
            : (this.flag ? PlayerSkinType.SLIM : PlayerSkinType.WIDE);
         PlayerSkinType playerSkinType2 = this.model.is("Auto") ? playerSkinType : (this.model.is("Slim") ? PlayerSkinType.SLIM : PlayerSkinType.WIDE);
         return new SkinTextures((TextureAsset)obj, skinTextures3.cape(), skinTextures3.elytra(), playerSkinType2, skinTextures3.secure());
      }
   }
}
