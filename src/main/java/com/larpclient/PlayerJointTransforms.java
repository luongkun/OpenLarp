package com.larpclient;

import com.larpclient.mixin.render.model.ModelPartAccessor;
import java.util.EnumSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import net.minecraft.client.model.Dilation;
import net.minecraft.client.model.ModelData;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.model.ModelPartBuilder;
import net.minecraft.client.model.ModelPartData;
import net.minecraft.client.model.ModelTransform;
import net.minecraft.client.model.TexturedModelData;
import net.minecraft.client.model.ModelPart.Cuboid;
import net.minecraft.client.model.ModelPart.Quad;
import net.minecraft.client.model.ModelPart.Vertex;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.PlayerEntityRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Arm;
import net.minecraft.util.math.Direction;
import net.minecraft.util.math.RotationAxis;

public final class PlayerJointTransforms {
   private static final float FLOAT_VALUE = 4.0F;
   private static final float FLOAT_VALUE2 = 6.0F;
   private final ModelPart[] modelParts;
   private final ModelPart[] modelParts2;
   private final ModelPart[] modelParts3;
   private final ModelPart[] modelParts4;
   private final boolean[] booleans = new boolean[8];
   private final boolean[] booleans2 = new boolean[8];
   private boolean flag;

   public PlayerJointTransforms(PlayerEntityModel playerEntityModel) {
      this.modelParts = new ModelPart[]{
         playerEntityModel.rightArm, playerEntityModel.leftArm, playerEntityModel.rightLeg, playerEntityModel.leftLeg, playerEntityModel.rightSleeve, playerEntityModel.leftSleeve, playerEntityModel.rightPants, playerEntityModel.leftPants
      };
      this.modelParts2 = new ModelPart[4];
      this.modelParts3 = new ModelPart[4];
      this.modelParts4 = new ModelPart[8];

      for (int i = 0; i < 4; i++) {
         float f = i < 2 ? 4.0F : 6.0F;
         PlayerJointTransforms.OfAsNz_Type_u ofAsNz_Type_u2 = PlayerJointTransforms.OfAsNz_Type_u.ofAsNz_Type_u(this.modelParts[i]);
         if (ofAsNz_Type_u2 != null) {
            ModelPart modelPart = this.modelParts[i + 4];
            PlayerJointTransforms.OfAsNz_Type_u ofAsNz_Type_u3 = modelPart.getDefaultTransform().equals(ModelTransform.NONE)
               ? PlayerJointTransforms.OfAsNz_Type_u.ofAsNz_Type_u(modelPart)
               : null;
            LinkedHashMap map = new LinkedHashMap();
            LinkedHashMap map2 = new LinkedHashMap();
            if (ofAsNz_Type_u3 != null) {
               this.modelParts4[i] = new ModelPart(List.of(ofAsNz_Type_u3.upper(f)), Map.of());
               this.modelParts4[i + 4] = new ModelPart(List.of(ofAsNz_Type_u3.lower(f)), Map.of());
               map2.put("layer", this.modelParts4[i + 4]);
               this.booleans2[i + 4] = true;
            }

            this.modelParts3[i] = new ModelPart(List.of(ofAsNz_Type_u2.lower(f)), map2);
            this.modelParts3[i].setDefaultTransform(ModelTransform.origin(0.0F, f, 0.0F));
            this.modelParts3[i].resetTransform();
            map.put("joint", this.modelParts3[i]);
            if (this.modelParts4[i] != null) {
               map.put("layer", this.modelParts4[i]);
            }

            ModelPart modelPart2 = new ModelPart(List.of(ofAsNz_Type_u2.upper(f)), map);
            modelPart2.visible = false;
            this.modelParts2[i] = modelPart2;
            this.booleans2[i] = true;
            ((ModelPartAccessor) (Object) this.modelParts[i]).larpWalkChildren().put("larp_walk_joint", modelPart2);
         }
      }
   }

