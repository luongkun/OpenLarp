package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import java.nio.charset.StandardCharsets;
import java.util.ArrayDeque;
import java.util.List;
import java.util.Set;
import java.util.regex.Pattern;

public final class NotificationCategory {
   private static final ArrayDeque<String> STRINGS = new ArrayDeque<>();
   private static String text = "";
   private static final Set<String> STRING_SET = Set.of("Auth", "Config", "Render", "API", "Module", "Error", "Releases", "Reports", "Status");
   private static final Pattern PATTERN = Pattern.compile(
      "(?i)LARP-[A-F0-9]{4}(?:-[A-F0-9]{4}){3}|LARP-[A-F0-9]{16}|\\b[a-f0-9]{64}\\b|\\bBearer\\s+\\S+|\\bmfa\\.[\\w-]+|\\b[\\w-]{20,}\\.[\\w-]{6}\\.[\\w-]{20,}\\b|(?:license[_ -]?key|access[_ -]?token|refresh[_ -]?token|install[_ -]?token|session[_ -]?token|token|password|client[_ -]?secret|authorization|auth\\.json|hwid)\\s*[\"']?\\s*[:=][^\\r\\n]*|-----BEGIN .*PRIVATE KEY-----[\\s\\S]*?-----END .*PRIVATE KEY-----"
   );

   public static String redact(String text2) {
      return text2 == null
         ? ""
         : PATTERN.matcher(text2).replaceAll("[redacted]").replaceAll("(?:[A-Za-z]:\\\\|/home/|/Users/)[^\\s\"']+", "[path]").replace('§', ' ');
   }

   public static synchronized void recordValue(String text3, NotificationCategory.Event event2) {
      append(text3, event2.name());
   }

   public static synchronized void recordError(String text4, String text5, Throwable t) {
      if (STRING_SET.contains(text4)) {
         append(text4, text5 + " event");
         if (t != null) {
            text = "[Larp/" + text4 + "] " + t.getClass().getSimpleName();
         }
      }
   }

   private static void append(String text6, String text7) {
      if (STRING_SET.contains(text6)) {
         if (STRINGS.size() == 80) {
            STRINGS.removeFirst();
         }

         STRINGS.addLast("[Larp/" + text6 + "] " + text7);
      }
   }

   public static synchronized String join() {
      return String.join("\n", STRINGS);
   }

   public static synchronized String getLastEvent() {
      return text;
   }

   public static JsonObject reportPayload(String text8, String text9, String text10, String text11, List<String> list) {
      text8 = redact(text8).trim();
      text9 = redact(text9).trim();
      if (!text8.isEmpty() && text8.length() <= 120 && text9.length() >= 10 && text9.length() <= 4000) {
         JsonObject json2 = new JsonObject();
         json2.addProperty("title", text8);
         json2.addProperty("description", text9);
         json2.addProperty("minecraftVersion", BuildMetadata.TEXT2);
         json2.addProperty("larpVersion", BuildMetadata.TEXT);
         json2.addProperty("fabricVersion", redact(text10));
         json2.addProperty(
            "operatingSystem", text11.contains("Windows") ? "Windows" : (text11.contains("Mac") ? "macOS" : (text11.contains("Linux") ? "Linux" : "Other"))
         );
         JsonArray array = new JsonArray();
         list.stream().sorted().limit(200L).filter(arg -> arg.matches("[A-Za-z0-9][A-Za-z0-9 _.-]{0,63}")).forEach(array::add);
         json2.add("enabledModules", array);
         json2.addProperty("logs", join());
         json2.addProperty("exception", getLastEvent());
         if (json2.toString().getBytes(StandardCharsets.UTF_8).length > 32768) {
            throw new AuthException(413, "PAYLOAD_TOO_LARGE");
         } else {
            return json2;
         }
      } else {
         throw new IllegalArgumentException("Enter a title (1–120 characters) and description (10–4000 characters).");
      }
   }

   public static enum Event {
      REQUEST_STARTED,
      REQUEST_SUCCEEDED,
      REQUEST_FAILED,
      IMPORT_VALIDATED,
      IMPORT_REJECTED,
      REPORT_ACCEPTED;
   }
}
