package com.larpclient;

import com.mojang.blaze3d.pipeline.RenderPipeline;
import com.mojang.blaze3d.pipeline.RenderPipeline.Builder;
import com.mojang.blaze3d.platform.DepthTestFunction;
import java.util.Arrays;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextDrawable;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.font.TextDrawable.DrawnGlyphRect;
import net.minecraft.client.font.TextRenderer.GlyphDrawable;
import net.minecraft.client.font.TextRenderer.GlyphDrawer;
import net.minecraft.client.font.TextRenderer.TextLayerType;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.ScreenRect;
import net.minecraft.client.render.state.CameraRenderState;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Quaternionf;
import org.joml.Quaternionfc;
import org.joml.Vector3f;

public final class WorldTextRenderer implements AutoCloseable, GlyphDrawer {
   private static final double DOUBLE_VALUE = 0.55;
   private static final int INT_VALUE = 15728880;
   private static final int INT_VALUE2 = 256;
   private static final Comparator<WorldTextRenderer.State> COMPARATOR = Comparator.<WorldTextRenderer.State>comparingDouble(var0 -> var0.doubleValue)
      .reversed();
   private final WorldTextRenderer.State[] x = new WorldTextRenderer.State[256];
   private final WorldTextRenderer.State[] states = new WorldTextRenderer.State[256];
   private int intValue;
   private static final double DOUBLE_VALUE2 = 0.01890625;
   private final LinkedHashMap<String, WorldTextRenderer.Snapshot2> snapshot2ByString = new LinkedHashMap<>(64, 0.75F, true);
   private final Matrix4f matrix4f = new Matrix4f();
   private final Matrix4f matrix4f2 = new Matrix4f();
   private WorldTextRenderer.Motion motion;
   private int intValue2;
   private int intValue3;
   private float floatValue;
   private boolean flag;
   private final Quaternionf z = new Quaternionf();
   private final Vector3f vector3f = new Vector3f();
   private final TransformingVertexConsumer transformingVertexConsumer = new TransformingVertexConsumer();
   private final FloatingTextParticle[] floatingTextParticles = new FloatingTextParticle[96];
   private final double[] doubles = new double[96];
   private final RenderPipeline[][] renderPipelines = new RenderPipeline[3][2];
   private EffectDrawBuffers effectDrawBuffers;
   private TextRenderer textRenderer;
   private int intValue4 = -1;
   private int intValue5 = -1;
   private int intValue6;
   private boolean flag2;
   private int intValue7;

   public void prepare(FloatingTextSystem floatingTextSystem, CameraRenderState cameraRenderState) {
      this.intValue7 = this.visibleCount(floatingTextSystem, cameraRenderState);
   }

   public void renderLabels(List<WorldTextRenderer.Snapshot> list, CameraRenderState cameraRenderState2) {
      this.reset();
      if (!this.flag2 || this.intValue5 != BloomQuality.intValue) {
         try {
            this.initPipeline();
            this.renderLabelList(list, cameraRenderState2);
         } catch (RuntimeException e) {
            this.fail(e);
         }
      }
   }

   private void renderLabelList(List<WorldTextRenderer.Snapshot> list2, CameraRenderState cameraRenderState3) {
      for (WorldTextRenderer.Snapshot snapshot3 : list2) {
         if (this.intValue == 256) {
            break;
         }

         if (snapshot3 != null
            && snapshot3.text() != null
            && !snapshot3.text().isBlank()
            && Double.isFinite(snapshot3.x())
            && Double.isFinite(snapshot3.y())
            && Double.isFinite(snapshot3.z())
            && Double.isFinite(snapshot3.scale())
            && !(snapshot3.scale() <= 0.0)
            && snapshot3.color() >>> 24 != 0
            && (
               !snapshot3.worldAligned()
                  || Float.isFinite(snapshot3.qx())
                     && Float.isFinite(snapshot3.qy())
                     && Float.isFinite(snapshot3.qz())
                     && Float.isFinite(snapshot3.qw())
                     && !(snapshot3.qx() * snapshot3.qx() + snapshot3.qy() * snapshot3.qy() + snapshot3.qz() * snapshot3.qz() + snapshot3.qw() * snapshot3.qw() < 1.0E-4F)
            )) {
            WorldTextRenderer.Snapshot2 snapshot22 = this.measure(snapshot3.text());
            WorldTextRenderer.State state2 = this.x[this.intValue];
            if (state2 == null) {
               this.x[this.intValue] = state2 = new WorldTextRenderer.State();
            }

            state2.snapshot = snapshot3;
            state2.snapshot2 = snapshot22;
            double d = snapshot3.x() - cameraRenderState3.pos.x;
            double d2 = snapshot3.y() - cameraRenderState3.pos.y;
            double d3 = snapshot3.z() - cameraRenderState3.pos.z;
            state2.doubleValue = d * d + d2 * d2 + d3 * d3;
            this.states[this.intValue++] = state2;
         }
      }

      Arrays.sort(this.states, 0, this.intValue, COMPARATOR);
   }

