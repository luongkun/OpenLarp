package com.larpclient;

import com.larpclient.module.SelfVisuals;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.platform.DepthTestFunction;
import com.mojang.blaze3d.vertex.VertexFormat.DrawMode;
import java.lang.reflect.InvocationHandler;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Method;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.Collection;
import java.util.EnumSet;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.model.Model;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.OverlayTexture;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.render.RenderSetup.TextureSpec;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.command.RenderCommandQueue;
import net.minecraft.client.render.command.OrderedRenderCommandQueue.Custom;
import net.minecraft.client.render.entity.model.PlayerCapeModel;
import net.minecraft.client.render.entity.model.PlayerEntityModel;
import net.minecraft.client.render.entity.state.EntityRenderState;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.texture.Sprite;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.entity.Entity;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;

public final class CosmeticSubmissionHandler implements InvocationHandler {
   private static final Map<CosmeticSubmissionHandler.Snapshot, RenderLayer> RENDER_LAYER_BY_SNAPSHOT = new LinkedHashMap<>();
   private static final Map<CosmeticSubmissionHandler.MaterialDepthWrite, RenderPipeline> RENDER_PIPELINE_BY_MATERIAL_DEPTH_WRITE = new HashMap<>();
   private static final CosmeticSubmissionHandler x = new CosmeticSubmissionHandler();
   private final OrderedRenderCommandQueue orderedRenderCommandQueue = (OrderedRenderCommandQueue)Proxy.newProxyInstance(
      OrderedRenderCommandQueue.class.getClassLoader(), new Class[]{OrderedRenderCommandQueue.class}, this
   );
   private final MatrixStack matrixStack = new MatrixStack();
   private final CameraRenderState cameraRenderState = new CameraRenderState();
   private EffectDrawBuffers effectDrawBuffers;
   private CosmeticSubmissionHandler.Material material;
   private int intValue;
   private double doubleValue;
   private double doubleValue2;
   private double z;
   private boolean flag;
   private boolean flag2;
   private boolean flag3;
   private SelfVisuals selfVisuals;
   private int intValue2 = -1;
   private boolean flag4;
   private boolean flag5;
   private boolean flag6;
   private boolean flag7;
   private Entry entry;
   private static final EnumSet<CosmeticSubmissionHandler.Material> MATERIAL_SET = EnumSet.range(
      CosmeticSubmissionHandler.Material.CHAMS_SOLID, CosmeticSubmissionHandler.Material.CHAMS_GHOST
   );

   public static EntityRenderState renderStateOf(Entity entity2, float f) {
      return MinecraftClient.getInstance().getEntityRenderDispatcher().getAndUpdateRenderState(entity2, f);
   }

   public static boolean isCapturing() {
      return x.effectDrawBuffers != null || x.flag4;
   }

   public static Matrix4f transformFor(EntityRenderState entityRenderState, MatrixStack matrices) {
      Entry entry2 = entryForInternal(entityRenderState, matrices, false);
      if (entry2 == null && !x.flag6) {
         x.flag6 = true;
         ClientLog.warn(
            "ChinaHat",
            "Native head attachment unavailable for this renderer; cone uses upright fallback and cap is skipped, retry after world/resource cleanup"
         );
      }

      return entry2 == null ? null : new Matrix4f(entry2.getPositionMatrix());
   }

   public static Entry entryFor(EntityRenderState entityRenderState2, MatrixStack matrices2) {
      Entry entry3 = entryForInternal(entityRenderState2, matrices2, true);
      if (entry3 == null && !x.flag7) {
         x.flag7 = true;
         ClientLog.warn(
            "Wings",
            "Native body attachment unavailable for this renderer; Luminous uses its upright fallback and Ender Dragon is skipped, retry after world/resource cleanup"
         );
      }

      return entry3;
   }

