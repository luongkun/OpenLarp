package com.larpclient;

import java.io.IOException;
import java.io.InputStream;
import java.util.EnumMap;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

public final class KnifeAssets {
   private static final String TEXT = "/assets/larp-client/knives/";
   static final String[] STRINGS = new String[]{"galaxy_clouds", "galaxy_glow", "galaxy_stars"};
   private static final EnumMap<KnifeType, KnifeMesh> KNIFE_MESH_BY_KNIFE_TYPE = new EnumMap<>(KnifeType.class);
   private static boolean flag;
   private static KnifeMesh knifeMesh;

   public static Identifier textureFor(KnifeType knifeType) {
      return Identifier.of("larp-client", "dynamic/knife_" + knifeType.text2);
   }

   public static Identifier textureId(int i) {
      return Identifier.of("larp-client", "dynamic/knife_" + STRINGS[i]);
   }

   public static KnifeMesh loadedMesh(KnifeType knifeType2) {
      return flag ? KNIFE_MESH_BY_KNIFE_TYPE.get(knifeType2) : null;
   }

   public static KnifeMesh meshFor(KnifeType knifeType3, boolean flag2) {
      return flag && knifeType3 == KnifeType.WATCH && flag2 ? knifeMesh : loadedMesh(knifeType3);
   }

   public static void load() {
      flag = false;
      KNIFE_MESH_BY_KNIFE_TYPE.clear();
      knifeMesh = null;

      for (KnifeType knifeType4 : KnifeType.values()) {
         try {
            KNIFE_MESH_BY_KNIFE_TYPE.put(knifeType4, KnifeMesh.read(KnifeAssets.class.getResourceAsStream("/assets/larp-client/knives/" + knifeType4.text2 + ".bin")));
         } catch (IOException e4) {
            ClientLog.error("SwordModels", "Cannot load " + knifeType4.text2 + "; retaining vanilla sword", e4);
         }
      }

      try {
         knifeMesh = KnifeMesh.read(KnifeAssets.class.getResourceAsStream("/assets/larp-client/knives/dress_watch_slim.bin"))
            .sharing(KNIFE_MESH_BY_KNIFE_TYPE.get(KnifeType.WATCH), "case");
      } catch (IOException e3) {
         KNIFE_MESH_BY_KNIFE_TYPE.remove(KnifeType.WATCH);
         ClientLog.error("SwordModels", "Cannot load slim watch; retaining vanilla sword", e3);
      }

      try {
         for (int i2 = 0; i2 < STRINGS.length; i2++) {
            String text3 = STRINGS[i2];

            try (InputStream inputStream = KnifeAssets.class.getResourceAsStream("/assets/larp-client/knives/" + text3 + ".png")) {
               if (inputStream == null) {
                  throw new IOException("Missing " + text3 + " texture");
               }

               NativeImage nativeImage2 = NativeImage.read(inputStream);

               NativeImageBackedTexture nativeImageBackedTexture;
               try {
                  nativeImageBackedTexture = new NativeImageBackedTexture(() -> "LARP knife " + text3, nativeImage2);
               } catch (RuntimeException e2) {
                  nativeImage2.close();
                  throw e2;
               }

               try {
                  MinecraftClient.getInstance().getTextureManager().registerTexture(textureId(i2), nativeImageBackedTexture);
               } catch (RuntimeException e) {
                  nativeImageBackedTexture.close();
                  throw e;
               }
            }
         }

         ClientLog.debug("SwordModels", "Galaxy blade layers loaded: {}", String.join(", ", STRINGS));
      } catch (RuntimeException | IOException e6) {
         KNIFE_MESH_BY_KNIFE_TYPE.keySet().removeIf(arg -> !arg.isGadget());
         ClientLog.error("SwordModels", "Cannot load the galaxy blade finish; using vanilla swords for coated knives", e6);
      }

      for (KnifeType knifeType5 : KnifeType.values()) {
         try (InputStream inputStream2 = KnifeAssets.class.getResourceAsStream("/assets/larp-client/knives/" + knifeType5.text2 + ".png")) {
            if (inputStream2 == null) {
               throw new IOException("Missing knife texture");
            }

            NativeImage nativeImage = NativeImage.read(inputStream2);

            NativeImageBackedTexture nativeImageBackedTexture2;
            try {
               KnifeMesh knifeMesh2 = KNIFE_MESH_BY_KNIFE_TYPE.get(knifeType5);
               if (knifeMesh2 != null && !knifeType5.isGadget()) {
                  KNIFE_MESH_BY_KNIFE_TYPE.put(knifeType5, knifeMesh2.shaded(nativeImage.getWidth(), nativeImage.getHeight(), nativeImage::getColorArgb));
               }

               nativeImageBackedTexture2 = new NativeImageBackedTexture(() -> "LARP " + knifeType5.text2, nativeImage);
            } catch (RuntimeException e5) {
               nativeImage.close();
               throw e5;
            }

            try {
               MinecraftClient.getInstance().getTextureManager().registerTexture(textureFor(knifeType5), nativeImageBackedTexture2);
            } catch (RuntimeException e7) {
               nativeImageBackedTexture2.close();
               throw e7;
            }
         } catch (RuntimeException | IOException e8) {
            KNIFE_MESH_BY_KNIFE_TYPE.remove(knifeType5);
            ClientLog.error("SwordModels", "Cannot load " + knifeType5.text2 + " texture; using vanilla sword", e8);
         }
      }

      flag = true;
      if (!KNIFE_MESH_BY_KNIFE_TYPE.containsKey(KnifeType.WATCH)) {
         knifeMesh = null;
      }

      for (Entry entry : KNIFE_MESH_BY_KNIFE_TYPE.entrySet()) {
         if (!((KnifeType)entry.getKey()).isGadget()) {
            int i3 = ((KnifeMesh)entry.getValue()).parts().stream().mapToInt(arg -> arg.vertices().length / 8).sum();
            ClientLog.debug(
               "SwordModels",
               "{}: {} vertices, native palm fit Y={} Z={}, cached bevel shading",
               ((KnifeType)entry.getKey()).text,
               i3,
               KnifeHoldTransforms.holdScale((KnifeType)entry.getKey()),
               KnifeHoldTransforms.yawOffset((KnifeType)entry.getKey())
            );
         }
      }

      ClientLog.info("SwordModels", "Loaded {} sword models and textures", KNIFE_MESH_BY_KNIFE_TYPE.size());
   }

   private KnifeAssets() {
   }
}
