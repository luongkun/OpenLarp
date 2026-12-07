package com.larpclient.mixin.render.model;

import com.larpclient.CrystalChams;
import net.minecraft.client.render.entity.model.EndCrystalEntityModel;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyArg;

@Mixin({EndCrystalEntityModel.class})
public class EndCrystalEntityModelMixin {
   @ModifyArg(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/util/math/RotationAxis;rotationDegrees(F)Lorg/joml/Quaternionf;"
      )}
   )
   private float modifyArgSetAngles(float f) {
      CrystalChams crystalChams = CrystalChams.getCrystalChams();
      return f * (crystalChams == null ? 1.0F : crystalChams.spinScale());
   }

   @ModifyArg(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/EndCrystalEntityRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lorg/joml/Quaternionf;rotateY(F)Lorg/joml/Quaternionf;"
      )}
   )
   private float modifyArgSetAngles2(float f2) {
      CrystalChams crystalChams2 = CrystalChams.getCrystalChams();
      return f2 * (crystalChams2 == null ? 1.0F : crystalChams2.spinScale());
   }
}
