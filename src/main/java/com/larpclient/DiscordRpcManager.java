package com.larpclient;

import com.google.gson.JsonArray;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import java.io.IOException;
import java.nio.channels.ByteChannel;
import java.nio.charset.StandardCharsets;
import java.util.List;
import java.util.UUID;
import java.util.concurrent.Executors;
import java.util.concurrent.ScheduledExecutorService;
import java.util.concurrent.TimeUnit;
import java.util.function.Consumer;

public final class DiscordRpcManager implements AutoCloseable {
   public static final String TEXT = "1491537245591572480";
   private static final long LONG_VALUE = TimeUnit.SECONDS.toNanos(10L);
   private final Object lock = new Object();
   private final List<String> strings;
   private final DiscordRpcManager.Callback callback;
   private final Consumer<String> consumer;
   private final long longValue;
   private final long longValue2 = System.currentTimeMillis() / 1000L;
   private final ScheduledExecutorService scheduledExecutorService = Executors.newSingleThreadScheduledExecutor(
      var0 -> Thread.ofPlatform().daemon().name("Larp-Discord-Guard").unstarted(var0)
   );
   private volatile boolean flag;
   private volatile boolean flag2;
   private volatile long longValue3;
   private volatile DiscordRpcManager.Resource resource;
   private Thread thread;

   public DiscordRpcManager(boolean flag3) {
      this(
         DiscordPipeLocator.candidatePaths(System.getProperty("os.name", ""), System.getenv()),
         DiscordPipeLocator::open,
         arg -> ClientLog.info("Discord", arg),
         15000L
      );
      this.setEnabled(flag3);
   }

   DiscordRpcManager(List<String> list, DiscordRpcManager.Callback callback2, Consumer<String> consumer2, long l) {
      this.strings = List.copyOf(list);
      this.callback = callback2;
      this.consumer = consumer2;
      this.longValue = l;
   }

   public void setEnabled(boolean flag4) {
      synchronized (this.lock) {
         if (!this.flag2 && this.flag != flag4) {
            this.flag = flag4;
            this.longValue3++;
            DiscordPresenceStatus.publish(flag4 ? DiscordPresenceStatus.State.WAITING : DiscordPresenceStatus.State.OFF, null);
            if (this.thread == null && flag4) {
               this.scheduledExecutorService.scheduleWithFixedDelay(this::disconnect, 0L, 100L, TimeUnit.MILLISECONDS);
               this.thread = Thread.ofPlatform().daemon().name("Larp-Discord-RPC").start(this::connectLoop);
            }

            this.lock.notifyAll();
         }
      }
   }

   @Override
   public void close() {
      synchronized (this.lock) {
         this.flag2 = true;
         this.flag = false;
         this.longValue3++;
         DiscordPresenceStatus.publish(DiscordPresenceStatus.State.OFF, null);
         this.lock.notifyAll();
         if (this.thread == null) {
            this.scheduledExecutorService.shutdown();
         }
      }
   }

   private boolean isCurrent(DiscordRpcManager.Resource resource2) {
      return !this.flag2 && this.flag && resource2.longValue == this.longValue3;
   }

   private void disconnect() {
      DiscordRpcManager.Resource resource3 = this.resource;
      if (resource3 != null && (!this.isCurrent(resource3) || System.nanoTime() > resource3.longValue2)) {
         resource3.close();
      }
   }

