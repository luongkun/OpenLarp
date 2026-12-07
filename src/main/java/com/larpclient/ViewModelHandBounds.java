package com.larpclient;

import com.larpclient.module.ViewModel;
import com.mojang.blaze3d.systems.RenderSystem;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.screen.ChatScreen;
import net.minecraft.client.model.ModelPart;
import net.minecraft.client.render.item.ItemRenderState;
import net.minecraft.client.util.Window;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import org.joml.Matrix4f;
import org.joml.Vector3f;
import org.joml.Vector3fc;

public final class ViewModelHandBounds {
   private static final long LONG_VALUE = 250000000L;
   private static final ViewModelHandBounds.HandState[] x = new ViewModelHandBounds.HandState[]{
      new ViewModelHandBounds.HandState(), new ViewModelHandBounds.HandState()
   };
   private static float floatValue;
   private static float floatValue2;
   private static int intValue;
   private static int intValue2;
   private static long longValue;

   public static boolean isActive() {
      MinecraftClient client2 = MinecraftClient.getInstance();
      ViewModel viewModel = ViewModel.getViewModel();
      return viewModel != null && viewModel.isRuntimeActive() && client2.player != null && client2.currentScreen != null && client2.currentScreen.getClass() == ChatScreen.class;
   }

   public static void updateProjection() {
      if (isActive()) {
         MinecraftClient client3 = MinecraftClient.getInstance();
         Window window = client3.getWindow();
         float f = RenderCamera.getTickDelta();
         if (!(f <= 0.0F) && window.getFramebufferHeight() > 0) {
            float f2 = (float)Math.tan(Math.toRadians(f) / 2.0);
            floatValue2 = 1.0F / f2;
            floatValue = floatValue2 * window.getFramebufferHeight() / window.getFramebufferWidth();
            intValue = window.getScaledWidth();
            intValue2 = window.getScaledHeight();
            longValue++;
         }
      }
   }

   public static void trackItem(Hand hand2, boolean flag2, MatrixStack matrices, ItemRenderState itemRenderState) {
      if (isActive() && floatValue2 != 0.0F) {
         Matrix4f matrix = new Matrix4f(RenderSystem.getModelViewStack()).mul(matrices.peek().getPositionMatrix());
         ViewModelHandBounds.HandState handState = stateOf(hand2, flag2);
         Vector3f vec = new Vector3f();
         itemRenderState.load(arg -> handState.expand(matrix.transformPosition(arg, vec)));
      }
   }

   public static void trackArm(Hand hand3, boolean flag3, MatrixStack matrices2, ModelPart modelPart) {
      if (isActive() && floatValue2 != 0.0F) {
         Matrix4f matrix2 = new Matrix4f(RenderSystem.getModelViewStack());
         ViewModelHandBounds.HandState handState2 = stateOf(hand3, flag3);
         MatrixStack matrices3 = new MatrixStack();
         matrices3.multiplyPositionMatrix(matrices2.peek().getPositionMatrix());
         Vector3f vec2 = new Vector3f();
         modelPart.collectVertices(matrices3, arg2 -> handState2.expand(matrix2.transformPosition(arg2, vec2)));
      }
   }

   public static void trackVertices(Hand hand4, boolean flag4, MatrixStack matrices4, float[] fs, int i) {
      if (isActive() && floatValue2 != 0.0F) {
         Matrix4f matrix3 = new Matrix4f(RenderSystem.getModelViewStack()).mul(matrices4.peek().getPositionMatrix());
         ViewModelHandBounds.HandState handState3 = stateOf(hand4, flag4);
         Vector3f vec3 = new Vector3f();

         for (int i2 = 0; i2 < fs.length; i2 += 8) {
            handState3.expand(matrix3.transformPosition(i * fs[i2], fs[i2 + 1], fs[i2 + 2], vec3));
         }
      }
   }

   public static ViewModelHandBounds.HandRect rectOf(Hand hand5) {
      ViewModelHandBounds.HandState handState4 = x[hand5.ordinal()];
      if (handState4.intValue != 0 && System.nanoTime() - handState4.longValue2 <= 250000000L) {
         double d = handState4.doubleValue5 / handState4.intValue;
         int i3 = (int)Math.floor(handState4.doubleValue);
         int i4 = (int)Math.floor(handState4.doubleValue2);
         return new ViewModelHandBounds.HandRect(
            hand5,
            handState4.flag,
            i3,
            i4,
            Math.max(1, (int)Math.ceil(handState4.doubleValue3) - i3),
            Math.max(1, (int)Math.ceil(handState4.doubleValue4) - i4),
            2.0 * d / (floatValue * intValue),
            2.0 * d / (floatValue2 * intValue2)
         );
      } else {
         return null;
      }
   }

   private static ViewModelHandBounds.HandState stateOf(Hand hand6, boolean flag5) {
      ViewModelHandBounds.HandState handState5 = x[hand6.ordinal()];
      if (handState5.longValue != longValue) {
         handState5.tick(longValue, flag5);
      }

      handState5.longValue2 = System.nanoTime();
      return handState5;
   }

   private ViewModelHandBounds() {
   }

   public record HandRect(Hand hand, boolean left, int x, int y, int width, int height, double unitsPerPixelX, double unitsPerPixelY) {
      public boolean contains(double d2, double d3) {
         return d2 >= this.x && d3 >= this.y && d2 < this.x + this.width && d3 < this.y + this.height;
      }
   }

   private static final class HandState {
      long longValue = -1L;
      long longValue2;
      boolean flag;
      int intValue;
      double doubleValue;
      double doubleValue2;
      double doubleValue3;
      double doubleValue4;
      double doubleValue5;

      void tick(long l, boolean flag6) {
         this.longValue = l;
         this.flag = flag6;
         this.intValue = 0;
         this.doubleValue5 = 0.0;
         this.doubleValue = this.doubleValue2 = Double.MAX_VALUE;
         this.doubleValue3 = this.doubleValue4 = -Double.MAX_VALUE;
      }

      void expand(Vector3fc vector3fc) {
         if (!(vector3fc.z() > -0.01F)) {
            float f3 = -vector3fc.z();
            double d4 = (ViewModelHandBounds.floatValue * vector3fc.x() / f3 + 1.0F) / 2.0F * ViewModelHandBounds.intValue;
            double d5 = (1.0F - ViewModelHandBounds.floatValue2 * vector3fc.y() / f3) / 2.0F * ViewModelHandBounds.intValue2;
            this.doubleValue = Math.min(this.doubleValue, d4);
            this.doubleValue3 = Math.max(this.doubleValue3, d4);
            this.doubleValue2 = Math.min(this.doubleValue2, d5);
            this.doubleValue4 = Math.max(this.doubleValue4, d5);
            this.doubleValue5 += f3;
            this.intValue++;
         }
      }
   }
}
