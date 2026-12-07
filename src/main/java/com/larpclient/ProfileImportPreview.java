package com.larpclient;

import com.google.gson.JsonObject;
import java.io.IOException;
import java.util.List;
import java.util.Locale;
import java.util.Optional;
import java.util.Set;
import java.util.concurrent.CompletableFuture;

final class ProfileImportPreview {
   private final ProfileSettingsPanel profileSettingsPanel;
   String text;
   String text2 = "";
   String text3 = "";
   List<JsonObject> jsonObjects = List.of();
   JsonObject jsonObject;
   ProfileCodec.Snapshot snapshot;
   boolean flag;

   ProfileImportPreview(ProfileSettingsPanel profileSettingsPanel2) {
      this.profileSettingsPanel = profileSettingsPanel2;
      this.text = null;
   }

   void clearPreview() {
      this.jsonObject = null;
      this.snapshot = null;
   }

   void clear() {
      this.jsonObject = null;
      this.jsonObjects = List.of();
   }

   TextInputWidget getTextInputWidget() {
      return this.profileSettingsPanel.textInput("LARP-XXXXXXXXXXXXXXXX", this.text3, 32, arg -> this.text3 = arg);
   }

   void showPreview() {
      this.profileSettingsPanel.setStatus("Import preview", this.snapshot.name());
      this.profileSettingsPanel
         .text(
            "Larp "
               + this.snapshot.larpVersion()
               + " · Minecraft "
               + this.snapshot.minecraftVersion()
               + "\n"
               + this.snapshot.modules()
               + " modules, "
               + this.snapshot.enabled()
               + " enabled"
         );
      this.profileSettingsPanel.text("Supported settings load. Unavailable settings stay saved. Saving does not change your active config.");
      this.profileSettingsPanel.textInput("Local config name", this.text2, 32, arg2 -> this.text2 = arg2);
      this.profileSettingsPanel.smallButton("Cancel", () -> {
         this.snapshot = null;
         this.profileSettingsPanel.flag6 = false;
         this.profileSettingsPanel.build();
      });
      this.profileSettingsPanel.smallButton("Save locally", () -> this.saveImported(false)).flag7 = true;
   }

   void listLocal() {
      String text7 = this.profileSettingsPanel.text6.toLowerCase(Locale.ROOT);

      for (String text8 : this.profileSettingsPanel.profileManager.list()) {
         if (text8.toLowerCase(Locale.ROOT).contains(text7)) {
            this.profileSettingsPanel
               .addProfileButton(
                  text8,
                  text8.equals(this.profileSettingsPanel.profileManager.getActive()) ? "Active" : "Local",
                  this.jsonObject == null && text8.equals(this.text),
                  () -> {
                     this.jsonObject = null;
                     this.text = text8;
                     this.profileSettingsPanel.intValue = 0;
                     this.profileSettingsPanel.build();
                  }
               );
            boolean flag2 = text8.equals(this.profileSettingsPanel.profileManager.getActive());
            this.profileSettingsPanel.addRowAction(flag2 ? "Update" : "Load", () -> {
               if (flag2) {
                  this.saveOver(text8);
               } else {
                  this.load(text8);
               }
            });
            this.profileSettingsPanel.addRowAction("Share", () -> this.confirmShare(text8));
            if (!flag2) {
               this.profileSettingsPanel.addRowAction("Delete", () -> this.delete(text8));
            }
         }
      }

      for (JsonObject json : this.jsonObjects) {
         String text9 = ProfileCodec.boundedString(json, "name", 32);
         if (text9.toLowerCase(Locale.ROOT).contains(text7)) {
            this.profileSettingsPanel
               .addProfileButton(
                  text9, this.flag ? "Experimental storage" : "Shared · " + ProfileShareCodec.marketplaceState(json), this.jsonObject == json, () -> {
                     this.jsonObject = json;
                     this.profileSettingsPanel.intValue = 0;
                     this.profileSettingsPanel.build();
                  }
               );
         }
      }
   }

