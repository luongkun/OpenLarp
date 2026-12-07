package com.larpclient.module;

import com.google.gson.JsonObject;
import com.larpclient.ClientLog;
import com.larpclient.CrosshairDrawingCodec;
import com.larpclient.CrosshairPreview;
import com.larpclient.CrosshairSettings;
import com.larpclient.CrosshairShape;
import com.larpclient.GuiTheme;
import com.larpclient.HudEditorScreen;
import com.larpclient.HudLayoutMath;
import com.larpclient.HudRenderer;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.util.Identifier;

public final class CustomCrosshair extends Module {
   public static final String TEXT = "Tung Tung";
   private static final Map<String, String> y = Map.of("6-7", "67", "Custom Image", "Tung Tung");
   private static CustomCrosshair customCrosshair;
   private final ModeSetting style = this.addSetting(
      new ModeSetting(
         "Style", "Crosshair geometry", "Star of David", Stream.concat(CrosshairShape.STRINGS.stream(), Stream.of("Tung Tung")).toArray(String[]::new)
      ) {
         @Override
         public boolean acceptsValue(String text2) {
            return CustomCrosshair.y.containsKey(text2) || super.acceptsValue(text2);
         }

         @Override
         public void setValue(String text2) {
            super.setValue(CustomCrosshair.y.getOrDefault(text2, text2));
         }
      }
   );
   private final TextSetting drawing = this.addSetting(new TextSetting("Drawing", "Cells of the drawn crosshair", CrosshairDrawingCodec.INSTANCE2.encode()));
   private final NumberSetting size = this.addSetting(new NumberSetting("Size", "Shape radius; half the image width", 7.0, 2.0, 24.0, 1.0));
   private final NumberSetting thickness = this.addSetting(new NumberSetting("Thickness", "Line width", 1.0, 1.0, 5.0, 1.0));
   private final BooleanSetting themeColor = this.addSetting(new BooleanSetting("Theme Color", "Follow the interface accent color", true));
   private final ColorSetting color = this.addSetting(new ColorSetting("Color", "Crosshair color and opacity", -16737281));
   private final BooleanSetting outline = this.addSetting(new BooleanSetting("Outline", "Thin dark contour for bright and dark scenery", false));
   private final BooleanSetting spin = this.addSetting(new BooleanSetting("Spin", "Continuously rotate the crosshair", true));
   private final NumberSetting spinSpeed = this.addSetting(new NumberSetting("Spin Speed", "Degrees per second", 180.0, 30.0, 720.0, 15.0));
   private final BooleanSetting clickSpin = this.addSetting(new BooleanSetting("Click Spin", "Turn a quarter on each left click", false));
   private final NumberSetting clickSpinTime = this.addSetting(
      new NumberSetting("Click Spin Time", "Milliseconds per quarter turn", 350.0, 100.0, 1000.0, 25.0)
   );
   private double doubleValue;
   private long longValue;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private long longValue2;
   private CrosshairSettings.Snapshot snapshot;
   private String text;
   private CrosshairDrawingCodec crosshairDrawingCodec = CrosshairDrawingCodec.INSTANCE2;

   public CustomCrosshair() {
      super("CustomCrosshair", "Customize your crosshair", Category.RENDER, -1);
      customCrosshair = this;
      this.spinSpeed.visibleWhen(this.spin::getValue);
      this.color.visibleWhen(() -> !this.themeColor.getValue());
      this.clickSpinTime.visibleWhen(this.clickSpin::getValue);
      this.thickness.visibleWhen(() -> CrosshairShape.contains(this.style.getValue()));
      this.outline.visibleWhen(() -> !this.style.is("Tung Tung"));
      this.drawing.visibleWhen(() -> false);
      this.style.onChanged(arg -> ClientLog.info("Crosshair", "Style selected: {}", arg));
      this.spin.onChanged(arg -> ClientLog.info("Crosshair", "Spin {}", arg ? "enabled" : "disabled"));
      this.clickSpin.onChanged(arg2 -> {
         this.resetAnimation();
         ClientLog.info("Crosshair", "Click Spin {}", arg2 ? "enabled" : "disabled");
      });
      HudElementRegistry.addLast(
         Identifier.of("larp-client", "customcrosshair"),
         (arg2, arg3) -> {
            MinecraftClient client2 = getMc();
            HudRenderer.beginFrame(arg2);
            if (this.isOperational()
               && this.isInGame()
               && !client2.options.hudHidden
               && client2.options.getPerspective().isFirstPerson()
               && (
                  client2.currentScreen == null
                     || client2.currentScreen.getClass() == ChatScreen.class
                     || client2.currentScreen instanceof HudEditorScreen hudEditorScreen && hudEditorScreen.isDirty()
               )) {
               HudRenderer.Widget widget = HudRenderer.byId("crosshair");
               if (!widget.isChatOpen()) {
                  widget.setSize(client2.getWindow().getScaledWidth(), client2.getWindow().getScaledHeight());
                  widget.beginTransform(arg2, widget.x(client2.getWindow().getScaledWidth()), widget.y(client2.getWindow().getScaledHeight()));

                  try {
                     this.renderHud(
                        arg2, widget.x(client2.getWindow().getScaledWidth()) + widget.intValue / 2, widget.y(client2.getWindow().getScaledHeight()) + widget.y / 2
                     );
                  } finally {
                     widget.endTransform(arg2);
                  }
               }
            }
         }
      );
   }

