package com.larp.updater;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonNull;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import com.google.gson.stream.JsonReader;
import com.google.gson.stream.JsonToken;
import java.io.IOException;
import java.io.StringReader;
import java.math.BigDecimal;
import java.nio.ByteBuffer;
import java.nio.charset.CharacterCodingException;
import java.nio.charset.CodingErrorAction;
import java.nio.charset.StandardCharsets;
import java.util.Set;
import java.util.regex.Pattern;

public final class StrictJson {
   public static final int MAX_DOCUMENT = 131072;
   static final Pattern IDENTIFIER = Pattern.compile("[A-Za-z0-9][A-Za-z0-9._-]{0,127}");
   private static final Pattern INTEGER = Pattern.compile("0|[1-9][0-9]*");

   private StrictJson() {
   }

   public static JsonObject object(byte[] bs) throws IOException {
      return object(bs, true);
   }

   static JsonObject metadataObject(byte[] bs2) throws IOException {
      return object(bs2, false);
   }

   private static JsonObject object(byte[] bs3, boolean flag) throws IOException {
      if (bs3.length != 0 && bs3.length <= 131072) {
         String text;
         try {
            text = StandardCharsets.UTF_8
               .newDecoder()
               .onMalformedInput(CodingErrorAction.REPORT)
               .onUnmappableCharacter(CodingErrorAction.REPORT)
               .decode(ByteBuffer.wrap(bs3))
               .toString();
         } catch (CharacterCodingException characterCodingException) {
            throw fail("Invalid UTF-8");
         }

         lexicalStrings(text);

         try {
            JsonReader jsonReader = new JsonReader(new StringReader(text));

            JsonObject json2;
            try {
               jsonReader.setLenient(false);
               int[] is = new int[]{0};
               JsonElement json = read(jsonReader, 0, is, flag);
               if (jsonReader.peek() != JsonToken.END_DOCUMENT || !json.isJsonObject()) {
                  throw fail("Expected one JSON object");
               }

               json2 = json.getAsJsonObject();
            } catch (Throwable t2) {
               try {
                  jsonReader.close();
               } catch (Throwable t) {
                  t2.addSuppressed(t);
               }

               throw t2;
            }

            jsonReader.close();
            return json2;
         } catch (NumberFormatException | IllegalStateException e) {
            throw fail("Malformed JSON");
         }
      } else {
         throw fail("JSON document size");
      }
   }

   private static void lexicalStrings(String text2) throws IOException {
      boolean flag2 = false;
      boolean flag3 = false;

      for (int i = 0; i < text2.length(); i++) {
         char c = text2.charAt(i);
         if (flag2) {
            if (c < ' ') {
               throw fail("Unescaped JSON control character");
            }

            if (flag3) {
               flag3 = false;
            } else if (c == '\\') {
               flag3 = true;
            } else if (c == '"') {
               flag2 = false;
            }
         } else if (c == '"') {
            flag2 = true;
         } else if (c == '\ufeff') {
            throw fail("Unexpected JSON byte order mark");
         }
      }
   }

