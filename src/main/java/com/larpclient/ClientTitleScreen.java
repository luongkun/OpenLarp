package com.larpclient;

import com.larpclient.update.UpdateLayout;
import com.larpclient.update.UpdateRuntime;
import java.util.ArrayList;
import java.util.List;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.Element;
import net.minecraft.client.gui.cursor.StandardCursors;
import net.minecraft.client.gui.navigation.GuiNavigationType;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.multiplayer.MultiplayerScreen;
import net.minecraft.client.gui.screen.option.OptionsScreen;
import net.minecraft.client.gui.screen.world.SelectWorldScreen;
import net.minecraft.client.input.CharInput;
import net.minecraft.client.input.KeyInput;
import net.minecraft.text.OrderedText;
import net.minecraft.text.Text;

public final class ClientTitleScreen extends Screen implements AtmosphereScreen {
   private static final TitleIntroAnimation.Factory FACTORY = new TitleIntroAnimation.Factory();
   private static final TitleAvatarWalk.Factory FACTORY2 = new TitleAvatarWalk.Factory();
   private static final String TEXT = "Larp Client";
   private final TitleIntroAnimation titleIntroAnimation = FACTORY.getTitleIntroAnimation();
   private final List<AnimatedButton> animatedButtons = new ArrayList<>();
   private final List<ClientTitleScreen.Snapshot> snapshots = new ArrayList<>();
   private RootMenuLayout rootMenuLayout;
   private AnimatedButton animatedButton;
   private AnimatedButton animatedButton2;
   private AnimatedButton animatedButton3;
   private AnimatedButton animatedButton4;
   private AnimatedButton animatedButton5;
   private UpdateLayout.Notice notice;
   private boolean flag;
   private boolean flag2;
   private TitleIntroAnimation.Stage stage;
   private final AccountSkinPreview accountSkinPreview = new AccountSkinPreview();
   private final AccountWalkOnAnimation accountWalkOnAnimation = new AccountWalkOnAnimation(FACTORY2.getTitleAvatarWalk());
   private final AccountPopupController accountPopupController = new AccountPopupController(this);

   public ClientTitleScreen() {
      super(Text.literal("Larp Client"));
   }

   public static boolean isIntroEnabled() {
      LarpClient larpClient = LarpClient.getInstance();
      return larpClient == null || larpClient.getProfileManager() == null || larpClient.getProfileManager().getX().flag5;
   }

