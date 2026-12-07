package com.larpclient;

import com.larpclient.module.AutoSell;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Collection;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Set;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;
import net.minecraft.item.Item;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.Registries;
import net.minecraft.text.Text;

public final class AuctionItemSelectionPanel extends GuiPanel {
   private final Screen screen;
   private final AutoSell autoSell;
   private final boolean flag;
   private final LinkedHashSet<String> stringSet;
   private final List<AuctionItemSelectionPanel.Snapshot> snapshots = new ArrayList<>();
   private final List<GuiWidget> guiWidgets2 = new ArrayList<>();
   private List<AuctionItemSelectionPanel.Snapshot> x = List.of();
   private TextInputWidget textInputWidget;
   private ActionButton actionButton;
   private ActionButton actionButton2;
   private ActionButton actionButton3;
   private ActionButton actionButton4;
   private ActionButton actionButton5;
   private ActionButton actionButton6;
   private ActionButton actionButton7;
   private String text = "";
   private String text2 = "";
   private boolean flag2;
   private boolean flag3;
   private int intValue;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private int intValue5;
   private int z;
   private int intValue6;
   private int intValue7;
   private int intValue8;
   private Set<String> stringSet2 = Set.of();
   private Map<String, Integer> integerByString = Map.of();
   private final AnimatedValue animatedValue = new AnimatedValue(0.0);

   public AuctionItemSelectionPanel(Screen screen2, AutoSell autoSell2, boolean flag5) {
      super(flag5 ? "Never sell" : "Choose sell items");
      this.screen = screen2;
      this.autoSell = autoSell2;
      this.flag = flag5;
      this.stringSet = new LinkedHashSet<>(autoSell2.itemsFor(flag5));

      for (Item item2 : Registries.ITEM) {
         ItemStack stack = new ItemStack(item2);
         if (!stack.isEmpty()) {
            String text3 = Registries.ITEM.getId(item2).toString();
            String text4 = stack.getName().getString();
            this.snapshots.add(new AuctionItemSelectionPanel.Snapshot(text3, text4, stack, (text4 + " " + text3).toLowerCase(Locale.ROOT).replace('_', ' ')));
         }
      }

      for (String text5 : this.stringSet) {
         if (this.snapshots.stream().noneMatch(arg -> arg.id.equals(text5))) {
            this.snapshots.add(new AuctionItemSelectionPanel.Snapshot(text5, text5 + " (unavailable)", ItemStack.EMPTY, text5.replace('_', ' ')));
         }
      }

      this.snapshots
         .sort(
            Comparator.comparing(AuctionItemSelectionPanel.Snapshot::name, String.CASE_INSENSITIVE_ORDER).thenComparing(AuctionItemSelectionPanel.Snapshot::id)
         );
      this.refreshInventory();
      this.animatedValue.value(1.0, 200);
      ClientLog.debug("AutoSell", "Opened {} item picker; draft size={}", flag5 ? "excluded" : "selected", this.stringSet.size());
   }

   private void refreshInventory() {
      HashSet set = new HashSet();
      if (this.client.player != null) {
         for (int i = 0; i < 36; i++) {
            ItemStack stack2 = this.client.player.getInventory().getStack(i);
            if (!stack2.isEmpty()) {
               set.add(Registries.ITEM.getId(stack2.getItem()).toString());
            }
         }
      }

      this.stringSet2 = Set.copyOf(set);
   }