   void refreshLocal() {
      if (this.jsonObject != null) {
         this.showRemote();
      } else if (this.text != null) {
         String text10 = this.text;
         boolean flag3 = text10.equals(this.profileSettingsPanel.profileManager.getActive());
         Optional optional = this.jsonObjects.stream().filter(arg3 -> ProfileCodec.boundedString(arg3, "name", 32).equals(text10)).findFirst();
         String text11 = flag3 ? "Active config" : "Saved config";
         if (optional.isPresent()) {
            text11 = text11
               + (this.flag ? " · Experimental copy" : " · Shared, " + ProfileShareCodec.marketplaceState((JsonObject)optional.get()).toLowerCase(Locale.ROOT));
         }

         this.profileSettingsPanel.setStatus(text10, text11);
         if (optional.isPresent() && !this.flag && !ProfileShareCodec.sharingState((JsonObject)optional.get()).isEmpty()) {
            this.profileSettingsPanel.text(ProfileShareCodec.sharingState((JsonObject)optional.get()));
         }

         if (!this.profileSettingsPanel.text5.isEmpty()) {
            this.profileSettingsPanel.option("Copy share code", this.profileSettingsPanel.text5, () -> {
               this.profileSettingsPanel.getMinecraftClient().keyboard.setClipboard(this.profileSettingsPanel.text5);
               this.profileSettingsPanel.text4 = "Share code copied to clipboard.";
            });
         }

         this.profileSettingsPanel.option("Load", "Replace your live settings with this config", () -> this.load(text10));
         this.profileSettingsPanel.option("Save changes", "Overwrite it with your current settings", () -> this.saveOver(text10));
         if (this.profileSettingsPanel.platformService.isAvailable() && this.flag) {
            this.profileSettingsPanel
               .option(
                  "Upload experimental copy",
                  "Send the saved file to experimental storage",
                  () -> this.profileSettingsPanel
                     .prompt("Upload an experimental copy?\nSaved “" + text10 + "” goes to experimental storage.", "Upload", () -> this.share(text10, true))
               );
         }

         this.profileSettingsPanel.option("Share", "Upload it and copy a share code", () -> this.confirmShare(text10));
         this.profileSettingsPanel.option("Duplicate", "Save a copy under a new name", () -> this.profileSettingsPanel.setMessage("Duplicate", text10 + " copy"));
         this.profileSettingsPanel.option("Rename", "Change its name", () -> this.profileSettingsPanel.setMessage("Rename", text10));
         if (!flag3) {
            this.profileSettingsPanel.addSpacer();
            this.profileSettingsPanel.option("Delete", "Remove it from this computer", () -> this.delete(text10));
         }
      }
   }

   private void load(String text12) {
      this.profileSettingsPanel.prompt("Load “" + text12 + "”?\nYour live settings are replaced with this config.", "Load", () -> {
         this.profileSettingsPanel.text4 = this.profileSettingsPanel.profileManager.load(text12) ? "Loaded " + text12 : "Load failed. Existing profile retained.";
         this.profileSettingsPanel.build();
      });
   }

   private void saveOver(String text13) {
      this.profileSettingsPanel.prompt("Save changes to “" + text13 + "”?\nThe saved config is replaced with your current settings.", "Save", () -> {
         this.profileSettingsPanel.clickGuiScreen.refreshTitle();

         try {
            this.profileSettingsPanel.profileManager.saveAs(text13, true);
            this.profileSettingsPanel.text4 = "Saved " + text13;
         } catch (IOException e) {
            ClientLog.warn("Config", "Save failed: {}", e.toString());
            this.profileSettingsPanel.text4 = "Save failed: " + e.getMessage();
         }

         this.profileSettingsPanel.build();
      });
   }