   @Override
   protected void init() {
      this.rootMenuLayout = RootMenuLayout.calculate(this.width, this.height, TextDrawing.measure("Larp Client", TextDrawing.Font.SEMIBOLD));
      this.buildTitleText();
      this.animatedButtons.clear();
      if (!this.getClientPreferences().flag4) {
         this.titleIntroAnimation.reset();
      }

      this.animatedButton = this.addDrawableChild(
         new AnimatedButton(
            Text.translatable("menu.singleplayer"),
            AnimatedButton.Variant.PRIMARY,
            () -> this.openScreen(new SelectWorldScreen(this)),
            this.rootMenuLayout.navigation(0)
         )
      );
      this.addDrawableChild(
         new AnimatedButton(
            Text.translatable("menu.multiplayer"),
            AnimatedButton.Variant.PRIMARY,
            () -> this.openScreen(new MultiplayerScreen(this)),
            this.rootMenuLayout.navigation(1)
         )
      );
      this.addDrawableChild(
         new AnimatedButton(
            Text.literal("Minecraft Settings"),
            AnimatedButton.Variant.SECONDARY,
            () -> this.openScreen(new OptionsScreen(this, this.client.options)),
            this.rootMenuLayout.navigation(2)
         )
      );
      this.addDrawableChild(
         new AnimatedButton(
            Text.literal("Client"), AnimatedButton.Variant.SECONDARY, () -> this.openScreen(ModuleSearchPanel.open(this)), this.rootMenuLayout.navigation(3)
         )
      );
      this.addDrawableChild(
         new AnimatedButton(Text.translatable("menu.quit"), AnimatedButton.Variant.QUIET, this.client::scheduleStop, this.rootMenuLayout.navigation(4))
      );
      TitleAvatarWalk.Layout layout2 = TitleAvatarWalk.layout(this.rootMenuLayout);
      this.animatedButton3 = this.addDrawableChild(
         new AnimatedButton(
            Text.literal("Switch Microsoft account: " + this.client.getSession().getUsername()),
            AnimatedButton.Variant.SESSION,
            this.accountPopupController::open,
            layout2.visible() ? layout2.name() : this.rootMenuLayout.account()
         )
      );
      this.accountPopupController
         .setRect(
            new MenuLayout.Rect(this.animatedButton3.getX(), this.animatedButton3.getY(), this.animatedButton3.getWidth(), this.animatedButton3.getHeight())
         );
      this.animatedButton3.consumer = arg -> {
         String text2 = TextDrawing.truncateFont(this.client.getSession().getUsername(), this.animatedButton3.getWidth() - 32, TextDrawing.Font.SEMIBOLD);
         int i = TextDrawing.measure(text2, TextDrawing.Font.SEMIBOLD);
         int i2 = this.animatedButton3.getX() + (this.animatedButton3.getWidth() - i - 14) / 2;
         TextDrawing.draw(
            arg, text2, i2, this.animatedButton3.getY() + 4, ColorMath.fade(-1513240, this.animatedButton3.alpha()), TextDrawing.Font.SEMIBOLD
         );
         GuiIcons.drawIcon(
            arg,
            GuiIcons.icon(this.accountPopupController.isOpen() ? "chevron-up" : "chevron-down"),
            i2 + i + 5,
            this.animatedButton3.getY() + 4,
            9,
            ColorMath.fade(-5592406, this.animatedButton3.alpha())
         );
         double d = this.animatedButton3.getHoverProgress();
         AnimatedButton.drawScaledText(
            arg,
            this.animatedButton3.getX() + this.animatedButton3.getWidth() / 2.0F,
            this.animatedButton3.getY() + 17,
            (float)(20.0 + (i + 14 - 20) * d),
            ColorMath.fade(ColorMath.lerpColor(-11447983, -4342339, d), this.animatedButton3.alpha())
         );
      };

      for (Element element : this.children()) {
         if (element instanceof AnimatedButton animatedButton6 && animatedButton6 != this.animatedButton3) {
            this.animatedButtons.add(animatedButton6);
         }
      }

      this.animatedButton2 = this.addDrawableChild(
         new AnimatedButton(
            Text.literal("Press to enter"), AnimatedButton.Variant.PRIMARY, this::startIntro, TitleIntroAnimation.iconRect(this.width, this.height)
         )
      );
      this.notice = UpdateLayout.notice(this.width, this.height);
      this.animatedButton4 = this.addDrawableChild(
         new AnimatedButton(Text.literal("View update"), AnimatedButton.Variant.SECONDARY, () -> UpdateRuntime.open(this), this.notice.open())
      );
      this.animatedButton5 = this.addDrawableChild(
         new AnimatedButton(Text.literal("Later"), AnimatedButton.Variant.QUIET, UpdateRuntime::later, this.notice.later())
      );
      this.layoutButtons();
      ClientLog.debug(
         "Menu", "Text navigation initialized at {}x{}; centered labels, subtle selection markers, direct Minecraft options", this.width, this.height
      );
   }

   @Override
   protected void setInitialFocus() {
      if (!this.titleIntroAnimation.isActive()) {
         if (this.titleIntroAnimation.isWaiting()) {
            this.setInitialFocus(this.animatedButton2);
         } else {
            this.blur();
         }
      } else if (this.client.getNavigationType().isKeyboard()) {
         this.setInitialFocus(this.animatedButton);
      } else {
         this.blur();
      }
   }

