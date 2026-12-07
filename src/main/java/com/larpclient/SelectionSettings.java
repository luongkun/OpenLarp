package com.larpclient;

import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonPrimitive;
import java.util.Collection;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;

public final class SelectionSettings {
   public static final int INT_VALUE = 32;
   public static final String TEXT = "Selection Version";
   public static final String TEXT2 = "Selection Error";
   public static final String TEXT3 = "Item Mode";
   public static final String TEXT4 = "Protect Hotbar";
   public static final String TEXT5 = "Protect Named Items";
   public static final String TEXT6 = "Protect Enchanted Items";
   public static final String TEXT7 = "Protect Filled Containers";
   public static final List<String> STRINGS = List.of("Selected items", "All except excluded", "All inventory items");

   public static String selectedKey(int i) {
      return "Selected Item " + (i + 1);
   }

   public static String excludedKey(int i2) {
      return "Excluded Item " + (i2 + 1);
   }

   public static boolean isItemId(String text2) {
      return text2 != null && text2.length() <= 128 && text2.matches("[a-z0-9_.-]+:[a-z0-9/._-]+");
   }

   public static SelectionSettings.Verdict parse(Map<String, ?> map) {
      try {
         if (!"1".equals(map.get("Selection Version"))) {
            throw new IllegalArgumentException("Unsupported item selection version");
         } else {
            String text3 = requireString(map.get("Selection Error"));
            String text4 = requireString(map.get("Item Mode"));
            if (!STRINGS.contains(text4)) {
               throw new IllegalArgumentException("Invalid item selection mode");
            } else {
               return new SelectionSettings.Verdict(
                  text4,
                  readItems(map, false),
                  readItems(map, true),
                  requireBoolean(map.get("Protect Hotbar")),
                  requireBoolean(map.get("Protect Named Items")),
                  requireBoolean(map.get("Protect Enchanted Items")),
                  requireBoolean(map.get("Protect Filled Containers")),
                  text3
               );
            }
         }
      } catch (RuntimeException e) {
         return new SelectionSettings.Verdict(
            STRINGS.getFirst(), Set.of(), Set.of(), true, true, true, true, "Invalid item selection. Open Choose items and save to repair."
         );
      }
   }

   private static Set<String> readItems(Map<String, ?> map2, boolean flag) {
      LinkedHashSet linkedHashSet = new LinkedHashSet();

      for (int i3 = 0; i3 < 32; i3++) {
         String text5 = requireString(map2.get(flag ? excludedKey(i3) : selectedKey(i3)));
         if (!text5.isEmpty() && !isItemId(text5)) {
            throw new IllegalArgumentException("Invalid item ID");
         }

         if (!text5.isEmpty()) {
            linkedHashSet.add(text5);
         }
      }

      return linkedHashSet;
   }

   private static String requireString(Object obj) {
      if (obj instanceof String text6) {
         return text6;
      } else {
         throw new IllegalArgumentException("Expected selection text");
      }
   }

   private static boolean requireBoolean(Object obj2) {
      if (obj2 instanceof Boolean booleanValue) {
         return booleanValue;
      } else {
         throw new IllegalArgumentException("Expected selection boolean");
      }
   }

   public static List<String> validateItems(Collection<String> items2) {
      LinkedHashSet linkedHashSet2 = new LinkedHashSet();

      for (String text7 : items2) {
         if (!isItemId(text7)) {
            throw new IllegalArgumentException("Use an exact namespaced item ID: " + text7);
         }

         linkedHashSet2.add(text7);
      }

      if (linkedHashSet2.size() > 32) {
         throw new IllegalArgumentException("Each item list supports up to 32 items.");
      } else {
         return List.copyOf(linkedHashSet2);
      }
   }

   public static Set<String> keys() {
      LinkedHashSet linkedHashSet3 = new LinkedHashSet<>(
         List.of(
            "Selection Version",
            "Selection Error",
            "Item Mode",
            "Protect Hotbar",
            "Protect Named Items",
            "Protect Enchanted Items",
            "Protect Filled Containers"
         )
      );

      for (int i4 = 0; i4 < 32; i4++) {
         linkedHashSet3.add(selectedKey(i4));
         linkedHashSet3.add(excludedKey(i4));
      }

      return Set.copyOf(linkedHashSet3);
   }

