package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import com.larpclient.module.FakeSpawner;
import java.net.URI;
import java.net.http.HttpClient;
import java.net.http.HttpRequest;
import java.net.http.HttpRequest.BodyPublishers;
import java.net.http.HttpRequest.Builder;
import java.net.http.HttpResponse.BodyHandlers;
import java.time.Duration;
import java.util.ArrayDeque;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;
import java.util.function.Consumer;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import net.minecraft.client.MinecraftClient;
import net.minecraft.text.Text;
import net.minecraft.util.Formatting;

public final class DonutAuctionApi {
   private static final DonutAuctionApi z = new DonutAuctionApi();
   private static final String TEXT = "https://api.donutsmp.net/v1/auction/list/";
   private static final long LONG_VALUE = 10000L;
   private static final long LONG_VALUE2 = 600L;
   private static final Pattern PATTERN = Pattern.compile("[0-9a-fA-F]{8}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{4}-[0-9a-fA-F]{12}");
   private static final Pattern PATTERN2 = Pattern.compile("(?<![A-Za-z0-9])[A-Za-z0-9]{16,}(?![A-Za-z0-9])");
   private final HttpClient httpClient = HttpClient.newBuilder().connectTimeout(Duration.ofSeconds(10L)).build();
   private final Map<String, DonutAuctionApi.PriceAt> priceAtByString = new HashMap<>();
   private final ArrayDeque<DonutAuctionApi.TermOnResult> termOnResults = new ArrayDeque<>();
   private long longValue;
   private boolean flag;

   private DonutAuctionApi() {
   }

   public static DonutAuctionApi getZ() {
      return z;
   }

   public void onChatMessage(Text text2) {
      if (text2 != null) {
         String text3 = text2.getString();
         if (text3 != null && !text3.isBlank()) {
            String text4 = text3.toLowerCase(Locale.ROOT);
            if (text4.contains("api") && (text4.contains("key") || text4.contains("token"))) {
               String text5 = extractKey(text3);
               if (text5 != null && !text5.equals(FakeSpawner.getFakeSpawner().getApiKey())) {
                  FakeSpawner fakeSpawner = FakeSpawner.getFakeSpawner();
                  fakeSpawner.setApiKey(text5);
                  fakeSpawner.save();
                  notify("DonutSMP API token captured", Formatting.GREEN);
               }
            }
         }
      }
   }