   private void delete(String text14) {
      this.profileSettingsPanel.confirm("Delete “" + text14 + "”?\nThe saved file is removed from this computer. This cannot be undone.", "Delete", () -> {
         try {
            this.profileSettingsPanel.profileManager.deleteInternal(text14);
            this.text = null;
            this.profileSettingsPanel.text4 = "Deleted";
         } catch (IOException e2) {
            ClientLog.warn("Config", "Delete failed: {}", e2.toString());
            this.profileSettingsPanel.text4 = "Delete failed: " + e2.getMessage();
         }

         this.profileSettingsPanel.build();
      });
   }

   private void confirmShare(String text15) {
      this.profileSettingsPanel.text5 = "";
      this.profileSettingsPanel
         .openDialog(
            "Share “"
               + text15
               + "”\nIt gets uploaded to larpclient.com and the code is copied to your clipboard. Only people with the code can open it.\nPost to Discord and the bot also puts it in the Discord server, code included, within a minute.",
            "Share",
            () -> this.upload(text15, false, false),
            "Share and post to Discord",
            () -> this.upload(text15, false, true)
         );
   }

   private void share(String text16, boolean flag4) {
      this.upload(text16, flag4, false);
   }

   private void upload(String text17, boolean flag5, boolean flag8) {
      try {
         JsonObject json2 = ProfileCodec.export(text17, this.profileSettingsPanel.profileManager.read(text17), this.profileSettingsPanel.modules());
         if (flag8) {
            json2.addProperty("discordSharing", true);
         }

         this.profileSettingsPanel.text5 = "";
         this.profileSettingsPanel
            .request(
               "Uploading to larpclient.com...",
               flag5
                  ? this.profileSettingsPanel.platformService.call("POST", "/api/profiles", json2, null)
                  : this.profileSettingsPanel.platformService.platformOrigin.request("POST", "/api/configs", json2, true, null),
               arg4 -> {
                  ProfileShareCodec.requireId(arg4, "id");
                  ProfileShareCodec.requireId(arg4, "revision");
                  if (flag5) {
                     this.profileSettingsPanel.text4 = "Experimental profile uploaded";
                  } else {
                     this.profileSettingsPanel.text5 = ProfileShareCodec.shareCode(arg4);
                     byte b = 1;

                     try {
                        this.profileSettingsPanel.getMinecraftClient().keyboard.setClipboard(this.profileSettingsPanel.text5);
                        this.profileSettingsPanel.text4 = "Uploaded successfully. Share code copied to clipboard.";
                        ClientLog.info("Config", "Saved config uploaded; share code copied to clipboard");
                     } catch (RuntimeException e3) {
                        b = 0;
                        this.profileSettingsPanel.text4 = "Uploaded successfully. Clipboard copy failed. Use Copy share code to retry.";
                        ClientLog.warn("Config", "Upload succeeded but clipboard copy failed: {}", e3.toString());
                     }

                     if (flag8) {
                        this.profileSettingsPanel.text4 = (b != 0 ? "Code copied. " : "Clipboard copy failed, use Copy share code. ")
                           + "The bot posts it in Discord within a minute.";
                        ClientLog.info("Config", "Shared config opted in to Discord posting");
                        this.loadCloud(true);
                     }
                  }
               }
            );
      } catch (IOException e4) {
         ClientLog.warn("Config", "Config operation failed: {}", e4.toString());
         this.profileSettingsPanel.text4 = "Could not read the saved profile. Save it locally first.";
         this.profileSettingsPanel.build();
      }
   }