   private void connectLoop() {
      byte b = 0;

      try {
         while (!this.flag2) {
            synchronized (this.lock) {
               while (!this.flag && !this.flag2) {
                  this.lock.wait();
               }

               if (this.flag2) {
                  return;
               }
            }

            DiscordRpcManager.Resource resource5 = new DiscordRpcManager.Resource(this.longValue3);
            this.resource = resource5;
            String text = "desktop discovery";

            try {
               for (String text2 : this.strings) {
                  if (!this.isCurrent(resource5)) {
                     break;
                  }

                  try {
                     resource5.byteChannel = this.callback.open(text2);
                     break;
                  } catch (IOException e) {
                  }
               }

               if (resource5.byteChannel == null) {
                  throw new IOException("Discord desktop unavailable");
               }

               label478:
               if (this.isCurrent(resource5)) {
                  text = "handshake";
                  resource5.longValue2 = System.nanoTime() + LONG_VALUE;
                  JsonObject json2 = new JsonObject();
                  json2.addProperty("v", 1);
                  json2.addProperty("client_id", "1491537245591572480");
                  send(resource5, 0, json2);
                  JsonObject json3 = receive(resource5);
                  if ("DISPATCH".equals(stringField(json3, "cmd")) && "READY".equals(stringField(json3, "evt"))) {
                     DiscordAvatarClient discordAvatarClient = DiscordAvatarClient.read(objectField(objectField(json3, "data"), "user"));
                     if (!this.isCurrent(resource5)) {
                        continue;
                     }

                     String text3 = UUID.randomUUID().toString();
                     text = "activity acknowledgement";
                     send(resource5, 1, activityPayload(this.longValue2, text3));
                     JsonObject json = receive(resource5);
                     if ("SET_ACTIVITY".equals(stringField(json, "cmd")) && text3.equals(stringField(json, "nonce"))) {
                        if (!this.isCurrent(resource5)) {
                           continue;
                        }

                        resource5.longValue2 = Long.MAX_VALUE;
                        b = 0;
                        DiscordPresenceStatus.publish(DiscordPresenceStatus.State.ONLINE, discordAvatarClient);
                        this.consumer
                           .accept("Rich Presence connected: Playing with larpclient.com" + (discordAvatarClient == null ? "" : "; desktop account shown on the account card"));
                        text = "connected session";

                        while (true) {
                           if (!this.isCurrent(resource5)) {
                              break label478;
                           }

                           receive(resource5);
                        }
                     }

                     throw new IOException("Discord activity acknowledgement missing");
                  }

                  throw new IOException("Discord handshake rejected");
               }
            } catch (RuntimeException | IOException e2) {
               if (this.isCurrent(resource5) && b == 0) {
                  this.consumer.accept("Rich Presence unavailable at " + text + "; retrying every 15 seconds while enabled");
                  b = 1;
               }
            } finally {
               resource5.close();
               this.resource = null;
               DiscordPresenceStatus.publish(this.flag && !this.flag2 ? DiscordPresenceStatus.State.WAITING : DiscordPresenceStatus.State.OFF, null);
               if (!this.flag && !this.flag2 && resource5.byteChannel != null) {
                  this.consumer.accept("Rich Presence disabled; local IPC released");
               }
            }

            synchronized (this.lock) {
               if (this.isCurrent(resource5)) {
                  this.lock.wait(this.longValue);
               }
            }
         }
      } catch (InterruptedException e3) {
         Thread.currentThread().interrupt();
      } finally {
         DiscordRpcManager.Resource resource4 = this.resource;
         if (resource4 != null) {
            resource4.close();
         }

         this.scheduledExecutorService.shutdown();
         this.consumer.accept("Rich Presence stopped; local IPC released");
      }
   }

   static JsonObject activityPayload(long l2, String text4) {
      JsonObject json4 = new JsonObject();
      json4.addProperty("type", 0);
      json4.addProperty("name", "larpclient.com");
      json4.addProperty("details", "Playing with larpclient.com");
      json4.addProperty("state", "Minecraft " + BuildMetadata.TEXT2);
      JsonObject json5 = new JsonObject();
      json5.addProperty("start", l2);
      json4.add("timestamps", json5);
      JsonObject json6 = new JsonObject();
      json6.addProperty("label", "larpclient.com");
      json6.addProperty("url", "https://larpclient.com");
      JsonArray array = new JsonArray();
      array.add(json6);
      json4.add("buttons", array);
      JsonObject json7 = new JsonObject();
      json7.addProperty("pid", ProcessHandle.current().pid());
      json7.add("activity", json4);
      JsonObject json8 = new JsonObject();
      json8.addProperty("cmd", "SET_ACTIVITY");
      json8.addProperty("nonce", text4);
      json8.add("args", json7);
      return json8;
   }

   private static void send(DiscordRpcManager.Resource resource6, int i, JsonObject json9) throws IOException {
      DiscordPipeLocator.writeFrame(resource6.byteChannel, i, json9.toString().getBytes(StandardCharsets.UTF_8));
   }

   private static JsonObject receive(DiscordRpcManager.Resource resource7) throws IOException {
      while (true) {
         DiscordPipeLocator.OpcodeData opcodeData = DiscordPipeLocator.readFrame(resource7.byteChannel);
         if (opcodeData.opcode() == 3) {
            DiscordPipeLocator.writeFrame(resource7.byteChannel, 4, opcodeData.data());
         } else if (opcodeData.opcode() != 4) {
            if (opcodeData.opcode() != 1) {
               throw new IOException("Discord closed IPC");
            }

            JsonObject json10 = JsonParser.parseString(new String(opcodeData.data(), StandardCharsets.UTF_8)).getAsJsonObject();
            if ("ERROR".equals(stringField(json10, "evt"))) {
               throw new IOException("Discord rejected RPC command");
            }

            return json10;
         }
      }
   }

   static JsonObject objectField(JsonObject json11, String text5) {
      JsonElement json12 = json11 == null ? null : json11.get(text5);
      return json12 != null && json12.isJsonObject() ? json12.getAsJsonObject() : null;
   }

   static String stringField(JsonObject json13, String text6) {
      JsonElement json14 = json13.get(text6);
      return json14 != null && json14.isJsonPrimitive() && json14.getAsJsonPrimitive().isString() ? json14.getAsString() : "";
   }

   @FunctionalInterface
   interface Callback {
      ByteChannel open(String var1) throws IOException;
   }

   private static final class Resource implements AutoCloseable {
      final long longValue;
      volatile ByteChannel byteChannel;
      volatile long longValue2 = Long.MAX_VALUE;

      Resource(long l3) {
         this.longValue = l3;
      }

      @Override
      public void close() {
         ByteChannel byteChannel2 = this.byteChannel;
         if (byteChannel2 != null) {
            try {
               byteChannel2.close();
            } catch (IOException e4) {
            }
         }
      }
   }
}
