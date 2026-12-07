package com.larpclient;

import com.google.gson.JsonObject;
import com.larpclient.module.Module;
import java.io.IOException;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.concurrent.CompletableFuture;
import java.util.function.Consumer;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.input.KeyInput;

public final class ProfileSettingsPanel extends SettingsPanel {
   final PlatformService platformService = PlatformService.x;
   final ProfileManager profileManager = LarpClient.getInstance().getProfileManager();
   final ProfileImportPreview profileImportPreview = new ProfileImportPreview(this);
   private final ProfileBrowserState profileBrowserState = new ProfileBrowserState(this);
   String text4 = "";
   String text5 = "";
   String text6 = "";
   boolean flag5;
   boolean flag6;
   private boolean flag7;
   private boolean flag8;
   private String text7 = "";
   private String text8 = "";
   private Runnable runnable;
   private Runnable runnable2;
   private String text9 = "";
   private String text10 = "Confirm";
   private String text11 = "";
   private String text12 = "Cancel";
   private boolean flag9;
   private final List<ActionButton> actionButtons4 = new ArrayList<>();
   private final List<ActionButton> actionButtons5 = new ArrayList<>();
   private final Map<ActionButton, List<ActionButton>> listByActionButton = new LinkedHashMap<>();
   private TextInputWidget textInputWidget;
   private TextInputWidget textInputWidget2;
   private TextInputWidget textInputWidget3;
   private int intValue10;
   private int intValue11;
   private int y = 62;
   private final AnimatedValue animatedValue4 = new AnimatedValue(0.0);
   private final LatestOnlyTask<JsonObject> latestOnlyTask = new LatestOnlyTask<>(var1x -> this.getMinecraftClient().execute(var1x), this::isVisible);

   ProfileSettingsPanel(ClickGuiScreen clickGuiScreen2) {
      super("Configs");
      this.clickGuiScreen = clickGuiScreen2;
   }

   private boolean isVisible() {
      return this.getMinecraftClient().currentScreen == this.clickGuiScreen && this.clickGuiScreen.isShowing(this);
   }

   List<Module> modules() {
      return LarpClient.getInstance().getModuleManager().getModules();
   }

   MinecraftClient getMinecraftClient() {
      return this.clickGuiScreen.getClient();
   }

   void addWidget(GuiWidget guiWidget) {
      this.guiWidgets.add(guiWidget);
   }

   protected void text(String text13) {
      super.addText(text13);
   }

   ActionButton actionButton(String text14, Runnable task) {
      return this.addButton2(text14, () -> {
         if (!this.flag5) {
            this.runSafely(task);
         }
      });
   }

   protected ActionButton option(String text15, String text16, Runnable task2) {
      return super.addButtonWithTooltip(text15, text16, () -> {
         if (!this.flag5) {
            this.runSafely(task2);
         }
      });
   }

   ActionButton smallButton(String text17, Runnable task3) {
      return this.addSmallButton(text17, () -> {
         if (!this.flag5) {
            this.runSafely(task3);
         }
      });
   }

   void setStatus(String text18, String text19) {
      this.text2 = text18;
      this.text3 = text19;
   }

   TextInputWidget textInput(String text20, String text21, int i, Consumer<String> consumer) {
      TextInputWidget textInputWidget4 = new TextInputWidget(text20, consumer, i);
      textInputWidget4.text = text21;
      this.addWidget2(textInputWidget4);
      return textInputWidget4;
   }

   void addProfileButton(String text22, String text23, boolean flag3, Runnable task4) {
      ActionButton actionButton2 = new ActionButton(text22, () -> {
         if (!this.flag5) {
            this.text5 = "";
            this.reveal();
            this.runSafely(task4);
         }
      });
      actionButton2.flag6 = true;
      actionButton2.flag14 = true;
      actionButton2.text2 = text23;
      actionButton2.flag4 = text23.equals("Active");
      this.actionButtons4.add(actionButton2);
      this.guiWidgets.add(actionButton2);
   }

