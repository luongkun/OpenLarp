package com.larpclient;

import com.larpclient.module.AstralWeaponTrails;
import com.larpclient.module.Halloween;
import com.larpclient.module.SwordModels;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.lang.reflect.InvocationTargetException;
import java.lang.reflect.Proxy;
import java.util.ArrayList;
import java.util.IdentityHashMap;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.render.model.BakedQuad;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemDisplayContext;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import net.minecraft.util.math.Direction.Axis;
import org.joml.Vector3fc;

public final class WeaponTrailRenderer {
   private static final WeaponTrailHistory[] WEAPON_TRAIL_HISTORYS = new WeaponTrailHistory[]{new WeaponTrailHistory(), new WeaponTrailHistory()};
   private static final BladeTipCache[] y = new BladeTipCache[]{new BladeTipCache(), new BladeTipCache()};
   private static final LinkedHashMap<BakedQuad, BladeAxis.Segment> x = new LinkedHashMap<>();
   private static final IdentityHashMap<float[], BladeAxis.Segment> IDENTITY_HASH_MAP = new IdentityHashMap<>();
   private static int intValue = -1;
   private static boolean flag;
   private static boolean flag2;

   public static void reset() {
      for (WeaponTrailHistory weaponTrailHistory : WEAPON_TRAIL_HISTORYS) {
         weaponTrailHistory.clear();
      }

      for (BladeTipCache bladeTipCache : y) {
         bladeTipCache.clear();
      }

      x.clear();
      IDENTITY_HASH_MAP.clear();
      flag2 = false;
      flag = false;
   }

   public static void clearHand(Hand hand2) {
      int i = hand2 == Hand.MAIN_HAND ? 0 : 1;
      WEAPON_TRAIL_HISTORYS[i].clear();
      y[i].clear();
   }

   public static int sampleCount() {
      return WEAPON_TRAIL_HISTORYS[0].getCount() + WEAPON_TRAIL_HISTORYS[1].getCount();
   }

   public static void prune(double d, double d2) {
      for (WeaponTrailHistory weaponTrailHistory2 : WEAPON_TRAIL_HISTORYS) {
         weaponTrailHistory2.prune(d, d2);
      }
   }

   private static boolean isTrailItem(ItemStack stack) {
      if (!Halloween.isReady()) {
         AstralWeaponTrails astralWeaponTrails = AstralWeaponTrails.getAstralWeaponTrails();
         return astralWeaponTrails != null && astralWeaponTrails.isTrailItem(stack);
      } else {
         MinecraftClient client2 = MinecraftClient.getInstance();
         return SwordModels.isSword(stack)
            && client2.world != null
            && client2.player != null
            && client2.player.isAlive()
            && !client2.player.isUsingSpyglass()
            && client2.options.getPerspective().isFirstPerson();
      }
   }

   public static WeaponTrailMesher.Style getStyle() {
      CinematicQuality cinematicQuality = Halloween.getHalloween().intensity();
      return new WeaponTrailMesher.Style(
         "Astral", 0.22, 0.44, cinematicQuality.doubleValue3 * 0.75, -7026494, -3046331, cinematicQuality.isEnabled(), false, true, cinematicQuality == CinematicQuality.CINEMATIC ? 3 : 2
      );
   }

   public static void wrapItemRender(
      ItemRenderState itemRenderState,
      MatrixStack matrices,
      OrderedRenderCommandQueue orderedRenderCommandQueue,
      OrderedRenderCommandQueue orderedRenderCommandQueue2,
      ItemStack stack2,
      ItemDisplayContext itemDisplayContext,
      Hand hand3,
      float f,
      float f2,
      int i2,
      int i3,
      int i4
   ) {
      if (isTrailItem(stack2) && itemDisplayContext.isFirstPerson() && !flag) {
         WeaponTrailRenderer.State state = new WeaponTrailRenderer.State();
         OrderedRenderCommandQueue orderedRenderCommandQueue3 = (OrderedRenderCommandQueue)Proxy.newProxyInstance(
            OrderedRenderCommandQueue.class.getClassLoader(), new Class[]{OrderedRenderCommandQueue.class}, (arg3, arg, arg2) -> {
               if (arg.getName().equals("submitItem")) {
                  try {
                     List list = (List)arg2[6];
                     state.captureQuads((MatrixStack)arg2[0], list);
                  } catch (RuntimeException e) {
                     disableOnError(e);
                  }
               }

               try {
                  return arg.invoke(orderedRenderCommandQueue, arg2);
               } catch (InvocationTargetException invocationTargetException) {
                  throw invocationTargetException.getCause();
               }
            }
         );
         itemRenderState.render(matrices, orderedRenderCommandQueue3, i2, i3, i4);
         if (state.segment != null) {
            captureSwing(hand3, stack2, state.segment2, state.segment, f, f > 0.0F, orderedRenderCommandQueue2);
         } else if (!flag2) {
            flag2 = true;
            ClientLog.debug("WeaponTrails", "No usable native sword blade quads; this model keeps ordinary rendering without a guessed trail attachment");
         }
      } else {
         itemRenderState.render(matrices, orderedRenderCommandQueue, i2, i3, i4);
      }
   }