   private static Entry entryForInternal(EntityRenderState entityRenderState3, MatrixStack matrices3, boolean flag8) {
      CosmeticSubmissionHandler cosmeticSubmissionHandler = x;
      MinecraftClient client2 = MinecraftClient.getInstance();
      Vec3d vec = client2.gameRenderer.getCamera().getCameraPos();
      cosmeticSubmissionHandler.cameraRenderState.pos = vec;
      cosmeticSubmissionHandler.cameraRenderState.orientation.set(client2.gameRenderer.getCamera().getRotation());
      cosmeticSubmissionHandler.matrixStack.peek().copy(matrices3.peek());
      cosmeticSubmissionHandler.flag4 = true;
      cosmeticSubmissionHandler.flag5 = flag8;
      cosmeticSubmissionHandler.entry = null;

      Entry entry4;
      try {
         client2.getEntityRenderDispatcher()
            .render(entityRenderState3, cosmeticSubmissionHandler.cameraRenderState, entityRenderState3.x - vec.x, entityRenderState3.y - vec.y, entityRenderState3.z - vec.z, cosmeticSubmissionHandler.matrixStack, cosmeticSubmissionHandler.orderedRenderCommandQueue);
         entry4 = cosmeticSubmissionHandler.entry;
      } finally {
         cosmeticSubmissionHandler.flag4 = false;
         cosmeticSubmissionHandler.entry = null;

         while (!cosmeticSubmissionHandler.matrixStack.isEmpty()) {
            cosmeticSubmissionHandler.matrixStack.pop();
         }
      }

      return entry4;
   }

   public static void clearCache() {
      x.flag6 = false;
      x.flag7 = false;
      RENDER_LAYER_BY_SNAPSHOT.clear();
      RENDER_PIPELINE_BY_MATERIAL_DEPTH_WRITE.clear();
   }

   public static void renderModelPart(
      ModelPart modelPart, MatrixStack matrices4, EffectDrawBuffers effectDrawBuffers2, Identifier id, int i, double d, double d2, boolean flag9
   ) {
      if (x.intValue2 != BloomQuality.intValue) {
         clearCache();
         x.intValue2 = BloomQuality.intValue;
      }

      CosmeticSubmissionHandler.Material material2 = d2 > 0.0
         ? (flag9 ? CosmeticSubmissionHandler.Material.DISSOLVE_GLOW : CosmeticSubmissionHandler.Material.DISSOLVE)
         : CosmeticSubmissionHandler.Material.ORIGINAL;
      if (!flag9 || !(d2 <= 0.0)) {
         CosmeticSubmissionHandler.Motion motion = new CosmeticSubmissionHandler.Motion(
            effectDrawBuffers2.consumerFor(layerFor(id, material2, false)), material2, i, d, 0.0, 0.0, null
         );
         motion.intValue8 = (int)(Math.clamp(d2, 0.0, 1.0) * 4096.0);
         modelPart.render(matrices4, motion, 15728880, OverlayTexture.DEFAULT_UV);
      }
   }

   public static void render(
      EntityRenderState entityRenderState4, MatrixStack matrices5, EffectDrawBuffers effectDrawBuffers3, CosmeticSubmissionHandler.Material material3, int i2, double d3, boolean flag10
   ) {
      renderWithBloom(entityRenderState4, matrices5, effectDrawBuffers3, material3, i2, d3, flag10, true);
   }

   public static void renderWithBloom(
      EntityRenderState entityRenderState5,
      MatrixStack matrices6,
      EffectDrawBuffers effectDrawBuffers4,
      CosmeticSubmissionHandler.Material material4,
      int i3,
      double d4,
      boolean flag11,
      boolean flag12
   ) {
      x.renderInternal(entityRenderState5, matrices6, effectDrawBuffers4, material4, i3, d4, flag11, flag12);
   }

   private void renderInternal(
      EntityRenderState entityRenderState6,
      MatrixStack matrices7,
      EffectDrawBuffers effectDrawBuffers5,
      CosmeticSubmissionHandler.Material material5,
      int i4,
      double d5,
      boolean flag13,
      boolean flag14
   ) {
      if (this.intValue2 != BloomQuality.intValue) {
         clearCache();
         this.intValue2 = BloomQuality.intValue;
      }

      this.effectDrawBuffers = effectDrawBuffers5;
      this.material = material5;
      this.intValue = i4;
      this.doubleValue = d5;
      this.flag = flag13;
      this.flag3 = flag14;
      this.flag2 = material5 == CosmeticSubmissionHandler.Material.MASK;
      this.selfVisuals = flag13 ? SelfVisuals.getSelfVisuals() : null;
      MinecraftClient client3 = MinecraftClient.getInstance();
      Vec3d vec2 = client3.gameRenderer.getCamera().getCameraPos();
      this.doubleValue2 = entityRenderState6.y - vec2.y;
      this.z = entityRenderState6.x - vec2.x;
      this.cameraRenderState.pos = vec2;
      this.cameraRenderState.orientation.set(client3.gameRenderer.getCamera().getRotation());
      this.matrixStack.peek().copy(matrices7.peek());

      try {
         client3.getEntityRenderDispatcher()
            .render(entityRenderState6, this.cameraRenderState, entityRenderState6.x - vec2.x, entityRenderState6.y - vec2.y, entityRenderState6.z - vec2.z, this.matrixStack, this.orderedRenderCommandQueue);
      } catch (RuntimeException e) {
         throw new IllegalStateException("ModelVisualRenderer stage=vanilla layer submission material=" + material5 + " entity=" + entityRenderState6.entityType, e);
      } finally {
         while (!this.matrixStack.isEmpty()) {
            this.matrixStack.pop();
         }

         this.effectDrawBuffers = null;
         this.selfVisuals = null;
      }
   }