   private void reset() {
      for (int i = 0; i < this.intValue; i++) {
         this.states[i].snapshot = null;
         this.states[i].snapshot2 = null;
         this.states[i] = null;
      }

      this.intValue = 0;
   }

   public void renderDefault(MatrixStack matrices, CameraRenderState cameraRenderState4, boolean flag4) {
      this.render(matrices, cameraRenderState4, flag4, true, 1.0);
   }

   public void render(MatrixStack matrices2, CameraRenderState cameraRenderState5, boolean flag5, boolean flag6, double d4) {
      if (this.intValue != 0 && !this.flag2 && this.effectDrawBuffers != null) {
         try {
            this.intValue6 = flag5 ? 1 : 0;
            this.vector3f.set(0.0F, 0.0F, -1.0F).rotate(cameraRenderState5.orientation);

            for (int i2 = 0; i2 < this.intValue; i2++) {
               WorldTextRenderer.State state3 = this.states[i2];
               WorldTextRenderer.Snapshot snapshot4 = state3.snapshot;
               WorldTextRenderer.Snapshot2 snapshot23 = state3.snapshot2;
               double d5 = snapshot4.x() - cameraRenderState5.pos.x;
               double d6 = snapshot4.y() - cameraRenderState5.pos.y;
               double d7 = snapshot4.z() - cameraRenderState5.pos.z;
               double d8 = Math.hypot(snapshot23.width + 12, snapshot23.height + 8) * 0.01890625 * snapshot4.scale();
               if (!(d5 * this.vector3f.x + d6 * this.vector3f.y + d7 * this.vector3f.z < -d8)) {
                  this.matrix4f.set(matrices2.peek().getPositionMatrix()).translate((float)d5, (float)d6, (float)d7);
                  this.orient(snapshot4, cameraRenderState5.orientation);
                  float f = (float)(0.01890625 * Math.min(32.0, snapshot4.scale()));
                  this.matrix4f.scale(f, -f, f).translate(0.0F, -snapshot23.centerY, 0.0F);
                  this.motion = snapshot4.motion();
                  this.intValue3 = snapshot23.width;
                  this.floatValue = snapshot23.height / 9.0F;
                  if (flag6) {
                     this.matrix4f.translate(1.0F, 1.0F, -0.03F);
                     this.transformingVertexConsumer.intValue = this.intValue2 = ColorMath.withAlpha(-15724520, (snapshot4.color() >>> 24) / 255.0 * 0.65 * d4);
                     this.flag = true;
                     snapshot23.text.draw(this);
                     this.matrix4f.translate(-1.0F, -1.0F, 0.03F);
                  }

                  this.transformingVertexConsumer.intValue = this.intValue2 = ColorMath.withAlpha(snapshot4.color(), (snapshot4.color() >>> 24) / 255.0 * d4);
                  this.flag = false;
                  snapshot23.text.draw(this);
               }
            }

            this.effectDrawBuffers.flushWith(this::layerState);
         } catch (RuntimeException e2) {
            this.fail(e2);
         } finally {
            this.transformingVertexConsumer.vertexConsumer = null;
            this.motion = null;
         }
      }
   }

