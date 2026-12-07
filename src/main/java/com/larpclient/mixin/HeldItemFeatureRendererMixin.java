package com.larpclient.mixin;

import com.larpclient.module.PlayerModel;
import net.minecraft.client.render.entity.feature.HeldItemFeatureRenderer;
import net.minecraft.client.render.entity.model.ModelWithArms;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({HeldItemFeatureRenderer.class})
public class HeldItemFeatureRendererMixin {
   @Redirect(
      method = {"renderItem(Lnet/minecraft/client/render/entity/state/ArmedEntityRenderState;Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/util/Arm;Lnet/minecraft/client/util/math/MatrixStack;Lnet/minecraft/client/render/command/OrderedRenderCommandQueue;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/render/entity/model/ModelWithArms;setArmAngle(Lnet/minecraft/client/render/entity/state/EntityRenderState;Lnet/minecraft/util/Arm;Lnet/minecraft/client/util/math/MatrixStack;)V"
      )}
   )
   private void redirectRenderItem(ModelWithArms<EntityRenderState> modelWithArms, EntityRenderState entityRenderState, Arm arm, MatrixStack matrices) {
      PlayerModel playerModel = PlayerModel.getPlayerModel();
      if (playerModel == null || !playerModel.transformArm(entityRenderState, arm, matrices)) {
         modelWithArms.setArmAngle(entityRenderState, arm, matrices);
      }
   }
}
