package com.larpclient;

import java.util.ArrayList;
import java.util.Iterator;
import java.util.List;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElement;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.RenderTickCounter;
import net.minecraft.util.Identifier;

public class NotificationHud implements HudElement {
   private static final NotificationHud INSTANCE = new NotificationHud();
   private final List<NotificationHud.State> states = new ArrayList<>();
   private static final int INT_VALUE = 5;
   private static final int INT_VALUE2 = 7;
   private static final int INT_VALUE3 = 260;
   private static final int INT_VALUE4 = 10;
   public static final int INT_VALUE5 = 30;
   private static final int INT_VALUE6 = 10;
   private static final int INT_VALUE7 = 52;
   private static final int INT_VALUE8 = 14;
   private static final int INT_VALUE9 = 5;
   private static final int INT_VALUE10 = 16;
   private static final int INT_VALUE11 = 12;
   private static final int INT_VALUE12 = 7;
   private static final int INT_VALUE13 = 20;
   private static final int INT_VALUE14 = 30;
   private static final int y = 5;
   private static final double DOUBLE_VALUE = 12.0;
   private static final double DOUBLE_VALUE2 = 9.0;
   private static final int INT_VALUE15 = 330;
   private static final int INT_VALUE16 = 280;
   private static final int INT_VALUE17 = 240;
   private static final int INT_VALUE18 = 8;
   private static final int INT_VALUE19 = 14;
   private static final int INT_VALUE20 = -603321844;
   private static final int INT_VALUE21 = -1;
   private static final int INT_VALUE22 = -6908266;
   private static final int INT_VALUE23 = -5592406;
   private static final double DOUBLE_VALUE3 = 0.58;
   public static final String TEXT = "Enabled";
   public static final String TEXT2 = "Disabled";
   private static final long LONG_VALUE = 2000L;

   public static NotificationHud getInstance() {
      return INSTANCE;
   }

   public void register() {
      HudElementRegistry.addLast(Identifier.of("larp-client", "notificationmanager"), this);
   }

   public void showFor(String text3, String text4, NotificationHud.Severity severity2, long l) {
      Pets pets = Pets.getY();
      if (pets == null || !pets.say(text3, text4, severity2, l)) {
         this.push(text3, text4, severity2, l);
      }
   }

   public void push(String text5, String text6, NotificationHud.Severity severity3, long l2) {
      this.add(new NotificationHud.State(text5, text6, severity3, Math.max(0L, l2)));
   }

   public void show(String text7, String text8, NotificationHud.Severity severity4) {
      this.showFor(text7, text8, severity4, 4000L);
   }

   public void showToggle(String text9, boolean flag2) {
      this.push(flag2 ? "Enabled" : "Disabled", text9, NotificationHud.Severity.INFO, 2000L);
   }

   private void add(NotificationHud.State state) {
      this.states.add(state);
      int i = 0;

      for (int i2 = this.states.size() - 5; i < i2; i++) {
         this.states.get(i).register();
      }

      while (this.states.size() > 10) {
         this.states.removeFirst();
      }
   }

   public void dismiss(String text10) {
      this.states.removeIf(arg -> arg.text.equals(text10));
      Pets pets2 = Pets.getY();
      if (pets2 != null) {
         pets2.dismissBubble(text10);
      }
   }