   @Override
   public void render(DrawContext context, int i3, int i4, float f) {
      this.getTitleIntroAnimation();
      TitleIntroAnimation.LogoPose logoPose2 = this.titleIntroAnimation.logoPose(this.rootMenuLayout, this.isPanoramaPaused());
      if (this.getClientPreferences().flag10 && this.isPanoramaPaused()) {
         this.drawIcon(context);
      }

      context.createNewRootLayer();
      TitleIntroAnimation.ButtonPose buttonPose2 = this.titleIntroAnimation.buttonPose(this.rootMenuLayout, this.isPanoramaPaused());
      if (buttonPose2.alpha() > 0.0) {
         this.drawTitle(context, buttonPose2);
         context.createNewRootLayer();
      }

      context.getMatrices().pushMatrix();

      try {
         context.getMatrices().translate((float)logoPose2.x(), (float)logoPose2.y());
         context.getMatrices().rotate((float)logoPose2.rotation());
         context.getMatrices().scale((float)(logoPose2.size() / 64.0), (float)(logoPose2.size() / 64.0 * logoPose2.stretch()));
         context.drawTexture(RenderPipelines.GUI_TEXTURED, MenuLogoAssets.getIdentifier(), -32, -32, 0.0F, 0.0F, 64, 64, 64, 64, 64, 64, -855310);
      } finally {
         context.getMatrices().popMatrix();
      }

      TitleIntroAnimation.Transform transform = this.titleIntroAnimation.logoTransform(this.isPanoramaPaused());
      if (!this.titleIntroAnimation.isActive() && transform.alpha() > 0.0) {
         this.drawBrand(
            context,
            this.width / 2.0F,
            (float)(this.height * 0.48 + Math.clamp(this.height * 0.16, 30.0, 86.0) / 2.0 + 14.0),
            Math.min(1.65F, this.rootMenuLayout.brandScale() + 0.15F),
            transform.alpha()
         );
      }

      this.accountWalkOnAnimation
         .render(
            context,
            this.rootMenuLayout,
            this.titleIntroAnimation,
            this.accountSkinPreview,
            i3,
            i4,
            this.isPanoramaPaused(),
            this.getClientPreferences().flag4
         );
      this.layoutAccountButton();
      context.createNewRootLayer();
      this.drawUpdateNotice(context);
      if (!this.accountPopupController.isOpen() && this.isWalkOnEnabled() && this.isOverLogo(i3, i4)) {
         context.setCursor(StandardCursors.POINTING_HAND);
      }

      super.render(
         context,
         !this.accountPopupController.isOpen() && (this.titleIntroAnimation.isActive() || this.titleIntroAnimation.isWaiting()) ? i3 : -1,
         !this.accountPopupController.isOpen() && (this.titleIntroAnimation.isActive() || this.titleIntroAnimation.isWaiting()) ? i4 : -1,
         f
      );
      this.accountPopupController.render(context, i3, i4);
   }

   private void drawUpdateNotice(DrawContext context2) {
      if (this.animatedButton4 != null && this.animatedButton4.visible) {
         UpdateRuntime.noticeShown();
         if (!this.notice.compact()) {
            MenuLayout.Rect rect = this.notice.surface();
            RoundedShapePipeline.fillRounded(context2, rect.x(), rect.y(), rect.width(), rect.height(), 5.0F, -451208421);
            TextDrawing.draw(
               context2, TextDrawing.truncate(UpdateRuntime.noticeTitle(), rect.width() - 16), rect.x() + 8, rect.y() + 9, -2171170, TextDrawing.Font.MEDIUM
            );
            String text3 = UpdateRuntime.noticeDetail();
            TextDrawing.drawText(context2, TextDrawing.truncate(text3, rect.width() - 16), rect.x() + 8, rect.y() + 25, -6513508);
         }
      }
   }

   private void drawBrand(DrawContext context3, float f2, float f3, float f4, double d2) {
      context3.getMatrices().pushMatrix();

      try {
         context3.getMatrices().translate(f2, f3);
         context3.getMatrices().scale(f4, f4);
         TextDrawing.draw(
            context3,
            "Larp Client",
            -TextDrawing.measure("Larp Client", TextDrawing.Font.SEMIBOLD) / 2,
            0,
            ColorMath.fade(-1644826, d2),
            TextDrawing.Font.SEMIBOLD
         );
      } finally {
         context3.getMatrices().popMatrix();
      }
   }

