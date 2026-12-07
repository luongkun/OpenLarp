package com.larpclient.update;

import java.util.HashSet;
import java.util.Set;
import java.util.function.IntPredicate;

final class UpdateConsentKeys {
   private static final int[] SELECTION = new int[]{32, 257, 335};
   private final Set<Integer> held = new HashSet<>();

   void begin(IntPredicate intPredicate) {
      this.held.clear();

      for (int i : SELECTION) {
         if (intPredicate.test(i)) {
            this.held.add(i);
         }
      }
   }

   boolean press(int i2) {
      for (int i3 : SELECTION) {
         if (i2 == i3) {
            return this.held.add(i2);
         }
      }

      return true;
   }

   void release(int i4) {
      this.held.remove(i4);
   }

   void reconcile(IntPredicate intPredicate2) {
      this.held.removeIf(arg -> !intPredicate2.test(arg));
   }
}