   @Override
   public Object invoke(Object obj, Method method, Object[] objs) throws Throwable {
      if (method.isDefault()) {
         return InvocationHandler.invokeDefault(obj, method, objs);
      } else {
         String text = describe(method);
         if (this.flag4 && method.getDeclaringClass() != Object.class && !text.equals("submitModel") && !text.equals("order")) {
            return null;
         } else {
            switch (text) {
               case "order":
                  return this.orderedRenderCommandQueue;
               case "submitModel":
                  Model model2 = (Model)objs[0];
                  Object obj2 = objs[1];
                  MatrixStack matrices9 = (MatrixStack)objs[2];
                  if (this.flag4) {
                     if (this.entry == null && model2 instanceof PlayerEntityModel playerEntityModel) {
                        model2.setAngles(obj2);
                        matrices9.push();

                        try {
                           (this.flag5 ? playerEntityModel.body : playerEntityModel.head).applyTransform(matrices9);
                           this.entry = matrices9.peek().copy();
                        } finally {
                           matrices9.pop();
                        }
                     }

                     return null;
                  } else {
                     RenderLayer renderLayer3 = (RenderLayer)objs[3];
                     boolean flag15 = model2 instanceof PlayerEntityModel;
                     if (this.flag && model2 instanceof PlayerCapeModel) {
                        if (isTranslucent(this.material) || this.selfVisuals == null || !this.selfVisuals.isRainbowOutline()) {
                           return null;
                        }
                     } else if (this.flag
                        && !this.flag2
                        && !flag15
                        && (
                           this.selfVisuals == null
                              || (isTranslucent(this.material) ? !EntityMaterialRenderer.isArmorIncluded() : !this.selfVisuals.affectArmor.getValue())
                        )) {
                        return null;
                     }

                     VertexConsumer consumer3 = this.consumerForLayer(renderLayer3);
                     if (consumer3 == null) {
                        return null;
                     }

                     if (objs[7] instanceof Sprite sprite) {
                        consumer3 = sprite.getTextureSpecificVertexConsumer(consumer3);
                     }

                     model2.setAngles(obj2);
                     model2.render(matrices9, consumer3, (Integer)objs[4], (Integer)objs[5], (Integer)objs[6]);
                     return null;
                  }
               case "submitItem":
                  if (!this.flag || this.flag2 || this.selfVisuals != null && !this.selfVisuals.isZ() && this.selfVisuals.affectHeldItems.getValue()) {
                     MatrixStack matrices8 = (MatrixStack)objs[0];
                     int[] is2 = (int[])objs[5];
                     RenderLayer renderLayer2 = (RenderLayer)objs[7];
                     TextureSpec textureSpec = renderLayer2.renderSetup.textures.get("Sampler0");
                     if (textureSpec == null) {
                        return null;
                     }

                     VertexConsumer consumer2 = this.consumerFor(textureSpec.location());

                     for (BakedQuad bakedQuad : (Iterable<BakedQuad>) (Iterable<?>) (List)objs[6]) {
                        int i5 = bakedQuad.tintIndex();
                        emitQuad(consumer2, matrices8.peek(), bakedQuad, i5 >= 0 && i5 < is2.length ? is2[i5] : -1, (Integer)objs[2], (Integer)objs[3]);
                     }

                     return null;
                  }

                  return null;
               case "submitCustomGeometry":
                  if (!this.flag || this.flag2 || this.selfVisuals != null && !this.selfVisuals.isZ() && this.selfVisuals.affectHeldItems.getValue()) {
                     RenderLayer renderLayer = (RenderLayer)objs[1];
                     VertexConsumer consumer = this.consumerForLayer(renderLayer);
                     if (consumer != null) {
                        ((Custom)objs[2]).render(((MatrixStack)objs[0]).peek(), consumer);
                     }

                     return null;
                  }

                  return null;
               case "toString":
                  return "Larp visual model collector";
               case "hashCode":
                  return System.identityHashCode(this);
               case "equals":
                  return obj == objs[0];
               default:
                  return null;
            }
         }
      }
   }