   public void tick() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      int i = client2 != null && client2.player != null && client2.world != null ? 1 : 0;
      this.flag = i != 0;
      if (i != 0 && !FakeSpawner.getFakeSpawner().getApiKey().isBlank()) {
         long l = System.currentTimeMillis();
         if (l - this.longValue >= 600L && !this.termOnResults.isEmpty()) {
            DonutAuctionApi.TermOnResult termOnResult = this.termOnResults.poll();
            this.longValue = l;
            this.fetchPrice(client2, termOnResult, 0);
         }
      }
   }

   public void lookup(String text6, Consumer<Long> consumer) {
      String text7 = normalize(text6);
      if (!text7.isEmpty()) {
         DonutAuctionApi.PriceAt priceAt = this.priceAtByString.get(text7);
         if (priceAt != null && System.currentTimeMillis() - priceAt.at() < 10000L) {
            consumer.accept(priceAt.price());
         } else {
            for (DonutAuctionApi.TermOnResult termOnResult2 : this.termOnResults) {
               if (termOnResult2.term().equals(text7)) {
                  return;
               }
            }

            if (!FakeSpawner.getFakeSpawner().getApiKey().isBlank()) {
               this.enqueue(new DonutAuctionApi.TermOnResult(text7, consumer));
            }
         }
      }
   }

   public long cachedPrice(String text8) {
      DonutAuctionApi.PriceAt priceAt2 = this.priceAtByString.get(normalize(text8));
      return priceAt2 == null ? 0L : priceAt2.price();
   }

   private void enqueue(DonutAuctionApi.TermOnResult termOnResult3) {
      this.termOnResults.add(termOnResult3);
   }

   private void fetchPrice(MinecraftClient client3, DonutAuctionApi.TermOnResult termOnResult4, int i2) {
      String text9 = FakeSpawner.getFakeSpawner().getApiKey();
      if (text9 != null && !text9.isBlank() && i2 <= 1) {
         Builder builder = HttpRequest.newBuilder(URI.create("https://api.donutsmp.net/v1/auction/list/1"))
            .timeout(Duration.ofSeconds(15L))
            .header("Authorization", "Bearer " + text9)
            .header("Accept", "application/json");
         if (i2 == 0) {
            builder.header("Content-Type", "application/json")
               .method("GET", BodyPublishers.ofString("{\"search\":\"" + termOnResult4.term() + "\",\"sort\":\"lowest_price\"}"));
         } else {
            builder.GET();
         }

         this.httpClient.sendAsync(builder.build(), BodyHandlers.ofString()).whenComplete((arg, arg2) -> client3.execute(() -> {
            if (arg2 == null && arg.statusCode() != 401) {
               if (arg.statusCode() != 200) {
                  this.fetchPrice(client3, termOnResult4, i2 + 1);
               } else {
                  long l2 = parsePrice((String)arg.body(), termOnResult4.term());
                  this.priceAtByString.put(termOnResult4.term(), new DonutAuctionApi.PriceAt(l2, System.currentTimeMillis()));
                  termOnResult4.onResult().accept(l2);
               }
            } else if (arg != null && arg.statusCode() == 401) {
               this.priceAtByString.put(termOnResult4.term(), new DonutAuctionApi.PriceAt(0L, System.currentTimeMillis()));
               termOnResult4.onResult().accept(0L);
            } else {
               this.fetchPrice(client3, termOnResult4, i2 + 1);
            }
         }));
      } else {
         this.priceAtByString.put(termOnResult4.term(), new DonutAuctionApi.PriceAt(0L, System.currentTimeMillis()));
         termOnResult4.onResult().accept(0L);
      }
   }

   private static long parsePrice(String text10, String text11) {
      try {
         JsonElement json2 = JsonParser.parseString(text10);
         if (!json2.isJsonObject()) {
            return 0L;
         } else {
            JsonObject json3 = json2.getAsJsonObject();
            JsonElement json4 = json3.get("result");
            if (json4 != null && json4.isJsonArray()) {
               long l3 = Long.MAX_VALUE;

               for (JsonElement json5 : json4.getAsJsonArray()) {
                  if (json5.isJsonObject()) {
                     JsonObject json6 = json5.getAsJsonObject();
                     JsonElement json7 = json6.get("price");
                     if (json7 != null && !json7.isJsonNull()) {
                        double d;
                        try {
                           d = json7.getAsDouble();
                        } catch (NumberFormatException numberFormatException) {
                           continue;
                        }

                        if (!(d <= 0.0)) {
                           JsonElement json8 = json6.get("item");
                           if (json8 != null && json8.isJsonObject()) {
                              JsonObject json9 = json8.getAsJsonObject();
                              if (matchesItem(json9, text11)) {
                                 long l4 = 1L;
                                 JsonElement json10 = json9.get("count");
                                 if (json10 != null && !json10.isJsonNull()) {
                                    l4 = Math.max(1L, json10.getAsLong());
                                 }

                                 l3 = Math.min(l3, Math.max(1L, Math.round(d / l4)));
                              }
                           }
                        }
                     }
                  }
               }

               return l3 == Long.MAX_VALUE ? 0L : l3;
            } else {
               return 0L;
            }
         }
      } catch (Exception e) {
         return 0L;
      }
   }

   private static boolean matchesItem(JsonObject json11, String text12) {
      String text13 = baseName(text12);
      String text14 = stringField(json11, "id");
      if (text14 != null) {
         return baseName(text14).equals(text13);
      } else {
         String text15 = stringField(json11, "display_name");
         return text15 != null && baseName(text15).equals(text13);
      }
   }

   private static String baseName(String text16) {
      String text17 = normalize(text16).replace(' ', '_').replace('-', '_');
      int i3 = text17.indexOf(58);
      return i3 >= 0 ? text17.substring(i3 + 1) : text17;
   }

   private static String normalize(String text18) {
      return text18 == null ? "" : text18.trim().toLowerCase(Locale.ROOT);
   }

   private static String stringField(JsonObject json12, String text19) {
      JsonElement json13 = json12.get(text19);
      if (json13 != null && !json13.isJsonNull()) {
         String text20 = json13.getAsString();
         return text20 != null && !text20.isBlank() ? text20 : null;
      } else {
         return null;
      }
   }

   private static String extractKey(String text21) {
      Matcher matcher2 = PATTERN.matcher(text21);
      if (matcher2.find()) {
         return matcher2.group();
      } else {
         Matcher matcher3 = PATTERN2.matcher(text21);
         String text22 = null;

         while (matcher3.find()) {
            if (text22 == null || matcher3.group().length() > text22.length()) {
               text22 = matcher3.group();
            }
         }

         return text22;
      }
   }

   private static void notify(String text23, Formatting formatting) {
      MinecraftClient client4 = MinecraftClient.getInstance();
      if (client4 != null && client4.player != null) {
         client4.execute(() -> {
            if (client4.player != null) {
               ChatMessages.show(Text.literal("[Fake Elytra] " + text23).formatted(formatting), false);
            }
         });
      }
   }

   private record PriceAt(long price, long at) {
   }

   private record TermOnResult(String term, Consumer<Long> onResult) {
   }
}
