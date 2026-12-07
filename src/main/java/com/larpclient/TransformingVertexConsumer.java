package com.larpclient;

import net.minecraft.client.render.VertexConsumer;
import org.joml.Matrix4fc;

final class TransformingVertexConsumer implements VertexConsumer {
   VertexConsumer vertexConsumer;
   int intValue;

   @Override
   public VertexConsumer vertex(float f, float f2, float f3) {
      this.vertexConsumer.vertex(f, f2, f3);
      return this;
   }

   @Override
   public VertexConsumer vertex(Matrix4fc matrix4fc, float f4, float f5, float f6) {
      return this.vertex(
         matrix4fc.m00() * f4 + matrix4fc.m10() * f5 + matrix4fc.m20() * f6 + matrix4fc.m30(),
         matrix4fc.m01() * f4 + matrix4fc.m11() * f5 + matrix4fc.m21() * f6 + matrix4fc.m31(),
         matrix4fc.m02() * f4 + matrix4fc.m12() * f5 + matrix4fc.m22() * f6 + matrix4fc.m32()
      );
   }

   @Override
   public VertexConsumer color(int i, int i2, int i3, int i4) {
      this.vertexConsumer
         .color(
            i * (this.intValue >>> 16 & 0xFF) / 255,
            i2 * (this.intValue >>> 8 & 0xFF) / 255,
            i3 * (this.intValue & 0xFF) / 255,
            i4 * (this.intValue >>> 24) / 255
         );
      return this;
   }

   @Override
   public VertexConsumer color(int i5) {
      return this.color(i5 >>> 16 & 0xFF, i5 >>> 8 & 0xFF, i5 & 0xFF, i5 >>> 24);
   }

   @Override
   public VertexConsumer texture(float f7, float f8) {
      this.vertexConsumer.texture(f7, f8);
      return this;
   }

   @Override
   public VertexConsumer overlay(int i6, int i7) {
      this.vertexConsumer.overlay(i6, i7);
      return this;
   }

   @Override
   public VertexConsumer light(int i8, int i9) {
      this.vertexConsumer.light(i8, i9);
      return this;
   }

   @Override
   public VertexConsumer normal(float f9, float f10, float f11) {
      this.vertexConsumer.normal(f9, f10, f11);
      return this;
   }

   @Override
   public VertexConsumer lineWidth(float f12) {
      this.vertexConsumer.lineWidth(f12);
      return this;
   }
}