   void showRemote() {
      if (this.flag && !this.profileSettingsPanel.platformService.isAvailable()) {
         this.profileSettingsPanel.setStatus("Experimental storage", "");
         this.profileSettingsPanel.text("Experimental access is unavailable for this session.");
      } else if (this.jsonObject != null) {
         String text18 = ProfileCodec.boundedString(this.jsonObject, "name", 32);
         String text19 = "Updated " + ProfileCodec.boundedString(this.jsonObject, "updatedAt", 40);
         if (!this.flag) {
            this.profileSettingsPanel.setStatus(text18, ProfileShareCodec.marketplaceState(this.jsonObject) + " · " + text19);
            String text20 = ProfileShareCodec.sharingState(this.jsonObject);
            if (!text20.isEmpty()) {
               this.profileSettingsPanel.text(text20);
            }

            String text21 = ProfileCodec.boundedString(this.jsonObject, "rejectionReason", 500);
            if (!text21.isBlank()) {
               this.profileSettingsPanel.text("Review reason: " + text21);
            }

            this.profileSettingsPanel.option("Copy share code", ProfileShareCodec.shareCode(this.jsonObject), () -> {
               this.profileSettingsPanel.getMinecraftClient().keyboard.setClipboard(ProfileShareCodec.shareCode(this.jsonObject));
               this.profileSettingsPanel.text4 = "Copied";
            });
            this.profileSettingsPanel
               .option("Import / download", "Preview it before saving locally", () -> this.importCode(ProfileShareCodec.shareCode(this.jsonObject)));
            this.profileSettingsPanel
               .option(
                  "Regenerate share code",
                  "Replace the code; the old one stops working",
                  () -> this.setSharing("regenerate", "Regenerate the share code?\nThe old code stops working immediately.", "Regenerate")
               );
            String text22 = this.jsonObject.get("marketplaceState").getAsString();
            boolean flag9 = ProfileShareCodec.isDiscordShared(this.jsonObject);
            if (!flag9 && !text22.equals("removed")) {
               this.profileSettingsPanel.option("Post to Discord", "The bot posts it with its share code", this::publish);
            }

            if (flag9) {
               this.profileSettingsPanel
                  .option(
                     "Stop posting to Discord",
                     "The bot deletes its post; the code keeps working",
                     () -> this.setSharing(
                        "discord-sharing", "Take “" + text18 + "” off Discord?\nThe bot deletes its post. Your share code keeps working.", "Take off Discord"
                     )
                  );
            }

            if (Set.of("private", "rejected").contains(text22)) {
               this.profileSettingsPanel
                  .option(
                     "Submit to Discover",
                     "Send this revision for public review",
                     () -> this.setSharing("submit", "Submit to Discover?\nThis revision goes to public Marketplace review.", "Submit")
                  );
            }

            if (Set.of("submitted", "approved", "rejected").contains(text22)) {
               this.profileSettingsPanel
                  .option(
                     "Withdraw Discover submission",
                     "Take it out of the public Marketplace",
                     () -> this.setSharing(
                        "withdraw", "Withdraw this Discover submission?\nIt leaves the public Marketplace. Your share code keeps working.", "Withdraw"
                     )
                  );
            }

            this.profileSettingsPanel.addSpacer();
            this.profileSettingsPanel
               .option(
                  "Delete cloud config",
                  "Remove it and revoke its share code",
                  () -> this.setSharing("delete", "Delete “" + text18 + "” from the cloud?\nIts share code is revoked. This cannot be undone.", "Delete")
               );
         } else {
            this.profileSettingsPanel.setStatus(text18, "Experimental storage · " + text19);
            this.profileSettingsPanel
               .option(
                  "Download preview",
                  "Review the server copy before saving it",
                  () -> this.profileSettingsPanel
                     .request("Downloading...", this.profileSettingsPanel.platformService.call("GET", this.profileUrl(), null, null), this::previewImport)
               );
            this.profileSettingsPanel
               .option(
                  "Check revision",
                  "Compare with the server's latest revision",
                  () -> {
                     String text23 = ProfileShareCodec.requireId(this.jsonObject, "revision");
                     this.profileSettingsPanel
                        .request(
                           "Checking revision...",
                           this.profileSettingsPanel.platformService.call("GET", this.profileUrl() + "/revision", null, null),
                           arg5 -> {
                              if (!text23.equals(ProfileShareCodec.requireId(arg5, "revision"))) {
                                 this.profileSettingsPanel.text4 = "Server revision changed. Review the refreshed item.";
                                 this.loadCloud(true);
                              } else {
                                 this.profileSettingsPanel.text4 = "Server revision is unchanged.";
                              }
                           }
                        );
                  }
               );
            if (this.text == null) {
               this.text = this.profileSettingsPanel.profileManager.getActive();
            }

            this.profileSettingsPanel
               .option(
                  "Replace server copy",
                  "From saved “" + this.text + "” (choose it in My Configs)",
                  () -> this.profileSettingsPanel
                     .prompt(
                        "Replace the server copy?\nThe experimental copy is replaced with saved local config “" + this.text + "”.",
                        "Replace",
                        this::replaceRemote
                     )
               );
            this.profileSettingsPanel.addSpacer();
            this.profileSettingsPanel
               .option(
                  "Delete experimental profile",
                  "Remove the server copy",
                  () -> this.profileSettingsPanel
                     .confirm(
                        "Delete this experimental profile?\nThe server copy is removed. This cannot be undone.",
                        "Delete",
                        () -> this.profileSettingsPanel
                           .request(
                              "Deleting...",
                              this.profileSettingsPanel
                                 .platformService
                                 .call("DELETE", this.profileUrl(), null, ProfileShareCodec.requireId(this.jsonObject, "revision")),
                              text23 -> {
                                 requireDeleted(text23);
                                 this.loadCloud(false);
                              }
                           )
                     )
               );
         }
      }
   }