   private static String describe(Method method2) {
      if (method2.getDeclaringClass() == Object.class) {
         return method2.getName();
      } else {
         Class[] classArray = method2.getParameterTypes();
         if (classArray.length == 1 && classArray[0] == int.class && method2.getReturnType() == RenderCommandQueue.class) {
            return "order";
         } else if (classArray.length == 10 && classArray[0] == Model.class) {
            return "submitModel";
         } else if (classArray.length == 9 && classArray[0] == MatrixStack.class && classArray[1] == ItemDisplayContext.class) {
            return "submitItem";
         } else {
            return classArray.length == 3 && classArray[0] == MatrixStack.class && classArray[1] == RenderLayer.class && classArray[2] == Custom.class ? "submitCustomGeometry" : "";
         }
      }
   }

   private static void emitQuad(VertexConsumer consumer4, Entry entry5, BakedQuad bakedQuad2, int i6, int i7, int i8) {
      consumer4.quad(entry5, bakedQuad2, (i6 >> 16 & 0xFF) / 255.0F, (i6 >> 8 & 0xFF) / 255.0F, (i6 & 0xFF) / 255.0F, (i6 >>> 24 & 0xFF) / 255.0F, i7, i8);
   }

   public static OrderedRenderCommandQueue wrapCommandQueue(OrderedRenderCommandQueue orderedRenderCommandQueue2) {
      SelfVisuals selfVisuals2 = SelfVisuals.getSelfVisuals();
      if (selfVisuals2 != null && selfVisuals2.isOperational() && selfVisuals2.isMaterial() && !selfVisuals2.isZ() && selfVisuals2.affectHeldItems.getValue()) {
         CosmeticSubmissionHandler.Material material6 = selfVisuals2.getMaterial();
         return material6 == null ? orderedRenderCommandQueue2 : (OrderedRenderCommandQueue)wrapQueue(orderedRenderCommandQueue2, selfVisuals2, material6, true);
      } else {
         return orderedRenderCommandQueue2;
      }
   }

   private static Object wrapQueue(RenderCommandQueue renderCommandQueue, SelfVisuals selfVisuals3, CosmeticSubmissionHandler.Material material7, boolean flag16) {
      Class<?> classValue = flag16 ? OrderedRenderCommandQueue.class : RenderCommandQueue.class;
      return Proxy.newProxyInstance(classValue.getClassLoader(), new Class[]{classValue}, (arg3, arg4, arg) -> {
         if (arg4.isDefault()) {
            return InvocationHandler.invokeDefault(arg3, arg4, arg);
         } else {
            String text2 = describe(arg4);
            if (text2.equals("order")) {
               return wrapQueue(((OrderedRenderCommandQueue)renderCommandQueue).getBatchingQueue((Integer)arg[0]), selfVisuals3, material7, false);
            } else if (!text2.equals("submitItem")) {
               try {
                  return arg4.invoke(renderCommandQueue, arg);
               } catch (InvocationTargetException invocationTargetException) {
                  throw invocationTargetException.getCause();
               }
            } else {
               MatrixStack matrices10 = (MatrixStack)arg[0];
               int i9 = (Integer)arg[2];
               int i10 = (Integer)arg[3];
               int[] is3 = (int[])((int[])arg[5]).clone();
               List list = List.copyOf((List)arg[6]);
               LinkedHashMap<Object, ArrayList<Object>> map = new LinkedHashMap<>();

               for (BakedQuad bakedQuad3 : (Iterable<BakedQuad>) (Iterable<?>) list) {
                  TextureSpec textureSpec2 = ((RenderLayer)arg[7]).renderSetup.textures.get("Sampler0");
                  if (textureSpec2 == null) {
                     return arg4.invoke(renderCommandQueue, arg);
                  }

                  map.computeIfAbsent(textureSpec2.location(), arg5 -> new ArrayList<>()).add(bakedQuad3);
               }

               double d7 = matrices10.peek().getPositionMatrix().m30();
               double d8 = matrices10.peek().getPositionMatrix().m31();
               double d6 = selfVisuals3.modelOpacity.getValue();

               for (java.util.Map.Entry entry6 : map.entrySet()) {
                  List list2 = List.copyOf((Collection)entry6.getValue());
                  renderCommandQueue.submitCustom(matrices10, layerFor((Identifier)entry6.getKey(), material7, true), (arg6, arg2) -> {
                     CosmeticSubmissionHandler.Motion motion2 = new CosmeticSubmissionHandler.Motion(arg2, material7, GuiTheme.intValue, d6, d7, d8, selfVisuals3);

                     for (BakedQuad bakedQuad4 : (Iterable<BakedQuad>) (Iterable<?>) list2) {
                        int i11 = bakedQuad4.tintIndex();
                        emitQuad(motion2, arg6, bakedQuad4, i11 >= 0 && i11 < is3.length ? is3[i11] : -1, i9, i10);
                     }
                  });
               }

               return null;
            }
         }
      });
   }