   public static ModelPart jointPart(int i2, boolean flag2) {
      int i3 = i2 < 2 ? 1 : 0;
      int i4 = (i2 & 1) == 1 ? 1 : 0;
      int i5 = i3 != 0 && flag2 ? 3 : 4;
      float f2 = i3 != 0 ? (i4 != 0 ? -1.0F : (flag2 ? -2.0F : -3.0F)) : -2.0F;
      float f3 = i3 != 0 ? -2.0F : 0.0F;
      float f4 = i3 != 0 ? 4.0F : 6.0F;
      int i6 = i3 != 0 ? (i4 != 0 ? 32 : 40) : (i4 != 0 ? 16 : 0);
      int i7 = i4 != 0 ? 48 : 16;
      int i8 = i3 != 0 ? (i4 != 0 ? 48 : 40) : (i4 != 0 ? 0 : 0);
      int i9 = i4 != 0 ? 48 : 32;
      ModelData modelData = new ModelData();
      ModelPartData modelPartData = modelData.getRoot()
         .addChild("upper", ModelPartBuilder.create().uv(i6, i7).cuboid(f2, f3, -2.0F, i5, 6.0F, 4.0F), ModelTransform.NONE);
      modelPartData.addChild(
         "layer", ModelPartBuilder.create().uv(i8, i9).cuboid(f2, f3, -2.0F, (float)i5, 6.0F, 4.0F, new Dilation(0.25F)), ModelTransform.NONE
      );
      ModelPartData modelPartData2 = modelPartData.addChild(
         "joint", ModelPartBuilder.create().uv(i6, i7 + 5).cuboid(f2, -1.0F, -2.0F, i5, 7.0F, 4.0F), ModelTransform.origin(0.0F, f4, 0.0F)
      );
      modelPartData2.addChild(
         "layer", ModelPartBuilder.create().uv(i8, i9 + 5).cuboid(f2, -1.0F, -2.0F, (float)i5, 7.0F, 4.0F, new Dilation(0.25F)), ModelTransform.NONE
      );
      return TexturedModelData.of(modelData, 64, 64).createModel().getChild("upper");
   }

   public static Cuboid cuboidOf(List<Cuboid> list) {
      PlayerJointTransforms.OfAsNz_Type_u ofAsNz_Type_u4 = PlayerJointTransforms.OfAsNz_Type_u.ofAsNz_Type_u(list);
      return ofAsNz_Type_u4 == null ? null : ofAsNz_Type_u4.whole();
   }

   public void reset() {
      if (this.flag) {
         for (int i10 = 0; i10 < 8; i10++) {
            if (this.booleans2[i10]) {
               this.modelParts[i10].hidden = this.booleans[i10];
            }
         }
      }

      for (ModelPart modelPart3 : this.modelParts2) {
         if (modelPart3 != null) {
            modelPart3.visible = false;
         }
      }

      this.flag = false;
   }

   public void applyArm(Arm arm, MatrixStack matrices) {
      ModelPart modelPart4 = this.modelParts3[arm == Arm.RIGHT ? 0 : 1];
      if (this.flag && modelPart4 != null) {
         matrices.translate(0.0, 0.25, 0.0);
         matrices.multiply(RotationAxis.POSITIVE_X.rotation(modelPart4.pitch));
         matrices.translate(0.0, -0.25, 0.0);
      }
   }

   public void apply(float[] fs, PlayerEntityRenderState playerEntityRenderState) {
      if (fs != null) {
         for (int i11 = 0; i11 < 8; i11++) {
            if (this.booleans2[i11]) {
               this.booleans[i11] = this.modelParts[i11].hidden;
               this.modelParts[i11].hidden = true;
            }
         }

         for (int i12 = 0; i12 < 4; i12++) {
            if (this.modelParts2[i12] != null) {
               this.modelParts2[i12].visible = true;
               this.modelParts3[i12].pitch = fs[i12];
               if (this.modelParts4[i12] != null) {
                  this.modelParts4[i12].visible = this.modelParts4[i12 + 4].visible = this.modelParts[i12 + 4].visible;
               }
            }
         }

         this.flag = true;
      }
   }

