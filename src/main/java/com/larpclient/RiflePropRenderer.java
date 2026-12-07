package com.larpclient;

import com.larpclient.module.PlayerModel;
import java.io.IOException;
import java.io.InputStream;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayers;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import org.joml.Matrix3f;
import org.joml.Vector3f;

public final class RiflePropRenderer {
   private static final Identifier IDENTIFIER = id("models/emotes/ak47/mesh.bin");
   private static final Identifier IDENTIFIER2 = id("models/emotes/ak47/albedo.png");
   private static final int INT_VALUE = 15728880;
   private static float[] y;
   private static long longValue = -1L;
   private static long longValue2 = -1L;

   private RiflePropRenderer() {
   }

   private static Identifier id(String text) {
      return Identifier.of("larp-client", text);
   }

   public static boolean renderProp(PlayerEntityModel playerEntityModel, PlayerEntityRenderState playerEntityRenderState, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, int i) {
      EmoteStateAccess emoteStateAccess = (EmoteStateAccess)playerEntityRenderState;
      float f = emoteStateAccess.larp$emoteWeight();
      if (!(f <= 0.0F) && "ak47".equals(emoteStateAccess.larp$emoteProp())) {
         PlayerModel playerModel = PlayerModel.getPlayerModel();
         if (playerModel != null && playerModel.isReplaced(playerEntityRenderState)) {
            return false;
         } else if (!ensureLoaded()) {
            return false;
         } else {
            float[] fs = emoteStateAccess.larp$emoteSample();
            int i2 = EmotecraftJsonReader.BodyPart.PROP.ordinal() * 10;
            double d = orDefault(fs[i2 + 7], 1.0) * f;
            if (d < 0.001) {
               return true;
            } else {
               int i3 = orDefault(fs[i2 + 9], 0.0) >= 0.5 ? 1 : 0;
               matrices.push();

               try {
                  if (i3 != 0) {
                     playerEntityModel.setArmAngle(playerEntityRenderState, Arm.RIGHT, matrices);
                  } else {
                     playerEntityModel.getRootPart().applyTransform(matrices);
                     playerEntityModel.body.applyTransform(matrices);
                  }

                  RifleMeshConstraints.applyHold(
                     matrices, i3 != 0, orDefault(fs[i2 + 3], 0.0), orDefault(fs[i2 + 4], 0.0), orDefault(fs[i2 + 5], 0.0), d
                  );
                  float[] fs2 = y;
                  orderedRenderCommandQueue.submitCustom(matrices, RenderLayers.entitySolid(IDENTIFIER2), (arg, arg2) -> emitVertex(fs2, arg, arg2, i));
                  DebugProfiler.setCounter("Rifle quads", fs2.length / 8 / 4);
                  if (i3 != 0 && f >= 0.999F) {
                     render(matrices, orderedRenderCommandQueue, i, emoteStateAccess.larp$emoteCycle());
                  }
               } finally {
                  matrices.pop();
               }

               return true;
            }
         }
      } else {
         return false;
      }
   }

   private static void render(MatrixStack matrices2, OrderedRenderCommandQueue orderedRenderCommandQueue2, int i4, float f2) {
      float[] fs3 = RifleMeshConstraints.animate(f2);
      if (fs3.length > 0) {
         orderedRenderCommandQueue2.getBatchingQueue(1).submitCustom(matrices2, RenderLayers.eyes(IDENTIFIER2), (arg3, arg4) -> emitVertex(fs3, arg3, arg4, 15728880));
      }

      Vector3f vec = new Matrix3f(matrices2.peek().getNormalMatrix()).invert().transform(new Vector3f(0.0F, -1.0F, 0.0F));
      if (vec.lengthSquared() > 1.0E-8F) {
         float[] fs4 = RifleMeshConstraints.aimPose(f2, vec.normalize());
         if (fs4.length > 0) {
            orderedRenderCommandQueue2.submitCustom(matrices2, RenderLayers.entitySolid(IDENTIFIER2), (arg6, arg5) -> emitVertex(fs4, arg6, arg5, i4));
         }
      }
   }

   private static double orDefault(float f3, double d2) {
      return Float.isNaN(f3) ? d2 : f3;
   }

   private static void emitVertex(float[] fs5, Entry entry, VertexConsumer consumer, int i5) {
      for (int i6 = 0; i6 < fs5.length; i6 += 8) {
         consumer.vertex(entry, fs5[i6], fs5[i6 + 1], fs5[i6 + 2])
            .color(-1)
            .texture(fs5[i6 + 3], fs5[i6 + 4])
            .overlay(OverlayTexture.DEFAULT_UV)
            .light(i5)
            .normal(entry, fs5[i6 + 5], fs5[i6 + 6], fs5[i6 + 7]);
      }
   }

   private static boolean ensureLoaded() {
      if (longValue2 == BloomQuality.intValue) {
         return false;
      } else if (y != null && longValue == BloomQuality.intValue) {
         return true;
      } else {
         try {
            boolean flag;
            try (InputStream inputStream = MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(IDENTIFIER).getInputStream()) {
               MinecraftClient.getInstance().getResourceManager().getResourceOrThrow(IDENTIFIER2);
               y = RifleMeshConstraints.buildVertices(PropMeshReader.read(inputStream));
               longValue = BloomQuality.intValue;
               ClientLog.info("Emotes", "Rifle ready: {} quads, resource generation {}", y.length / 8 / 4, longValue);
               flag = true;
            }

            return flag;
         } catch (RuntimeException | IOException e) {
            longValue2 = BloomQuality.intValue;
            y = null;
            ClientLog.error("Emotes", "Rifle model unavailable; AK Spray shows held items until resource reload", e);
            return false;
         }
      }
   }
}
