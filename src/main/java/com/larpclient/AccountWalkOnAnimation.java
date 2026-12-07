package com.larpclient;

import com.larpclient.module.ChinaHat;
import com.larpclient.module.Wings;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.render.entity.model.EntityModelLayers;
import net.minecraft.client.render.entity.model.LoadedEntityModels;
import net.minecraft.client.render.entity.model.PlayerCapeModel;
import net.minecraft.entity.player.PlayerSkinType;
import net.minecraft.entity.player.SkinTextures;

public final class AccountWalkOnAnimation {
   private final TitleAvatarWalk titleAvatarWalk;
   private final AccountCosmeticsRenderer accountCosmeticsRenderer = new AccountCosmeticsRenderer();
   private CosmeticPlayerModel cosmeticPlayerModel;
   private CosmeticPlayerModel cosmeticPlayerModel2;
   private PlayerCapeModel playerCapeModel;
   private int intValue = -1;
   private int intValue2 = -1;
   private TitleAvatarWalk.Stage stage;
   private double doubleValue;

   public AccountWalkOnAnimation(TitleAvatarWalk titleAvatarWalk2) {
      this.titleAvatarWalk = titleAvatarWalk2;
   }

   public void render(DrawContext context, RootMenuLayout rootMenuLayout, TitleIntroAnimation titleIntroAnimation, AccountSkinPreview accountSkinPreview, int i, int i2, boolean flag, boolean flag2) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      ChinaHat.HatStyle hatStyle = AccountCosmeticsRenderer.getHatStyle();
      Wings.WingsData wingsData = AccountCosmeticsRenderer.getWingsData();
      TitleAvatarWalk.Layout layout = TitleAvatarWalk.layoutOffset(rootMenuLayout, AccountCosmeticsRenderer.wingRise(hatStyle, wingsData));
      int i3 = layout.visible() && client2.getOverlay() == null && client2.isWindowFocused() ? 1 : 0;
      TitleAvatarWalk.Frame frame2 = this.titleAvatarWalk.frame(System.nanoTime(), i3 != 0, flag, flag2, titleIntroAnimation.isActive(), layout, rootMenuLayout.width(), i, i2);
      this.doubleValue = frame2.nameOpacity();
      if (frame2.stage() != this.stage) {
         if (frame2.stage() == TitleAvatarWalk.Stage.WALKING && this.stage == TitleAvatarWalk.Stage.HIDDEN) {
            ClientLog.info("Menu", "Account walk-on started after menu reveal; native left-facing stride");
         } else if (frame2.stage() == TitleAvatarWalk.Stage.IDLE && this.stage == TitleAvatarWalk.Stage.TURNING) {
            ClientLog.info("Menu", "Account walk-on settled; native idle and pointer tracking active");
         }

         this.stage = frame2.stage();
         ClientLog.debug("Menu", "Account preview: {}; vanilla gait, visible-time walk-on and pointer turn", this.stage);
      }

