package com.larpclient.mixin.render.model;

import com.larpclient.CrystalChams;
import com.larpclient.CrystalIdAccess;
import net.minecraft.client.model.Model;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.ModelCommandRenderer.CrumblingOverlayCommand;
import net.minecraft.client.render.entity.EndCrystalEntityRenderer;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.entity.decoration.EndCrystalEntity;
import net.minecraft.util.Identifier;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({EndCrystalEntityRenderer.class})
public class EndCrystalEntityRendererMixin {
   @Redirect(
      method = {"render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/util/math/MatrixStack;scale(FFF)V"
      )}
   )
   private void redirectRender(MatrixStack matrices, float f, float f2, float f3) {
      CrystalChams crystalChams = CrystalChams.getCrystalChams();
      float f4 = crystalChams == null ? 1.0F : crystalChams.sizeScale();
      matrices.scale(f * f4, f2 * f4, f3 * f4);
   }

   @Redirect(
      method = {"render(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;Lnet/minecraft/client/render/state/CameraRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;submitModel(Lnet/minecraft/client/model/Model;Ljava/lang/Object;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/RenderLayer;IIILnet/minecraft/client/render/command/ModelCommandRenderer$CrumblingOverlayCommand;)V"
      )}
   )
   private <S> void redirectRender2(
      OrderedRenderCommandQueue orderedRenderCommandQueue, Model<S> model2, S s, MatrixStack matrices2, RenderLayer renderLayer, int i, int i2, int i3, CrumblingOverlayCommand crumblingOverlayCommand
   ) {
      CrystalChams crystalChams2 = CrystalChams.getCrystalChams();
      if (crystalChams2 == null || !crystalChams2.isCustomCrystal(s)) {
         if (crystalChams2 != null && crystalChams2.isRecoloring()) {
            Identifier id = Identifier.ofVanilla("textures/entity/end_crystal/end_crystal.png");
            RenderLayer renderLayer2 = crystalChams2.isGlowing()
               ? RenderLayers.entityTranslucentEmissive(id)
               : (crystalChams2.isTranslucent() ? RenderLayers.entityTranslucent(id) : model2.getLayer(id));
            int i4 = s instanceof EndCrystalEntityRenderState endCrystalEntityRenderState ? (int)(endCrystalEntityRenderState.x * 7.0 + endCrystalEntityRenderState.z * 13.0) : 0;
            orderedRenderCommandQueue.submitModel(model2, s, matrices2, renderLayer2, crystalChams2.isGlowing() ? 15728880 : i, i2, crystalChams2.colorFor(i4), null, i3, crumblingOverlayCommand);
         } else {
            orderedRenderCommandQueue.submitModel(model2, s, matrices2, renderLayer, i, i2, i3, crumblingOverlayCommand);
         }
      }
   }

   @Inject(
      method = {"getYOffset(F)F"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private static void onGetYOffset(float f5, CallbackInfoReturnable<Float> callbackInfoReturnable) {
      CrystalChams crystalChams3 = CrystalChams.getCrystalChams();
      if (crystalChams3 != null) {
         callbackInfoReturnable.setReturnValue(callbackInfoReturnable.getReturnValueF() * crystalChams3.bounceScale());
      }
   }

   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/decoration/EndCrystalEntity;Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderState(EndCrystalEntity endCrystalEntity, EndCrystalEntityRenderState endCrystalEntityRenderState2, float f6, CallbackInfo callbackInfo) {
      ((CrystalIdAccess)endCrystalEntityRenderState2).larpCrystalId(endCrystalEntity.getId());
      CrystalChams crystalChams4 = CrystalChams.getCrystalChams();
      Boolean booleanValue = crystalChams4 == null ? null : crystalChams4.baseVisibility();
      if (booleanValue != null) {
         endCrystalEntityRenderState2.baseVisible = booleanValue;
      }
   }
}
