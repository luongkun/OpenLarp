package com.larpclient;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.LinkedHashMap;
import java.util.Map.Entry;
import java.util.function.UnaryOperator;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.VertexConsumer;

public final class EffectDrawBuffers implements AutoCloseable {
   private final MeshUploadBuffer meshUploadBuffer = new MeshUploadBuffer(() -> "Larp effects", 524288);
   private final LinkedHashMap<RenderLayer, MeshUploadBuffer.Builder> builderByRenderLayer = new LinkedHashMap<>();
   private RenderLayer renderLayer;
   private VertexConsumer vertexConsumer;

   public VertexConsumer consumerFor(RenderLayer renderLayer2) {
      if (renderLayer2 == this.renderLayer && this.vertexConsumer != null) {
         return this.vertexConsumer;
      } else {
         this.renderLayer = renderLayer2;
         return this.vertexConsumer = this.meshUploadBuffer
            .consumerOf(
               this.builderByRenderLayer
                  .computeIfAbsent(
                     renderLayer2,
                     arg -> this.meshUploadBuffer
                        .builder(
                           arg.getVertexFormat(), arg.getDrawMode(), arg.isTranslucent() ? RenderSystem.getProjectionType().getVertexSorter() : null
                        )
                  )
            );
      }
   }

   public void flush() {
      this.flushWith(UnaryOperator.identity());
   }

   public void flushWith(UnaryOperator<ImmediateMaterialState> unaryOperator) {
      if (!this.builderByRenderLayer.isEmpty()) {
         this.renderLayer = null;
         this.vertexConsumer = null;

         try {
            this.meshUploadBuffer.upload();

            for (Entry entry : this.builderByRenderLayer.entrySet()) {
               if (!isGlint((RenderLayer)entry.getKey())) {
                  MeshUploadBuffer.UploadedMesh uploadedMesh = this.meshUploadBuffer.meshOf((MeshUploadBuffer.Builder)entry.getValue());
                  if (uploadedMesh != null) {
                     ImmediateMaterialState immediateMaterialState = unaryOperator.apply(ImmediateMaterialState.prepare((RenderLayer)entry.getKey()));
                     if (!JumpRingRenderer.drawRings(immediateMaterialState, uploadedMesh) && !SoftParticlePipeline.draw(immediateMaterialState, uploadedMesh)) {
                        immediateMaterialState.drawFromBuffer(uploadedMesh);
                     }

                     DebugProfiler.addTime("Effect draw groups", 1L);
                  }
               }
            }

            for (Entry entry2 : this.builderByRenderLayer.entrySet()) {
               if (isGlint((RenderLayer)entry2.getKey())) {
                  MeshUploadBuffer.UploadedMesh uploadedMesh2 = this.meshUploadBuffer.meshOf((MeshUploadBuffer.Builder)entry2.getValue());
                  if (uploadedMesh2 != null) {
                     ImmediateMaterialState immediateMaterialState2 = unaryOperator.apply(ImmediateMaterialState.prepare((RenderLayer)entry2.getKey()));
                     if (!JumpRingRenderer.drawRings(immediateMaterialState2, uploadedMesh2) && !SoftParticlePipeline.draw(immediateMaterialState2, uploadedMesh2)) {
                        immediateMaterialState2.drawFromBuffer(uploadedMesh2);
                     }

                     DebugProfiler.addTime("Effect draw groups", 1L);
                  }
               }
            }
         } finally {
            this.builderByRenderLayer.clear();
            this.meshUploadBuffer.clear();
         }
      }
   }

   static boolean isGlint(RenderLayer renderLayer3) {
      return renderLayer3.getRenderPipeline() == RenderPipelines.GLINT;
   }

   public void clear() {
      this.renderLayer = null;
      this.vertexConsumer = null;
      this.builderByRenderLayer.clear();
      this.meshUploadBuffer.clear();
   }

   public void close2() {
      this.builderByRenderLayer.clear();
      this.renderLayer = null;
      this.vertexConsumer = null;
      this.meshUploadBuffer.close2();
   }

   @Override
   public void close() {
      this.meshUploadBuffer.close();
   }
}
