package com.larpclient.mixin;

import com.larpclient.DisplayAliasManager;
import com.larpclient.LarpClient;
import com.larpclient.module.Nametags;
import net.minecraft.client.render.entity.EntityRenderer;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.entity.Entity;
import net.minecraft.entity.player.PlayerEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({EntityRenderer.class})
public class EntityRendererMixin {
   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/Entity;Lnet/minecraft/client/render/entity/state/EntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderState(Entity entity2, EntityRenderState entityRenderState, float f, CallbackInfo callbackInfo) {
      if (entity2 instanceof PlayerEntity && entityRenderState.displayName != null) {
         entityRenderState.displayName = DisplayAliasManager.aliasFor(entity2.getUuid(), ((PlayerEntity)entity2).getGameProfile().name(), entityRenderState.displayName);
      }

      LarpClient larpClient = LarpClient.getInstance();
      if (larpClient != null) {
         Nametags nametags = larpClient.getModuleManager().get(Nametags.class);
         if (nametags != null && nametags.isTagged(entity2)) {
            entityRenderState.displayName = null;
            if (entityRenderState instanceof PlayerEntityRenderState playerEntityRenderState) {
               playerEntityRenderState.playerName = null;
            }
         }
      }
   }
}
