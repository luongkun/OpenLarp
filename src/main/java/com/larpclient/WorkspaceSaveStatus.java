package com.larpclient;

import com.larpclient.module.Module;
import com.larpclient.module.Setting;
import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import java.util.Objects;
import java.util.function.BooleanSupplier;
import java.util.function.Predicate;

public final class WorkspaceSaveStatus {
   public static final int INT_VALUE = 64;
   private static long longValue = -1L;
   private final BooleanSupplier booleanSupplier;
   private final Predicate<HudRenderer.Widget> predicate;
   private final List<Module> modules;
   private final HudEditorController hudEditorController;
   private final ArrayDeque<WorkspaceSaveStatus.Capture> z = new ArrayDeque<>();
   private final ArrayDeque<WorkspaceSaveStatus.Capture> captures = new ArrayDeque<>();
   private WorkspaceSaveStatus.Capture capture;
   private long longValue2 = GuiWorkspace.longValue;
   private long longValue3;
   private boolean flag;
   private boolean flag2;
   private String text = "Saved";

   public WorkspaceSaveStatus(BooleanSupplier condition, Predicate<HudRenderer.Widget> filter) {
      this(condition, filter, List.of());
   }

   public WorkspaceSaveStatus(BooleanSupplier condition2, Predicate<HudRenderer.Widget> filter2, List<Module> list) {
      this.modules = List.copyOf(list);
      this.booleanSupplier = condition2;
      this.predicate = filter2;
      this.flag = longValue == GuiWorkspace.longValue;
      if (this.flag) {
         this.text = "Save failed. Retry";
      }

      this.hudEditorController = new HudEditorController(this::checkpoint, arg -> {}, () -> {});
      this.hudEditorController.setFilter(filter2);
   }

   public HudEditorController getHudEditorController() {
      return this.hudEditorController;
   }

   public HudRenderer.Widget getWidget() {
      return this.hudEditorController.getWidget();
   }

   public boolean canRedo() {
      return !this.z.isEmpty();
   }

   public boolean canUndo() {
      return !this.captures.isEmpty();
   }

   public int size() {
      return this.z.size();
   }

   public boolean isSaving() {
      return this.flag;
   }

   public String getStatus() {
      return this.text;
   }

   public void select(HudRenderer.Widget widget) {
      this.hudEditorController.setHovered(widget);
      this.checkpoint();
   }

   public void begin() {
      this.flush();
      if (this.capture == null) {
         this.capture = WorkspaceSaveStatus.Capture.capture(this.modules);
      }
   }

   public void markDirty() {
      this.flag2 = true;
   }

   public void edit(Runnable task) {
      this.begin();
      task.run();
      this.checkpoint();
   }

   public boolean checkpoint() {
      if (this.longValue2 != GuiWorkspace.longValue) {
         this.flush();
         return true;
      } else {
         byte b = (byte)(this.flag2 ? 1 : 0);
         if (this.capture != null) {
            if (!this.capture.equals(WorkspaceSaveStatus.Capture.capture(this.modules))) {
               push(this.z, this.capture);
               this.captures.clear();
               b = 1;
            }

            this.capture = null;
         }

         this.flag |= b != 0;
         this.flag2 = false;
         return b != 0 ? this.commit() : !this.flag;
      }
   }

   public boolean commit() {
      if (!this.flag) {
         return true;
      } else {
         this.longValue3++;
         if (this.booleanSupplier.getAsBoolean()) {
            this.flag = false;
            longValue = -1L;
            this.text = "Saved";
            ClientLog.debug("HUD editor", "Saved completed workspace edit");
            return true;
         } else {
            longValue = this.longValue2;
            this.text = "Save failed. Retry";
            ClientLog.warn("HUD editor", "Workspace save failed; pending edits retained for retry");
            return false;
         }
      }
   }

   public boolean redo() {
      return this.restore(this.z, this.captures);
   }

   public boolean undo() {
      return this.restore(this.captures, this.z);
   }

   private boolean restore(ArrayDeque<WorkspaceSaveStatus.Capture> queue, ArrayDeque<WorkspaceSaveStatus.Capture> queue2) {
      this.hudEditorController.keyPressed(0);
      this.checkpoint();
      if (queue.isEmpty()) {
         return false;
      } else {
         push(queue2, WorkspaceSaveStatus.Capture.capture(this.modules));
         queue.removeLast().restore();
         this.flag = true;
         this.commit();
         return true;
      }
   }