   void addRowAction(String text24, Runnable task5) {
      if (!this.actionButtons4.isEmpty()) {
         ActionButton actionButton3 = this.actionButtons4.getLast();
         ActionButton actionButton4 = new ActionButton(text24, () -> {
            if (!this.flag5) {
               this.runSafely(task5);
            }
         });
         actionButton4.flag7 = text24.equals("Load") || text24.equals("Update");
         actionButton4.flag8 = text24.equals("Delete");
         actionButton4.flag15 = true;
         this.listByActionButton.computeIfAbsent(actionButton3, arg -> new ArrayList<>()).add(actionButton4);
         this.guiWidgets.add(actionButton4);
      }
   }

   private void addButton(String text25, Runnable task6) {
      ActionButton actionButton5 = new ActionButton(text25, () -> {
         if (!this.flag5) {
            this.runSafely(task6);
         }
      });
      actionButton5.flag6 = true;
      this.actionButtons5.add(actionButton5);
      this.guiWidgets.add(actionButton5);
   }

   private void runSafely(Runnable task7) {
      try {
         task7.run();
      } catch (IllegalArgumentException e) {
         this.text4 = e.getMessage();
         ClientLog.warn("Config", "Config action rejected: {}", this.text4);
         this.build();
      } catch (RuntimeException e2) {
         this.text4 = "The operation could not be completed. Try again.";
         ClientLog.error("Config", "Config action failed", e2);
         this.build();
      }
   }

   @Override
   protected void build() {
      this.clear();
      this.actionButtons4.clear();
      this.actionButtons5.clear();
      this.listByActionButton.clear();
      this.textInputWidget2 = this.textInputWidget3 = null;
      this.flag = this.flag7 || this.flag6 || this.profileImportPreview.snapshot != null || this.runnable != null || !this.text7.isEmpty() || this.hasDialog();
      this.addToggleButton("My Configs", !this.flag8, () -> this.switchTab("My Configs"));
      this.addToggleButton("Discover", this.flag8, () -> this.switchTab("Discover"));
      this.textInputWidget = new TextInputWidget(this.flag8 ? "Search this page of configs..." : "Search configs...", arg2 -> {
         if (this.flag8) {
            this.profileBrowserState.text = arg2;
            this.profileBrowserState.longValue = System.currentTimeMillis() + 180L;
         } else {
            this.text6 = arg2;
            this.rebuildAndFocus();
         }
      }, 80);
      this.textInputWidget.text = this.flag8 ? this.profileBrowserState.text : this.text6;
      this.guiWidgets.add(this.textInputWidget);
      if (!this.flag8) {
         this.addButton("Save as new config", () -> this.setMessage("New", ""));
         this.addButton("Import config", () -> {
            this.flag6 = true;
            this.intValue = 0;
            this.build();
            if (this.textInputWidget3 != null) {
               this.setFocused(this.textInputWidget3);
            }
         });
         if (this.clickGuiLayout != null && !this.clickGuiLayout.columns()) {
            this.addButton("More", () -> {
               this.flag7 = true;
               this.intValue = 0;
               this.build();
            });
         } else {
            this.addButton("Refresh shared", () -> this.profileImportPreview.loadCloud(false));
            if (this.platformService.isAvailable()) {
               this.addButton(this.profileImportPreview.flag ? "Regular storage" : "Experimental storage", this::closePreview);
            }
         }

         if (!this.text5.isEmpty()) {
            this.addButton("Copy share code", () -> {
               this.getMinecraftClient().keyboard.setClipboard(this.text5);
               this.text4 = "Share code copied to clipboard.";
            });
         }
      } else {
         this.addButton("Refresh", this.profileBrowserState::loadMarketplace);
         this.addButton("Previous", () -> {
            if (this.profileBrowserState.y > 0) {
               this.profileBrowserState.y = Math.max(0, this.profileBrowserState.y - 30);
               this.profileBrowserState.loadMarketplace();
            }
         });
         this.addButton("Next", () -> {
            if (this.profileBrowserState.y + 30 < this.profileBrowserState.intValue) {
               this.profileBrowserState.y += 30;
               this.profileBrowserState.loadMarketplace();
            }
         });
         this.actionButtons5.get(1).flag2 = this.profileBrowserState.y > 0;
         this.actionButtons5.get(2).flag2 = this.profileBrowserState.y + 30 < this.profileBrowserState.intValue;
      }

      if (this.flag8) {
         this.profileBrowserState.applyFilter();
      } else {
         this.profileImportPreview.listLocal();
      }

      if (this.flag7) {
         this.setStatus("Shared configs", "");
         this.option("Refresh shared", "Add your uploaded configs to this list", () -> {
            this.flag7 = false;
            this.profileImportPreview.loadCloud(false);
         });
         if (this.platformService.isAvailable()) {
            this.option(
               this.profileImportPreview.flag ? "Regular storage" : "Experimental storage",
               this.profileImportPreview.flag ? "Show your regular shared configs" : "Show configs in experimental storage",
               () -> {
                  this.flag7 = false;
                  this.closePreview();
               }
            );
         }
      } else if (this.runnable != null) {
         int i2 = this.text9.indexOf(10);
         this.setStatus(i2 < 0 ? this.text9 : this.text9.substring(0, i2), "");
         if (i2 >= 0) {
            this.text(this.text9.substring(i2 + 1));
         }

         this.smallButton(this.text12, () -> {
            this.runnable = this.runnable2 = null;
            this.build();
         });
         if (this.runnable2 != null) {
            this.smallButton(this.text11, () -> this.runConfirmed(this.runnable2));
         }

         ActionButton actionButton6 = this.smallButton(this.text10, () -> this.runConfirmed(this.runnable));
         actionButton6.flag7 = true;
         actionButton6.flag8 = this.flag9;
      } else if (this.profileImportPreview.snapshot != null) {
         this.profileImportPreview.showPreview();
      } else if (this.flag6) {
         this.setStatus("Import config", "Paste a share code. Nothing loads until you confirm.");
         this.textInputWidget3 = this.profileImportPreview.getTextInputWidget();
         this.smallButton("Cancel", () -> {
            this.flag6 = false;
            this.build();
         });
         this.smallButton("Fetch preview", () -> this.profileImportPreview.importCode(ProfileShareCodec.normalizeShareCode(this.profileImportPreview.text3))).flag7 = true;
      } else if (!this.text7.isEmpty()) {
         String text26 = this.text7;
         switch (text26) {
            case "New":
               this.setStatus("Save as new config", "Saves your current settings. Nothing is loaded.");
               break;
            case "Duplicate":
               this.setStatus("Duplicate “" + this.profileImportPreview.text + "”", "Name the copy.");
               break;
            default:
               this.setStatus(this.text7 + " “" + this.profileImportPreview.text + "”", "");
         }

         this.textInputWidget2 = this.textInput("Config name", this.text8, 32, arg2 -> this.text8 = arg2);
         this.smallButton("Cancel", () -> {
            this.text7 = "";
            this.build();
         });
         this.smallButton(this.text7.equals("Rename") ? "Rename" : "Save", this::commitRename).flag7 = true;
      } else if (this.flag8) {
         this.profileBrowserState.showDetails();
      } else {
         this.profileImportPreview.refreshLocal();
      }

      this.text = this.flag8 ? "Discover" : "My Configs";

      for (GuiWidget guiWidget2 : this.guiWidgets) {
         if (!(guiWidget2 instanceof SectionHeaderWidget)) {
            guiWidget2.flag2 = guiWidget2.flag2 & !this.flag5;
         }
      }

      if (this.clickGuiLayout != null) {
         this.layout();
      }
   }

