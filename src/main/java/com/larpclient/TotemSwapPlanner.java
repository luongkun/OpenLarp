package com.larpclient;

public final class TotemSwapPlanner {
   private static final long LONG_VALUE = 511L;
   private static final long LONG_VALUE2 = 68719476735L;

   public static boolean needsTotem(boolean flag2, boolean flag3, boolean flag4, double d, double d2, boolean flag5, double d3) {
      return !flag2 && (flag4 || flag3 || d + (flag5 ? d2 : 0.0) <= d3);
   }

   public static TotemSwapPlanner.SlotMove planMove(long l, int i, boolean flag6, boolean flag7, boolean flag8, int i2) {
      l &= 68719476735L;
      long l2 = l & 511L;
      long l3 = l & -512L;
      i &= 511;
      if (flag6 && flag7 && l2 != 0L) {
         return new TotemSwapPlanner.SlotMove(Long.numberOfTrailingZeros(l2), 40, true);
      } else if (flag6 && l != 0L) {
         int i3 = Long.numberOfTrailingZeros(l3 != 0L ? l3 : l);
         return flag7 && i != 0
            ? new TotemSwapPlanner.SlotMove(i3, Integer.numberOfTrailingZeros(i), false)
            : new TotemSwapPlanner.SlotMove(i3, 40, true);
      } else {
         return !flag6 && flag8 && Long.bitCount(l2) < Math.clamp((long)i2, 1, 9) && l3 != 0L && i != 0
            ? new TotemSwapPlanner.SlotMove(Long.numberOfTrailingZeros(l3), Integer.numberOfTrailingZeros(i), false)
            : null;
      }
   }

   public static boolean isIdle(boolean flag9, boolean flag10, boolean flag11, boolean flag12, boolean flag13, boolean flag14, boolean flag15) {
      return TotemClickPlanner.isIdle(flag9, flag10, flag11, flag12, flag13, flag14, flag15);
   }

   public static int delayMs(int i4, int i5, double d4) {
      int i6 = Math.max(0, Math.min(i4, i5));
      int i7 = Math.max(0, Math.max(i4, i5));
      return i6 + (int)Math.floor(Math.clamp(d4, 0.0, 0.999999) * (i7 - i6 + 1));
   }

   private TotemSwapPlanner() {
   }

   public static final class ClickThrottle {
      private long longValue = -1L;
      private long longValue2;

      public boolean hasPending() {
         return this.longValue >= 0L;
      }

      public boolean canClick(long l4, int i8) {
         if (this.longValue < 0L) {
            this.longValue = l4 + Math.max(0, i8);
         }

         return l4 >= this.longValue && l4 >= this.longValue2;
      }

      public boolean isReady(long l5) {
         return l5 >= this.longValue2;
      }

      public void recordClick(long l6, boolean flag16) {
         this.longValue2 = l6 + 100L;
         if (flag16) {
            this.longValue = -1L;
         }
      }

      public void clearPending() {
         this.longValue = -1L;
      }

      public void reset() {
         this.longValue = -1L;
         this.longValue2 = 0L;
      }
   }

   public static final class InventorySession {
      public static final long LONG_VALUE = 1000L;
      public static final long LONG_VALUE2 = 4000L;
      public static final int INT_VALUE = 6;
      private TotemSwapPlanner.InventorySession.Phase phase = TotemSwapPlanner.InventorySession.Phase.IDLE;
      private long longValue;
      private long longValue2;
      private int intValue;
      private boolean flag;

      public void tick(long l7, boolean flag17) {
         this.phase = TotemSwapPlanner.InventorySession.Phase.STOPPING;
         this.longValue = this.longValue2 = l7;
         this.intValue = 0;
         this.flag = flag17;
      }

      public TotemSwapPlanner.InventorySession.Phase getPhase() {
         return this.phase;
      }

      public boolean isActive() {
         return this.phase != TotemSwapPlanner.InventorySession.Phase.IDLE;
      }

      public int getSlot() {
         return this.intValue;
      }

      public boolean isClosing() {
         return this.flag;
      }