   @Override
   protected void init() {
      this.clearWidgets();
      this.guiWidgets2.clear();
      this.intValue3 = Math.max(1, Math.min(700, this.width - 24));
      this.intValue4 = Math.max(1, Math.min(500, this.height - 20));
      this.intValue = (this.width - this.intValue3) / 2;
      this.intValue2 = (this.height - this.intValue4) / 2;
      this.intValue6 = this.intValue3 >= 440 ? 2 : 1;
      this.intValue5 = this.intValue2 + 111;
      this.z = this.intValue2 + this.intValue4 - 66;
      this.intValue7 = Math.max(1, (this.z - this.intValue5) / 34);
      this.textInputWidget = new TextInputWidget("Search items or namespace:item...", text6 -> {
         this.text = text6;
         this.intValue8 = 0;
         this.applySearch();
      }, 96);
      this.textInputWidget.text = this.text;
      this.textInputWidget.bounds(this.intValue + 12, this.intValue2 + 40, this.intValue3 - 24);
      this.textInputWidget.intValue3 = 24;
      this.guiWidgets.add(this.textInputWidget);
      this.actionButton = this.createButton("In inventory", () -> {
         this.refreshInventory();
         this.flag2 = !this.flag2;
         this.intValue8 = 0;
         this.applySearch();
      });
      this.actionButton2 = this.createButton("Selected", () -> {
         this.flag3 = !this.flag3;
         this.intValue8 = 0;
         this.applySearch();
      });
      this.actionButton3 = this.createButton("Add held", () -> {
         if (this.client.player != null && !this.client.player.getMainHandStack().isEmpty()) {
            String text6 = Registries.ITEM.getId(this.client.player.getMainHandStack().getItem()).toString();
            this.runSafely(() -> {
               LinkedHashSet linkedHashSet = new LinkedHashSet<>(this.stringSet);
               linkedHashSet.add(text6);
               this.setSelection(linkedHashSet);
            });
         } else {
            this.text2 = "Hold an item first.";
         }
      });
      this.actionButton4 = this.createButton("Select results", () -> this.runSafely(() -> {
         LinkedHashSet text6 = new LinkedHashSet<>(this.stringSet);
         this.x.forEach(arg2 -> text6.add(arg2.id));
         this.setSelection(text6);
      }));
      this.actionButton5 = this.createButton("Clear", () -> this.runSafely(this.stringSet::clear));
      this.actionButton6 = this.createButton("Cancel", this::close);
      this.actionButton7 = this.createButton("Done", () -> {
         try {
            this.autoSell.setSelection(this.flag, this.stringSet);
            this.autoSell.save();
            ClientLog.debug("AutoSell", "Saved {} item selection; size={}", this.flag ? "excluded" : "selected", this.stringSet.size());
            this.client.setScreen(this.screen);
         } catch (IllegalArgumentException linkedHashSet) {
            this.text2 = linkedHashSet.getMessage();
         }
      });
      this.actionButton7.flag7 = true;
      int i2 = (this.intValue3 - 32) / 3;
      this.actionButton.bounds(this.intValue + 12, this.intValue2 + 73, i2);
      this.actionButton2.bounds(this.intValue + 16 + i2, this.intValue2 + 73, i2);
      this.actionButton3.bounds(this.intValue + 20 + i2 * 2, this.intValue2 + 73, i2);
      int i3 = this.intValue2 + this.intValue4 - 31;
      int i4 = (this.intValue3 - 36) / 4;
      this.actionButton4.bounds(this.intValue + 12, i3, i4);
      this.actionButton5.bounds(this.intValue + 16 + i4, i3, i4);
      this.actionButton6.bounds(this.intValue + 20 + i4 * 2, i3, i4);
      this.actionButton7.bounds(this.intValue + 24 + i4 * 3, i3, i4);
      this.applySearch();
      this.guiWidget = this.textInputWidget;
      this.textInputWidget.y = true;
   }

   private ActionButton createButton(String text7, Runnable task) {
      ActionButton actionButton8 = new ActionButton(text7, task);
      this.guiWidgets.add(actionButton8);
      return actionButton8;
   }

   private void setSelection(Collection<String> items2) {
      List list = SelectionSettings.validateItems(items2);
      this.stringSet.clear();
      this.stringSet.addAll(list);
   }

   private void runSafely(Runnable task2) {
      try {
         task2.run();
         this.text2 = "";
         this.applySearch();
      } catch (IllegalArgumentException e) {
         this.text2 = e.getMessage();
      }
   }