   private void closePreview() {
      this.profileImportPreview.flag = !this.profileImportPreview.flag;
      this.profileImportPreview.clearPreview();
      this.profileImportPreview.jsonObjects = List.of();
      this.profileImportPreview.loadCloud(false);
   }

   void refresh() {
      this.rebuildAndFocus();
   }

   private void rebuildAndFocus() {
      int i3 = this.textInputWidget != null && this.textInputWidget.y ? 1 : 0;
      this.intValue10 = 0;
      this.build();
      if (i3 != 0) {
         this.setFocused(this.textInputWidget);
      }
   }

   void setMessage(String text27, String text28) {
      this.text7 = text27;
      this.text8 = text28;
      this.intValue = 0;
      this.build();
      if (this.textInputWidget2 != null) {
         this.setFocused(this.textInputWidget2);
      }
   }

   private void commitRename() {
      this.clickGuiScreen.refreshTitle();
      String text29 = ProfileCodec.validateName(this.text8);

      try {
         if (this.text7.equals("Rename")) {
            this.profileManager.rename(this.profileImportPreview.text, text29);
         } else if (this.text7.equals("Duplicate")) {
            this.profileManager.importJson(this.profileImportPreview.text, text29);
         } else {
            this.profileManager.saveAs(text29, false);
         }

         this.profileImportPreview.text = text29;
         this.text7 = "";
         this.text4 = "Saved " + text29;
         this.build();
      } catch (IOException e3) {
         this.text4 = e3.getMessage();
         ClientLog.warn("Config", "Config {} failed: {}", this.text7, e3.toString());
         this.build();
      }
   }

