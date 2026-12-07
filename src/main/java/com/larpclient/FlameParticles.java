package com.larpclient;

import com.larpclient.module.FlameHands;
import com.mojang.blaze3d.pipeline.BlendFunction;
import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.awt.Color;
import java.util.ArrayList;
import java.util.Random;
import java.util.random.RandomGenerator;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.render.Camera;
import net.minecraft.client.render.RenderLayer;
import net.minecraft.client.render.RenderSetup;
import net.minecraft.client.render.VertexConsumer;
import net.minecraft.client.render.command.OrderedRenderCommandQueue;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.client.util.math.MatrixStack.Entry;
import net.minecraft.util.Arm;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Vector3f;

public final class FlameParticles {
   public static final int INT_VALUE = 768;
   private static final Identifier IDENTIFIER = Identifier.of("larp-client", "textures/particles/flame.png");
   private static final Identifier IDENTIFIER2 = Identifier.of("larp-client", "textures/particles/flame_glow.png");
   private static final FlameParticles.State[] STATES = new FlameParticles.State[]{
      new FlameParticles.State(new Random()), new FlameParticles.State(new Random())
   };
   private static Object lock;
   private static Object lock2;
   private static int intValue = -1;
   private static boolean flag;
   private static Vec3d vec3d;

   public static void reset() {
      for (FlameParticles.State state : STATES) {
         state.reset();
      }

      lock2 = null;
      lock = null;
      vec3d = null;
      flag = false;
   }

   public static void tick() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      if (lock != client2.world || lock2 != client2.player || intValue != BloomQuality.intValue) {
         reset();
         lock = client2.world;
         lock2 = client2.player;
         intValue = BloomQuality.intValue;
      }

      if (client2.player != null) {
         Vec3d vec = client2.player.getEntityPos();
         if (vec3d != null && vec3d.squaredDistanceTo(vec) > 64.0) {
            for (FlameParticles.State state2 : STATES) {
               state2.reset();
            }

            ClientLog.debug("FlameHands", "Cleared histories after player relocation");
         }

         vec3d = vec;
      }

