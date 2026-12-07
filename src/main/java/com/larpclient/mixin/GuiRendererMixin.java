package com.larpclient.mixin;

import com.larpclient.GuiWarp;
import com.larpclient.RoundedShapePipeline;
import com.llamalad7.mixinextras.injector.wrapoperation.Operation;
import com.llamalad7.mixinextras.injector.wrapoperation.WrapOperation;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.gui.render.GuiRenderer;
import net.minecraft.client.gui.render.state.SimpleGuiElementRenderState;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.Window;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;

@Mixin({GuiRenderer.class})
public abstract class GuiRendererMixin {
   @WrapOperation(
      method = {"prepareSimpleElement(Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;pipeline()Lcom/mojang/blaze3d/pipeline/RenderPipeline;"
      )}
   )
   private RenderPipeline wrapPrepareSimpleElement3(SimpleGuiElementRenderState simpleGuiElementRenderState, Operation<RenderPipeline> operation) {
      RenderPipeline renderPipeline = (RenderPipeline)operation.call(new Object[]{simpleGuiElementRenderState});
      if (GuiWarp.getWarp() == null) {
         return renderPipeline;
      } else {
         RenderPipeline renderPipeline2 = RoundedShapePipeline.resolve(renderPipeline);
         return renderPipeline2 != null ? renderPipeline2 : renderPipeline;
      }
   }

   @WrapOperation(
      method = {"prepareSimpleElement(Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;setupVertices(Lnet/minecraft/client/render/VertexConsumer;)V"
      )}
   )
   private void wrapPrepareSimpleElement2(SimpleGuiElementRenderState simpleGuiElementRenderState2, VertexConsumer consumer, Operation<Void> operation2) {
      GuiWarp.Warp warp = GuiWarp.getWarp();
      if (warp == null) {
         operation2.call(new Object[]{simpleGuiElementRenderState2, consumer});
      } else {
         RenderPipeline renderPipeline3 = simpleGuiElementRenderState2.pipeline();
         GuiWarp.ClipMode clipMode = !RoundedShapePipeline.isRoundedPipeline(renderPipeline3)
            ? GuiWarp.ClipMode.PLAIN
            : (RoundedShapePipeline.resolve(renderPipeline3) != null ? GuiWarp.ClipMode.SIZED : GuiWarp.ClipMode.CORNERS);
         GuiWarp.WarpingVertexConsumer warpingVertexConsumer = GuiWarp.wrap(consumer, warp, renderPipeline3.getVertexFormatMode() == DrawMode.QUADS, simpleGuiElementRenderState2.scissorArea(), clipMode);

         try {
            operation2.call(new Object[]{simpleGuiElementRenderState2, warpingVertexConsumer});
         } finally {
            warpingVertexConsumer.flush();
         }
      }
   }

   @WrapOperation(
      method = {"prepareSimpleElement(Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;)V"},
      at = {@At(
         value = "INVOKE",
         target = "Lnet/minecraft/client/gui/render/state/SimpleGuiElementRenderState;scissorArea()Lnet/minecraft/client/gui/ScreenRect;"
      )}
   )
   private ScreenRect wrapPrepareSimpleElement(SimpleGuiElementRenderState simpleGuiElementRenderState3, Operation<ScreenRect> operation3) {
      GuiWarp.Warp warp2 = GuiWarp.getWarp();
      ScreenRect screenRect = (ScreenRect)operation3.call(new Object[]{simpleGuiElementRenderState3});
      if (warp2 != null && screenRect != null) {
         Window window = MinecraftClient.getInstance().getWindow();
         return warp2.warpedRect(screenRect, window.getScaledWidth(), window.getScaledHeight());
      } else {
         return screenRect;
      }
   }
}
