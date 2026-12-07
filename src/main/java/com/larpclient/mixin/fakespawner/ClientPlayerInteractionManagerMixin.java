package com.larpclient.mixin.fakespawner;

import com.larpclient.AuctionConfirmScreen;
import com.larpclient.FakeSpawnerController;
import com.larpclient.FakeSpawnerTransaction;
import com.larpclient.Sha256Digest;
import com.larpclient.SpawnerLootScreen;
import com.llamalad7.mixinextras.injector.wrapmethod.WrapMethod;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import net.minecraft.block.BlockState;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.network.ClientPlayerInteractionManager;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemPlacementContext;
import net.minecraft.item.ItemStack;
import net.minecraft.screen.slot.SlotActionType;
import net.minecraft.util.ActionResult;
import net.minecraft.util.Hand;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.math.BlockPos;
import net.minecraft.util.math.Direction;
import net.minecraft.world.World;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ClientPlayerInteractionManager.class})
public abstract class ClientPlayerInteractionManagerMixin {
   @Unique
   private int intValue;

   @Inject(
      method = {"clickCreativeStack(Lnet/minecraft/item/ItemStack;I)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onClickCreativeStack(ItemStack stack, int i, CallbackInfo callbackInfo) {
      if (Sha256Digest.isPreview(stack)) {
         callbackInfo.cancel();
      }
   }

   @Inject(
      method = {"dropCreativeStack(Lnet/minecraft/item/ItemStack;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onDropCreativeStack(ItemStack stack2, CallbackInfo callbackInfo2) {
      if (Sha256Digest.isPreview(stack2)) {
         callbackInfo2.cancel();
      }
   }

   @Inject(
      method = {"interactItem(Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/util/Hand;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onInteractItem(PlayerEntity player2, Hand hand, CallbackInfoReturnable<ActionResult> callbackInfoReturnable) {
      if (player2 == MinecraftClient.getInstance().player) {
         FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
         if (fakeSpawnerController.isHiddenIndex(hand == Hand.MAIN_HAND ? player2.getInventory().getSelectedSlot() : 40) || FakeSpawnerTransaction.isActive()) {
            callbackInfoReturnable.setReturnValue(ActionResult.PASS);
         }
      }
   }

   @WrapMethod(
      method = {"clickSlot(IIILnet/minecraft/screen/slot/SlotActionType;Lnet/minecraft/entity/player/PlayerEntity;)V"}
   )
   private void wrapMethodClickSlot(int i2, int i3, int i4, SlotActionType slotActionType, PlayerEntity player3, Operation<Void> operation) {
      if (i2 >= 0 && player3 == MinecraftClient.getInstance().player) {
         if (FakeSpawnerController.getInstance().interceptClick(i2, i3, i4, slotActionType)) {
            FakeSpawnerController.getInstance().runVisual(() -> operation.call(new Object[]{i2, i3, i4, slotActionType, player3}));
         }
      } else {
         operation.call(new Object[]{i2, i3, i4, slotActionType, player3});
      }
   }

   @Inject(
      method = {"interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")}
   )
   private void onInteractBlock2(ClientPlayerEntity player4, Hand hand2, BlockHitResult blockHitResult, CallbackInfoReturnable<ActionResult> callbackInfoReturnable2) {
      this.intValue = player4.getStackInHand(hand2).getCount();
   }

   @Inject(
      method = {"attackBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onAttackBlock(BlockPos pos, Direction direction, CallbackInfoReturnable<Boolean> callbackInfoReturnable3) {
      FakeSpawnerController fakeSpawnerController2 = FakeSpawnerController.getInstance();
      if (!fakeSpawnerController2.isFakePosition(pos) && (!fakeSpawnerController2.isFakeAt(pos) || !fakeSpawnerController2.hasPile(pos))) {
         if (fakeSpawnerController2.isActive() && fakeSpawnerController2.isInteractableSpawner(pos)) {
            callbackInfoReturnable3.setReturnValue(true);
         }
      } else {
         callbackInfoReturnable3.setReturnValue(true);
      }
   }

   @Inject(
      method = {"updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onUpdateBlockBreakingProgress(BlockPos pos2, Direction direction2, CallbackInfoReturnable<Boolean> callbackInfoReturnable4) {
      FakeSpawnerController fakeSpawnerController3 = FakeSpawnerController.getInstance();
      boolean flag = fakeSpawnerController3.isFakeAt(pos2);
      if (!fakeSpawnerController3.isFakePosition(pos2) && (!flag || !fakeSpawnerController3.hasPile(pos2))) {
         if (fakeSpawnerController3.isActive() && fakeSpawnerController3.canInteract(pos2, direction2)) {
            if (flag && !fakeSpawnerController3.isFakeAt(pos2)) {
               MinecraftClient.getInstance().worldRenderer.scheduleChunkRenders3x3x3(pos2.getX() >> 4, pos2.getY() >> 4, pos2.getZ() >> 4);
            }

            callbackInfoReturnable4.setReturnValue(true);
         }
      } else {
         callbackInfoReturnable4.setReturnValue(true);
      }
   }

   @Inject(
      method = {"interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onInteractBlock3(ClientPlayerEntity player5, Hand hand3, BlockHitResult blockHitResult2, CallbackInfoReturnable<ActionResult> callbackInfoReturnable5) {
      FakeSpawnerController fakeSpawnerController4 = FakeSpawnerController.getInstance();
      if (fakeSpawnerController4.isActive() && player5 != null && blockHitResult2 != null) {
         if (FakeSpawnerTransaction.isActive() || fakeSpawnerController4.isHiddenIndex(hand3 == Hand.MAIN_HAND ? player5.getInventory().getSelectedSlot() : 40)) {
            callbackInfoReturnable5.setReturnValue(ActionResult.PASS);
            return;
         }

         BlockPos pos3 = blockHitResult2.getBlockPos().toImmutable();
         int i5 = hand3 == Hand.MAIN_HAND ? player5.getInventory().getSelectedSlot() : 40;
         if (fakeSpawnerController4.isFakeAt(pos3)) {
            if (fakeSpawnerController4.hasPile(pos3)) {
               callbackInfoReturnable5.setReturnValue(ActionResult.SUCCESS);
               return;
            }

            if (!fakeSpawnerController4.tryAddToPile(pos3, player5.getStackInHand(hand3), i5, player5.isSneaking() || MinecraftClient.getInstance().options.sneakKey.isPressed())) {
               MinecraftClient.getInstance().execute(() -> fakeSpawnerController4.openSpawnerMenu(pos3));
            } else if (player5.isSneaking() || MinecraftClient.getInstance().options.sneakKey.isPressed()) {
               fakeSpawnerController4.updateBreakProgress(pos3.offset(blockHitResult2.getSide()));
            }

            callbackInfoReturnable5.setReturnValue(ActionResult.SUCCESS);
            return;
         }

         if (!fakeSpawnerController4.isFakeItemActive(player5.getStackInHand(hand3)) && fakeSpawnerController4.catalogFor(player5.getStackInHand(hand3).getItem()) != null) {
            ItemPlacementContext itemPlacementContext2 = new ItemPlacementContext(player5, hand3, player5.getStackInHand(hand3), blockHitResult2);
            if (itemPlacementContext2.canPlace()) {
               fakeSpawnerController4.removeSpawner(itemPlacementContext2.getBlockPos().toImmutable());
            }

            return;
         }

         if (fakeSpawnerController4.isFakeItemActive(player5.getStackInHand(hand3))) {
            ItemPlacementContext itemPlacementContext = new ItemPlacementContext(player5, hand3, player5.getStackInHand(hand3), blockHitResult2);
            if (itemPlacementContext.canPlace()) {
               fakeSpawnerController4.addToPile(
                  itemPlacementContext.getBlockPos().toImmutable(),
                  player5.getStackInHand(hand3),
                  i5,
                  player5.isSneaking() || MinecraftClient.getInstance().options.sneakKey.isPressed()
               );
            }

            return;
         }
      }
   }

   @Inject(
      method = {"interactBlock(Lnet/minecraft/client/network/ClientPlayerEntity;Lnet/minecraft/util/Hand;Lnet/minecraft/util/hit/BlockHitResult;)Lnet/minecraft/util/ActionResult;"},
      at = {@At("RETURN")}
   )
   private void onInteractBlock(ClientPlayerEntity player6, Hand hand4, BlockHitResult blockHitResult3, CallbackInfoReturnable<ActionResult> callbackInfoReturnable6) {
      FakeSpawnerController fakeSpawnerController5 = FakeSpawnerController.getInstance();
      if (((ActionResult)callbackInfoReturnable6.getReturnValue()).isAccepted()) {
         fakeSpawnerController5.restoreHidden();
      }

      boolean flag2 = fakeSpawnerController5.isFakeItemActive(player6.getStackInHand(hand4));
      if (flag2
         && ((ActionResult)callbackInfoReturnable6.getReturnValue()).isAccepted()
         && this.intValue > 1
         && player6.getStackInHand(hand4).getCount() == this.intValue - 1
         && fakeSpawnerController5.isFakeItemActive(player6.getStackInHand(hand4))) {
         fakeSpawnerController5.selectHand(hand4);
      }
   }

   @Inject(
      method = {"breakBlock(Lnet/minecraft/util/math/BlockPos;)Z"},
      at = {@At("RETURN")}
   )
   private void onBreakBlock(BlockPos pos4, CallbackInfoReturnable<Boolean> callbackInfoReturnable7) {
      FakeSpawnerController fakeSpawnerController6 = FakeSpawnerController.getInstance();
      if (fakeSpawnerController6.isActive() && (Boolean)callbackInfoReturnable7.getReturnValue()) {
         fakeSpawnerController6.onBreakConfirmed(pos4);
      }
   }

   @WrapOperation(
      method = {"attackBlock(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z", "updateBlockBreakingProgress(Lnet/minecraft/util/math/BlockPos;Lnet/minecraft/util/math/Direction;)Z"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/world/ClientWorld;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"
      )}
   )
   private BlockState wrapAttackBlock(ClientWorld world2, BlockPos pos5, Operation<BlockState> operation2) {
      return FakeSpawnerController.getInstance().worldState(world2, pos5, (BlockState)operation2.call(new Object[]{world2, pos5}));
   }

   @WrapOperation(
      method = {"breakBlock(Lnet/minecraft/util/math/BlockPos;)Z"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/world/World;getBlockState(Lnet/minecraft/util/math/BlockPos;)Lnet/minecraft/block/BlockState;"
      )}
   )
   private BlockState wrapBreakBlock(World world3, BlockPos pos6, Operation<BlockState> operation3) {
      return FakeSpawnerController.getInstance().worldState(world3, pos6, (BlockState)operation3.call(new Object[]{world3, pos6}));
   }

   @Inject(
      method = {"clickSlot(IIILnet/minecraft/screen/slot/SlotActionType;Lnet/minecraft/entity/player/PlayerEntity;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onClickSlot(int i6, int i7, int i8, SlotActionType slotActionType2, PlayerEntity player7, CallbackInfo callbackInfo3) {
      if (MinecraftClient.getInstance().currentScreen instanceof SpawnerLootScreen
         || MinecraftClient.getInstance().currentScreen instanceof AuctionConfirmScreen) {
         callbackInfo3.cancel();
      } else if (i6 < 0 && player7 != null) {
         player7.currentScreenHandler.onSlotClick(i7, i8, slotActionType2, player7);
         callbackInfo3.cancel();
      }
   }
}