   private record OfAsNz_Type_u(
      int u, int v, float x, float y, float z, float w, float h, float d, float growX, float growY, float growZ, boolean mirror, float texW, float texH
   ) {
      static PlayerJointTransforms.OfAsNz_Type_u ofAsNz_Type_u(ModelPart modelPart5) {
         return ofAsNz_Type_u(((ModelPartAccessor) (Object) modelPart5).larpWalkCubes());
      }

      static PlayerJointTransforms.OfAsNz_Type_u ofAsNz_Type_u(List<Cuboid> list2) {
         if (list2.size() != 1) {
            return null;
         } else {
            Cuboid cuboid2 = list2.getFirst();
            float f5 = cuboid2.maxX - cuboid2.minX;
            float f6 = cuboid2.maxY - cuboid2.minY;
            float f7 = cuboid2.maxZ - cuboid2.minZ;
            if (!(f5 <= 0.0F) && !(f6 <= 0.0F) && !(f7 <= 0.0F)) {
               float f8 = Float.MAX_VALUE;
               float f9 = -Float.MAX_VALUE;
               float f10 = Float.MAX_VALUE;
               float f11 = -Float.MAX_VALUE;
               float f12 = Float.MAX_VALUE;
               float f13 = -Float.MAX_VALUE;
               float f14 = Float.MAX_VALUE;
               float f15 = Float.MAX_VALUE;

               for (Quad quad : cuboid2.sides) {
                  for (Vertex vertex : quad.vertices()) {
                     f8 = Math.min(f8, vertex.x());
                     f9 = Math.max(f9, vertex.x());
                     f10 = Math.min(f10, vertex.y());
                     f11 = Math.max(f11, vertex.y());
                     f12 = Math.min(f12, vertex.z());
                     f13 = Math.max(f13, vertex.z());
                     f14 = Math.min(f14, vertex.u());
                     f15 = Math.min(f15, vertex.v());
                  }
               }

               float f20 = 0.0F;
               float f21 = 0.0F;
               Boolean booleanValue = null;

               for (Quad quad2 : cuboid2.sides) {
                  Vertex[] vertexs = quad2.vertices();
                  float f16 = Float.MAX_VALUE;
                  float f17 = -Float.MAX_VALUE;
                  float f18 = Float.MAX_VALUE;
                  float f19 = -Float.MAX_VALUE;
                  byte b = 1;
                  byte b2 = 1;

                  for (Vertex vertex2 : vertexs) {
                     f16 = Math.min(f16, vertex2.u());
                     f17 = Math.max(f17, vertex2.u());
                     f18 = Math.min(f18, vertex2.v());
                     f19 = Math.max(f19, vertex2.v());
                     b = (byte)(b & (Math.abs(vertex2.y() - f10) < 1.0E-4 ? 1 : 0));
                     b2 = (byte)(b2 & (Math.abs(vertex2.x() - vertexs[0].x()) < 1.0E-4 ? 1 : 0));
                  }

                  if (b != 0 && f17 > f16 && f19 > f18) {
                     f20 = f5 / (f17 - f16);
                     f21 = f7 / (f19 - f18);
                  }

                  if (b2 != 0 && Math.abs(f16 - f14) < 1.0E-5) {
                     booleanValue = Math.abs(vertexs[0].x() - f9) < 1.0E-4;
                  }
               }

               return !(f20 <= 0.0F) && !(f21 <= 0.0F) && booleanValue != null
                  ? new PlayerJointTransforms.OfAsNz_Type_u(
                     Math.round(f14 * f20),
                     Math.round(f15 * f21),
                     cuboid2.minX,
                     cuboid2.minY,
                     cuboid2.minZ,
                     f5,
                     f6,
                     f7,
                     (f9 - f8 - f5) / 2.0F,
                     (f11 - f10 - f6) / 2.0F,
                     (f13 - f12 - f7) / 2.0F,
                     booleanValue,
                     Math.round(f20),
                     Math.round(f21)
                  )
                  : null;
            } else {
               return null;
            }
         }
      }

      Cuboid whole() {
         return this.cube(this.y, this.h, 0);
      }

      Cuboid upper(float f22) {
         return this.cube(this.y, f22 - this.y, 0);
      }

      Cuboid lower(float f23) {
         float f24 = f23 - 1.0F;
         return this.cube(f24 - f23, this.y + this.h - f24, Math.round(f24 - this.y));
      }

      private Cuboid cube(float f25, float f26, int i13) {
         return new Cuboid(
            this.u,
            this.v + i13,
            this.x,
            f25,
            this.z,
            this.w,
            f26,
            this.d,
            this.growX,
            this.growY,
            this.growZ,
            this.mirror,
            this.texW,
            this.texH,
            EnumSet.allOf(Direction.class)
         );
      }
   }
}