      if (layout.visible() && frame2.stage() != TitleAvatarWalk.Stage.HIDDEN) {
         MenuLayout.Rect rect = layout.model();
         int i4 = Math.round(layout.centerX() + (float)frame2.xOffset());
         int i5 = Math.max(layout.renderWidth(), (int)Math.ceil(2.0 * AccountCosmeticsRenderer.wingRadius(hatStyle, wingsData) * layout.scale()));
         int i6 = i4 - i5 / 2;
         context.enableScissor(rootMenuLayout.navigation(0).x() + rootMenuLayout.menuWidth() + 8, rect.y(), rootMenuLayout.width(), rect.y() + rect.height() + 8);

         try {
            drawNameTag(context, i4, layout.floorY(), Math.min(rect.width() * 0.3F, layout.scale() * 0.62F), 1.0);
            if (this.initModel(client2)) {
               SkinTextures skinTextures = AccountCosmeticsRenderer.resolveSkinTextures(client2.getGameProfile().id(), accountSkinPreview.getSkinTextures());
               CosmeticPlayerModel cosmeticPlayerModel3 = skinTextures.model() == PlayerSkinType.SLIM ? this.cosmeticPlayerModel2 : this.cosmeticPlayerModel;
               cosmeticPlayerModel3.applyPose(frame2.pose());
               KorbloxLegs korbloxLegs = AccountCosmeticsRenderer.getKorbloxLegs();
               if (korbloxLegs != null && !KorbloxLegRenderer.ensureTexture()) {
                  korbloxLegs = null;
               }

               cosmeticPlayerModel3.applyAvatar(
                  this.accountCosmeticsRenderer
                     .buildSnapshotFull(
                        AccountCosmeticsRenderer.capeTextureOf(skinTextures),
                        hatStyle,
                        wingsData,
                        AccountCosmeticsRenderer.isHeadlessActive(),
                        korbloxLegs,
                        frame2.pose(),
                        this.playerCapeModel
                     )
               );
               context.addPlayerSkin(
                  cosmeticPlayerModel3,
                  skinTextures.body().texturePath(),
                  layout.scale(),
                  0.0F,
                  frame2.pose().bodyYaw(),
                  -1.0625F,
                  i6,
                  rect.y(),
                  i6 + i5,
                  rect.y() + rect.height()
               );
            } else {
               int i7 = Math.min(48, rect.width() / 2);
               accountSkinPreview.render(context, i4 - i7 / 2, rect.y() + rect.height() / 3, i7);
            }
         } finally {
            context.disableScissor();
         }
      }
   }

   public double getProgress() {
      return this.doubleValue;
   }

   private boolean initModel(MinecraftClient client3) {
      int i8 = BloomQuality.intValue;
      if (this.intValue2 == i8) {
         return false;
      } else if (this.intValue == i8 && this.cosmeticPlayerModel != null) {
         return true;
      } else {
         try {
            LoadedEntityModels loadedEntityModels = client3.getLoadedEntityModels();
            this.cosmeticPlayerModel = new CosmeticPlayerModel(loadedEntityModels.getModelPart(EntityModelLayers.PLAYER));
            this.cosmeticPlayerModel2 = new CosmeticPlayerModel(loadedEntityModels.getModelPart(new net.minecraft.client.render.entity.model.EntityModelLayer(net.minecraft.util.Identifier.ofVanilla("player_slim"), "main")), true);
            this.playerCapeModel = new PlayerCapeModel(loadedEntityModels.getModelPart(EntityModelLayers.PLAYER_CAPE));
            this.intValue = i8;
            ClientLog.info("Menu", "Account skin preview ready; native wide/slim models and cape, resource generation {}", i8);
            return true;
         } catch (RuntimeException e) {
            this.cosmeticPlayerModel = this.cosmeticPlayerModel2 = null;
            this.playerCapeModel = null;
            this.intValue2 = i8;
            ClientLog.error("Menu", "Account model bake failed; showing the account portrait until reopen or resource reload", e);
            return false;
         }
      }
   }

   private static void drawNameTag(DrawContext context2, float f, int i9, float f2, double d) {
      context2.getMatrices().pushMatrix();

      try {
         context2.getMatrices().translate(f, i9);
         context2.getMatrices().scale(1.0F, 0.13F);

         for (int i10 = 8; i10 >= 1; i10--) {
            GuiTextureDrawing.fillRect(context2, 0, 0, Math.max(1, Math.round(f2 * i10 / 8.0F)), ColorMath.fade(110663832, d));
         }
      } finally {
         context2.getMatrices().popMatrix();
      }
   }

   public void reset() {
      this.titleAvatarWalk.reset();
   }

   public void setVisible(boolean flag3) {
      this.cosmeticPlayerModel = this.cosmeticPlayerModel2 = null;
      this.playerCapeModel = null;
      this.intValue = this.intValue2 = -1;
      this.titleAvatarWalk.setSkipped(flag3);
   }
}
