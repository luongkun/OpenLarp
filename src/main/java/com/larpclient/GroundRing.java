package com.larpclient;

import net.minecraft.util.math.Box;
import net.minecraft.util.math.Vec3d;

public record GroundRing(Vec3d point, Vec3d normal, Vec3d ring, Vec3d ringNormal, double groundY) {
   public GroundRing(Vec3d vec, Vec3d vec2, Vec3d vec3, Vec3d vec4) {
      this(vec, vec2, vec3, vec4, Double.NaN);
   }

   public static GroundRing sample(Box box, Vec3d vec5, Vec3d vec6, WorldRaycast.Caster caster) {
      Vec3d vec7 = box.getCenter();
      Vec3d vec8 = vec6.lengthSquared() < 1.0E-8 ? vec7.subtract(vec5).normalize() : vec6.normalize();
      Vec3d vec9 = box.raycast(vec5, vec5.add(vec8.multiply(64.0)))
         .orElseGet(
            () -> new Vec3d(Math.clamp(vec5.x, box.minX, box.maxX), Math.clamp(vec5.y, box.minY, box.maxY), Math.clamp(vec5.z, box.minZ, box.maxZ))
         );
      Vec3d vec10 = vec9.subtract(vec7).normalize();
      if (vec10.lengthSquared() < 1.0E-8) {
         vec10 = new Vec3d(0.0, 1.0, 0.0);
      }

      Vec3d vec11 = new Vec3d(vec7.x, box.minY, vec7.z);
      WorldRaycast.Hit hit = caster.cast(vec11.add(0.0, 0.25, 0.0), vec11.add(0.0, -4.0, 0.0));
      return hit != null && hit.normal().y > 0.5
         ? new GroundRing(vec9.add(vec10.multiply(0.025)), vec10, hit.point().add(hit.normal().multiply(0.035)), hit.normal(), hit.point().y)
         : new GroundRing(vec9.add(vec10.multiply(0.025)), vec10, vec9.add(vec10.multiply(0.04)), vec10);
   }
}
