package com.larpclient;

import com.mojang.blaze3d.shaders.ShaderType;
import java.io.IOException;
import java.io.InputStream;
import java.lang.reflect.Field;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.IdentityHashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.util.Identifier;
import org.lwjgl.opengl.GL31C;

public final class SodiumTerrainMaterialBridge {
   static final Identifier IDENTIFIER = Identifier.of("larp-client", "shaders/temple/sodium_terrain.vsh");
   static final Identifier IDENTIFIER2 = Identifier.of("larp-client", "shaders/temple/sodium_terrain.fsh");
   static final String TEXT = "blocks/block_layer_opaque";
   static final int INT_VALUE = 30;
   private static final Pattern PATTERN = Pattern.compile("\\bvoid\\s+main\\s*\\(\\s*(?:void\\s*)?\\)");
   private static final Pattern PATTERN2 = Pattern.compile("fragColor\\s*=\\s*_linearFog\\(\\s*color\\s*,");
   private static final Pattern PATTERN3 = Pattern.compile("(?m)^\\s*#moj_import\\s*<larp-client:([^>]+)>\\s*$");
   private static final List<String> STRINGS = List.of(
      "_vert_position",
      "u_RegionOffset",
      "_get_draw_translation",
      "_draw_id",
      "_vert_tex_light_coord",
      "_vert_color",
      "u_LightTex",
      "v_Color",
      "u_ProjectionMatrix",
      "u_ModelViewMatrix"
   );
   private static final List<String> STRINGS2 = List.of("v_Color", "u_FogColor", "u_RenderFog", "fragColor");
   private static final int INT_VALUE2 = 600;
   private static final IdentityHashMap<Object, Map<Object, Object>> MAP_BY_OBJECT = new IdentityHashMap<>();
   private static final Object x = new Object();
   private static Method method;
   private static Method method2;
   private static String text;
   private static String text2;
   private static boolean flag;
   private static boolean flag2;
   private static boolean flag3;
   private static int intValue;
   private static int intValue2;
   private static volatile boolean flag4;
   private static volatile boolean flag5;

   static boolean isSupported() {
      return !FabricLoader.getInstance().isModLoaded("iris") && sodiumVersion().startsWith("0.8.");
   }

   static String sodiumVersion() {
      return FabricLoader.getInstance().getModContainer("sodium").map(arg -> arg.getMetadata().getVersion().getFriendlyString()).orElse("");
   }

   static void markFailed() {
      flag2 = true;
   }

   static boolean isWarning() {
      return !flag2 && intValue >= 600;
   }

   static boolean isPatched() {
      return flag3;
   }

   static boolean isEnabled() {
      return flag5;
   }

   static boolean isFailing() {
      return !flag4 && intValue2 >= 600;
   }

   static void disable(boolean flag6) {
      if (!flag2 && ++intValue == 600) {
         ClientLog.warn(
            "TerrainMaterials", "Sodium {} drew no terrain through the terrain material hook in {} frames; keeping Sodium output", sodiumVersion(), 600
         );
      }

      if (flag6 && !flag4 && ++intValue2 == 600) {
         ClientLog.warn(
            "TerrainMaterials",
            "Sodium {} built no chunk mesh through the Snow Ground hook in {} frames; Snow Ground keeps Sodium output",
            sodiumVersion(),
            600
         );
      }
   }

   public static Object programFor(Object obj, Object obj2) {
      markFailed();
      if (!flag3 && WetReflectionEffect.needsWetPass()) {
         try {
            Map map2 = MAP_BY_OBJECT.computeIfAbsent(obj, arg2 -> new HashMap<>());
            Object obj3 = map2.get(obj2);
            if (obj3 == x) {
               return null;
            } else {
               if (obj3 == null) {
                  if (isTranslucent(obj2)) {
                     map2.put(obj2, x);
                     return null;
                  }

                  obj3 = compile(obj, obj2);
                  map2.put(obj2, obj3);
                  ClientLog.info("TerrainMaterials", "Wet Ground and Snow Ground draw Sodium {} pass {} through their variant program", sodiumVersion(), obj2);
               }

               GL31C.glBindBufferBase(35345, 30, WetReflectionEffect.bufferId());
               return obj3;
            }
         } catch (IOException | RuntimeException | ReflectiveOperationException reflectiveOperationException) {
            flag3 = true;
            ClientLog.error("TerrainMaterials", "stage=sodium-variant; Wet Ground and Snow Ground keep Sodium output until resource reload", reflectiveOperationException);
            WetReflectionEffect.reloadTerrain();
            return null;
         }
      } else {
         return null;
      }
   }

