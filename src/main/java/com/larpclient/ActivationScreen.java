package com.larpclient;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.TitleScreen;
import net.minecraft.client.gui.widget.ButtonWidget;
import net.minecraft.client.gui.widget.TextFieldWidget;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

public class ActivationScreen extends Screen {
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "textures/gui/logo.png");
   private final Screen screen;
   private final ClientWorld clientWorld;
   private String text = "";
   private String text2 = "";
   private boolean flag;
   private TextFieldWidget textFieldWidget;
   private ButtonWidget buttonWidget;
   private ButtonWidget buttonWidget2;
   private ButtonWidget buttonWidget3;
   private final AccountPopupController accountPopupController = new AccountPopupController(this);
   private int intValue;
   private int z;
   private int intValue2;
   private int intValue3;
   private int intValue4;
   private int intValue5;

   public ActivationScreen() {
      this(null);
   }

   public ActivationScreen(Screen screen2) {
      super(Text.literal("Larp Client"));
      this.screen = screen2;
      this.clientWorld = MinecraftClient.getInstance().world;
      this.text2 = SessionManager.statusText();
      String text3 = SessionManager.lastError();
      if (text3 != null) {
         this.text = text3;
      }
   }

   @Override
   protected void init() {
      this.onAuthenticated();
   }

   @Override
   public void render(DrawContext context, int i, int i2, float f) {
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      return false;
   }

   private void close2() {
   }

   @Override
   public void tick() {
      this.onAuthenticated();
   }

   static ActivationScreen.Origin originOf(Object obj, Object obj2, boolean flag2) {
      if (flag2 && obj == obj2) {
         return ActivationScreen.Origin.WORKSPACE;
      } else {
         return obj2 != null ? ActivationScreen.Origin.GAMEPLAY : ActivationScreen.Origin.TITLE;
      }
   }

   private void onAuthenticated() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (SessionManager.isAuthorized() && client2.currentScreen == this) {
         ActivationScreen.Origin origin = originOf(this.clientWorld, client2.world, this.screen != null);
         ClientLog.info("Auth", "Authentication complete; returning to {}", origin);

         client2.setScreen((Screen)(switch (origin) {
            case WORKSPACE -> this.screen;
            case GAMEPLAY -> null;
            case TITLE -> new TitleScreen();
         }));
      }
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public boolean mouseClicked(Click click, boolean flag3) {
      return this.accountPopupController.mouseClicked(click) || super.mouseClicked(click, flag3);
   }

   @Override
   public boolean mouseScrolled(double d, double d2, double d3, double d4) {
      return this.accountPopupController.isInsidePanel(d, d2, d4) || super.mouseScrolled(d, d2, d3, d4);
   }

   @Override
   public boolean mouseDragged(Click click2, double d5, double d6) {
      return this.accountPopupController.isOpen() || super.mouseDragged(click2, d5, d6);
   }

   @Override
   public boolean mouseReleased(Click click3) {
      return this.accountPopupController.isOpen() || super.mouseReleased(click3);
   }

   @Override
   public boolean charTyped(CharInput charInput) {
      return this.accountPopupController.charTyped(charInput) || super.charTyped(charInput);
   }

   @Override
   public void removed() {
      this.accountPopupController.close();
      super.removed();
   }

   public static enum Origin {
      WORKSPACE,
      GAMEPLAY,
      TITLE;
   }
}
