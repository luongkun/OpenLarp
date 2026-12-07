package com.larpclient;

import java.util.List;
import java.util.Objects;
import java.util.Optional;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;
import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;

public final class HudEditorController {
   private final BooleanSupplier booleanSupplier;
   private final Consumer<HudRenderer.Widget> consumer;
   private final Runnable runnable;
   private HudRenderer.Widget widget;
   private HudRenderer.Widget widget2;
   private HudLayoutMath.Drag drag;
   private HudLayoutMath.ResizeDrag resizeDrag;
   private GuiWorkspace.HudPosition hudPosition;
   private GuiWorkspace.HudScale hudScale;
   private HudLayoutMath.Rect rect;
   private int y = -1;
   private int intValue = -1;
   private long longValue;
   private boolean flag;
   private boolean flag2;
   private double doubleValue;
   private double z;
   private String text;
   private boolean flag3;
   private final HudWidgetSettings hudWidgetSettings;
   private final HudDragTracker hudDragTracker;
   private double doubleValue2;
   private double doubleValue3;
   private boolean flag4;
   private long longValue2;
   private boolean flag5;
   private Predicate<HudRenderer.Widget> predicate;
   private int intValue2;
   private int intValue3;
   private int intValue4;

   public HudEditorController() {
      this(
         () -> {
            ProfileManager profileManager = LarpClient.getInstance().getProfileManager();
            return profileManager.save(profileManager.getActive());
         },
         profileManager -> {
            MinecraftClient client2 = MinecraftClient.getInstance();
            client2.setScreen(ClickGuiScreen.openSettings(client2.currentScreen, profileManager));
         },
         () -> MinecraftClient.getInstance()
            .inGameHud
            .getChatHud()
            .addMessage(Text.literal("HUD save failed. Right-click an overlay and choose Retry save. See the client log."))
      );
      this.flag3 = true;
      this.predicate = profileManager -> LarpClient.getInstance().getProfileManager().getX().contains(profileManager.text);
   }

   public HudEditorController(BooleanSupplier condition, Consumer<HudRenderer.Widget> consumer2, Runnable task) {
      this.longValue = GuiWorkspace.longValue;
      this.text = "";
      this.hudWidgetSettings = new HudWidgetSettings(() -> this.flag = true, this::commit);
      this.hudDragTracker = new HudDragTracker();
      this.predicate = arg -> false;
      this.intValue4 = -1;
      this.booleanSupplier = condition;
      this.consumer = consumer2;
      this.runnable = task;
   }

   public void setFilter(Predicate<HudRenderer.Widget> filter2) {
      this.flag5 = true;
      this.predicate = Objects.requireNonNull(filter2);
   }

   public void setHovered(HudRenderer.Widget widget3) {
      if (this.isDragging()) {
         this.endGesture();
      }

      this.widget = widget3;
      this.rect = null;
   }

   public int getY() {
      return this.y;
   }

   public int getSnapThreshold() {
      return this.intValue;
   }

   public HudRenderer.Widget getWidget() {
      return this.widget;
   }

   public void closeSettings() {
      this.rect = null;
      this.hudWidgetSettings.close();
   }

   public boolean isDragging() {
      return this.widget2 != null;
   }

   public boolean mouseReleased(double d, double d2, int i, int i2, List<HudRenderer.ElementBounds> list) {
      if (!this.isDragging() && (this.rect == null || !this.rect.contains(d, d2, 0))) {
         if (this.flag3 && this.hudWidgetSettings.isOpen() && this.hudWidgetSettings.getX().contains(d, d2, 0)) {
            return true;
         } else {
            List<HudRenderer.ElementBounds> list2 = list.stream().filter(arg3 -> this.flag5 || !arg3.element().isChatOpen()).toList();
            return list2.stream().anyMatch(arg2 -> arg2.bounds().contains(d, d2, 0))
               ? true
               : this.flag3
                  && HudRenderer.WIDGETS
                     .stream()
                     .filter(arg3 -> !this.predicate.test(arg3))
                     .anyMatch(
                        arg4 -> HudRenderer.unionBounds(list2, arg4)
                           .map(arg5 -> HudLayoutMath.clampRect(arg5, i, i2).contains(d, d2, 0))
                           .orElse(false)
                     );
         }
      } else {
         return true;
      }
   }

