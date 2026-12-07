package com.larpclient;

import com.mojang.blaze3d.buffers.GpuBuffer;
import com.mojang.blaze3d.systems.CommandEncoder;
import com.mojang.blaze3d.systems.GpuDevice;
import com.mojang.blaze3d.systems.RenderSystem;
import com.mojang.blaze3d.systems.VertexSorter;
import com.mojang.blaze3d.systems.RenderSystem.ShapeIndexBuffer;
import com.mojang.blaze3d.vertex.VertexFormat;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import com.mojang.blaze3d.vertex.VertexFormat.IndexType;
import java.nio.ByteBuffer;
import java.util.ArrayList;
import java.util.function.Supplier;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BuiltBuffer;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.util.BufferAllocator;

public final class MeshUploadBuffer implements AutoCloseable {
   private final Supplier<String> stringSupplier;
   private final int intValue;
   private final ArrayList<MeshUploadBuffer.Builder> builders = new ArrayList<>();
   private int intValue2;

   public MeshUploadBuffer(Supplier<String> supplier, int i) {
      this.stringSupplier = supplier;
      this.intValue = i;
   }

   public MeshUploadBuffer.Builder builder(VertexFormat vertexFormat, DrawMode drawMode, VertexSorter vertexSorter2) {
      if (this.intValue2 == this.builders.size()) {
         this.builders.add(new MeshUploadBuffer.Builder(Math.min(this.intValue, 65536)));
      }

      MeshUploadBuffer.Builder builder2 = this.builders.get(this.intValue2++);
      builder2.bufferBuilder = new BufferBuilder(builder2.bufferAllocator, drawMode, vertexFormat);
      builder2.vertexSorter = vertexSorter2;
      builder2.uploadedMesh = null;
      return builder2;
   }

   public VertexConsumer consumerOf(MeshUploadBuffer.Builder builder3) {
      return builder3.bufferBuilder;
   }

   public void upload() {
      GpuDevice gpuDevice = RenderSystem.getDevice();
      CommandEncoder commandEncoder = gpuDevice.createCommandEncoder();

      for (int i2 = 0; i2 < this.intValue2; i2++) {
         MeshUploadBuffer.Builder builder4 = this.builders.get(i2);
         BuiltBuffer builtBuffer = builder4.bufferBuilder.endNullable();
         builder4.bufferBuilder = null;
         if (builtBuffer != null) {
            BuiltBuffer builtBuffer2 = builtBuffer;

            try {
               if (builder4.vertexSorter != null && builtBuffer.getDrawParameters().mode() == DrawMode.QUADS) {
                  builtBuffer.sortQuads(builder4.bufferAllocator, builder4.vertexSorter);
               }

               ByteBuffer buffer = builtBuffer.getBuffer();
               if (builder4.gpuBuffer == null || builder4.gpuBuffer.size() < buffer.remaining()) {
                  if (builder4.gpuBuffer != null) {
                     builder4.gpuBuffer.close();
                  }

                  builder4.gpuBuffer = gpuDevice.createBuffer(this.stringSupplier, 40, buffer.remaining());
               }

               commandEncoder.writeToBuffer(builder4.gpuBuffer.slice(0L, buffer.remaining()), buffer);
               ByteBuffer buffer2 = builtBuffer.getSortedBuffer();
               GpuBuffer gpuBuffer3;
               IndexType indexType2;
               if (buffer2 == null) {
                  ShapeIndexBuffer shapeIndexBuffer = RenderSystem.getSequentialBuffer(builtBuffer.getDrawParameters().mode());
                  gpuBuffer3 = shapeIndexBuffer.getIndexBuffer(builtBuffer.getDrawParameters().indexCount());
                  indexType2 = shapeIndexBuffer.getIndexType();
               } else {
                  if (builder4.gpuBuffer2 == null || builder4.gpuBuffer2.size() < buffer2.remaining()) {
                     if (builder4.gpuBuffer2 != null) {
                        builder4.gpuBuffer2.close();
                     }

                     builder4.gpuBuffer2 = gpuDevice.createBuffer(this.stringSupplier, 72, buffer2.remaining());
                  }

                  commandEncoder.writeToBuffer(builder4.gpuBuffer2.slice(0L, buffer2.remaining()), buffer2);
                  gpuBuffer3 = builder4.gpuBuffer2;
                  indexType2 = builtBuffer.getDrawParameters().indexType();
               }

               builder4.uploadedMesh = new MeshUploadBuffer.UploadedMesh(builder4.gpuBuffer, gpuBuffer3, indexType2, builtBuffer.getDrawParameters().indexCount(), 0, 0);
            } catch (Throwable t2) {
               if (builtBuffer != null) {
                  try {
                     builtBuffer2.close();
                  } catch (Throwable t) {
                     t2.addSuppressed(t);
                  }
               }

               throw t2;
            }

            if (builtBuffer != null) {
               builtBuffer.close();
            }
         }
      }
   }

   public MeshUploadBuffer.UploadedMesh meshOf(MeshUploadBuffer.Builder builder5) {
      return builder5.uploadedMesh;
   }

   public void clear() {
      for (int i3 = 0; i3 < this.intValue2; i3++) {
         MeshUploadBuffer.Builder builder6 = this.builders.get(i3);
         builder6.bufferAllocator.clear();
         builder6.bufferBuilder = null;
         builder6.uploadedMesh = null;
      }

      this.intValue2 = 0;
   }

   public void close2() {
      this.clear();
   }

   @Override
   public void close() {
      for (MeshUploadBuffer.Builder builder7 : this.builders) {
         builder7.bufferAllocator.close();
         if (builder7.gpuBuffer != null) {
            builder7.gpuBuffer.close();
         }

         if (builder7.gpuBuffer2 != null) {
            builder7.gpuBuffer2.close();
         }
      }

      this.builders.clear();
      this.intValue2 = 0;
   }

   public static final class Builder {
      final BufferAllocator bufferAllocator;
      BufferBuilder bufferBuilder;
      VertexSorter vertexSorter;
      GpuBuffer gpuBuffer;
      GpuBuffer gpuBuffer2;
      MeshUploadBuffer.UploadedMesh uploadedMesh;

      Builder(int i4) {
         this.bufferAllocator = new BufferAllocator(i4);
      }
   }

   public record UploadedMesh(GpuBuffer vertexBuffer, GpuBuffer indexBuffer, IndexType indexType, int indexCount, int firstIndex, int baseVertex) {
   }
}
