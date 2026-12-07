package com.larpclient;

import com.larpclient.module.SelfVisuals;
import net.minecraft.client.render.state.CameraRenderState;
import org.joml.Vector4fc;

public final class EntityMaterialRenderer {
   private static EntityMaterialRenderer.Snapshot snapshot = new EntityMaterialRenderer.Snapshot(0.65, 0.78, 0.8, 0.18, false);
   private static double x;
   private static int intValue = -7891281;
   private static int intValue2 = -1;

   public static void prepare(CameraRenderState cameraRenderState) {
      SelfVisuals selfVisuals = SelfVisuals.getSelfVisuals();
      if (selfVisuals != null) {
         snapshot = new EntityMaterialRenderer.Snapshot(
            selfVisuals.surfaceFlow.getValue(), selfVisuals.gloss.getValue(), selfVisuals.edgeHighlight.getValue(), selfVisuals.iridescence.getValue(), selfVisuals.affectArmor.getValue()
         );
      }

      x = RenderClock.getTime();
      if (RenderCamera.isSubmerged()) {
         Vector4fc vector4fc = RenderCamera.getVector4f();
         intValue = 0xFF000000
            | Math.clamp((long)Math.round(vector4fc.x() * 255.0F), 0, 255) << 16
            | Math.clamp((long)Math.round(vector4fc.y() * 255.0F), 0, 255) << 8
            | Math.clamp((long)Math.round(vector4fc.z() * 255.0F), 0, 255);
      }
   }

   public static boolean ensureInitialized() {
      if (intValue2 == BloomQuality.intValue) {
         return false;
      } else {
         try {
            CosmeticSubmissionHandler.warmUp();
            return true;
         } catch (RuntimeException e) {
            intValue2 = BloomQuality.intValue;
            ClientLog.error("Liquid Glass", "Standard material unavailable; native skin retained until resource reload", e);
            return false;
         }
      }
   }

   public static boolean isArmorIncluded() {
      return snapshot.armor;
   }

   public static void disableOnError(RuntimeException e2) {
      intValue2 = BloomQuality.intValue;
      ClientLog.error("Liquid Glass", "Material submission failed; native geometry retained until resource reload", e2);
   }

   public static int colorAt(SelfVisuals selfVisuals2, double d) {
      return (int)(Math.clamp(d, 0.0, 1.0) * 255.0) << 24
         | (int)(snapshot.gloss * 255.0) << 16
         | (int)(snapshot.edge * 255.0) << 8
         | (int)(snapshot.iridescence * 255.0);
   }

   public static double flowPhase(SelfVisuals selfVisuals3) {
      return x * snapshot.flow % (Math.PI * 2);
   }

   public static int getTint() {
      return intValue >>> 8 & 65535;
   }

   public static int getOpacity() {
      return intValue & 0xFF;
   }

   private EntityMaterialRenderer() {
   }

   private record Snapshot(double flow, double gloss, double edge, double iridescence, boolean armor) {
   }
}