   public static boolean renderPart(ModelPart modelPart2, MatrixStack matrices11, OrderedRenderCommandQueue orderedRenderCommandQueue3, RenderLayer renderLayer4, int i12, int i13, Sprite sprite2) {
      SelfVisuals selfVisuals4 = SelfVisuals.getSelfVisuals();
      if (selfVisuals4 != null
         && selfVisuals4.isOperational()
         && selfVisuals4.isMaterial()
         && selfVisuals4.firstPersonArms.getValue()
         && (!selfVisuals4.isZ() || EntityMaterialRenderer.ensureInitialized())) {
         TextureSpec textureSpec3 = renderLayer4.renderSetup.textures.get("Sampler0");
         if (textureSpec3 == null) {
            return false;
         } else {
            CosmeticSubmissionHandler.Material material8 = selfVisuals4.getMaterial() == null ? CosmeticSubmissionHandler.Material.TINT : selfVisuals4.getMaterial();
            double d9 = matrices11.peek().getPositionMatrix().m31();
            double d10 = matrices11.peek().getPositionMatrix().m30();
            orderedRenderCommandQueue3.submitCustom(matrices11, layerFor(textureSpec3.location(), material8, true), (arg8, arg7) -> {
               long l = DebugProfiler.startTimer();
               MatrixStack matrices12 = new MatrixStack();
               matrices12.peek().copy(arg8);
               VertexConsumer consumer5 = new CosmeticSubmissionHandler.Motion(arg7, material8, GuiTheme.intValue, selfVisuals4.opacity(), d10, d9, selfVisuals4);
               if (sprite2 != null) {
                  consumer5 = sprite2.getTextureSpecificVertexConsumer(consumer5);
               }

               try {
                  modelPart2.render(matrices12, consumer5, i12, i13);
               } catch (RuntimeException e2) {
                  ClientLog.errorOnce("SelfVisuals", "First-person arm stage=geometry shader=model/material failed; restoring vanilla on next frame", e2);
                  if (selfVisuals4.isZ()) {
                     EntityMaterialRenderer.disableOnError(e2);
                  } else {
                     selfVisuals4.disable();
                  }
               } finally {
                  DebugProfiler.addSample("SelfVisuals", l);
               }
            });
            return true;
         }
      } else {
         return false;
      }
   }

   public static void warmUp() {
      layerFor(Identifier.of("minecraft", "textures/entity/player/wide/steve.png"), CosmeticSubmissionHandler.Material.GLASS, true);
   }

   public static boolean isTranslucent(CosmeticSubmissionHandler.Material material9) {
      return material9 == CosmeticSubmissionHandler.Material.GLASS
         || material9 == CosmeticSubmissionHandler.Material.GLASS_MASK
         || material9 == CosmeticSubmissionHandler.Material.GLASS_GLOW;
   }

   public static boolean contains(CosmeticSubmissionHandler.Material material10) {
      return MATERIAL_SET.contains(material10);
   }

   private VertexConsumer consumerFor(Identifier id2) {
      return new CosmeticSubmissionHandler.Motion(
         this.effectDrawBuffers
            .consumerFor(
               layerFor(
                  id2,
                  this.material,
                  this.material == CosmeticSubmissionHandler.Material.CHAMS_SURFACE
                     || this.flag
                        && !this.flag2
                        && this.material != CosmeticSubmissionHandler.Material.GLASS_MASK
                        && this.material != CosmeticSubmissionHandler.Material.GLASS_GLOW
               )
            ),
         this.material,
         this.intValue,
         this.doubleValue,
         this.z,
         this.doubleValue2,
         this.selfVisuals
      );
   }

