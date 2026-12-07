package com.larpclient.mixin;

import net.minecraft.client.gui.screen.ingame.HandledScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

@Mixin({HandledScreen.class})
public interface HandledScreenHooksAccessor {
   @Accessor("x")
   int larpLeftPos();

   @Accessor("y")
   int larpTopPos();

   @Accessor("backgroundWidth")
   int larpImageWidth();

   @Accessor("backgroundHeight")
   int larpImageHeight();
}