   private static void push(ArrayDeque<WorkspaceSaveStatus.Capture> queue3, WorkspaceSaveStatus.Capture capture2) {
      if (queue3.size() == 64) {
         queue3.removeFirst();
      }

      queue3.addLast(capture2);
   }

   public void moveWidget(int i, int i2, int i3, int i4) {
      HudRenderer.Widget widget2 = this.getWidget();
      if (widget2 != null && !this.predicate.test(widget2)) {
         this.edit(
            () -> widget2.setPosition(
               HudLayoutMath.clampOffset(widget2.x(i3) + i, widget2.scaledWidth(), i3),
               HudLayoutMath.clampOffset(widget2.y(i4) + i2, widget2.scaledHeight(), i4),
               i3,
               i4
            )
         );
      }
   }

   public void resetAll() {
      this.edit(() -> HudRenderer.resetWhere(arg2 -> !this.predicate.test(arg2)));
   }

   public void setOptions(boolean flag3, boolean flag4) {
      GuiWorkspace.Snapshot snapshot2 = GuiWorkspace.snapshot;
      if (snapshot2.snapping() != flag3 || snapshot2.grid() != flag4) {
         GuiWorkspace.snapshot = new GuiWorkspace.Snapshot(snapshot2.panel(), snapshot2.collapsed(), flag3, flag4);
         this.flag = true;
         this.commit();
      }
   }

   public boolean flush() {
      if (this.longValue2 == GuiWorkspace.longValue) {
         return false;
      } else {
         this.hudEditorController.finishDrag(true, true);
         this.z.clear();
         this.captures.clear();
         this.capture = null;
         this.flag = this.flag2 = false;
         this.text = "Saved";
         this.longValue2 = GuiWorkspace.longValue;
         return true;
      }
   }

   public void deselect() {
      this.hudEditorController.keyPressed(0);
      this.checkpoint();
   }

   public void cancel() {
      long l = this.longValue3;
      this.hudEditorController.cancel();
      this.checkpoint();
      if (this.longValue3 == l) {
         this.commit();
      }
   }

   public record Capture(
      Map<String, GuiWorkspace.HudPosition> positions, Map<String, GuiWorkspace.HudScale> styles, Map<Setting<?>, Object> settings, Map<Module, Boolean> owners
   ) {
      public Capture(
         Map<String, GuiWorkspace.HudPosition> positions,
         Map<String, GuiWorkspace.HudScale> styles,
         Map<Setting<?>, Object> settings,
         Map<Module, Boolean> owners
      ) {
         positions = Map.copyOf(positions);
         styles = Map.copyOf(styles);
         settings = Map.copyOf(settings);
         owners = Map.copyOf(owners);
         this.positions = positions;
         this.styles = styles;
         this.settings = settings;
         this.owners = owners;
      }

      public static WorkspaceSaveStatus.Capture capture() {
         return capture(List.of());
      }

      public static WorkspaceSaveStatus.Capture capture(List<Module> list2) {
         LinkedHashMap map = new LinkedHashMap();
         LinkedHashMap map2 = new LinkedHashMap();

         for (Module module2 : list2) {
            map2.put(module2, module2.isEnabled());

            for (Setting setting : module2.getSettings()) {
               map.put(setting, setting.getValue());
            }
         }

         return new WorkspaceSaveStatus.Capture(GuiWorkspace.HUD_POSITION_BY_STRING, GuiWorkspace.HUD_SCALE_BY_STRING, map, map2);
      }

      private static void restoreSetting(Setting<?> setting2, Object obj) {
         if (!Objects.equals(setting2.getValue(), obj)) {
            ((Setting<Object>)setting2).setValue(obj);
         }
      }

      public void restore() {
         GuiWorkspace.HUD_POSITION_BY_STRING.clear();
         GuiWorkspace.HUD_POSITION_BY_STRING.putAll(this.positions);
         GuiWorkspace.HUD_SCALE_BY_STRING.clear();
         GuiWorkspace.HUD_SCALE_BY_STRING.putAll(this.styles);
         this.settings.forEach(WorkspaceSaveStatus.Capture::restoreSetting);
         this.owners.forEach((arg3, arg4) -> {
            if (arg3.isEnabled() != arg4) {
               arg3.setEnabled(arg4);
            }
         });
      }
   }

   public static enum Section {
      NONE,
      WIDGETS,
      STYLE,
      POSITION,
      OPTIONS;
   }

