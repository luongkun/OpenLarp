package com.larpclient.mixin.fakespawner;

import com.larpclient.AuctionMenuText;
import net.minecraft.client.item.ItemModelManager;
import net.minecraft.component.ComponentType;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;
import org.spongepowered.asm.mixin.injection.Redirect;

@Mixin({ItemModelManager.class})
public abstract class ItemModelManagerMixin {
   @Redirect(
      method = {"update(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/world/World;Lnet/minecraft/util/HeldItemContext;I)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/item/ItemStack;get(Lnet/minecraft/component/ComponentType;)Ljava/lang/Object;"
      )}
   )
   private Object redirectUpdate(ItemStack stack, ComponentType<?> componentType) {
      return componentType != DataComponentTypes.ITEM_MODEL ? stack.get(componentType) : AuctionMenuText.displayStack(stack).get(DataComponentTypes.ITEM_MODEL);
   }

   @ModifyVariable(
      method = {"clearAndUpdate(Lnet/minecraft/client/render/item/ItemRenderState;Lnet/minecraft/item/ItemStack;Lnet/minecraft/item/ItemDisplayContext;Lnet/minecraft/world/World;Lnet/minecraft/util/HeldItemContext;I)V"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private ItemStack modifyVarClearAndUpdate(ItemStack stack2) {
      return AuctionMenuText.displayStack(stack2);
   }
}
