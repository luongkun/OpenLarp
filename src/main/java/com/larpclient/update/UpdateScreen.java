package com.larpclient.update;

import com.larp.updater.UpdateManifest;
import com.larpclient.ClientPreferences;
import com.larpclient.GuiDrawing;
import com.larpclient.LarpClient;
import com.larpclient.RoundedShapePipeline;
import com.larpclient.TextDrawing;
import java.time.Instant;
import java.util.List;
import java.util.Locale;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.util.InputUtil;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

public final class UpdateScreen extends Screen {
   private final Screen parent;
   private UpdateLayout.Dialog layout;
   private ButtonWidget primary;
   private ButtonWidget secondary;
   private ButtonWidget skip;
   private ButtonWidget automatic;
   private int scroll;
   private List<OrderedText> lines = List.of();
   private String renderedNotes = "";
   private final UpdateConsentKeys consentKeys = new UpdateConsentKeys();

   public UpdateScreen(Screen screen2) {
      super(Text.literal("Client updates"));
      this.parent = screen2;
   }

   @Override
   protected void init() {
      this.consentKeys.begin(arg -> InputUtil.isKeyPressed(this.client.getWindow(), arg));
      this.layout = UpdateLayout.dialog(this.width, this.height);
      int i = this.layout.x() + 12;
      int i2 = this.layout.width() - 24;
      int i3 = this.layout.actionsY();
      byte b = 6;
      int i4 = Math.max(1, (i2 - b) / 2);
      this.primary = this.button("Check for updates", i, i3, i4, 22, this::primary);
      this.secondary = this.button("Official downloads", i + i4 + b, i3, Math.max(1, i2 - i4 - b), 22, this::secondary);
      this.skip = this.button("Skip this release", i, i3 + 24, i4, 22, () -> {
         if (UpdateRuntime.skip()) {
            this.close();
         }
      });
      this.button("Later", i + i4 + b, i3 + 24, Math.max(1, i2 - i4 - b), 22, this::close);
      this.automatic = this.button("Automatic checks", i, i3 + 48, Math.max(1, i2), 20, () -> {
         ClientPreferences clientPreferences = LarpClient.getInstance().getProfileManager().getX();
         UpdateRuntime.automatic(!clientPreferences.flag2);
      });
      this.sync();
   }

   private ButtonWidget button(String text2, int i5, int i6, int i7, int i8, Runnable task) {
      return this.addDrawableChild(
         new ButtonWidget(i5, i6, i7, i8, Text.literal(text2), arg3 -> task.run(), arg2 -> arg2.get()) {
            @Override
            public void onClick(Click text2, boolean flag) {
               if (!flag) {
                  super.onClick(text2, false);
               }
            }

            @Override
            protected void drawIcon(DrawContext text2, int i11, int i9, float f) {
               boolean flag3 = this.isSelected();
               int i10 = this.active ? (flag3 ? -13224394 : -14474461) : -15132391;
               RoundedShapePipeline.fillRounded(text2, this.getX(), this.getY(), this.getWidth(), this.getHeight(), 3.0F, i10);
               if (this.isFocused()) {
                  GuiDrawing.drawButton(text2, this.getX(), this.getY(), this.getWidth(), this.getHeight(), 3);
               }

               TextDrawing.drawCentered(
                  text2,
                  TextDrawing.truncate(this.getMessage().getString(), this.getWidth() - 12),
                  this.getX() + this.getWidth() / 2,
                  this.getY() + (this.getHeight() - 9) / 2,
                  this.active ? -1842205 : -8947849
               );
            }
         }
      );
   }

   private void primary() {
      UpdateService updateService = UpdateRuntime.service();
      if (updateService == null) {
         UpdateRuntime.officialDownloads();
      } else {
         switch (updateService.snapshot().state()) {
            case AVAILABLE:
               if (updateService.snapshot().installable()) {
                  updateService.download();
               } else {
                  UpdateRuntime.officialDownloads();
               }
               break;
            case READY:
               updateService.queue();
               break;
            case DOWNLOADING:
            case QUEUED:
               updateService.cancel();
               break;
            default:
               updateService.check();
         }
      }
   }