   static boolean needsTexture(CosmeticSubmissionHandler.Material material11, boolean flag17, boolean flag18) {
      return flag17
         && flag18
         && (
            material11 == CosmeticSubmissionHandler.Material.RAINBOW
               || material11 == CosmeticSubmissionHandler.Material.HOLOGRAM
               || material11 == CosmeticSubmissionHandler.Material.TINT
               || material11 == CosmeticSubmissionHandler.Material.ORIGINAL
               || material11 == CosmeticSubmissionHandler.Material.GLASS
               || contains(material11) && material11 != CosmeticSubmissionHandler.Material.CHAMS_GHOST
         );
   }

   private VertexConsumer consumerForLayer(RenderLayer renderLayer5) {
      if (renderLayer5.getRenderPipeline() == RenderPipelines.GLINT) {
         return needsTexture(this.material, this.flag, this.flag3) ? this.effectDrawBuffers.consumerFor(renderLayer5) : null;
      } else {
         TextureSpec textureSpec4 = renderLayer5.renderSetup.textures.get("Sampler0");
         return textureSpec4 == null ? null : this.consumerFor(textureSpec4.location());
      }
   }

   private static RenderLayer layerFor(Identifier id3, CosmeticSubmissionHandler.Material material12, boolean flag19) {
      CosmeticSubmissionHandler.Snapshot snapshot = new CosmeticSubmissionHandler.Snapshot(id3, material12, flag19);
      RenderLayer renderLayer6 = RENDER_LAYER_BY_SNAPSHOT.get(snapshot);
      if (renderLayer6 != null) {
         return renderLayer6;
      } else {
         if (RENDER_LAYER_BY_SNAPSHOT.size() >= 256) {
            RENDER_LAYER_BY_SNAPSHOT.clear();
         }

         CosmeticSubmissionHandler.MaterialDepthWrite materialDepthWrite = new CosmeticSubmissionHandler.MaterialDepthWrite(material12, flag19);
         RenderPipeline renderPipeline = RENDER_PIPELINE_BY_MATERIAL_DEPTH_WRITE.get(materialDepthWrite);
         if (renderPipeline == null) {
            Builder builder2 = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
               .withLocation(Identifier.of("larp-client", "model_" + material12.name().toLowerCase(Locale.ROOT) + (flag19 ? "_solid" : "_transparent")))
               .withFragmentShader(Identifier.of("larp-client", "model/material"))
               .withVertexShader(Identifier.of("larp-client", "model/material"))
               .withVertexFormat(VertexFormats.POSITION_COLOR_TEXTURE_OVERLAY_LIGHT_NORMAL, DrawMode.QUADS)
               .withDepthTestFunction(
                  material12 == CosmeticSubmissionHandler.Material.CHAMS_HIDDEN ? DepthTestFunction.GREATER_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST
               )
               .withDepthWrite(flag19)
               .withCull(material12 != CosmeticSubmissionHandler.Material.MASK && material12 != CosmeticSubmissionHandler.Material.CHAMS_SURFACE);
            if (material12 == CosmeticSubmissionHandler.Material.CHAMS_SURFACE) {
               builder2.withoutBlend();
               builder2.withShaderDefine("CHAMS_SURFACE");
            }

            if (isTranslucent(material12)) {
               builder2.withShaderDefine("LIQUID_GLASS");
            }

            if (material12 == CosmeticSubmissionHandler.Material.GLASS_MASK) {
               builder2.withShaderDefine("GLASS_MASK");
            }

            if (material12 == CosmeticSubmissionHandler.Material.GLASS_GLOW) {
               builder2.withShaderDefine("GLASS_GLOW");
            }

            if (material12 == CosmeticSubmissionHandler.Material.GLASS_MASK) {
               builder2.withoutBlend();
            }

            if (material12 == CosmeticSubmissionHandler.Material.RAINBOW) {
               builder2.withShaderDefine("RAINBOW");
            }

            if (material12 == CosmeticSubmissionHandler.Material.MASK
               || material12 == CosmeticSubmissionHandler.Material.SILHOUETTE
               || material12 == CosmeticSubmissionHandler.Material.CHAMS_VISIBLE
               || material12 == CosmeticSubmissionHandler.Material.CHAMS_HIDDEN) {
               builder2.withShaderDefine("SILHOUETTE");
            }

            if (material12 == CosmeticSubmissionHandler.Material.HOLOGRAM) {
               builder2.withShaderDefine("HOLOGRAM");
            }

            if (material12 == CosmeticSubmissionHandler.Material.MASK) {
               builder2.withShaderDefine("DEPTH_BIAS");
            }

            if (contains(material12)) {
               builder2.withShaderDefine("CHAMS_STYLE");
               builder2.withShaderDefine("STYLE_" + material12.name().substring("CHAMS_".length()));
            }

            if (material12 == CosmeticSubmissionHandler.Material.CHAMS_VISIBLE || material12 == CosmeticSubmissionHandler.Material.CHAMS_HIDDEN) {
               builder2.withShaderDefine("CHAMS");
            }

            if (material12 == CosmeticSubmissionHandler.Material.DISSOLVE || material12 == CosmeticSubmissionHandler.Material.DISSOLVE_GLOW) {
               builder2.withShaderDefine("DISSOLVE");
            }

            if (material12 == CosmeticSubmissionHandler.Material.DISSOLVE_GLOW) {
               builder2.withShaderDefine("DISSOLVE_GLOW");
            }

            renderPipeline = builder2.build();
            WorldLabelLayout.precompile(renderPipeline);
            RENDER_PIPELINE_BY_MATERIAL_DEPTH_WRITE.put(materialDepthWrite, renderPipeline);
            ClientLog.info("Shader", "Player material initialized: {} shader=model/material", material12);
         }

         RenderLayer renderLayer7 = RenderLayer.of("larp_model_" + material12, RenderSetup.builder(renderPipeline).texture("Sampler0", id3).translucent().build());
         RENDER_LAYER_BY_SNAPSHOT.put(snapshot, renderLayer7);
         return renderLayer7;
      }
   }