   private boolean isVisible(TextDrawable textDrawable) {
      WorldTextRenderer.Motion motion2 = this.motion;
      float f2 = (textDrawable.getEffectiveMinX() + textDrawable.getEffectiveMaxX()) * 0.5F;
      float f3 = (textDrawable.getEffectiveMinY() + textDrawable.getEffectiveMaxY()) * 0.5F;
      double d9 = this.intValue3 <= 0 ? 0.0 : Math.clamp((f2 + this.intValue3 * 0.5) / this.intValue3, 0.0, 1.0);
      double d10 = 1.0;
      double d11 = 0.0;
      double d12 = 0.0;
      double d13 = 0.0;
      double d14 = 0.0;
      double d15 = 1.0;
      double d16 = this.floatValue;
      if (motion2.kind() != 0) {
         d10 = Math.clamp((motion2.reveal() - d9 * 0.55) / 0.44999999999999996, 0.0, 1.0);
         d11 = Math.clamp((motion2.exit() - d9 * 0.4) / 0.6, 0.0, 1.0);
         double d17 = 1.0 - Math.pow(1.0 - d10, 3.0);
         if (motion2.kind() == 1) {
            double d18 = 1.0 + 2.2 * Math.pow(d10 - 1.0, 3.0) + 1.2 * Math.pow(d10 - 1.0, 2.0);
            d13 = d16 * (7.0 * (1.0 - d17) + 0.7 * Math.sin(motion2.time() * 2.4 - d9 * 6.0) * d17 - 10.0 * d11 * d11);
            d12 = d16 * (d9 - 0.5) * 8.0 * d11 * d11;
            d14 = (d9 - 0.5) * 0.6 * d11;
            d15 = (0.4 + 0.6 * d18) * (1.0 - 0.3 * d11);
         } else {
            d12 = d16 * -6.0 * (1.0 - d17);
            d13 = d16 * (1.4 * Math.sin(motion2.time() * 3.0 - d9 * 7.0) * d17 + 7.0 * d11 * d11);
         }
      }

      double d20 = FloatingTextAnimator.smoothstep(d10) * (1.0 - FloatingTextAnimator.smoothstep(d11));
      if (d20 < 0.00392156862745098) {
         return false;
      } else {
         int i3 = this.intValue2;
         if (!this.flag && motion2.accent() >>> 24 != 0) {
            double d19 = 0.5 - 0.5 * Math.cos(d9 * 2.4 - motion2.time() * 1.2);
            i3 = ColorMath.lerpColor(i3, motion2.accent() & 16777215 | i3 & 0xFF000000, d19 * 0.85);
         }

         this.transformingVertexConsumer.intValue = ColorMath.fade(i3, d20);
         this.matrix4f2
            .set(this.matrix4f)
            .translate(f2 + (float)d12, f3 + (float)d13, 0.0F)
            .rotateZ((float)d14)
            .scale((float)d15)
            .translate(-f2, -f3, 0.0F);
         return true;
      }
   }

   private void orient(WorldTextRenderer.Snapshot snapshot5, Quaternionfc quaternionfc) {
      this.matrix4f.rotate((Quaternionfc)(snapshot5.worldAligned() ? this.z.set(snapshot5.qx(), snapshot5.qy(), snapshot5.qz(), snapshot5.qw()).normalize() : quaternionfc));
   }

   private void fail(RuntimeException e3) {
      this.flag2 = true;
      this.reset();
      this.snapshot2ByString.clear();
      if (this.effectDrawBuffers != null) {
         this.effectDrawBuffers.close();
         this.effectDrawBuffers = null;
      }

      ClientLog.error("WorldText", "World label stage failed; isolated until resource reload or re-enable", e3);
   }

   private void initPipeline() {
      TextRenderer textRenderer2 = MinecraftClient.getInstance().textRenderer;
      if (this.textRenderer != textRenderer2 || this.intValue4 != TextDrawing.getRevision()) {
         this.snapshot2ByString.clear();
         this.textRenderer = textRenderer2;
         this.intValue4 = TextDrawing.getRevision();
      }

      if (this.intValue5 != BloomQuality.intValue) {
         this.snapshot2ByString.clear();
         this.flag2 = false;
         this.intValue5 = BloomQuality.intValue;

         for (int i4 = 0; i4 < 3; i4++) {
            for (int i5 = 0; i5 < 2; i5++) {
               Builder builder = WorldLabelLayout.copyBuilder(i5 == 1 ? RenderPipelines.RENDERTYPE_TEXT_INTENSITY : RenderPipelines.RENDERTYPE_TEXT)
                  .withLocation(Identifier.of("larp-client", "world_text_" + i4 + "_" + i5))
                  .withVertexShader(RenderPipelines.RENDERTYPE_TEXT.getVertexShader())
                  .withFragmentShader(Identifier.of("larp-client", "world_text"))
                  .withCull(false)
                  .withDepthBias(0.0F, 0.0F)
                  .withDepthTestFunction(
                     i4 == 1 ? DepthTestFunction.NO_DEPTH_TEST : (i4 == 2 ? DepthTestFunction.GREATER_DEPTH_TEST : DepthTestFunction.LEQUAL_DEPTH_TEST)
                  )
                  .withDepthWrite(false);
               if (i5 == 1) {
                  builder.withShaderDefine("IS_GRAYSCALE");
               }

               this.renderPipelines[i4][i5] = builder.build();
               WorldLabelLayout.precompile(this.renderPipelines[i4][i5]);
            }
         }

         ClientLog.info("WorldText", "World glyph pipelines ready: normal, through walls, soft occlusion");
      }

      if (this.effectDrawBuffers == null) {
         this.effectDrawBuffers = new EffectDrawBuffers();
      }
   }

