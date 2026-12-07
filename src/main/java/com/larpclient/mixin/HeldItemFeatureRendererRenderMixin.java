package com.larpclient.mixin;

import com.larpclient.CashFanRenderer;
import com.larpclient.ClientLog;
import com.larpclient.RiflePropRenderer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.feature.FeatureRenderer;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.ArmedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({HeldItemFeatureRenderer.class})
public abstract class HeldItemFeatureRendererRenderMixin {
   @Inject(
      method = {"render(Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;ILnet/minecraft/client/render/entity/state/ArmedEntityRenderState;FF)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onRender(MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int i, ArmedEntityRenderState armedEntityRenderState, float f, float f2, CallbackInfo callbackInfo) {
      if (armedEntityRenderState instanceof PlayerEntityRenderState playerEntityRenderState && ((FeatureRenderer)((FeatureRenderer) (Object) this)).getContextModel() instanceof PlayerEntityModel playerEntityModel) {
         try {
            if (CashFanRenderer.render(playerEntityModel, playerEntityRenderState, matrices, orderedRenderCommandQueue, i)) {
               callbackInfo.cancel();
               return;
            }
         } catch (RuntimeException e2) {
            ClientLog.errorOnce("Emotes", "Cash fan submission failed; held items stay visible", e2);
         }

         try {
            if (RiflePropRenderer.renderProp(playerEntityModel, playerEntityRenderState, matrices, orderedRenderCommandQueue, i)) {
               callbackInfo.cancel();
            }
         } catch (RuntimeException e) {
            ClientLog.errorOnce("Emotes", "Rifle submission failed; held items stay visible", e);
         }
      }
   }
}
