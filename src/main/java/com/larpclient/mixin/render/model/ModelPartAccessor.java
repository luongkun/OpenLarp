package com.larpclient.mixin.render.model;

import java.util.List;
import java.util.Map;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPart.Cuboid;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({ModelPart.class})
public interface ModelPartAccessor {
   @Accessor("children")
   Map<String, ModelPart> larpWalkChildren();

   @Accessor("cuboids")
   List<Cuboid> larpWalkCubes();
}