   public boolean mouseClicked(double d3, double d4, int i3, int i4, int i5, List<HudRenderer.ElementBounds> list3, boolean flag6) {
      if (this.isDragging()) {
         return true;
      } else if (flag6) {
         this.rect = null;
         return false;
      } else if (this.flag3 && this.hudWidgetSettings.mouseDragged(d3, d4, i3, i4, i5)) {
         return true;
      } else if (this.rect != null && this.rect.contains(d3, d4, 0) && i3 == 0) {
         int i7 = (int)(d4 - this.rect.y()) / 20;
         this.rect = null;
         switch (i7) {
            case 0:
               this.widget.setHidden(true);
               this.flag = true;
               this.commit();
               this.widget = null;
               break;
            case 1:
               this.commit();
               this.consumer.accept(this.widget);
               break;
            case 2:
               this.widget.clearBounds();
               this.flag = true;
               this.commit();
               break;
            case 3:
               this.commit();
         }

         return true;
      } else {
         this.rect = null;
         if (i3 != 0 && i3 != 1) {
            return false;
         } else {
            List<HudRenderer.ElementBounds> list4 = list3.stream().filter(arg7 -> this.flag5 || !arg7.element().isChatOpen()).toList();
            Optional<HudLayoutMath.Rect> optional = HudRenderer.unionBounds(list4, this.widget);
            HudRenderer.Widget widget4 = this.flag3 && i3 == 0
               ? HudRenderer.WIDGETS
                  .stream()
                  .filter(arg7 -> !this.predicate.test(arg7))
                  .filter(
                     arg8 -> HudRenderer.unionBounds(list4, arg8)
                        .map(arg9 -> HudLayoutMath.clampRect(arg9, i4, i5).contains(d3, d4, 0))
                        .orElse(false)
                  )
                  .reduce((arg6, arg7) -> arg7)
                  .orElse(null)
               : null;
            if (widget4 != null) {
               this.widget = widget4;
               optional = HudRenderer.unionBounds(list4, this.widget);
            }

            if (i3 == 0
               && this.widget != null
               && !this.predicate.test(this.widget)
               && optional.isPresent()
               && HudLayoutMath.clampRect(optional.get(), i4, i5).contains(d3, d4, 0)) {
               this.select(this.widget);
               this.intValue2 = this.widget.x(i4);
               this.intValue3 = this.widget.y(i5);
               HudLayoutMath.Rect rect2 = optional.get();
               this.resizeDrag = new HudLayoutMath.ResizeDrag(rect2, d3, d4, this.widget.effectiveScale());
               this.doubleValue = (rect2.x() - this.widget.x(i4)) / this.widget.effectiveScale();
               this.z = (rect2.y() - this.widget.y(i5)) / this.widget.effectiveScale();
               return true;
            } else {
               HudRenderer.ElementBounds elementBounds = HudLayoutMath.pick(list4, arg6 -> true, HudRenderer.ElementBounds::bounds, d3, d4);
               if (elementBounds == null) {
                  this.widget = null;
                  if (this.flag3 && i3 == 1) {
                     this.hudWidgetSettings.open((int)d3, (int)d4, i4, i5);
                     return true;
                  } else {
                     return false;
                  }
               } else {
                  this.widget = elementBounds.element();
                  ClientLog.debug("HUD editor", "Selected {} in {}", this.widget.text, this.flag5 ? "workspace" : "chat");
                  if (i3 == 1) {
                     if (this.flag3) {
                        this.hudWidgetSettings.openFor(this.widget, (int)d3, (int)d4, i4, i5);
                        return true;
                     }

                     int i6 = this.text.isEmpty() ? 60 : 80;
                     this.rect = new HudLayoutMath.Rect(
                        HudLayoutMath.clampOffset((int)d3, 142, i4),
                        HudLayoutMath.clampOffset((int)d4, i6, i5),
                        Math.min(142, i4),
                        Math.min(i6, i5)
                     );
                  } else {
                     if (this.predicate.test(this.widget)) {
                        return true;
                     }

                     this.select(this.widget);
                     this.intValue2 = this.widget.x(i4);
                     this.intValue3 = this.widget.y(i5);
                     this.drag = new HudLayoutMath.Drag(d3 - this.widget.x(i4), d4 - this.widget.y(i5));
                     this.hudDragTracker.begin(this.widget.x(i4), this.widget.y(i5));
                     this.doubleValue2 = d3;
                     this.doubleValue3 = d4;
                     this.flag4 = false;
                     this.longValue2 = System.nanoTime();
                  }

                  return true;
               }
            }
         }
      }
   }