   public static void renderPreview(DrawContext context, int i, int i2) {
      if (customCrosshair != null) {
         customCrosshair.render(context, i, i2, true);
      }
   }

   public static int size() {
      return customCrosshair == null ? 10 : customCrosshair.sizeOf(customCrosshair.style.is("Tung Tung") ? customCrosshair.snapshot : null);
   }

   private int sizeOf(CrosshairSettings.Snapshot snapshot2) {
      int i3 = this.size.getValue().intValue();
      return snapshot2 != null
         ? CrosshairPreview.textureSize(snapshot2, i3, this.spin.getValue() || this.clickSpin.getValue())
         : CrosshairShape.textureSize(this.style.getValue(), i3, this.thickness.getValue().intValue(), this.outline.getValue());
   }

   public List<Setting<?>> shapeSettings() {
      return List.of(this.style, this.drawing, this.size, this.thickness);
   }

   public List<Setting<?>> styleSettings() {
      return List.of(this.themeColor, this.color, this.outline, this.spin, this.spinSpeed, this.clickSpin, this.clickSpinTime);
   }

   public boolean isStyle() {
      return this.style.is("Tung Tung");
   }

   public boolean isStyle2() {
      return this.style.is("Draw Your Own");
   }

   public CrosshairDrawingCodec getCrosshairDrawingCodec() {
      String text3 = this.drawing.getValue();
      if (!text3.equals(this.text)) {
         this.text = text3;

         try {
            this.crosshairDrawingCodec = CrosshairDrawingCodec.parse(text3);
         } catch (IllegalArgumentException e) {
            this.crosshairDrawingCodec = CrosshairDrawingCodec.INSTANCE2;
            ClientLog.warn("Crosshair", "Saved drawing is unreadable ({}); showing the default until it is edited", e.getMessage());
         }
      }

      return this.crosshairDrawingCodec;
   }

   public void toggleCell(int i4, int i5, boolean flag) {
      CrosshairDrawingCodec crosshairDrawingCodec2 = this.getCrosshairDrawingCodec().withCell(i4, i5, flag);
      if (crosshairDrawingCodec2 != this.crosshairDrawingCodec) {
         this.drawing.setText(crosshairDrawingCodec2.encode());
      }
   }

   public void clearDrawing() {
      this.drawing.setText(CrosshairDrawingCodec.INSTANCE.encode());
      ClientLog.info("Crosshair", "Drawing cleared");
   }

   public static void migrate(JsonObject json) {
      if (!json.has("Theme Color") && json.has("Color")) {
         try {
            int i6 = (int)((long)json.get("Color").getAsDouble());
            json.addProperty("Theme Color", i6 == -1381654 || i6 == GuiTheme.intValue);
         } catch (RuntimeException e2) {
         }
      }
   }

   private int color() {
      return this.themeColor.getValue() ? GuiTheme.intValue | 0xFF000000 : this.color.getValue();
   }

   public int opaqueColor() {
      return this.color() | 0xFF000000;
   }

   @Override
   public void onEnable() {
      this.doubleValue = 0.0;
      this.resetAnimation();
   }

   @Override
   public void onDisable() {
      this.doubleValue = 0.0;
      this.resetAnimation();
      this.snapshot = null;
      CrosshairSettings.releaseTextures();
   }

   public static void onClick(int i7) {
      if (customCrosshair != null && customCrosshair.isEnabled()) {
         CustomCrosshair customCrosshair2 = customCrosshair;
         if (i7 == 0 && customCrosshair2 != null && customCrosshair2.isOperational() && customCrosshair2.clickSpin.getValue() && getMc().player != null && getMc().currentScreen == null) {
            customCrosshair2.animate(System.nanoTime());
         }
      }
   }

   private void resetAnimation() {
      this.doubleValue2 = this.doubleValue3 = this.doubleValue4 = 0.0;
      this.longValue2 = 0L;
   }