   private void drawTitle(DrawContext context4, TitleIntroAnimation.ButtonPose buttonPose3) {
      MenuLayout.Rect rect2 = this.rootMenuLayout.title();
      float f5 = this.rootMenuLayout.brandScale();
      float f6 = (float)(rect2.y() + (rect2.height() - 9.0F * f5) / 2.0F + buttonPose3.lift());
      int i5 = ColorMath.fade(-1644826, buttonPose3.alpha());
      if (!(buttonPose3.clip() <= buttonPose3.x()) && !this.snapshots.isEmpty()) {
         for (ClientTitleScreen.Snapshot snapshot : this.snapshots) {
            double d3 = buttonPose3.x() + snapshot.x() * f5;
            double d4 = Math.max(1.0F, snapshot.width() * f5);
            double d5 = Math.clamp((d3 + d4 - buttonPose3.clip()) / d4, 0.0, 1.0);
            int i6 = GuiScaleScope.apply(ColorMath.fade(i5, d5 * d5 * (3.0 - 2.0 * d5)));
            if (i6 >>> 24 >= 4) {
               context4.getMatrices().pushMatrix();

               try {
                  context4.getMatrices().translate((float)d3, f6);
                  context4.getMatrices().scale(f5, f5);
                  context4.drawText(this.client.textRenderer, snapshot.text(), 0, 0, i6, false);
               } finally {
                  context4.getMatrices().popMatrix();
               }
            }
         }
      } else {
         context4.getMatrices().pushMatrix();

         try {
            context4.getMatrices().translate((float)buttonPose3.x(), f6);
            context4.getMatrices().scale(f5, f5);
            TextDrawing.draw(context4, "Larp Client", 0, 0, i5, TextDrawing.Font.SEMIBOLD);
         } finally {
            context4.getMatrices().popMatrix();
         }
      }
   }

   private void buildTitleText() {
      this.snapshots.clear();
      TextRenderer textRenderer2 = this.client.textRenderer;
      float[] fs = new float[]{0.0F};
      TextDrawing.styledFont("Larp Client", TextDrawing.Font.SEMIBOLD).asOrderedText().accept((arg2, arg3, arg4) -> {
         OrderedText orderedText = OrderedText.styled(arg4, arg3);
         float f7 = textRenderer2.getTextHandler().getWidth(orderedText);
         this.snapshots.add(new ClientTitleScreen.Snapshot(orderedText, fs[0], f7));
         fs[0] += f7;
         return true;
      });
   }

   private void drawIcon(DrawContext context5) {
      for (int i7 = 0; i7 < 12; i7++) {
         TitleIntroAnimation.IconPose iconPose2 = this.titleIntroAnimation.iconPose(i7, this.rootMenuLayout);
         if (!(iconPose2.alpha() <= 0.0)) {
            context5.getMatrices().pushMatrix();

            try {
               context5.getMatrices().translate((float)iconPose2.x(), (float)iconPose2.y());
               context5.getMatrices().rotate((float)iconPose2.rotation());
               float f8 = (float)(iconPose2.size() / 64.0);
               context5.getMatrices().scale(f8, f8);
               context5.drawTexture(
                  RenderPipelines.GUI_TEXTURED,
                  MenuLogoAssets.getIdentifier(),
                  -32,
                  -32,
                  0.0F,
                  0.0F,
                  64,
                  64,
                  64,
                  64,
                  64,
                  64,
                  ColorMath.withAlpha(-1513240, iconPose2.alpha())
               );
            } finally {
               context5.getMatrices().popMatrix();
            }
         }
      }
   }

   private ClientPreferences getClientPreferences() {
      return LarpClient.getInstance().getProfileManager().getX();
   }

   private void openScreen(Screen screen2) {
      if (screen2 instanceof ClickGuiScreen clickGuiScreen) {
         clickGuiScreen.resetPopup();
      } else if (screen2 instanceof MenuPopupHost menuPopupHost) {
         menuPopupHost.larpOpenMenuPopup();
      } else {
         ClientLog.warn("Menu", "Popup hook unavailable for {}; opening destination directly", screen2.getClass().getSimpleName());
      }

      ClientLog.debug("Menu", "Opening {} with the shared {} ms popup", screen2.getClass().getSimpleName(), 240);
      this.client.setScreen(screen2);
   }

   private boolean isPanoramaPaused() {
      return this.getClientPreferences().flag
         && this.getClientPreferences().speed != WorldTimePreset.Speed.STATIC
         && this.client.options.getPanoramaSpeed().getValue() > 0.0;
   }

   public TitleIntroAnimation getTitleIntroAnimation() {
      this.titleIntroAnimation.retain(arg5 -> net.minecraft.client.util.InputUtil.isKeyPressed(this.client.getWindow(), arg5));
      long l = System.nanoTime();
      int i8 = this.client.getOverlay() == null && this.client.isWindowFocused() ? 1 : 0;
      this.titleIntroAnimation.tick(l, i8 != 0, this.isPanoramaPaused());
      this.layoutButtons();
      if (!this.flag2 && this.client.getOverlay() == null) {
         this.flag2 = true;
         ClientLog.info("Menu", "Launch presentation: {}; Enter, Space or click to enter; another press skips motion", this.titleIntroAnimation.getStage());
      }

      return this.titleIntroAnimation;
   }

