package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import java.util.LinkedHashMap;
import java.util.Map;
import java.util.Map.Entry;

public final class PanelLayoutCodec {
   public static final int INT_VALUE = -12564250;
   static final int INT_VALUE2 = 16384;
   static final int INT_VALUE3 = 32;
   public boolean flag;
   public int intValue = -12564250;
   private final Map<String, PanelLayoutCodec.Snapshot> snapshotByString = new LinkedHashMap<>();

   public PanelLayoutCodec.Snapshot panel(String text) {
      return this.snapshotByString.get(text);
   }

   public void setPanel(String text2, PanelLayoutCodec.Snapshot snapshot) {
      if (text2 != null && text2.matches("[A-Z][A-Z0-9_]{0,31}")) {
         if (Math.abs(snapshot.x()) <= 16384 && Math.abs(snapshot.y()) <= 16384) {
            if (this.snapshotByString.size() < 32 || this.snapshotByString.containsKey(text2)) {
               this.snapshotByString.put(text2, snapshot);
            }
         } else {
            throw new IllegalArgumentException("Panel position out of range");
         }
      } else {
         throw new IllegalArgumentException("Invalid panel identifier");
      }
   }

   public void clear() {
      this.snapshotByString.clear();
   }

   public int size() {
      return this.snapshotByString.size();
   }

   public JsonObject getJsonObject() {
      JsonObject json = new JsonObject();
      json.addProperty("enabled", this.flag);
      json.addProperty("color", this.intValue);
      JsonObject json2 = new JsonObject();
      this.snapshotByString.forEach((arg, arg2) -> {
         JsonObject json3 = new JsonObject();
         json3.addProperty("x", arg2.x());
         json3.addProperty("y", arg2.y());
         json3.addProperty("open", arg2.open());
         json2.add(arg, json3);
      });
      json.add("panels", json2);
      return json;
   }

   public static PanelLayoutCodec fromJson(JsonObject json4) {
      PanelLayoutCodec panelLayoutCodec = new PanelLayoutCodec();

      try {
         if (json4.has("enabled")) {
            panelLayoutCodec.flag = ProfileCodec.requireBoolean(json4.get("enabled"));
         }
      } catch (RuntimeException e2) {
      }

      try {
         JsonElement json5 = json4.get("color");
         if (json5 != null && json5.isJsonPrimitive() && json5.getAsJsonPrimitive().isNumber()) {
            long l = json5.getAsLong();
            if (l >= -2147483648L && l <= 4294967295L) {
               panelLayoutCodec.intValue = (int)l;
            }
         }
      } catch (RuntimeException e) {
      }

      try {
         JsonObject json7 = json4.getAsJsonObject("panels");
         if (json7 != null && json7.size() <= 32) {
            for (Entry entry : json7.entrySet()) {
               try {
                  JsonObject json6 = ((JsonElement)entry.getValue()).getAsJsonObject();
                  if (json6.get("x").getAsJsonPrimitive().isNumber() && json6.get("y").getAsJsonPrimitive().isNumber()) {
                     double d = json6.get("x").getAsDouble();
                     double d2 = json6.get("y").getAsDouble();
                     if (d == Math.rint(d) && d2 == Math.rint(d2)) {
                        int i = json6.has("open") && !ProfileCodec.requireBoolean(json6.get("open")) ? 0 : 1;
                        panelLayoutCodec.setPanel((String)entry.getKey(), new PanelLayoutCodec.Snapshot((int)d, (int)d2, i != 0));
                     }
                  }
               } catch (RuntimeException e3) {
               }
            }
         }
      } catch (RuntimeException e4) {
      }

      return panelLayoutCodec;
   }

   public record Snapshot(int x, int y, boolean open) {
   }
}