   void switchTab(String text30) {
      if (!this.flag5) {
         this.reveal();
         this.flag8 = text30.equals("Discover");
         this.profileImportPreview.snapshot = null;
         this.flag6 = false;
         this.flag7 = false;
         this.text7 = "";
         this.runnable = null;
         this.profileBrowserState.clearSelection();
         this.intValue = this.intValue10 = 0;
         this.text5 = "";
         this.text4 = "";
         ClientLog.info("GUI", "Configs switched to {}", this.flag8 ? "Discover" : "My Configs");
         if (this.flag8 && !this.profileBrowserState.flag) {
            this.profileBrowserState.loadMarketplace();
         } else {
            this.build();
         }
      }
   }

   boolean isBusy() {
      return this.flag8 && !this.flag;
   }

   void prompt(String text31, String text32, Runnable task8) {
      this.openDialog(text31, text32, task8, "", null);
   }

   void confirm(String text33, String text34, Runnable task9) {
      this.openDialog(text33, text34, task9, "", null);
      this.flag9 = true;
      this.build();
   }

   void openDialog(String text35, String text36, Runnable task10, String text37, Runnable task11) {
      this.text9 = text35;
      this.text10 = text36;
      this.runnable = task10;
      this.flag9 = false;
      this.text12 = "Cancel";
      this.text11 = text37;
      this.runnable2 = task11;
      this.intValue = 0;
      this.build();
   }

   void promptWithValue(String text38, String text39, Runnable task12, String text40) {
      this.openDialog(text38, text39, task12, "", null);
      this.text12 = text40;
      this.build();
   }

   private void runConfirmed(Runnable task13) {
      this.runnable = this.runnable2 = null;
      this.flag6 = false;
      task13.run();
   }

   void request(String text41, CompletableFuture<JsonObject> future, Consumer<JsonObject> consumer2) {
      if (this.flag5) {
         future.cancel(true);
      } else {
         this.flag5 = true;
         this.text4 = text41;
         this.build();
         NotificationCategory.recordValue("API", NotificationCategory.Event.REQUEST_STARTED);
         this.latestOnlyTask.submit(future, (arg4, arg3) -> {
            this.flag5 = false;
            if (arg3 != null) {
               NotificationCategory.recordValue("API", NotificationCategory.Event.REQUEST_FAILED);
               this.text4 = this.platformService.describeError(arg3);
               ClientLog.warn("API", "Config request failed: {}", this.text4);
               AuthException authException = PlatformService.toAuthException(arg3);
               if (authException.getCode().equals("REVISION_CONFLICT") && !text41.equals("Loading cloud items...")) {
                  this.profileImportPreview.loadCloud(true);
                  return;
               }

               if (authException.getStatus() == 403 && this.profileImportPreview.flag) {
                  this.profileImportPreview.clear();
               }

               if (authException.getStatus() == 401 || authException.getStatus() == 503 || authException.getCode().equals("NETWORK")) {
                  this.platformService.fetchStatus();
               }
            } else {
               try {
                  consumer2.accept(arg4);
                  NotificationCategory.recordValue("API", NotificationCategory.Event.REQUEST_SUCCEEDED);
               } catch (RuntimeException e4) {
                  this.text4 = "Invalid server response. Nothing was loaded locally.";
                  ClientLog.warn("API", "Invalid config response: {}", e4.toString());
               }
            }

            this.build();
         });
      }
   }

   protected boolean showTitle() {
      return false;
   }

   protected boolean contentShown() {
      return this.flag;
   }

   @Override
   protected int bodyTop() {
      return this.clickGuiLayout.bodyTop() + this.y;
   }

   private int right() {
      return this.clickGuiLayout.right();
   }

   private boolean hasDialog() {
      return this.flag8 ? this.profileBrowserState.jsonObject != null : this.profileImportPreview.jsonObject != null || this.profileImportPreview.text != null;
   }