   private void select(HudRenderer.Widget widget5) {
      this.widget2 = widget5;
      this.intValue4 = -1;
      this.hudPosition = GuiWorkspace.HUD_POSITION_BY_STRING.get(widget5.text);
      this.hudScale = GuiWorkspace.HUD_SCALE_BY_STRING.get(widget5.text);
   }

   public boolean mouseDragged(double d5, double d6, int i8, int i9, int i10, boolean flag7) {
      return this.dragTo(d5, d6, i8, i9, i10, flag7, false);
   }

   public boolean dragTo(double d7, double d8, int i11, int i12, int i13, boolean flag8, boolean flag9) {
      if (this.flag3 && i11 == 0 && this.hudWidgetSettings.mouseClicked(d7, d8, i12, i13)) {
         return true;
      } else if (this.isDragging() && i11 == 0) {
         if (this.resizeDrag != null) {
            this.widget2.setScale(this.flag3 ? HudDragTracker.resizeScale(this.resizeDrag, d7, d8) : this.resizeDrag.scale(d7, d8));
            this.widget2
               .setPosition(
                  (int)Math.round(this.resizeDrag.bounds().x() - this.doubleValue * this.widget2.effectiveScale()),
                  (int)Math.round(this.resizeDrag.bounds().y() - this.z * this.widget2.effectiveScale()),
                  i12,
                  i13
               );
         } else {
            if (this.flag3) {
               this.doubleValue2 = d7;
               this.doubleValue3 = d8;
               this.flag4 = flag8;
               return true;
            }

            HudLayoutMath.Snap snap2 = this.drag
               .move(
                  d7,
                  d8,
                  this.widget2.rect(i12, i13),
                  i12,
                  i13,
                  GuiWorkspace.snapshot.snapping(),
                  GuiWorkspace.snapshot.grid(),
                  flag8,
                  this.y,
                  this.intValue
               );
            int i14 = snap2.x();
            int i15 = snap2.y();
            if (this.flag5 && flag9) {
               int i16 = i14 - this.intValue2;
               int i17 = i15 - this.intValue3;
               if (this.intValue4 < 0 && Math.max(Math.abs(i16), Math.abs(i17)) >= 3) {
                  this.intValue4 = Math.abs(i16) >= Math.abs(i17) ? 0 : 1;
               }

               if (this.intValue4 == 0) {
                  i15 = this.intValue3;
               } else if (this.intValue4 == 1) {
                  i14 = this.intValue2;
               }
            } else {
               this.intValue4 = -1;
            }

            this.widget2.setPosition(i14, i15, i12, i13);
            this.y = flag9 && this.intValue4 == 1 ? -1 : snap2.guideX();
            this.intValue = flag9 && this.intValue4 == 0 ? -1 : snap2.guideY();
         }

         return true;
      } else {
         return false;
      }
   }

   public boolean keyPressed(int i18) {
      if (this.flag3 && i18 == 0 && this.hudWidgetSettings.release()) {
         return true;
      } else if (this.isDragging() && i18 == 0) {
         this.endGesture();
         return true;
      } else {
         return false;
      }
   }

   private void endGesture() {
      if (this.widget2 != null) {
         this.flag = this.flag
            | (
               !Objects.equals(this.hudPosition, GuiWorkspace.HUD_POSITION_BY_STRING.get(this.widget2.text))
                  || !Objects.equals(this.hudScale, GuiWorkspace.HUD_SCALE_BY_STRING.get(this.widget2.text))
            );
         ClientLog.debug("HUD editor", "Released {} gesture for {}", this.resizeDrag == null ? "move" : "scale", this.widget2.text);
      }

      this.widget2 = null;
      this.drag = null;
      this.resizeDrag = null;
      this.hudPosition = null;
      this.hudScale = null;
      this.y = this.intValue = -1;
      this.commit();
   }

