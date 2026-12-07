package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import com.larpclient.FakeSpawnerDrops;
import net.minecraft.client.render.entity.ItemEntityRenderer;
import net.minecraft.client.render.entity.state.ItemEntityRenderState;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ItemEntityRenderer.class})
public abstract class ItemEntityRendererMixin {
   @Redirect(
      method = {"updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/entity/ItemEntity;getStack()Lnet/minecraft/item/ItemStack;"
      )}
   )
   private ItemStack redirectUpdateRenderState(ItemEntity itemEntity) {
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      FakeSpawnerDrops.maskDrop(itemEntity);
      if (!fakeSpawnerController.isActive()) {
         return itemEntity.getStack();
      } else {
         return fakeSpawnerController.isFakeItemEntity(itemEntity) ? ItemStack.EMPTY : fakeSpawnerController.decorateStack(itemEntity.getStack());
      }
   }

   @Inject(
      method = {"updateRenderState(Lnet/minecraft/entity/ItemEntity;Lnet/minecraft/client/render/entity/state/ItemEntityRenderState;F)V"},
      at = {@At("TAIL")}
   )
   private void onUpdateRenderState(ItemEntity itemEntity2, ItemEntityRenderState itemEntityRenderState, float f, CallbackInfo callbackInfo) {
      FakeSpawnerController fakeSpawnerController2 = FakeSpawnerController.getInstance();
      if (fakeSpawnerController2.isActive() && fakeSpawnerController2.isFakeDrop(itemEntity2)) {
         itemEntityRenderState.invisible = true;
         itemEntityRenderState.itemRenderState.clear();
         itemEntityRenderState.renderedAmount = 0;
      }
   }
}
