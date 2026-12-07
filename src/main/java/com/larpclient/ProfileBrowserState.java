package com.larpclient;

import com.google.gson.JsonObject;
import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

final class ProfileBrowserState {
   private final ProfileSettingsPanel profileSettingsPanel;
   String text = "";
   int y;
   int intValue;
   long longValue;
   boolean flag;
   List<JsonObject> jsonObjects = List.of();
   JsonObject jsonObject;

   ProfileBrowserState(ProfileSettingsPanel profileSettingsPanel2) {
      this.profileSettingsPanel = profileSettingsPanel2;
   }

   void clearSelection() {
      this.jsonObject = null;
   }

   void applyFilter() {
      String text2 = this.text.toLowerCase(Locale.ROOT);

      for (JsonObject json : this.jsonObjects) {
         String text3 = ProfileCodec.boundedString(json, "name", 32);
         String text5 = ProfileCodec.boundedString(json, "description", 4000);
         if ((text3 + " " + text5 + " " + ProfileCodec.boundedString(json, "author", 160)).toLowerCase(Locale.ROOT).contains(text2)) {
            this.profileSettingsPanel.addProfileButton(text3, ProfileCodec.boundedString(json, "author", 160), this.jsonObject == json, () -> {
               this.jsonObject = json;
               this.profileSettingsPanel.intValue = 0;
               this.profileSettingsPanel.build();
            });
         }
      }
   }

   void showDetails() {
      if (this.jsonObject != null) {
         String text6 = ProfileCodec.boundedString(this.jsonObject, "author", 160);
         this.profileSettingsPanel.setStatus(ProfileCodec.boundedString(this.jsonObject, "name", 32), text6.isBlank() ? "" : "By " + text6);
         String text7 = ProfileCodec.boundedString(this.jsonObject, "description", 4000);
         if (!text7.isBlank()) {
            this.profileSettingsPanel.text(text7);
         }

         ArrayList list = new ArrayList();
         String text8 = ProfileCodec.boundedString(this.jsonObject, "minecraftVersion", 160);
         String text9 = ProfileCodec.boundedString(this.jsonObject, "larpVersion", 160);
         if (!text8.isBlank()) {
            list.add("Minecraft " + text8);
         }

         if (!text9.isBlank()) {
            list.add("Larp " + text9);
         }

         if (!list.isEmpty()) {
            this.profileSettingsPanel.text(String.join(" · ", list));
         }

         this.profileSettingsPanel
            .smallButton("Preview import", () -> this.profileSettingsPanel.profileImportPreview.importCode(ProfileShareCodec.shareCode(this.jsonObject)))
            .flag7 = true;
      }
   }

   void loadMarketplace() {
      this.profileSettingsPanel.intValue = 0;
      this.jsonObject = null;
      this.flag = false;
      this.jsonObjects = List.of();
      this.profileSettingsPanel
         .request(
            "Loading marketplace...",
            this.profileSettingsPanel.platformService.platformOrigin.get("/api/configs?limit=30&offset=" + this.y, false).thenApply(arg -> {
               AuctionPageCodec.validate(arg);
               return (JsonObject)arg;
            }),
            arg2 -> {
               this.jsonObjects = AuctionPageCodec.validate(arg2).items();
               this.intValue = arg2.get("total").getAsInt();
               this.flag = true;
               this.profileSettingsPanel.text4 = "Search filters this loaded page (" + this.jsonObjects.size() + " of " + this.intValue + ").";
            }
         );
   }

   void tick() {
      if (this.longValue != 0L && System.currentTimeMillis() >= this.longValue && this.profileSettingsPanel.isBusy()) {
         this.longValue = 0L;
         this.profileSettingsPanel.refresh();
      }
   }
}
