package com.larpclient;

public final class GuiScaleScope implements AutoCloseable {
   private static final ThreadLocal<Double> THREAD_LOCAL = ThreadLocal.withInitial(() -> 1.0);
   private final double doubleValue = THREAD_LOCAL.get();
   private boolean flag;

   private GuiScaleScope(double d) {
      THREAD_LOCAL.set(this.doubleValue * Math.clamp(d, 0.0, 1.0));
   }

   public static GuiScaleScope push(double d2) {
      return new GuiScaleScope(d2);
   }

   public static int apply(int i) {
      return ColorMath.fade(i, THREAD_LOCAL.get());
   }

   @Override
   public void close() {
      if (!this.flag) {
         THREAD_LOCAL.set(this.doubleValue);
         this.flag = true;
      }
   }
}