   public static enum Material {
      ORIGINAL,
      TINT,
      HOLOGRAM,
      SILHOUETTE,
      RAINBOW,
      MASK,
      CHAMS_VISIBLE,
      CHAMS_HIDDEN,
      DISSOLVE,
      DISSOLVE_GLOW,
      GLASS,
      GLASS_MASK,
      GLASS_GLOW,
      CHAMS_SURFACE,
      CHAMS_SOLID,
      CHAMS_GLOW,
      CHAMS_METALLIC,
      CHAMS_CAMO,
      CHAMS_MARBLE,
      CHAMS_GLITTER,
      CHAMS_GHOST;
   }

   private record MaterialDepthWrite(CosmeticSubmissionHandler.Material material, boolean depthWrite) {
   }

   static final class Motion implements VertexConsumer {
      private final VertexConsumer vertexConsumer;
      private final CosmeticSubmissionHandler.Material material;
      private final int intValue;
      private final double doubleValue;
      private final double doubleValue2;
      private final double doubleValue3;
      private final boolean flag;
      private final boolean flag2;
      private final boolean flag3;
      private final boolean flag4;
      private final boolean flag5;
      private final int intValue2;
      private final int intValue3;
      private final int intValue4;
      private final int intValue5;
      private final int intValue6;
      private final double y;
      private final double x;
      private final double doubleValue4;
      private final int intValue7;
      private float floatValue;
      private float floatValue2;
      private int intValue8;
      private int intValue9 = -1;

