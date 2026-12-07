package com.larpclient;

import com.larpclient.module.ViewModel;
import java.util.Locale;
import java.util.function.BooleanSupplier;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Hand;

public final class ChatOverlayEditor {
   private static final long LONG_VALUE = 750000000L;
   private final BooleanSupplier booleanSupplier;
   private Hand hand;
   private Hand hand2;
   private ViewModelHandBounds.HandRect handRect;
   private double doubleValue;
   private double doubleValue2;
   private double doubleValue3;
   private double doubleValue4;
   private double doubleValue5;
   private boolean flag;
   private long longValue;

   public ChatOverlayEditor() {
      this(() -> {
         ProfileManager profileManager = LarpClient.getInstance().getProfileManager();
         return profileManager.save(profileManager.getActive());
      });
   }

   public ChatOverlayEditor(BooleanSupplier condition) {
      this.booleanSupplier = condition;
   }

   private static ViewModel getViewModel() {
      ViewModel viewModel = ViewModel.getViewModel();
      return viewModel != null && viewModel.isRuntimeActive() ? viewModel : null;
   }

   public boolean isDragging() {
      return this.hand2 != null;
   }

   public Hand getHand() {
      return this.hand;
   }

   private Hand handAt(double d, double d2) {
      if (this.hand != null && isOverHand(this.hand, d, d2)) {
         return this.hand;
      } else {
         for (Hand hand3 : Hand.values()) {
            if (isOverHand(hand3, d, d2)) {
               return hand3;
            }
         }

         return null;
      }
   }

   private static boolean isOverHand(Hand hand4, double d3, double d4) {
      ViewModelHandBounds.HandRect handRect2 = ViewModelHandBounds.rectOf(hand4);
      return handRect2 != null && handRect2.contains(d3, d4);
   }

   public boolean mouseScrolled(double d5, double d6, int i) {
      ViewModel viewModel2 = getViewModel();
      if (this.isDragging()) {
         return true;
      } else {
         Hand hand5 = viewModel2 == null ? null : this.handAt(d5, d6);
         if (hand5 == null) {
            this.endDrag();
            return false;
         } else if (i == 0) {
            this.handRect = ViewModelHandBounds.rectOf(hand5);
            this.hand = this.hand2 = hand5;
            this.doubleValue = d5;
            this.doubleValue2 = d6;
            this.doubleValue3 = viewModel2.offsetX(hand5);
            this.doubleValue4 = viewModel2.offsetY(hand5);
            ClientLog.debug("ViewModel", "Dragging {} in chat", handLabel(hand5));
            return true;
         } else if (i == 1) {
            this.hand = hand5;
            viewModel2.reset(hand5);
            this.markDirty();
            this.save();
            ClientLog.debug("ViewModel", "Reset {} size and position from chat", handLabel(hand5));
            return true;
         } else {
            return false;
         }
      }
   }

   public boolean mouseClicked(double d7, double d8, int i2) {
      if (this.isDragging() && i2 == 0) {
         ViewModel viewModel3 = getViewModel();
         if (viewModel3 == null) {
            this.clearSelection();
            return true;
         } else if (this.handRect == null) {
            return true;
         } else {
            double d9 = (d7 - this.doubleValue) * this.handRect.unitsPerPixelX() * (this.handRect.left() ? -1 : 1);
            double d10 = -(d8 - this.doubleValue2) * this.handRect.unitsPerPixelY();
            viewModel3.setOffset(this.hand2, this.doubleValue3 + d9, this.doubleValue4 + d10);
            this.markDirty();
            return true;
         }
      } else {
         return false;
      }
   }

   public boolean mouseReleased(int i3) {
      if (this.isDragging() && i3 == 0) {
         this.clearSelection();
         return true;
      } else {
         return false;
      }
   }

   public boolean mouseDragged(double d11, double d12, double d13) {
      ViewModel viewModel4 = getViewModel();
      if (viewModel4 != null && this.hand != null && isOverHand(this.hand, d11, d12)) {
         this.doubleValue5 += d13;
         int i4 = (int)this.doubleValue5;
         if (i4 != 0) {
            this.doubleValue5 -= i4;
            viewModel4.setScale(this.hand, i4);
            this.markDirty();
         }

         return true;
      } else {
         return false;
      }
   }

   public void endDrag() {
      if (this.isDragging()) {
         this.clearSelection();
      }

      this.hand = null;
      this.doubleValue5 = 0.0;
   }

   public void onChatToggled(boolean flag2) {
      if (!flag2 && this.isDragging()) {
         this.clearSelection();
      }
   }

   public void cancel() {
      this.endDrag();
      this.save();
   }

   private void clearSelection() {
      this.hand2 = null;
      this.handRect = null;
      this.save();
   }

   private void markDirty() {
      this.flag = true;
      this.longValue = System.nanoTime();
   }

   private void save() {
      if (this.flag) {
         if (this.booleanSupplier.getAsBoolean()) {
            this.flag = false;
            ClientLog.debug("ViewModel", "Saved chat hand placement to the active profile");
         } else {
            ClientLog.warn("ViewModel", "Hand placement save failed; retrying on the next edit or when chat closes");
         }
      }
   }

   public void render(DrawContext context, int i5, int i6, boolean flag3) {
      ViewModel viewModel5 = getViewModel();
      if (viewModel5 == null) {
         if (this.hand != null || this.isDragging()) {
            this.endDrag();
         }
      } else {
         if (this.flag && !this.isDragging() && System.nanoTime() - this.longValue > 750000000L) {
            this.save();
         }

         Hand hand6 = !flag3 && !this.isDragging() ? this.handAt(i5, i6) : null;
         ViewModelOutline.setHands(this.hand, hand6);

         for (Hand hand7 : Hand.values()) {
            ViewModelHandBounds.HandRect handRect3 = ViewModelHandBounds.rectOf(hand7);
            if (handRect3 != null && (hand7 == this.hand || hand7 == hand6)) {
               String text = handLabel(hand7) + " " + String.format(Locale.ROOT, "%.2fx", viewModel5.scale(hand7));
               int i7 = handRect3.y() > 16 ? handRect3.y() - 13 : handRect3.y() + handRect3.height() + 3;
               HudWidgets.drawTextSized(context, text, Math.max(2, handRect3.x()), i7, 10.0, hand7 == this.hand ? -1 : -1325400065);
               if (hand7 == this.hand && !this.isDragging()) {
                  HudWidgets.drawTextSized(
                     context,
                     "Drag to move, scroll to resize, right-click to reset",
                     Math.max(2, handRect3.x()),
                     handRect3.y() > 16 ? i7 - 11 : i7 + 11,
                     9.0,
                     -1694498817
                  );
               }
            }
         }
      }
   }

   private static String handLabel(Hand hand8) {
      return hand8 == Hand.OFF_HAND ? "Offhand" : "Main hand";
   }
}