   private void applySearch() {
      String[] texts = this.text.strip().toLowerCase(Locale.ROOT).replace('_', ' ').split("\\s+");
      this.x = this.snapshots
         .stream()
         .filter(arg3 -> !this.flag2 || this.stringSet2.contains(arg3.id))
         .filter(arg3 -> !this.flag3 || this.stringSet.contains(arg3.id))
         .filter(arg4 -> Arrays.stream(texts).allMatch(arg4.search::contains))
         .sorted(Comparator.comparing(arg3 -> !this.stringSet.contains(arg3.id)))
         .toList();
      this.intValue8 = Math.clamp((long)this.intValue8, 0, Math.max(0, (this.x.size() + this.intValue6 - 1) / this.intValue6 - this.intValue7));
      this.actionButton.flag4 = this.flag2;
      this.actionButton2.flag4 = this.flag3;
      this.refreshVerdict();
      this.rebuild();
   }

   private void refreshVerdict() {
      SelectionSettings.Verdict verdict = this.autoSell.getVerdict();
      int i5 = !verdict.error().isEmpty() ? 1 : 0;
      SelectionSettings.Verdict verdict2 = new SelectionSettings.Verdict(
         i5 != 0 ? SelectionSettings.STRINGS.getFirst() : verdict.mode(),
         (Set<String>)(this.flag ? verdict.selected() : this.stringSet),
         (Set<String>)(this.flag ? this.stringSet : verdict.excluded()),
         i5 != 0 || verdict.hotbar(),
         i5 != 0 || verdict.named(),
         i5 != 0 || verdict.enchanted(),
         i5 != 0 || verdict.filled(),
         ""
      );
      HashMap<String, Integer> map = new HashMap<>();
      if (this.client.player != null) {
         for (int i6 = 0; i6 < 36; i6++) {
            SelectionSettings.Snapshot snapshot2 = AutoSell.snapshot(this.client.player.getInventory().getStack(i6), i6);
            if (verdict2.eligible(snapshot2)) {
               map.merge(snapshot2.id(), 1, Integer::sum);
            }
         }
      }

      this.integerByString = Map.copyOf(map);
   }

   private void rebuild() {
      if (this.guiWidget != null && this.guiWidgets2.contains(this.guiWidget)) {
         this.guiWidget.reset();
         this.guiWidget = null;
      }

      this.guiWidgets.removeAll(this.guiWidgets2);
      this.guiWidgets2.clear();
      int i7 = (this.intValue3 - 28) / this.intValue6;

      for (int i8 = this.intValue8 * this.intValue6; i8 < Math.min(this.x.size(), (this.intValue8 + this.intValue7) * this.intValue6); i8++) {
         AuctionItemSelectionPanel.GuiWidgetImpl guiWidgetImpl = new AuctionItemSelectionPanel.GuiWidgetImpl(this.x.get(i8));
         int i9 = i8 - this.intValue8 * this.intValue6;
         guiWidgetImpl.bounds(this.intValue + 12 + i9 % this.intValue6 * i7, this.intValue5 + i9 / this.intValue6 * 34, i7 - 4);
         guiWidgetImpl.intValue3 = 30;
         this.guiWidgets2.add(guiWidgetImpl);
         this.guiWidgets.add(guiWidgetImpl);
      }
   }

