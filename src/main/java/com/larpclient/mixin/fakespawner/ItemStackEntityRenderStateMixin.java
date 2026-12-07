package com.larpclient.mixin.fakespawner;

import com.larpclient.FakeSpawnerController;
import net.minecraft.client.render.entity.state.ItemStackEntityRenderState;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({ItemStackEntityRenderState.class})
public abstract class ItemStackEntityRenderStateMixin {
   @ModifyVariable(
      method = {"update(Lnet/minecraft/entity/Entity;Lnet/minecraft/item/ItemStack;Lnet/minecraft/client/item/ItemModelManager;)V"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private ItemStack modifyVarUpdate(ItemStack stack) {
      return FakeSpawnerController.getInstance().decorateStack(stack);
   }
}