   private void secondary() {
      UpdateService updateService2 = UpdateRuntime.service();
      if (updateService2 != null && updateService2.snapshot().state() == UpdateService.State.AVAILABLE) {
         updateService2.check();
      } else if (updateService2 != null && (updateService2.snapshot().state() == UpdateService.State.READY || updateService2.snapshot().state() == UpdateService.State.ERROR)) {
         updateService2.cancel();
      } else {
         UpdateRuntime.officialDownloads();
      }
   }

   private void sync() {
      UpdateService updateService3 = UpdateRuntime.service();
      UpdateService.Snapshot snapshot2 = updateService3 == null ? null : updateService3.snapshot();
      if (snapshot2 == null) {
         this.primary.setMessage(Text.literal("Official downloads"));
         this.primary.active = true;
      } else {
         String text3 = switch (snapshot2.state()) {
            case AVAILABLE -> snapshot2.installable() ? "Update" : "Official download";
            case READY -> "Update";
            case DOWNLOADING -> "Cancel download";
            case QUEUED -> "Cancel update";
            case STARTING -> "Preparing updates";
            case CHECKING -> "Checking updates";
            case CANCELLING -> "Cancelling update";
            default -> "Check for updates";
         };
         this.primary.setMessage(Text.literal(text3));
         this.primary.active = !snapshot2.busy() || snapshot2.state() == UpdateService.State.DOWNLOADING;
      }

      this.secondary
         .setMessage(
            Text.literal(
               snapshot2 != null && snapshot2.state() == UpdateService.State.AVAILABLE
                  ? "Check again"
                  : (
                     snapshot2 != null && snapshot2.state() == UpdateService.State.READY
                        ? "Cancel download"
                        : (snapshot2 != null && snapshot2.state() == UpdateService.State.ERROR ? "Clear staged update" : "Official downloads")
                  )
            )
         );
      this.secondary.active = snapshot2 == null || snapshot2.state() != UpdateService.State.CANCELLING;
      this.skip.visible = snapshot2 != null && snapshot2.state() == UpdateService.State.AVAILABLE;
      this.skip.active = this.skip.visible;
      boolean flag4 = LarpClient.getInstance().getProfileManager().getX().flag2;
      this.automatic.setMessage(Text.literal("Automatic checks: " + (flag4 ? "On" : "Off")));
   }

   @Override
   public void tick() {
      this.consentKeys.reconcile(arg4 -> InputUtil.isKeyPressed(this.client.getWindow(), arg4));
      this.sync();
   }

   @Override
   public void render(DrawContext context, int i12, int i13, float f2) {
      this.sync();
      int i14 = this.layout.x();
      int i15 = this.layout.y();
      int i16 = this.layout.width();
      RoundedShapePipeline.fillRounded(context, i14, i15, i16, this.layout.height(), 7.0F, -182904551);
      TextDrawing.draw(context, "Client updates", i14 + 14, i15 + 13, -1447447, TextDrawing.Font.SEMIBOLD);
      UpdateService updateService4 = UpdateRuntime.service();
      UpdateService.Snapshot snapshot3 = updateService4 == null ? null : updateService4.snapshot();
      String text4 = updateService4 == null
         ? "Larp Client"
         : updateService4.identity().edition() + " / Minecraft " + updateService4.identity().minecraft() + " / " + updateService4.identity().channel();
      TextDrawing.drawText(context, TextDrawing.truncate(text4, i16 - 28), i14 + 14, i15 + 29, -5592406);
      String text5 = updateService4 == null ? "" : "Installed " + updateService4.identity().version() + (snapshot3.release() == null ? "" : "  |  Release " + snapshot3.release().version());
      TextDrawing.drawText(context, TextDrawing.truncate(text5, i16 - 28), i14 + 14, i15 + 45, -3487030);
      String text6 = this.notes(updateService4, snapshot3);
      if (!text6.equals(this.renderedNotes)) {
         this.renderedNotes = text6;
         this.lines = this.client.textRenderer.wrapLines(TextDrawing.styledFont(text6, TextDrawing.Font.REGULAR), Math.max(1, i16 - 36));
         this.scroll = 0;
      }

      int i17 = Math.max(0, this.lines.size() * 11 - this.layout.textHeight());
      this.scroll = Math.clamp((long)this.scroll, 0, i17);
      context.enableScissor(i14 + 12, this.layout.textTop(), i14 + i16 - 12, this.layout.textBottom());

      try {
         for (int i18 = Math.max(0, this.scroll / 11);
            i18 < this.lines.size() && this.layout.textTop() + i18 * 11 - this.scroll < this.layout.textBottom();
            i18++
         ) {
            context.drawText(this.client.textRenderer, this.lines.get(i18), i14 + 16, this.layout.textTop() + i18 * 11 - this.scroll, -4473925, false);
         }
      } finally {
         context.disableScissor();
      }

      if (i17 > 0) {
         int i21 = this.layout.textHeight();
         int i19 = Math.max(12, i21 * i21 / (this.lines.size() * 11));
         int i20 = this.layout.textTop() + (i21 - i19) * this.scroll / i17;
         context.fill(i14 + i16 - 10, i20, i14 + i16 - 8, i20 + i19, -8947849);
      }

      if (snapshot3 != null && snapshot3.state() == UpdateService.State.DOWNLOADING && snapshot3.release() != null) {
         int i22 = (int)((i16 - 28) * Math.min(1.0, (double)snapshot3.downloaded() / snapshot3.release().size()));
         context.fill(i14 + 14, this.layout.actionsY() - 8, i14 + i16 - 14, this.layout.actionsY() - 5, -13092808);
         context.fill(i14 + 14, this.layout.actionsY() - 8, i14 + 14 + i22, this.layout.actionsY() - 5, -3552823);
      }

      super.render(context, i12, i13, f2);
   }