      public boolean shouldClose(long l8, boolean flag18, int i9) {
         if (this.phase == TotemSwapPlanner.InventorySession.Phase.STOPPING && flag18) {
            this.phase = TotemSwapPlanner.InventorySession.Phase.CLICKING;
            this.longValue2 = l8 + Math.max(0, i9);
            return true;
         } else {
            return false;
         }
      }

      public boolean isTimedOut(long l9, boolean flag19) {
         return this.phase == TotemSwapPlanner.InventorySession.Phase.CLICKING && flag19 && l9 >= this.longValue2 && this.intValue < 6;
      }

      public void recordClick(long l10, int i10) {
         this.intValue++;
         this.longValue2 = l10 + Math.max(0, i10);
      }

      public boolean canClick(long l11, int i11) {
         if (this.intValue > 0 && this.flag) {
            this.phase = TotemSwapPlanner.InventorySession.Phase.CLOSING;
            this.longValue2 = l11 + Math.max(0, i11);
            return true;
         } else {
            this.phase = TotemSwapPlanner.InventorySession.Phase.IDLE;
            return false;
         }
      }

      public boolean shouldOpen(long l12, boolean flag20) {
         return this.phase == TotemSwapPlanner.InventorySession.Phase.CLOSING && flag20 && l12 >= this.longValue2;
      }

      public boolean isOpen(long l13) {
         return this.isActive() && l13 - this.longValue > (this.phase == TotemSwapPlanner.InventorySession.Phase.STOPPING ? 1000L : 4000L);
      }

      public void clearClose() {
         this.phase = TotemSwapPlanner.InventorySession.Phase.IDLE;
         this.intValue = 0;
         this.flag = false;
      }

      public static enum Phase {
         IDLE,
         STOPPING,
         CLICKING,
         CLOSING;
      }
   }

   public static final class OffhandRestore {
      public static final long LONG_VALUE = 2000L;
      private TotemSwapPlanner.OffhandRestore.Phase phase = TotemSwapPlanner.OffhandRestore.Phase.IDLE;
      private int intValue = -1;
      private int intValue2 = -1;
      private long longValue;
      private long z;

      public void begin(long l14, int i12, int i13, int i14) {
         this.intValue = i12;
         this.intValue2 = i13;
         this.phase = i12 == i13 ? TotemSwapPlanner.OffhandRestore.Phase.SWAP : TotemSwapPlanner.OffhandRestore.Phase.SELECT;
         this.longValue = l14;
         this.z = l14 + Math.max(0, i14);
      }

      public TotemSwapPlanner.OffhandRestore.Phase getPhase() {
         return this.phase;
      }

      public boolean isActive() {
         return this.phase != TotemSwapPlanner.OffhandRestore.Phase.IDLE;
      }

      public int getSourceSlot() {
         return this.intValue;
      }

      public int getTargetSlot() {
         return this.intValue2;
      }

      public boolean isReady(long l15) {
         return this.isActive() && l15 >= this.z;
      }

      public void advance(long l16, int i15) {
         this.phase = switch (this.phase) {
            case SELECT -> TotemSwapPlanner.OffhandRestore.Phase.SWAP;
            case SWAP -> this.intValue == this.intValue2 ? TotemSwapPlanner.OffhandRestore.Phase.IDLE : TotemSwapPlanner.OffhandRestore.Phase.RESTORE;
            default -> TotemSwapPlanner.OffhandRestore.Phase.IDLE;
         };
         this.z = l16 + Math.max(0, i15);
      }

      public boolean isActiveFor(int i16) {
         return this.intValue != this.intValue2 && i16 == this.intValue2;
      }

      public boolean isStale(long l17) {
         return this.isActive() && l17 - this.longValue > 2000L;
      }

      public void reset() {
         this.phase = TotemSwapPlanner.OffhandRestore.Phase.IDLE;
         this.intValue = this.intValue2 = -1;
      }

      public static enum Phase {
         IDLE,
         SELECT,
         SWAP,
         RESTORE;
      }
   }

   public record SlotMove(int source, int button, boolean equips) {
      public int menuSlot() {
         return this.source < 9 ? this.source + 36 : this.source;
      }
   }
}
