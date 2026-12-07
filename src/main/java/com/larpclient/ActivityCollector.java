package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.time.Instant;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;
import java.util.Objects;
import java.util.UUID;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;

public final class ActivityCollector {
   public static final long LONG_VALUE = 60000L;
   public static final long LONG_VALUE2 = 120000L;
   public static final int INT_VALUE = 32;
   private final ActivityCollector.Transport transport;
   private final Consumer<String> consumer;
   private final LinkedHashMap<String, JsonObject> jsonObjectByString = new LinkedHashMap<>();
   private final Map<UUID, Long> longByUUID = new LinkedHashMap<>();
   private String text = "";
   private String text2 = "";
   private String text3 = "";
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private long x;
   private long longValue = -1L;
   private long longValue2;
   private long longValue3;
   private long longValue4;
   private long longValue5;
   private int intValue;
   private long y;
   private ActivityCollector.Session session;
   private String text4;
   private String text5;
   private JsonObject jsonObject;

   public ActivityCollector(ActivityCollector.Transport transport2, Consumer<String> consumer2, JsonObject json) {
      this.transport = transport2;
      this.consumer = consumer2;
      this.jsonObject = json;
   }

   public synchronized void beginSession(String text6, String text7, boolean flag4, long l, long l2) {
      if (!Objects.equals(this.text, text6)) {
         this.clear();
         this.text = text6;
         if (this.jsonObject != null && text6.equals(stringField(this.jsonObject, "scope"))) {
            try {
               this.text2 = stringField(this.jsonObject, "owner");
               JsonArray array = this.jsonObject.getAsJsonArray("pending");
               if (array.size() > 32) {
                  throw new IllegalArgumentException();
               }

               for (JsonElement json2 : array) {
                  JsonObject json3 = json2.getAsJsonObject();
                  parseSession(json3, l2);
                  this.jsonObjectByString.put(stringField(json3, "sessionId"), json3.deepCopy());
               }
            } catch (RuntimeException e) {
               this.jsonObjectByString.clear();
               this.text2 = "";
               this.consumer.accept("Invalid queued activity discarded");
            }
         }

         this.jsonObject = null;
         this.consumer.accept(text6.isEmpty() ? "Collection stopped: account unavailable" : "Checking dashboard consent");
      }

      if (text6.isEmpty()) {
         this.longValue = l;
      } else {
         int i3 = this.flag && l < this.longValue3 ? 1 : 0;
         String text8 = normalizeServer(text7);
         if (!Objects.equals(this.text4, text8)) {
            this.text4 = null;
            this.text5 = null;
         }

         long l3 = this.longValue5 + Math.max(0L, l - this.longValue4);
         int i = this.session != null && l3 / 86400000L != this.session.longValue / 86400000L ? 1 : 0;
         if (this.session != null && i3 != 0 && this.session.text2.equals(text8) && flag4 && this.flag3 && this.longValue >= 0L) {
            this.session.longValue2 = this.session.longValue2 + Math.max(0L, Math.min(2000L, l - this.longValue));
         }

         if (this.session != null && (text8 == null || !this.session.text2.equals(text8) || i3 == 0 || i != 0)) {
            int i2 = i3 != 0 && this.session.text2.equals(text8) ? 1 : 0;
            this.flushSessions(i2 == 0);
         }

         if (i3 != 0 && text8 != null && this.session == null) {
            if (this.text5 == null) {
               this.text5 = UUID.randomUUID().toString();
               this.text4 = text8;
            }

            this.session = new ActivityCollector.Session(text8, l3, this.text5);
            if (i == 0) {
               this.longByUUID.clear();
            }

            this.flag3 = false;
         }

         this.flag3 = flag4;
         this.longValue = l;
         if ((text8 != null || !this.jsonObjectByString.isEmpty()) && l >= this.longValue2 && !this.flag2) {
            JsonObject json4 = i3 != 0 ? this.pendingPayload() : null;
            if (json4 != null || i3 == 0 || text8 != null || l + 60000L >= this.longValue3) {
               this.submitSession(json4, l);
            }
         }
      }
   }

   private JsonObject pendingPayload() {
      if (!this.jsonObjectByString.isEmpty()) {
         return this.jsonObjectByString.values().iterator().next().deepCopy();
      } else {
         return this.session != null ? this.session.getJsonObject() : null;
      }
   }

