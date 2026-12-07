package com.larpclient.mixin;

import com.larpclient.AccountCosmeticsRenderer;
import net.minecraft.client.gui.render.PlayerSkinGuiElementRenderer;
import net.minecraft.client.gui.render.SpecialGuiElementRenderer;
import net.minecraft.client.gui.render.state.special.PlayerSkinGuiElementRenderState;
import net.minecraft.client.render.VertexConsumerProvider.Immediate;
import net.minecraft.client.util.math.MatrixStack;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.At.Shift;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({PlayerSkinGuiElementRenderer.class})
public abstract class PlayerSkinGuiElementRendererMixin extends SpecialGuiElementRenderer<PlayerSkinGuiElementRenderState> {
   private static final String TEXT = "renderToTexture(Lnet/minecraft/client/gui/render/state/pip/GuiSkinRenderState;Lcom/mojang/blaze3d/vertex/PoseStack;)V";
   @Unique
   private final Matrix4f matrix4f = new Matrix4f();

   protected PlayerSkinGuiElementRendererMixin(Immediate immediate) {
      super(immediate);
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/render/state/special/PlayerSkinGuiElementRenderState;Lnet/minecraft/client/util/math/MatrixStack;)V"},
      at = {@At("HEAD")}
   )
   private void onRender2(PlayerSkinGuiElementRenderState playerSkinGuiElementRenderState, MatrixStack matrices, CallbackInfo callbackInfo) {
      this.matrix4f.set(matrices.peek().getPositionMatrix());
   }

   @Inject(
      method = {"render(Lnet/minecraft/client/gui/render/state/special/PlayerSkinGuiElementRenderState;Lnet/minecraft/client/util/math/MatrixStack;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/VertexConsumerProvider$Immediate;draw()V",
         shift = Shift.AFTER
      )}
   )
   private void onRender(PlayerSkinGuiElementRenderState playerSkinGuiElementRenderState2, MatrixStack matrices2, CallbackInfo callbackInfo2) {
      AccountCosmeticsRenderer.renderSkinPreview(playerSkinGuiElementRenderState2, this.matrix4f, matrices2, super.vertexConsumers);
   }
}
