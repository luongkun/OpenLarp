package com.larpclient.mixin;

import com.larpclient.ClientLog;
import com.larpclient.LarpClient;
import com.larpclient.SplashRenderer;
import com.larpclient.StartupPresentation;
import com.larpclient.StartupTimeline;
import net.fabricmc.loader.api.FabricLoader;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.client.gui.screen.SplashOverlay;
import net.minecraft.client.texture.ReloadableTexture;
import net.minecraft.client.texture.TextureManager;
import org.slf4j.LoggerFactory;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({SplashOverlay.class})
public class SplashOverlayMixin {
   @Shadow
   @Final
   private MinecraftClient client;
   @Shadow
   @Final
   private boolean reloading;
   @Shadow
   private long reloadCompleteTime;
   @Unique
   private boolean flag;
   @Unique
   private boolean flag2;
   @Unique
   private static boolean flag3;
   @Unique
   private static boolean flag4 = true;

   @Inject(
      method = {"init(Lnet/minecraft/client/texture/TextureManager;)V"},
      at = {@At("TAIL")}
   )
   private static void onInit(TextureManager textureManager, CallbackInfo callbackInfo) {
      try {
         textureManager.registerTexture(StartupPresentation.IDENTIFIER, (ReloadableTexture)(new StartupPresentation()));
         textureManager.registerTexture(
            StartupPresentation.IDENTIFIER2, (ReloadableTexture)(new StartupPresentation(StartupPresentation.IDENTIFIER2, "textures/gui/startup-brand.png"))
         );
         flag3 = true;
      } catch (RuntimeException e) {
         textureManager.destroyTexture(StartupPresentation.IDENTIFIER);
         textureManager.destroyTexture(StartupPresentation.IDENTIFIER2);
         flag3 = false;
         LoggerFactory.getLogger("Larp/Startup").warn("Intro assets unavailable; vanilla startup fallback retained", e);
      }

      flag4 = StartupPresentation.load(FabricLoader.getInstance().getConfigDir().resolve("larp-client/menu.json")).motion();
   }

   @Inject(
      method = {"<init>"},
      at = {@At("RETURN")}
   )
   private void onInit2(CallbackInfo callbackInfo2) {
      this.flag = !this.reloading && !LarpClient.flag;
      if (!this.flag) {
         ClientLog.debug("Loading", "Resource reload overlay hidden; vanilla completion retained");
      }
   }

   @Inject(
      method = {"isInGracePeriod()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onIsInGracePeriod(CallbackInfoReturnable<Boolean> callbackInfoReturnable) {
      if (!this.flag) {
         callbackInfoReturnable.setReturnValue(true);
      }
   }

   @Inject(
      method = {"tick()V"},
      at = {@At("TAIL")}
   )
   private void onTick(CallbackInfo callbackInfo3) {
      if (this.reloadCompleteTime >= 0L && this.client.getOverlay() == (Object) this && (!this.flag || flag3)) {
         if (this.flag) {
            long l = System.nanoTime();
            if (!this.flag2) {
               this.flag2 = true;
               StartupTimeline.INSTANCE.start(l);
               ClientLog.info("Startup", "Resources ready; finishing logo/title intro before menu reveal");
            }

            if (!StartupTimeline.INSTANCE.isFinished(l, flag4)) {
               return;
            }

            this.client.getTextureManager().destroyTexture(StartupPresentation.IDENTIFIER);
            this.client.getTextureManager().destroyTexture(StartupPresentation.IDENTIFIER2);
            LarpClient.flag = true;
            ClientLog.info("Startup", "Black intro complete; destination visible and input released");
         }

         this.client.setOverlay(null);
      }
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/DrawContext;IIF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRender(DrawContext context, int i, int i2, float f, CallbackInfo callbackInfo4) {
      if (!this.flag) {
         callbackInfo4.cancel();
         Screen screen3 = this.client.currentScreen;
         if (screen3 != null) {
            screen3.renderWithTooltip(context, i, i2, f);
         } else {
            this.client.inGameHud.renderDeferredSubtitles();
         }
      } else if (flag3) {
         callbackInfo4.cancel();
         long l2 = System.nanoTime();
         StartupTimeline startupTimeline = StartupTimeline.INSTANCE;
         if (startupTimeline.phase(l2, flag4) == StartupTimeline.Phase.STARTUP) {
            ClientLog.info("Startup", "Black intro started; logo spin, soft glow and typewriter title");
         }

         startupTimeline.begin(l2);
         if (startupTimeline.menuAlpha(l2, flag4) > 0.0) {
            Screen screen2 = this.client.currentScreen;
            if (screen2 != null) {
               screen2.renderWithTooltip(context, -1, -1, f);
            } else {
               this.client.inGameHud.renderDeferredSubtitles();
            }

            context.createNewRootLayer();
         }

         SplashRenderer.render(context, l2, flag4);
      }
   }
}
