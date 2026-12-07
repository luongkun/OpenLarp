package com.larpclient;

import java.nio.charset.StandardCharsets;
import java.security.MessageDigest;
import java.security.NoSuchAlgorithmException;
import java.util.HexFormat;
import java.util.stream.Collectors;
import net.minecraft.component.DataComponentTypes;
import net.minecraft.item.ItemStack;

public final class Sha256Digest {
   public static void setRealPurchase(ItemStack stack, boolean flag) {
      if (!stack.isEmpty() && ((Object) stack) instanceof Sha256Digest.Callback callback) {
         callback.fakeElytra$setRealPurchase(flag);
      }
   }

   private Sha256Digest() {
   }

   public static ItemStack markPreview(ItemStack stack2) {
      if (!stack2.isEmpty() && ((Object) stack2) instanceof Sha256Digest.Callback callback2) {
         callback2.fakeSpawner$setPreview(true);
      }

      return stack2;
   }

   public static boolean isPreview(ItemStack stack3) {
      return stack3 != null && !stack3.isEmpty() && ((Object) stack3) instanceof Sha256Digest.Callback callback3 && callback3.fakeSpawner$isPreview();
   }

   public static String componentHash(ItemStack stack4) {
      String text = stack4.getComponents()
         .stream()
         .filter(
            arg -> arg.type() != DataComponentTypes.LORE
               && arg.type() != DataComponentTypes.CUSTOM_NAME
               && arg.type() != DataComponentTypes.ITEM_NAME
               && arg.type() != DataComponentTypes.DAMAGE
               && arg.type() != DataComponentTypes.REPAIR_COST
         )
         .map(Object::toString)
         .sorted()
         .collect(Collectors.joining("\n"));
      return sha256(stack4.getItem().getRegistryEntry().registryKey().getValue() + "\n" + text);
   }

   public static String sha256(String text2) {
      try {
         return HexFormat.of().formatHex(MessageDigest.getInstance("SHA-256").digest(text2.getBytes(StandardCharsets.UTF_8)));
      } catch (NoSuchAlgorithmException noSuchAlgorithmException) {
         throw new IllegalStateException(noSuchAlgorithmException);
      }
   }

   public static boolean isRealPurchase(ItemStack stack5) {
      return stack5 != null && !stack5.isEmpty() && ((Object) stack5) instanceof Sha256Digest.Callback callback4 && callback4.fakeElytra$isRealPurchase();
   }

   public interface Callback {
      boolean fakeElytra$isRealPurchase();

      void fakeElytra$setRealPurchase(boolean var1);

      boolean fakeSpawner$isPreview();

      void fakeSpawner$setPreview(boolean var1);
   }
}
