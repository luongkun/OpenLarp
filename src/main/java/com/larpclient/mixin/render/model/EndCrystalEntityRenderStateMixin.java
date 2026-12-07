package com.larpclient.mixin.render.model;

import com.larpclient.CrystalIdAccess;
import net.minecraft.client.render.entity.state.EndCrystalEntityRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;

@Mixin({EndCrystalEntityRenderState.class})
public class EndCrystalEntityRenderStateMixin implements CrystalIdAccess {
   @Unique
   private int intValue = Integer.MIN_VALUE;

   @Override
   public int larpCrystalId() {
      return this.intValue;
   }

   @Override
   public void larpCrystalId(int i) {
      this.intValue = i;
   }
}