   public record Snapshot(
      HudLayoutMath.Rect dock,
      HudLayoutMath.Rect panel,
      HudLayoutMath.Rect body,
      HudLayoutMath.Rect retry,
      List<HudLayoutMath.Rect> tools,
      int width,
      int height
   ) {
      public Snapshot(
         HudLayoutMath.Rect dock,
         HudLayoutMath.Rect panel,
         HudLayoutMath.Rect body,
         HudLayoutMath.Rect retry,
         List<HudLayoutMath.Rect> tools,
         int width,
         int height
      ) {
         tools = List.copyOf(tools);
         this.dock = dock;
         this.panel = panel;
         this.body = body;
         this.retry = retry;
         this.tools = tools;
         this.width = width;
         this.height = height;
      }

      public static WorkspaceSaveStatus.Snapshot calculate(
         int i5, int i6, WorkspaceSaveStatus.Section section, int i7, int i8, int i9, boolean flag5, boolean flag6
      ) {
         if (!flag5) {
            return new WorkspaceSaveStatus.Snapshot(null, null, null, null, List.of(), i5, i6);
         } else {
            int i10 = Math.min(12, Math.max(0, i5 / 4));
            int i11 = Math.max(1, Math.min(340, i5 - i10 * 2));
            HudLayoutMath.Rect rect = new HudLayoutMath.Rect((i5 - i11) / 2, Math.max(0, i6 - i10 - 42), i11, Math.min(42, i6));
            ArrayList list3 = new ArrayList();
            int i12 = Math.max(2, i11 - 172);
            int[] is = new int[]{i12 / 2 + 4, 28, 28, 28, i12 - i12 / 2 - 4, 56};
            double d = Math.min(1.0, (double)Math.max(1, i11 - 32) / Arrays.stream(is).sum());
            int i13 = rect.x() + 6;

            for (int i14 : is) {
               int i15 = Math.max(1, (int)Math.floor(i14 * d));
               list3.add(new HudLayoutMath.Rect(i13, rect.y() + 6, i15, Math.min(30, rect.height())));
               i13 += i15 + 4;
            }

            HudLayoutMath.Rect rect4 = flag6
               ? new HudLayoutMath.Rect((i5 - Math.min(208, i11)) / 2, Math.max(0, rect.y() - 29), Math.min(208, i11), 22)
               : null;
            if (section == WorkspaceSaveStatus.Section.NONE) {
               return new WorkspaceSaveStatus.Snapshot(rect, null, null, rect4, list3, i5, i6);
            } else {
               int i18 = Math.max(1, Math.min(section == WorkspaceSaveStatus.Section.WIDGETS ? 268 : 260, i5 - i10 * 2));
               int i19 = header(section);
               int i20 = Math.max(1, rect.y() - (flag6 ? 40 : 12) - i10);
               int i21 = Math.min(i19 + Math.min(Math.max(0, i7), 280) + 10, i20);
               int i16 = Math.clamp(i8 < 0 ? rect.x() : i8, i10, Math.max(i10, i5 - i10 - i18));
               int i17 = Math.clamp(i9 < 0 ? rect.y() - i21 - 12 : i9, i10, Math.max(i10, rect.y() - (flag6 ? 40 : 12) - i21));
               HudLayoutMath.Rect rect2 = new HudLayoutMath.Rect(i16, i17, i18, i21);
               HudLayoutMath.Rect rect3 = new HudLayoutMath.Rect(
                  i16 + 10, i17 + Math.min(i19, i21), Math.max(1, i18 - 20), Math.max(0, i21 - i19 - 10)
               );
               return new WorkspaceSaveStatus.Snapshot(rect, rect2, rect3, rect4, list3, i5, i6);
            }
         }
      }

      public static int header(WorkspaceSaveStatus.Section section2) {
         return section2 == WorkspaceSaveStatus.Section.WIDGETS
            ? 78
            : (section2 != WorkspaceSaveStatus.Section.STYLE && section2 != WorkspaceSaveStatus.Section.POSITION ? 45 : 76);
      }

      public boolean panelContains(double d2, double d3) {
         return this.panel != null && this.panel.contains(d2, d3, 0);
      }

      public boolean canvasContains(double d4, double d5) {
         return d4 >= 0.0
            && d4 < this.width
            && d5 >= 0.0
            && d5 < this.height
            && !this.panelContains(d4, d5)
            && (this.dock == null || !this.dock.contains(d4, d5, 0))
            && (this.retry == null || !this.retry.contains(d4, d5, 0));
      }

      public boolean controlContains(HudLayoutMath.Rect rect5, double d6, double d7) {
         return this.body != null && this.body.contains(d6, d7, 0) && rect5.contains(d6, d7, 0);
      }
   }
}