   private void layoutButtons() {
      if (this.animatedButton2 != null) {
         this.animatedButton2.visible = !this.titleIntroAnimation.isActive() && this.titleIntroAnimation.titleTransform(this.isPanoramaPaused()).alpha() > 0.0;
         this.animatedButton2.active = this.titleIntroAnimation.isWaiting();
         this.animatedButton2.setTransform(this.titleIntroAnimation.titleTransform(this.isPanoramaPaused()));

         for (int i9 = 0; i9 < this.animatedButtons.size(); i9++) {
            AnimatedButton animatedButton7 = this.animatedButtons.get(i9);
            TitleIntroAnimation.Transform transform2 = this.titleIntroAnimation.buttonTransform(i9);
            animatedButton7.setTransform(transform2);
            animatedButton7.visible = transform2.alpha() > 0.0;
            animatedButton7.active = this.titleIntroAnimation.isActive();
         }

         this.layoutAccountButton();
         if (this.animatedButton4 != null) {
            int i10 = this.titleIntroAnimation.isActive() && UpdateRuntime.notice() ? 1 : 0;
            this.animatedButton4.visible = this.animatedButton4.active = i10 != 0;
            this.animatedButton5.visible = this.animatedButton5.active = i10 != 0 && !this.notice.compact();
            this.animatedButton4.setMessage(Text.literal(this.notice.compact() ? UpdateRuntime.noticeTitle() : UpdateRuntime.noticeAction()));
         }

         if (this.stage != this.titleIntroAnimation.getStage()) {
            TitleIntroAnimation.Stage stage2 = this.stage;
            this.stage = this.titleIntroAnimation.getStage();
            this.setInitialFocus();
            if (this.titleIntroAnimation.isActive()) {
               ClientLog.info("Menu", "Launch reveal settled; native navigation active");
            } else if (this.titleIntroAnimation.isWaiting() && stage2 == TitleIntroAnimation.Stage.RETURN) {
               ClientLog.info("Menu", "Entrance replay reached the welcome pose; waiting for entry");
            }
         }
      }
   }

   private void layoutAccountButton() {
      if (this.animatedButton3 != null) {
         int i11 = this.titleIntroAnimation.isActive()
               && (!TitleAvatarWalk.layout(this.rootMenuLayout).visible() || this.accountWalkOnAnimation.getProgress() == 1.0)
            ? 1
            : 0;
         this.animatedButton3.visible = this.animatedButton3.active = i11 != 0;
         this.animatedButton3.setTransform(TitleIntroAnimation.Transform.REST);
         this.animatedButton3.setMessage(Text.literal("Switch Microsoft account: " + this.client.getSession().getUsername()));
      }
   }

   private void startIntro() {
      this.getTitleIntroAnimation();
      if (this.titleIntroAnimation.canStart(this.isPanoramaPaused())) {
         this.blur();
         this.layoutButtons();
         ClientLog.info(
            "Menu", "Entry accepted; logo anticipation and side arc into the lockup, then the wordmark slides out from behind it while the menu staggers in"
         );
      }
   }

   private boolean isOverLogo(double d6, double d7) {
      MenuLayout.Rect rect3 = this.rootMenuLayout.logo();
      MenuLayout.Rect rect4 = this.rootMenuLayout.title();
      int i12 = Math.min(rect3.x(), rect4.x());
      int i13 = Math.min(rect3.y(), rect4.y());
      int i14 = Math.max(rect3.x() + rect3.width(), rect4.x() + rect4.width());
      int i15 = Math.max(rect3.y() + rect3.height(), rect4.y() + rect4.height());
      return d6 >= i12 && d6 < i14 && d7 >= i13 && d7 < i15;
   }

   private boolean isWalkOnEnabled() {
      return this.titleIntroAnimation.isActive() && this.getClientPreferences().flag4;
   }