   public static void applyMaterial(Object obj4) {
      if (!flag5 && TerrainMaterialClassifier.hasCurrent()) {
         try {
            for (Object obj5 : (Object[])SodiumTerrainMaterialBridge.State.FIELD.get(obj4)) {
               SodiumTerrainMaterialBridge.State.FIELD5
                  .setInt(
                     obj5,
                     TerrainMaterialClassifier.pack(
                        SodiumTerrainMaterialBridge.State.FIELD5.getInt(obj5),
                        SodiumTerrainMaterialBridge.State.FIELD2.getFloat(obj5),
                        SodiumTerrainMaterialBridge.State.FIELD3.getFloat(obj5),
                        SodiumTerrainMaterialBridge.State.FIELD4.getFloat(obj5)
                     )
                  );
            }

            if (!flag4) {
               announce();
            }
         } catch (RuntimeException | LinkageError | ReflectiveOperationException reflectiveOperationException2) {
            fail(reflectiveOperationException2);
         }
      }
   }

   private static synchronized void announce() {
      if (!flag4) {
         flag4 = true;
         ClientLog.info("TerrainMaterials", "Snow Ground tags Sodium {} chunk meshes; relief follows block corners without subdivision", sodiumVersion());
      }
   }

   private static synchronized void fail(Throwable t) {
      if (!flag5) {
         flag5 = true;
         ClientLog.error("TerrainMaterials", "stage=sodium-snow-mesh; Snow Ground keeps Sodium output until resource reload", t);
         MinecraftClient client2 = MinecraftClient.getInstance();
         if (client2 != null) {
            client2.execute(WetReflectionEffect::reloadTerrain);
         }
      }
   }

   public static String patchSource(Identifier id, String text3) {
      if (!flag || text3 == null || !id.getNamespace().equals("sodium")) {
         return text3;
      } else if (id.getPath().equals("blocks/block_layer_opaque.vsh")) {
         return patch(text3, text, ShaderType.VERTEX);
      } else {
         return id.getPath().equals("blocks/block_layer_opaque.fsh") ? patch(text3, text2, ShaderType.FRAGMENT) : text3;
      }
   }

   public static void releaseFor(Object obj6) {
      Map map3 = MAP_BY_OBJECT.remove(obj6);
      if (map3 != null) {
         release(map3);
      }
   }

   static void releaseAll() {
      for (Map map4 : MAP_BY_OBJECT.values()) {
         release(map4);
      }

      MAP_BY_OBJECT.clear();
      text2 = null;
      text = null;
      flag5 = false;
      flag3 = false;
   }

   public static String patch(String text4, String text5, ShaderType shaderType) {
      for (String text6 : shaderType == ShaderType.VERTEX ? STRINGS : STRINGS2) {
         if (!text4.contains(text6)) {
            throw new IllegalStateException("Sodium " + shaderType.getName() + " chunk shader no longer provides " + text6);
         }
      }

      Matcher matcher3 = PATTERN.matcher(text4);
      if (!matcher3.find()) {
         throw new IllegalStateException("Sodium " + shaderType.getName() + " chunk shader has no main()");
      } else {
         int i2 = matcher3.start();
         int i = matcher3.end();
         if (matcher3.find()) {
            throw new IllegalStateException("Sodium " + shaderType.getName() + " chunk shader has more than one main()");
         } else {
            String text7 = text4.substring(0, i2) + text5 + "\nvoid larp_sodium_main()" + text4.substring(i);
            if (shaderType == ShaderType.VERTEX) {
               return text7;
            } else {
               Matcher matcher2 = PATTERN2.matcher(text7);
               if (!matcher2.find()) {
                  throw new IllegalStateException("Sodium fragment chunk shader no longer fogs color through _linearFog");
               } else {
                  i2 = matcher2.start();
                  i = matcher2.end();
                  if (matcher2.find()) {
                     throw new IllegalStateException("Sodium fragment chunk shader fogs color more than once");
                  } else {
                     return text7.substring(0, i2) + "fragColor = _linearFog(larp_terrain(color)," + text7.substring(i);
                  }
               }
            }
         }
      }
   }

   public static String resolveIncludes(String text8, Function<String, String> fn) {
      Matcher matcher4 = PATTERN3.matcher(text8);
      StringBuilder builder = new StringBuilder();

      while (matcher4.find()) {
         String text9 = fn.apply(matcher4.group(1));
         if (text9 == null) {
            throw new IllegalStateException("Missing Larp shader include " + matcher4.group(1));
         }

         if (PATTERN3.matcher(text9).find()) {
            throw new IllegalStateException("Nested Larp shader include in " + matcher4.group(1));
         }

         matcher4.appendReplacement(builder, Matcher.quoteReplacement(text9));
      }

      matcher4.appendTail(builder);
      return builder.toString();
   }

