package com.larpclient;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.input.KeyInput;

public final class MenuAtmospherePanel extends WorkspacePanel {
   private final AtmosphereCycler atmosphereCycler;
   private final AnimatedValue animatedValue2;
   private final AnimatedValue[] animatedValues = new AnimatedValue[]{new AnimatedValue(0.0), new AnimatedValue(0.0), new AnimatedValue(0.0)};
   private final double[] doubles = new double[3];
   private String text = "";
   private long x;
   private long longValue2;
   private MenuCardWidget menuCardWidget;
   private MenuCardWidget menuCardWidget2;
   private MenuCardWidget menuCardWidget3;
   private AtmosphereMenuLayout atmosphereMenuLayout;
   private final MenuCardWidget[] menuCardWidgets = new MenuCardWidget[3];

   public MenuAtmospherePanel(Screen screen2) {
      super("Menu atmosphere", screen2);
      this.atmosphereCycler = new AtmosphereCycler(LarpClient.getInstance().getProfileManager().getX().menuAtmosphere);
      this.animatedValue2 = new AnimatedValue(this.atmosphereCycler.current().ordinal());
   }

   @Override
   public MenuAtmosphere atmosphere() {
      return this.atmosphereCycler.current();
   }

   @Override
   protected void init() {
      this.clearWidgets();
      this.atmosphereMenuLayout = AtmosphereMenuLayout.calculate(this.width, this.height);
      this.setScroll(this.atmosphereMenuLayout.width(), this.atmosphereMenuLayout.height());
      this.longValue2 = System.nanoTime();

      for (int i = 0; i < this.menuCardWidgets.length; i++) {
         int i2 = i;
         MenuAtmosphere menuAtmosphere2 = MenuAtmosphere.values()[i];
         MenuLayout.Rect rect = this.atmosphereMenuLayout.card(i);
         MenuCardWidget menuCardWidget4 = this.menuCardWidgets[i] = this.card(menuAtmosphere2.text, () -> this.atmosphereCycler.select(i2), rect.x(), rect.y(), rect.width());
         menuCardWidget4.intValue3 = rect.height();
         menuCardWidget4.z = true;
         menuCardWidget4.consumer = arg2 -> this.drawPreview(arg2, i2, menuAtmosphere2);
      }

      this.menuCardWidget = this.card("‹", () -> this.atmosphereCycler.cycle(-1), this.intValue + 16, this.atmosphereMenuLayout.statusY() - 3, 24);
      this.menuCardWidget2 = this.card(
         "›", () -> this.atmosphereCycler.cycle(1), this.intValue + this.intValue3 - 40, this.atmosphereMenuLayout.statusY() - 3, 24
      );
      this.menuCardWidget.intValue3 = this.menuCardWidget2.intValue3 = 20;
      this.menuCardWidget3 = this.card("", this::toggleMotion, this.atmosphereMenuLayout.motion());
      this.card("Back", this::close, this.atmosphereMenuLayout.back());
      this.card("Apply", this::applyAtmosphere, this.atmosphereMenuLayout.apply());
      this.menuCardWidget3.consumer = arg -> TextDrawing.drawCentered(
         arg,
         TextDrawing.truncate("Motion: " + (this.isMotionEnabled() ? "On" : "Reduced"), this.menuCardWidget3.intValue2 - 12),
         this.menuCardWidget3.intValue + this.menuCardWidget3.intValue2 / 2,
         this.menuCardWidget3.x + 8,
         ColorMath.fade(GuiTheme.intValue6, this.menuCardWidget3.doubleValue2)
      );
   }

   private MenuCardWidget card(String text2, Runnable task, MenuLayout.Rect rect2) {
      MenuCardWidget menuCardWidget5 = this.card(text2, task, rect2.x(), rect2.y(), rect2.width());
      menuCardWidget5.z = true;
      return menuCardWidget5;
   }

   private boolean isMotionEnabled() {
      return LarpClient.getInstance().getProfileManager().getX().flag;
   }