   private void commit() {
      if (this.flag) {
         if (this.booleanSupplier.getAsBoolean()) {
            this.flag = false;
            this.text = "";
            ClientLog.debug("HUD editor", "Committed {} edit to active profile", this.flag5 ? "workspace" : "chat");
         } else {
            if (this.text.isEmpty()) {
               this.runnable.run();
            }

            this.text = "HUD save failed. Retry save in the menu.";
            ClientLog.warn("HUD editor", "HUD save failed; pending changes retained for retry/close");
         }
      }
   }

   public void finishDrag(boolean flag10, boolean flag11) {
      if (this.longValue != GuiWorkspace.longValue) {
         this.hudWidgetSettings.clear();
         this.widget2 = null;
         this.drag = null;
         this.resizeDrag = null;
         this.flag = false;
         this.text = "";
         this.y = this.intValue = -1;
         this.widget = null;
         this.rect = null;
         this.longValue = GuiWorkspace.longValue;
         ClientLog.debug("HUD editor", "Released chat editing after profile replacement");
      }

      if (flag10 && flag11) {
         this.flag2 = false;
      } else {
         if (!this.flag2) {
            this.cancel();
         }

         this.flag2 = true;
      }
   }

   public void cancel() {
      this.hudWidgetSettings.close();
      this.endGesture();
      this.widget = null;
      this.rect = null;
   }

   public boolean charTyped(int i19) {
      return this.flag3 && this.hudWidgetSettings.keyPressed(i19);
   }

   public boolean keyReleased(int i20) {
      return this.flag3 && this.hudWidgetSettings.charTyped(i20);
   }

   public boolean mouseScrolled(double d9, double d10, double d11, boolean flag12) {
      return this.flag3 && !flag12 && this.hudWidgetSettings.mouseScrolled(d9, d10, d11);
   }

