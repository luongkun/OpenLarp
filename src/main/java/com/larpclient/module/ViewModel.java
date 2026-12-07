package com.larpclient.module;

import com.larpclient.ClientLog;
import java.util.List;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;

public final class ViewModel extends Module {
   public static final double DOUBLE_VALUE = 0.1;
   public static final double DOUBLE_VALUE2 = 2.0;
   private final ViewModel.Snapshot snapshot = this.handSettings("Main", "main hand");
   private final ViewModel.Snapshot snapshot2 = this.handSettings("Off", "offhand");
   private static ViewModel viewModel;

   public ViewModel() {
      super("ViewModel", "Resize, move and rotate each hand's item. Drag hands in chat to place them", Category.VISUALS, -1);
      viewModel = this;
   }

   public static ViewModel getViewModel() {
      return viewModel;
   }

   public List<Setting<?>> settings2() {
      return this.snapshot.settings();
   }

   public List<Setting<?>> settings() {
      return this.snapshot2.settings();
   }

   private ViewModel.Snapshot handSettingsFor(Hand hand2) {
      return hand2 == Hand.OFF_HAND ? this.snapshot2 : this.snapshot;
   }

   public void applyOffset(MatrixStack matrices, Hand hand3, boolean flag) {
      if (this.isEnabled()) {
         ViewModel.Snapshot snapshot3 = this.handSettingsFor(hand3);
         matrices.translate((flag ? -1 : 1) * snapshot3.x().getValue(), snapshot3.y().getValue(), snapshot3.z().getValue());
      }
   }

   public void applyRotation(MatrixStack matrices2, Hand hand4, boolean flag2) {
      if (this.isEnabled()) {
         ViewModel.Snapshot snapshot4 = this.handSettingsFor(hand4);
         float f = flag2 ? -1.0F : 1.0F;
         matrices2.multiply(RotationAxis.POSITIVE_X.rotationDegrees(snapshot4.pitch().getValue().floatValue()));
         matrices2.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(f * snapshot4.yaw().getValue().floatValue()));
         matrices2.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(f * snapshot4.roll().getValue().floatValue()));
         float f2 = snapshot4.scale().getValue().floatValue();
         matrices2.scale(f2, f2, f2);
      }
   }

   public void applyTransform(MatrixStack matrices3, Hand hand5, boolean flag3) {
      if (this.isEnabled()) {
         float f3 = (flag3 ? 6 : -6) / 16.0F;
         float f4 = 0.75F;
         matrices3.translate(f3, f4, 0.0F);
         this.applyRotation(matrices3, hand5, flag3);
         matrices3.translate(-f3, -f4, 0.0F);
      }
   }

   public double scale(Hand hand6) {
      return this.handSettingsFor(hand6).scale().getValue();
   }

   public double offsetX(Hand hand7) {
      return this.handSettingsFor(hand7).x().getValue();
   }

   public double offsetY(Hand hand8) {
      return this.handSettingsFor(hand8).y().getValue();
   }

   public void setOffset(Hand hand9, double d, double d2) {
      ViewModel.Snapshot snapshot5 = this.handSettingsFor(hand9);
      snapshot5.x().setClampedValue(d);
      snapshot5.y().setClampedValue(d2);
   }

   public void setScale(Hand hand10, double d3) {
      ViewModel.Snapshot snapshot6 = this.handSettingsFor(hand10);
      snapshot6.scale().setClampedValue(snapshot6.scale().getValue() + d3 * 0.05);
   }

   public void reset(Hand hand11) {
      ViewModel.Snapshot snapshot7 = this.handSettingsFor(hand11);

      for (NumberSetting numberSetting : List.of(snapshot7.scale(), snapshot7.x(), snapshot7.y(), snapshot7.z())) {
         numberSetting.reset();
      }
   }

   @Override
   public void onEnable() {
      ClientLog.info("ViewModel", "Active: main {}x, offhand {}x", this.snapshot.scale().getValue(), this.snapshot2.scale().getValue());
   }

   @Override
   public void onDisable() {
      ClientLog.info("ViewModel", "Hands returned to vanilla placement");
   }

   private ViewModel.Snapshot handSettings(String text, String text2) {
      return new ViewModel.Snapshot(
         this.number(text + " Scale", "Size", "Size of the " + text2 + " item or arm", 1.0, 0.1, 2.0, 0.05),
         this.number(text + " X", "Sideways", "Positive moves the " + text2 + " outward", 0.0, -2.5, 2.5, 0.01),
         this.number(text + " Y", "Height", "Vertical offset of the " + text2, 0.0, -2.0, 2.0, 0.01),
         this.number(text + " Z", "Depth", "Negative moves the " + text2 + " away from you", 0.0, -2.0, 1.0, 0.01),
         this.number(text + " Pitch", "Pitch", "Tilt of the " + text2 + " item", 0.0, -180.0, 180.0, 1.0),
         this.number(text + " Yaw", "Yaw", "Turn of the " + text2 + " item", 0.0, -180.0, 180.0, 1.0),
         this.number(text + " Roll", "Roll", "Roll of the " + text2 + " item", 0.0, -180.0, 180.0, 1.0)
      );
   }

   private NumberSetting number(String text3, String text4, String text5, double d4, double d5, double d6, double d7) {
      NumberSetting numberSetting2 = this.addSetting(new NumberSetting(text3, text5, d4, d5, d6, d7));
      numberSetting2.displayName(text4);
      return numberSetting2;
   }

   private record Snapshot(NumberSetting scale, NumberSetting x, NumberSetting y, NumberSetting z, NumberSetting pitch, NumberSetting yaw, NumberSetting roll) {
      List<Setting<?>> settings() {
         return List.of(this.scale, this.x, this.y, this.z, this.pitch, this.yaw, this.roll);
      }
   }
}
