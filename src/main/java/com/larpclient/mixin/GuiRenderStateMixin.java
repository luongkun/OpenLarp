package com.larpclient.mixin;

import com.larpclient.ClientLog;
import com.larpclient.GuiWarp;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import java.util.Arrays;
import java.util.List;
import net.minecraft.client.gui.render.state.GuiRenderState;
import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin({GuiRenderState.class})
public abstract class GuiRenderStateMixin implements GuiWarp.WarpHooks {
   @Unique
   private static final int INT_VALUE = 4;
   @Shadow
   @Final
   private List<?> rootLayers;
   @Unique
   private final int[] ints = new int[4];
   @Unique
   private final int[] ints2 = new int[4];
   @Unique
   private final GuiWarp.Warp[] warps = new GuiWarp.Warp[4];
   @Unique
   private final boolean[] y = new boolean[4];
   @Unique
   private int intValue;
   @Unique
   private int intValue2;
   @Unique
   private static boolean flag;

   @Override
   public void larpWarpBegin(GuiWarp.Warp warp, boolean flag2) {
      if (this.intValue == 4) {
         this.intValue2++;
         if (!flag) {
            flag = true;
            ClientLog.warn("GUI", "More than {} projected GUI ranges in one frame; extra content stays flat", 4);
         }
      } else {
         int i = this.intValue++;
         this.ints[i] = this.rootLayers.size();
         this.ints2[i] = Integer.MAX_VALUE;
         this.warps[i] = warp;
         this.y[i] = flag2;
      }
   }

   @Override
   public void larpWarpEnd() {
      if (this.intValue2 > 0) {
         this.intValue2--;
      } else if (this.intValue > 0) {
         this.ints2[this.intValue - 1] = this.rootLayers.size();
      }
   }

   @Inject(
      method = {"clear()V"},
      at = {@At("HEAD")}
   )
   private void onClear(CallbackInfo callbackInfo) {
      Arrays.fill(this.warps, null);
      this.intValue = this.intValue2 = 0;
   }

   @WrapOperation(
      method = {"forEachLayer(Ljava/util/function/Consumer;Lnet/minecraft/client/gui/render/state/GuiRenderState$LayerFilter;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Ljava/util/List;get(I)Ljava/lang/Object;"
      )}
   )
   private Object wrapForEachLayer(List<?> list, int i2, Operation<Object> operation) {
      int i3 = -1;

      for (int i4 = 0; i4 < this.intValue; i4++) {
         if (i2 >= this.ints[i4] && i2 < this.ints2[i4]) {
            i3 = i4;
            break;
         }
      }

      if (i3 < 0) {
         GuiWarp.setPanel(-1, null, false);
      } else {
         GuiWarp.setPanel(i2 - this.ints[i3], this.warps[i3], this.y[i3]);
      }

      return operation.call(new Object[]{list, i2});
   }

   @Inject(
      method = {"forEachLayer(Ljava/util/function/Consumer;Lnet/minecraft/client/gui/render/state/GuiRenderState$LayerFilter;)V"},
      at = {@At("RETURN")}
   )
   private void onForEachLayer(CallbackInfo callbackInfo2) {
      GuiWarp.setPanel(-1, null, false);
   }
}