   private void toggleMotion() {
      ProfileManager profileManager = LarpClient.getInstance().getProfileManager();
      ClientPreferences clientPreferences = profileManager.getX();
      clientPreferences.flag = !clientPreferences.flag;
      if (!profileManager.savePreferencesNow()) {
         clientPreferences.flag = !clientPreferences.flag;
         this.text = "Could not save motion preference.";
      }
   }

   private void drawPreview(DrawContext context, int i3, MenuAtmosphere menuAtmosphere3) {
      MenuCardWidget menuCardWidget6 = this.menuCardWidgets[i3];
      double d = this.isMotionEnabled() ? this.animatedValues[i3].value(menuCardWidget6.flag4 ? 1.0 : 0.0, 280) : (menuCardWidget6.flag4 ? 1.0 : 0.0);
      int i4 = menuCardWidget6.intValue3 - 28;
      MenuNebulaRenderer.drawAtmosphere(context, menuAtmosphere3, menuCardWidget6.intValue + 3, menuCardWidget6.x + 3, menuCardWidget6.intValue2 - 6, i4, menuCardWidget6.doubleValue2, false);
      TextDrawing.drawCentered(
         context,
         TextDrawing.truncate(menuAtmosphere3.text, menuCardWidget6.intValue2 - 12),
         menuCardWidget6.intValue + menuCardWidget6.intValue2 / 2,
         menuCardWidget6.x + menuCardWidget6.intValue3 - 17,
         ColorMath.fade(GuiTheme.intValue6, menuCardWidget6.doubleValue2)
      );
      if (menuAtmosphere3 == this.atmosphereCycler.getInitial() && i4 >= 24) {
         GuiDrawing.fillRounded(context, menuCardWidget6.intValue + 7, menuCardWidget6.x + 7, 38, 16, 3, ColorMath.fade(-535485155, menuCardWidget6.doubleValue2));
         TextDrawing.drawText(context, "Saved", menuCardWidget6.intValue + 12, menuCardWidget6.x + 11, ColorMath.fade(-7873104, menuCardWidget6.doubleValue2));
      }

      if (d > 0.01) {
         int i5 = Math.max(1, (int)((menuCardWidget6.intValue2 - 16) * d));
         GuiDrawing.fillRounded(
            context,
            menuCardWidget6.intValue + (menuCardWidget6.intValue2 - i5) / 2,
            menuCardWidget6.x + menuCardWidget6.intValue3 - 3,
            i5,
            2,
            1,
            ColorMath.fade(GuiTheme.intValue, d * menuCardWidget6.doubleValue2)
         );
      }
   }

   private void applyAtmosphere() {
      ProfileManager profileManager2 = LarpClient.getInstance().getProfileManager();
      ClientPreferences clientPreferences2 = profileManager2.getX();
      MenuAtmosphere menuAtmosphere4 = clientPreferences2.menuAtmosphere;
      boolean flag3 = clientPreferences2.flag4;
      clientPreferences2.menuAtmosphere = this.atmosphereCycler.getSelected();
      clientPreferences2.flag4 = false;
      if (!profileManager2.savePreferencesNow()) {
         clientPreferences2.menuAtmosphere = menuAtmosphere4;
         clientPreferences2.flag4 = flag3;
         this.text = "Could not save background.";
      } else {
         ClientLog.info("Menu", "Applied atmosphere {}", clientPreferences2.menuAtmosphere.text);
         this.close();
      }
   }

