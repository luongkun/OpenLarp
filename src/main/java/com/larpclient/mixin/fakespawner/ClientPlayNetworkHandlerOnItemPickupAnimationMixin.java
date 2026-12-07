package com.larpclient.mixin.fakespawner;

import com.larpclient.DonutAuctionApi;
import com.larpclient.FakePaymentNotice;
import com.larpclient.FakeSpawnerBones;
import com.larpclient.FakeSpawnerController;
import com.larpclient.FakeSpawnerDrops;
import com.larpclient.FakeSpawnerTransaction;
import com.larpclient.RealStackExemptions;
import com.larpclient.Sha256Digest;
import com.larpclient.ShopPurchaseController;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.HashMap;
import java.util.Map;
import java.util.Map.Entry;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayNetworkHandler;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.world.ClientWorld;
import net.minecraft.entity.ItemEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.network.packet.s2c.play.GameMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.ItemPickupAnimationS2CPacket;
import net.minecraft.network.packet.s2c.play.OpenScreenS2CPacket;
import net.minecraft.network.packet.s2c.play.OverlayMessageS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundFromEntityS2CPacket;
import net.minecraft.network.packet.s2c.play.PlaySoundS2CPacket;
import net.minecraft.network.packet.s2c.play.ProfilelessChatMessageS2CPacket;
import net.minecraft.sound.SoundCategory;
import net.minecraft.sound.SoundEvent;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({ClientPlayNetworkHandler.class})
public abstract class ClientPlayNetworkHandlerOnItemPickupAnimationMixin {
   @Unique
   private final Map<Integer, ItemStack> itemStackByInteger = new HashMap<>();

