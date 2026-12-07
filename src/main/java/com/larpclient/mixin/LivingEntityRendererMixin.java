package com.larpclient.mixin;

import com.larpclient.ClientLog;
import com.larpclient.module.Aura;
import com.larpclient.module.Chams;
import com.larpclient.module.ESP;
import com.larpclient.module.Mace;
import com.larpclient.module.Module3DUI;
import com.larpclient.module.SpinBot;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.entity.LivingEntityRenderer;
import net.minecraft.client.render.entity.model.EntityModel;
import net.minecraft.client.render.entity.state.LivingEntityRenderState;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.MathHelper;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({LivingEntityRenderer.class})
public class LivingEntityRendererMixin<T extends LivingEntity, S extends LivingEntityRenderState, M extends EntityModel<? super S>> {
   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/LivingEntity;Lnet/minecraft/client/render/entity/state/LivingEntityRenderState;F)V"},
      at = {@At("RETURN")}
   )
   private void onUpdateRenderState(T t, S s, float f, CallbackInfo callbackInfo) {
      try {
         Chams chams = Chams.getChams();
         int i = chams == null ? 0 : chams.colorOverride(t);
         if (i == 0) {
            i = ESP.outlineColor(t);
         }

         if (i != 0) {
            s.outlineColor = i;
         }

         Aura aura = Aura.getAura();
         Mace mace = Mace.getMace();
         if ((aura != null || mace != null) && t == MinecraftClient.getInstance().player) {
            float f2 = s.bodyYaw + s.relativeHeadYaw;
            if (mace != null && mace.hasTarget()) {
               s.bodyYaw = mace.strafeYaw(s.bodyYaw, f2);
            } else if (aura != null) {
               s.bodyYaw = aura.strafeYaw(s.bodyYaw, f2);
            }

            s.relativeHeadYaw = MathHelper.wrapDegrees(f2 - s.bodyYaw);
         }

         SpinBot spinBot = SpinBot.getSpinBot();
         if (spinBot != null && t == MinecraftClient.getInstance().player) {
            s.bodyYaw = spinBot.renderYaw(s.bodyYaw, f);
            s.relativeHeadYaw = spinBot.bodyYaw(s.relativeHeadYaw);
         }

         Module3DUI.applyPose(t, s, f);
      } catch (Exception e) {
         ClientLog.errorOnce("Render", "LivingEntityRendererMixin callback failed", e);
      }
   }
}