   private void openPopup() {
      this.getTitleIntroAnimation();
      if (this.titleIntroAnimation.isActiveOrSkipped(this.isPanoramaPaused())) {
         this.accountPopupController.close();
         this.blur();
         this.accountWalkOnAnimation.reset();
         this.layoutButtons();
         ClientLog.info("Menu", "Logo clicked; rewinding the entrance to the welcome pose ({})", this.isPanoramaPaused() ? "animated" : "reduced motion");
      }
   }

   @Override
   public boolean charTyped(CharInput charInput) {
      return this.accountPopupController.charTyped(charInput) || super.charTyped(charInput);
   }

   @Override
   public boolean keyPressed(KeyInput keyInput) {
      if (this.accountPopupController.keyPressed(keyInput)) {
         return true;
      } else {
         int i16 = keyInput.key();
         if (this.titleIntroAnimation.isShown(i16)) {
            return true;
         } else {
            if (!this.titleIntroAnimation.isActive()) {
               if (i16 == 257 || i16 == 335 || i16 == 32) {
                  this.client.setNavigationType(GuiNavigationType.KEYBOARD_TAB);
                  this.titleIntroAnimation.markShown(i16);
                  if (this.titleIntroAnimation.isWaiting()) {
                     this.animatedButton2.playDownSound(this.client.getSoundManager());
                     this.startIntro();
                  } else {
                     this.titleIntroAnimation.skip();
                     this.layoutButtons();
                  }

                  return true;
               }

               if (!this.titleIntroAnimation.isWaiting()) {
                  this.titleIntroAnimation.skip();
                  this.layoutButtons();
               }

               if (this.titleIntroAnimation.isWaiting()) {
                  return true;
               }
            }

            return super.keyPressed(keyInput);
         }
      }
   }

   @Override
   public boolean keyReleased(KeyInput keyInput2) {
      return this.titleIntroAnimation.unmark(keyInput2.key()) || super.keyReleased(keyInput2);
   }

   @Override
   public boolean mouseClicked(Click click2, boolean flag3) {
      if (this.accountPopupController.mouseClicked(click2)) {
         return true;
      } else if (!this.titleIntroAnimation.isActive()) {
         if (click2.button() == 0) {
            this.flag = true;
            if (this.titleIntroAnimation.isWaiting()) {
               this.animatedButton2.playDownSound(this.client.getSoundManager());
               this.startIntro();
            } else {
               this.titleIntroAnimation.skip();
               this.layoutButtons();
            }
         }

         return true;
      } else if (super.mouseClicked(click2, flag3)) {
         return true;
      } else if (click2.button() == 0 && this.isWalkOnEnabled() && this.isOverLogo(click2.x(), click2.y())) {
         this.flag = true;
         this.animatedButton2.playDownSound(this.client.getSoundManager());
         this.openPopup();
         return true;
      } else {
         return false;
      }
   }

   @Override
   public boolean mouseReleased(Click click3) {
      if (this.accountPopupController.isOpen()) {
         return true;
      } else if (this.flag && click3.button() == 0) {
         this.flag = false;
         return true;
      } else {
         return !this.titleIntroAnimation.isActive() || super.mouseReleased(click3);
      }
   }

   @Override
   public void onDisplayed() {
      super.onDisplayed();
      this.titleIntroAnimation.retain(arg6 -> net.minecraft.client.util.InputUtil.isKeyPressed(this.client.getWindow(), arg6));
      if (this.titleIntroAnimation.isWaiting()) {
         for (int i17 : new int[]{257, 335, 32}) {
            if (net.minecraft.client.util.InputUtil.isKeyPressed(this.client.getWindow(), i17)) {
               this.titleIntroAnimation.markShown(i17);
            }
         }
      }
   }

   @Override
   public void removed() {
      this.accountPopupController.close();
      if (!this.titleIntroAnimation.isWaiting()) {
         this.titleIntroAnimation.skip();
      }

      this.accountWalkOnAnimation.setVisible(!this.titleIntroAnimation.isWaiting());
      super.removed();
   }

   @Override
   public boolean shouldCloseOnEsc() {
      return false;
   }

   @Override
   public boolean mouseScrolled(double d8, double d9, double d10, double d11) {
      return this.accountPopupController.isInsidePanel(d8, d9, d11) || super.mouseScrolled(d8, d9, d10, d11);
   }

   @Override
   public boolean shouldPause() {
      return false;
   }

   private record Snapshot(OrderedText text, float x, float width) {
   }
}