   public static void captureBlade(
      Hand hand4, ItemStack stack3, float[] fs, int i5, MatrixStack matrices2, float f3, boolean flag3, OrderedRenderCommandQueue orderedRenderCommandQueue4
   ) {
      if (isTrailItem(stack3) && !flag) {
         try {
            BladeAxis.Segment segment3 = IDENTITY_HASH_MAP.get(fs);
            if (segment3 == null) {
               segment3 = BladeAxis.fromVertices(fs);
               if (segment3 == null) {
                  return;
               }

               if (IDENTITY_HASH_MAP.size() >= 12) {
                  IDENTITY_HASH_MAP.clear();
               }

               IDENTITY_HASH_MAP.put(fs, segment3);
            }

            captureSwing(hand4, stack3, segment3, segment3.transform(matrices2.peek().getPositionMatrix(), i5), f3, flag3, orderedRenderCommandQueue4);
         } catch (RuntimeException e2) {
            disableOnError(e2);
         }
      }
   }

   private static void captureSwing(
      Hand hand5, ItemStack stack4, BladeAxis.Segment segment4, BladeAxis.Segment segment5, float f4, boolean flag4, OrderedRenderCommandQueue orderedRenderCommandQueue5
   ) {
      AstralWeaponTrails astralWeaponTrails2 = AstralWeaponTrails.getAstralWeaponTrails();
      if (isTrailItem(stack4) && !flag) {
         long l = DebugProfiler.startTimer();

         try {
            if (intValue != BloomQuality.intValue) {
               reset();
               intValue = BloomQuality.intValue;
            }

            int i6 = hand5 == Hand.MAIN_HAND ? 0 : 1;
            WeaponTrailHistory weaponTrailHistory3 = WEAPON_TRAIL_HISTORYS[i6];
            WeaponTrailMesher.Style style = Halloween.isReady() ? getStyle() : astralWeaponTrails2.getStyle();
            DebugProfiler.addTime("Weapon trail blade captures", 1L);
            DebugProfiler.addTime("Weapon trail active captures", flag4 && f4 > 0.0F ? 1L : 0L);
            DebugProfiler.setCounter(i6 == 0 ? "Weapon trail main swing (milli)" : "Weapon trail offhand swing (milli)", Math.round(f4 * 1000.0F));
            weaponTrailHistory3.recordValue(
               y[i6].cached(stack4, segment4),
               segment5.root(),
               segment5.tip(),
               RenderClock.getTime(),
               f4,
               flag4,
               style.duration(),
               Halloween.isReady() ? RenderQuality.scaleBudget(48) : astralWeaponTrails2.sampleBudget()
            );
            WeaponTrailMesher.Mesh mesh = WeaponTrailMesher.build(weaponTrailHistory3.samples(), RenderClock.getTime(), style);
            DebugProfiler.setCounter("Weapon trail history", sampleCount());
            DebugProfiler.addTime("Weapon trail vertices", mesh.vertices());
            if (mesh.vertices() == 0) {
               return;
            }

            WeaponTrailRenderer.State2.reset();
            if (!mesh.body().isEmpty()) {
               submitMesh(orderedRenderCommandQueue5, mesh.body(), false);
            }

            if (!mesh.light().isEmpty()) {
               submitMesh(orderedRenderCommandQueue5, mesh.light(), true);
            }

            return;
         } catch (RuntimeException e3) {
            disableOnError(e3);
         } finally {
            DebugProfiler.addSample("Weapon trails", l);
         }
      }
   }