   public static void migrate(JsonObject json) {
      boolean flag2 = json.keySet()
         .stream()
         .noneMatch(
            arg -> keys().contains(arg) || arg.startsWith("Selected Item ") || arg.startsWith("Excluded Item ") || arg.startsWith("Selection ")
         );
      if (flag2) {
         writeDefaults(json, true, "");
      } else {
         try {
            if (json.keySet().stream().anyMatch(arg -> (arg.startsWith("Selected Item ") || arg.startsWith("Excluded Item ")) && !keys().contains(arg))
               )
             {
               throw new IllegalArgumentException("Unsupported item selection slot");
            }

            LinkedHashMap map3 = new LinkedHashMap();

            for (String text8 : keys()) {
               JsonElement json2 = json.get(text8);
               if (json2 == null || !json2.isJsonPrimitive()) {
                  throw new IllegalArgumentException("Missing selection field");
               }

               JsonPrimitive jsonPrimitive = json2.getAsJsonPrimitive();
               if (List.of("Protect Hotbar", "Protect Named Items", "Protect Enchanted Items", "Protect Filled Containers").contains(text8)) {
                  if (!jsonPrimitive.isBoolean()) {
                     throw new IllegalArgumentException("Invalid protection");
                  }

                  map3.put(text8, jsonPrimitive.getAsBoolean());
               } else {
                  if (!jsonPrimitive.isString()) {
                     throw new IllegalArgumentException("Invalid item ID field");
                  }

                  map3.put(text8, jsonPrimitive.getAsString());
               }
            }

            SelectionSettings.Verdict verdict = parse(map3);
            if (!verdict.error.isEmpty()) {
               throw new IllegalArgumentException(verdict.error);
            }
         } catch (RuntimeException e2) {
            writeDefaults(json, false, "Invalid item selection. Open Choose items and save to repair.");
         }
      }
   }

   private static void writeDefaults(JsonObject json3, boolean flag3, String text9) {
      json3.addProperty("Selection Version", "1");
      json3.addProperty("Selection Error", text9);
      json3.addProperty("Item Mode", flag3 ? STRINGS.get(2) : STRINGS.getFirst());

      for (String text10 : List.of("Protect Hotbar", "Protect Named Items", "Protect Enchanted Items", "Protect Filled Containers")) {
         json3.addProperty(text10, !flag3);
      }

      for (int i5 = 0; i5 < 32; i5++) {
         json3.addProperty(selectedKey(i5), "");
         json3.addProperty(excludedKey(i5), "");
      }
   }

   private SelectionSettings() {
   }

   public record Snapshot(String id, int count, int inventorySlot, boolean named, boolean enchanted, boolean filled) {
   }

   public record Verdict(
      String mode, Set<String> selected, Set<String> excluded, boolean hotbar, boolean named, boolean enchanted, boolean filled, String error
   ) {
      public Verdict(String mode, Set<String> selected, Set<String> excluded, boolean hotbar, boolean named, boolean enchanted, boolean filled, String error) {
         selected = Set.copyOf(selected);
         excluded = Set.copyOf(excluded);
         this.mode = mode;
         this.selected = selected;
         this.excluded = excluded;
         this.hotbar = hotbar;
         this.named = named;
         this.enchanted = enchanted;
         this.filled = filled;
         this.error = error;
      }

      public String rejection(SelectionSettings.Snapshot snapshot) {
         if (!this.error.isEmpty()) {
            return this.error;
         } else if (snapshot.count <= 0 || snapshot.id.equals("minecraft:air")) {
            return "Empty stack";
         } else if (this.excluded.contains(snapshot.id)) {
            return "Excluded item";
         } else if (this.mode.equals(SelectionSettings.STRINGS.getFirst()) && !this.selected.contains(snapshot.id)) {
            return "Item is not selected";
         } else if (this.hotbar && snapshot.inventorySlot >= 0 && snapshot.inventorySlot < 9) {
            return "Protected hotbar";
         } else if (this.named && snapshot.named) {
            return "Protected custom name";
         } else if (this.enchanted && snapshot.enchanted) {
            return "Protected enchantments";
         } else {
            return this.filled && snapshot.filled ? "Protected container contents" : "";
         }
      }

      public boolean eligible(SelectionSettings.Snapshot snapshot2) {
         return this.rejection(snapshot2).isEmpty();
      }

      public boolean needsSelection() {
         return this.error.isEmpty() && this.mode.equals(SelectionSettings.STRINGS.getFirst()) && this.selected.isEmpty();
      }
   }
}