   public void render(DrawContext context, int i21, int i22, int i23, int i24, boolean flag13) {
      if (this.flag3 && this.widget2 != null && this.drag != null) {
         long l = System.nanoTime();
         HudLayoutMath.Snap snap3 = this.drag
            .move(
               this.doubleValue2,
               this.doubleValue3,
               this.widget2.rect(i23, i24),
               i23,
               i24,
               GuiWorkspace.snapshot.snapping(),
               GuiWorkspace.snapshot.grid(),
               this.flag4,
               this.y,
               this.intValue
            );
         HudLayoutMath.Snap snap4 = this.hudDragTracker
            .snap(snap3.x(), snap3.y(), MinecraftClient.getInstance().isShiftPressed(), (l - this.longValue2) / 1.0E9);
         this.longValue2 = l;
         this.widget2.setPosition(snap4.x(), snap4.y(), i23, i24);
         this.y = snap3.guideX();
         this.intValue = snap3.guideY();
      }

      List<HudRenderer.ElementBounds> list5 = HudRenderer.currentBounds();
      Optional<HudLayoutMath.Rect> optional2 = HudRenderer.unionBounds(list5, this.widget);
      if (this.widget != null && optional2.isEmpty() && !this.isDragging()) {
         this.widget = null;
         this.rect = null;
      }

      HudRenderer.ElementBounds elementBounds2 = flag13 ? null : HudLayoutMath.pick(list5, arg10 -> true, HudRenderer.ElementBounds::bounds, i21, i22);
      if (elementBounds2 != null && elementBounds2.element() != this.widget) {
         drawGuide(context, elementBounds2.bounds(), 1620481696);
      }

      if (optional2.isPresent()) {
         HudLayoutMath.Rect rect4 = optional2.get();
         drawGuide(context, rect4, ColorMath.withAlpha(GuiTheme.intValue, 0.8));
         if (!this.predicate.test(this.widget)) {
            HudLayoutMath.Rect rect3 = HudLayoutMath.clampRect(rect4, i23, i24);
            GuiTextureDrawing.fillRounded(context, rect3.x(), rect3.y(), rect3.width(), rect3.height(), 2.0F, GuiTheme.intValue);
         }
      }

      if (this.isDragging()) {
         if (this.flag3) {
            for (int i25 = 0; i25 < i23; i25 += 40) {
               GuiTextureDrawing.fill(context, i25, 0, 1, i24, i25 % 200 == 0 ? 721420287 : 385875967);
            }

            for (int i26 = 0; i26 < i24 - 14; i26 += 40) {
               GuiTextureDrawing.fill(context, 0, i26, i23, 1, i26 % 200 == 0 ? 721420287 : 385875967);
            }

            Optional<HudLayoutMath.Rect> optional3 = HudRenderer.unionBounds(list5, this.widget2);
            if (optional3.isPresent()) {
               GuiTextureDrawing.fill(context, optional3.get().x() + optional3.get().width() / 2, 0, 1, i24, ColorMath.withAlpha(GuiTheme.intValue, 0.6));
               GuiTextureDrawing.fill(context, 0, optional3.get().y() + optional3.get().height() / 2, i23, 1, ColorMath.withAlpha(GuiTheme.intValue, 0.6));
            }
         }

         if (this.y >= 0) {
            GuiTextureDrawing.fill(context, Math.min(i23 - 1, this.y), 0, 1, i24, ColorMath.withAlpha(GuiTheme.intValue, 0.3));
         }

         if (this.intValue >= 0) {
            GuiTextureDrawing.fill(context, 0, Math.min(i24 - 1, this.intValue), i23, 1, ColorMath.withAlpha(GuiTheme.intValue, 0.3));
         }
      }

      if (this.flag3) {
         for (HudRenderer.Widget widget6 : HudRenderer.WIDGETS) {
            if (!this.predicate.test(widget6)) {
               HudRenderer.unionBounds(list5, widget6)
                  .ifPresent(
                     arg11 -> {
                        HudLayoutMath.Rect rect5 = HudLayoutMath.clampRect(arg11, i23, i24);
                        GuiTextureDrawing.fillRounded(
                           context,
                           rect5.x(),
                           rect5.y(),
                           rect5.width(),
                           rect5.height(),
                           2.0F,
                           ColorMath.withAlpha(GuiTheme.intValue, rect5.contains(i21, i22, 0) ? 0.6 : 0.35)
                        );
                        GuiTextureDrawing.fill(context, rect5.x() + 2, rect5.y() + rect5.height() - 2, rect5.width() - 4, 1, -1073741825);
                        GuiTextureDrawing.fill(context, rect5.x() + rect5.width() - 2, rect5.y() + 2, 1, rect5.height() - 4, -1073741825);
                     }
                  );
            }
         }

         this.hudWidgetSettings.render(context, i21, i22);
      }

      if (this.rect != null) {
         GuiTextureDrawing.fillRounded(context, this.rect.x(), this.rect.y(), this.rect.width(), this.rect.height(), 6.0F, -267645934);
         String[] texts = new String[]{"Hide", "Settings", "Reset placement", "Retry save"};

         for (int i27 = 0; i27 < this.rect.height() / 20; i27++) {
            if (!flag13 && this.rect.contains(i21, i22, 0) && (i22 - this.rect.y()) / 20 == i27) {
               GuiTextureDrawing.fillRounded(context, this.rect.x() + 2, this.rect.y() + i27 * 20, this.rect.width() - 4, 20.0F, 4.0F, 905969663);
            }

            GuiIcons.drawIcon(
               context,
               GuiIcons.icon(new String[]{"eye", "settings", "rotate-ccw", "badge-check"}[i27]),
               this.rect.x() + 7,
               this.rect.y() + i27 * 20 + 4,
               12,
               GuiTheme.intValue
            );
            HudWidgets.drawTextSized(context, texts[i27], this.rect.x() + 25, this.rect.y() + i27 * 20 + 6, 11.0, -1);
         }
      }
   }

   private static void drawGuide(DrawContext context2, HudLayoutMath.Rect rect6, int i28) {
      GuiTextureDrawing.fillAt(context2, rect6.x() - 1, rect6.y() - 1, rect6.width() + 2, rect6.height() + 2, i28);
   }
}