   @Override
   protected void layout() {
      int i4 = this.clickGuiLayout.contentX();
      int i5 = this.clickGuiLayout.right() - i4;
      int i6 = Math.min(68, Math.max(1, i5 - 60));
      int i7 = Math.min(180, Math.max(1, i5 - i6));
      this.textInputWidget.bounds(i4 + i6, this.clickGuiLayout.bodyTop(), i7);
      this.textInputWidget.intValue3 = 20;
      FlowLayout.Rows rows = FlowLayout.layout(
         i5, this.actionButtons5.stream().map(arg5 -> TextDrawing.widthOfRole(arg5.text, TextDrawing.Role.HELP) + 12).toList()
      );
      this.y = 27 + rows.height() + 8;

      for (int i8 = 0; i8 < this.actionButtons5.size(); i8++) {
         ActionButton actionButton7 = this.actionButtons5.get(i8);
         FlowLayout.Cell cell = rows.cells().get(i8);
         actionButton7.flag15 = true;
         actionButton7.bounds(i4 + cell.x(), this.clickGuiLayout.bodyTop() + 27 + cell.y(), cell.width());
         actionButton7.intValue3 = 24;
      }

      super.layout();
      ProfileGridLayout profileGridLayout = ProfileGridLayout.calculate(i5, this.actionButtons4.size());
      int i10 = Math.max(1, this.clickGuiLayout.bottom() - this.bodyTop());
      this.intValue11 = profileGridLayout.height();
      this.intValue10 = Math.clamp((long)this.intValue10, 0, Math.max(0, this.intValue11 - i10));
      int i11 = (int)Math.round(this.animatedValue4.value(this.intValue10, 150));

      for (int i9 = 0; i9 < this.actionButtons4.size(); i9++) {
         ActionButton actionButton8 = this.actionButtons4.get(i9);
         actionButton8.bounds(i4 + profileGridLayout.columnX(i9), this.bodyTop() + profileGridLayout.rowY(i9) - i11, profileGridLayout.cardWidth());
         actionButton8.intValue3 = 48;
         List list2 = this.listByActionButton.getOrDefault(actionButton8, List.of());
         layoutRow(actionButton8, list2);
      }
   }

   static void layoutRow(ActionButton actionButton9, List<ActionButton> list3) {
      int i12 = list3.stream().mapToInt(arg6 -> arg6.flag8 ? 36 : 46).sum();
      int i13 = Math.max(0, list3.size() - 1) * 4;
      int i14 = actionButton9.intValue2 - ActionButton.preferredWidth(actionButton9.intValue2) - 6 - i13;
      double d = Math.min(1.0, (double)Math.max(1, i14) / Math.max(1, i12));
      int i15 = list3.stream().mapToInt(arg7 -> Math.max(1, (int)((arg7.flag8 ? 36 : 46) * d))).sum() + i13;
      int i16 = actionButton9.intValue + actionButton9.intValue2 - 6 - i15;

      for (ActionButton actionButton10 : list3) {
         int i17 = Math.max(1, (int)((actionButton10.flag8 ? 36 : 46) * d));
         actionButton10.bounds(i16, actionButton9.x + 31, i17);
         actionButton10.intValue3 = 14;
         actionButton10.flag = actionButton9.flag;
         i16 += i17 + 4;
      }
   }