   private void submitSession(JsonObject json5, long l4) {
      this.flag2 = true;
      this.longValue2 = l4 + 60000L;
      long l5 = this.x;

      CompletableFuture future;
      try {
         future = this.transport.post(this.text, json5);
      } catch (RuntimeException e2) {
         future = CompletableFuture.failedFuture(e2);
      }

      future.whenComplete(
         (arg2, arg) -> {
            synchronized (this) {
               if (l5 == this.x) {
                  this.flag2 = false;
                  this.y++;
                  long l6 = Math.max(l4, this.longValue);
                  if (arg != null) {
                     this.intValue = Math.min(5, this.intValue + 1);
                     this.longValue2 = l6 + Math.min(900000L, 60000L << this.intValue - 1);
                     if (this.intValue == 1) {
                        this.consumer.accept("Activity sync unavailable; retaining bounded queue and backing off");
                     }

                     AuthException authException = PlatformService.toAuthException((Throwable) arg);
                     if (authException.getStatus() == 401 || authException.getStatus() == 403) {
                        this.flag = false;
                        this.flush();
                        this.longValue3 = 0L;
                     } else if (json5 != null && (authException.getStatus() == 400 || authException.getStatus() == 409 || authException.getStatus() == 413)) {
                        this.jsonObjectByString.remove(stringField(json5, "sessionId"));
                        if (this.session != null && this.session.text.equals(stringField(json5, "sessionId"))) {
                           this.session = null;
                        }

                        this.longValue2 = l6 + 900000L;
                        this.consumer.accept("Activity snapshot rejected; collection paused before retrying consent");
                        this.longValue3 = 0L;
                     }
                  } else {
                     try {
                        this.applyConsent((JsonObject)arg2, l6);
                        if (json5 != null
                           && (((JsonObject)arg2).get("accepted").getAsBoolean() || "STALE_SNAPSHOT".equals(stringField((JsonObject)arg2, "reason")))) {
                           String text9 = stringField(json5, "sessionId");
                           JsonObject json6 = this.jsonObjectByString.get(text9);
                           if (json6 != null && json6.equals(json5)) {
                              this.jsonObjectByString.remove(text9);
                           }
                        }

                        if (this.intValue > 0) {
                           this.consumer.accept("Activity sync recovered");
                        }

                        this.intValue = 0;
                     } catch (RuntimeException e3) {
                        this.longValue3 = 0L;
                        this.longValue2 = l6 + 60000L;
                        this.consumer.accept("Invalid activity consent response; collection suspended");
                     }
                  }
               }
            }
         }
      );
   }

   private void applyConsent(JsonObject json7, long l7) {
      String text10 = stringField(json7, "ownerId");
      if (!text10.matches("[0-9]{17,20}")) {
         throw new IllegalArgumentException();
      } else {
         int i4 = json7.getAsJsonPrimitive("enabled").isBoolean() && json7.get("enabled").getAsBoolean() ? 1 : 0;
         long l8 = Instant.parse(stringField(json7, "serverTime")).toEpochMilli();
         String text11 = i4 != 0 ? stringField(json7, "collectionStartsAt") : "";
         long l9 = i4 != 0 ? Instant.parse(text11).toEpochMilli() : 0L;
         if (i4 != 0 && l9 > l8) {
            throw new IllegalArgumentException();
         } else {
            if (!this.text2.isEmpty() && !this.text2.equals(text10)) {
               this.jsonObjectByString.clear();
               this.session = null;
               this.longByUUID.clear();
               this.text5 = null;
               this.text4 = null;
            }

            this.text2 = text10;
            if (i4 == 0) {
               if (this.flag || !this.jsonObjectByString.isEmpty()) {
                  this.consumer.accept("Dashboard tracking off; queued gameplay erased");
               }

               this.jsonObjectByString.clear();
               this.session = null;
               this.longByUUID.clear();
               this.text5 = null;
               this.text4 = null;
            } else if (!this.text3.equals(text11)) {
               this.jsonObjectByString.values().removeIf(arg3 -> Instant.parse(stringField(arg3, "startedAt")).toEpochMilli() < l9);
               if (this.session != null && this.session.longValue < l9) {
                  this.session = null;
                  this.longByUUID.clear();
               }

               if (!this.flag) {
                  this.consumer.accept("Dashboard tracking on; collecting private gameplay activity");
               }
            }

            this.text3 = text11;
            this.flag = i4 != 0;
            this.longValue3 = l7 + 120000L;
            this.longValue5 = l8;
            this.longValue4 = l7;
         }
      }
   }

   public synchronized void recordDamage(UUID uuid, boolean flag5, long l10) {
      if (this.session != null && this.flag && l10 < this.longValue3) {
         this.longByUUID.remove(uuid);
         if (flag5) {
            this.longByUUID.put(uuid, l10);
            if (this.longByUUID.size() > 128) {
               this.longByUUID.remove(this.longByUUID.keySet().iterator().next());
            }
         }
      }
   }

   public synchronized void recordKill(UUID uuid2, long l11) {
      Long longValue6 = this.longByUUID.remove(uuid2);
      if (this.session != null && this.flag && l11 < this.longValue3 && longValue6 != null && l11 >= longValue6 && l11 - longValue6 <= 15000L) {
         this.session.intValue = Math.min(100000, this.session.intValue + 1);
         this.consumer.accept("Server-attributed player kill queued for next activity snapshot");
      }
   }

   public synchronized void clear2() {
      this.longByUUID.clear();
   }

