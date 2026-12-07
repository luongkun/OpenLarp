package com.larpclient.mixin;

import com.larpclient.EmotePoseApplier;
import com.larpclient.EmoteStateAccess;
import com.larpclient.WalkRigAccess;
import net.minecraft.client.render.entity.model.BipedEntityModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.BipedEntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({BipedEntityModel.class})
public abstract class BipedEntityModelMixin {
   @Inject(
      method = {"setAngles(Lnet/minecraft/client/render/entity/state/BipedEntityRenderState;)V"},
      at = {@At("TAIL")}
   )
   private void onSetAngles(BipedEntityRenderState bipedEntityRenderState, CallbackInfo callbackInfo) {
      if (bipedEntityRenderState instanceof EmoteStateAccess emoteStateAccess) {
         float f = emoteStateAccess.larp$emoteWeight();
         if (!(f <= 0.0F)) {
            EmotePoseApplier.applyModel((BipedEntityModel<?>)((BipedEntityModel<?>) (Object) this), emoteStateAccess.larp$emoteSample(), f);
            if ((Object) this instanceof PlayerEntityModel && bipedEntityRenderState instanceof PlayerEntityRenderState playerEntityRenderState) {
               float[] fs = EmotePoseApplier.sample(emoteStateAccess.larp$emoteSample(), f);
               if (fs != null) {
                  ((WalkRigAccess)this).larpApplyJoints(fs, playerEntityRenderState);
               }
            }
         }
      }
   }
}