   private String profileUrl() {
      return "/api/profiles/" + ProfileShareCodec.requireId(this.jsonObject, "id");
   }

   private void replaceRemote() {
      try {
         JsonObject json3 = ProfileCodec.export(this.text, this.profileSettingsPanel.profileManager.read(this.text), this.profileSettingsPanel.modules());
         json3.addProperty("revision", ProfileShareCodec.requireId(this.jsonObject, "revision"));
         this.profileSettingsPanel
            .request("Replacing server copy...", this.profileSettingsPanel.platformService.call("PUT", this.profileUrl(), json3, null), arg6 -> {
               ProfileShareCodec.requireId(arg6, "revision");
               this.loadCloud(false);
            });
      } catch (IOException e5) {
         ClientLog.warn("Config", "Config operation failed: {}", e5.toString());
         this.profileSettingsPanel.text4 = "Could not read local profile.";
         this.profileSettingsPanel.build();
      }
   }

   private CompletableFuture<JsonObject> updateShare(JsonObject json4, String text24, Boolean booleanValue) {
      JsonObject json5 = new JsonObject();
      json5.addProperty("action", text24);
      json5.addProperty("revision", ProfileShareCodec.requireId(json4, "revision"));
      if (booleanValue != null) {
         json5.addProperty("discordSharing", booleanValue);
      }

      return this.profileSettingsPanel
         .platformService
         .platformOrigin
         .request("POST", "/api/configs/" + ProfileShareCodec.requireId(json4, "id") + "/actions", json5, true, null);
   }

   private void publish() {
      this.profileSettingsPanel
         .prompt(
            "Post “"
               + ProfileCodec.boundedString(this.jsonObject, "name", 32)
               + "” in the Discord server?\nThe bot posts it with its share code within a minute, so anyone in the server can import it.",
            "Post",
            () -> this.profileSettingsPanel.request("Turning on Discord posting...", this.updateShare(this.jsonObject, "discord-sharing", true), arg7 -> {
               ProfileShareCodec.requireId(arg7, "revision");
               this.profileSettingsPanel.text4 = "Done. The bot posts it in Discord within a minute.";
               ClientLog.info("Config", "Discord posting enabled for shared config");
               this.loadCloud(true);
            })
         );
   }

