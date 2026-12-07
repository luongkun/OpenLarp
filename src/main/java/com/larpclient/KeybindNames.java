package com.larpclient;

import net.minecraft.client.util.InputUtil.Type;
import org.lwjgl.glfw.GLFW;

public final class KeybindNames {
   public static final int INT_VALUE = -1;
   private static final int INT_VALUE2 = 1;
   private static final int INT_VALUE3 = 8;

   public static boolean isMouseBinding(int i) {
      return i >= 1 && i < 9;
   }

   public static boolean isKeyboardBinding(int i2) {
      return i2 >= 32 && i2 <= 348;
   }

   public static boolean isBound(int i3) {
      return isMouseBinding(i3) || isKeyboardBinding(i3);
   }

   public static int fromMouseButton(int i4) {
      return i4 >= 0 && i4 < 8 ? 1 + i4 : -1;
   }

   public static int toMouseButton(int i5) {
      return isMouseBinding(i5) ? i5 - 1 : -1;
   }

   public static boolean isExtraMouseButton(int i6) {
      return i6 >= 2 && i6 < 8;
   }

   public static boolean isPressed(long l, int i7) {
      return isMouseBinding(i7) ? GLFW.glfwGetMouseButton(l, toMouseButton(i7)) == 1 : isKeyboardBinding(i7) && GLFW.glfwGetKey(l, i7) == 1;
   }

   public static String mouseName(int i8) {
      return switch (toMouseButton(i8)) {
         case 0 -> "Left Mouse";
         case 1 -> "Right Mouse";
         case 2 -> "Middle Mouse";
         default -> "Mouse " + (toMouseButton(i8) + 1);
      };
   }

   public static String nameOf(int i9) {
      if (isMouseBinding(i9)) {
         return mouseName(i9);
      } else {
         return !isKeyboardBinding(i9) ? "Unbound" : Type.KEYSYM.createFromCode(i9).getLocalizedText().getString();
      }
   }

   private KeybindNames() {
   }
}