   private String notes(UpdateService updateService5, UpdateService.Snapshot snapshot4) {
      if (updateService5 == null) {
         return UpdateRuntime.unavailable();
      } else {
         StringBuilder builder = new StringBuilder(snapshot4.message());
         if (!snapshot4.installedNotice().isEmpty()) {
            builder.append("\n\nSuccessfully loaded this installed build: ").append(updateService5.identity().version()).append('.');
         }

         if (snapshot4.release() != null) {
            UpdateManifest.Release release2 = snapshot4.release();
            builder.append("\n\n").append(release2.title()).append("\n").append(release2.summary());

            for (String text7 : release2.notes()) {
               builder.append("\n\n• ").append(text7);
            }

            builder.append("\n\n")
               .append(String.format(Locale.ROOT, "%.1f MiB", release2.size() / 1048576.0))
               .append(" / Java ")
               .append(release2.minimumJava())
               .append("+ / Fabric ")
               .append(release2.minimumLoader())
               .append("+");
         }

         if (!snapshot4.installable()) {
            builder.append(
               "\n\nThis client can update itself on Windows and Linux when its JAR is directly in the instance's mods folder. Otherwise, use the official download page and replace the mod after Minecraft closes."
            );
         } else {
            builder.append("\n\nUpdate downloads and verifies this exact signed release. It installs when you close Minecraft, and the approval lasts 24 hours.");
         }

         if (snapshot4.checkedAt() > 0L) {
            builder.append("\n\nLast successful check: ").append(Instant.ofEpochSecond(snapshot4.checkedAt())).append('.');
         }

         if (snapshot4.cached()) {
            builder.append("\n\nCached release details. An expired manifest cannot authorize installation.");
         }

         return builder.toString();
      }
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3, double d4) {
      if (d >= this.layout.x() + 12 && d < this.layout.x() + this.layout.width() - 12 && d2 >= this.layout.textTop() && d2 < this.layout.textBottom()
         )
       {
         this.scroll = Math.clamp((long)(this.scroll - (int)(d4 * 22.0)), 0, Math.max(0, this.lines.size() * 11 - this.layout.textHeight()));
         return true;
      } else {
         return super.mouseScrolled(d, d2, d3, d4);
      }
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      int i23 = keyInput.key();
      if (i23 == 256) {
         this.close();
         return true;
      } else if (i23 != 267 && i23 != 266) {
         return !this.consentKeys.press(i23) ? true : super.keyPressed(keyInput);
      } else {
         this.scroll = Math.clamp(
            (long)(this.scroll + (i23 == 267 ? 1 : -1) * this.layout.textHeight()), 0, Math.max(0, this.lines.size() * 11 - this.layout.textHeight())
         );
         return true;
      }
   }

   @Override
   public boolean keyReleased(KeyInput keyInput2) {
      this.consentKeys.release(keyInput2.key());
      return super.keyReleased(keyInput2);
   }

   @Override
   public void close() {
      UpdateRuntime.later();
      this.client.setScreen(this.parent);
   }

   @Override
   public boolean shouldPause() {
      return false;
   }
}