      if (client2.player == null || client2.world == null || !client2.options.getPerspective().isFirstPerson()) {
         for (FlameParticles.State state3 : STATES) {
            state3.reset();
         }
      }
   }

   public static void render(Arm arm, MatrixStack matrices, OrderedRenderCommandQueue orderedRenderCommandQueue, boolean flag2) {
      FlameHands flameHands = FlameHands.getX();
      MinecraftClient client3 = MinecraftClient.getInstance();
      if (flameHands != null && flameHands.isRuntimeActive() && client3.player != null && client3.world != null && client3.options.getPerspective().isFirstPerson()) {
         tick();
         FlameParticles.State state4 = STATES[arm == Arm.RIGHT ? 0 : 1];
         if (!flameHands.isHandEnabled(arm == client3.player.getMainArm(), flag2)) {
            state4.reset();
         } else if (!flag) {
            try {
               FlameParticles.State3.reset();
               Camera camera = client3.gameRenderer.getCamera();
               Vec3d vec2 = client3.player.getVelocity();
               Vector3f vec3 = new Vector3f((float)vec2.x, (float)vec2.y, (float)vec2.z).rotate(new Quaternionf(camera.getRotation()).conjugate());
               FlameParticles.Snapshot snapshot2 = flameHands.snapshot();
               state4.tick(RenderClock.getTime(), camera.getYaw(), camera.getPitch(), vec3.x, vec3.y, vec3.z, flag2, snapshot2);
               double[] ds = state4.project(matrices.peek().getPositionMatrix(), snapshot2);
               if (ds.length == 0) {
                  return;
               }

               orderedRenderCommandQueue.getBatchingQueue(2)
                  .submitCustom(new MatrixStack(), FlameParticles.State3.layerFor(flameHands.renderMode.is("Glow")), (arg, arg2) -> emitQuad(ds, arg, arg2));
               DebugProfiler.setCounter("Flame hand particles", ds.length / 6);
            } catch (RuntimeException e) {
               for (FlameParticles.State state5 : STATES) {
                  state5.reset();
               }

               flag = true;
               ClientLog.error("FlameHands", "Hand particle submission failed; suspended until disable or resource reload", e);
            }
         }
      }
   }

   private static void emitQuad(double[] ds2, Entry entry, VertexConsumer consumer) {
      for (int i = 0; i < ds2.length; i += 6) {
         float f = (float)ds2[i];
         float f2 = (float)ds2[i + 1];
         float f3 = (float)ds2[i + 2];
         float f4 = (float)ds2[i + 3] * 0.5F;
         float f5 = (float)ds2[i + 4];
         float f6 = (float)Math.cos(f5) * f4;
         float f7 = (float)Math.sin(f5) * f4;
         int i2 = (int)((long)ds2[i + 5]);
         vertex(consumer, entry, f - f6 - f7, f2 + f6 - f7, f3, i2, 0.0F, 1.0F);
         vertex(consumer, entry, f + f6 - f7, f2 + f6 + f7, f3, i2, 1.0F, 1.0F);
         vertex(consumer, entry, f + f6 + f7, f2 - f6 + f7, f3, i2, 1.0F, 0.0F);
         vertex(consumer, entry, f - f6 + f7, f2 - f6 - f7, f3, i2, 0.0F, 0.0F);
      }
   }

   private static void vertex(VertexConsumer consumer2, Entry entry2, float f8, float f9, float f10, int i3, float f11, float f12) {
      consumer2.vertex(entry2, f8, f9, f10).color(i3).texture(f11, f12);
   }

   public static float flicker(float f13) {
      float f14 = f13 % 360.0F;
      return f14 >= 180.0F ? f14 - 360.0F : (f14 < -180.0F ? f14 + 360.0F : f14);
   }

   public static int colorFor(double d, FlameParticles.Snapshot snapshot3) {
      String text = snapshot3.colorMode;

      return switch (text) {
         case "Gradient" -> gradientColor(snapshot3.primary, snapshot3.secondary, (float)(Math.sin(d * 3.0) * 0.5 + 0.5));
         case "Rainbow" -> Color.HSBtoRGB((float)(d % 4.0 / 4.0), 1.0F, 1.0F);
         default -> snapshot3.primary;
      };
   }

   public static int gradientColor(int i4, int i5, float f15) {
      float f16 = Math.clamp(f15, 0.0F, 1.0F);
      int i6 = 0;

      for (int i7 = 0; i7 <= 24; i7 += 8) {
         i6 |= Math.round((i4 >>> i7 & 0xFF) * (1.0F - f16) + (i5 >>> i7 & 0xFF) * f16) << i7;
      }

      return i6;
   }

   private FlameParticles() {
   }

   public record Snapshot(
      float size, float density, float lifetime, float buoyancy, float turbulence, float inertia, int primary, int secondary, String colorMode
   ) {
   }

   public static final class State {
      private final RandomGenerator randomGenerator;
      private final ArrayList<FlameParticles.State2> state2s = new ArrayList<>();
      private double doubleValue = Double.NaN;
      private double doubleValue2;
      private float floatValue;
      private float floatValue2;

      public State(RandomGenerator random2) {
         this.randomGenerator = random2;
      }

      public int size() {
         return this.state2s.size();
      }

      public void reset() {
         this.state2s.clear();
         this.doubleValue = Double.NaN;
         this.doubleValue2 = 0.0;
      }

      public void tick(double d2, float f17, float f18, float f19, float f20, float f21, boolean flag3, FlameParticles.Snapshot snapshot4) {
         if (!Double.isFinite(d2)) {
            this.reset();
         } else if (Double.isFinite(this.doubleValue) && !(d2 < this.doubleValue) && !(d2 - this.doubleValue > 0.25)) {
            float f22 = (float)Math.clamp(d2 - this.doubleValue, 0.0, 0.05);
            if (!(f22 <= 0.0F)) {
               this.doubleValue = d2;
               float f23 = FlameParticles.flicker(f17 - this.floatValue);
               float f24 = f18 - this.floatValue2;
               this.floatValue = f17;
               this.floatValue2 = f18;
               float f25 = snapshot4.inertia;
               float f26 = -f23 * f25 * 0.008F - f19 * f25 * 0.15F;
               float f27 = f24 * f25 * 0.008F - f20 * f25 * 0.15F + snapshot4.buoyancy * 0.012F;
               float f28 = -f21 * f25 * 0.15F;
               float f29 = f22 * 60.0F;
               float f30 = (float)Math.pow(0.86, f29);
               float f31 = snapshot4.turbulence * 0.008F;

               for (int i8 = 0; i8 < this.state2s.size(); i8++) {
                  FlameParticles.State2 state22 = this.state2s.get(i8);
                  if (d2 - state22.doubleValue >= state22.floatValue8) {
                     this.state2s.remove(i8--);
                  } else {
                     state22.floatValue = state22.floatValue + state22.floatValue4 * f29;
                     state22.floatValue2 = state22.floatValue2 + state22.floatValue5 * f29;
                     state22.floatValue3 = state22.floatValue3 + state22.floatValue6 * f29;
                     state22.floatValue4 = (state22.floatValue4 + (f26 + this.randomRange(-f31, f31)) * f29) * f30;
                     state22.floatValue5 = (state22.floatValue5 + (f27 + this.randomRange(-f31, f31) * 0.5F) * f29) * f30;
                     state22.floatValue6 = (state22.floatValue6 + (f28 + this.randomRange(-f31, f31)) * f29) * f30;
                     state22.floatValue9 = state22.floatValue9 + state22.floatValue10 * f22;
                  }
               }

               this.doubleValue2 += f22;
               double d3 = 1.0 / snapshot4.density;

               while (this.doubleValue2 + 1.0E-8 >= d3) {
                  this.doubleValue2 = Math.max(0.0, this.doubleValue2 - d3);
                  float f32 = this.randomGenerator.nextFloat();
                  float f33 = flag3 ? 0.45F : 0.15F;
                  float f34 = flag3 ? 0.06F : 0.04F;
                  FlameParticles.State2 state23 = new FlameParticles.State2();
                  state23.floatValue = this.randomRange(-f34, f34);
                  state23.floatValue2 = f32 * f33 + this.randomRange(-0.015F, 0.015F);
                  state23.floatValue3 = -f32 * f33 * 0.35F + this.randomRange(-0.015F, 0.015F);
                  state23.floatValue4 = this.randomRange(-0.001F, 0.001F);
                  state23.floatValue5 = this.randomRange(0.003F, 0.008F);
                  state23.floatValue6 = this.randomRange(-0.001F, 0.001F);
                  state23.floatValue7 = snapshot4.size * this.randomRange(0.7F, 1.3F) * (1.0F - f32 * 0.4F);
                  state23.floatValue8 = Math.max(0.1F, snapshot4.lifetime * this.randomRange(0.8F, 1.2F));
                  state23.doubleValue = d2;
                  state23.intValue = FlameParticles.colorFor(d2, snapshot4);
                  state23.floatValue9 = this.randomRange(0.0F, 360.0F);
                  state23.floatValue10 = this.randomRange(-90.0F, 90.0F);
                  if (this.state2s.size() >= 768) {
                     this.state2s.removeFirst();
                  }

                  this.state2s.add(state23);
               }
            }
         } else {
            this.reset();
            this.doubleValue = d2;
            this.floatValue = f17;
            this.floatValue2 = f18;
         }
      }

      private float randomRange(float f35, float f36) {
         return f35 + (f36 - f35) * this.randomGenerator.nextFloat();
      }

      public double[] project(Matrix4f matrix, FlameParticles.Snapshot snapshot5) {
         double[] ds3 = new double[this.state2s.size() * 6];
         int i9 = 0;

         for (FlameParticles.State2 state24 : this.state2s) {
            Vector3f vec4 = new Vector3f(state24.floatValue, state24.floatValue2, state24.floatValue3);
            matrix.transformPosition(vec4);
            float f37 = (float)Math.clamp((this.doubleValue - state24.doubleValue) / state24.floatValue8, 0.0, 1.0);
            int i10 = snapshot5.colorMode.equals("Gradient") ? FlameParticles.gradientColor(state24.intValue, snapshot5.secondary, f37) : state24.intValue;
            int i11 = Math.round((i10 >>> 24) * (1.0F - f37));
            ds3[i9++] = vec4.x;
            ds3[i9++] = vec4.y;
            ds3[i9++] = vec4.z;
            ds3[i9++] = state24.floatValue7;
            ds3[i9++] = (float)Math.toRadians(state24.floatValue9);
            ds3[i9++] = i10 & 16777215 | i11 << 24;
         }

         return ds3;
      }
   }

   private static final class State2 {
      float floatValue;
      float floatValue2;
      float floatValue3;
      float floatValue4;
      float floatValue5;
      float floatValue6;
      float floatValue7;
      float floatValue8;
      float floatValue9;
      float floatValue10;
      double doubleValue;
      int intValue;
   }

   private static final class State3 {
      private static final RenderPipeline RENDER_PIPELINE = RenderPipeline.builder(RenderPipelines.POSITION_TEX_COLOR_SNIPPET)
         .withLocation(Identifier.of("larp-client", "flame_hands"))
         .withFragmentShader(Identifier.of("larp-client", "particle/sprite"))
         .withDepthTestFunction(DepthTestFunction.LEQUAL_DEPTH_TEST)
         .withDepthWrite(false)
         .withBlend(BlendFunction.LIGHTNING)
         .withCull(false)
         .build();
      private static int intValue = -1;
      private static final RenderLayer RENDER_LAYER = createLayer("bloom", FlameParticles.IDENTIFIER);
      private static final RenderLayer y = createLayer("glow", FlameParticles.IDENTIFIER2);

      private static RenderLayer createLayer(String text2, Identifier id) {
         return RenderLayer.of("larp_flame_hand_" + text2, RenderSetup.builder(RENDER_PIPELINE).texture("Sampler0", id).build());
      }

      private static RenderLayer layerFor(boolean flag4) {
         return flag4 ? y : RENDER_LAYER;
      }

      private static void reset() {
         if (intValue != BloomQuality.intValue) {
            WorldLabelLayout.precompile(RENDER_PIPELINE);
            intValue = BloomQuality.intValue;
            ClientLog.debug("FlameHands", "Reference additive sprite material validated for resource generation {}", intValue);
         }
      }
   }
}