   private static void submitMesh(OrderedRenderCommandQueue orderedRenderCommandQueue6, WeaponTrailMesher.VertexBuffer vertexBuffer, boolean flag5) {
      orderedRenderCommandQueue6.getBatchingQueue(flag5 ? 3 : 2).submitCustom(new MatrixStack(), WeaponTrailRenderer.State2.layerFor(flag5), (arg5, arg4) -> {
         try {
            for (int i7 = 0; i7 < vertexBuffer.getCount(); i7++) {
               arg4.vertex(arg5, vertexBuffer.xAt(i7), vertexBuffer.yAt(i7), vertexBuffer.zAt(i7)).color(vertexBuffer.colorAt(i7));
            }
         } catch (RuntimeException e4) {
            disableOnError(e4);
         }
      });
   }

   private static void disableOnError(RuntimeException e5) {
      for (WeaponTrailHistory weaponTrailHistory4 : WEAPON_TRAIL_HISTORYS) {
         weaponTrailHistory4.clear();
      }

      if (!flag) {
         ClientLog.error("WeaponTrails", "Native blade capture/submission failed; trails suspended until toggle or resource reload", e5);
      }

      flag = true;
   }

   private WeaponTrailRenderer() {
   }

   private static final class State {
      BladeAxis.Segment segment;
      BladeAxis.Segment segment2;

      void captureQuads(MatrixStack matrices3, List<BakedQuad> list2) {
         if (!list2.isEmpty()) {
            BakedQuad bakedQuad = list2.getFirst();
            BladeAxis.Segment segment6 = WeaponTrailRenderer.x.get(bakedQuad);
            if (segment6 == null) {
               ArrayList list3 = new ArrayList(Math.min(4096, list2.size() * 4));

               for (BakedQuad bakedQuad2 : list2) {
                  if (bakedQuad2.face().getAxis() != Axis.Z) {
                     for (int i8 = 0; i8 < 4 && list3.size() < 4096; i8++) {
                        Vector3fc vector3fc = bakedQuad2.getPosition(i8);
                        list3.add(new Vec3d(vector3fc.x(), vector3fc.y(), vector3fc.z()));
                     }
                  }
               }

               if (list3.size() < 4) {
                  for (BakedQuad bakedQuad3 : list2) {
                     for (int i9 = 0; i9 < 4 && list3.size() < 4096; i9++) {
                        Vector3fc vector3fc2 = bakedQuad3.getPosition(i9);
                        list3.add(new Vec3d(vector3fc2.x(), vector3fc2.y(), vector3fc2.z()));
                     }
                  }
               }

               segment6 = BladeAxis.fromPoints(list3);
               if (segment6 == null) {
                  return;
               }

               if (WeaponTrailRenderer.x.size() >= 32) {
                  WeaponTrailRenderer.x.remove(WeaponTrailRenderer.x.keySet().iterator().next());
               }

               WeaponTrailRenderer.x.put(bakedQuad, segment6);
            }

            BladeAxis.Segment segment7 = segment6.transform(matrices3.peek().getPositionMatrix(), 1);
            if (this.segment == null || segment7.length() > this.segment.length()) {
               this.segment = segment7;
               this.segment2 = segment6;
            }
         }
      }
   }

   private static final class State2 {
      private static final RenderLayer RENDER_LAYER = layer(false);
      private static final RenderLayer RENDER_LAYER2 = layer(true);
      private static int intValue = -1;

      private static RenderLayer layer(boolean flag6) {
         RenderPipeline renderPipeline = RenderPipeline.builder(RenderPipelines.POSITION_COLOR_SNIPPET)
            .withLocation(Identifier.of("larp-client", flag6 ? "weapon_trail_light" : "weapon_trail_body"))
            .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
            .withDepthWrite(false)
            .withBlend(flag6 ? BlendFunction.LIGHTNING : BlendFunction.TRANSLUCENT)
            .withCull(false)
            .build();
         return RenderLayer.of(flag6 ? "larp_weapon_trail_light" : "larp_weapon_trail_body", RenderSetup.builder(renderPipeline).translucent().build());
      }

      static RenderLayer layerFor(boolean flag7) {
         return flag7 ? RENDER_LAYER2 : RENDER_LAYER;
      }

      static void reset() {
         if (intValue != BloomQuality.intValue) {
            WorldLabelLayout.precompile(RENDER_LAYER.getRenderPipeline());
            WorldLabelLayout.precompile(RENDER_LAYER2.getRenderPipeline());
            intValue = BloomQuality.intValue;
            ClientLog.debug("WeaponTrails", "Native depth-tested hand ribbon materials validated for generation {}", intValue);
         }
      }
   }
}
