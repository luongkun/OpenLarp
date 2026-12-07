package com.larpclient;

import com.mojang.blaze3d.textures.GpuTexture;
import java.util.Arrays;
import java.util.Collections;
import java.util.Locale;
import java.util.Set;
import java.util.WeakHashMap;
import java.util.stream.Collectors;

public final class GlyphTextureRegistry {
   private static final Set<GpuTexture> GPU_TEXTURE_SET = Collections.synchronizedSet(Collections.newSetFromMap(new WeakHashMap<>()));
   private static final Set<String> STRING_SET = Arrays.stream(TextDrawing.Font.values())
      .filter(var0 -> var0 != TextDrawing.Font.HUD)
      .map(var0 -> var0.name().toLowerCase(Locale.ROOT))
      .collect(Collectors.toUnmodifiableSet());

   private GlyphTextureRegistry() {
   }

   public static boolean isOwned(GpuTexture gpuTexture, String text, boolean flag) {
      if (!isClientTexture(text, flag)) {
         return false;
      } else {
         GPU_TEXTURE_SET.add(gpuTexture);
         return true;
      }
   }

   public static boolean contains(GpuTexture gpuTexture2) {
      return GPU_TEXTURE_SET.contains(gpuTexture2);
   }

   public static boolean isClientTexture(String text2, boolean flag2) {
      if (!flag2 && text2 != null && text2.startsWith("larp-client:")) {
         int i = text2.indexOf(47);
         return i > 0 && STRING_SET.contains(text2.substring("larp-client:".length(), i));
      } else {
         return false;
      }
   }
}