   private void setSharing(String text25, String text26, String text27) {
      Runnable task = () -> this.profileSettingsPanel
         .request("Updating cloud config...", this.updateShare(this.jsonObject, text25, text25.equals("discord-sharing") ? false : null), arg8 -> {
            if (text25.equals("delete")) {
               requireDeleted(arg8);
            } else {
               ProfileShareCodec.shareCode(arg8);
               ProfileShareCodec.marketplaceState(arg8);
               ProfileShareCodec.requireId(arg8, "revision");
            }

            if (text25.equals("regenerate")) {
               this.profileSettingsPanel.text5 = ProfileShareCodec.shareCode(arg8);
            }

            if (text25.equals("discord-sharing")) {
               this.profileSettingsPanel.text4 = "Taken off Discord. The bot removes its post within a minute.";
               ClientLog.info("Config", "Discord posting turned off for shared config");
            }

            this.loadCloud(text25.equals("discord-sharing"));
         });
      if (text25.equals("delete")) {
         this.profileSettingsPanel.confirm(text26, text27, task);
      } else {
         this.profileSettingsPanel.prompt(text26, text27, task);
      }
   }

   private static void requireDeleted(JsonObject json6) {
      if (!ProfileCodec.requireBoolean(json6.get("deleted"))) {
         throw AuthException.getAuthException();
      }
   }

   void loadCloud(boolean flag10) {
      String text28 = this.profileSettingsPanel.text4;
      String text29 = this.jsonObject == null ? "" : ProfileShareCodec.requireId(this.jsonObject, "id");
      this.profileSettingsPanel
         .request(
            "Loading cloud items...",
            this.flag
               ? this.profileSettingsPanel.platformService.getCompletableFuture()
               : this.profileSettingsPanel.platformService.platformOrigin.get("/api/configs/mine?limit=100", true),
            arg9 -> {
               this.jsonObjects = ProfileShareCodec.parseItems(arg9, this.flag);
               this.jsonObject = this.jsonObjects.stream().filter(arg10 -> ProfileShareCodec.requireId(arg10, "id").equals(text29)).findFirst().orElse(null);
               this.profileSettingsPanel.text4 = flag10 ? text28 : "Cloud items refreshed";
            }
         );
   }

   void importCode(String text30) {
      this.profileSettingsPanel
         .request("Importing...", this.profileSettingsPanel.platformService.platformOrigin.get("/api/configs/import/" + text30, false), this::previewImport);
   }

   private void previewImport(JsonObject json7) {
      try {
         this.snapshot = ProfileCodec.header(json7, this.profileSettingsPanel.modules());
         this.text2 = this.snapshot.name();
         this.profileSettingsPanel.intValue = 0;
         NotificationCategory.recordValue("Config", NotificationCategory.Event.IMPORT_VALIDATED);
         this.profileSettingsPanel.text4 = "Review before saving locally";
      } catch (IllegalArgumentException e6) {
         NotificationCategory.recordValue("Config", NotificationCategory.Event.IMPORT_REJECTED);
         ClientLog.warn("Config", "Import rejected: {}", e6.getMessage());
         this.profileSettingsPanel.text4 = e6.getMessage();
      }
   }

   void saveImported(boolean flag11) {
      ProfileCodec.validateName(this.text2);
      if (this.profileSettingsPanel.profileManager.exists(this.text2) && !flag11) {
         this.profileSettingsPanel
            .prompt("Replace local “" + this.text2 + "”?\nYour live settings stay unchanged until you load it.", "Replace", () -> this.saveImported(true));
      } else {
         try {
            this.profileSettingsPanel.profileManager.importAs(this.text2, this.snapshot.config(), flag11, this.profileSettingsPanel.modules());
            String text31 = this.text2;
            this.snapshot = null;
            this.profileSettingsPanel.flag6 = false;
            this.text = text31;
            this.profileSettingsPanel
               .promptWithValue(
                  "Saved as “" + text31 + "”\nLoad it now and replace your live settings?",
                  "Load",
                  () -> {
                     this.profileSettingsPanel.text4 = this.profileSettingsPanel.profileManager.load(text31)
                        ? "Loaded local profile"
                        : "Load failed. Config remains saved locally.";
                     this.profileSettingsPanel.build();
                  },
                  "Not now"
               );
         } catch (IOException e7) {
            ClientLog.warn("Config", "Config operation failed: {}", e7.toString());
            this.profileSettingsPanel.text4 = "Could not save locally. Choose a different profile name and retry.";
            this.profileSettingsPanel.build();
         }
      }
   }
}
