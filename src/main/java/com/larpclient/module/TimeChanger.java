package com.larpclient.module;

import com.larpclient.ClientLog;

public class TimeChanger extends Module {
   private final NumberSetting time = this.addSetting(new NumberSetting("Time", "Local clock: 6000 is noon, 18000 is midnight", 6000.0, 0.0, 24000.0, 500.0));
   private static TimeChanger timeChanger;

   public TimeChanger() {
      super("TimeChanger", "Set the time shown in your world", Category.RENDER, -1);
      timeChanger = this;
   }

   public static TimeChanger getTimeChanger() {
      return timeChanger;
   }

   public long timeOfDay() {
      return (long)this.time.getValue().doubleValue();
   }

   public static long withDayTime(long l, long l2) {
      return Math.floorDiv(l, 24000L) * 24000L + Math.floorMod(l2, 24000L);
   }

   @Override
   public void onEnable() {
      ClientLog.info("TimeChanger", "Local overworld clock override enabled; time={}; server clock retained", this.timeOfDay());
   }

   @Override
   public void onDisable() {
      ClientLog.debug("TimeChanger", "Local clock override released; native time resumes");
   }
}