   private static Object compile(Object obj7, Object obj8) throws ReflectiveOperationException, IOException {
      if (text == null || text2 == null) {
         text = resolveIncludes(read(IDENTIFIER), SodiumTerrainMaterialBridge::include);
         text2 = resolveIncludes(read(IDENTIFIER2), SodiumTerrainMaterialBridge::include);
      }

      Method method3 = findMethod(obj7.getClass(), "createShader", 2);
      flag = true;

      Object obj9;
      try {
         obj9 = method3.invoke(obj7, "blocks/block_layer_opaque", obj8);
      } catch (InvocationTargetException invocationTargetException) {
         throw invocationTargetException.getCause() instanceof RuntimeException e ? e : new IllegalStateException(invocationTargetException.getCause());
      } finally {
         flag = false;
      }

      Object obj10 = obj9.getClass().getMethod("bindUniformBlockOptional", String.class, int.class).invoke(obj9, "LarpMaterial", 30);
      if (obj10 == null) {
         delete(obj9);
         throw new IllegalStateException("Sodium terrain material variant lost its LarpMaterial block");
      } else {
         return obj9;
      }
   }

   private static boolean isTranslucent(Object obj11) throws ReflectiveOperationException {
      if (method == null) {
         method = obj11.getClass().getMethod("pass");
      }

      Object obj12 = method.invoke(obj11);
      if (method2 == null) {
         method2 = obj12.getClass().getMethod("isTranslucent");
      }

      return (Boolean)method2.invoke(obj12);
   }

   private static void release(Map<Object, Object> map5) {
      for (Object obj13 : map5.values()) {
         if (obj13 != x) {
            try {
               delete(obj13);
            } catch (RuntimeException | ReflectiveOperationException reflectiveOperationException3) {
               ClientLog.warn("TerrainMaterials", "Sodium terrain material variant release failed: {}", reflectiveOperationException3.toString());
            }
         }
      }

      map5.clear();
   }

   private static void delete(Object obj14) throws ReflectiveOperationException {
      obj14.getClass().getMethod("delete").invoke(obj14);
   }

   private static Method findMethod(Class<?> classValue, String text10, int i3) throws NoSuchMethodException {
      for (Class classValue2 = classValue; classValue2 != null; classValue2 = classValue2.getSuperclass()) {
         for (Method method4 : classValue2.getDeclaredMethods()) {
            if (method4.getName().equals(text10) && method4.getParameterCount() == i3) {
               method4.setAccessible(true);
               return method4;
            }
         }
      }

      throw new NoSuchMethodException(classValue.getName() + "." + text10);
   }

   private static String include(String text11) {
      try {
         return read(Identifier.of("larp-client", "shaders/include/" + text11));
      } catch (IOException e2) {
         return null;
      }
   }

   private static String read(Identifier id2) throws IOException {
      String text12;
      try (InputStream inputStream = MinecraftClient.getInstance().getResourceManager().open(id2)) {
         text12 = new String(inputStream.readAllBytes(), StandardCharsets.UTF_8);
      }

      return text12;
   }

   private SodiumTerrainMaterialBridge() {
   }

   private static final class State {
      static final String TEXT = "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer";
      static final String TEXT2 = "net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder$Vertex";
      static final Field FIELD;
      static final Field FIELD2;
      static final Field FIELD3;
      static final Field FIELD4;
      static final Field FIELD5;

      private static Field field(Class<?> classValue3, String text13, Class<?> classValue4) throws NoSuchFieldException {
         Field field2 = classValue3.getField(text13);
         if (field2.getType() != classValue4) {
            throw new NoSuchFieldException(classValue3.getName() + "." + text13 + " is no longer " + classValue4);
         } else {
            return field2;
         }
      }

      static {
         try {
            ClassLoader classLoader = SodiumTerrainMaterialBridge.class.getClassLoader();
            Class classValue5 = Class.forName("net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer", false, classLoader);
            Class classValue6 = Class.forName("net.caffeinemc.mods.sodium.client.render.chunk.vertex.format.ChunkVertexEncoder$Vertex", false, classLoader);
            FIELD = classValue5.getDeclaredField("vertices");
            if (FIELD.getType() != classValue6.arrayType()) {
               throw new NoSuchFieldException(
                  "net.caffeinemc.mods.sodium.client.render.chunk.compile.pipeline.BlockRenderer.vertices is no longer a vertex array"
               );
            } else {
               FIELD.setAccessible(true);
               FIELD2 = field(classValue6, "x", float.class);
               FIELD3 = field(classValue6, "y", float.class);
               FIELD4 = field(classValue6, "z", float.class);
               FIELD5 = field(classValue6, "color", int.class);
            }
         } catch (ReflectiveOperationException reflectiveOperationException4) {
            throw new ExceptionInInitializerError(reflectiveOperationException4);
         }
      }
   }
}