   @WrapOperation(
      method = {"onItemPickupAnimation(Lnet/minecraft/network/packet/s2c/play/ItemPickupAnimationS2CPacket;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/world/ClientWorld;playSoundClient(DDDLnet/minecraft/sound/SoundEvent;Lnet/minecraft/sound/SoundCategory;FFZ)V"
      )}
   )
   private void wrapOnItemPickupAnimation(
      ClientWorld world2,
      double d,
      double d2,
      double d3,
      SoundEvent soundEvent,
      SoundCategory soundCategory,
      float f,
      float f2,
      boolean flag,
      Operation<Void> operation,
      ItemPickupAnimationS2CPacket itemPickupAnimationS2CPacket
   ) {
      ClientPlayerEntity player2 = MinecraftClient.getInstance().player;
      boolean flag2 = player2 != null
         && itemPickupAnimationS2CPacket.getCollectorEntityId() == player2.getId()
         && world2.getEntityById(itemPickupAnimationS2CPacket.getEntityId()) instanceof ItemEntity itemEntity
         && FakeSpawnerController.getInstance().isFakeItemEntity(itemEntity);
      if (!flag2) {
         operation.call(new Object[]{world2, d, d2, d3, soundEvent, soundCategory, f, f2, flag});
      }
   }

   @Inject(
      method = {"onItemPickupAnimation(Lnet/minecraft/network/packet/s2c/play/ItemPickupAnimationS2CPacket;)V"},
      at = {@At("HEAD")}
   )
   private void onOnItemPickupAnimation(ItemPickupAnimationS2CPacket itemPickupAnimationS2CPacket2, CallbackInfo callbackInfo) {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (client2.isOnThread()
         && client2.player != null
         && client2.world != null
         && itemPickupAnimationS2CPacket2.getCollectorEntityId() == client2.player.getId()
         && client2.world.getEntityById(itemPickupAnimationS2CPacket2.getEntityId()) instanceof ItemEntity itemEntity2) {
         FakeSpawnerDrops.maskDrop(itemEntity2);
         if (Sha256Digest.isRealPurchase(itemEntity2.getStack())) {
            RealStackExemptions.exempt(itemEntity2.getStack(), itemPickupAnimationS2CPacket2.getStackAmount());
         }
      }
   }

   @Inject(
      method = {"onInventory(Lnet/minecraft/network/packet/s2c/play/InventoryS2CPacket;)V", "onScreenHandlerSlotUpdate(Lnet/minecraft/network/packet/s2c/play/ScreenHandlerSlotUpdateS2CPacket;)V", "onSetPlayerInventory(Lnet/minecraft/network/packet/s2c/play/SetPlayerInventoryS2CPacket;)V", "onSetCursorItem(Lnet/minecraft/network/packet/s2c/play/SetCursorItemS2CPacket;)V"},
      at = {@At("HEAD")}
   )
   private void onOnInventory(CallbackInfo callbackInfo2) {
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (client3.isOnThread()) {
         this.itemStackByInteger.clear();
         if (client3.player != null) {
            for (int i = 0; i < client3.player.getInventory().size(); i++) {
               ItemStack stack = client3.player.getInventory().getStack(i);
               if (FakeSpawnerBones.isWithdrawn(stack)) {
                  this.itemStackByInteger.put(i, stack.copy());
               }
            }

            ItemStack stack2 = client3.player.currentScreenHandler.getCursorStack();
            if (FakeSpawnerBones.isWithdrawn(stack2)) {
               this.itemStackByInteger.put(-1, stack2.copy());
            }
         }
      }
   }

   @Unique
   private void restoreStacks() {
      MinecraftClient client4 = MinecraftClient.getInstance();
      if (client4.isOnThread() && client4.player != null) {
         for (Entry entry : this.itemStackByInteger.entrySet()) {
            ItemStack stack3 = (Integer) entry.getKey() == -1
               ? client4.player.currentScreenHandler.getCursorStack()
               : client4.player.getInventory().getStack((Integer)entry.getKey());
            if (ItemStack.areItemsAndComponentsEqual(stack3, (ItemStack)entry.getValue()) && stack3.getCount() <= ((ItemStack)entry.getValue()).getCount()) {
               FakeSpawnerBones.setWithdrawn(stack3, true);
            }
         }

         this.itemStackByInteger.clear();
      }
   }

   @Inject(
      method = {"onInventory(Lnet/minecraft/network/packet/s2c/play/InventoryS2CPacket;)V", "onScreenHandlerSlotUpdate(Lnet/minecraft/network/packet/s2c/play/ScreenHandlerSlotUpdateS2CPacket;)V", "onSetPlayerInventory(Lnet/minecraft/network/packet/s2c/play/SetPlayerInventoryS2CPacket;)V", "onSetCursorItem(Lnet/minecraft/network/packet/s2c/play/SetCursorItemS2CPacket;)V"},
      at = {@At("RETURN")}
   )
   private void onOnInventory2(CallbackInfo callbackInfo3) {
      this.restoreStacks();
      FakeSpawnerController.getInstance().markDirtyDebug();
      FakeSpawnerTransaction.resync();
      FakeSpawnerController.getInstance().refreshInventory();
      ShopPurchaseController.flush();
      RealStackExemptions.load();
   }

   @Inject(
      method = {"onGameMessage(Lnet/minecraft/network/packet/s2c/play/GameMessageS2CPacket;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnGameMessage(GameMessageS2CPacket gameMessageS2CPacket, CallbackInfo callbackInfo4) {
      if (FakeSpawnerController.getInstance().isActive()) {
         DonutAuctionApi.getZ().onChatMessage(gameMessageS2CPacket.content());
      }

      if (ShopPurchaseController.onChatMessage(gameMessageS2CPacket.content(), gameMessageS2CPacket.overlay()) || FakePaymentNotice.isPending(gameMessageS2CPacket.content(), gameMessageS2CPacket.overlay())) {
         callbackInfo4.cancel();
      }
   }

   @Inject(
      method = {"onProfilelessChatMessage(Lnet/minecraft/network/packet/s2c/play/ProfilelessChatMessageS2CPacket;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnProfilelessChatMessage(ProfilelessChatMessageS2CPacket profilelessChatMessageS2CPacket, CallbackInfo callbackInfo5) {
      if (FakeSpawnerController.getInstance().isActive()) {
         DonutAuctionApi.getZ().onChatMessage(profilelessChatMessageS2CPacket.message());
      }

      if (ShopPurchaseController.onChatMessage(profilelessChatMessageS2CPacket.message(), false) || FakePaymentNotice.isPending(profilelessChatMessageS2CPacket.message(), false)) {
         callbackInfo5.cancel();
      }
   }

   @Inject(
      method = {"onOverlayMessage(Lnet/minecraft/network/packet/s2c/play/OverlayMessageS2CPacket;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnOverlayMessage(OverlayMessageS2CPacket overlayMessageS2CPacket, CallbackInfo callbackInfo6) {
      if (ShopPurchaseController.onChatMessage(overlayMessageS2CPacket.text(), true) || FakePaymentNotice.isPending(overlayMessageS2CPacket.text(), true)) {
         callbackInfo6.cancel();
      }
   }

   @Inject(
      method = {"onOpenScreen(Lnet/minecraft/network/packet/s2c/play/OpenScreenS2CPacket;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnOpenScreen(OpenScreenS2CPacket openScreenS2CPacket, CallbackInfo callbackInfo7) {
      if (ShopPurchaseController.interceptMenu(openScreenS2CPacket)) {
         callbackInfo7.cancel();
      }
   }

   @Inject(
      method = {"onPlaySound(Lnet/minecraft/network/packet/s2c/play/PlaySoundS2CPacket;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnPlaySound(PlaySoundS2CPacket playSoundS2CPacket, CallbackInfo callbackInfo8) {
      ClientPlayerEntity player3 = MinecraftClient.getInstance().player;
      if (ShopPurchaseController.isPending() && player3 != null && player3.squaredDistanceTo(playSoundS2CPacket.getX(), playSoundS2CPacket.getY(), playSoundS2CPacket.getZ()) <= 16.0) {
         callbackInfo8.cancel();
      }
   }

   @Inject(
      method = {"onPlaySoundFromEntity(Lnet/minecraft/network/packet/s2c/play/PlaySoundFromEntityS2CPacket;)V"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onOnPlaySoundFromEntity(PlaySoundFromEntityS2CPacket playSoundFromEntityS2CPacket, CallbackInfo callbackInfo9) {
      ClientPlayerEntity player4 = MinecraftClient.getInstance().player;
      if (ShopPurchaseController.isPending() && player4 != null && playSoundFromEntityS2CPacket.getEntityId() == player4.getId()) {
         callbackInfo9.cancel();
      }
   }
}