   public void render(DrawContext context, RenderTickCounter renderTickCounter) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      HudRenderer.beginFrame(context);
      if (client2.player != null
         && !client2.options.hudHidden
         && !ModuleSearchPanel.isGuiScreen(client2.currentScreen)
         && !(client2.currentScreen instanceof HudEditorScreen hudEditorScreen && !hudEditorScreen.isDirty())) {
         SharedRenderEffects.renderHud(context);
         int i8 = client2.getWindow().getScaledWidth();
         int i9 = client2.getWindow().getScaledHeight();
         HudRenderer.Widget widget = HudRenderer.byId("notifications");
         widget.intValue = 260;
         widget.y = 178;
         widget.setSize(i8, i9);
         Iterator it = this.states.iterator();
         int i3 = 0;

         while (it.hasNext()) {
            NotificationHud.State state2 = (NotificationHud.State)it.next();
            state2.animatedValue.valueWithEasing(1.0, 330, AnimatedValue.Easing.BACK_OUT);
            if (state2.age() > state2.longValue) {
               state2.z.valueWithEasing(1.0, 280, AnimatedValue.Easing.SINE_OUT);
            }

            if (state2.z.current() >= 0.95) {
               it.remove();
            } else {
               double d = Math.clamp(1.0 - state2.z.current(), 0.0, 1.0);
               if (!widget.isChatOpen() && !(d <= 0.01)) {
                  int i4 = toastWidth(state2.text, state2.text2);
                  int i5 = anchorX(widget.x(i8), i8, i4);
                  int i6 = i3 * 37;
                  if (!state2.flag) {
                     state2.flag = true;
                     state2.animatedValue2.snapTo(i6 - 14);
                  }

                  int i7 = widget.y(i9)
                     + (int)Math.round(
                        state2.animatedValue2.valueWithEasing(i6, 240, AnimatedValue.Easing.QUAD_OUT) - (1.0 - state2.animatedValue.current()) * 8.0
                     );
                  drawToastAt(context, widget, i8, i9, i5, i7, i4, state2.text, state2.text2, state2.severity, d);
                  i3++;
               }
            }
         }

         if (i3 == 0 && !widget.isChatOpen() && HudRenderer.isChatOpen()) {
            int i10 = toastWidth("Enabled", "Kill Aura");
            drawToastAt(
               context, widget, i8, i9, anchorX(widget.x(i8), i8, i10), widget.y(i9), i10, "Enabled", "Kill Aura", NotificationHud.Severity.INFO, 1.0
            );
         }
      }
   }

   private static void drawToastAt(
      DrawContext context2,
      HudRenderer.Widget widget2,
      int i11,
      int i12,
      int i13,
      int i14,
      int i15,
      String text11,
      String text12,
      NotificationHud.Severity severity5,
      double d2
   ) {
      widget2.beginTransform(context2, widget2.x(i11), widget2.y(i12));

      try {
         drawToast(context2, i13, i14, i15, text11, text12, severity5, d2);
      } finally {
         widget2.endTransform(context2);
      }

      HudRenderer.recordBounds(
         widget2,
         new HudLayoutMath.Rect(
            widget2.x(i11) + (int)Math.floor((i13 - widget2.x(i11)) * widget2.effectiveScale()),
            widget2.y(i12) + (int)Math.floor((i14 - widget2.y(i12)) * widget2.effectiveScale()),
            (int)Math.ceil(i15 * widget2.effectiveScale()),
            (int)Math.ceil(30.0 * widget2.effectiveScale())
         )
      );
   }

   public boolean isAnimating() {
      return this.states.stream().anyMatch(arg2 -> arg2.age() < arg2.longValue + 280L);
   }

   private static int anchorX(int i16, int i17, int i18) {
      return i16 + (i16 + 130 > i17 / 2 ? 260 - i18 : 0);
   }

   private static int textWidth(String text13, String text14) {
      if (text13.isBlank()) {
         return HudWidgets.textWidthAt(text14, 12.0);
      } else {
         int i19 = HudWidgets.textWidthAt(text13, 12.0);
         return text14.isBlank() ? i19 : i19 + 5 + HudWidgets.textWidthAt(text14, 12.0);
      }
   }

   private static int toastWidth(String text15, String text16) {
      return Math.min(260, 52 + textWidth(text15, text16) + 14);
   }

   private static NotificationHud.ToggleState toggleStateOf(String text17) {
      return "Enabled".equals(text17)
         ? NotificationHud.ToggleState.INSTANCE
         : ("Disabled".equals(text17) ? NotificationHud.ToggleState.OFF : NotificationHud.ToggleState.NONE);
   }

   private static String iconFor(String text18, NotificationHud.Severity severity6) {
      if (toggleStateOf(text18) != NotificationHud.ToggleState.NONE) {
         return "power";
      } else {
         return switch (severity6) {
            case INFO, WARNING -> "bell";
            case DANGER -> "x";
            case SUCCESS -> "badge-check";
         };
      }
   }

   private static int accentFor(String text19, NotificationHud.Severity severity7) {
      NotificationHud.ToggleState toggleState = toggleStateOf(text19);
      if (toggleState != NotificationHud.ToggleState.NONE) {
         return toggleState == NotificationHud.ToggleState.INSTANCE ? GuiTheme.intValue : -6908266;
      } else {
         return switch (severity7) {
            case INFO, SUCCESS -> GuiTheme.intValue;
            case WARNING -> -996986;
            case DANGER -> -6908266;
         };
      }
   }

   public static void drawPreview(DrawContext context3, int i20, int i21) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      int i22 = toastWidth("Enabled", "Kill Aura");
      drawToast(context3, anchorX(i20, client3.getWindow().getScaledWidth(), i22), i21, i22, "Enabled", "Kill Aura", NotificationHud.Severity.INFO, 1.0);
   }

   private static void drawToast(DrawContext context4, int i23, int i24, int i25, String text20, String text21, NotificationHud.Severity severity8, double d3) {
      GuiTextureDrawing.fillRounded(context4, i23, i24, i25, 30.0F, 10.0F, ColorMath.fade(-603321844, d3));
      HudWidgets.drawIcon(context4, iconFor(text20, severity8), i23 + 12, i24 + 7, 16, ColorMath.fade(accentFor(text20, severity8), d3));
      HudWidgets.drawIcon(context4, "chevron-right", i23 + 30, i24 + 5, 20, ColorMath.fade(-5592406, d3 * 0.58));
      int i26 = i25 - 52 - 14;
      if (text20.isBlank()) {
         HudWidgets.drawTextSized(context4, HudWidgets.ellipsize(text21, i26, 12.0), i23 + 52, i24 + 9.0, 12.0, ColorMath.fade(-1, d3));
      } else {
         String text22 = HudWidgets.ellipsize(text20, i26, 12.0);
         HudWidgets.drawTextSized(context4, text22, i23 + 52, i24 + 9.0, 12.0, ColorMath.fade(-1, d3));
         if (!text21.isBlank()) {
            int i27 = HudWidgets.textWidthAt(text22, 12.0) + 5;
            HudWidgets.drawTextSized(
               context4, HudWidgets.ellipsize(text21, i26 - i27, 12.0), i23 + 52 + i27, i24 + 9.0, 12.0, ColorMath.fade(GuiTheme.intValue, d3)
            );
         }
      }
   }

   public static enum Severity {
      INFO,
      WARNING,
      DANGER,
      SUCCESS;
   }

   private static final class State {
      final String text;
      final String text2;
      final NotificationHud.Severity severity;
      final long longValue;
      long longValue2 = System.nanoTime();
      boolean flag;
      final AnimatedValue animatedValue = new AnimatedValue(0.0);
      final AnimatedValue z = new AnimatedValue(0.0);
      final AnimatedValue animatedValue2 = new AnimatedValue(0.0);

      State(String text23, String text24, NotificationHud.Severity severity9, long l3) {
         this.text = text23 == null ? "" : text23;
         this.text2 = text24 == null ? "" : text24;
         this.severity = severity9;
         this.longValue = l3;
      }

      long age() {
         return (System.nanoTime() - this.longValue2) / 1000000L;
      }

      void register() {
         this.longValue2 = Math.min(this.longValue2, System.nanoTime() - this.longValue * 1000000L);
      }
   }

   private static enum ToggleState {
      NONE,
      INSTANCE,
      OFF;
   }
}