   private static JsonElement read(JsonReader jsonReader2, int i2, int[] is2, boolean flag4) throws IOException {
      if (i2 <= 24 && ++is2[0] <= 20000) {
         return (JsonElement)(switch (jsonReader2.peek()) {
            case BEGIN_OBJECT -> {
               jsonReader2.beginObject();
               JsonObject json3 = new JsonObject();

               while (jsonReader2.hasNext()) {
                  String text5 = jsonReader2.nextName();
                  validateString(text5, 256);
                  if (json3.has(text5)) {
                     throw fail("Duplicate JSON key");
                  }

                  json3.add(text5, read(jsonReader2, i2 + 1, is2, flag4));
               }

               jsonReader2.endObject();
               yield json3;
            }
            case BEGIN_ARRAY -> {
               jsonReader2.beginArray();
               JsonArray array = new JsonArray();

               while (jsonReader2.hasNext()) {
                  array.add(read(jsonReader2, i2 + 1, is2, flag4));
               }

               jsonReader2.endArray();
               yield array;
            }
            case STRING -> {
               String text4 = jsonReader2.nextString();
               validateString(text4, 131072);
               JsonPrimitive jsonPrimitive4 = new JsonPrimitive(text4);
               yield jsonPrimitive4;
            }
            case NUMBER -> {
               String text3 = jsonReader2.nextString();
               if (!flag4) {
                  if (text3.length() > 128 || !text3.matches("-?(?:0|[1-9][0-9]*)(?:\\.[0-9]+)?(?:[eE][+-]?[0-9]+)?")) {
                     throw fail("Invalid metadata JSON number");
                  }

                  JsonPrimitive jsonPrimitive2;
                  try {
                     jsonPrimitive2 = new JsonPrimitive(new BigDecimal(text3));
                  } catch (NumberFormatException numberFormatException2) {
                     throw fail("Invalid metadata JSON number");
                  }

                  yield jsonPrimitive2;
               } else {
                  if (!INTEGER.matcher(text3).matches() || text3.length() > 16) {
                     throw fail("Expected unsigned integer");
                  }

                  long l;
                  try {
                     l = Long.parseLong(text3);
                  } catch (NumberFormatException numberFormatException) {
                     throw fail("Integer overflow");
                  }

                  if (l > 9007199254740991L) {
                     throw fail("Integer outside interoperable range");
                  }

                  JsonPrimitive jsonPrimitive3 = new JsonPrimitive(l);
                  yield jsonPrimitive3;
               }
            }
            case BOOLEAN -> {
               JsonPrimitive jsonPrimitive = new JsonPrimitive(jsonReader2.nextBoolean());
               yield jsonPrimitive;
            }
            case NULL -> {
               jsonReader2.nextNull();
               JsonNull jsonNull = JsonNull.INSTANCE;
               yield jsonNull;
            }
            default -> throw fail("Unexpected JSON token");
         });
      } else {
         throw fail("JSON structure limit");
      }
   }

   public static void fields(JsonObject json4, String... var1) throws IOException {
      if (!json4.keySet().equals(Set.of(var1))) {
         throw fail("Unexpected or missing JSON fields");
      }
   }

   public static JsonObject child(JsonObject json5, String text6) throws IOException {
      JsonElement json6 = json5.get(text6);
      if (json6 != null && json6.isJsonObject()) {
         return json6.getAsJsonObject();
      } else {
         throw fail("Expected object: " + text6);
      }
   }

   public static String string(JsonObject json7, String text7, int i3) throws IOException {
      JsonElement json8 = json7.get(text7);
      if (json8 != null && json8.isJsonPrimitive() && json8.getAsJsonPrimitive().isString()) {
         String text8 = json8.getAsString();
         validateString(text8, i3);
         return text8;
      } else {
         throw fail("Expected string: " + text7);
      }
   }

   public static String identifier(JsonObject json9, String text9) throws IOException {
      String text10 = string(json9, text9, 128);
      if (!IDENTIFIER.matcher(text10).matches()) {
         throw fail("Invalid identifier: " + text9);
      } else {
         return text10;
      }
   }

   public static long number(JsonObject json10, String text11, long l2, long l3) throws IOException {
      JsonElement json11 = json10.get(text11);
      if (json11 != null && json11.isJsonPrimitive() && json11.getAsJsonPrimitive().isNumber()) {
         long l4;
         try {
            l4 = json11.getAsBigDecimal().longValueExact();
         } catch (NumberFormatException | ArithmeticException arithmeticException) {
            throw fail("Expected exact integer: " + text11);
         }

         if (l4 >= l2 && l4 <= l3) {
            return l4;
         } else {
            throw fail("Integer out of range: " + text11);
         }
      } else {
         throw fail("Expected integer: " + text11);
      }
   }

   static void validateString(String text12, int i4) throws IOException {
      if (text12.length() > i4) {
         throw fail("String limit");
      } else {
         for (int i5 = 0; i5 < text12.length(); i5++) {
            char c2 = text12.charAt(i5);
            if (Character.isHighSurrogate(c2)) {
               i5++;
               if (i5 >= text12.length() || !Character.isLowSurrogate(text12.charAt(i5))) {
                  throw fail("Unpaired surrogate");
               }
            } else if (Character.isLowSurrogate(c2) || c2 == 0) {
               throw fail("Invalid string character");
            }
         }
      }
   }

   static IOException fail(String text13) {
      return new IOException(text13);
   }
}
