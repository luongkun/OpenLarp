package com.larpclient;

import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public interface GeometrySink {
   void blend(ParticleStyle.Blend var1);

   default void solid(boolean flag) {
   }

   void modelVertex(Matrix4f var1, float var2, float var3, float var4, int var5);

   void vertex(double var1, double var3, double var5, int var7);

   void ribbon(Vec3d var1, Vec3d var2, double var3, int var5, int var6);
}