      Motion(VertexConsumer consumer6, CosmeticSubmissionHandler.Material material13, int i14, double d11, double d12, double d13, SelfVisuals selfVisuals5) {
         this.vertexConsumer = consumer6;
         this.material = material13;
         this.intValue = i14;
         this.doubleValue = d11;
         this.doubleValue2 = d12;
         this.doubleValue3 = d13;
         this.flag4 = CosmeticSubmissionHandler.isTranslucent(material13) && selfVisuals5 != null;
         this.intValue2 = EntityMaterialRenderer.getTint();
         this.intValue3 = EntityMaterialRenderer.getOpacity();
         this.y = this.flag4 ? EntityMaterialRenderer.flowPhase(selfVisuals5) : 0.0;
         this.flag5 = CosmeticSubmissionHandler.contains(material13) && selfVisuals5 != null;
         int i15 = this.flag5 ? selfVisuals5.secondaryColor() : 0;
         this.intValue4 = i15 >> 8 & 65535;
         this.intValue5 = this.flag5 ? i15 & 0xFF | (int)Math.round(selfVisuals5.shading.getValue() * 255.0) << 8 : 0;
         this.intValue6 = this.flag5 ? (int)Math.round(selfVisuals5.patternScale.getValue() * 256.0) : 0;
         this.flag = material13 == CosmeticSubmissionHandler.Material.RAINBOW && selfVisuals5 != null;
         this.flag2 = this.flag && selfVisuals5.direction.is("Horizontal");
         this.x = this.flag ? selfVisuals5.gradientScale.getValue() : 0.0;
         this.doubleValue4 = this.flag5
            ? RenderClock.getTime() * selfVisuals5.patternSpeed.getValue() % 1.0
            : (
               this.flag && !selfVisuals5.direction.is("Static")
                  ? RenderClock.getTime() * selfVisuals5.rainbowSpeed.getValue() * (selfVisuals5.direction.is("Upward") ? -1 : 1) % 1.0
                  : 0.0
            );
         this.flag3 = this.flag
            || this.flag4
            || this.flag5
            || material13 == CosmeticSubmissionHandler.Material.MASK
            || material13 == CosmeticSubmissionHandler.Material.SILHOUETTE
            || material13 == CosmeticSubmissionHandler.Material.CHAMS_VISIBLE
            || material13 == CosmeticSubmissionHandler.Material.CHAMS_SURFACE
            || material13 == CosmeticSubmissionHandler.Material.CHAMS_HIDDEN;
         int i16 = this.flag
            ? 0xFF000000 | (int)(selfVisuals5.saturation.getValue() * 255.0) << 16 | (int)(selfVisuals5.brightness.getValue() * 255.0) << 8
            : (this.flag4 ? EntityMaterialRenderer.colorAt(selfVisuals5, 1.0) : (this.flag5 ? selfVisuals5.primaryColor() : i14));
         this.intValue7 = ColorMath.fade(i16, d11);
      }

      @Override
      public VertexConsumer vertex(float f2, float f3, float f4) {
         this.floatValue = f2;
         this.floatValue2 = f3;
         if (this.flag4) {
            this.intValue9++;
         }

         this.vertexConsumer.vertex(f2, f3, f4);
         return this;
      }

      @Override
      public VertexConsumer color(int i17, int i18, int i19, int i20) {
         return this.color(i20 << 24 | i17 << 16 | i18 << 8 | i19);
      }

      @Override
      public VertexConsumer color(int i21) {
         int i22 = this.intValue8;
         if (this.flag4) {
            i22 = (int)(this.y * 4096.0);
         } else if (this.flag5) {
            i22 = (int)(this.doubleValue4 * 4096.0);
         } else if (this.flag) {
            double d14 = this.flag2 ? this.floatValue - this.doubleValue2 : this.floatValue2 - this.doubleValue3;
            double d15 = d14 * this.x + this.doubleValue4;
            i22 = Math.clamp(Math.round(d15 * 4096.0), -32768, 32767);
         }

         int i23 = this.intValue9 & 3;
         this.vertexConsumer.light(i22, this.flag4 ? (i23 == 2 ? 3 : (i23 == 3 ? 2 : i23)) : (this.flag5 ? this.intValue6 : 0));
         this.vertexConsumer
            .color(
               this.flag3
                  ? this.intValue7
                  : ColorMath.fade(
                     this.material == CosmeticSubmissionHandler.Material.ORIGINAL ? i21 : ColorMath.lerpColor(i21, this.intValue, 0.85), this.doubleValue
                  )
            );
         return this;
      }

      @Override
      public VertexConsumer texture(float f5, float f6) {
         this.vertexConsumer.texture(f5, f6);
         return this;
      }

      @Override
      public VertexConsumer overlay(int i24, int i25) {
         this.vertexConsumer
            .overlay(this.flag4 ? this.intValue2 : (this.flag5 ? this.intValue4 : i24), this.flag4 ? this.intValue3 : (this.flag5 ? this.intValue5 : i25));
         return this;
      }

      @Override
      public VertexConsumer light(int i26, int i27) {
         return this;
      }

      @Override
      public VertexConsumer normal(float f7, float f8, float f9) {
         this.vertexConsumer.normal(f7, f8, f9);
         return this;
      }

      @Override
      public VertexConsumer lineWidth(float f10) {
         return this;
      }
   }

   private record Snapshot(Identifier texture, CosmeticSubmissionHandler.Material material, boolean depthWrite) {
   }
}