   private void animate(long l) {
      double d = this.clickSpinTime.getValue() / 1000.0;
      double d2 = this.longValue2 == 0L ? 1.0 : Math.clamp((l - this.longValue2) / 1.0E9 / d, 0.0, 1.0);
      double d3 = this.recoilCurve(d2);
      double d4 = this.bloomCurve(d2);
      double d5 = Math.floor(d3 / (Math.PI * 2)) * 2.0 * Math.PI;
      this.doubleValue2 = d3 - d5;
      this.doubleValue3 = this.doubleValue3 - d5 + (Math.PI / 2);
      this.doubleValue4 = d4;
      this.longValue2 = l;
   }

   private double recoilCurve(double d6) {
      double d7 = this.clickSpinTime.getValue() / 1000.0;
      double d8 = d6 * d6;
      double d9 = d8 * d6;
      return (2.0 * d9 - 3.0 * d8 + 1.0) * this.doubleValue2
         + (d9 - 2.0 * d8 + d6) * this.doubleValue4 * d7
         + (3.0 * d8 - 2.0 * d9) * this.doubleValue3;
   }

   private double bloomCurve(double d10) {
      double d11 = this.clickSpinTime.getValue() / 1000.0;
      double d12 = d10 * d10;
      return (
            (6.0 * d12 - 6.0 * d10) * this.doubleValue2
               + (3.0 * d12 - 4.0 * d10 + 1.0) * this.doubleValue4 * d11
               + (6.0 * d10 - 6.0 * d12) * this.doubleValue3
         )
         / d11;
   }

   private double recoil() {
      if (this.clickSpin.getValue() && this.longValue2 != 0L) {
         double d13 = Math.clamp((System.nanoTime() - this.longValue2) / 1.0E9 / (this.clickSpinTime.getValue() / 1000.0), 0.0, 1.0);
         return this.recoilCurve(d13);
      } else {
         return this.doubleValue3;
      }
   }

   private double spinAngle() {
      long l2 = System.nanoTime();
      if (!this.spin.getValue()) {
         this.doubleValue = 0.0;
         this.longValue = l2;
         return 0.0;
      } else {
         double d14 = Math.clamp((l2 - this.longValue) / 1.0E9, 0.0, 0.1);
         this.longValue = l2;
         this.doubleValue = (this.doubleValue + d14 * Math.toRadians(this.spinSpeed.getValue())) % (Math.PI * 2);
         return this.doubleValue;
      }
   }

   private void renderHud(DrawContext context2, int i8, int i9) {
      this.render(context2, i8, i9, false);
   }

   private void render(DrawContext context3, int i10, int i11, boolean flag2) {
      MinecraftClient client3 = getMc();
      int i12 = this.size.getValue().intValue();
      int i13 = this.thickness.getValue().intValue();
      int i14 = this.color();
      CrosshairSettings.Snapshot snapshot3 = null;
      if (this.style.is("Tung Tung")) {
         double d15 = Math.hypot(context3.getMatrices().m00(), context3.getMatrices().m01()) * client3.getWindow().getScaleFactor();
         snapshot3 = CrosshairSettings.prepare((int)Math.ceil(2 * i12 * d15), flag2);
      }

      if (!flag2) {
         this.snapshot = snapshot3;
      }

      if (!flag2 && i14 >>> 24 != 0) {
         HudRenderer.Widget widget2 = HudRenderer.byId("crosshair");
         int i15 = this.sizeOf(snapshot3);
         HudRenderer.recordBounds(
            widget2,
            new HudLayoutMath.Rect(
               widget2.x(client3.getWindow().getScaledWidth()) + (int)Math.floor((widget2.intValue / 2.0 - i15) * widget2.effectiveScale()),
               widget2.y(client3.getWindow().getScaledHeight()) + (int)Math.floor((widget2.y / 2.0 - i15) * widget2.effectiveScale()),
               (int)Math.ceil(2 * i15 * widget2.effectiveScale()),
               (int)Math.ceil(2 * i15 * widget2.effectiveScale())
            )
         );
      }

      double d16 = this.spinAngle() + this.recoil();
      if (snapshot3 != null) {
         CrosshairPreview.drawRotated(context3, i10, i11, snapshot3, i12, i14, d16);
      } else {
         CrosshairPreview.render(
            context3,
            i10,
            i11,
            this.style.is("Tung Tung") ? "Star of David" : this.style.getValue(),
            i12,
            i13,
            this.getCrosshairDrawingCodec(),
            i14,
            this.outline.getValue(),
            d16,
            flag2
         );
      }
   }

   public static boolean isActive() {
      return customCrosshair != null && customCrosshair.isEnabled() ? customCrosshair != null && customCrosshair.isOperational() : false;
   }
}