   @Override
   public void render(DrawContext context, int i10, int i11, float f) {
      double d = this.animatedValue.value(1.0, 200);
      GuiTextureDrawing.fill(context, 0, 0, this.width, this.height, -1609560044);

      try (GuiScaleScope guiScaleScope = GuiScaleScope.push(d)) {
         GuiDrawing.drawSurface(context, this.intValue, this.intValue2, this.intValue3, this.intValue4, GuiTheme.intValue17, GuiTheme.intValue13, 0.6);
         TextDrawing.drawRole(
            context, this.flag ? "Never sell" : "Choose sell items", this.intValue + 12, this.intValue2 + 12, GuiTheme.intValue6, TextDrawing.Role.TITLE
         );
         String text8 = this.stringSet.size() + " / 32";
         TextDrawing.drawRegular(context, text8, this.intValue + this.intValue3 - 12 - TextDrawing.width(text8), this.intValue2 + 16, GuiTheme.intValue7);

         for (GuiWidget guiWidget2 : this.guiWidgets) {
            if (!this.guiWidgets2.contains(guiWidget2)) {
               guiWidget2.render(context, i10, i11);
            }
         }

         context.enableScissor(this.intValue + 8, this.intValue5, this.intValue + this.intValue3 - 8, this.z);

         try {
            for (GuiWidget guiWidget3 : this.guiWidgets2) {
               guiWidget3.render(context, i10, i11);
            }
         } finally {
            context.disableScissor();
         }

         if (this.x.isEmpty()) {
            TextDrawing.drawRegular(context, "No matching items", this.intValue + 16, this.intValue5 + 12, GuiTheme.intValue7);
         }

         int i12 = (this.x.size() + this.intValue6 - 1) / this.intValue6 * 34;
         GuiDrawing.drawAccentBar(context, this.intValue + this.intValue3 - 7, this.intValue5, Math.max(1, this.z - this.intValue5), i12, this.intValue8 * 34);
         String text9 = !this.text2.isEmpty()
            ? this.text2
            : this.x.size()
               + " results, "
               + this.integerByString.values().stream().mapToInt(Integer::intValue).sum()
               + " eligible inventory stacks. Escape cancels.";
         TextDrawing.drawRole(
            context,
            TextDrawing.ellipsizeRole(text9, this.intValue3 - 24, TextDrawing.Role.HELP),
            this.intValue + 12,
            this.intValue2 + this.intValue4 - 50,
            this.text2.isEmpty() ? GuiTheme.intValue7 : -24915,
            TextDrawing.Role.HELP
         );
      }
   }

   @Override
   protected boolean accepts(GuiWidget guiWidget4, double d2, double d3) {
      return super.accepts(guiWidget4, d2, d3) && (!this.guiWidgets2.contains(guiWidget4) || d3 >= this.intValue5 && d3 < this.z);
   }

   @Override
   public boolean mouseClicked(Click click2, boolean flag6) {
      return super.mouseClicked(click2, flag6);
   }

