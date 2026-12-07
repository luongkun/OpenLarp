package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.math.BigInteger;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;
import java.util.Set;

public final class ProfileShareCodec {
   public static String requireId(JsonObject json, String text2) {
      String text3 = ProfileCodec.boundedString(json, text2, 128);
      if (!text3.matches("[A-Za-z0-9_-]{1,128}")) {
         throw AuthException.getAuthException();
      } else {
         return text3;
      }
   }

   public static String normalizeShareCode(String text4) {
      text4 = text4.trim().toUpperCase(Locale.ROOT);
      if (!text4.matches("(?:LARP-)?[A-F0-9]{16}")) {
         throw new IllegalArgumentException("Enter a LARP share code with 16 hexadecimal characters.");
      } else {
         return text4.startsWith("LARP-") ? text4 : "LARP-" + text4;
      }
   }

   public static String shareCode(JsonObject json2) {
      String text5 = ProfileCodec.boundedString(json2, "shareCode", 21);
      if (!text5.matches("LARP-[A-F0-9]{16}")) {
         throw AuthException.getAuthException();
      } else {
         return text5;
      }
   }

   public static String profileId(JsonObject json3) {
      String text6 = ProfileCodec.boundedString(json3, "id", 16);
      if (!text6.matches("LRP-[A-F0-9]{12}")) {
         throw AuthException.getAuthException();
      } else {
         return text6;
      }
   }

   public static String marketplaceState(JsonObject json4) {
      String text7 = ProfileCodec.enumValue(json4.get("marketplaceState"), "private", "submitted", "approved", "rejected", "removed");

      return switch (text7) {
         case "private" -> "Private (unlisted)";
         case "submitted" -> "Pending review";
         case "approved" -> "Approved";
         case "rejected" -> "Rejected";
         default -> "Removed";
      };
   }

   public static boolean isDiscordShared(JsonObject json5) {
      return json5.has("discordSharing") && ProfileCodec.requireBoolean(json5.get("discordSharing"));
   }

   public static String sharingState(JsonObject json6) {
      if (!isDiscordShared(json6)) {
         return "";
      } else {
         String text8 = ProfileCodec.enumValue(json6.get("marketplaceState"), "private", "submitted", "approved", "rejected", "removed");
         return text8.equals("removed") ? "Taken off Discord by staff" : "Posted in Discord";
      }
   }

   public static List<JsonObject> parseItems(JsonObject json7, boolean flag) {
      if (json7.has("items") && json7.get("items").isJsonArray() && json7.getAsJsonArray("items").size() <= 100) {
         ArrayList list = new ArrayList();

         for (JsonElement json8 : json7.getAsJsonArray("items")) {
            JsonObject json9 = ProfileCodec.requireObject(json8);
            requireId(json9, "id");
            requireId(json9, "revision");
            ProfileCodec.validateName(ProfileCodec.boundedString(json9, "name", 32));
            ProfileCodec.boundedString(json9, "updatedAt", 40);
            if (!flag) {
               shareCode(json9);
               marketplaceState(json9);
               ProfileCodec.boundedString(json9, "rejectionReason", 500);
               sharingState(json9);
            }

            list.add(json9.deepCopy());
         }

         return List.copyOf(list);
      } else {
         throw AuthException.getAuthException();
      }
   }

   public static ProfileShareCodec.Snapshot parseRelease(JsonObject json10) {
      try {
         String text9 = ProfileCodec.boundedString(json10, "version", 40);
         if (!text9.matches("[A-Za-z0-9][A-Za-z0-9.+_-]*")) {
            throw AuthException.getAuthException();
         } else if (!json10.has("updateAvailable")) {
            throw AuthException.getAuthException();
         } else {
            Boolean booleanValue = json10.get("updateAvailable").isJsonNull() ? null : ProfileCodec.requireBoolean(json10.get("updateAvailable"));
            if (Boolean.TRUE.equals(booleanValue) && text9.matches("\\d+(?:\\.\\d+){0,3}") && BuildMetadata.TEXT.matches("\\d+(?:\\.\\d+){0,3}")) {
               String[] texts = text9.split("\\.");
               String[] texts2 = BuildMetadata.TEXT.split("\\.");
               int i = 0;

               for (int i2 = 0; i2 < Math.max(texts.length, texts2.length) && i == 0; i2++) {
                  i = new BigInteger(i2 < texts.length ? texts[i2] : "0").compareTo(new BigInteger(i2 < texts2.length ? texts2[i2] : "0"));
               }

               if (i <= 0) {
                  booleanValue = false;
               }
            }

            ArrayList list2 = new ArrayList();
            list2.add("Larp " + text9 + " — " + ProfileCodec.boundedString(json10, "title", 120));
            list2.add(
               ProfileCodec.boundedString(json10, "releaseDate", 10)
                  + " / Minecraft "
                  + ProfileCodec.boundedString(json10, "minecraftVersion", 40)
                  + " / "
                  + ProfileCodec.enumValue(json10.get("status"), "stable", "beta", "experimental")
            );
            list2.add(ProfileCodec.boundedString(json10, "summary", 500));
            if (json10.has("notice") && !json10.get("notice").isJsonNull()) {
               list2.add(ProfileCodec.boundedString(json10, "notice", 1000));
            }

            if (json10.has("notes") && json10.get("notes").isJsonArray() && json10.getAsJsonArray("notes").size() <= 100) {
               for (JsonElement json11 : json10.getAsJsonArray("notes")) {
                  JsonObject json12 = ProfileCodec.requireObject(json11);
                  list2.add(
                     ProfileCodec.enumValue(json12.get("category"), "Added", "Changed", "Fixed", "Visuals", "Performance", "Notes")
                        + ": "
                        + ProfileCodec.boundedString(json12, "text", 2000)
                  );
               }

               return new ProfileShareCodec.Snapshot(text9, booleanValue, List.copyOf(list2));
            } else {
               throw AuthException.getAuthException();
            }
         }
      } catch (RuntimeException e) {
         throw AuthException.getAuthException();
      }
   }

   public static ProfileShareCodec.Snapshot2 parseStatus(JsonObject json13) {
      try {
         String text10 = ProfileCodec.enumValue(json13.get("state"), "Operational", "Degraded", "Unavailable");
         if (json13.has("services") && json13.get("services").isJsonArray() && json13.getAsJsonArray("services").size() <= 20) {
            byte b = 0;
            ArrayList list3 = new ArrayList();

            for (JsonElement json14 : json13.getAsJsonArray("services")) {
               JsonObject json15 = ProfileCodec.requireObject(json14);
               String text11 = requireId(json15, "id");
               String text12 = ProfileCodec.enumValue(json15.get("state"), "Operational", "Degraded", "Unavailable");
               if (Set.of("authentication", "client-session").contains(text11) && !text12.equals("Operational")) {
                  b = 1;
               }

               list3.add(ProfileCodec.boundedString(json15, "name", 120) + ": " + text12);
            }

            return new ProfileShareCodec.Snapshot2(text10, b != 0, List.copyOf(list3));
         } else {
            throw AuthException.getAuthException();
         }
      } catch (RuntimeException e2) {
         throw AuthException.getAuthException();
      }
   }

   public record Snapshot(String version, Boolean updateAvailable, List<String> lines) {
   }

   public record Snapshot2(String state, boolean authIssue, List<String> lines) {
   }
}