   private WorldTextRenderer.Snapshot2 measure(String text2) {
      WorldTextRenderer.Snapshot2 snapshot24 = this.snapshot2ByString.get(text2);
      if (snapshot24 != null) {
         return snapshot24;
      } else {
         Text text3 = TextDrawing.styled(text2);
         int i6 = this.textRenderer.getWidth(text3);
         GlyphDrawable glyphDrawable = this.textRenderer.prepare(text3.asOrderedText(), -i6 / 2.0F, 0.0F, -1, false, false, 0);
         ScreenRect screenRect = glyphDrawable.getScreenRect();
         WorldTextRenderer.Snapshot2 snapshot25 = new WorldTextRenderer.Snapshot2(
            glyphDrawable, i6, screenRect == null ? 32 : screenRect.height(), screenRect == null ? 16.0F : screenRect.getTop() + screenRect.height() / 2.0F
         );
         if (this.snapshot2ByString.size() >= 256) {
            this.snapshot2ByString.remove(this.snapshot2ByString.keySet().iterator().next());
         }

         this.snapshot2ByString.put(text2, snapshot25);
         return snapshot25;
      }
   }

   public boolean isReady() {
      return !this.flag2;
   }

   public int width(String text4) {
      if (text4.isEmpty()) {
         return 0;
      } else {
         this.initPipeline();
         return this.measure(text4).width;
      }
   }

   public void renderParticles(MatrixStack matrices3, CameraRenderState cameraRenderState6, FloatingTextSystem floatingTextSystem2, FloatingTextSettings floatingTextSettings, boolean flag7) {
      if ((!this.flag2 || this.intValue5 != BloomQuality.intValue) && (!flag7 || floatingTextSettings.flag3 && !(floatingTextSettings.doubleValue18 <= 0.0))) {
         long l = DebugProfiler.startTimer();

         try {
            this.initPipeline();
            int i7 = this.intValue7;
            if (floatingTextSettings.weight == FloatingTextSettings.Weight.SOFT_OCCLUSION) {
               this.intValue6 = 2;
               this.renderParticle(matrices3, cameraRenderState6, floatingTextSystem2, floatingTextSettings, flag7, i7, 0.18);
            }

            this.intValue6 = floatingTextSettings.weight == FloatingTextSettings.Weight.THROUGH_WALLS ? 1 : 0;
            this.renderParticle(matrices3, cameraRenderState6, floatingTextSystem2, floatingTextSettings, flag7, i7, 1.0);
         } catch (RuntimeException e4) {
            this.flag2 = true;
            if (this.effectDrawBuffers != null) {
               this.effectDrawBuffers.close();
               this.effectDrawBuffers = null;
            }

            this.snapshot2ByString.clear();
            ClientLog.error("WorldText", "World text render failed; isolated until resource reload or re-enable", e4);
         } finally {
            this.transformingVertexConsumer.vertexConsumer = null;
            DebugProfiler.addSample("WorldText", l);
         }
      }
   }

   private int visibleCount(FloatingTextSystem floatingTextSystem3, CameraRenderState cameraRenderState7) {
      int i8 = 0;
      double d21 = Math.sin(floatingTextSystem3.doubleValue7);
      double d22 = Math.cos(floatingTextSystem3.doubleValue7);
      Vec3d vec = cameraRenderState7.pos;

      for (FloatingTextParticle floatingTextParticle : floatingTextSystem3.getFloatingTextParticles()) {
         if (floatingTextParticle.flag && !(floatingTextParticle.doubleValue13 < 0.00392156862745098)) {
            double d23 = floatingTextParticle.doubleValue + floatingTextParticle.doubleValue17;
            double d24 = floatingTextParticle.doubleValue3 + floatingTextParticle.doubleValue19;
            double d25 = floatingTextSystem3.doubleValue4 + d23 * d22 + d24 * d21 - vec.x;
            double d26 = floatingTextSystem3.doubleValue5 + floatingTextParticle.doubleValue2 + floatingTextParticle.doubleValue18 - vec.y;
            double d27 = floatingTextSystem3.doubleValue6 + d24 * d22 - d23 * d21 - vec.z;
            double d28 = d25 * d25 + d26 * d26 + d27 * d27;

            int i9;
            for (i9 = i8++; i9 > 0 && this.doubles[i9 - 1] < d28; i9--) {
               this.doubles[i9] = this.doubles[i9 - 1];
               this.floatingTextParticles[i9] = this.floatingTextParticles[i9 - 1];
            }

            this.doubles[i9] = d28;
            this.floatingTextParticles[i9] = floatingTextParticle;
         }
      }

      return i8;
   }

