package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.InteractionCoordinator;
import com.larpclient.ToolSelector;
import java.util.ArrayList;
import net.minecraft.block.BlockState;
import net.minecraft.entity.player.PlayerInventory;
import net.minecraft.item.ItemStack;
import net.minecraft.util.hit.BlockHitResult;
import net.minecraft.util.hit.HitResult.Type;
import net.minecraft.util.math.BlockPos;

public final class AutoTool extends Module {
   private static AutoTool autoTool;
   private final BooleanSetting switchBack = this.addSetting(new BooleanSetting("Switch Back", "Restore the previous slot after mining", true));
   private final BooleanSetting protectTools = this.addSetting(new BooleanSetting("Protect Tools", "Avoid tools with only one durability remaining", true));
   private final ToolSelector.SwapState swapState = new ToolSelector.SwapState();
   private Object lock;
   private Object lock2;
   private int intValue = -1;
   private ItemStack itemStack;

   public AutoTool() {
      super("AutoTool", "Select the best hotbar tool while mining", Category.PLAYER, -1);
      autoTool = this;
   }

   @Override
   public void onEnable() {
      this.swapState.restoreSlot(-1, false);
      this.intValue = -1;
      this.itemStack = null;
      this.lock = getMc().world;
      this.lock2 = getMc().player;
      ClientLog.info("AutoTool", "AutoTool active: hotbar tools, harvestability, Efficiency and durability protection");
   }

   @Override
   public void onDisable() {
      this.selectBestTool();
   }

   private boolean canSwitch() {
      return InteractionCoordinator.canAct()
         && !mc.player.isCreative()
         && !mc.player.isUsingItem()
         && mc.options.attackKey.isPressed()
         && mc.crosshairTarget instanceof BlockHitResult blockHitResult
         && blockHitResult.getType() == Type.BLOCK;
   }

   @Override
   public void onTick() {
      if (this.lock != getMc().world || this.lock2 != getMc().player) {
         this.swapState.restoreSlot(-1, false);
         this.intValue = -1;
         this.itemStack = null;
         this.lock = mc.world;
         this.lock2 = mc.player;
      }

      if (!this.canSwitch()) {
         this.selectBestTool();
      }
   }

   private void selectBestTool() {
      if (getMc().world == this.lock && mc.player == this.lock2 && mc.player != null) {
         PlayerInventory playerInventory = mc.player.getInventory();
         playerInventory.setSelectedSlot(
            this.swapState
               .restoreSlot(playerInventory.getSelectedSlot(), this.switchBack.getValue() && this.intValue >= 0 && playerInventory.getStack(this.intValue) == this.itemStack)
         );
      } else {
         this.swapState.restoreSlot(-1, false);
      }

      this.intValue = -1;
      this.itemStack = null;
   }

   public static boolean isSwitching(BlockPos pos) {
      if (autoTool != null && autoTool.isEnabled()) {
         AutoTool autoTool2 = autoTool;
         if (autoTool2 != null && autoTool2.isRuntimeActive() && !InteractionCoordinator.isBusy() && autoTool2.canSwitch()) {
            if (autoTool2.lock == getMc().world && autoTool2.lock2 == getMc().player) {
               if (!(mc.crosshairTarget instanceof BlockHitResult blockHitResult2 && blockHitResult2.getBlockPos().equals(pos) && mc.world.isChunkLoaded(pos))) {
                  return false;
               } else if (!mc.player.isBlockBreakingRestricted(mc.world, pos, mc.interactionManager.getCurrentGameMode())
                  && mc.world.getWorldBorder().contains(pos)) {
                  BlockState state = mc.world.getBlockState(pos);
                  if (!state.isAir() && !(state.getHardness(mc.world, pos) <= 0.0F)) {
                     PlayerInventory playerInventory2 = mc.player.getInventory();
                     ArrayList list = new ArrayList(9);

                     for (int i = 0; i < 9; i++) {
                        list.add(ToolSelector.score(playerInventory2.getStack(i), state, autoTool2.protectTools.getValue()));
                     }

                     int i3 = playerInventory2.getSelectedSlot();
                     if (autoTool2.intValue == i3 && playerInventory2.getStack(i3) != autoTool2.itemStack) {
                        autoTool2.swapState.reset();
                     }

                     int i2 = autoTool2.swapState.swapTo(i3, ToolSelector.bestSlot(list, i3));
                     if (i2 != i3) {
                        playerInventory2.setSelectedSlot(i2);
                        autoTool2.intValue = i2;
                        autoTool2.itemStack = playerInventory2.getStack(i2);
                     }

                     return i2 != i3;
                  } else {
                     return false;
                  }
               } else {
                  return false;
               }
            } else {
               return false;
            }
         } else {
            return false;
         }
      } else {
         return false;
      }
   }
}
