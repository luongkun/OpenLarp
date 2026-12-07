package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.GuiTheme;
import com.larpclient.HudRenderer;
import com.larpclient.RoundedShapePipeline;
import java.util.ArrayDeque;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.entity.Entity;
import net.minecraft.util.Identifier;

public final class ClickPulse extends Module {
   private static final int z = 12;
   private static ClickPulse clickPulse;
   private final ModeSetting trigger = this.addSetting(new ModeSetting("Trigger", "Which clicks start a pulse", "Both", "Both", "Left", "Right", "On Hit"));
   private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Final ring radius", 14.0, 6.0, 40.0, 1.0));
   private final NumberSetting duration = this.addSetting(new NumberSetting("Duration", "Milliseconds until the ring fades out", 350.0, 120.0, 1000.0, 10.0));
   private final NumberSetting thickness = this.addSetting(new NumberSetting("Thickness", "Ring width in screen pixels", 2.0, 2.0, 8.0, 2.0));
   private final BooleanSetting themeColor = this.addSetting(new BooleanSetting("Theme Color", "Follow the interface accent color", true));
   private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Ring color and opacity", -1));
   private final ArrayDeque<Long> longs = new ArrayDeque<>();

   public ClickPulse() {
      super("Click Pulse", "A ring pulses out of the crosshair when you click", Category.RENDER, -1);
      clickPulse = this;
      this.color.visibleWhen(() -> !this.themeColor.getValue());
      this.trigger.onChanged(arg -> {
         this.longs.clear();
         ClientLog.info("ClickPulse", "Trigger selected: {}", arg);
      });
      HudElementRegistry.addLast(
         Identifier.of("larp-client", "clickpulse"),
         (arg, arg2) -> {
            if (!this.longs.isEmpty()) {
               MinecraftClient client2 = getMc();
               HudRenderer.beginFrame(arg);
               if (this.isOperational()
                  && this.isInGame()
                  && !client2.options.hudHidden
                  && client2.options.getPerspective().isFirstPerson()
                  && (client2.currentScreen == null || client2.currentScreen.getClass() == ChatScreen.class)) {
                  int i = client2.getWindow().getScaledWidth();
                  int i2 = client2.getWindow().getScaledHeight();
                  HudRenderer.Widget widget = HudRenderer.byId("crosshair");
                  if (CustomCrosshair.isActive() && !widget.isChatOpen()) {
                     widget.setSize(i, i2);
                     widget.beginTransform(arg, widget.x(i), widget.y(i2));

                     try {
                        this.render(arg, widget.x(i) + widget.intValue / 2, widget.y(i2) + widget.y / 2);
                     } finally {
                        widget.endTransform(arg);
                     }
                  } else {
                     this.render(arg, (i - 15) / 2 + 7.5, (i2 - 15) / 2 + 7.5);
                  }
               } else {
                  this.longs.clear();
               }
            }
         }
      );
   }

   public static ClickPulse getClickPulse() {
      return clickPulse;
   }

   @Override
   public void onEnable() {
      this.longs.clear();
   }

   @Override
   public void onDisable() {
      this.longs.clear();
   }

   public static void onMouse(int i3) {
      if (clickPulse != null && clickPulse.isEnabled()) {
         ClickPulse clickPulse2 = clickPulse;
         if (clickPulse2 != null && i3 <= 1 && !clickPulse2.trigger.is("On Hit") && (!clickPulse2.trigger.is("Left") || i3 == 0) && (!clickPulse2.trigger.is("Right") || i3 == 1)) {
            clickPulse2.pulse();
         }
      }
   }

   public void onHit(Entity entity2) {
      if (this.isEnabled() && entity2 != null && this.trigger.is("On Hit")) {
         this.pulse();
      }
   }

   private void pulse() {
      if (this.isOperational() && getMc().player != null && getMc().currentScreen == null) {
         if (this.longs.size() >= 12) {
            this.longs.removeFirst();
         }

         this.longs.addLast(System.nanoTime());
      }
   }

   private int color() {
      return this.themeColor.getValue() ? GuiTheme.intValue | 0xFF000000 : this.color.getValue();
   }

   private void render(DrawContext context, double d, double d2) {
      long l = System.nanoTime();
      double d3 = this.duration.getValue() * 1000000.0;

      while (!this.longs.isEmpty() && l - this.longs.peekFirst() >= d3) {
         this.longs.removeFirst();
      }

      int i4 = this.color();
      int i5 = i4 >>> 24;
      if (!this.longs.isEmpty() && i5 != 0) {
         double d4 = Math.hypot(context.getMatrices().m00(), context.getMatrices().m01()) * getMc().getWindow().getScaleFactor();
         int i6 = Math.max(1, this.thickness.getValue().intValue() / 2);
         double d5 = 3.0 * d4;
         double d6 = this.size.getValue() * d4;
         context.getMatrices().pushMatrix();

         try {
            context.getMatrices().translate((float)d, (float)d2);
            context.getMatrices().scale((float)(1.0 / d4));

            for (long l2 : this.longs) {
               double d7 = Math.clamp((l - l2) / d3, 0.0, 1.0);
               double d8 = 1.0 - Math.pow(1.0 - d7, 3.0);
               int i7 = (int)Math.round(i5 * (1.0 - d7) * (1.0 - d7));
               if (i7 > 0) {
                  int i8 = i7 << 24 | i4 & 16777215;
                  int i9 = (int)Math.round(d5 + (d6 - d5) * d8);

                  for (int i10 = 0; i10 < i6; i10++) {
                     int i11 = i9 - i10 * 2;
                     if (i11 < 2) {
                        break;
                     }

                     RoundedShapePipeline.drawRoundedFill(context, -i11, -i11, 2 * i11, 2 * i11, i11, i8);
                  }
               }
            }
         } finally {
            context.getMatrices().popMatrix();
         }
      }
   }
}