   public synchronized void stop() {
      this.flush();
      this.flag3 = false;
      this.text5 = null;
      this.text4 = null;
   }

   private void flush() {
      this.flushSessions(true);
   }

   private void flushSessions(boolean flag6) {
      if (this.session != null && (this.session.longValue2 >= 1000L || this.session.intValue > 0)) {
         this.jsonObjectByString.put(this.session.text, this.session.getJsonObject());
         if (this.jsonObjectByString.size() > 32) {
            this.jsonObjectByString.remove(this.jsonObjectByString.keySet().iterator().next());
            this.consumer.accept("Activity queue full; oldest unsent session discarded");
         }
      }

      this.session = null;
      if (flag6) {
         this.longByUUID.clear();
      }

      this.flag3 = false;
   }

   private void clear() {
      this.y++;
      this.x++;
      this.jsonObjectByString.clear();
      this.session = null;
      this.longByUUID.clear();
      this.text2 = "";
      this.text3 = "";
      this.flag = false;
      this.flag2 = false;
      this.longValue3 = 0L;
      this.longValue2 = 0L;
      this.intValue = 0;
      this.flag3 = false;
      this.longValue = -1L;
      this.text5 = null;
      this.text4 = null;
   }

   public synchronized long getY() {
      return this.y;
   }

   public synchronized JsonObject getJsonObject() {
      if (this.jsonObject != null && this.text.isEmpty()) {
         return this.jsonObject.deepCopy();
      } else {
         JsonObject json8 = new JsonObject();
         json8.addProperty("format", 1);
         json8.addProperty("scope", this.text);
         json8.addProperty("owner", this.text2);
         JsonArray array2 = new JsonArray();
         this.jsonObjectByString.values().forEach(arg4 -> array2.add(arg4.deepCopy()));
         if (this.session != null && (this.session.longValue2 >= 1000L || this.session.intValue > 0)) {
            if (array2.size() == 32) {
               array2.remove(0);
            }

            array2.add(this.session.getJsonObject());
         }

         json8.add("pending", array2);
         return json8;
      }
   }

   static String stringField(JsonObject json9, String text12) {
      JsonElement json10 = json9.get(text12);
      return json10 != null && !json10.isJsonNull() ? json10.getAsString() : "";
   }

   public static String normalizeServer(String text13) {
      if (text13 != null && text13.length() <= 253) {
         String text14 = text13.trim().toLowerCase(Locale.ROOT);
         if (!text14.matches("(?:[a-z0-9](?:[a-z0-9.-]*[a-z0-9])?|\\[[0-9a-f:]+\\])(?::[0-9]{1,5})?")) {
            return null;
         } else {
            int i5 = text14.startsWith("[") ? text14.indexOf(58, text14.indexOf(93)) : text14.indexOf(58);
            if (i5 >= 0) {
               int i6 = Integer.parseInt(text14.substring(i5 + 1));
               if (i6 < 1 || i6 > 65535) {
                  return null;
               }

               if (i6 == 25565) {
                  text14 = text14.substring(0, i5);
               }
            }

            return text14;
         }
      } else {
         return null;
      }
   }

   static void parseSession(JsonObject json11, long l12) {
      UUID.fromString(stringField(json11, "sessionId"));
      if (json11.has("connectionId")) {
         UUID.fromString(stringField(json11, "connectionId"));
      }

      if (normalizeServer(stringField(json11, "server")) == null) {
         throw new IllegalArgumentException();
      } else {
         long l13 = Instant.parse(stringField(json11, "startedAt")).toEpochMilli();
         if (l13 >= l12 - 7776000000L && l13 <= l12 + 86400000L) {
            int i7 = json11.get("playedSeconds").getAsInt();
            int i8 = json11.get("kills").getAsInt();
            if (i7 < 0 || i7 > 86400 || i8 < 0 || i8 > 100000) {
               throw new IllegalArgumentException();
            }
         } else {
            throw new IllegalArgumentException();
         }
      }
   }

   private static final class Session {
      final String text = UUID.randomUUID().toString();
      final String text2;
      final String text3;
      final long longValue;
      long longValue2;
      int intValue;

      Session(String text15, long l14, String text16) {
         this.text2 = text15;
         this.longValue = l14;
         this.text3 = text16 == null ? this.text : text16;
      }

      JsonObject getJsonObject() {
         JsonObject json12 = new JsonObject();
         json12.addProperty("sessionId", this.text);
         json12.addProperty("server", this.text2);
         json12.addProperty("connectionId", this.text3);
         json12.addProperty("startedAt", Instant.ofEpochMilli(this.longValue).toString());
         json12.addProperty("playedSeconds", this.longValue2 / 1000L);
         json12.addProperty("kills", this.intValue);
         return json12;
      }
   }

   public interface Transport {
      CompletableFuture<JsonObject> post(String var1, JsonObject var2);
   }
}