   private void renderParticle(
      MatrixStack matrices4, CameraRenderState cameraRenderState8, FloatingTextSystem floatingTextSystem4, FloatingTextSettings floatingTextSettings2, boolean flag8, int i10, double d29
   ) {
      double d30 = Math.sin(floatingTextSystem4.doubleValue7);
      double d31 = Math.cos(floatingTextSystem4.doubleValue7);
      Vec3d vec2 = cameraRenderState8.pos;
      this.vector3f.set(0.0F, 0.0F, -1.0F).rotate(cameraRenderState8.orientation);

      for (int i11 = 0; i11 < i10; i11++) {
         FloatingTextParticle floatingTextParticle2 = this.floatingTextParticles[i11];
         double d32 = Math.sqrt(this.doubles[i11]);
         if (!(d32 >= floatingTextSettings2.doubleValue16)) {
            double d33 = floatingTextParticle2.doubleValue13 * floatingTextSettings2.doubleValue17 * d29;
            if (floatingTextSettings2.flag) {
               double d34 = Math.min(floatingTextSettings2.doubleValue15, floatingTextSettings2.doubleValue16 - 0.1);
               d33 *= 1.0 - FloatingTextAnimator.smoothstep((d32 - d34) / (floatingTextSettings2.doubleValue16 - d34));
            }

            d33 *= FloatingTextAnimator.smoothstep(d32 / 0.8);
            if (flag8) {
               d33 *= floatingTextSettings2.doubleValue18;
            }
            int i12 = switch (floatingTextSettings2.colorMode) {
               case STATIC -> floatingTextSettings2.x;
               case GRADIENT -> ColorMath.lerpColor(floatingTextSettings2.x, floatingTextSettings2.intValue2, (Math.sin(floatingTextParticle2.doubleValue5) + 1.0) * 0.5);
               case RAINBOW -> ColorMath.HSBtoRGB((float)((floatingTextSystem4.getY() * 0.035 + floatingTextParticle2.doubleValue5 / (Math.PI * 2)) % 1.0), 0.45F, 1.0F);
            };
            i12 = ColorMath.fade(i12, d33);
            if (i12 >>> 24 >= 1) {
               WorldTextRenderer.Snapshot2 snapshot26 = this.measure(floatingTextParticle2.text);
               double d35 = floatingTextParticle2.doubleValue + floatingTextParticle2.doubleValue17;
               double d36 = floatingTextParticle2.doubleValue3 + floatingTextParticle2.doubleValue19;
               double d37 = floatingTextSystem4.doubleValue4 + d35 * d31 + d36 * d30 - vec2.x;
               double d38 = floatingTextSystem4.doubleValue5 + floatingTextParticle2.doubleValue2 + floatingTextParticle2.doubleValue18 - vec2.y;
               double d39 = floatingTextSystem4.doubleValue6 + d36 * d31 - d35 * d30 - vec2.z;
               double d40 = Math.hypot(snapshot26.width + 12, snapshot26.height + 8)
                  * 0.01890625
                  * floatingTextSettings2.doubleValue6
                  * (1.0 + floatingTextParticle2.doubleValue4 * floatingTextSettings2.doubleValue7)
                  * floatingTextParticle2.doubleValue14
                  * 0.5;
               if (!(d37 * this.vector3f.x + d38 * this.vector3f.y + d39 * this.vector3f.z < -d40)) {
                  this.matrix4f.set(matrices4.peek().getPositionMatrix()).translate((float)d37, (float)d38, (float)d39);
                  switch (floatingTextSettings2.orientation) {
                     case BILLBOARD:
                        this.matrix4f.rotate(cameraRenderState8.orientation);
                        break;
                     case Y_AXIS_BILLBOARD:
                        this.matrix4f.rotateY((float)Math.atan2(-d37, -d39));
                        break;
                     case FIXED:
                        this.matrix4f.rotateY((float)floatingTextParticle2.doubleValue7).rotateX((float)floatingTextParticle2.doubleValue8);
                  }

                  double d41 = floatingTextSettings2.mood == FloatingTextSettings.Mood.STATIC ? 0.0 : floatingTextParticle2.x;
                  this.matrix4f.rotateZ((float)(floatingTextParticle2.doubleValue9 + d41));
                  float f4 = (float)(0.01890625 * floatingTextSettings2.doubleValue6 * (1.0 + floatingTextParticle2.doubleValue4 * floatingTextSettings2.doubleValue7) * floatingTextParticle2.doubleValue14);
                  this.matrix4f.scale(f4, -f4, f4).translate(0.0F, -snapshot26.centerY, 0.0F);
                  if (floatingTextSettings2.flag2 && !flag8) {
                     this.matrix4f.translate(2.0F, 2.0F, -0.03F);
                     this.transformingVertexConsumer.intValue = ColorMath.withAlpha(-15724520, (i12 >>> 24) / 255.0 * 0.5);
                     snapshot26.text.draw(this);
                     this.matrix4f.translate(-2.0F, -2.0F, 0.03F);
                  }

                  this.transformingVertexConsumer.intValue = i12;
                  snapshot26.text.draw(this);
               }
            }
         }
      }

      this.effectDrawBuffers.flushWith(this::layerState);
   }