   @Override
   public boolean mouseScrolled(double d4, double d5, double d6, double d7) {
      if (!(d4 < this.intValue) && !(d4 >= this.intValue + this.intValue3) && !(d5 < this.intValue5) && !(d5 >= this.z)) {
         this.intValue8 = this.intValue8 - (int)Math.signum(d7) * 2;
         this.applySearch();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      if (keyInput.key() == 256) {
         this.close();
         return true;
      } else if (this.guiWidget != this.textInputWidget && (keyInput.key() == 266 || keyInput.key() == 267 || keyInput.key() == 264 || keyInput.key() == 265)) {
         this.intValue8 = this.intValue8 + (keyInput.key() == 266 ? -this.intValue7 : (keyInput.key() == 267 ? this.intValue7 : (keyInput.key() == 264 ? 1 : -1)));
         this.applySearch();
         return true;
      } else {
         return super.keyPressed(keyInput);
      }
   }

   @Override
   public void close() {
      ClientLog.debug("AutoSell", "Item picker draft discarded");
      this.client.setScreen(this.screen);
   }

   private final class GuiWidgetImpl extends GuiWidget {
      private final AuctionItemSelectionPanel.Snapshot snapshot;
      private final AnimatedValue animatedValue = new AnimatedValue(0.0);

      GuiWidgetImpl(AuctionItemSelectionPanel.Snapshot snapshot3) {
         this.snapshot = snapshot3;
      }

      @Override
      public void render(DrawContext context2, int i13, int i14) {
         boolean flag8 = AuctionItemSelectionPanel.this.stringSet.contains(this.snapshot.id);
         double d8 = this.animatedValue.value(!this.contains(i13, i14) && !this.y ? 0.0 : 1.0, 160);
         GuiDrawing.fillRounded(
            context2,
            this.intValue,
            this.x,
            this.intValue2,
            this.intValue3,
            GuiTheme.intValue15,
            ColorMath.lerpColor(flag8 ? GuiTheme.y : GuiTheme.intValue11, GuiTheme.intValue5, d8 * 0.6)
         );
         if (!this.snapshot.icon.isEmpty()) {
            context2.drawItem(this.snapshot.icon, this.intValue + 7, this.x + 7);
         }

         TextDrawing.drawRegular(context2, TextDrawing.ellipsize(this.snapshot.name, this.intValue2 - 54), this.intValue + 29, this.x + 5, GuiTheme.intValue6);
         TextDrawing.drawRole(
            context2,
            TextDrawing.ellipsizeRole(this.snapshot.id, this.intValue2 - 54, TextDrawing.Role.HELP),
            this.intValue + 29,
            this.x + 18,
            GuiTheme.intValue7,
            TextDrawing.Role.HELP
         );
         if (flag8) {
            TextDrawing.drawRegular(context2, "+", this.intValue + this.intValue2 - 15, this.x + 10, GuiTheme.animatedAccent(this.intValue));
         }

         if (this.y && this.flag3) {
            GuiDrawing.drawButton(context2, this.intValue, this.x, this.intValue2, this.intValue3, GuiTheme.intValue15);
         }

         if (this.contains(i13, i14)) {
            String text10 = this.snapshot.id
               + (
                  AuctionItemSelectionPanel.this.stringSet2.contains(this.snapshot.id)
                     ? " | " + AuctionItemSelectionPanel.this.integerByString.getOrDefault(this.snapshot.id, 0) + " eligible inventory stacks"
                     : ""
               )
               + (
                  AuctionItemSelectionPanel.this.autoSell.itemsFor(!AuctionItemSelectionPanel.this.flag).contains(this.snapshot.id)
                     ? (AuctionItemSelectionPanel.this.flag ? " | Also selected for selling; exclusion wins" : " | Excluded from selling")
                     : ""
               );
            context2.drawTooltip(Text.literal(text10), i13, i14);
         }
      }

      private void rebuild() {
         boolean flag9 = this.flag3;
         AuctionItemSelectionPanel.this.runSafely(() -> {
            LinkedHashSet linkedHashSet2 = new LinkedHashSet<>(AuctionItemSelectionPanel.this.stringSet);
            if (!linkedHashSet2.remove(this.snapshot.id)) {
               linkedHashSet2.add(this.snapshot.id);
            }

            AuctionItemSelectionPanel.this.setSelection(linkedHashSet2);
         });

         for (GuiWidget guiWidget5 : AuctionItemSelectionPanel.this.guiWidgets2) {
            if (guiWidget5 instanceof AuctionItemSelectionPanel.GuiWidgetImpl guiWidgetImpl2 && guiWidgetImpl2.snapshot.id.equals(this.snapshot.id)) {
               AuctionItemSelectionPanel.this.guiWidget = guiWidgetImpl2;
               guiWidgetImpl2.y = true;
               guiWidgetImpl2.flag3 = flag9;
               break;
            }
         }

         GuiSounds.play(GuiSounds.Sound.CLICK);
      }

      @Override
      public boolean click(double d9, double d10, int i15) {
         if (i15 == 0 && this.contains(d9, d10)) {
            this.rebuild();
            return true;
         } else {
            return false;
         }
      }

      @Override
      public boolean key(int i16) {
         if (!this.y || i16 != 257 && i16 != 32) {
            return false;
         } else {
            this.rebuild();
            return true;
         }
      }
   }

   private record Snapshot(String id, String name, ItemStack icon, String search) {
   }
}
