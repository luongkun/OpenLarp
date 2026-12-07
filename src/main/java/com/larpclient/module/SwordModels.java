package com.larpclient.module;

import com.larpclient.ClientLog;
import com.larpclient.KnifeAssets;
import com.larpclient.KnifeInspectState;
import com.larpclient.KnifeModelAnimator;
import com.larpclient.KnifeType;
import com.larpclient.RenderClock;
import com.larpclient.WatchInspectAnimation;
import java.util.List;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;
import net.minecraft.registry.tag.ItemTags;
import net.minecraft.util.Hand;

public final class SwordModels extends Module {
   public final ModeSetting model = this.addSetting(
      new ModeSetting("Model", "First-person sword replacement", "Bayonet", "Bayonet", "Stiletto", "Butterfly", "Luxury Watch", "Ledger Nano S")
   );
   public final ModeSetting finish = this.addSetting(
      new ModeSetting("Finish", "Moving galaxy colors on the blade", "Galaxy", "Galaxy", "Violet", "Rose", "Ice", "Steel")
   );
   public final NumberSetting modelScale = this.addSetting(new NumberSetting("Model Scale", "Knife size or watch case size", 1.0, 0.7, 1.3, 0.05));
   public final NumberSetting handX = this.addSetting(new NumberSetting("Hand X", "Horizontal hand offset", 0.0, -0.2, 0.2, 0.01));
   public final NumberSetting handY = this.addSetting(new NumberSetting("Hand Y", "Vertical hand offset", 0.0, -0.2, 0.2, 0.01));
   public final NumberSetting handZ = this.addSetting(new NumberSetting("Hand Z", "Depth of the hand", 0.0, -0.2, 0.15, 0.01));
   public final KeybindSetting inspectKey = this.addSetting(
      new KeybindSetting("Inspect Key", "Inspect main-hand knife or watch, or offhand if main hand is not a sword", 71)
   );
   public final NumberSetting inspectSpeed = this.addSetting(new NumberSetting("Inspect Speed", "2 matches the reference showcase tempo", 2.0, 0.5, 2.0, 0.05));
   public final BooleanSetting idleMotion = this.addSetting(new BooleanSetting("Idle Motion", "Subtle breathing motion", true));
   public final BooleanSetting enchantmentGlint = this.addSetting(
      new BooleanSetting("Enchantment Glint", "Show enchantment shimmer on the model geometry", true)
   );
   private final BooleanSetting resetDefaults = this.addSetting(new BooleanSetting("Reset Defaults", "Restore all Sword Skins settings", false));
   private static SwordModels y;
   private final KnifeInspectState[] knifeInspectStates = new KnifeInspectState[]{new KnifeInspectState(), new KnifeInspectState()};
   private final KnifeModelAnimator[] knifeModelAnimators = new KnifeModelAnimator[]{new KnifeModelAnimator(), new KnifeModelAnimator()};
   private final WatchInspectAnimation[] watchInspectAnimations = new WatchInspectAnimation[]{new WatchInspectAnimation(), new WatchInspectAnimation()};
   private final ItemStack[] itemStacks = new ItemStack[]{ItemStack.EMPTY, ItemStack.EMPTY};
   private int intValue = -1;

   public SwordModels() {
      super("Sword Models", "Replace held swords with CS:GO knives, a Ledger or a wristwatch", Category.VISUALS, -1);
      y = this;
      this.finish.visibleWhen(() -> !this.getModel().isGadget());
      this.resetDefaults.visibleWhen(() -> false);
      this.inspectKey.visibleWhen(() -> this.getModel().hasBlade());
      this.inspectSpeed.visibleWhen(() -> this.getModel().hasBlade());
      this.idleMotion.visibleWhen(() -> !this.getModel().isGadget());
      this.model.onChanged(arg -> this.refresh());
      this.resetDefaults.onChanged(arg -> {
         if (arg) {
            for (Setting setting : this.getSettings()) {
               setting.reset();
            }

            this.refresh();
         }
      });
   }

