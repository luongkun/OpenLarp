package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBufferSlice;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.systems.RenderPass;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.textures.GpuTextureView;
import java.util.List;
import java.util.OptionalDouble;
import java.util.OptionalInt;
import java.util.function.Consumer;
import net.minecraft.client.gl.Framebuffer;
import net.minecraft.client.gl.GpuSampler;
import net.minecraft.client.gl.ScissorState;
import net.minecraft.client.render.OutputTarget;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import org.joml.Matrix4fStack;
import org.joml.Vector3f;
import org.joml.Vector4f;

public record ImmediateMaterialState(
   RenderPipeline pipeline,
   OutputTarget outputTarget,
   GpuBufferSlice dynamicTransforms,
   ScissorState scissorState,
   List<ImmediateMaterialState.Snapshot> textures
) {
   public static ImmediateMaterialState prepare(RenderLayer renderLayer) {
      RenderSetup renderSetup2 = renderLayer.renderSetup;
      Matrix4fStack matrix4fStack = RenderSystem.getModelViewStack();
      Consumer consumer = renderSetup2.layeringTransform.getTransform();
      if (consumer != null) {
         matrix4fStack.pushMatrix();
         consumer.accept(matrix4fStack);
      }

      ImmediateMaterialState immediateMaterialState;
      try {
         GpuBufferSlice gpuBufferSlice = RenderSystem.getDynamicUniforms()
            .write(RenderSystem.getModelViewMatrix(), new Vector4f(1.0F), new Vector3f(), renderSetup2.textureTransform.getTransformSupplier());
         List list = renderSetup2.resolveTextures()
            .entrySet()
            .stream()
            .map(arg -> new ImmediateMaterialState.Snapshot(arg.getKey(), arg.getValue().textureView(), arg.getValue().sampler()))
            .toList();
         ScissorState scissorState2 = RenderSystem.getScissorStateForRenderTypeDraws();
         ScissorState scissorState3 = new ScissorState();
         if (scissorState2.isEnabled()) {
            scissorState3.enable(scissorState2.getX(), scissorState2.getY(), scissorState2.getWidth(), scissorState2.getHeight());
         }

         immediateMaterialState = new ImmediateMaterialState(renderLayer.getRenderPipeline(), renderSetup2.outputTarget, gpuBufferSlice, scissorState3, list);
      } finally {
         if (consumer != null) {
            matrix4fStack.popMatrix();
         }
      }

      return immediateMaterialState;
   }

   public void drawFromBuffer(MeshUploadBuffer.UploadedMesh uploadedMesh) {
      Framebuffer framebuffer = this.outputTarget.getFramebuffer();
      GpuTextureView gpuTextureView = RenderSystem.outputColorTextureOverride != null ? RenderSystem.outputColorTextureOverride : framebuffer.getColorAttachmentView();
      GpuTextureView gpuTextureView2 = !framebuffer.useDepthAttachment
         ? null
         : (RenderSystem.outputDepthTextureOverride != null ? RenderSystem.outputDepthTextureOverride : framebuffer.getDepthAttachmentView());

      try (RenderPass renderPass = RenderSystem.getDevice()
            .createCommandEncoder()
            .createRenderPass(() -> "Larp immediate material " + this.pipeline.getLocation(), gpuTextureView, OptionalInt.empty(), gpuTextureView2, OptionalDouble.empty())) {
         renderPass.setPipeline(this.pipeline);
         if (this.scissorState.isEnabled()) {
            renderPass.enableScissor(this.scissorState.getX(), this.scissorState.getY(), this.scissorState.getWidth(), this.scissorState.getHeight());
         }

         RenderSystem.bindDefaultUniforms(renderPass);
         renderPass.setUniform("DynamicTransforms", this.dynamicTransforms);

         for (ImmediateMaterialState.Snapshot snapshot : this.textures) {
            renderPass.bindTexture(snapshot.name(), snapshot.textureView(), snapshot.sampler());
         }

         renderPass.setVertexBuffer(0, uploadedMesh.vertexBuffer());
         renderPass.setIndexBuffer(uploadedMesh.indexBuffer(), uploadedMesh.indexType());
         renderPass.drawIndexed(uploadedMesh.baseVertex(), uploadedMesh.firstIndex(), uploadedMesh.indexCount(), 1);
      }
   }

   public record Snapshot(String name, GpuTextureView textureView, GpuSampler sampler) {
   }
}
