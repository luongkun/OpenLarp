package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.KorbloxLegMesh;
import com.larpclient.KorbloxLegs;
import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.PlayerLikeEntity;
import net.minecraft.entity.player.PlayerEntity;

public final class HeadlessKorblox extends Module {
   public static final int INT_VALUE = -14935272;
   public static final int INT_VALUE2 = -10178636;
   private static HeadlessKorblox headlessKorblox;
   public final BooleanSetting self = this.addSetting(new BooleanSetting("Self", "Wear it on your own player", true));
   public final BooleanSetting otherPlayers = this.addSetting(new BooleanSetting("Other Players", "Local preview on nearby players; only you see it", false));
   public final BooleanSetting headless = this.addSetting(new BooleanSetting("Headless", "Hide the head and hat layer like Roblox's Headless Horseman", true));
   public final BooleanSetting hideHelmets = this.addSetting(
      new BooleanSetting("Hide Helmets", "Also hide helmets, carved pumpkins and skulls so no head shows; off lets them float like Roblox hats", true)
   );
   public final BooleanSetting korblox = this.addSetting(new BooleanSetting("Korblox", "Swap a leg for the Korblox Deathspeaker bone spike", true));
   public final ModeSetting leg = this.addSetting(
      new ModeSetting("Leg", "Which leg becomes the bone spike; Roblox's is the right", "Right", "Right", "Left", "Both")
   );
   public final NumberSetting length = this.addSetting(
      new NumberSetting(
         "Length", "Spike length; 1 matches the Roblox leg, the longest reaches the foot", 1.0, 0.6, Math.floor(KorbloxLegMesh.length() * 20.0) / 20.0, 0.05
      )
   );
   public final NumberSetting thickness = this.addSetting(new NumberSetting("Thickness", "Spike and hip knob width", 1.0, 0.6, 1.5, 0.05));
   public final ColorSetting hipColor = this.addSetting(new ColorSetting("Hip Color", "Color at the hip knob", -14935272));
   public final ColorSetting tipColor = this.addSetting(new ColorSetting("Tip Color", "Color the bone fades to at its point", -10178636));
   public final NumberSetting tipGlow = this.addSetting(new NumberSetting("Tip Glow", "How brightly the point glows in the dark", 0.3, 0.0, 1.0, 0.05));
   private KorbloxLegs korbloxLegs;

   public HeadlessKorblox() {
      super("Headless Korblox", "Go headless and swap a leg for the Korblox bone spike, like the Roblox combo", Category.VISUALS, -1);
      headlessKorblox = this;
      this.hideHelmets.visibleWhen(this.headless::getValue);

      for (Setting setting : new Setting[]{this.leg, this.length, this.thickness, this.hipColor, this.tipColor, this.tipGlow}) {
         setting.visibleWhen(this.korblox::getValue);
      }

      this.headless.onChanged(arg -> ClientLog.info("Headless", "Headless={}", arg));
      this.hideHelmets.onChanged(arg -> ClientLog.info("Headless", "Hide Helmets={}", arg));
      this.korblox.onChanged(arg -> ClientLog.info("Korblox", "Korblox={}", arg));
   }

   public static HeadlessKorblox getHeadlessKorblox() {
      return headlessKorblox;
   }

   @Override
   public void onEnable() {
      ClientLog.info(
         "Headless",
         "Enabled; headless={}, hideHelmets={}, korblox={}, leg={}, self={}, others={}",
         this.headless.getValue(),
         this.hideHelmets.getValue(),
         this.korblox.getValue(),
         this.leg.getValue(),
         this.self.getValue(),
         this.otherPlayers.getValue()
      );
   }

   public int headlessFlags(PlayerLikeEntity playerLikeEntity) {
      if (this.isEnabled()) {
         if (this.isRuntimeActive() && this.headless.getValue() && this.isTarget(playerLikeEntity)) {
            return this.hideHelmets.getValue() ? 2 : 1;
         } else {
            return 0;
         }
      } else {
         return 0;
      }
   }

   public KorbloxLegs korbloxFor(PlayerLikeEntity playerLikeEntity2) {
      if (!this.isEnabled()) {
         return null;
      } else {
         return this.isRuntimeActive() && this.korblox.getValue() && this.isTarget(playerLikeEntity2) ? this.getKorbloxLegs() : null;
      }
   }

   public boolean isActive() {
      return this.isEnabled() ? this.isOperational() && this.self.getValue() && this.headless.getValue() : false;
   }

   public KorbloxLegs korbloxLegs() {
      if (!this.isEnabled()) {
         return null;
      } else {
         return this.isOperational() && this.self.getValue() && this.korblox.getValue() ? this.getKorbloxLegs() : null;
      }
   }

   private boolean isTarget(PlayerLikeEntity playerLikeEntity3) {
      MinecraftClient client2 = getMc();
      return client2 != null && playerLikeEntity3 == client2.player
         ? this.self.getValue()
         : this.otherPlayers.getValue() && playerLikeEntity3 instanceof PlayerEntity player2 && !player2.isSpectator();
   }

   private KorbloxLegs getKorbloxLegs() {
      int i = this.leg.is("Both") ? 3 : (this.leg.is("Left") ? 2 : 1);
      int i2 = this.hipColor.getValue();
      int i3 = this.tipColor.getValue();
      float f = this.tipGlow.getValue().floatValue();
      float f2 = this.length.getValue().floatValue();
      float f3 = this.thickness.getValue().floatValue();
      KorbloxLegs korbloxLegs2 = this.korbloxLegs;
      if (korbloxLegs2 == null
         || korbloxLegs2.legs() != i
         || korbloxLegs2.hip() != i2
         || korbloxLegs2.tip() != i3
         || korbloxLegs2.glow() != f
         || korbloxLegs2.length() != f2
         || korbloxLegs2.thickness() != f3) {
         this.korbloxLegs = korbloxLegs2 = new KorbloxLegs(i, i2, i3, f, f2, f3);
      }

      return korbloxLegs2;
   }
}
