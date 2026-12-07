package com.larpclient.mixin;

import com.larpclient.ClientLog;
import com.larpclient.EmotePoseApplier;
import com.larpclient.EmoteStateAccess;
import com.larpclient.EmotecraftJsonReader;
import com.larpclient.module.Emotes;
import net.minecraft.client.render.entity.PlayerEntityRenderer;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.PlayerLikeEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerEntityRenderer.class})
public abstract class PlayerEntityRendererUpdateRenderStateMixin2 {
   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/PlayerLikeEntity;Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderState(PlayerLikeEntity playerLikeEntity, PlayerEntityRenderState playerEntityRenderState, float f, CallbackInfo callbackInfo) {
      try {
         Emotes.applyPose(playerLikeEntity, playerEntityRenderState, f);
      } catch (RuntimeException e) {
         ((EmoteStateAccess)playerEntityRenderState).larp$setEmoteWeight(0.0F);
         ClientLog.errorOnce("Emotes", "Emote sampling failed; native pose kept", e);
      }
   }

   @Inject(
      method = {"setupTransforms(Lnet/minecraft/client/render/entity/state/PlayerEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;FF)V"},
      at = {@At("RETURN")}
   )
   private void onSetupTransforms(PlayerEntityRenderState playerEntityRenderState2, MatrixStack matrices, float f2, float f3, CallbackInfo callbackInfo2) {
      EmoteStateAccess emoteStateAccess = (EmoteStateAccess)playerEntityRenderState2;
      if (emoteStateAccess.larp$emoteWeight() > 0.0F) {
         EmotePoseApplier.applyBody(matrices, emoteStateAccess.larp$emoteSample(), emoteStateAccess.larp$emoteWeight());
      }
   }

   @Mixin({PlayerEntityRenderState.class})
   public abstract static class q4644a4d563ac7edd implements EmoteStateAccess {
      @Unique
      private final float[] floats = new float[EmotecraftJsonReader.INT_VALUE11];
      @Unique
      private float floatValue;
      @Unique
      private float floatValue2;
      @Unique
      private String text;

      @Override
      public float[] larp$emoteSample() {
         return this.floats;
      }

      @Override
      public float larp$emoteWeight() {
         return this.floatValue;
      }

      @Override
      public void larp$setEmoteWeight(float f4) {
         this.floatValue = f4;
      }

      @Override
      public String larp$emoteProp() {
         return this.text;
      }

      @Override
      public float larp$emoteCycle() {
         return this.floatValue2;
      }

      @Override
      public void larp$setEmoteProp(String text2, float f5) {
         this.text = text2;
         this.floatValue2 = f5;
      }
   }
}
