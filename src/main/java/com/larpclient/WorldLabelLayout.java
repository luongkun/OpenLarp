package com.larpclient;

import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.pipeline.RenderPipeline.UniformDescription;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gl.UniformType;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.util.Identifier;

public final class WorldLabelLayout {
   public static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
      .withLocation(Identifier.of("larp-client", "world"))
      .build();
   public static final RenderPipeline RENDER_PIPELINE2 = createPipeline("horizontal", "blur_h", false);
   public static final RenderPipeline RENDER_PIPELINE3 = createPipeline("vertical", "blur_v", false);
   public static final RenderPipeline RENDER_PIPELINE4 = createPipeline("copy", "copy", false);
   public static final RenderPipeline RENDER_PIPELINE5 = createPipeline("composite", "bloom", true);

   private static RenderPipeline createPipeline(String text, String text2, boolean flag) {
      Builder builder2 = RenderPipeline.builder().withSampler("Source");
      if (!text2.equals("copy")) {
         builder2.withUniform("PostParameters", UniformType.UNIFORM_BUFFER);
      }

      if (flag) {
         builder2.withBlend(BlendFunction.ADDITIVE);
      }

      return builder2.withLocation(Identifier.of("larp-client", text))
         .withVertexShader(Identifier.of("larp-client", "post/fullscreen"))
         .withFragmentShader(Identifier.of("larp-client", "post/" + text2))
         .withVertexFormat(VertexFormats.EMPTY, DrawMode.TRIANGLES)
         .withDepthTestFunction(DepthTestFunction.NO_DEPTH_TEST)
         .withDepthWrite(false)
         .withCull(false)
         .build();
   }

   public static Builder copyBuilder(RenderPipeline renderPipeline) {
      Builder builder3 = RenderPipeline.builder()
         .withVertexShader(renderPipeline.getVertexShader())
         .withFragmentShader(renderPipeline.getFragmentShader())
         .withVertexFormat(renderPipeline.getVertexFormat(), renderPipeline.getVertexFormatMode())
         .withDepthTestFunction(renderPipeline.getDepthTestFunction())
         .withDepthWrite(renderPipeline.isWriteDepth())
         .withColorWrite(renderPipeline.isWriteColor(), renderPipeline.isWriteAlpha())
         .withCull(renderPipeline.isCull())
         .withPolygonMode(renderPipeline.getPolygonMode())
         .withColorLogic(renderPipeline.getColorLogic())
         .withDepthBias(renderPipeline.getDepthBiasScaleFactor(), renderPipeline.getDepthBiasConstant());
      renderPipeline.getBlendFunction().ifPresentOrElse(builder3::withBlend, builder3::withoutBlend);
      renderPipeline.getSamplers().forEach(builder3::withSampler);

      for (UniformDescription uniformDescription : renderPipeline.getUniforms()) {
         if (uniformDescription.textureFormat() == null) {
            builder3.withUniform(uniformDescription.name(), uniformDescription.type());
         } else {
            builder3.withUniform(uniformDescription.name(), uniformDescription.type(), uniformDescription.textureFormat());
         }
      }

      renderPipeline.getShaderDefines().flags().forEach(builder3::withShaderDefine);
      renderPipeline.getShaderDefines().values().forEach((arg2, arg) -> builder3.withShaderDefine(arg2, Float.parseFloat(arg)));
      return builder3;
   }

   public static void precompile(RenderPipeline renderPipeline2) {
      if (!RenderSystem.getDevice().precompilePipeline(renderPipeline2).isValid()) {
         throw new IllegalStateException(
            "Pipeline "
               + renderPipeline2.getLocation()
               + " failed; shader="
               + renderPipeline2.getFragmentShader()
               + "; diagnostics="
               + RenderSystem.getDevice().getLastDebugMessages()
         );
      }
   }
}