   @Override
   public String getDisplayName() {
      return "Sword Skins";
   }

   @Override
   public List<String> getSearchAliases() {
      return List.of("CS:GO Swords", "Knives");
   }

   public static SwordModels getY() {
      return y;
   }

   public static boolean isSword(ItemStack stack) {
      return stack != null && !stack.isEmpty() && stack.isIn(ItemTags.SWORDS);
   }

   public KnifeType getModel() {
      return KnifeType.fromName(this.model.getValue());
   }

   public KnifeInspectState inspectState(Hand hand2) {
      return this.knifeInspectStates[hand2 == Hand.MAIN_HAND ? 0 : 1];
   }

   public KnifeModelAnimator knifeAnimator(Hand hand3) {
      return this.knifeModelAnimators[hand3 == Hand.MAIN_HAND ? 0 : 1];
   }

   public WatchInspectAnimation watchAnimation(Hand hand4) {
      return this.watchInspectAnimations[hand4 == Hand.MAIN_HAND ? 0 : 1];
   }

   private void setModel(int i) {
      this.knifeInspectStates[i].reset();
      this.knifeModelAnimators[i].reset();
      this.watchInspectAnimations[i].reset();
   }

   public boolean rendersCustom(ItemStack stack2) {
      return this.isEnabled() ? this.isOperational() && isSword(stack2) && KnifeAssets.loadedMesh(this.getModel()) != null : false;
   }

   public int tintColor() {
      String text = this.finish.getValue();

      return switch (text) {
         case "Violet" -> 1;
         case "Rose" -> 2;
         case "Ice" -> 3;
         case "Steel" -> 4;
         default -> 0;
      };
   }

   private void refresh() {
      for (int i2 = 0; i2 < this.knifeInspectStates.length; i2++) {
         this.setModel(i2);
      }

      this.itemStacks[0] = this.itemStacks[1] = ItemStack.EMPTY;
      this.intValue = -1;
   }

   @Override
   public void onEnable() {
      this.refresh();
   }

   @Override
   public void onDisable() {
      this.refresh();
   }

   @Override
   public void onTick() {
      ClientPlayerEntity player2 = this.getPlayer();
      if (player2 == null) {
         this.refresh();
      } else {
         int i3 = player2.getInventory().getSelectedSlot();
         if (i3 != this.intValue) {
            this.setModel(0);
            this.intValue = i3;
         }

         for (Hand hand5 : Hand.values()) {
            int i4 = hand5 == Hand.MAIN_HAND ? 0 : 1;
            ItemStack stack3 = player2.getStackInHand(hand5);
            if (stack3 != this.itemStacks[i4] || !isSword(stack3)) {
               this.setModel(i4);
            }

            this.itemStacks[i4] = stack3;
            if (player2.handSwinging && player2.preferredHand == hand5) {
               this.knifeInspectStates[i4].attack();
            }
         }
      }
   }

   public void inspect(int i5) {
      if (this.isEnabled()) {
         MinecraftClient client2 = getMc();
         int i6 = i5 == this.inspectKey.getValue()
               && this.isOperational()
               && client2.player != null
               && client2.currentScreen == null
               && client2.isWindowFocused()
               && !client2.isPaused()
            ? 1
            : 0;
         if (i6 != 0) {
            ClientPlayerEntity player3 = client2.player;
            Hand hand6 = isSword(player3.getMainHandStack()) ? Hand.MAIN_HAND : Hand.OFF_HAND;
            if (this.getModel().hasBlade()
               && this.rendersCustom(player3.getStackInHand(hand6))
               && !player3.handSwinging
               && !player3.isUsingItem()
               && this.inspectState(hand6).isAnimating(RenderClock.getTime(), this.inspectSpeed.getValue())
               && this.getModel() == KnifeType.WATCH) {
               ClientLog.debug("SwordModels", "Watch inspect started in {} at speed {}", hand6, this.inspectSpeed.getValue());
            }
         }
      }
   }
}