   private ImmediateMaterialState layerState(ImmediateMaterialState immediateMaterialState) {
      int i13 = immediateMaterialState.pipeline() == RenderPipelines.RENDERTYPE_TEXT_INTENSITY ? 1 : 0;
      return new ImmediateMaterialState(
         this.renderPipelines[this.intValue6][i13], immediateMaterialState.outputTarget(), immediateMaterialState.dynamicTransforms(), immediateMaterialState.scissorState(), immediateMaterialState.textures()
      );
   }

   @Override
   public void drawGlyph(DrawnGlyphRect drawnGlyphRect) {
      this.draw(drawnGlyphRect);
   }

   @Override
   public void drawRectangle(TextDrawable textDrawable2) {
      this.draw(textDrawable2);
   }

   private void draw(TextDrawable textDrawable3) {
      this.transformingVertexConsumer.vertexConsumer = this.effectDrawBuffers.consumerFor(textDrawable3.getRenderLayer(TextLayerType.NORMAL));
      if (this.motion == null) {
         textDrawable3.render(this.matrix4f, this.transformingVertexConsumer, 15728880, false);
      } else if (this.isVisible(textDrawable3)) {
         textDrawable3.render(this.matrix4f2, this.transformingVertexConsumer, 15728880, false);
      }
   }

   public void close2() {
      if (this.effectDrawBuffers != null) {
         this.effectDrawBuffers.close2();
      }
   }

   @Override
   public void close() {
      this.snapshot2ByString.clear();
      this.reset();
      Arrays.fill(this.floatingTextParticles, null);
      if (this.effectDrawBuffers != null) {
         this.effectDrawBuffers.close();
         this.effectDrawBuffers = null;
      }

      this.flag2 = false;
      this.intValue5 = -1;
   }

   public record Motion(int kind, double reveal, double exit, double time, int accent) {
      public static final int FADE = 0;
      public static final int POP = 1;
      public static final int WAVE = 2;
   }

   public record Snapshot(
      String text,
      double x,
      double y,
      double z,
      double scale,
      int color,
      float qx,
      float qy,
      float qz,
      float qw,
      boolean worldAligned,
      WorldTextRenderer.Motion motion
   ) {
      public Snapshot(String text5, double d42, double d43, double d44, double d45, int i14) {
         this(text5, d42, d43, d44, d45, i14, 0.0F, 0.0F, 0.0F, 1.0F, false);
      }

      public Snapshot(
         String text6, double d46, double d47, double d48, double d49, int i15, float f5, float f6, float f7, float f8, boolean flag9
      ) {
         this(text6, d46, d47, d48, d49, i15, f5, f6, f7, f8, flag9, null);
      }
   }

   private record Snapshot2(GlyphDrawable text, int width, int height, float centerY) {
   }

   private static final class State {
      WorldTextRenderer.Snapshot snapshot;
      WorldTextRenderer.Snapshot2 snapshot2;
      double doubleValue;
   }
}