   @Override
   protected void renderExtra(DrawContext context, int i18, int i19) {
      TextDrawing.drawRole(
         context,
         TextDrawing.ellipsizeRole("Configs", Math.max(1, this.textInputWidget.intValue - this.clickGuiLayout.contentX() - 6), TextDrawing.Role.TITLE),
         this.clickGuiLayout.contentX(),
         this.clickGuiLayout.bodyTop() + 3,
         GuiTheme.intValue6,
         TextDrawing.Role.TITLE
      );
      this.textInputWidget.render(context, i18, i19);

      for (ActionButton actionButton11 : this.actionButtons5) {
         actionButton11.render(context, i18, i19);
      }

      context.enableScissor(this.clickGuiLayout.contentX(), this.bodyTop(), this.right(), this.clickGuiLayout.bottom());

      try {
         int i20 = i19 >= this.bodyTop() && i19 < this.clickGuiLayout.bottom() ? i18 : -1;

         for (ActionButton actionButton12 : this.actionButtons4) {
            if (actionButton12.x + actionButton12.intValue3 > this.bodyTop() && actionButton12.x < this.clickGuiLayout.bottom()) {
               actionButton12.render(context, i20, i19);

               for (ActionButton actionButton13 : this.listByActionButton.getOrDefault(actionButton12, List.of())) {
                  actionButton13.render(context, i20, i19);
               }
            }
         }
      } finally {
         context.disableScissor();
      }

      GuiDrawing.drawAccentBar(
         context,
         this.right() - 3,
         this.bodyTop(),
         Math.max(1, this.clickGuiLayout.bottom() - this.bodyTop()),
         this.intValue11,
         (int)Math.round(this.animatedValue4.current())
      );
      if (this.actionButtons4.isEmpty()) {
         TextDrawing.drawRegular(
            context, this.flag5 ? "Loading..." : "No configs found", this.clickGuiLayout.contentX() + 8, this.bodyTop() + 8, GuiTheme.intValue7
         );
      }
   }

   @Override
   protected boolean accepts(GuiWidget guiWidget3, double d2, double d3) {
      if (this.actionButtons4.contains(guiWidget3) && this.listByActionButton.getOrDefault(guiWidget3, List.of()).stream().anyMatch(arg9 -> arg9.contains(d2, d3))) {
         return false;
      } else {
         return !this.actionButtons4.contains(guiWidget3) && !this.listByActionButton.values().stream().anyMatch(arg8 -> arg8.contains(guiWidget3))
            ? super.accepts(guiWidget3, d2, d3)
            : !this.flag && guiWidget3.contains(d2, d3) && d3 >= this.bodyTop() && d3 < this.clickGuiLayout.bottom() && d2 < this.right();
      }
   }

   @Override
   protected void focusChanged(GuiWidget guiWidget4) {
      if (!this.actionButtons4.contains(guiWidget4) && !this.listByActionButton.values().stream().anyMatch(arg10 -> arg10.contains(guiWidget4))) {
         super.focusChanged(guiWidget4);
      } else {
         if (guiWidget4.x < this.bodyTop()) {
            this.intValue10 = this.intValue10 - (this.bodyTop() - guiWidget4.x);
         } else if (guiWidget4.x + guiWidget4.intValue3 > this.clickGuiLayout.bottom()) {
            this.intValue10 = this.intValue10 + (guiWidget4.x + guiWidget4.intValue3 - this.clickGuiLayout.bottom());
         }

         this.animatedValue4.snapTo(this.intValue10);
         this.layout();
      }
   }

   @Override
   public boolean mouseScrolled(double d4, double d5, double d6, double d7) {
      if (!this.isEditing()
         && (this.clickGuiLayout.columns() || !this.hasDialog())
         && d4 >= this.clickGuiLayout.contentX()
         && d4 < this.right()
         && d5 >= this.bodyTop()
         && d5 < this.clickGuiLayout.bottom()) {
         this.intValue10 -= (int)(d7 * 27.0);
         this.layout();
         return true;
      } else {
         return super.mouseScrolled(d4, d5, d6, d7);
      }
   }

   @Override
   protected void dismissDialog() {
      if (this.flag && !this.flag5) {
         if (this.hasDialog() && !this.flag7 && this.runnable == null && this.profileImportPreview.snapshot == null && !this.flag6 && this.text7.isEmpty()) {
            this.profileImportPreview.jsonObject = null;
            this.profileImportPreview.text = null;
            this.profileBrowserState.clearSelection();
         } else if (this.flag7) {
            this.flag7 = false;
         } else if (this.runnable != null) {
            this.runnable = this.runnable2 = null;
         } else if (this.profileImportPreview.snapshot != null) {
            this.profileImportPreview.snapshot = null;
         } else {
            this.flag6 = false;
            this.text7 = "";
         }

         this.build();
      }
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      if (keyInput.key() == 256 && this.flag && !this.flag5) {
         this.dismissDialog();
         return true;
      } else {
         return super.keyPressed(keyInput);
      }
   }

   @Override
   public void tick() {
      this.profileBrowserState.tick();
   }

   @Override
   void suspend() {
      this.flag5 = false;
      this.latestOnlyTask.cancel();
      super.suspend();
   }
}
