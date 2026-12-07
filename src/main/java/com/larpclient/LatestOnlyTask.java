package com.larpclient;

import java.util.concurrent.CompletableFuture;
import java.util.concurrent.Executor;
import java.util.function.BiConsumer;
import java.util.function.BooleanSupplier;

final class LatestOnlyTask<T> {
   private final Executor executor;
   private final BooleanSupplier booleanSupplier;
   private CompletableFuture<T> completableFuture;

   LatestOnlyTask(Executor executor2, BooleanSupplier condition) {
      this.executor = executor2;
      this.booleanSupplier = condition;
   }

   boolean submit(CompletableFuture<T> future, BiConsumer<T, Throwable> biConsumer) {
      if (this.completableFuture != null) {
         future.cancel(true);
         return false;
      } else {
         this.completableFuture = future;
         future.whenComplete((arg, arg2) -> this.executor.execute(() -> {
            if (this.completableFuture == future) {
               this.completableFuture = null;
               if (this.booleanSupplier.getAsBoolean()) {
                  biConsumer.accept((T)arg, arg2);
               }
            }
         }));
         return true;
      }
   }

   void cancel() {
      CompletableFuture future2 = this.completableFuture;
      this.completableFuture = null;
      if (future2 != null) {
         future2.cancel(true);
      }
   }
}