   @Override
   public void render(DrawContext context2, int i6, int i7, float f) {
      this.beginScroll(context2);
      i7 = this.toContentInt(i7);

      try {
         boolean flag5 = this.isMotionEnabled();
         double d2 = (System.nanoTime() - this.longValue2) / 1000000.0;
         double d3 = this.getScroll();
         TextDrawing.drawCentered(context2, "Menu atmosphere", this.width / 2, this.intValue2 + 16, ColorMath.fade(GuiTheme.intValue6, d3));
         if (this.intValue4 >= 220) {
            TextDrawing.drawCentered(context2, "Preview a scene, then apply it.", this.width / 2, this.intValue2 + 35, ColorMath.fade(GuiTheme.intValue7, d3));
         }

         for (int i8 = 0; i8 < this.menuCardWidgets.length; i8++) {
            MenuCardWidget menuCardWidget7 = this.menuCardWidgets[i8];
            this.doubles[i8] = MenuPopupAnimation.progress(d2, 60 + i8 * 65, 380.0, flag5);
            menuCardWidget7.flag4 = i8 == this.atmosphereCycler.current().ordinal();
            menuCardWidget7.doubleValue = (1.0 - this.doubles[i8]) * 7.0;
            menuCardWidget7.flag2 = !this.isScrolling() && this.doubles[i8] > 0.85;
         }

         this.menuCardWidget.flag2 = !this.isScrolling() && this.atmosphereCycler.current().ordinal() > 0;
         this.menuCardWidget2.flag2 = !this.isScrolling() && this.atmosphereCycler.current().ordinal() < 2;
         String text3 = this.text.isEmpty() ? "Saved: " + this.atmosphereCycler.getInitial().text : this.text;
         TextDrawing.drawCentered(
            context2,
            TextDrawing.truncate(text3, this.intValue3 - 104),
            this.width / 2,
            this.atmosphereMenuLayout.statusY(),
            ColorMath.fade(this.text.isEmpty() ? GuiTheme.intValue7 : -24915, d3)
         );
         double d4 = flag5 ? this.animatedValue2.value(this.atmosphereCycler.current().ordinal(), 320) : this.atmosphereCycler.current().ordinal();

         for (int i9 = 0; i9 < 3; i9++) {
            GuiTextureDrawing.fillRect(
               context2, this.width / 2 + (i9 - 1) * 10, this.atmosphereMenuLayout.statusY() + 16, 1, ColorMath.fade(GuiTheme.intValue10, d3)
            );
         }

         GuiTextureDrawing.fillRect(
            context2, this.width / 2 + (int)Math.round((d4 - 1.0) * 10.0), this.atmosphereMenuLayout.statusY() + 16, 2, ColorMath.fade(GuiTheme.intValue, d3)
         );
         this.drawControls(context2, i6, i7);
      } finally {
         this.endScroll(context2);
      }
   }

   @Override
   protected void drawControls(DrawContext context3, int i10, int i11) {
      for (GuiWidget guiWidget : this.guiWidgets) {
         MenuCardWidget menuCardWidget8 = (MenuCardWidget)guiWidget;
         double d5 = 1.0;

         for (int i12 = 0; i12 < this.menuCardWidgets.length; i12++) {
            if (menuCardWidget8 == this.menuCardWidgets[i12]) {
               d5 = this.doubles[i12];
            }
         }

         menuCardWidget8.doubleValue2 = this.getScroll() * d5;
         if (this.isScrolling()) {
            menuCardWidget8.flag2 = false;
         }

         menuCardWidget8.render(context3, i10, i11);
      }
   }

   @Override
   public boolean mouseScrolled(double d6, double d7, double d8, double d9) {
      if (!this.isScrolling() && !(this.getScroll() <= 0.15)) {
         long l = System.nanoTime();
         if (d9 != 0.0 && l - this.x >= 150000000L) {
            this.x = l;
            this.atmosphereCycler.cycle(d9 > 0.0 ? -1 : 1);
         }

         return true;
      } else {
         return true;
      }
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      if (this.isScrolling() || this.getScroll() <= 0.15) {
         return true;
      } else if (keyInput.key() != 263 && keyInput.key() != 262) {
         return super.keyPressed(keyInput);
      } else {
         this.atmosphereCycler.cycle(keyInput.key() == 263 ? -1 : 1);
         return true;
      }
   }
}
