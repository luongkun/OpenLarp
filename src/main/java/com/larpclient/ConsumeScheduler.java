package com.larpclient;

import java.util.function.Predicate;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.item.ItemStack;

public final class ConsumeScheduler {
   private static final ConsumeController CONSUME_CONTROLLER = new ConsumeController();

   public static void eat(ConsumeController.Owner owner, int i, Predicate<ItemStack> filter) {
      final MinecraftClient client2 = MinecraftClient.getInstance();
      final ClientPlayerEntity player2 = client2.player;
      if (player2 == null) {
         CONSUME_CONTROLLER.release(owner);
      } else {
         CONSUME_CONTROLLER.tick(owner, new ConsumeController.Callback() {
            @Override
            public Object player() {
               return player2;
            }

            @Override
            public int tick() {
               return player2.age;
            }

            @Override
            public boolean current() {
               return client2.player == player2 && client2.world == player2.getEntityWorld() && player2.isAlive();
            }

            @Override
            public boolean allowed() {
               return this.current() && !player2.isSpectator() && client2.currentScreen == null && !ViewController.isFreecam();
            }

            @Override
            public int selected() {
               return player2.getInventory().selectedSlot;
            }

            @Override
            public void select(int i) {
               player2.getInventory().selectedSlot = i;
            }

            @Override
            public boolean usable(int i) {
               ItemStack stack = player2.getInventory().getStack(i);
               return !stack.isEmpty() && filter.test(stack);
            }

            @Override
            public boolean usingItem() {
               return player2.isUsingItem();
            }

            @Override
            public boolean manualUse() {
               return InputUtil.isKeyHeld(client2.options.useKey);
            }

            @Override
            public void holdUse(boolean i) {
               client2.options.useKey.setPressed(i);
            }

            @Override
            public void releaseUse() {
               int i2 = client2.player != null && client2.currentScreen == null && this.manualUse() ? 1 : 0;
               client2.options.useKey.setPressed(i2 != 0);
               if (client2.player == player2 && client2.interactionManager != null && player2.isUsingItem() && i2 == 0) {
                  client2.interactionManager.stopUsingItem(player2);
               }
            }
         }, i);
      }
   }

   public static void release(ConsumeController.Owner owner2) {
      CONSUME_CONTROLLER.release(owner2);
   }

   public static void stop() {
      CONSUME_CONTROLLER.stop();
   }

   private ConsumeScheduler() {
   }
}
