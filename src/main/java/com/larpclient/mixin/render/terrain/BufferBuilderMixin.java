package com.larpclient.mixin.render.terrain;

import com.larpclient.TerrainMaterialClassifier;
import net.minecraft.client.render.BufferBuilder;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.ModifyVariable;

@Mixin({BufferBuilder.class})
public abstract class BufferBuilderMixin {
   @ModifyVariable(
      method = {"vertex(FFFIFFIIFFF)V"},
      at = {@At("HEAD")},
      argsOnly = true,
      ordinal = 0
   )
   private int modifyVarVertex(int i, float f, float f2, float f3) {
      return TerrainMaterialClassifier.pack(i, f, f2, f3);
   }
}
