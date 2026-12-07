package com.larpclient;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

public final class DelayedTaskScheduler {
   private static final List<DelayedTaskScheduler.ScheduledTask> SCHEDULED_TASKS = new ArrayList<>();

   private DelayedTaskScheduler() {
   }

   public static long randomDelay() {
      return 250L + ThreadLocalRandom.current().nextLong(500L);
   }

   public static void schedule(long l, Runnable task) {
      SCHEDULED_TASKS.add(new DelayedTaskScheduler.ScheduledTask(System.currentTimeMillis() + Math.max(0L, l), task));
   }

   public static void clear() {
      SCHEDULED_TASKS.clear();
   }

   public static void runDue() {
      if (!SCHEDULED_TASKS.isEmpty()) {
         long l2 = System.currentTimeMillis();
         ArrayList list = new ArrayList();
         SCHEDULED_TASKS.removeIf(arg -> {
            if (arg.at <= l2) {
               list.add(arg);
               return true;
            } else {
               return false;
            }
         });

         for (DelayedTaskScheduler.ScheduledTask scheduledTask : (Iterable<DelayedTaskScheduler.ScheduledTask>) (Iterable<?>) list) {
            scheduledTask.action.run();
         }
      }
   }

   private record ScheduledTask(long at, Runnable action) {
   }
}
