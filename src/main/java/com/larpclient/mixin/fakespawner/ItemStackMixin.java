package com.larpclient.mixin.fakespawner;

import com.larpclient.AuctionMenuText;
import com.larpclient.FakeSpawnerBones;
import com.larpclient.FakeSpawnerController;
import com.larpclient.RenderPassFlag;
import com.larpclient.Sha256Digest;
import com.larpclient.SpawnerEntityCatalog;
import java.util.ArrayList;
import java.util.Collection;
import java.util.List;
import java.util.Locale;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.entity.player.PlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.item.Item.TooltipContext;
import net.minecraft.item.tooltip.TooltipType;
import net.minecraft.text.Text;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin({ItemStack.class})
public abstract class ItemStackMixin implements Sha256Digest.Callback, FakeSpawnerBones.BoneFlagAccess {
   @Unique
   private boolean flag;
   @Unique
   private boolean y;
   @Unique
   private boolean flag2;

   @Override
   public boolean fakeSpawner$isPreview() {
      return this.flag2;
   }

   @Override
   public void fakeSpawner$setPreview(boolean flag3) {
      this.flag2 = flag3;
   }

   @Override
   public boolean fakeElytra$isRealPurchase() {
      return this.flag;
   }

   @Override
   public void fakeElytra$setRealPurchase(boolean flag4) {
      this.flag = flag4;
   }

   @Override
   public boolean fakeSpawner$isWithdrawnBone() {
      return this.y;
   }

   @Override
   public void fakeSpawner$setWithdrawnBone(boolean flag5) {
      this.y = flag5;
   }

   @Inject(
      method = {"copy()Lnet/minecraft/item/ItemStack;", "copyWithCount(I)Lnet/minecraft/item/ItemStack;", "split(I)Lnet/minecraft/item/ItemStack;"},
      at = {@At("RETURN")}
   )
   private void onCopy(CallbackInfoReturnable<ItemStack> callbackInfoReturnable) {
      Sha256Digest.setRealPurchase((ItemStack)callbackInfoReturnable.getReturnValue(), this.flag);
      FakeSpawnerBones.setWithdrawn((ItemStack)callbackInfoReturnable.getReturnValue(), this.y);
      if (this.flag2) {
         Sha256Digest.markPreview((ItemStack)callbackInfoReturnable.getReturnValue());
      }
   }

   @Inject(
      method = {"getName()Lnet/minecraft/text/Text;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetName(CallbackInfoReturnable<Text> callbackInfoReturnable2) {
      FakeSpawnerController fakeSpawnerController = FakeSpawnerController.getInstance();
      ItemStack stack = (ItemStack)((ItemStack) (Object) this);
      if (fakeSpawnerController.isFakeItemActive(stack)) {
         callbackInfoReturnable2.setReturnValue(fakeSpawnerController.spawnerName(stack));
      }
   }

   @Inject(
      method = {"hasGlint()Z"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onHasGlint(CallbackInfoReturnable<Boolean> callbackInfoReturnable3) {
      FakeSpawnerController fakeSpawnerController2 = FakeSpawnerController.getInstance();
      if (fakeSpawnerController2.isFakeItemActive((ItemStack)((ItemStack) (Object) this))) {
         callbackInfoReturnable3.setReturnValue(fakeSpawnerController2.isGlinting());
      }
   }

   @Inject(
      method = {"getTooltip(Lnet/minecraft/item/Item$TooltipContext;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/item/tooltip/TooltipType;)Ljava/util/List;"},
      at = {@At("HEAD")},
      cancellable = true
   )
   private void onGetTooltip(TooltipContext tooltipContext, PlayerEntity player2, TooltipType tooltipType, CallbackInfoReturnable<List<Text>> callbackInfoReturnable4) {
      ItemStack stack2 = (ItemStack)((ItemStack) (Object) this);
      FakeSpawnerController fakeSpawnerController3 = FakeSpawnerController.getInstance();
      if (fakeSpawnerController3.isFakeItemActive(stack2)) {
         ArrayList list = new ArrayList();
         list.add(fakeSpawnerController3.spawnerName(stack2));
         list.addAll(fakeSpawnerController3.buildLootLore(stack2, !RenderPassFlag.isActive(), tooltipType != null && tooltipType.isAdvanced()));
         callbackInfoReturnable4.setReturnValue(list);
      } else if (fakeSpawnerController3.isFakeSellable(stack2)) {
         callbackInfoReturnable4.setReturnValue(fakeSpawnerController3.tooltipFor(stack2, false));
      }
   }

   @Inject(
      method = {"getTooltip(Lnet/minecraft/item/Item$TooltipContext;Lnet/minecraft/entity/player/PlayerEntity;Lnet/minecraft/item/tooltip/TooltipType;)Ljava/util/List;"},
      at = {@At("RETURN")},
      cancellable = true
   )
   private void onGetTooltip2(TooltipContext tooltipContext2, PlayerEntity player3, TooltipType tooltipType2, CallbackInfoReturnable<List<Text>> callbackInfoReturnable5) {
      ItemStack stack3 = (ItemStack)((ItemStack) (Object) this);
      FakeSpawnerController fakeSpawnerController4 = FakeSpawnerController.getInstance();
      if (fakeSpawnerController4.isActive() && !AuctionMenuText.isRealPurchase(stack3) && !RenderPassFlag.isActive()) {
         long l = AuctionMenuText.isSellSlot(stack3)
            ? AuctionMenuText.inventoryWorth()
            : (!SpawnerEntityCatalog.isDropItem(stack3.getItem()) && !stack3.contains(DataComponentTypes.CONTAINER) ? 0L : fakeSpawnerController4.worthOf(stack3));
         if (l > 0L) {
            ArrayList list2 = new ArrayList((Collection)callbackInfoReturnable5.getReturnValue());
            list2.removeIf(arg -> {
               String text2 = ((Text)arg).getString().trim().toLowerCase(Locale.ROOT);
               return text2.startsWith("worth:") || text2.startsWith("~$") || text2.contains("$");
            });
            list2.add(Math.min(1, list2.size()), fakeSpawnerController4.shortPriceText(l));
            callbackInfoReturnable5.setReturnValue(list2);
         }
      }
   }
}
